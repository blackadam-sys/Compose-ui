package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.*
import com.example.ui.theme.FabulousCustomShapes
import com.example.ui.theme.FabulousThemeDefaults
import com.example.util.DateKeys
import com.example.util.ProgressCalculator
import com.example.viewmodel.FabulousViewModel

@Composable
fun AnalyticsScreen(viewModel: FabulousViewModel, onBack: () -> Unit) {
    BackHandler(onBack = onBack)

    val habits by viewModel.habits.collectAsStateWithLifecycle()
    val completions by viewModel.allCompletions.collectAsStateWithLifecycle()
    val progress by viewModel.journeyProgress.collectAsStateWithLifecycle()
    val moods by viewModel.moodRecords.collectAsStateWithLifecycle()
    val sessions by viewModel.wellnessSessions.collectAsStateWithLifecycle()
    val achievements by viewModel.achievements.collectAsStateWithLifecycle()

    val total = completions.size
    val uniqueDays = ProgressCalculator.uniqueActiveDays(completions)
    val bestStreak = habits.maxOfOrNull { ProgressCalculator.bestStreak(completions, it.id) } ?: 0
    val activeDates = remember(completions) { completions.map { it.completedOn }.toSet() }

    ResponsiveContentColumn {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("analytics_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = onBack,
                        contentPadding = PaddingValues(horizontal = 4.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("analytics_back_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.content_desc_navigate_back)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Back")
                    }
                    Text(
                        text = "YOUR PROGRESS",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Look how far you've come",
                        style = MaterialTheme.typography.displaySmall
                    )
                    Text(
                        text = "A calm snapshot of the effort you've actually logged.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("$total", "Check-ins", Modifier.weight(1f))
                    StatCard("$uniqueDays", "Active days", Modifier.weight(1f))
                    StatCard("$bestStreak", "Best streak", Modifier.weight(1f))
                }
            }

            item {
                SoftCard {
                    Text("Last seven days", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Daily habit completions",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(14.dp))
                    WeeklyBarChart(ProgressCalculator.lastSevenDays(completions))
                }
            }

            item {
                val month = remember { DateKeys.currentMonthCalendar() }
                SoftCard {
                    Text(month.monthTitle, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Highlighted days show when you logged at least one habit",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(14.dp))
                    MonthCalendar(activeDates)
                }
            }

            item {
                SoftCard(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Text("Personal development snapshot", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "${progress.sumOf { it.completedDays }} journey lessons completed · ${progress.count { it.isCompleted }} journeys finished",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "${moods.size} mood check-ins · ${sessions.size} mindful wellness sessions",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                SectionTitle("Milestones", "Celebrations for showing up, never perfection")
            }

            items(achievements, key = { it.id }) { item ->
                val extended = FabulousThemeDefaults.extendedColors
                val ratio = if (item.target <= 0) 0f else (item.progress.toFloat() / item.target).coerceIn(0f, 1f)
                SoftCard(
                    containerColor = if (item.isUnlocked) {
                        extended.streakContainer.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (item.isUnlocked) {
                                extended.streakContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (item.isUnlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = if (item.isUnlocked) extended.streakAmber else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(item.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = if (item.isUnlocked) "Unlocked" else "${item.progress}/${item.target}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (item.isUnlocked) extended.streakAmber else MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                item.description,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Spacer(Modifier.height(2.dp))
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(FabulousCustomShapes.Pill),
                                color = if (item.isUnlocked) extended.streakAmber else MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    SoftCard(modifier = modifier, contentPadding = PaddingValues(16.dp)) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MonthCalendar(activeDateKeys: Set<String>) {
    val month = remember { DateKeys.currentMonthCalendar() }
    val cells: List<Int?> = List(month.leadingEmptyCells) { null } + (1..month.daysInMonth).toList()

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth()) {
            listOf("M", "T", "W", "T", "F", "S", "S").forEach { dayLabel ->
                Text(
                    text = dayLabel,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        cells.chunked(7).forEach { week ->
            val padded = week + List(7 - week.size) { null }
            Row(Modifier.fillMaxWidth()) {
                padded.forEach { day ->
                    val key = day?.let { month.dateKeyForDay(it) }
                    val active = key != null && key in activeDateKeys
                    val isToday = day == month.todayDayOfMonth
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                active -> MaterialTheme.colorScheme.primary
                                isToday -> MaterialTheme.colorScheme.secondaryContainer
                                else -> MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = if (day != null) 0.7f else 0f)
                            },
                            modifier = Modifier
                                .size(34.dp)
                                .then(
                                    if (isToday && !active) {
                                        Modifier.border(
                                            1.5.dp,
                                            MaterialTheme.colorScheme.secondary,
                                            RoundedCornerShape(12.dp)
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (day != null) {
                                    Text(
                                        text = day.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (active || isToday) FontWeight.Bold else FontWeight.Normal,
                                        color = when {
                                            active -> MaterialTheme.colorScheme.onPrimary
                                            isToday -> MaterialTheme.colorScheme.onSecondaryContainer
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
