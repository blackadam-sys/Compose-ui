package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.RoutineStepEntity
import com.example.ui.components.*
import com.example.ui.theme.FabulousCustomShapes
import com.example.ui.theme.FabulousThemeDefaults
import com.example.viewmodel.FabulousViewModel
import kotlinx.coroutines.delay

@Composable
fun RoutinesScreen(viewModel: FabulousViewModel, onBack: () -> Unit) {
    BackHandler(onBack = onBack)

    val routines by viewModel.routines.collectAsStateWithLifecycle()
    val steps by viewModel.routineSteps.collectAsStateWithLifecycle()
    val completed by viewModel.todayRoutineCompletions.collectAsStateWithLifecycle()
    val doneIds = remember(completed) { completed.map { it.stepId }.toSet() }

    var showAddRoutine by remember { mutableStateOf(false) }
    var editingStep by remember { mutableStateOf<RoutineStepEntity?>(null) }
    var addStepTo by remember { mutableStateOf<Long?>(null) }
    var activeRoutineId by remember { mutableStateOf<Long?>(null) }
    var timerRunning by remember { mutableStateOf(false) }
    var remainingSeconds by remember { mutableIntStateOf(0) }

    LaunchedEffect(timerRunning) {
        while (timerRunning && remainingSeconds > 0) {
            delay(1_000)
            remainingSeconds--
        }
        if (timerRunning && remainingSeconds == 0) {
            timerRunning = false
            activeRoutineId = null
        }
    }

    val extended = FabulousThemeDefaults.extendedColors

    ResponsiveContentColumn {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("routines_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(
                        onClick = onBack,
                        contentPadding = PaddingValues(horizontal = 4.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("routines_back_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.content_desc_navigate_back)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Home")
                    }
                    Text(
                        text = "DAILY RHYTHM",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Routines that fit real life",
                        style = MaterialTheme.typography.displaySmall
                    )
                    Text(
                        text = "Build a repeatable flow, then adjust steps anytime as your seasons change.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    PrimaryButton(
                        text = "Create a routine",
                        icon = Icons.Rounded.Add,
                        onClick = { showAddRoutine = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_routine_button")
                    )
                }
            }

            items(routines, key = { it.id }) { routine ->
                val routineSteps = steps.filter { it.routineId == routine.id }.sortedBy { it.sortOrder }
                val done = routineSteps.count { it.id in doneIds }
                val totalMinutes = routineSteps.sumOf { it.durationMinutes }
                val isRunning = timerRunning && activeRoutineId == routine.id
                val isPaused = !timerRunning && activeRoutineId == routine.id && remainingSeconds > 0
                val tintColor = when (routine.period) {
                    "Morning" -> extended.morningTint
                    "Afternoon" -> extended.afternoonTint
                    "Evening" -> extended.eveningTint
                    else -> MaterialTheme.colorScheme.surface
                }
                val periodIcon = when (routine.period) {
                    "Morning" -> Icons.Rounded.WbSunny
                    "Afternoon" -> Icons.Rounded.WbTwilight
                    "Evening" -> Icons.Rounded.Bedtime
                    else -> Icons.Rounded.Schedule
                }

                SoftCard(containerColor = tintColor) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = periodIcon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Column(Modifier.weight(1f)) {
                            Text(routine.title, style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "${routine.period} · $done/${routineSteps.size} steps · $totalMinutes min",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FilledTonalButton(
                            onClick = {
                                if (isRunning) {
                                    timerRunning = false
                                } else {
                                    if (!isPaused || activeRoutineId != routine.id) {
                                        activeRoutineId = routine.id
                                        remainingSeconds = (totalMinutes * 60).coerceAtLeast(60)
                                    }
                                    timerRunning = true
                                }
                            },
                            shape = FabulousCustomShapes.Pill,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(
                                imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(if (isRunning) "Pause" else if (isPaused) "Resume" else "Start")
                        }
                    }

                    if (isRunning || isPaused) {
                        val totalSec = (totalMinutes * 60).coerceAtLeast(60)
                        val progress = (1f - remainingSeconds.toFloat() / totalSec).coerceIn(0f, 1f)
                        Spacer(Modifier.height(12.dp))
                        Surface(
                            shape = FabulousCustomShapes.CompactCard,
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (isRunning) "Routine timer active" else "Timer paused",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "${remainingSeconds / 60}:${(remainingSeconds % 60).toString().padStart(2, '0')}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(FabulousCustomShapes.Pill)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    routineSteps.forEachIndexed { index, step ->
                        val isDone = step.id in doneIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FabulousCheckCircle(
                                checked = isDone,
                                onCheckedChange = { checked -> viewModel.toggleRoutineStep(step.id, checked) },
                                description = "Toggle step ${step.title}",
                                checkedColor = MaterialTheme.colorScheme.primary
                            )
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = step.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                                )
                                Text(
                                    text = "${step.durationMinutes} min",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { editingStep = step },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Edit,
                                    contentDescription = stringResource(R.string.content_desc_edit_step),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    val list = routineSteps.toMutableList()
                                    if (index > 0) {
                                        val selected = list.removeAt(index)
                                        list.add(index - 1, selected)
                                        viewModel.reorderRoutineSteps(list)
                                    }
                                },
                                enabled = index > 0,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.KeyboardArrowUp,
                                    contentDescription = stringResource(R.string.content_desc_move_step_up),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    val list = routineSteps.toMutableList()
                                    if (index < list.lastIndex) {
                                        val selected = list.removeAt(index)
                                        list.add(index + 1, selected)
                                        viewModel.reorderRoutineSteps(list)
                                    }
                                },
                                enabled = index < routineSteps.lastIndex,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = stringResource(R.string.content_desc_move_step_down),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { addStepTo = routine.id },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add step")
                        }
                        TextButton(
                            onClick = {
                                viewModel.deleteRoutine(routine.id)
                                if (activeRoutineId == routine.id) {
                                    timerRunning = false
                                    activeRoutineId = null
                                }
                            },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.content_desc_delete_routine),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Delete")
                        }
                    }
                }
            }

            item {
                SoftCard(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Text("Daily reminders", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Configure your daily reminder time and notification permission in Profile to stay gently nudged toward your routines.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showAddRoutine) {
        RoutineDialog(
            onDismiss = { showAddRoutine = false },
            onSave = { title, period ->
                viewModel.addRoutine(title, period)
                showAddRoutine = false
            }
        )
    }
    if (addStepTo != null) {
        StepDialog(
            existing = null,
            onDismiss = { addStepTo = null },
            onSave = { title, minutes ->
                viewModel.addRoutineStep(addStepTo!!, title, minutes)
                addStepTo = null
            }
        )
    }
    if (editingStep != null) {
        StepDialog(
            existing = editingStep,
            onDismiss = { editingStep = null },
            onDelete = {
                viewModel.deleteRoutineStep(editingStep!!.id)
                editingStep = null
            },
            onSave = { title, minutes ->
                viewModel.updateRoutineStep(editingStep!!.copy(title = title, durationMinutes = minutes))
                editingStep = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RoutineDialog(onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var period by remember { mutableStateOf("Morning") }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.large,
        title = { Text("Create routine", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(40) },
                    label = { Text("Routine name") },
                    singleLine = true,
                    shape = FabulousCustomShapes.InputField,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Time of day", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Morning", "Afternoon", "Evening", "Anytime").forEach { option ->
                        ChoicePill(option, period == option, { period = option })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title.trim(), period) },
                enabled = title.isNotBlank(),
                shape = FabulousCustomShapes.Button
            ) { Text("Create") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun StepDialog(
    existing: RoutineStepEntity?,
    onDismiss: () -> Unit,
    onDelete: (() -> Unit)? = null,
    onSave: (String, Int) -> Unit
) {
    var title by remember(existing?.id) { mutableStateOf(existing?.title ?: "") }
    var duration by remember(existing?.id) { mutableStateOf((existing?.durationMinutes ?: 5).toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.large,
        title = {
            Text(
                text = if (existing == null) "Add routine step" else "Edit routine step",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(50) },
                    label = { Text("Step description") },
                    singleLine = true,
                    shape = FabulousCustomShapes.InputField,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it.filter(Char::isDigit).take(3) },
                    label = { Text("Duration (minutes)") },
                    singleLine = true,
                    shape = FabulousCustomShapes.InputField,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (onDelete != null) {
                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) { Text("Delete") }
                }
                Button(
                    onClick = { onSave(title.trim(), duration.toIntOrNull()?.coerceIn(0, 240) ?: 5) },
                    enabled = title.isNotBlank(),
                    shape = FabulousCustomShapes.Button
                ) { Text("Save") }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
