package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumData
import com.example.data.DailyChallengeDef
import com.example.data.UserProfile
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.ui.components.CircularFlag
import com.example.ui.components.OwlMascot
import com.example.ui.components.OwlMood
import com.example.ui.components.QuickAccessTile
import com.example.ui.components.StatTileCard
import com.example.ui.theme.CoralPink
import com.example.ui.theme.CoralPinkDark
import com.example.ui.theme.LinguaPurple
import com.example.ui.theme.LinguaPurpleDark
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenDark
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueDark
import com.example.ui.theme.SunshineAmber
import com.example.ui.theme.SunshineYellow

@Composable
fun DashboardScreen(
    profile: UserProfile,
    unlockedBadgesCount: Int,
    onOpenLearn: () -> Unit,
    onOpenGames: () -> Unit,
    onOpenAiTutor: () -> Unit,
    onOpenQuickQuiz: () -> Unit,
    onOpenVocabLibrary: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenSettings: () -> Unit,
    onClaimChallenge: (DailyChallengeDef) -> Unit,
    onSwitchLanguage: () -> Unit,
    onSpeakGreeting: (AppLanguage) -> Unit,
) {
    val strings = LocalStrings.current
    val learningLang = AppLanguage.fromNameSafe(profile.learningLanguage)
    val cefr = CurriculumData.cefrForXp(profile.xp)
    val nextThreshold = when (cefr.ordinal) {
        0 -> 250; 1 -> 650; 2 -> 1200; 3 -> 2000; 4 -> 3000; else -> 4000
    }
    val levelProgress = ((profile.xp - cefr.xpThreshold).toFloat() / (nextThreshold - cefr.xpThreshold).coerceAtLeast(1))
        .coerceIn(0.05f, 1f)

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header Greeting Row matching PDF
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OwlMascot(size = 54.dp, mood = OwlMood.HAPPY)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${strings.helloUser}, ${profile.displayName}!",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                        Text(
                            text = "${strings.levelLabel}: ${cefr.name} • ${cefr.label}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = { onSpeakGreeting(learningLang) },
                        modifier = Modifier.testTag("dashboard_greeting_tts_btn"),
                    ) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = strings.replayAudio, tint = SkyBlueDark)
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("dashboard_settings_btn"),
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = strings.settings, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Active Learning Language Progress Card
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSwitchLanguage() }
                        .testTag("active_language_card"),
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        SkyBlue.copy(alpha = 0.14f),
                                        LinguaPurple.copy(alpha = 0.10f),
                                    )
                                )
                            )
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularFlag(language = learningLang, size = 56.dp, borderColor = Color.White, borderWidth = 3.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = learningLang.nativeName,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "${(levelProgress * 100).toInt()}%",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MintGreenDark,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Text(
                                text = "${strings.levelLabel} ${cefr.name} • ${profile.xp} / $nextThreshold XP",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { levelProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                color = MintGreen,
                                trackColor = Color.White.copy(alpha = 0.8f),
                                strokeCap = StrokeCap.Round,
                            )
                        }
                    }
                }
            }

            // 3 Glossy Stat Tiles (XP Points, Day Streak, Badges)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StatTileCard(
                        value = profile.xp.toString(),
                        label = strings.points,
                        icon = Icons.Rounded.Star,
                        accentColor = SunshineAmber,
                        modifier = Modifier.weight(1f).clickable { onOpenAnalytics() },
                    )
                    StatTileCard(
                        value = profile.streakDays.toString(),
                        label = strings.dayStreak,
                        icon = Icons.Rounded.LocalFireDepartment,
                        accentColor = CoralPink,
                        modifier = Modifier.weight(1f),
                    )
                    StatTileCard(
                        value = unlockedBadgesCount.toString(),
                        label = strings.badges,
                        icon = Icons.Rounded.EmojiEvents,
                        accentColor = LinguaPurple,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Cheerful Owl Encouragement Banner matching PDF
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color.Transparent,
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(
                                    listOf(SunshineYellow, Color(0xFFFFB703))
                                )
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OwlMascot(size = 76.dp, mood = OwlMood.WAVING)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.greatJob,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFF451A03),
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = strings.greatJobHint,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF78350F),
                            )
                        }
                    }
                }
            }

            // Quick Access Grid (Lessons, Games, AI Tutor, Tests) matching PDF colors!
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(strings.quickAccess, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        text = strings.myVocabulary,
                        style = MaterialTheme.typography.labelLarge,
                        color = SkyBlueDark,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onOpenVocabLibrary() }
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickAccessTile(
                        title = strings.lessons,
                        icon = Icons.Rounded.Book,
                        colors = listOf(LinguaPurple, LinguaPurpleDark),
                        onClick = onOpenLearn,
                        modifier = Modifier.weight(1f),
                        testTag = "quick_lessons_btn",
                    )
                    QuickAccessTile(
                        title = strings.games,
                        icon = Icons.Rounded.SportsEsports,
                        colors = listOf(MintGreen, MintGreenDark),
                        onClick = onOpenGames,
                        modifier = Modifier.weight(1f),
                        testTag = "quick_games_btn",
                    )
                    QuickAccessTile(
                        title = strings.aiTutor,
                        icon = Icons.Rounded.AutoAwesome,
                        colors = listOf(SkyBlue, SkyBlueDark),
                        onClick = onOpenAiTutor,
                        modifier = Modifier.weight(1f),
                        testTag = "quick_ai_tutor_btn",
                    )
                    QuickAccessTile(
                        title = strings.tests,
                        icon = Icons.Rounded.Quiz,
                        colors = listOf(CoralPink, CoralPinkDark),
                        onClick = onOpenQuickQuiz,
                        modifier = Modifier.weight(1f),
                        testTag = "quick_tests_btn",
                    )
                }
            }

            // Daily Challenges
            item {
                Text(strings.dailyChallenges, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CurriculumData.dailyChallenges.forEach { ch ->
                        val prog = ch.progress(profile).coerceAtMost(ch.target)
                        val done = prog >= ch.target
                        val claimed = ch.id in profile.claimedChallenges
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp,
                            shadowElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(if (done) MintGreen.copy(alpha = 0.2f) else SkyBlue.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.Notifications,
                                        contentDescription = null,
                                        tint = if (done) MintGreenDark else SkyBlueDark,
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ch.title, style = MaterialTheme.typography.titleMedium)
                                    Text("${ch.subtitle} ($prog/${ch.target})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.height(4.dp))
                                    LinearProgressIndicator(
                                        progress = { prog.toFloat() / ch.target.coerceAtLeast(1) },
                                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                                        color = if (done) MintGreen else SkyBlue,
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Button(
                                    onClick = { onClaimChallenge(ch) },
                                    enabled = done && !claimed,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (claimed) MintGreenDark else SunshineAmber,
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("claim_${ch.id}"),
                                ) {
                                    Text(if (claimed) strings.claimed else "+${ch.xpReward}")
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
