package com.minimalpomodoro.app.presentation.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.minimalpomodoro.app.R
import com.minimalpomodoro.app.domain.model.PomodoroSession
import com.minimalpomodoro.app.domain.model.TimerPhase
import com.minimalpomodoro.app.presentation.components.PomodoroBarChart
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(viewModel: StatsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = viewModel::refresh,
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(stringResource(R.string.stats_today), style = MaterialTheme.typography.titleMedium)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(stringResource(R.string.stats_pomodoros, state.today.pomodoroCount))
                        Text(stringResource(R.string.stats_focus_time, state.today.focusMinutes))
                        Text(stringResource(R.string.stats_tasks_done, state.today.tasksCompleted))
                    }
                }
            }
            item {
                RowChips(state.range, viewModel::setRange)
                PomodoroBarChart(data = state.chartData, modifier = Modifier.padding(top = 8.dp))
            }
            item {
                Text(stringResource(R.string.stats_history), style = MaterialTheme.typography.titleMedium)
            }
            val grouped = state.sessions.groupBy { dayKey(it.completedAt) }
            grouped.forEach { (day, sessions) ->
                item { Text(day, style = MaterialTheme.typography.labelLarge) }
                items(sessions) { session ->
                    SessionRow(session)
                }
            }
        }
    }
}

@Composable
private fun RowChips(range: StatsRange, onSelect: (StatsRange) -> Unit) {
    androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = range == StatsRange.WEEK,
            onClick = { onSelect(StatsRange.WEEK) },
            label = { Text(stringResource(R.string.stats_week)) }
        )
        FilterChip(
            selected = range == StatsRange.MONTH,
            onClick = { onSelect(StatsRange.MONTH) },
            label = { Text(stringResource(R.string.stats_month)) }
        )
    }
}

@Composable
private fun SessionRow(session: PomodoroSession) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text(session.taskTitle ?: stringResource(R.string.no_task))
            Text(
                phaseLabel(session.phase) + " · " +
                    stringResource(R.string.session_duration, session.durationMinutes)
            )
            Text(
                if (session.isCompleted) stringResource(R.string.session_completed)
                else stringResource(R.string.session_skipped),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
private fun phaseLabel(phase: TimerPhase): String = when (phase) {
    TimerPhase.FOCUS -> stringResource(R.string.phase_focus)
    TimerPhase.SHORT_BREAK -> stringResource(R.string.phase_short_break)
    TimerPhase.LONG_BREAK -> stringResource(R.string.phase_long_break)
}

private fun dayKey(millis: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(millis))
