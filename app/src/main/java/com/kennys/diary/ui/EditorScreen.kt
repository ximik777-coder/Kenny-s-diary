package com.kennys.diary.ui

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.kennys.diary.data.MeasurementPeriod
import com.kennys.diary.ui.theme.TextSecondary

@Composable
fun EditorScreen(editor: EditorState, viewModel: DiaryViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = if (editor.id == 0L) "Новый замер" else "Изменить замер",
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = "${editor.period.label} · ${formatFullDate(formatEpochDay(editor.epochDay))}",
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = editor.systolic,
                onValueChange = viewModel::updateSystolic,
                label = { Text("Верхнее (SYS)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f),
                textStyle = MaterialTheme.typography.headlineMedium
            )
            OutlinedTextField(
                value = editor.diastolic,
                onValueChange = viewModel::updateDiastolic,
                label = { Text("Нижнее (DIA)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f),
                textStyle = MaterialTheme.typography.headlineMedium
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = editor.pulse,
            onValueChange = viewModel::updatePulse,
            label = { Text("Пульс (BPM)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            textStyle = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = editor.note,
            onValueChange = viewModel::updateNote,
            label = { Text("Заметка (например: полтаблетки Вамлосета, голова не болит)") },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            textStyle = MaterialTheme.typography.bodyLarge
        )

        editor.previewLevel?.let { level ->
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Image(
                    painter = painterResource(id = level.image),
                    contentDescription = "Кенни",
                    modifier = Modifier.size(72.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = level.phrase,
                    style = MaterialTheme.typography.bodyLarge,
                    color = level.color
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = viewModel::closeEditor,
                modifier = Modifier.weight(1f)
            ) {
                Text("Отмена")
            }
            Spacer(modifier = Modifier.width(12.dp))
            Button(
                onClick = viewModel::saveEditor,
                enabled = editor.isValid,
                modifier = Modifier.weight(1f)
            ) {
                Text("Сохранить")
            }
        }
    }
}
