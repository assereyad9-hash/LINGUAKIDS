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
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.GameResult
import com.example.data.GameType
import com.example.localization.LocalStrings
import com.example.ui.components.OwlMascot
import com.example.ui.components.OwlMood
import com.example.ui.theme.CoralPink
import com.example.ui.theme.CoralPinkDark
import com.example.ui.theme.LinguaPurple
import com.example.ui.theme.LinguaPurpleDark
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenDark
import com.example.ui.theme.OrangePop
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueDark
import com.example.ui.theme.SunshineAmber

@Composable
fun GamesHubScreen(
    recentResults: List<GameResult>,
    onOpenGame: (GameType) -> Unit,
) {
    val strings = LocalStrings.current

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(strings.games, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                        Text("Play, practice & win XP!", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    OwlMascot(size = 64.dp, mood = OwlMood.CELEBRATING)
                }
            }

            // 2x2 vibrant colorful game grid matching the visual concept PDF!
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    GameCardTile(
                        title = strings.wordMatch,
                        subtitle = strings.wordMatchDesc,
                        icon = Icons.Rounded.Extension,
                        colors = listOf(MintGreen, MintGreenDark),
                        onClick = { onOpenGame(GameType.WORD_MATCH) },
                        modifier = Modifier.weight(1f),
                        testTag = "game_card_word_match",
                    )
                    GameCardTile(
                        title = strings.sentenceOrder,
                        subtitle = strings.sentenceOrderDesc,
                        icon = Icons.Rounded.SortByAlpha,
                        colors = listOf(OrangePop, Color(0xFFD9532F)),
                        onClick = { onOpenGame(GameType.SENTENCE_ORDER) },
                        modifier = Modifier.weight(1f),
                        testTag = "game_card_sentence_order",
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    GameCardTile(
                        title = strings.memoryGame,
                        subtitle = strings.memoryGameDesc,
                        icon = Icons.Rounded.GridView,
                        colors = listOf(CoralPink, CoralPinkDark),
                        onClick = { onOpenGame(GameType.MEMORY) },
                        modifier = Modifier.weight(1f),
                        testTag = "game_card_memory",
                    )
                    GameCardTile(
                        title = strings.wordGuess,
                        subtitle = strings.wordGuessDesc,
                        icon = Icons.Rounded.Spellcheck,
                        colors = listOf(LinguaPurple, LinguaPurpleDark),
                        onClick = { onOpenGame(GameType.WORD_GUESS) },
                        modifier = Modifier.weight(1f),
                        testTag = "game_card_word_guess",
                    )
                }
            }

            if (recentResults.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(6.dp))
                    Text("Recent High Scores", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                items(recentResults.take(5).size) { idx ->
                    val r = recentResults[idx]
                    val gt = GameType.fromNameSafe(r.gameType)
                    val title = when (gt) {
                        GameType.WORD_MATCH -> strings.wordMatch
                        GameType.SENTENCE_ORDER -> strings.sentenceOrder
                        GameType.MEMORY -> strings.memoryGame
                        GameType.WORD_GUESS -> strings.wordGuess
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(SkyBlue.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = SunshineAmber)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${r.language} • ${r.accuracy}%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("+${r.xpEarned} XP", style = MaterialTheme.typography.titleMedium, color = MintGreenDark, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GameCardTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    colors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String,
) {
    val shape = RoundedCornerShape(26.dp)
    Box(
        modifier = modifier
            .height(164.dp)
            .shadow(6.dp, shape)
            .clip(shape)
            .background(Brush.verticalGradient(colors))
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = title, tint = Color.White, modifier = Modifier.size(34.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = title,
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = subtitle,
                color = Color.White.copy(alpha = 0.9f),
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
            )
        }
    }
}
