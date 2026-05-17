package com.minimalpomodoro.app.presentation.timer

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.minimalpomodoro.app.R
import com.minimalpomodoro.app.domain.model.Task
import com.minimalpomodoro.app.domain.model.TimerPhase
import com.minimalpomodoro.app.domain.model.TimerRunState
import com.minimalpomodoro.app.presentation.components.CircularTimer

@Composable
fun TimerScreen(viewModel: TimerViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    var showPicker by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = state.timer.boundTaskTitle ?: stringResource(R.string.no_task_selected),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    showPicker = true
                },
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = phaseLabel(state.timer.phase),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )

        Spacer(Modifier.weight(1f))

        CircularTimer(
            timeText = state.timer.formattedTime,
            progress = state.timer.progress,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(Modifier.weight(1f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val isRunning = state.timer.runState == TimerRunState.RUNNING
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.toggleTimer()
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    if (isRunning) stringResource(R.string.pause)
                    else stringResource(R.string.start)
                )
            }
            OutlinedButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.skip()
                },
                modifier = Modifier.weight(1f),
                enabled = state.timer.runState != TimerRunState.IDLE
            ) {
                Text(stringResource(R.string.skip))
            }
        }
    }

    if (showPicker) {
        TaskPickerDialog(
            tasks = state.activeTasks,
            onDismiss = { showPicker = false },
            onSelect = { task ->
                viewModel.bindTask(task)
                showPicker = false
            },
            onClear = {
                viewModel.bindTask(null)
                showPicker = false
            }
        )
    }
}

@Composable
private fun phaseLabel(phase: TimerPhase): String = when (phase) {
    TimerPhase.FOCUS -> stringResource(R.string.phase_focus)
    TimerPhase.SHORT_BREAK -> stringResource(R.string.phase_short_break)
    TimerPhase.LONG_BREAK -> stringResource(R.string.phase_long_break)
}

@Composable
private fun TaskPickerDialog(
    tasks: List<Task>,
    onDismiss: () -> Unit,
    onSelect: (Task) -> Unit,
    onClear: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.select_task)) },
        text = {
            LazyColumn {
                item {
                    TextButton(onClick = onClear) {
                        Text(stringResource(R.string.no_task))
                    }
                }
                items(tasks) { task ->
                    TextButton(onClick = { onSelect(task) }) {
                        Text(task.title)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
