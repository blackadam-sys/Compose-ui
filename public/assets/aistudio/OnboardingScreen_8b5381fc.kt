package com.fabulouslife.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fabulouslife.app.data.local.UserProfileEntity
import com.fabulouslife.app.ui.components.*

private val goalOptions = listOf("Improve discipline", "Become healthier", "Be more productive", "Improve sleep", "Reduce stress", "Build confidence", "Learn new skills", "Be more consistent")
private val lifestyleOptions = listOf("Mostly studying or working", "A changing daily schedule", "Building an exercise habit", "Improving my sleep routine", "Making more time for myself")

@Composable
fun OnboardingScreen(onComplete: (UserProfileEntity) -> Unit) {
    var page by rememberSaveable { mutableIntStateOf(0) }
    var name by rememberSaveable { mutableStateOf("") }
    var ageRange by rememberSaveable { mutableStateOf("18–24") }
    var wakeTime by rememberSaveable { mutableStateOf("06:00") }
    var bedtime by rememberSaveable { mutableStateOf("22:30") }
    var reminderTime by rememberSaveable { mutableStateOf("07:00") }
    var goals by rememberSaveable { mutableStateOf(setOf("Improve discipline", "Become healthier")) }
    var lifestyle by rememberSaveable { mutableStateOf(setOf("Mostly studying or working")) }
    var themeMode by rememberSaveable { mutableStateOf("system") }
    var difficulty by rememberSaveable { mutableStateOf("Gentle") }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).imePadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            SunriseMark(size = 36.dp)
            Spacer(Modifier.width(10.dp))
            Text("Fabulous Life", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            if (page > 0) Text("${page + 1} of 6", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
        }
        if (page > 0) LinearProgressIndicator(progress = { (page + 1) / 6f }, modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp), color = MaterialTheme.colorScheme.primary, trackColor = MaterialTheme.colorScheme.surfaceVariant)

        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).padding(top = 28.dp, bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            when (page) {
                0 -> {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { SunriseMark(size = 150.dp) }
                    Text("Your life. Your rhythm. Your transformation.", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Text("A calmer way to build habits, care for yourself, and make progress that feels like yours.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                    SoftCard {
                        Text("Small steps. Real momentum.", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("No perfect streaks required. Just a place to begin again, every day.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                1 -> {
                    Text("Let's make this yours", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("A few details help us shape a rhythm that fits your day.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(value = name, onValueChange = { name = it.take(40) }, label = { Text("What should we call you?") }, placeholder = { Text("Your name") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))
                    Text("Age range", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    FlowChips(listOf("Under 18", "18–24", "25–34", "35–44", "45+", "Prefer not to say"), ageRange) { ageRange = it }
                    Text("Preferred wake-up time", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(wakeTime, { wakeTime = it.take(5) }, label = { Text("HH:MM") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text("Preferred bedtime", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(bedtime, { bedtime = it.take(5) }, label = { Text("HH:MM") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                2 -> {
                    Text("What matters to you?", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("Choose a few areas you'd like to grow. You can change these later.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    goalOptions.forEach { option ->
                        val selected = option in goals
                        FilterChip(selected = selected, onClick = { goals = if (selected) goals - option else goals + option }, label = { Text(option) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                    }
                }
                3 -> {
                    Text("Your everyday life", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("Which of these describe your current routine? Select anything that feels familiar.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    lifestyleOptions.forEach { option ->
                        val selected = option in lifestyle
                        FilterChip(selected = selected, onClick = { lifestyle = if (selected) lifestyle - option else lifestyle + option }, label = { Text(option) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                    }
                }
                4 -> {
                    Text("Set your pace", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("Choose reminders and a look that feels comfortable.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Daily reminder time", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(reminderTime, { reminderTime = it.take(5) }, label = { Text("HH:MM") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text("Appearance", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    FlowChips(listOf("system", "light", "dark", "dynamic"), themeMode) { themeMode = it }
                    Text("Challenge intensity", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    FlowChips(listOf("Gentle", "Balanced", "Focused"), difficulty) { difficulty = it }
                }
                else -> {
                    Text("A promise to yourself", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("${name.ifBlank { "You" }}, this journey isn't about becoming someone else. It's about making space for the person you're already becoming.", style = MaterialTheme.typography.bodyLarge)
                    SoftCard {
                        Text("Your first intention", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Text(goals.firstOrNull() ?: "Show up for yourself", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                        Text("Start gently. Be curious. Let consistency grow one small action at a time.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("You can edit your profile, reminders and goals any time in Profile.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            if (page > 0) TextButton(onClick = { page-- }) { Text("Back") }
            else TextButton(onClick = { page = 5 }) { Text("Skip setup") }
            Spacer(Modifier.weight(1f))
            PrimaryButton(
                text = if (page == 5) "Start my journey" else if (page == 0) "Get started" else "Continue",
                onClick = {
                    if (page < 5) page++ else onComplete(
                        UserProfileEntity(
                            name = name.trim().ifBlank { "Friend" }, ageRange = ageRange,
                            wakeTime = validTime(wakeTime, "06:00"), bedtime = validTime(bedtime, "22:30"),
                            goalsCsv = goals.joinToString(","), lifestyleCsv = lifestyle.joinToString(","),
                            reminderTime = validTime(reminderTime, "07:00"), themeMode = themeMode,
                            challengeDifficulty = difficulty
                        )
                    )
                }, modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun FlowChips(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        options.chunked(3).forEach { rowOptions ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                rowOptions.forEach { item ->
                    ChoicePill(item, selected.equals(item, ignoreCase = true), { onSelect(item) })
                }
            }
        }
    }
}

private fun validTime(value: String, fallback: String): String =
    runCatching { java.time.LocalTime.parse(value).toString().take(5) }.getOrDefault(fallback)
