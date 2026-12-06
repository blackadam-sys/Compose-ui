package com.fabulouslife.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fabulouslife.app.data.local.JourneyEntity
import com.fabulouslife.app.data.local.JourneyProgressEntity
import com.fabulouslife.app.viewmodel.FabulousViewModel
import com.fabulouslife.app.ui.components.*
import kotlinx.coroutines.launch

@Composable
fun JourneysScreen(viewModel: FabulousViewModel) {
    val journeys by viewModel.journeys.collectAsState()
    val progress by viewModel.journeyProgress.collectAsState()
    val scope = rememberCoroutineScope()
    var expandedId by remember { mutableStateOf<String?>(null) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text("GUIDED GROWTH", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text("Choose your next chapter", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Small lessons, practical actions, and room to make each journey your own.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        items(journeys, key = { it.id }) { journey ->
            val state = progress.firstOrNull { it.journeyId == journey.id }
            JourneyCard(
                journey = journey,
                state = state,
                expanded = expandedId == journey.id,
                onExpand = { expandedId = if (expandedId == journey.id) null else journey.id },
                onComplete = { scope.launch { viewModel.startOrAdvanceJourney(journey) } }
            )
        }
        item {
            SoftCard {
                Text("Your pace is the right pace", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("These journeys are invitations, not deadlines. Return whenever you need a fresh start.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun JourneyCard(journey: JourneyEntity, state: JourneyProgressEntity?, expanded: Boolean, onExpand: () -> Unit, onComplete: () -> Unit) {
    val completed = state?.completedDays ?: 0
    val percent = if (journey.durationDays == 0) 0 else completed * 100 / journey.durationDays
    SoftCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text(journey.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Text("${journey.durationDays} days · ${journey.description}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(if (state?.isCompleted == true) "✓" else "✦", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(12.dp))
        LinearProgressIndicator(progress = { (percent / 100f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(if (state == null) "Not started" else if (state.isCompleted) "Journey complete" else "Day ${state.currentDay} of ${journey.durationDays}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("$percent%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        }
        TextButton(onClick = onExpand) { Text(if (expanded) "Hide details" else "Explore this journey") }
        AnimatedVisibility(visible = expanded) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Divider(color = MaterialTheme.colorScheme.surfaceVariant)
                Text("A simple practice for today", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                val day = (state?.currentDay ?: 1).coerceIn(1, journey.durationDays)
                Text(lessonFor(journey.id, day), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Try this", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(activityFor(journey.id), color = MaterialTheme.colorScheme.onSurfaceVariant)
                PrimaryButton(
                    text = when { state?.isCompleted == true -> "Completed"; state == null -> "Begin journey"; else -> "Complete day $day" },
                    onClick = onComplete, modifier = Modifier.fillMaxWidth(), enabled = state?.isCompleted != true
                )
            }
        }
    }
}

private fun lessonFor(id: String, day: Int): String = when (id) {
    "morning" -> listOf("Begin by noticing how you feel when you wake.", "Add one glass of water before checking your phone.", "Give your body two minutes of gentle movement.", "Write one intention for the day.")[((day - 1) % 4)]
    "sleep" -> listOf("Notice what helps you feel settled at night.", "Choose a consistent time to begin winding down.", "Dim your space and reduce late screen time.")[((day - 1) % 3)]
    "focus" -> listOf("Choose one task that deserves your best attention.", "Work in a short, distraction-light block.", "Take a real pause before the next task.")[((day - 1) % 3)]
    "digital" -> listOf("Notice which app pulls your attention most often.", "Create one phone-free pocket in your day.", "Move one distracting app away from your home screen.")[((day - 1) % 3)]
    "mindful" -> listOf("Notice one ordinary moment without rushing through it.", "Take five slow breaths before changing tasks.", "Pay attention to one thing you can see, hear and feel.")[((day - 1) % 3)]
    "confidence" -> listOf("Keep one small promise to yourself today.", "Name a strength you used recently.", "Try one thing before waiting to feel fully ready.")[((day - 1) % 3)]
    else -> listOf("Pick one action that matters and make it easy to begin.", "Repeat a small action at a time that already exists in your day.", "Reflect on what made it easier to follow through.")[((day - 1) % 3)]
}

private fun activityFor(id: String): String = when (id) {
    "morning" -> "Prepare one thing tonight that makes tomorrow morning feel lighter."
    "sleep" -> "Create a 15-minute wind-down cue and repeat it tonight."
    "focus" -> "Write one priority, set a 20-minute timer, and begin with the first visible step."
    "digital" -> "Keep your phone away for one meal or one focused work block."
    "mindful" -> "Take a one-minute pause and describe the moment in three words."
    "confidence" -> "Write down one small action you took even though it felt uncomfortable."
    else -> "Choose a tiny action that takes less than five minutes and do it today."
}
