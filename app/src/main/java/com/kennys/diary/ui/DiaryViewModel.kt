package com.kennys.diary.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kennys.diary.data.AppDatabase
import com.kennys.diary.data.MeasurementEntity
import com.kennys.diary.data.MeasurementPeriod
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

sealed interface Screen {
    data object Calendar : Screen
    data object Summary : Screen
    data class Day(val epochDay: Long) : Screen
}

data class EditorState(
    val epochDay: Long,
    val period: MeasurementPeriod,
    val id: Long = 0,
    val createdAt: Long = 0,
    val systolic: String = "",
    val diastolic: String = "",
    val pulse: String = "",
    val note: String = ""
) {
    val systolicValue: Int? get() = systolic.toIntOrNull()?.takeIf { it in 60..260 }
    val diastolicValue: Int? get() = diastolic.toIntOrNull()?.takeIf { it in 30..180 }
    val pulseValue: Int?
        get() = when {
            pulse.isBlank() -> 0
            else -> pulse.toIntOrNull()?.takeIf { it in 20..250 }
        }

    val isValid: Boolean
        get() = systolicValue != null && diastolicValue != null && pulseValue != null

    val previewLevel: PressureLevel?
        get() = systolicValue?.let { sys ->
            diastolicValue?.let { dia -> PressureLevel.from(sys, dia) }
        }
}

data class Average(
    val systolic: Int,
    val diastolic: Int,
    val pulse: Int,
    val count: Int
)

data class DiaryUiState(
    val screen: Screen = Screen.Calendar,
    val month: YearMonth = YearMonth.now(),
    val byDay: Map<Long, List<MeasurementEntity>> = emptyMap(),
    val editor: EditorState? = null,
    val all: List<MeasurementEntity> = emptyList(),
    val avg7: Average? = null,
    val avg30: Average? = null
)

class DiaryViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.get(application).measurementDao()

    private val allMeasurements = dao.observeAll()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _screen = MutableStateFlow<Screen>(Screen.Calendar)
    private val _month = MutableStateFlow(YearMonth.now())
    private val _editor = MutableStateFlow<EditorState?>(null)

    val month: StateFlow<YearMonth> = _month.asStateFlow()

    val uiState: StateFlow<DiaryUiState> = combine(
        allMeasurements,
        _screen,
        _month,
        _editor
    ) { all, screen, month, editor ->
        val today = LocalDate.now().toEpochDay()
        DiaryUiState(
            screen = screen,
            month = month,
            byDay = all.groupBy { it.epochDay },
            editor = editor,
            all = all.sortedWith(
                compareByDescending<MeasurementEntity> { it.epochDay }
                    .thenBy { it.createdAt }
            ),
            avg7 = averageOf(all, today - 6, today),
            avg30 = averageOf(all, today - 29, today)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DiaryUiState())

    fun openCalendar() {
        _screen.value = Screen.Calendar
    }

    fun openSummary() {
        _screen.value = Screen.Summary
    }

    fun openDay(epochDay: Long) {
        _screen.value = Screen.Day(epochDay)
    }

    fun changeMonth(delta: Long) {
        _month.value = _month.value.plusMonths(delta)
    }

    fun openEditor(epochDay: Long, period: MeasurementPeriod, existing: MeasurementEntity?) {
        _editor.value = if (existing != null) {
            EditorState(
                epochDay = existing.epochDay,
                period = existing.periodEnum,
                id = existing.id,
                createdAt = existing.createdAt,
                systolic = existing.systolic.toString(),
                diastolic = existing.diastolic.toString(),
                pulse = if (existing.pulse > 0) existing.pulse.toString() else "",
                note = existing.note
            )
        } else {
            EditorState(epochDay = epochDay, period = period)
        }
    }

    fun updateSystolic(value: String) {
        _editor.value = _editor.value?.copy(systolic = value.filter { it.isDigit() }.take(3))
    }

    fun updateDiastolic(value: String) {
        _editor.value = _editor.value?.copy(diastolic = value.filter { it.isDigit() }.take(3))
    }

    fun updatePulse(value: String) {
        _editor.value = _editor.value?.copy(pulse = value.filter { it.isDigit() }.take(3))
    }

    fun updateNote(value: String) {
        _editor.value = _editor.value?.copy(note = value)
    }

    fun saveEditor() {
        val state = _editor.value ?: return
        if (!state.isValid) return
        viewModelScope.launch {
            dao.upsert(
                MeasurementEntity(
                    id = state.id,
                    epochDay = state.epochDay,
                    period = state.period.name,
                    systolic = state.systolicValue!!,
                    diastolic = state.diastolicValue!!,
                    pulse = state.pulseValue ?: 0,
                    note = state.note.trim(),
                    createdAt = if (state.createdAt > 0) state.createdAt else System.currentTimeMillis()
                )
            )
            _editor.value = null
        }
    }

    fun closeEditor() {
        _editor.value = null
    }

    fun delete(measurement: MeasurementEntity) {
        viewModelScope.launch {
            dao.deleteById(measurement.id)
        }
    }

    private fun averageOf(all: List<MeasurementEntity>, fromDay: Long, toDay: Long): Average? {
        val inRange = all.filter { it.epochDay in fromDay..toDay }
        if (inRange.isEmpty()) return null
        return Average(
            systolic = inRange.map { it.systolic }.average().toInt(),
            diastolic = inRange.map { it.diastolic }.average().toInt(),
            pulse = inRange.map { it.pulse }.average().toInt(),
            count = inRange.size
        )
    }
}
