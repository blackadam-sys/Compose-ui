package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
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
import com.example.viewmodel.FabulousViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WellnessScreen(viewModel: FabulousViewModel) {
    val moods by viewModel.moodRecords.collectAsStateWithLifecycle()
    val entries by viewModel.journalEntries.collectAsStateWithLifecycle()
    val sessions by viewModel.wellnessSessions.collectAsStateWithLifecycle()

    var mode by remember { mutableStateOf("Breathing") }
    var showMood by remember { mutableStateOf(false) }
    var showReflection by remember { mutableStateOf(false) }

    ResponsiveContentColumn {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("wellness_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                IllustratedHeroCard(
                    imageRes = R.drawable.img_wellness_sanctuary_1796577771697,
                    contentDescription = stringResource(R.string.content_desc_wellness_banner),
                    eyebrow = "WELLNESS SANCTUARY",
                    title = "Come back to yourself",
                    subtitle = "A few quiet minutes of breath or reflection can gently reset your whole day.",
                    height = 196.dp
                )
            }

            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    listOf("Breathing", "Meditation").forEachIndexed { index, name ->
                        SegmentedButton(
                            selected = mode == name,
                            onClick = { mode = name },
                            shape = SegmentedButtonDefaults.itemShape(index, 2),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(name, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            item {
                if (mode == "Breathing") {
                    BreathingCard(
                        onSessionComplete = { seconds -> viewModel.saveWellnessSession("Breathing", seconds) }
                    )
                } else {
                    MeditationCard(
                        onSessionComplete = { seconds -> viewModel.saveWellnessSession("Meditation", seconds) }
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SoftCard(
                        modifier = Modifier.weight(1f),
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                        onClick = { showMood = true }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mood,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text("Mood check-in", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Name how you feel without judgment.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Log mood →",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    SoftCard(
                        modifier = Modifier.weight(1f),
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        onClick = { showReflection = true }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EditNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text("Reflection", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Capture one small win or insight.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Write entry →",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            item {
                SectionTitle("Recent check-ins", "Your private on-device wellness journal")
            }

            if (moods.isEmpty() && entries.isEmpty() && sessions.isEmpty()) {
                item {
                    EmptyCard(
                        title = "Your quiet space is ready",
                        text = "Mood check-ins, reflections, and completed breathing or meditation sessions appear here.",
                        action = "Add a mood check-in",
                        onClick = { showMood = true }
                    )
                }
            } else {
                items(moods.take(3), key = { "mood-${it.id}" }) { mood ->
                    SoftCard {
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
                                    Text(moodEmoji(mood.mood), style = MaterialTheme.typography.headlineSmall)
                                }
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(mood.mood, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        mood.dateKey,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                val detail = mood.note.ifBlank { mood.emotionLabelsCsv }
                                if (detail.isNotBlank()) {
                                    Text(
                                        detail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                items(sessions.take(3), key = { "session-${it.id}" }) { session ->
                    SoftCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Rounded.SelfImprovement,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                            }
                            Column {
                                Text("${session.kind} session", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${(session.durationSeconds / 60).coerceAtLeast(1)} min · ${DateKeys.formatTimestamp(session.startedAt)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                items(entries.take(3), key = { "entry-${it.id}" }) { entry ->
                    SoftCard(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                        Text(
                            text = entry.prompt,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = entry.response,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = entry.dateKey,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                SoftCard(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Text("A gentle reminder", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "These activities support everyday calm and mindfulness. They aren't a medical diagnosis or a substitute for professional care.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showMood) {
        MoodDialog(
            onDismiss = { showMood = false },
            onSave = { mood, tags, note ->
                viewModel.saveMood(mood, tags, note)
                showMood = false
            }
        )
    }

    if (showReflection) {
        ReflectionDialog(
            onDismiss = { showReflection = false },
            onSave = { prompt, response ->
                viewModel.saveReflection(prompt, response)
                showReflection = false
            }
        )
    }
}

@Composable
private fun BreathingCard(onSessionComplete: (Int) -> Unit) {
    var running by remember { mutableStateOf(false) }
    var seconds by remember { mutableIntStateOf(120) }
    var total by remember { mutableIntStateOf(120) }
    var elapsed by remember { mutableIntStateOf(0) }

    val phase = elapsed % 16
    val instruction = when (phase) {
        in 0..3 -> "Breathe in"
        in 4..7 -> "Hold softly"
        in 8..11 -> "Breathe out"
        else -> "Rest"
    }
    val outerScale by animateFloatAsState(
        targetValue = if (running && phase < 8) 1.15f else 0.96f,
        animationSpec = tween(1100),
        label = "breathOuter"
    )
    val innerScale by animateFloatAsState(
        targetValue = if (running && phase < 8) 1.08f else 0.92f,
        animationSpec = tween(1100),
        label = "breathInner"
    )

    LaunchedEffect(running) {
        while (running && seconds > 0) {
            delay(1_000)
            seconds--
            elapsed++
        }
        if (running && seconds == 0) {
            running = false
            onSessionComplete(total)
        }
    }

    val extended = FabulousThemeDefaults.extendedColors

    SoftCard {
        Text("Box breathing", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(4.dp))
        Text(
            "A steady 4-4-4-4 rhythm. Keep it effortless; return to natural breathing anytime.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(196.dp)
                    .scale(outerScale)
                    .clip(CircleShape)
                    .background(extended.wellnessGlow)
            )
            Surface(
                modifier = Modifier
                    .size(152.dp)
                    .scale(innerScale),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.tertiaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (running) instruction else "Ready?",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
        ) {
            listOf(60, 120, 300).forEach { duration ->
                ChoicePill(
                    text = "${duration / 60} min",
                    selected = total == duration,
                    onClick = {
                        if (!running) {
                            total = duration
                            seconds = duration
                            elapsed = 0
                        }
                    }
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        PrimaryButton(
            text = when {
                running -> "Pause breathing"
                seconds == total -> "Start breathing"
                seconds == 0 -> "Begin again"
                else -> "Resume"
            },
            icon = if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            onClick = {
                if (seconds == 0) {
                    seconds = total
                    elapsed = 0
                }
                running = !running
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("breathing_toggle_button")
        )
    }
}

@Composable
private fun MeditationCard(onSessionComplete: (Int) -> Unit) {
    var running by remember { mutableStateOf(false) }
    var selectedMinutes by remember { mutableIntStateOf(5) }
    var remaining by remember { mutableIntStateOf(300) }
    val total = selectedMinutes * 60

    LaunchedEffect(running) {
        while (running && remaining > 0) {
            delay(1_000)
            remaining--
        }
        if (running && remaining == 0) {
            running = false
            onSessionComplete(total)
        }
    }

    SoftCard {
        Text("Quiet meditation", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(4.dp))
        Text(
            "Sit comfortably and let your attention rest gently on your breath. Whenever your thoughts wander, kindly begin again.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))
        Text(
            text = "${remaining / 60}:${(remaining % 60).toString().padStart(2, '0')}",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.displayLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(16.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            modifier = Modifier.fillMaxWidth()
        ) {
            listOf(3, 5, 10, 15).forEach { minutes ->
                ChoicePill(
                    text = "$minutes min",
                    selected = selectedMinutes == minutes,
                    onClick = {
                        if (!running) {
                            selectedMinutes = minutes
                            remaining = minutes * 60
                        }
                    }
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        PrimaryButton(
            text = if (running) "Pause session" else "Start meditation",
            icon = if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            onClick = {
                if (remaining == 0) remaining = total
                running = !running
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("meditation_toggle_button")
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MoodDialog(onDismiss: () -> Unit, onSave: (String, String, String) -> Unit) {
    var mood by remember { mutableStateOf("Good") }
    var note by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf(setOf<String>()) }
    val moods = listOf("Great", "Good", "Okay", "Low", "Stressed")
    val labels = listOf("Calm", "Focused", "Tired", "Grateful", "Overwhelmed", "Hopeful")

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.large,
        title = { Text("Mood check-in", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    moods.forEach { option ->
                        ChoicePill("${moodEmoji(option)} $option", mood == option, { mood = option })
                    }
                }
                Text("What else is present?", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    labels.forEach { label ->
                        ChoicePill(
                            text = label,
                            selected = label in tags,
                            onClick = { tags = if (label in tags) tags - label else tags + label }
                        )
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(500) },
                    label = { Text("A note (optional)") },
                    minLines = 2,
                    shape = FabulousCustomShapes.InputField,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(mood, tags.joinToString(", "), note.trim()) },
                shape = FabulousCustomShapes.Button
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun ReflectionDialog(onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var prompt by remember { mutableStateOf("What went well today?") }
    var response by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.large,
        title = { Text("Daily reflection", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(
                    "What went well today?",
                    "What did I learn?",
                    "What can feel lighter tomorrow?"
                ).forEach { item ->
                    ChoicePill(item, prompt == item, { prompt = item })
                }
                OutlinedTextField(
                    value = response,
                    onValueChange = { response = it.take(1500) },
                    label = { Text("Your reflection") },
                    minLines = 4,
                    shape = FabulousCustomShapes.InputField,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(prompt, response.trim()) },
                enabled = response.isNotBlank(),
                shape = FabulousCustomShapes.Button
            ) { Text("Save reflection") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

private fun moodEmoji(mood: String): String = when (mood) {
    "Great" -> "🌞"
    "Good" -> "🙂"
    "Okay" -> "🌿"
    "Low" -> "🌧️"
    "Stressed" -> "🌪️"
    else -> "🌿"
}
