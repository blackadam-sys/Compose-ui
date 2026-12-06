package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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

@Composable
fun HomeScreen(
    viewModel: FabulousViewModel,
    onOpenJourneys: () -> Unit,
    onOpenHabits: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenRoutines: () -> Unit
) {
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val habits by viewModel.habits.collectAsStateWithLifecycle()
    val allCompletions by viewModel.allCompletions.collectAsStateWithLifecycle()
    val todayCompletions by viewModel.todayCompletions.collectAsStateWithLifecycle()
    val routines by viewModel.routines.collectAsStateWithLifecycle()
    val steps by viewModel.routineSteps.collectAsStateWithLifecycle()
    val routineDone by viewModel.todayRoutineCompletions.collectAsStateWithLifecycle()
    val journeyProgress by viewModel.journeyProgress.collectAsStateWithLifecycle()

    val dayOfWeek = DateKeys.dayOfWeekIso()
    val scheduledHabits = remember(habits, dayOfWeek) {
        habits.filter { habit ->
            habit.repeatDaysCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.contains(dayOfWeek)
        }
    }
    val completedIds = remember(todayCompletions) { todayCompletions.map { it.habitId }.toSet() }
    val scheduledDoneCount = scheduledHabits.count { it.id in completedIds }
    val progress = ProgressCalculator.percent(scheduledDoneCount, scheduledHabits.size)
    val bestActiveStreak = remember(habits, allCompletions) {
        habits.maxOfOrNull { ProgressCalculator.streak(allCompletions, it.id) } ?: 0
    }
    val name = profile?.name?.ifBlank { "Friend" } ?: "Friend"
    val greeting = when (DateKeys.currentHour()) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..21 -> "Good evening"
        else -> "Welcome back"
    }
    val motivation = remember {
        listOf(
            "You don't need a perfect day to make meaningful progress.",
            "A small step, repeated with care, can change your whole rhythm.",
            "Progress is allowed to be quiet. Keep showing up for yourself.",
            "Make today a little kinder, a little clearer, and a little more yours."
        )[DateKeys.dayOfYear() % 4]
    }
    val extended = FabulousThemeDefaults.extendedColors

    ResponsiveContentColumn {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("home_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                IllustratedHeroCard(
                    imageRes = R.drawable.img_hero_sunrise_1796577747364,
                    contentDescription = stringResource(R.string.content_desc_sunrise_banner),
                    eyebrow = DateKeys.readableToday(),
                    title = "$greeting, $name",
                    subtitle = "Make a little room for what matters most today.",
                    height = 208.dp,
                    badge = {
                        Surface(
                            shape = FabulousCustomShapes.Pill,
                            color = extended.streakContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = extended.streakAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "$bestActiveStreak d",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extended.streakAmber,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                )
            }

            item {
                SoftCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        ProgressRing(
                            progress = progress / 100f,
                            size = 114.dp,
                            label = "today"
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Today's rhythm",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = "$scheduledDoneCount of ${scheduledHabits.size} habits completed",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            LinearProgressIndicator(
                                progress = { progress / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(FabulousCustomShapes.Pill),
                                color = MaterialTheme.colorScheme.tertiary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                            Text(
                                text = if (progress == 100 && scheduledHabits.isNotEmpty()) {
                                    "Beautifully done. Pause and take it in."
                                } else {
                                    "Every small ritual counts."
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            item {
                SoftCard(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "DAILY THOUGHT",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = motivation,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            item {
                SectionTitle(
                    title = "Today's rituals",
                    subtitle = "Small intentional steps that build momentum",
                    action = {
                        TextButton(
                            onClick = onOpenHabits,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("home_all_habits_button")
                        ) {
                            Text("All habits")
                        }
                    }
                )
            }

            if (scheduledHabits.isEmpty()) {
                item {
                    EmptyCard(
                        title = "A quiet space to begin",
                        text = "Add a simple habit that feels energizing for your day.",
                        action = "Create a habit",
                        onClick = onOpenHabits
                    )
                }
            } else {
                items(scheduledHabits.take(5), key = { "habit-${it.id}" }) { habit ->
                    HomeHabitRow(
                        habit = habit,
                        done = habit.id in completedIds,
                        streak = ProgressCalculator.streak(allCompletions, habit.id),
                        onToggle = { checked -> viewModel.toggleHabit(habit.id, checked) }
                    )
                }
            }

            item {
                SectionTitle(
                    title = "Daily routines",
                    subtitle = "Gentle anchors for morning, afternoon & night",
                    action = {
                        TextButton(
                            onClick = onOpenRoutines,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("home_manage_routines_button")
                        ) {
                            Text("Manage")
                        }
                    }
                )
            }

            if (routines.isEmpty()) {
                item {
                    EmptyCard(
                        title = "No routines yet",
                        text = "Craft a morning, afternoon, or evening routine to anchor your day.",
                        action = "Create a routine",
                        onClick = onOpenRoutines
                    )
                }
            } else {
                items(routines, key = { "routine-${it.id}" }) { routine ->
                    val routineSteps = steps.filter { it.routineId == routine.id }.sortedBy { it.sortOrder }
                    val doneIds = routineDone.map { it.stepId }.toSet()
                    val doneCount = routineSteps.count { it.id in doneIds }
                    val routinePct = ProgressCalculator.percent(doneCount, routineSteps.size)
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
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = periodIcon,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Column(Modifier.weight(1f)) {
                                Text(routine.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${routine.period} · $doneCount/${routineSteps.size} complete",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = FabulousCustomShapes.Pill,
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Text(
                                    text = "$routinePct%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        routineSteps.forEach { step ->
                            val isStepDone = step.id in doneIds
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FabulousCheckCircle(
                                    checked = isStepDone,
                                    onCheckedChange = { checked -> viewModel.toggleRoutineStep(step.id, checked) },
                                    description = "Toggle routine step ${step.title}",
                                    checkedColor = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = step.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    textDecoration = if (isStepDone) TextDecoration.LineThrough else TextDecoration.None,
                                    color = if (isStepDone) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                if (step.durationMinutes > 0) {
                                    Text(
                                        text = "${step.durationMinutes}m",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                val activeJourney = journeyProgress.firstOrNull { !it.isCompleted }
                SoftCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Explore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "YOUR NEXT CHAPTER",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = activeJourney?.title ?: "Choose a journey that speaks to you",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (activeJourney == null) {
                            "Guided, practical lessons for the person you're becoming."
                        } else {
                            "Day ${activeJourney.currentDay} · ${activeJourney.completedDays} lessons completed"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                    Spacer(Modifier.height(14.dp))
                    PrimaryButton(
                        text = if (activeJourney == null) "Explore journeys" else "Continue journey",
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        onClick = onOpenJourneys,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_explore_journeys_button")
                    )
                }
            }

            item {
                SoftCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Your week, gently measured", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "Completed habits over the past 7 days",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(
                            onClick = onOpenAnalytics,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("home_view_analytics_button")
                        ) {
                            Text("View all")
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    WeeklyBarChart(ProgressCalculator.lastSevenDays(allCompletions))
                }
            }

            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun HomeHabitRow(
    habit: HabitEntity,
    done: Boolean,
    streak: Int,
    onToggle: (Boolean) -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (done) {
            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        label = "habitRowBg"
    )
    SoftCard(
        containerColor = bgColor,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        onClick = { onToggle(!done) }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(habit.icon, style = MaterialTheme.typography.titleLarge)
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = habit.title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (done) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                Text(
                    text = if (streak > 0) "${habit.category} · $streak day streak" else habit.category,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            FabulousCheckCircle(
                checked = done,
                onCheckedChange = onToggle,
                description = "Mark ${habit.title} complete"
            )
        }
    }
}
