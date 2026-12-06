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
import com.fabulouslife.app.data.local.HabitEntity
import com.fabulouslife.app.viewmodel.FabulousViewModel
import com.fabulouslife.app.ui.components.*
import com.fabulouslife.app.util.ProgressCalculator
import kotlinx.coroutines.launch

@Composable
fun HabitsScreen(viewModel: FabulousViewModel) {
    val habits by viewModel.habits.collectAsState()
    val todayDone by viewModel.todayCompletions.collectAsState()
    val allCompletions by viewModel.allCompletions.collectAsState()
    val scope = rememberCoroutineScope()
    var showAdd by remember { mutableStateOf(false) }
    val doneIds = todayDone.map { it.habitId }.toSet()
    val today = java.time.LocalDate.now().dayOfWeek.value
    val dueToday = habits.filter { it.repeatDaysCsv.split(",").mapNotNull(String::toIntOrNull).contains(today) }
    val completedToday = dueToday.count { it.id in doneIds }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Column {
                Text("YOUR HABITS", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text("A rhythm that lasts", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("Make it small enough to start, meaningful enough to return to.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            SoftCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Today's consistency", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("$completedToday of ${dueToday.size} habits", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    ProgressRing(ProgressCalculator.percent(completedToday, dueToday.size) / 100f, size = 88.dp)
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Your habits", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text("Track what you choose to practise", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                FilledTonalButton(onClick = { showAdd = true }) { Text("+ Add") }
            }
        }
        if (habits.isEmpty()) item { EmptyCard("Start with one habit", "Choose something small and repeatable.", "Create your first habit", { showAdd = true }) }
        items(habits, key = { it.id }) { habit ->
            val current = ProgressCalculator.streak(allCompletions, habit.id)
            val best = ProgressCalculator.bestStreak(allCompletions, habit.id)
            HabitCard(
                habit = habit,
                done = habit.id in doneIds,
                currentStreak = current,
                bestStreak = best,
                onToggle = { checked -> scope.launch { viewModel.toggleHabit(habit.id, checked) } },
                onArchive = { scope.launch { viewModel.archiveHabit(habit.id) } }
            )
        }
        item {
            SoftCard {
                Text("A note on consistency", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("Missing a day doesn't erase your progress. Your streak is a helpful signal, not a score of your worth. Pick up again when you're ready.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    if (showAdd) AddHabitDialog(onDismiss = { showAdd = false }) { title, category, icon, days ->
        scope.launch { viewModel.addHabit(title, category, icon, days) }
        showAdd = false
    }
}

@Composable
private fun HabitCard(habit: HabitEntity, done: Boolean, currentStreak: Int, bestStreak: Int, onToggle: (Boolean) -> Unit, onArchive: () -> Unit) {
    SoftCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(habit.icon, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(habit.title, fontWeight = FontWeight.SemiBold)
                Text("${habit.category} · ${habit.frequency}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("🔥 $currentStreak day streak  ·  best $bestStreak", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            Checkbox(checked = done, onCheckedChange = onToggle)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onArchive) { Text("Archive") }
        }
    }
}

@Composable
private fun AddHabitDialog(onDismiss: () -> Unit, onSave: (String, String, String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Wellness") }
    var icon by remember { mutableStateOf("🌱") }
    var schedule by remember { mutableStateOf("Daily") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create a habit") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(title, { title = it.take(48) }, label = { Text("Habit name") }, singleLine = true)
                OutlinedTextField(category, { category = it.take(24) }, label = { Text("Category") }, singleLine = true)
                OutlinedTextField(icon, { icon = it.take(4) }, label = { Text("Icon or emoji") }, singleLine = true)
                Text("Repeat", style = MaterialTheme.typography.labelLarge)
                listOf("Daily", "Weekdays", "Weekends").forEach { option ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = schedule == option, onClick = { schedule = option })
                        Text(option)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val days = when (schedule) { "Weekdays" -> "1,2,3,4,5"; "Weekends" -> "6,7"; else -> "1,2,3,4,5,6,7" }
                onSave(title.trim(), category.trim().ifBlank { "Personal" }, icon.ifBlank { "🌱" }, days)
            }, enabled = title.isNotBlank()) { Text("Save habit") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
