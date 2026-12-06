package com.fabulouslife.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fabulouslife.app.viewmodel.FabulousViewModel
import com.fabulouslife.app.ui.components.*
import com.fabulouslife.app.util.ProgressCalculator

@Composable
fun AnalyticsScreen(viewModel: FabulousViewModel, onBack: () -> Unit) {
    val habits by viewModel.habits.collectAsState()
    val completions by viewModel.allCompletions.collectAsState()
    val progress by viewModel.journeyProgress.collectAsState()
    val moods by viewModel.moodRecords.collectAsState()
    val sessions by viewModel.wellnessSessions.collectAsState()
    val achievements by viewModel.achievements.collectAsState()
    val total = completions.size
    val uniqueDays = ProgressCalculator.uniqueActiveDays(completions)
    val bestStreak = habits.maxOfOrNull { ProgressCalculator.bestStreak(completions, it.id) } ?: 0
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            TextButton(onClick = onBack) { Text("← Profile") }
            Text("YOUR PROGRESS", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text("Look how far you've come", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("A snapshot of the effort you've actually logged.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("$total", "Habit check-ins", Modifier.weight(1f))
                StatCard("$uniqueDays", "Active days", Modifier.weight(1f))
                StatCard("$bestStreak", "Best streak", Modifier.weight(1f))
            }
        }
        item {
            SoftCard {
                Text("Last seven days", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Text("Daily habit completions", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(8.dp))
                WeeklyBarChart(ProgressCalculator.lastSevenDays(completions))
            }
        }
        item {
            SoftCard {
                Text("This month", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Text("Days when you logged at least one habit", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                MonthCalendar(completions.map { it.completedOn }.toSet())
            }
        }
        item {
            SoftCard {
                Text("Your personal development", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("${progress.sumOf { it.completedDays }} journey lessons completed", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${progress.count { it.isCompleted }} journeys completed", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${moods.size} mood check-ins · ${sessions.size} wellness sessions", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item { SectionTitle("Milestones", "Rewards for progress, never perfection") }
        items(achievements, key = { it.id }) { item ->
            SoftCard {
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Text(if (item.isUnlocked) "🏅" else "✧", style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(item.title, fontWeight = FontWeight.SemiBold)
                        Text(item.description, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(progress = { if (item.target <= 0) 0f else (item.progress.toFloat() / item.target).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
                        Text(if (item.isUnlocked) "Unlocked" else "${item.progress} of ${item.target}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    SoftCard(modifier) {
        Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}


@Composable
private fun MonthCalendar(activeDateKeys: Set<String>) {
    val today = java.time.LocalDate.now()
    val first = today.withDayOfMonth(1)
    val count = today.lengthOfMonth()
    val cells: List<Int?> = List(first.dayOfWeek.value - 1) { null } + (1..count).map { it }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        listOf("M", "T", "W", "T", "F", "S", "S").forEach { Text(it, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
    cells.chunked(7).forEach { week ->
        Row(Modifier.fillMaxWidth()) {
            (week + List(7 - week.size) { null }).forEach { day ->
                val key = day?.let { today.withDayOfMonth(it).toString() }
                val active = key != null && key in activeDateKeys
                Box(Modifier.weight(1f).padding(vertical = 3.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
                    Surface(shape = RoundedCornerShape(10.dp), color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface) {
                        Box(Modifier.size(30.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
                            if (day != null) Text(day.toString(), style = MaterialTheme.typography.labelSmall, color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
    }
}
