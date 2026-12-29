package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.AchievementUnlock
import com.example.data.CurriculumData
import com.example.data.UserProfile
import com.example.localization.LocalStrings
import com.example.ui.components.BadgeMedallion
import com.example.ui.components.OwlMascot
import com.example.ui.components.OwlMood
import com.example.ui.components.badgeIconFor
import com.example.ui.theme.MintGreenDark
import com.example.ui.theme.SunshineAmber
import com.example.ui.theme.SunshineYellow

@Composable
fun AchievementsScreen(
    profile: UserProfile,
    unlocks: List<AchievementUnlock>,
) {
    val strings = LocalStrings.current
    val unlockedIds = unlocks.map { it.badgeId }.toSet()

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Text(strings.myAchievements, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                Text(
                    "${unlockedIds.size} / ${CurriculumData.badges.size} ${strings.unlocked}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // 2-column glossy medallion grid matching PDF!
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CurriculumData.badges.chunked(2).forEach { rowBadges ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            rowBadges.forEach { badge ->
                                val isUnlocked = badge.id in unlockedIds || badge.isUnlocked(profile)
                                val (icon, color) = badgeIconFor(badge.id)
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    shadowElevation = if (isUnlocked) 5.dp else 1.dp,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        BadgeMedallion(icon = icon, color = color, unlocked = isUnlocked, sizeDp = 64)
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            badge.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                        )
                                        Text(
                                            badge.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = if (isUnlocked) strings.unlocked else "+${badge.xpBonus} XP",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isUnlocked) MintGreenDark else SunshineAmber,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }
                            if (rowBadges.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            // Bottom motivational owl banner matching PDF!
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color.Transparent,
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .background(Brush.horizontalGradient(listOf(SunshineYellow, Color(0xFFFFB703))))
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OwlMascot(size = 70.dp, mood = OwlMood.CELEBRATING)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(strings.keepGoing, style = MaterialTheme.typography.headlineMedium, color = Color(0xFF451A03), fontWeight = FontWeight.Bold)
                            Text(strings.keepGoingDesc, style = MaterialTheme.typography.bodyLarge, color = Color(0xFF78350F))
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
