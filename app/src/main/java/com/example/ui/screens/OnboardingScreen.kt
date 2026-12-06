package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.UserProfileEntity
import com.example.ui.components.*
import com.example.ui.theme.FabulousCustomShapes
import com.example.util.DateKeys

private val goalOptions = listOf(
    "Improve discipline",
    "Become healthier",
    "Be more productive",
    "Improve sleep",
    "Reduce stress",
    "Build confidence",
    "Learn new skills",
    "Be more consistent"
)

private val lifestyleOptions = listOf(
    "Mostly studying or working",
    "A changing daily schedule",
    "Building an exercise habit",
    "Improving my sleep routine",
    "Making more time for myself"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(onComplete: (UserProfileEntity) -> Unit) {
    var page by rememberSaveable { mutableIntStateOf(0) }
    var name by rememberSaveable { mutableStateOf("") }
    var ageRange by rememberSaveable { mutableStateOf("25–34") }
    var wakeTime by rememberSaveable { mutableStateOf("06:30") }
    var bedtime by rememberSaveable { mutableStateOf("22:30") }
    var reminderTime by rememberSaveable { mutableStateOf("07:30") }
    var goals by rememberSaveable { mutableStateOf(setOf("Improve discipline", "Become healthier")) }
    var lifestyle by rememberSaveable { mutableStateOf(setOf("Mostly studying or working")) }
    var themeMode by rememberSaveable { mutableStateOf("system") }
    var difficulty by rememberSaveable { mutableStateOf("Gentle") }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        ResponsiveContentColumn(
            modifier = Modifier
                .padding(innerPadding)
                .imePadding()
        ) {
            Column(Modifier.fillMaxSize()) {
                // Header bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SunriseMark(size = 38.dp)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.weight(1f))
                    if (page > 0) {
                        Surface(
                            shape = FabulousCustomShapes.Pill,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "Step ${page + 1} of 6",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                if (page > 0) {
                    LinearProgressIndicator(
                        progress = { (page + 1) / 6f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .height(6.dp)
                            .clip(FabulousCustomShapes.Pill),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }

                AnimatedContent(
                    targetState = page,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    modifier = Modifier.weight(1f),
                    label = "onboardingPage"
                ) { currentPage ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 24.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        when (currentPage) {
                            0 -> {
                                Card(
                                    shape = FabulousCustomShapes.HeroBanner,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(250.dp)
                                ) {
                                    Box(Modifier.fillMaxSize()) {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_hero_sunrise_1796577747364),
                                            contentDescription = stringResource(R.string.content_desc_sunrise_banner),
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Box(
                                            Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(Color.Transparent, Color(0x881C1726))
                                                    )
                                                )
                                        )
                                        Surface(
                                            shape = FabulousCustomShapes.Pill,
                                            color = Color.White.copy(alpha = 0.24f),
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(18.dp)
                                        ) {
                                            Text(
                                                text = "DAILY RITUALS · MINDFUL GROWTH",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = "Your life. Your rhythm.\nYour transformation.",
                                    style = MaterialTheme.typography.displaySmall,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = "A calmer way to build lasting habits, care for your mind, and create daily rituals that truly feel like yours.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                SoftCard(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary
                                        )
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = "Small steps. Real momentum.",
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                            Text(
                                                text = "No rigid perfection required. Just a warm place to begin again, every single day.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            1 -> {
                                Text("Let's make this yours", style = MaterialTheme.typography.headlineLarge)
                                Text(
                                    "A few personal touches help shape routines around your natural energy.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it.take(40) },
                                    label = { Text("What should we call you?") },
                                    placeholder = { Text("Your name") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("onboarding_name_input"),
                                    shape = FabulousCustomShapes.InputField
                                )
                                Text("Age range", style = MaterialTheme.typography.titleSmall)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("Under 18", "18–24", "25–34", "35–44", "45+", "Prefer not to say").forEach { item ->
                                        ChoicePill(item, ageRange == item, { ageRange = item })
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    OutlinedTextField(
                                        value = wakeTime,
                                        onValueChange = { wakeTime = it.take(5) },
                                        label = { Text("Wake time") },
                                        leadingIcon = { Icon(Icons.Rounded.WbSunny, contentDescription = null) },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                        shape = FabulousCustomShapes.InputField
                                    )
                                    OutlinedTextField(
                                        value = bedtime,
                                        onValueChange = { bedtime = it.take(5) },
                                        label = { Text("Bedtime") },
                                        leadingIcon = { Icon(Icons.Rounded.Bedtime, contentDescription = null) },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                        shape = FabulousCustomShapes.InputField
                                    )
                                }
                            }

                            2 -> {
                                Text("What matters most to you?", style = MaterialTheme.typography.headlineLarge)
                                Text(
                                    "Choose the areas you'd like to nurture. You can update these anytime.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    goalOptions.forEach { option ->
                                        val selected = option in goals
                                        FilterChip(
                                            selected = selected,
                                            onClick = { goals = if (selected) goals - option else goals + option },
                                            label = { Text(option) },
                                            leadingIcon = if (selected) {
                                                { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                            } else null,
                                            shape = FabulousCustomShapes.Pill,
                                            modifier = Modifier.heightIn(min = 44.dp)
                                        )
                                    }
                                }
                            }

                            3 -> {
                                Text("Your everyday rhythm", style = MaterialTheme.typography.headlineLarge)
                                Text(
                                    "Select anything that reflects your current season of life.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                lifestyleOptions.forEach { option ->
                                    val selected = option in lifestyle
                                    SoftCard(
                                        containerColor = if (selected) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surface
                                        },
                                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
                                        onClick = { lifestyle = if (selected) lifestyle - option else lifestyle + option }
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = option,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (selected) {
                                                    MaterialTheme.colorScheme.onPrimaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.onSurface
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            4 -> {
                                Text("Set your pace & look", style = MaterialTheme.typography.headlineLarge)
                                Text(
                                    "Pick a gentle reminder time and an appearance that feels peaceful to your eyes.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedTextField(
                                    value = reminderTime,
                                    onValueChange = { reminderTime = it.take(5) },
                                    label = { Text("Daily reminder time (HH:MM)") },
                                    leadingIcon = { Icon(Icons.Rounded.NotificationsActive, contentDescription = null) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = FabulousCustomShapes.InputField
                                )
                                Text("Appearance", style = MaterialTheme.typography.titleSmall)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("system" to "System", "light" to "Light", "dark" to "Dark", "dynamic" to "Dynamic")
                                        .forEach { (key, label) ->
                                            ChoicePill(label, themeMode == key, { themeMode = key })
                                        }
                                }
                                Text("Challenge intensity", style = MaterialTheme.typography.titleSmall)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("Gentle", "Balanced", "Focused").forEach { item ->
                                        ChoicePill(item, difficulty == item, { difficulty = item })
                                    }
                                }
                            }

                            else -> {
                                Text("A promise to yourself", style = MaterialTheme.typography.headlineLarge)
                                Text(
                                    text = "${name.ifBlank { "Friend" }}, this journey isn't about becoming someone else. It's about making space for the person you're already becoming.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                SoftCard(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                                    Text(
                                        text = "YOUR FIRST INTENTION",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = goals.firstOrNull() ?: "Show up gently for yourself",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "Start light. Stay curious. Let consistency grow one small ritual at a time.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                                    )
                                }
                                Text(
                                    text = "You can adjust your profile, reminders, and theme anytime in Profile.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Bottom action bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (page > 0) {
                        TextButton(
                            onClick = { page-- },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("onboarding_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Back")
                        }
                    } else {
                        TextButton(
                            onClick = { page = 5 },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("onboarding_skip_button")
                        ) {
                            Text("Skip setup")
                        }
                    }
                    PrimaryButton(
                        text = when (page) {
                            0 -> "Get started"
                            5 -> "Start my journey"
                            else -> "Continue"
                        },
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        onClick = {
                            if (page < 5) {
                                page++
                            } else {
                                onComplete(
                                    UserProfileEntity(
                                        name = name.trim().ifBlank { "Friend" },
                                        ageRange = ageRange,
                                        wakeTime = DateKeys.normalizeTime(wakeTime, "06:30"),
                                        bedtime = DateKeys.normalizeTime(bedtime, "22:30"),
                                        goalsCsv = goals.joinToString(","),
                                        lifestyleCsv = lifestyle.joinToString(","),
                                        reminderTime = DateKeys.normalizeTime(reminderTime, "07:30"),
                                        themeMode = themeMode,
                                        challengeDifficulty = difficulty
                                    )
                                )
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("onboarding_continue_button")
                    )
                }
            }
        }
    }
}
