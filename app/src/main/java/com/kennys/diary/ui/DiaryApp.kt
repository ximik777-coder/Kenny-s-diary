package com.kennys.diary.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kennys.diary.ui.theme.OrangeKenny
import com.kennys.diary.ui.theme.SurfaceDark

@Composable
fun DiaryApp(viewModel: DiaryViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()

    BackHandler(enabled = state.editor != null || state.screen != Screen.Calendar) {
        if (state.editor != null) {
            viewModel.closeEditor()
        } else {
            viewModel.openCalendar()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (state.editor == null) {
                NavigationBar(containerColor = SurfaceDark) {
                    NavigationBarItem(
                        selected = state.screen is Screen.Calendar || state.screen is Screen.Day,
                        onClick = viewModel::openCalendar,
                        icon = { Icon(Icons.Filled.DateRange, contentDescription = null) },
                        label = { Text("Календарь") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = OrangeKenny,
                            selectedTextColor = OrangeKenny,
                            indicatorColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                    NavigationBarItem(
                        selected = state.screen is Screen.Summary,
                        onClick = viewModel::openSummary,
                        icon = { Icon(Icons.Filled.Info, contentDescription = null) },
                        label = { Text("Сводка") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = OrangeKenny,
                            selectedTextColor = OrangeKenny,
                            indicatorColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            val editor = state.editor
            when {
                editor != null -> EditorScreen(editor, viewModel)
                state.screen is Screen.Day ->
                    DayScreen((state.screen as Screen.Day).epochDay, state, viewModel)
                state.screen is Screen.Summary -> SummaryScreen(state, viewModel)
                else -> CalendarScreen(state, viewModel)
            }
        }
    }
}
