package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.TrendingUp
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.LessonProgress
import com.example.data.SkillType
import com.example.data.UserProfile
import com.example.localization.LocalStrings
import com.example.ui.components.StatTileCard
import com.example.ui.theme.CoralPink
import com.example.ui.theme.LinguaPurple
import com.example.ui.theme.MintGreen
import com.example.ui.theme.OrangePop
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunshineAmber

@Composable
fun AnalyticsScreen(
    profile: UserProfile,
    lessonProgress: List<LessonProgress>,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val strings = LocalStrings.current
    val avgAccuracy = if (lessonProgress.isEmpty()) 0 else {
        lessonProgress.map { it.bestScore }.average().toInt()
    }
    val weekly = profile.weeklyXp.ifEmpty { listOf(0L, 0L, 0L, 0L, 0L, 0L, 0L) }
    val maxWeekly = (weekly.maxOrNull() ?: 10L).coerceAtLeast(10L)
    val dayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("analytics_back_btn")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back)
                    }
                    Text(strings.analytics, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTileCard("${profile.lessonsCompletedCount}", strings.totalLessons, Icons.Rounded.CheckCircle, MintGreen, Modifier.weight(1f))
                    StatTileCard("$avgAccuracy%", strings.accuracy, Icons.Rounded.TrendingUp, SkyBlue, Modifier.weight(1f))
                    StatTileCard("${profile.wordsSavedCount}", strings.vocab, Icons.Rounded.AutoAwesome, LinguaPurple, Modifier.weight(1f))
                }
            }

            // Native Compose Canvas Weekly XP Bar Chart
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(strings.weeklyXp, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(14.dp))
                        val barColors = listOf(SkyBlue, LinguaPurple, MintGreen, SunshineAmber, CoralPink, OrangePop, SkyBlue)
                        Canvas(modifier = Modifier.fillMaxWidth().height(160.dp)) {
                            val count = 7
                            val slotW = size.width / count
                            val barW = slotW * 0.56f
                            for (i in 0 until count) {
                                val value = weekly.getOrElse(i) { 0L }
                                val ratio = (value.toFloat() / maxWeekly.toFloat()).coerceIn(0.06f, 1f)
                                val barH = size.height * ratio
                                val x = i * slotW + (slotW - barW) / 2f
                                val y = size.height - barH
                                drawRoundRect(
                                    color = barColors[i % barColors.size],
                                    topLeft = Offset(x, y),
                                    size = Size(barW, barH),
                                    cornerRadius = CornerRadius(18f, 18f),
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                            dayLabels.forEach { d ->
                                Text(d, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // 6-Skill Breakdown
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(strings.skillBreakdown, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        val skillColors = listOf(SkyBlue, LinguaPurple, MintGreen, OrangePop, CoralPink, SunshineAmber)
                        val maxSkill = (profile.skillScores.values.maxOrNull() ?: 5L).coerceAtLeast(5L)
                        SkillType.entries.forEachIndexed { idx, skill ->
                            val count = profile.skillScores[skill.name] ?: 0L
                            val label = when (skill) {
                                SkillType.VOCAB -> strings.vocab
                                SkillType.GRAMMAR -> strings.grammar
                                SkillType.LISTENING -> strings.listening
                                SkillType.READING -> strings.reading
                                SkillType.WRITING -> strings.writing
                                SkillType.SPEAKING -> strings.speaking
                            }
                            Column {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(label, style = MaterialTheme.typography.titleMedium)
                                    Text("$count", style = MaterialTheme.typography.labelLarge, color = skillColors[idx])
                                }
                                Spacer(Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { (count.toFloat() / maxSkill.toFloat()).coerceIn(0.04f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(6.dp)),
                                    color = skillColors[idx],
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    strokeCap = StrokeCap.Round,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
