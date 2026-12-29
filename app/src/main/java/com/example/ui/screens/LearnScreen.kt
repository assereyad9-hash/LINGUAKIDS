package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CefrLevel
import com.example.data.CurriculumData
import com.example.data.CustomLesson
import com.example.data.LessonProgress
import com.example.data.LessonUnit
import com.example.data.SkillType
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.ui.components.CircularFlag
import com.example.ui.theme.CoralPink
import com.example.ui.theme.LinguaPurple
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenDark
import com.example.ui.theme.OrangePop
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueDark
import com.example.ui.theme.SunshineAmber
import com.example.ui.theme.SunshineYellow

@Composable
fun LearnScreen(
    learningLanguage: AppLanguage,
    progressList: List<LessonProgress>,
    customLessons: List<CustomLesson>,
    onStartLesson: (LessonUnit) -> Unit,
    onChangeLanguage: (AppLanguage) -> Unit,
) {
    val strings = LocalStrings.current
    var selectedCefr by remember { mutableStateOf<CefrLevel?>(null) }
    var selectedSkill by remember { mutableStateOf<SkillType?>(null) }

    val progressMap = remember(progressList, learningLanguage) {
        progressList.filter { it.language == learningLanguage.name }.associateBy { it.lessonId }
    }

    val filteredLessons = remember(selectedCefr, selectedSkill) {
        CurriculumData.lessons.filter { unit ->
            (selectedCefr == null || unit.cefrLevel == selectedCefr) &&
                (selectedSkill == null || unit.skill == selectedSkill)
        }
    }

    val publishedCustom = remember(customLessons, learningLanguage) {
        customLessons.filter { it.published && it.language == learningLanguage.name }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(strings.learningPath, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .border(
                                        if (lang == learningLanguage) 3.dp else 1.dp,
                                        if (lang == learningLanguage) SunshineYellow else Color.Transparent,
                                        CircleShape,
                                    )
                                    .clickable { onChangeLanguage(lang) },
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularFlag(language = lang, size = 34.dp)
                            }
                        }
                    }
                }
            }

            // CEFR Level Selector (A1 - C2)
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = selectedCefr == null,
                        onClick = { selectedCefr = null },
                        label = { Text(strings.allSkills) },
                        modifier = Modifier.testTag("cefr_all"),
                    )
                    CefrLevel.entries.forEach { lvl ->
                        FilterChip(
                            selected = selectedCefr == lvl,
                            onClick = { selectedCefr = if (selectedCefr == lvl) null else lvl },
                            label = { Text("${lvl.name} • ${lvl.label}") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LinguaPurple,
                                selectedLabelColor = Color.White,
                            ),
                            modifier = Modifier.testTag("cefr_${lvl.name}"),
                        )
                    }
                }
            }

            // Skill Filters
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = selectedSkill == null,
                        onClick = { selectedSkill = null },
                        label = { Text(strings.allSkills) },
                    )
                    SkillType.entries.forEach { sk ->
                        val skLabel = when (sk) {
                            SkillType.VOCAB -> strings.vocab
                            SkillType.GRAMMAR -> strings.grammar
                            SkillType.LISTENING -> strings.listening
                            SkillType.READING -> strings.reading
                            SkillType.WRITING -> strings.writing
                            SkillType.SPEAKING -> strings.speaking
                        }
                        FilterChip(
                            selected = selectedSkill == sk,
                            onClick = { selectedSkill = if (selectedSkill == sk) null else sk },
                            label = { Text(skLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SkyBlue,
                                selectedLabelColor = Color.White,
                            ),
                        )
                    }
                }
            }

            items(filteredLessons, key = { it.id }) { unit ->
                val prog = progressMap[unit.id]
                val done = prog?.completed == true
                val (icon, color) = skillStyle(unit.skill)
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onStartLesson(unit) }
                        .testTag("lesson_card_${unit.id}"),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Brush.verticalGradient(listOf(color.copy(alpha = 0.85f), color))),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(icon, contentDescription = unit.title, tint = Color.White, modifier = Modifier.size(30.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(color.copy(alpha = 0.16f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp),
                                ) {
                                    Text(unit.cefrLevel.name, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold)
                                }
                                Text("+${unit.xpReward} XP", style = MaterialTheme.typography.labelSmall, color = SunshineAmber, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(unit.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(unit.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (done) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Completed", tint = MintGreenDark, modifier = Modifier.size(30.dp))
                                Row {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = SunshineYellow, modifier = Modifier.size(14.dp))
                                    Text("${prog?.bestScore ?: 100}%", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(SkyBlue.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = strings.startLesson, tint = SkyBlueDark, modifier = Modifier.size(26.dp))
                            }
                        }
                    }
                }
            }

            if (publishedCustom.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(4.dp))
                    Text(strings.customLessons, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                items(publishedCustom, key = { it.id }) { custom ->
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("${custom.cefrLevel} • ${custom.title}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${custom.wordTerm} — ${custom.wordTranslation}", style = MaterialTheme.typography.bodyMedium)
                            if (custom.exampleSentence.isNotBlank()) {
                                Text(custom.exampleSentence, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

private fun skillStyle(skill: SkillType): Pair<ImageVector, Color> = when (skill) {
    SkillType.VOCAB -> Icons.Rounded.MenuBook to SkyBlue
    SkillType.GRAMMAR -> Icons.Rounded.Spellcheck to LinguaPurple
    SkillType.LISTENING -> Icons.Rounded.Headphones to MintGreen
    SkillType.READING -> Icons.Rounded.AutoStories to OrangePop
    SkillType.WRITING -> Icons.Rounded.Edit to CoralPink
    SkillType.SPEAKING -> Icons.Rounded.Mic to Color(0xFF0EA5E9)
}
