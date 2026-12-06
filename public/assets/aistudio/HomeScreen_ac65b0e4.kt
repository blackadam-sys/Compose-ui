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
import com.fabulouslife.app.data.local.*
import com.fabulouslife.app.viewmodel.FabulousViewModel
import com.fabulouslife.app.ui.components.*
import com.fabulouslife.app.util.DateKeys
import com.fabulouslife.app.util.ProgressCalculator
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(viewModel: FabulousViewModel, onOpenJourneys: () -> Unit, onOpenHabits: () -> Unit, onOpenAnalytics: () -> Unit, onOpenRoutines: () -> Unit) {
    val profile by viewModel.profile.collectAsState()
    val habits by viewModel.habits.collectAsState()
    val allCompletions by viewModel.allCompletions.collectAsState()
    val todayCompletions by viewModel.todayCompletions.collectAsState()
    val routines by viewModel.routines.collectAsState()
    val steps by viewModel.routineSteps.collectAsState()
    val routineDone by viewModel.todayRoutineCompletions.collectAsState()
    val journeyProgress by viewModel.journeyProgress.collectAsState()
    val scope = rememberCoroutineScope()
    val dayOfWeek = java.time.LocalDate.now().dayOfWeek.value
    val scheduledHabits = habits.filter { habit -> habit.repeatDaysCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.contains(dayOfWeek) }
    val completedIds = todayCompletions.map { it.habitId }.toSet()
    val scheduledDoneCount = scheduledHabits.count { it.id in completedIds }
    val progress = ProgressCalculator.percent(scheduledDoneCount, scheduledHabits.size)
    val name = profile?.name?.ifBlank { "Friend" } ?: "Friend"
    val hour = LocalTime.now().hour
    val greeting = when (hour) { in 5..11 -> "Good morning"; in 12..16 -> "Good afternoon"; in 17..21 -> "Good evening"; else -> "Welcome back" }
    val motivation = listOf(
        "You don't need a perfect day to make meaningful progress.",
        "A small step, repeated with care, can change your whole rhythm.",
        "Progress is allowed to be quiet. Keep showing up for yourself.",
        "Make today a little kinder, a little clearer, and a little more yours."
    )[java.time.LocalDate.now().dayOfYear % 4]

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(DateKeys.readableToday().uppercase(Locale.getDefault()), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("$greeting, $name", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("Make a little room for what matters.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            SoftCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    ProgressRing(progress / 100f, size = 116.dp, label = "today")
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Today's rhythm", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        Text("${scheduledDoneCount} of ${scheduledHabits.size} habits completed", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        LinearProgressIndicator(progress = { progress / 100f }, modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.tertiary)
                        Text(if (progress == 100 && scheduledHabits.isNotEmpty()) "Beautifully done. Take it in." else "Every small action counts.", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
        item {
            SoftCard {
                Text("A thought for today", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(6.dp))
                Text(motivation, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
            }
        }
        item {
            SectionTitle("Today", "A few steps to make the day feel intentional", action = {
                TextButton(onClick = onOpenHabits) { Text("All habits") }
            })
        }
        if (scheduledHabits.isEmpty()) {
            item { EmptyCard("A little space to begin", "Add a habit that feels useful for your day.", "Create a habit", onOpenHabits) }
        } else {
            items(scheduledHabits.take(5), key = { "habit-${it.id}" }) { habit ->
                HabitRow(habit, habit.id in completedIds) { checked -> scope.launch { viewModel.toggleHabit(habit.id, checked) } }
            }
        }
        item {
            SectionTitle("Your daily routines", "A gentle structure for the day", action = {
                TextButton(onClick = onOpenRoutines) { Text("Manage") }
            })
        }
        if (routines.isEmpty()) item { EmptyCard("No routines yet", "Your daily routines will appear here.", "Create a routine", onOpenRoutines) }
        items(routines, key = { "routine-${it.id}" }) { routine ->
            val routineSteps = steps.filter { it.routineId == routine.id }
            val doneIds = routineDone.map { it.stepId }.toSet()
            SoftCard {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(routine.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("${routine.period} · ${routineSteps.count { it.id in doneIds }}/${routineSteps.size} complete", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("${ProgressCalculator.percent(routineSteps.count { it.id in doneIds }, routineSteps.size)}%", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(8.dp))
                routineSteps.forEach { step ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = step.id in doneIds, onCheckedChange = { checked -> scope.launch { viewModel.toggleRoutineStep(step.id, checked) } })
                        Text(step.title, Modifier.weight(1f), color = if (step.id in doneIds) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
                        if (step.durationMinutes > 0) Text("${step.durationMinutes}m", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        item {
            val activeJourney = journeyProgress.firstOrNull { !it.isCompleted }
            SoftCard {
                Text("Your next chapter", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text(activeJourney?.title ?: "Choose a journey that speaks to you", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Text(if (activeJourney == null) "Guided, practical steps for the person you're becoming." else "Day ${activeJourney.currentDay} · ${activeJourney.completedDays} lessons completed", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                PrimaryButton("Explore journeys", onOpenJourneys, Modifier.fillMaxWidth())
            }
        }
        item {
            SoftCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Your week, gently measured", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("Completed habits each day", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = onOpenAnalytics) { Text("View all") }
                }
                Spacer(Modifier.height(10.dp))
                WeeklyBarChart(ProgressCalculator.lastSevenDays(allCompletions))
            }
        }
    }
}

@Composable
private fun HabitRow(habit: HabitEntity, done: Boolean, onCheckedChange: (Boolean) -> Unit) {
    SoftCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(habit.icon, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(habit.title, fontWeight = FontWeight.SemiBold)
                Text(habit.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Checkbox(checked = done, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
fun EmptyCard(title: String, text: String, action: String, onClick: () -> Unit) {
    SoftCard {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onClick) { Text(action) }
    }
}
