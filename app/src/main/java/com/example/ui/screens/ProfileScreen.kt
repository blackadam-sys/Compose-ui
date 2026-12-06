package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.UserProfileEntity
import com.example.data.preferences.UserPreferences
import com.example.notifications.ReminderScheduler
import com.example.ui.components.*
import com.example.ui.theme.FabulousCustomShapes
import com.example.util.DateKeys
import com.example.viewmodel.FabulousViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    viewModel: FabulousViewModel,
    preferences: UserPreferences,
    onOpenAnalytics: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val themeMode by preferences.themeMode.collectAsStateWithLifecycle(initialValue = "system")
    val remindersEnabled by preferences.remindersEnabled.collectAsStateWithLifecycle(initialValue = false)

    var showEditProfile by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var permissionNotice by remember { mutableStateOf<String?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        scope.launch {
            if (granted) {
                preferences.setRemindersEnabled(true)
                val time = profile?.reminderTime ?: "07:30"
                ReminderScheduler.schedule(context, time)
                permissionNotice = "Daily reminder scheduled for $time."
            } else {
                preferences.setRemindersEnabled(false)
                ReminderScheduler.cancel(context)
                permissionNotice = "Notification permission was denied. You can still use every feature offline."
            }
        }
    }

    ResponsiveContentColumn {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("profile_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "YOUR SANCTUARY",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text("Profile & preferences", style = MaterialTheme.typography.displaySmall)
                }
            }

            item {
                val p = profile
                SoftCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(62.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = (p?.name?.firstOrNull()?.uppercaseChar() ?: 'F').toString(),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = p?.name?.ifBlank { "Friend" } ?: "Friend",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Wake ${p?.wakeTime ?: "06:30"} · Bed ${p?.bedtime ?: "22:30"} · ${p?.challengeDifficulty ?: "Gentle"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        IconButton(
                            onClick = { showEditProfile = true },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("edit_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit profile",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    val goalList = p?.goalsCsv?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() }.orEmpty()
                    if (goalList.isNotEmpty()) {
                        Spacer(Modifier.height(14.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            goalList.take(4).forEach { goal ->
                                Surface(
                                    shape = FabulousCustomShapes.Pill,
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                                ) {
                                    Text(
                                        text = goal,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                SoftCard(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    onClick = onOpenAnalytics,
                    modifier = Modifier.testTag("profile_analytics_card")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.BarChart,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondary
                                )
                            }
                        }
                        Column(Modifier.weight(1f)) {
                            Text("Progress & milestones", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "View streaks, monthly calendar & unlocked rewards",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Open analytics",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            item {
                SoftCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text("Appearance", style = MaterialTheme.typography.titleLarge)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Switch between warm light linen, twilight dark, system default, or Material You dynamic colors.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(14.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "system" to "System",
                            "light" to "Light",
                            "dark" to "Dark",
                            "dynamic" to "Dynamic"
                        ).forEach { (key, label) ->
                            ChoicePill(
                                text = label,
                                selected = themeMode.equals(key, ignoreCase = true),
                                onClick = {
                                    scope.launch { preferences.setThemeMode(key) }
                                    profile?.let { viewModel.saveProfile(it.copy(themeMode = key)) }
                                },
                                modifier = Modifier.testTag("theme_chip_$key")
                            )
                        }
                    }
                }
            }

            item {
                var reminderInput by remember(profile?.reminderTime) {
                    mutableStateOf(profile?.reminderTime ?: "07:30")
                }
                SoftCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column(Modifier.weight(1f)) {
                            Text("Daily reminder", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "Quiet hours guard active (22:00–06:00)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = remindersEnabled,
                            onCheckedChange = { enable ->
                                if (enable) {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.POST_NOTIFICATIONS
                                        ) != PackageManager.PERMISSION_GRANTED
                                    ) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        scope.launch { preferences.setRemindersEnabled(true) }
                                        val normalized = DateKeys.normalizeTime(reminderInput, "07:30")
                                        ReminderScheduler.schedule(context, normalized)
                                        permissionNotice = "Daily reminder scheduled for $normalized."
                                    }
                                } else {
                                    scope.launch { preferences.setRemindersEnabled(false) }
                                    ReminderScheduler.cancel(context)
                                    permissionNotice = "Daily reminders paused."
                                }
                            },
                            modifier = Modifier.testTag("reminder_switch")
                        )
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = reminderInput,
                            onValueChange = { reminderInput = it.take(5) },
                            label = { Text("Reminder time (HH:MM)") },
                            singleLine = true,
                            shape = FabulousCustomShapes.InputField,
                            modifier = Modifier.weight(1f)
                        )
                        FilledTonalButton(
                            onClick = {
                                val normalized = DateKeys.normalizeTime(reminderInput, "07:30")
                                reminderInput = normalized
                                profile?.let { viewModel.saveProfile(it.copy(reminderTime = normalized)) }
                                if (remindersEnabled) {
                                    ReminderScheduler.schedule(context, normalized)
                                    permissionNotice = "Reminder updated to $normalized."
                                }
                            },
                            shape = FabulousCustomShapes.Button,
                            modifier = Modifier.heightIn(min = 52.dp)
                        ) {
                            Text("Update")
                        }
                    }

                    if (permissionNotice != null) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = permissionNotice!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            item {
                SoftCard {
                    Text("Your data, your device", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Everything stays privately on your device. Export a JSON backup anytime or start fresh.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilledTonalButton(
                            onClick = {
                                scope.launch {
                                    val json = viewModel.exportJson()
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/json"
                                        putExtra(Intent.EXTRA_SUBJECT, "Fabulous Life Export")
                                        putExtra(Intent.EXTRA_TEXT, json)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Export Fabulous Life JSON"))
                                }
                            },
                            shape = FabulousCustomShapes.Button,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                                .testTag("export_json_button")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Export JSON")
                        }

                        OutlinedButton(
                            onClick = { showClearConfirm = true },
                            shape = FabulousCustomShapes.Button,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                                .testTag("clear_data_button")
                        ) {
                            Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Clear data")
                        }
                    }
                }
            }
        }
    }

    if (showEditProfile && profile != null) {
        EditProfileDialog(
            current = profile!!,
            onDismiss = { showEditProfile = false },
            onSave = { updated ->
                viewModel.saveProfile(updated)
                showEditProfile = false
            }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            shape = MaterialTheme.shapes.large,
            title = { Text("Clear all local data?", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Text(
                    "This removes your profile, habits, history, routines, journeys, reflections, and mood check-ins from this device and returns to onboarding.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        ReminderScheduler.cancel(context)
                        scope.launch { preferences.setRemindersEnabled(false) }
                        viewModel.clearAllData()
                        showClearConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    shape = FabulousCustomShapes.Button
                ) {
                    Text("Clear everything")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditProfileDialog(
    current: UserProfileEntity,
    onDismiss: () -> Unit,
    onSave: (UserProfileEntity) -> Unit
) {
    var name by remember { mutableStateOf(current.name) }
    var wakeTime by remember { mutableStateOf(current.wakeTime) }
    var bedtime by remember { mutableStateOf(current.bedtime) }
    var difficulty by remember { mutableStateOf(current.challengeDifficulty) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.large,
        title = { Text("Edit profile", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(40) },
                    label = { Text("Name") },
                    singleLine = true,
                    shape = FabulousCustomShapes.InputField,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = wakeTime,
                        onValueChange = { wakeTime = it.take(5) },
                        label = { Text("Wake time") },
                        singleLine = true,
                        shape = FabulousCustomShapes.InputField,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bedtime,
                        onValueChange = { bedtime = it.take(5) },
                        label = { Text("Bedtime") },
                        singleLine = true,
                        shape = FabulousCustomShapes.InputField,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text("Challenge intensity", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Gentle", "Balanced", "Focused").forEach { option ->
                        ChoicePill(option, difficulty == option, { difficulty = option })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        current.copy(
                            name = name.trim().ifBlank { "Friend" },
                            wakeTime = DateKeys.normalizeTime(wakeTime, current.wakeTime),
                            bedtime = DateKeys.normalizeTime(bedtime, current.bedtime),
                            challengeDifficulty = difficulty,
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                },
                shape = FabulousCustomShapes.Button
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
