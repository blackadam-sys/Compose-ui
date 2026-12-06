package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.HabitEntity
import com.example.ui.components.*
import com.example.ui.theme.FabulousCustomShapes
import com.example.ui.theme.FabulousThemeDefaults
import com.example.util.DateKeys
import com.example.util.ProgressCalculator
import com.example.viewmodel.FabulousViewModel

private val presetHabitIcons = listOf("💧", "🌿", "📖", "✍️", "🧘", "🏃", "☀️", "🌙", "🎯", "🥗")
private val presetCategories = listOf("Wellness", "Movement", "Growth", "Mindfulness", "Focus", "Sleep")

@Composable
fun HabitsScreen(viewModel: FabulousViewModel) {
    val habits by viewModel.habits.collectAsStateWithLifecycle()
    val todayDone by viewModel.todayCompletions.collectAsStateWithLifecycle()
    val allCompletions by viewModel.allCompletions.collectAsStateWithLifecycle()

    var showAdd by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf("All") }

    val doneIds = remember(todayDone) { todayDone.map { it.habitId }.toSet() }
    val today = DateKeys.dayOfWeekIso()
    val dueToday = remember(habits, today) {
        habits.filter { it.repeatDaysCsv.split(",").mapNotNull(String::toIntOrNull).contains(today) }
    }
    val completedToday = dueToday.count { it.id in doneIds }
    val filteredHabits = remember(habits, selectedFilter, today) {
        when (selectedFilter) {
            "Today" -> habits.filter { it.repeatDaysCsv.split(",").mapNotNull(String::toIntOrNull).contains(today) }
            "Daily" -> habits.filter { it.frequency == "Daily" }
            "Weekdays" -> habits.filter { it.frequency == "Weekdays" }
            "Weekends" -> habits.filter { it.frequency == "Weekends" }
            else -> habits
        }
    }

    ResponsiveContentColumn {
        Box(Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("habits_list"),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "YOUR HABITS",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "A rhythm that lasts",
                            style = MaterialTheme.typography.displaySmall
                        )
                        Text(
                            text = "Make it small enough to start, meaningful enough to return to.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                item {
                    SoftCard(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("Today's consistency", style = MaterialTheme.typography.headlineSmall)
                                Text(
                                    text = "$completedToday of ${dueToday.size} scheduled habits done",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${habits.size} active habits in your library",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            ProgressRing(
                                progress = ProgressCalculator.percent(completedToday, dueToday.size) / 100f,
                                size = 94.dp
                            )
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("All", "Today", "Daily", "Weekdays").forEach { filter ->
                            ChoicePill(
                                text = filter,
                                selected = selectedFilter == filter,
                                onClick = { selectedFilter = filter }
                            )
                        }
                    }
                }

                if (filteredHabits.isEmpty()) {
                    item {
                        EmptyCard(
                            title = if (habits.isEmpty()) "Start with one small habit" else "No habits match this filter",
                            text = "Choose something gentle and repeatable that fits right into your day.",
                            action = "Create a habit",
                            onClick = { showAdd = true }
                        )
                    }
                } else {
                    items(filteredHabits, key = { it.id }) { habit ->
                        val current = ProgressCalculator.streak(allCompletions, habit.id)
                        val best = ProgressCalculator.bestStreak(allCompletions, habit.id)
                        HabitItemCard(
                            habit = habit,
                            done = habit.id in doneIds,
                            currentStreak = current,
                            bestStreak = best,
                            onToggle = { checked -> viewModel.toggleHabit(habit.id, checked) },
                            onArchive = { viewModel.archiveHabit(habit.id) }
                        )
                    }
                }

                item {
                    SoftCard(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)) {
                        Text("A gentle note on consistency", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Missing a day doesn't erase your growth. Your streak is a compass, never a judgment. Begin again whenever you're ready.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            ExtendedFloatingActionButton(
                onClick = { showAdd = true },
                icon = { Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.content_desc_add_habit)) },
                text = { Text("New habit") },
                shape = FabulousCustomShapes.Button,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp)
                    .testTag("add_habit_fab")
            )
        }
    }

    if (showAdd) {
        AddHabitDialog(
            onDismiss = { showAdd = false },
            onSave = { title, category, icon, days ->
                viewModel.addHabit(title, category, icon, days)
                showAdd = false
            }
        )
    }
}

@Composable
private fun HabitItemCard(
    habit: HabitEntity,
    done: Boolean,
    currentStreak: Int,
    bestStreak: Int,
    onToggle: (Boolean) -> Unit,
    onArchive: () -> Unit
) {
    val extended = FabulousThemeDefaults.extendedColors
    val cardColor by animateColorAsState(
        targetValue = if (done) {
            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.42f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        label = "habitCardBg"
    )
    SoftCard(containerColor = cardColor, onClick = { onToggle(!done) }) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(habit.icon, style = MaterialTheme.typography.headlineSmall)
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = habit.title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None
                )
                Text(
                    text = "${habit.category} · ${habit.frequency}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            FabulousCheckCircle(
                checked = done,
                onCheckedChange = onToggle,
                description = "Toggle ${habit.title}"
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = FabulousCustomShapes.Pill,
                color = extended.streakContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = extended.streakAmber,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "$currentStreak day streak · best $bestStreak",
                        style = MaterialTheme.typography.labelSmall,
                        color = extended.streakAmber,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            IconButton(
                onClick = onArchive,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Archive,
                    contentDescription = stringResource(R.string.content_desc_archive_habit),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddHabitDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Wellness") }
    var icon by remember { mutableStateOf("🌱") }
    var schedule by remember { mutableStateOf("Daily") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.large,
        title = { Text("Create a habit", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(48) },
                    label = { Text("Habit name") },
                    placeholder = { Text("e.g. Stretch for 5 minutes") },
                    singleLine = true,
                    shape = FabulousCustomShapes.InputField,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_habit_title_input")
                )
                Text("Choose an icon", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presetHabitIcons.forEach { emoji ->
                        FilterChip(
                            selected = icon == emoji,
                            onClick = { icon = emoji },
                            label = { Text(emoji) },
                            shape = CircleShape
                        )
                    }
                }
                Text("Category", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presetCategories.forEach { cat ->
                        ChoicePill(cat, category == cat, { category = cat })
                    }
                }
                Text("Repeat", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Daily", "Weekdays", "Weekends").forEach { option ->
                        ChoicePill(option, schedule == option, { schedule = option })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val days = when (schedule) {
                        "Weekdays" -> "1,2,3,4,5"
                        "Weekends" -> "6,7"
                        else -> "1,2,3,4,5,6,7"
                    }
                    onSave(title.trim(), category, icon, days)
                },
                enabled = title.isNotBlank(),
                shape = FabulousCustomShapes.Button,
                modifier = Modifier.testTag("save_habit_button")
            ) {
                Text("Save habit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
