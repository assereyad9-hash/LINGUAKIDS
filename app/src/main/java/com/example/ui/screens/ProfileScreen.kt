package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumData
import com.example.data.UserProfile
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.ui.components.CircularFlag
import com.example.ui.components.GlossyGradientButton
import com.example.ui.components.OwlMascot
import com.example.ui.components.OwlMood
import com.example.ui.components.StatTileCard
import com.example.ui.theme.CoralPink
import com.example.ui.theme.LinguaPurple
import com.example.ui.theme.LinguaPurpleDark
import com.example.ui.theme.MintGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueDark
import com.example.ui.theme.SunshineAmber
import com.example.ui.theme.SunshineYellow

@Composable
fun ProfileScreen(
    profile: UserProfile,
    isAdmin: Boolean,
    onUpdateName: (String) -> Unit,
    onToggleLanguage: (AppLanguage) -> Unit,
    onOpenVocab: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAdminCms: () -> Unit,
    onSignOut: () -> Unit,
) {
    val strings = LocalStrings.current
    val cefr = CurriculumData.cefrForXp(profile.xp)
    var showEditDialog by remember { mutableStateOf(false) }
    var showAddLangDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Avatar Hero Card matching PDF!
            item {
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .background(Brush.verticalGradient(listOf(SkyBlue.copy(alpha = 0.2f), MaterialTheme.colorScheme.surface)))
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(98.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center,
                        ) {
                            OwlMascot(size = 86.dp, mood = OwlMood.HAPPY)
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(profile.displayName, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(SunshineYellow)
                                .padding(horizontal = 14.dp, vertical = 4.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFF78350F), modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.proLearner, style = MaterialTheme.typography.labelLarge, color = Color(0xFF451A03))
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        GlossyGradientButton(
                            text = strings.editProfile,
                            colors = listOf(LinguaPurple, LinguaPurpleDark),
                            onClick = { showEditDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "edit_profile_btn",
                        )
                    }
                }
            }

            // Stats row
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTileCard("${profile.xp}", strings.points, Icons.Rounded.Star, SunshineAmber, Modifier.weight(1f))
                    StatTileCard("${profile.streakDays}", strings.dayStreak, Icons.Rounded.LocalFireDepartment, CoralPink, Modifier.weight(1f))
                    StatTileCard(cefr.name, strings.levelLabel, Icons.Rounded.EmojiEvents, MintGreen, Modifier.weight(1f))
                }
            }

            // My Languages
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(strings.myLanguages, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            profile.learningLanguages.map { AppLanguage.fromNameSafe(it) }.distinct().forEach { lang ->
                                CircularFlag(
                                    language = lang,
                                    size = 44.dp,
                                    borderColor = if (lang.name == profile.learningLanguage) SunshineYellow else SkyBlue.copy(alpha = 0.4f),
                                    borderWidth = 3.dp,
                                    modifier = Modifier.clickable { onToggleLanguage(lang) },
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .clickable { showAddLangDialog = true }
                                    .testTag("add_language_btn"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Add language", tint = SkyBlueDark)
                            }
                        }
                    }
                }
            }

            // Quick Actions
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ProfileMenuRow(strings.myVocabulary, Icons.Rounded.Book, SkyBlueDark, onOpenVocab, "profile_vocab_btn")
                    ProfileMenuRow(strings.analytics, Icons.Rounded.Analytics, MintGreen, onOpenAnalytics, "profile_analytics_btn")
                    ProfileMenuRow(strings.settings, Icons.Rounded.Settings, LinguaPurple, onOpenSettings, "profile_settings_btn")
                    if (isAdmin) {
                        ProfileMenuRow(strings.adminContent, Icons.Rounded.AdminPanelSettings, SunshineAmber, onOpenAdminCms, "profile_admin_btn")
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("sign_out_btn"),
                    shape = RoundedCornerShape(20.dp),
                ) {
                    Icon(Icons.Rounded.Logout, contentDescription = null, tint = CoralPink)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.signOut, color = CoralPink, style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    if (showEditDialog) {
        var name by remember { mutableStateOf(profile.displayName) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text(strings.editProfile) },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 40) name = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(onClick = { onUpdateName(name); showEditDialog = false }) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text(strings.cancel) }
            },
        )
    }

    if (showAddLangDialog) {
        AlertDialog(
            onDismissRequest = { showAddLangDialog = false },
            title = { Text(strings.chooseLearningLanguage) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onToggleLanguage(lang)
                                    showAddLangDialog = false
                                }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CircularFlag(language = lang, size = 34.dp)
                            Spacer(Modifier.width(12.dp))
                            Text("${lang.nativeName} (${lang.englishName})", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showAddLangDialog = false }) { Text(strings.close) } },
        )
    }
}

@Composable
private fun ProfileMenuRow(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = color)
            }
            Spacer(Modifier.width(14.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        }
    }
}
