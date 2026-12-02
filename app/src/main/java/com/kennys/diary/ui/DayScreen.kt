package com.kennys.diary.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kennys.diary.data.MeasurementEntity
import com.kennys.diary.data.MeasurementPeriod
import com.kennys.diary.ui.theme.SurfaceDark
import com.kennys.diary.ui.theme.TextSecondary

@Composable
fun DayScreen(epochDay: Long, state: DiaryUiState, viewModel: DiaryViewModel) {
    val date = formatEpochDay(epochDay)
    val measurements = state.byDay[epochDay].orEmpty()
    val morning = measurements.firstOrNull { it.periodEnum == MeasurementPeriod.MORNING }
    val evening = measurements.firstOrNull { it.periodEnum == MeasurementPeriod.EVENING }
    val extras = measurements.filter { it.periodEnum == MeasurementPeriod.DAY }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = formatFullDate(date),
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (measurements.isEmpty()) {
            ReactionCard(
                image = PressureLevel.GOOD.image,
                phrase = "Мф? (Замеров ещё нет — Кенни ждёт первый!)",
                level = null,
                emptyHint = true
            )
        } else {
            val worst = measurements.maxOf { PressureLevel.from(it.systolic, it.diastolic) }
            ReactionCard(
                image = worst.image,
                phrase = worst.phrase,
                level = worst,
                emptyHint = false
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        PeriodCard(
            title = "Утро",
            emoji = "☀️",
            measurement = morning,
            onAdd = {
                viewModel.openEditor(epochDay, MeasurementPeriod.MORNING, null)
            },
            onEdit = { morning?.let { viewModel.openEditor(it.epochDay, MeasurementPeriod.MORNING, it) } },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        PeriodCard(
            title = "Вечер",
            emoji = "🌙",
            measurement = evening,
            onAdd = {
                viewModel.openEditor(epochDay, MeasurementPeriod.EVENING, null)
            },
            onEdit = { evening?.let { viewModel.openEditor(it.epochDay, MeasurementPeriod.EVENING, it) } },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { viewModel.openEditor(epochDay, MeasurementPeriod.DAY, null) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Добавить дневной замер", style = MaterialTheme.typography.titleMedium)
        }

        if (extras.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Дополнительные замеры",
                style = MaterialTheme.typography.titleMedium
            )
            extras.forEach { extra ->
                MeasurementRow(
                    measurement = extra,
                    onDelete = { viewModel.delete(extra) }
                )
            }
        }
    }
}

@Composable
private fun ReactionCard(
    image: Int,
    phrase: String,
    level: PressureLevel?,
    emptyHint: Boolean
) {
    val borderColor = level?.color ?: MaterialTheme.colorScheme.outline
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, borderColor, RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = image),
                contentDescription = "Кенни",
                modifier = Modifier.size(110.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = phrase,
                    style = MaterialTheme.typography.titleMedium
                )
                if (emptyHint) {
                    Text(
                        text = "Добавь утренний и вечерний замер.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun PeriodCard(
    title: String,
    emoji: String,
    measurement: MeasurementEntity?,
    onAdd: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val level = measurement?.let { PressureLevel.from(it.systolic, it.diastolic) }
    Card(
        modifier = modifier
            .border(
                width = 2.dp,
                color = level?.color ?: MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(20.dp)
            ),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$emoji $title",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                if (measurement != null) {
                    IconButton(onClick = onEdit) {
                        Icon(
                            Icons.Filled.Edit,
                            contentDescription = "Изменить $title",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                } else {
                    IconButton(onClick = onAdd) {
                        Icon(
                            Icons.Filled.Add,
                            contentDescription = "Добавить $title",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (measurement == null) {
                Text(
                    text = "Нет данных",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(onClick = onAdd, modifier = Modifier.fillMaxWidth()) {
                    Text("Добавить замер")
                }
            } else {
                Text(
                    text = "${measurement.systolic} / ${measurement.diastolic}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = level?.color ?: MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "мм рт. ст.  ·  ♥ ${measurement.pulse} уд/мин",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary
                )
                if (measurement.note.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = measurement.note,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun MeasurementRow(
    measurement: MeasurementEntity,
    onDelete: () -> Unit
) {
    val level = PressureLevel.from(measurement.systolic, measurement.diastolic)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(level.color, RoundedCornerShape(5.dp))
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${measurement.systolic}/${measurement.diastolic} · ${measurement.pulse} уд/мин",
                    style = MaterialTheme.typography.bodyLarge
                )
                if (measurement.note.isNotBlank()) {
                    Text(
                        text = measurement.note,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = "Удалить замер",
                    tint = TextSecondary
                )
            }
        }
    }
}
