package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.MusicTrack
import com.example.audio.SpeechController
import com.example.data.UserProfile
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.notifications.ReminderNotificationHelper
import com.example.ui.components.CircularFlag
import com.example.ui.theme.LinguaPurple
import com.example.ui.theme.MintGreenDark
import com.example.ui.theme.SkyBlueDark

@Composable
fun SettingsScreen(
    profile: UserProfile,
    speechController: SpeechController,
    onUpdateSettings: (Map<String, Any?>) -> Unit,
    onTestSfx: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val strings = LocalStrings.current
    val context = LocalContext.current

    val uiLang = AppLanguage.fromNameSafe(profile.uiLanguage)
    val learningLang = AppLanguage.fromNameSafe(profile.learningLanguage)
    val track = MusicTrack.fromNameSafe(profile.musicTrack)

    var showUiLangDialog by remember { mutableStateOf(false) }
    var showLearnLangDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var reminderNotice by remember { mutableStateOf<String?>(null) }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            ReminderNotificationHelper.showReminder(
                context,
                "Time to practice with Oli!",
                "Keep your ${profile.streakDays}-day streak shining in ${learningLang.nativeName}!",
            )
            reminderNotice = "Daily reminder notification sent!"
        } else {
            reminderNotice = "Notification permission denied."
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_btn")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back)
                    }
                    Text(strings.settings, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                }
            }

            // Languages
            item {
                SettingsCard {
                    SettingRowItem(strings.languageAppUi, uiLang.nativeName, Icons.Rounded.Language) {
                        showUiLangDialog = true
                    }
                    Spacer(Modifier.height(10.dp))
                    SettingRowItem(strings.learningLanguage, learningLang.nativeName, Icons.Rounded.Language) {
                        showLearnLangDialog = true
                    }
                }
            }

            // Audio Master System
            item {
                SettingsCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = LinguaPurple)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.audioMaster, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(10.dp))
                    SwitchRow(
                        label = strings.backgroundMusic,
                        checked = profile.musicEnabled,
                        onCheckedChange = { onUpdateSettings(mapOf("musicEnabled" to it)) },
                        testTag = "music_toggle",
                    )
                    Text("${strings.musicVolume}: ${(profile.musicVolume * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
                    Slider(
                        value = profile.musicVolume.toFloat(),
                        onValueChange = { onUpdateSettings(mapOf("musicVolume" to it.toDouble())) },
                        valueRange = 0f..1f,
                        enabled = profile.musicEnabled,
                    )
                    Text(strings.musicTrack, style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            MusicTrack.HOME to strings.trackHome,
                            MusicTrack.LESSONS to strings.trackLessons,
                            MusicTrack.GAMES to strings.trackGames,
                        ).forEach { (t, label) ->
                            FilterChip(
                                selected = track == t,
                                onClick = { onUpdateSettings(mapOf("musicTrack" to t.name)) },
                                label = { Text(label, maxLines = 1) },
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    SwitchRow(
                        label = strings.soundEffects,
                        checked = profile.sfxEnabled,
                        onCheckedChange = {
                            onUpdateSettings(mapOf("sfxEnabled" to it))
                            if (it) onTestSfx()
                        },
                        testTag = "sfx_toggle",
                    )
                    Text("${strings.sfxVolume}: ${(profile.sfxVolume * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
                    Slider(
                        value = profile.sfxVolume.toFloat(),
                        onValueChange = { onUpdateSettings(mapOf("sfxVolume" to it.toDouble())) },
                        onValueChangeFinished = onTestSfx,
                        valueRange = 0f..1f,
                        enabled = profile.sfxEnabled,
                    )

                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = SkyBlueDark)
                        Spacer(Modifier.width(8.dp))
                        Text("${strings.speechSpeed}: ${"%.2f".format(profile.speechRate)}x", style = MaterialTheme.typography.titleMedium)
                    }
                    Slider(
                        value = profile.speechRate.toFloat(),
                        onValueChange = { onUpdateSettings(mapOf("speechRate" to it.toDouble())) },
                        valueRange = 0.5f..1.5f,
                    )
                    Button(
                        onClick = { speechController.speak("${learningLang.greeting}! ${strings.appName}", learningLang) },
                        modifier = Modifier.testTag("test_voice_btn"),
                    ) {
                        Icon(Icons.Rounded.GraphicEq, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(strings.testVoice)
                    }
                }
            }

            // Notifications & Accessibility
            item {
                SettingsCard {
                    SwitchRow(
                        label = strings.notifications,
                        checked = profile.notificationsEnabled,
                        icon = Icons.Rounded.Notifications,
                        onCheckedChange = { onUpdateSettings(mapOf("notificationsEnabled" to it)) },
                        testTag = "notifications_toggle",
                    )
                    Spacer(Modifier.height(6.dp))
                    Button(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !ReminderNotificationHelper.hasNotificationPermission(context)
                            ) {
                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                val sent = ReminderNotificationHelper.showReminder(
                                    context,
                                    "Time to practice with Oli!",
                                    "Keep your ${profile.streakDays}-day streak alive in ${learningLang.nativeName}!",
                                )
                                reminderNotice = if (sent) "Test reminder sent!" else "Enable notifications in Android Settings."
                            }
                        },
                        modifier = Modifier.testTag("test_reminder_btn"),
                    ) {
                        Text(strings.sendTestReminder)
                    }
                    if (reminderNotice != null) {
                        Spacer(Modifier.height(4.dp))
                        Text(reminderNotice.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MintGreenDark)
                    }

                    Spacer(Modifier.height(10.dp))
                    SwitchRow(
                        label = strings.darkMode,
                        checked = profile.darkMode,
                        icon = Icons.Rounded.DarkMode,
                        onCheckedChange = { onUpdateSettings(mapOf("darkMode" to it)) },
                        testTag = "dark_mode_toggle",
                    )
                    SwitchRow(
                        label = strings.largeText,
                        checked = profile.largeText,
                        icon = Icons.Rounded.TextFields,
                        onCheckedChange = { onUpdateSettings(mapOf("largeText" to it)) },
                        testTag = "large_text_toggle",
                    )
                }
            }

            // Info
            item {
                SettingsCard {
                    SettingRowItem(strings.aboutApp, "v1.0", Icons.Rounded.Info) { showAboutDialog = true }
                    Spacer(Modifier.height(10.dp))
                    SettingRowItem(strings.privacyPolicy, "", Icons.Rounded.PrivacyTip) { showPrivacyDialog = true }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showUiLangDialog) {
        LanguagePickerDialog(strings.languageAppUi, uiLang, onDismiss = { showUiLangDialog = false }) { lang ->
            onUpdateSettings(mapOf("uiLanguage" to lang.name))
            showUiLangDialog = false
        }
    }
    if (showLearnLangDialog) {
        LanguagePickerDialog(strings.learningLanguage, learningLang, onDismiss = { showLearnLangDialog = false }) { lang ->
            onUpdateSettings(mapOf("learningLanguage" to lang.name))
            showLearnLangDialog = false
        }
    }
    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text(strings.aboutApp) },
            text = { Text("LinguaKids — Learn • Play • Achieve.\nInteractive learning for Arabic, English, French, German, and Italian with original synthesized music, Text-to-Speech, mini-games, cloud sync, and Oli your AI Tutor.") },
            confirmButton = { TextButton(onClick = { showAboutDialog = false }) { Text(strings.close) } },
        )
    }
    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text(strings.privacyPolicy) },
            text = { Text("Your profile, vocabulary, XP, streaks, settings, and AI Tutor chats are strictly isolated to your authenticated Google account using Cloud Firestore zero-trust security rules.") },
            confirmButton = { TextButton(onClick = { showPrivacyDialog = false }) { Text(strings.close) } },
        )
    }
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) { content() }
    }
}

@Composable
private fun SwitchRow(
    label: String,
    checked: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = SkyBlueDark)
            Spacer(Modifier.width(10.dp))
        }
        Text(label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange, modifier = Modifier.testTag(testTag))
    }
}

@Composable
private fun SettingRowItem(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = SkyBlueDark)
        Spacer(Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        if (value.isNotBlank()) {
            Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun LanguagePickerDialog(
    title: String,
    current: AppLanguage,
    onDismiss: () -> Unit,
    onSelect: (AppLanguage) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AppLanguage.entries.forEach { lang ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(lang) }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularFlag(language = lang, size = 34.dp)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "${lang.nativeName} (${lang.englishName})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = if (lang == current) FontWeight.Bold else FontWeight.Normal,
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}
