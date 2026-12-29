package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.audio.LinguaAudioEngine
import com.example.audio.SoundEffect
import com.example.audio.SpeechController
import com.example.data.CurriculumData
import com.example.data.GameType
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.ui.components.GlossyGradientButton
import com.example.ui.theme.CoralPink
import com.example.ui.theme.LinguaPurple
import com.example.ui.theme.LinguaPurpleDark
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenDark
import com.example.ui.theme.OrangePop
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueDark
import com.example.ui.theme.SunshineAmber
import kotlinx.coroutines.delay

@Composable
fun GamePlayScreen(
    gameType: GameType,
    targetLang: AppLanguage,
    nativeLang: AppLanguage,
    speechController: SpeechController,
    audioEngine: LinguaAudioEngine,
    onGameFinished: (score: Int, xpEarned: Int, accuracy: Int) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val strings = LocalStrings.current
    val title = when (gameType) {
        GameType.WORD_MATCH -> strings.wordMatch
        GameType.SENTENCE_ORDER -> strings.sentenceOrder
        GameType.MEMORY -> strings.memoryGame
        GameType.WORD_GUESS -> strings.wordGuess
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("game_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back)
                }
                Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            when (gameType) {
                GameType.WORD_MATCH -> WordMatchGame(targetLang, nativeLang, speechController, audioEngine, onGameFinished)
                GameType.SENTENCE_ORDER -> SentenceOrderGame(targetLang, nativeLang, speechController, audioEngine, onGameFinished)
                GameType.MEMORY -> MemoryMatchGame(targetLang, nativeLang, speechController, audioEngine, onGameFinished)
                GameType.WORD_GUESS -> WordGuessGame(targetLang, nativeLang, speechController, audioEngine, onGameFinished)
            }
        }
    }
}

@Composable
private fun WordMatchGame(
    targetLang: AppLanguage,
    nativeLang: AppLanguage,
    speechController: SpeechController,
    audioEngine: LinguaAudioEngine,
    onFinished: (Int, Int, Int) -> Unit,
) {
    val strings = LocalStrings.current
    val pairs = remember(targetLang) { CurriculumData.vocabList.shuffled().take(5) }
    val leftWords = remember(pairs) { pairs.shuffled() }
    val rightWords = remember(pairs) { pairs.shuffled() }

    var selectedLeft by remember { mutableStateOf<String?>(null) }
    var selectedRight by remember { mutableStateOf<String?>(null) }
    var matchedKeys by remember { mutableStateOf<Set<String>>(emptySet()) }
    var mistakes by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(selectedLeft, selectedRight) {
        val l = selectedLeft
        val r = selectedRight
        if (l != null && r != null) {
            if (l == r) {
                audioEngine.playSfx(SoundEffect.CORRECT)
                matchedKeys = matchedKeys + l
                score += 20
                if (matchedKeys.size == pairs.size && !finished) {
                    finished = true
                    val acc = ((pairs.size.toFloat() / (pairs.size + mistakes)) * 100f).toInt().coerceIn(40, 100)
                    delay(350)
                    onFinished(score, 45, acc)
                }
            } else {
                audioEngine.playSfx(SoundEffect.INCORRECT)
                mistakes++
                delay(280)
            }
            selectedLeft = null
            selectedRight = null
        }
    }

    Text("${strings.points}: $score • ${matchedKeys.size}/${pairs.size}", style = MaterialTheme.typography.titleMedium, color = LinguaPurpleDark, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(14.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            leftWords.forEach { item ->
                val done = item.key in matchedKeys
                val sel = selectedLeft == item.key
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = when {
                        done -> MintGreen.copy(alpha = 0.25f)
                        sel -> SkyBlue.copy(alpha = 0.25f)
                        else -> MaterialTheme.colorScheme.surface
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .border(2.dp, if (done) MintGreenDark else if (sel) SkyBlueDark else MaterialTheme.colorScheme.outline.copy(0.4f), RoundedCornerShape(18.dp))
                        .clickable(enabled = !done) {
                            selectedLeft = item.key
                            speechController.speak(item.word(targetLang), targetLang)
                        },
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                        Text(item.word(targetLang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    }
                }
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rightWords.forEach { item ->
                val done = item.key in matchedKeys
                val sel = selectedRight == item.key
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = when {
                        done -> MintGreen.copy(alpha = 0.25f)
                        sel -> LinguaPurple.copy(alpha = 0.22f)
                        else -> MaterialTheme.colorScheme.surface
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .border(2.dp, if (done) MintGreenDark else if (sel) LinguaPurpleDark else MaterialTheme.colorScheme.outline.copy(0.4f), RoundedCornerShape(18.dp))
                        .clickable(enabled = !done) { selectedRight = item.key },
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                        Text(item.word(nativeLang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SentenceOrderGame(
    targetLang: AppLanguage,
    nativeLang: AppLanguage,
    speechController: SpeechController,
    audioEngine: LinguaAudioEngine,
    onFinished: (Int, Int, Int) -> Unit,
) {
    val strings = LocalStrings.current
    var round by remember { mutableIntStateOf(0) }
    val puzzle = CurriculumData.sentencePuzzles[round % CurriculumData.sentencePuzzles.size]
    val correctWords = puzzle.words[targetLang] ?: puzzle.words[AppLanguage.ENGLISH].orEmpty()
    val pool = remember(round, targetLang) { correctWords.shuffled() }

    var chosen by remember(round, targetLang) { mutableStateOf<List<Int>>(emptyList()) }
    var feedback by remember(round, targetLang) { mutableStateOf<String?>(null) }

    Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(puzzle.meaning[nativeLang].orEmpty(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            IconButton(onClick = { speechController.speak(correctWords.joinToString(" "), targetLang) }) {
                Icon(Icons.Rounded.VolumeUp, contentDescription = strings.replayAudio, tint = SkyBlueDark)
            }
            Spacer(Modifier.height(8.dp))
            // Selected sentence box
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            ) {
                FlowRow(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (chosen.isEmpty()) {
                        Text("Tap words below in order...", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        chosen.forEach { idx ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SkyBlue,
                                modifier = Modifier.clickable { chosen = chosen - idx },
                            ) {
                                Text(pool[idx], color = Color.White, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    Spacer(Modifier.height(14.dp))
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        pool.forEachIndexed { idx, word ->
            val used = idx in chosen
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (used) MaterialTheme.colorScheme.surfaceVariant else OrangePop,
                modifier = Modifier.clickable(enabled = !used) {
                    chosen = chosen + idx
                    audioEngine.playSfx(SoundEffect.BUTTON_TAP)
                },
            ) {
                Text(
                    word,
                    color = if (used) Color.Transparent else Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
        }
    }

    if (feedback != null) {
        Spacer(Modifier.height(10.dp))
        Text(feedback.orEmpty(), style = MaterialTheme.typography.titleMedium, color = LinguaPurpleDark, fontWeight = FontWeight.Bold)
    }

    Spacer(Modifier.height(18.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
            onClick = { chosen = emptyList(); feedback = null },
            colors = ButtonDefaults.buttonColors(containerColor = CoralPink),
            modifier = Modifier.height(54.dp),
        ) {
            Icon(Icons.Rounded.Refresh, contentDescription = "Reset")
        }
        GlossyGradientButton(
            text = strings.checkAnswer,
            enabled = chosen.size == pool.size,
            colors = listOf(MintGreen, MintGreenDark),
            onClick = {
                val built = chosen.map { pool[it] }
                if (built == correctWords) {
                    audioEngine.playSfx(SoundEffect.CORRECT)
                    feedback = strings.excellent
                    if (round + 1 >= CurriculumData.sentencePuzzles.size) {
                        onFinished(120, 55, 100)
                    } else {
                        round++
                    }
                } else {
                    audioEngine.playSfx(SoundEffect.INCORRECT)
                    feedback = "${strings.tryAgain} • Hint: ${correctWords.first()}"
                    chosen = emptyList()
                }
            },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun MemoryMatchGame(
    targetLang: AppLanguage,
    nativeLang: AppLanguage,
    speechController: SpeechController,
    audioEngine: LinguaAudioEngine,
    onFinished: (Int, Int, Int) -> Unit,
) {
    val words = remember(targetLang) { CurriculumData.vocabList.shuffled().take(4) }
    val cards = remember(words) {
        words.flatMap { item ->
            listOf(
                Triple("${item.key}_t", item.key, item.word(targetLang)),
                Triple("${item.key}_n", item.key, item.word(nativeLang)),
            )
        }.shuffled()
    }
    var flipped by remember { mutableStateOf<List<Int>>(emptyList()) }
    var matched by remember { mutableStateOf<Set<String>>(emptySet()) }
    var moves by remember { mutableIntStateOf(0) }

    LaunchedEffect(flipped) {
        if (flipped.size == 2) {
            moves++
            val a = cards[flipped[0]]
            val b = cards[flipped[1]]
            if (a.second == b.second) {
                audioEngine.playSfx(SoundEffect.CORRECT)
                matched = matched + a.second
                flipped = emptyList()
                if (matched.size == words.size) {
                    delay(350)
                    onFinished(100, 50, ((words.size.toFloat() / moves.coerceAtLeast(1)) * 100f).toInt().coerceIn(50, 100))
                }
            } else {
                audioEngine.playSfx(SoundEffect.INCORRECT)
                delay(650)
                flipped = emptyList()
            }
        }
    }

    Text("Pairs: ${matched.size}/${words.size} • Moves: $moves", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(14.dp))
    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        cards.chunked(2).forEachIndexed { rowIdx, pairRow ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pairRow.forEachIndexed { colIdx, card ->
                    val globalIdx = rowIdx * 2 + colIdx
                    val isOpen = globalIdx in flipped || card.second in matched
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = if (card.second in matched) MintGreen else if (isOpen) SkyBlue else LinguaPurple,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(84.dp)
                            .clickable(enabled = !isOpen && flipped.size < 2) {
                                flipped = flipped + globalIdx
                                if (card.first.endsWith("_t")) speechController.speak(card.third, targetLang)
                            },
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                            Text(
                                text = if (isOpen) card.third else "?",
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordGuessGame(
    targetLang: AppLanguage,
    nativeLang: AppLanguage,
    speechController: SpeechController,
    audioEngine: LinguaAudioEngine,
    onFinished: (Int, Int, Int) -> Unit,
) {
    val strings = LocalStrings.current
    val item = remember(targetLang) {
        CurriculumData.vocabList.firstOrNull { it.word(targetLang).length in 3..8 } ?: CurriculumData.vocabList.first()
    }
    val targetWord = item.word(targetLang).uppercase()
    var guessed by remember(targetWord) { mutableStateOf<Set<Char>>(emptySet()) }
    var wrongTries by remember(targetWord) { mutableIntStateOf(0) }
    var won by remember(targetWord) { mutableStateOf(false) }

    val display = targetWord.map { ch ->
        if (!ch.isLetter() || ch in guessed) ch else '_'
    }.joinToString(" ")

    val alphabet = if (targetLang == AppLanguage.ARABIC) {
        "ابتثجحخدذرزسشصضطظعغفقكلمنهويأإآةى".toList()
    } else {
        ('A'..'Z').toList() + listOf('Ä', 'Ö', 'Ü', 'É', 'È', 'À', 'Œ').filter { it in targetWord }
    }.distinct()

    Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("${strings.hint}: ${item.word(nativeLang)}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = SkyBlueDark)
            Spacer(Modifier.height(10.dp))
            Text(display, style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Star, contentDescription = null, tint = SunshineAmber)
                Text("Mistakes: $wrongTries / 6", style = MaterialTheme.typography.bodyMedium)
                IconButton(onClick = { speechController.speak(item.word(targetLang), targetLang) }) {
                    Icon(Icons.Rounded.VolumeUp, contentDescription = strings.replayAudio, tint = SkyBlueDark)
                }
                IconButton(onClick = {
                    val missing = targetWord.firstOrNull { it.isLetter() && it !in guessed }
                    if (missing != null) guessed = guessed + missing
                }) {
                    Icon(Icons.Rounded.Lightbulb, contentDescription = strings.hint, tint = SunshineAmber)
                }
            }
        }
    }

    Spacer(Modifier.height(16.dp))
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        alphabet.forEach { ch ->
            val used = ch in guessed
            val inWord = ch in targetWord
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = when {
                    used && inWord -> MintGreen
                    used -> CoralPink.copy(alpha = 0.4f)
                    else -> MaterialTheme.colorScheme.surface
                },
                modifier = Modifier
                    .size(48.dp)
                    .border(1.5.dp, MaterialTheme.colorScheme.outline.copy(0.4f), RoundedCornerShape(12.dp))
                    .clickable(enabled = !used && !won && wrongTries < 6) {
                        guessed = guessed + ch
                        if (ch in targetWord) {
                            audioEngine.playSfx(SoundEffect.CORRECT)
                            val allFound = targetWord.all { !it.isLetter() || it in guessed }
                            if (allFound) {
                                won = true
                                onFinished(100, 50, ((6 - wrongTries).coerceAtLeast(1) * 100) / 6)
                            }
                        } else {
                            audioEngine.playSfx(SoundEffect.INCORRECT)
                            wrongTries++
                        }
                    },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(ch.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = if (used) Color.White else MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
    if (wrongTries >= 6 && !won) {
        Spacer(Modifier.height(12.dp))
        Text("Word was: ${item.word(targetLang)}", style = MaterialTheme.typography.titleMedium, color = CoralPink, fontWeight = FontWeight.Bold)
    }
}
