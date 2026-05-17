package com.minimalpomodoro.app.presentation.task

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import com.minimalpomodoro.app.R
import com.minimalpomodoro.app.domain.model.Task
import com.minimalpomodoro.app.domain.repository.TaskFilter

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TaskScreen(viewModel: TaskViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    val haptic = LocalHapticFeedback.current

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.openEditor()
            }) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_task))
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state.filter == TaskFilter.TODAY,
                    onClick = { viewModel.setFilter(TaskFilter.TODAY) },
                    label = { Text(stringResource(R.string.filter_today)) }
                )
                FilterChip(
                    selected = state.filter == TaskFilter.ALL,
                    onClick = { viewModel.setFilter(TaskFilter.ALL) },
                    label = { Text(stringResource(R.string.filter_all)) }
                )
                FilterChip(
                    selected = state.filter == TaskFilter.COMPLETED,
                    onClick = { viewModel.setFilter(TaskFilter.COMPLETED) },
                    label = { Text(stringResource(R.string.filter_completed)) }
                )
            }

            LazyColumn(
                modifier = Modifier.padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.tasks, key = { it.id }) { task ->
                    TaskCard(
                        task = task,
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.openEditor(task)
                        },
                        onComplete = { viewModel.complete(task) },
                        onDelete = { viewModel.delete(task) }
                    )
                }
            }
        }
    }

    if (state.showEditor) {
        TaskEditorDialog(
            task = state.editorTask,
            onDismiss = viewModel::closeEditor,
            onSave = { title, est, tag ->
                viewModel.saveTask(title, est, tag, state.editorTask)
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TaskCard(
    task: Task,
    onLongClick: () -> Unit,
    onComplete: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = {}, onLongClick = onLongClick),
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(task.title, style = MaterialTheme.typography.titleMedium)
            task.tag?.let {
                Text(it, style = MaterialTheme.typography.bodySmall)
            }
            val est = task.estimatedPomodoros
            Text(
                text = if (est != null) {
                    stringResource(R.string.pomodoro_progress, task.completedPomodoros, est)
                } else {
                    stringResource(R.string.pomodoro_count, task.completedPomodoros)
                },
                style = MaterialTheme.typography.bodyMedium
            )
            if (!task.isCompleted) {
                Row {
                    TextButton(onClick = onComplete) { Text(stringResource(R.string.complete)) }
                    TextButton(onClick = onDelete) { Text(stringResource(R.string.delete)) }
                }
            }
        }
    }
}

@Composable
private fun TaskEditorDialog(
    task: Task?,
    onDismiss: () -> Unit,
    onSave: (String, Int?, String?) -> Unit
) {
    var title by remember(task) { mutableStateOf(task?.title.orEmpty()) }
    var estimated by remember(task) { mutableStateOf(task?.estimatedPomodoros?.toString().orEmpty()) }
    var tag by remember(task) { mutableStateOf(task?.tag.orEmpty()) }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = MaterialTheme.shapes.large) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    if (task == null) stringResource(R.string.new_task)
                    else stringResource(R.string.edit_task)
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.task_title)) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = estimated,
                    onValueChange = { estimated = it.filter { c -> c.isDigit() } },
                    label = { Text(stringResource(R.string.estimated_pomodoros)) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = tag,
                    onValueChange = { tag = it },
                    label = { Text(stringResource(R.string.task_tag)) },
                    singleLine = true
                )
                Row {
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
                    TextButton(
                        onClick = {
                            if (title.isNotBlank()) {
                                onSave(title, estimated.toIntOrNull(), tag)
                            }
                        },
                        enabled = title.isNotBlank()
                    ) { Text(stringResource(R.string.save)) }
                }
            }
        }
    }
}
