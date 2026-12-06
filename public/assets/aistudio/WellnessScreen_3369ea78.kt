package com.fabulouslife.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fabulouslife.app.viewmodel.FabulousViewModel
import com.fabulouslife.app.ui.components.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun WellnessScreen(viewModel: FabulousViewModel) {
    val moods by viewModel.moodRecords.collectAsState()
    val entries by viewModel.journalEntries.collectAsState()
    val sessions by viewModel.wellnessSessions.collectAsState()
    val scope = rememberCoroutineScope()
    var mode by remember { mutableStateOf("Breathing") }
    var showMood by remember { mutableStateOf(false) }
    var showReflection by remember { mutableStateOf(false) }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text("WELLNESS CENTRE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text("Come back to yourself", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("A few quiet minutes can be a meaningful reset.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                listOf("Breathing", "Meditation").forEachIndexed { index, name ->
                    SegmentedButton(selected = mode == name, onClick = { mode = name }, shape = SegmentedButtonDefaults.itemShape(index, 2)) { Text(name) }
                }
            }
        }
        item {
            if (mode == "Breathing") BreathingCard(onSessionComplete = { seconds -> scope.launch { viewModel.saveWellnessSession("Breathing", seconds) } })
            else MeditationCard(onSessionComplete = { seconds -> scope.launch { viewModel.saveWellnessSession("Meditation", seconds) } })
        }
        item {
            SectionTitle("Daily check-in", "Give your day a name without judging it")
            SoftCard {
                Text("How are you feeling right now?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("Your notes stay on this device unless you choose to share them.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                PrimaryButton("Log my mood", { showMood = true }, Modifier.fillMaxWidth())
            }
        }
        item {
            SectionTitle("Daily reflection", "A gentle way to notice what matters")
            SoftCard {
                Text("What went well today?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("Capture one small win, one thing you learned, or something you want to do differently tomorrow.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                PrimaryButton("Write a reflection", { showReflection = true }, Modifier.fillMaxWidth())
            }
        }
        item { SectionTitle("Recent check-ins", "Your personal history") }
        if (moods.isEmpty() && entries.isEmpty() && sessions.isEmpty()) {
            item { EmptyCard("Your space is ready", "Mood check-ins, reflections and completed sessions will appear here.", "Add a mood check-in", { showMood = true }) }
        } else {
            items(moods.take(3), key = { "mood-${it.id}" }) { mood ->
                SoftCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(moodEmoji(mood.mood), style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(mood.mood, fontWeight = FontWeight.SemiBold)
                            Text(mood.note.ifBlank { mood.emotionLabelsCsv }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(mood.dateKey, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            items(sessions.take(3), key = { "session-${it.id}" }) { session ->
                SoftCard {
                    Text("${session.kind} session", fontWeight = FontWeight.SemiBold)
                    Text("${session.durationSeconds / 60} min · ${java.text.SimpleDateFormat("d MMM, h:mm a", java.util.Locale.getDefault()).format(java.util.Date(session.startedAt))}", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                }
            }
            items(entries.take(2), key = { "entry-${it.id}" }) { entry ->
                SoftCard {
                    Text(entry.prompt, fontWeight = FontWeight.SemiBold)
                    Text(entry.response, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            SoftCard {
                Text("A gentle reminder", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("These activities support everyday wellbeing. They aren't a diagnosis or a substitute for professional care.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    if (showMood) MoodDialog(onDismiss = { showMood = false }) { mood, tags, note ->
        scope.launch { viewModel.saveMood(mood, tags, note) }
        showMood = false
    }
    if (showReflection) ReflectionDialog(onDismiss = { showReflection = false }) { prompt, response ->
        scope.launch { viewModel.saveReflection(prompt, response) }
        showReflection = false
    }
}

@Composable
private fun BreathingCard(onSessionComplete: (Int) -> Unit) {
    var running by remember { mutableStateOf(false) }
    var seconds by remember { mutableIntStateOf(120) }
    var total by remember { mutableIntStateOf(120) }
    var elapsed by remember { mutableIntStateOf(0) }
    val phase = (elapsed % 16)
    val instruction = when (phase) { in 0..3 -> "Breathe in"; in 4..7 -> "Hold softly"; in 8..11 -> "Breathe out"; else -> "Rest" }
    val scale by animateFloatAsState(targetValue = if (running && phase < 8) 1.16f else 1f, animationSpec = tween(1200), label = "breathScale")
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
    SoftCard {
        Text("Box breathing", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Text("A steady four-part breathing rhythm. Keep it comfortable; return to normal breathing any time.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(18.dp))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Surface(Modifier.size(172.dp).scale(scale), shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                Box(contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (running) instruction else "Ready?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}", style = MaterialTheme.typography.headlineMedium)
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            listOf(60, 120, 300).forEach { duration ->
                FilterChip(selected = total == duration, onClick = { if (!running) { total = duration; seconds = duration; elapsed = 0 } }, label = { Text("${duration / 60} min") })
            }
        }
        Spacer(Modifier.height(12.dp))
        PrimaryButton(if (running) "Pause breathing" else if (seconds == total) "Start breathing" else if (seconds == 0) "Begin again" else "Resume", {
            if (seconds == 0) { seconds = total; elapsed = 0 }
            running = !running
        }, Modifier.fillMaxWidth())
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
        Text("Quiet meditation", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Text("Sit comfortably. Let your attention rest on your breath. When your mind wanders, gently begin again.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(18.dp))
        Text("${remaining / 60}:${(remaining % 60).toString().padStart(2, '0')}", modifier = Modifier.fillMaxWidth(), style = MaterialTheme.typography.displaySmall, textAlign = androidx.compose.ui.text.style.TextAlign.Center, color = MaterialTheme.colorScheme.primary)
        Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
            listOf(3, 5, 10, 15).forEach { minutes ->
                FilterChip(selected = selectedMinutes == minutes, onClick = { if (!running) { selectedMinutes = minutes; remaining = minutes * 60 } }, label = { Text("$minutes") })
                Spacer(Modifier.width(4.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
        PrimaryButton(if (running) "Pause session" else "Start meditation", {
            if (remaining == 0) remaining = total
            running = !running
        }, Modifier.fillMaxWidth())
    }
}

@Composable
private fun MoodDialog(onDismiss: () -> Unit, onSave: (String, String, String) -> Unit) {
    var mood by remember { mutableStateOf("Okay") }
    var note by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf(setOf<String>()) }
    val moods = listOf("Great", "Good", "Okay", "Low", "Stressed")
    val labels = listOf("Calm", "Focused", "Tired", "Grateful", "Overwhelmed", "Hopeful")
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Mood check-in") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            moods.forEach { option -> Row(verticalAlignment = Alignment.CenterVertically) { RadioButton(selected = mood == option, onClick = { mood = option }); Text("${moodEmoji(option)}  $option") } }
            Text("What else is present?", style = MaterialTheme.typography.labelLarge)
            labels.chunked(2).forEach { row -> Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) { row.forEach { label -> FilterChip(selected = label in tags, onClick = { tags = if (label in tags) tags - label else tags + label }, label = { Text(label) }) } } }
            OutlinedTextField(note, { note = it.take(500) }, label = { Text("A note (optional)") }, minLines = 2)
        }
    }, confirmButton = { TextButton(onClick = { onSave(mood, tags.joinToString(","), note.trim()) }) { Text("Save") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}

@Composable
private fun ReflectionDialog(onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var prompt by remember { mutableStateOf("What went well today?") }
    var response by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Daily reflection") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("What went well today?", "What did I learn?", "What can I improve tomorrow?").forEach { item ->
                FilterChip(selected = prompt == item, onClick = { prompt = item }, label = { Text(item) })
            }
            OutlinedTextField(response, { response = it.take(1500) }, label = { Text("Your reflection") }, minLines = 4)
        }
    }, confirmButton = { TextButton(onClick = { onSave(prompt, response.trim()) }, enabled = response.isNotBlank()) { Text("Save reflection") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}

private fun moodEmoji(mood: String): String = when (mood) { "Great" -> "🌞"; "Good" -> "🙂"; "Okay" -> "🌿"; "Low" -> "🌧️"; "Stressed" -> "🌪️"; else -> "🌿" }
