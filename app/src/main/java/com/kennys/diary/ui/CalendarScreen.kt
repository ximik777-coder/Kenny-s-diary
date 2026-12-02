package com.kennys.diary.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kennys.diary.data.MeasurementEntity
import com.kennys.diary.data.MeasurementPeriod
import com.kennys.diary.ui.theme.HoodBrown
import com.kennys.diary.ui.theme.OrangeKenny
import com.kennys.diary.ui.theme.SurfaceRaised
import com.kennys.diary.ui.theme.TextSecondary
import java.time.DayOfWeek
import java.time.LocalDate

@Composable
fun CalendarScreen(state: DiaryUiState, viewModel: DiaryViewModel) {
    val today = LocalDate.now()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.changeMonth(-1) }) {
                Icon(
                    Icons.Filled.KeyboardArrowLeft,
                    contentDescription = "Предыдущий месяц",
                    tint = OrangeKenny
                )
            }
            Text(
                text = formatMonth(state.month),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { viewModel.changeMonth(1) }) {
                Icon(
                    Icons.Filled.KeyboardArrowRight,
                    contentDescription = "Следующий месяц",
                    tint = OrangeKenny
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс").forEach { label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        val firstDay = state.month.atDay(1)
        val leadingEmpty = firstDay.dayOfWeek.value - DayOfWeek.MONDAY.value
        val days: List<LocalDate?> =
            List(leadingEmpty) { null } + (1..state.month.lengthOfMonth()).map { state.month.atDay(it) }

        days.chunked(7).forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                week.forEach { day ->
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        if (day == null) {
                            Box(modifier = Modifier.height(52.dp))
                        } else {
                            DayCell(
                                date = day,
                                isToday = day == today,
                                measurements = state.byDay[day.toEpochDay()],
                                onClick = { viewModel.openDay(day.toEpochDay()) }
                            )
                        }
                    }
                }
                repeat(7 - week.size) {
                    Box(modifier = Modifier.weight(1f))
                }
            }
        }

        Text(
            text = "Нажми на день, чтобы открыть карточку замеров. Цвет кружка — уровень давления за день.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}

@Composable
private fun DayCell(
    date: LocalDate,
    isToday: Boolean,
    measurements: List<MeasurementEntity>?,
    onClick: () -> Unit
) {
    val hasData = !measurements.isNullOrEmpty()
    val dayLevel = if (hasData) {
        measurements.maxOf { PressureLevel.from(it.systolic, it.diastolic) }
    } else null

    val background = if (dayLevel != null) dayLevel.color else SurfaceRaised

    Box(
        modifier = Modifier
            .padding(3.dp)
            .size(46.dp)
            .background(background, RoundedCornerShape(12.dp))
            .border(
                width = if (isToday) 2.dp else 1.dp,
                color = if (isToday) OrangeKenny else HoodBrown,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.bodyLarge,
            color = if (hasData) Color.Black else MaterialTheme.colorScheme.onSurface
        )
        if (hasData) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                MeasurementPeriod.entries.forEach { period ->
                    val present = measurements.any { it.periodEnum == period }
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .background(
                                if (present) Color.Black else Color.Transparent,
                                CircleShape
                            )
                    )
                }
            }
        }
    }
}
