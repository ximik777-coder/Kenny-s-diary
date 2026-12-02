package com.kennys.diary.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kennys.diary.data.MeasurementEntity
import com.kennys.diary.ui.theme.SurfaceDark
import com.kennys.diary.ui.theme.TextSecondary

@Composable
fun SummaryScreen(state: DiaryUiState, viewModel: DiaryViewModel) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp)
    ) {
        item {
            Text(text = "Сводка для врача", style = MaterialTheme.typography.titleLarge)
        }
        item {
            Row(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                AverageCard(
                    title = "Среднее за 7 дней",
                    average = state.avg7,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(12.dp))
                AverageCard(
                    title = "Среднее за 30 дней",
                    average = state.avg30,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Text(
                text = "Все замеры",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 20.dp, bottom = 4.dp)
            )
        }
        if (state.all.isEmpty()) {
            item {
                Text(
                    text = "Пока нет ни одного замера.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary
                )
            }
        } else {
            items(state.all, key = { it.id }) { measurement ->
                SummaryRow(
                    measurement = measurement,
                    onDelete = { viewModel.delete(measurement) }
                )
            }
        }
    }
}

@Composable
private fun AverageCard(title: String, average: Average?, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            if (average == null) {
                Text(
                    text = "— / —",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextSecondary
                )
            } else {
                Text(
                    text = "${average.systolic} / ${average.diastolic}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PressureLevel.from(average.systolic, average.diastolic).color
                )
                Text(
                    text = "♥ ${average.pulse} уд/мин · ${average.count} зам.",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun SummaryRow(measurement: MeasurementEntity, onDelete: () -> Unit) {
    val level = PressureLevel.from(measurement.systolic, measurement.diastolic)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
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
                    text = formatShortDate(formatEpochDay(measurement.epochDay)) +
                        " · ${measurement.periodEnum.label} · " +
                        "${measurement.systolic}/${measurement.diastolic} · ${measurement.pulse} уд/мин",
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
