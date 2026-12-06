package com.fabulouslife.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fabulouslife.app.data.local.RoutineEntity
import com.fabulouslife.app.data.local.RoutineStepEntity
import com.fabulouslife.app.viewmodel.FabulousViewModel
import com.fabulouslife.app.ui.components.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun RoutinesScreen(viewModel: FabulousViewModel, onBack: () -> Unit) {
    val routines by viewModel.routines.collectAsState()
    val steps by viewModel.routineSteps.collectAsState()
    val completed by viewModel.todayRoutineCompletions.collectAsState()
    val doneIds = completed.map { it.stepId }.toSet()
    val scope = rememberCoroutineScope()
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

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            TextButton(onClick = onBack) { Text("← Home") }
            Text("DAILY RHYTHM", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text("Routines that fit real life", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Build a repeatable flow, then adjust it as your day changes.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            PrimaryButton("+ Create a routine", { showAddRoutine = true }, Modifier.fillMaxWidth())
        }
        items(routines, key = { it.id }) { routine ->
            val routineSteps = steps.filter { it.routineId == routine.id }.sortedBy { it.sortOrder }
            val done = routineSteps.count { it.id in doneIds }
            val isRunning = timerRunning && activeRoutineId == routine.id
            val isPaused = !timerRunning && activeRoutineId == routine.id && remainingSeconds > 0
            SoftCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(routine.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        Text("${routine.period} · $done/${routineSteps.size} steps · ${routineSteps.sumOf { it.durationMinutes }} min", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = {
                        if (isRunning) timerRunning = false else {
                            if (!isPaused || activeRoutineId != routine.id) {
                                activeRoutineId = routine.id
                                remainingSeconds = (routineSteps.sumOf { it.durationMinutes } * 60).coerceAtLeast(60)
                            }
                            timerRunning = true
                        }
                    }) { Text(if (isRunning) "Pause" else if (isPaused) "Resume" else "Start") }
                }
                if (isRunning) {
                    Text("Routine timer · ${remainingSeconds / 60}:${(remainingSeconds % 60).toString().padStart(2, '0')}", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                    LinearProgressIndicator(progress = { if (routineSteps.sumOf { it.durationMinutes } <= 0) 0f else 1f - remainingSeconds.toFloat() / (routineSteps.sumOf { it.durationMinutes } * 60).coerceAtLeast(60) }, modifier = Modifier.fillMaxWidth())
                }
                Spacer(Modifier.height(8.dp))
                routineSteps.forEachIndexed { index, step ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = step.id in doneIds, onCheckedChange = { check -> scope.launch { viewModel.toggleRoutineStep(step.id, check) } })
                        Column(Modifier.weight(1f)) {
                            Text(step.title, fontWeight = FontWeight.Medium)
                            Text("${step.durationMinutes} min", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        TextButton(onClick = { editingStep = step }) { Text("Edit") }
                        TextButton(onClick = {
                            val list = routineSteps.toMutableList()
                            if (index > 0) {
                                val selected = list.removeAt(index)
                                list.add(index - 1, selected)
                                scope.launch { viewModel.reorderRoutineSteps(list) }
                            }
                        }, enabled = index > 0) { Text("↑") }
                        TextButton(onClick = {
                            val list = routineSteps.toMutableList()
                            if (index < list.lastIndex) {
                                val selected = list.removeAt(index)
                                list.add(index + 1, selected)
                                scope.launch { viewModel.reorderRoutineSteps(list) }
                            }
                        }, enabled = index < routineSteps.lastIndex) { Text("↓") }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = { addStepTo = routine.id }) { Text("+ Add step") }
                    TextButton(onClick = {
                        scope.launch { viewModel.deleteRoutine(routine.id) }
                        if (activeRoutineId == routine.id) { timerRunning = false; activeRoutineId = null }
                    }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("Delete routine") }
                }
            }
        }
        item {
            SoftCard {
                Text("Reminders", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("Your daily reminder can help you remember to return to a routine. Manage its time and notification access from Profile.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    if (showAddRoutine) RoutineDialog(onDismiss = { showAddRoutine = false }) { title, period ->
        scope.launch { viewModel.addRoutine(title, period) }
        showAddRoutine = false
    }
    if (addStepTo != null) StepDialog(null, onDismiss = { addStepTo = null }) { title, minutes ->
        scope.launch { viewModel.addRoutineStep(addStepTo!!, title, minutes) }
        addStepTo = null
    }
    if (editingStep != null) StepDialog(editingStep, onDismiss = { editingStep = null }, onDelete = {
        scope.launch { viewModel.deleteRoutineStep(editingStep!!.id) }
        editingStep = null
    }) { title, minutes ->
        scope.launch { viewModel.updateRoutineStep(editingStep!!.copy(title = title, durationMinutes = minutes)) }
        editingStep = null
    }
}

@Composable
private fun RoutineDialog(onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var period by remember { mutableStateOf("Morning") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Create routine") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(title, { title = it.take(40) }, label = { Text("Routine name") }, singleLine = true)
            listOf("Morning", "Afternoon", "Evening", "Anytime").forEach { option ->
                Row(verticalAlignment = Alignment.CenterVertically) { RadioButton(selected = period == option, onClick = { period = option }); Text(option) }
            }
        }
    }, confirmButton = { TextButton(onClick = { onSave(title.trim(), period) }, enabled = title.isNotBlank()) { Text("Create") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}

@Composable
private fun StepDialog(existing: RoutineStepEntity?, onDismiss: () -> Unit, onDelete: (() -> Unit)? = null, onSave: (String, Int) -> Unit) {
    var title by remember(existing?.id) { mutableStateOf(existing?.title ?: "") }
    var duration by remember(existing?.id) { mutableStateOf((existing?.durationMinutes ?: 5).toString()) }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (existing == null) "Add routine step" else "Edit routine step") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(title, { title = it.take(50) }, label = { Text("Step") }, singleLine = true)
            OutlinedTextField(duration, { duration = it.filter(Char::isDigit).take(3) }, label = { Text("Duration in minutes") }, singleLine = true)
        }
    }, confirmButton = { Row {
        if (onDelete != null) TextButton(onClick = onDelete, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("Delete") }
        TextButton(onClick = { onSave(title.trim(), duration.toIntOrNull()?.coerceIn(0, 240) ?: 5) }, enabled = title.isNotBlank()) { Text("Save") }
    } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}
