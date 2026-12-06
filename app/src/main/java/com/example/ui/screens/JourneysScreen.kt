package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.JourneyEntity
import com.example.data.local.JourneyProgressEntity
import com.example.ui.components.*
import com.example.ui.theme.FabulousCustomShapes
import com.example.viewmodel.FabulousViewModel

@Composable
fun JourneysScreen(viewModel: FabulousViewModel) {
    val journeys by viewModel.journeys.collectAsStateWithLifecycle()
    val progress by viewModel.journeyProgress.collectAsStateWithLifecycle()
    var expandedId by remember { mutableStateOf<String?>(null) }

    val completedLessons = progress.sumOf { it.completedDays }

    ResponsiveContentColumn {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("journeys_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                IllustratedHeroCard(
                    imageRes = R.drawable.img_journey_mountains_1796577749973,
                    contentDescription = stringResource(R.string.content_desc_journey_banner),
                    eyebrow = "GUIDED GROWTH",
                    title = "Choose your next chapter",
                    subtitle = "Small lessons, practical actions, and space to grow at your own pace.",
                    height = 196.dp,
                    badge = {
                        Surface(
                            shape = FabulousCustomShapes.Pill,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                        ) {
                            Text(
                                text = "$completedLessons lessons",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                )
            }

            items(journeys, key = { it.id }) { journey ->
                val state = progress.firstOrNull { it.journeyId == journey.id }
                JourneyCard(
                    journey = journey,
                    state = state,
                    expanded = expandedId == journey.id,
                    onExpand = { expandedId = if (expandedId == journey.id) null else journey.id },
                    onComplete = { viewModel.startOrAdvanceJourney(journey) }
                )
            }

            item {
                SoftCard(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Text("Your pace is the right pace", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "These journeys are invitations, never deadlines. Return whenever you want a fresh spark.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun JourneyCard(
    journey: JourneyEntity,
    state: JourneyProgressEntity?,
    expanded: Boolean,
    onExpand: () -> Unit,
    onComplete: () -> Unit
) {
    val completed = state?.completedDays ?: 0
    val percent = if (journey.durationDays == 0) 0 else completed * 100 / journey.durationDays
    val isComplete = state?.isCompleted == true

    SoftCard(
        containerColor = if (isComplete) {
            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        onClick = onExpand
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = if (isComplete) {
                    MaterialTheme.colorScheme.tertiaryContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isComplete) Icons.Rounded.CheckCircle else Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = if (isComplete) {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        }
                    )
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(journey.title, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "${journey.durationDays} days · ${journey.description}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (expanded) "Collapse details" else "Expand details",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(14.dp))
        LinearProgressIndicator(
            progress = { (percent / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(FabulousCustomShapes.Pill),
            color = if (isComplete) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = when {
                    state == null -> "Not started"
                    state.isCompleted -> "Journey complete"
                    else -> "Day ${state.currentDay} of ${journey.durationDays}"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "$percent%",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier.padding(top = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                val day = (state?.currentDay ?: 1).coerceIn(1, journey.durationDays)
                Surface(
                    shape = FabulousCustomShapes.CompactCard,
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "DAY $day PRACTICE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = lessonFor(journey.id, day),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                Surface(
                    shape = FabulousCustomShapes.CompactCard,
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "TRY THIS TODAY",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = activityFor(journey.id),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                PrimaryButton(
                    text = when {
                        isComplete -> "Journey completed"
                        state == null -> "Begin journey"
                        else -> "Complete day $day"
                    },
                    onClick = onComplete,
                    enabled = !isComplete,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private fun lessonFor(id: String, day: Int): String = when (id) {
    "morning" -> listOf(
        "Begin by noticing how you feel when you wake.",
        "Add one glass of water before checking your phone.",
        "Give your body two minutes of gentle movement.",
        "Write one clear intention for the day."
    )[(day - 1) % 4]
    "sleep" -> listOf(
        "Notice what helps your mind feel settled at night.",
        "Choose a consistent cue to begin winding down.",
        "Dim your space and step away from late screens."
    )[(day - 1) % 3]
    "focus" -> listOf(
        "Choose one task that deserves your best attention.",
        "Work in a short, distraction-light focus block.",
        "Take a real pause before starting the next task."
    )[(day - 1) % 3]
    "digital" -> listOf(
        "Notice which app pulls your attention most often.",
        "Create one phone-free pocket in your day.",
        "Move one distracting app off your home screen."
    )[(day - 1) % 3]
    "mindful" -> listOf(
        "Notice one ordinary moment without rushing through it.",
        "Take five slow breaths before changing tasks.",
        "Pay attention to one thing you can see, hear, and feel."
    )[(day - 1) % 3]
    "confidence" -> listOf(
        "Keep one small promise to yourself today.",
        "Name a quiet strength you used recently.",
        "Try one meaningful thing before waiting to feel ready."
    )[(day - 1) % 3]
    else -> listOf(
        "Pick one action that matters and make it easy to start.",
        "Anchor a small habit right after something you already do.",
        "Reflect on what made it easier to follow through today."
    )[(day - 1) % 3]
}

private fun activityFor(id: String): String = when (id) {
    "morning" -> "Prepare one small thing tonight that makes tomorrow morning feel lighter."
    "sleep" -> "Create a 15-minute wind-down cue and repeat it tonight."
    "focus" -> "Write one priority, set a 20-minute timer, and begin with the first tiny step."
    "digital" -> "Keep your phone in another room for one meal or one focused block."
    "mindful" -> "Take a one-minute pause and describe the present moment in three words."
    "confidence" -> "Write down one small action you took even when it felt slightly uncomfortable."
    else -> "Choose a tiny action that takes less than five minutes and complete it today."
}
