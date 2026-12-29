package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.audio.LinguaAudioEngine
import com.example.audio.SoundEffect
import com.example.audio.SpeechController
import com.example.data.CurriculumData
import com.example.data.LessonUnit
import com.example.data.SkillType
import com.example.data.VocabItem
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.ui.components.CircularFlag
import com.example.ui.components.GlossyGradientButton
import com.example.ui.components.VocabPictureCard
import com.example.ui.theme.CoralPink
import com.example.ui.theme.LinguaPurple
import com.example.ui.theme.LinguaPurpleDark
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenDark
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueDark
import com.example.ui.theme.SunshineAmber
import com.example.ui.theme.SunshineYellow

@Composable
fun LessonPlayerScreen(
    unit: LessonUnit,
    targetLang: AppLanguage,
    nativeLang: AppLanguage,
    speechController: SpeechController,
    audioEngine: LinguaAudioEngine,
    onSaveWord: (VocabItem) -> Unit,
    onComplete: (scorePercent: Int) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val strings = LocalStrings.current
    val items = remember(unit) {
        unit.wordKeys.mapNotNull { CurriculumData.vocabByKey[it] }.ifEmpty { CurriculumData.vocabList.take(4) }
    }

    var stepIndex by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var checked by remember { mutableStateOf(false) }
    var typedAnswer by remember { mutableStateOf("") }
    var spokenText by remember { mutableStateOf("") }
    var isListeningMic by remember { mutableStateOf(false) }
    var micNotice by remember { mutableStateOf<String?>(null) }

    val totalSteps = when (unit.skill) {
        SkillType.GRAMMAR, SkillType.READING -> 2
        else -> items.size
    }
    val safeStep = stepIndex.coerceIn(0, (totalSteps - 1).coerceAtLeast(0))
    val currentItem = items[safeStep % items.size]

    val quizOptions = remember(currentItem, targetLang, unit.skill) {
        val distractors = CurriculumData.vocabList.filter { it.key != currentItem.key }.shuffled().take(3)
        (listOf(currentItem) + distractors).shuffled()
    }
    val correctOptIdx = quizOptions.indexOfFirst { it.key == currentItem.key }.coerceAtLeast(0)

    // Real SpeechRecognizer for Speaking Practice
    val context = LocalContext.current
    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) micNotice = "Microphone permission needed for speaking practice."
    }

    val speechRecognizer = remember(context) {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }
    DisposableEffect(speechRecognizer) {
        onDispose { speechRecognizer?.destroy() }
    }

    fun startSpeechPractice(expectedWord: String) {
        val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (!hasPerm) {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            return
        }
        val rec = speechRecognizer
        if (rec == null) {
            micNotice = "Speech recognition unavailable on this device. Tap Listen to practice!"
            return
        }
        micNotice = null
        isListeningMic = true
        rec.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isListeningMic = false }
            override fun onError(error: Int) {
                isListeningMic = false
                micNotice = "Didn't catch that. Tap mic and try speaking clearly!"
            }
            override fun onResults(results: Bundle?) {
                isListeningMic = false
                val heard = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                spokenText = heard
                val match = heard.lowercase().contains(expectedWord.lowercase()) ||
                    expectedWord.lowercase().contains(heard.lowercase()) && heard.length >= 2
                checked = true
                if (match) {
                    audioEngine.playSfx(SoundEffect.CORRECT)
                    correctCount++
                } else {
                    audioEngine.playSfx(SoundEffect.INCORRECT)
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, targetLang.code)
        }
        rec.startListening(intent)
    }

    fun advanceOrFinish() {
        if (stepIndex + 1 < totalSteps) {
            stepIndex++
            selectedOption = null
            checked = false
            typedAnswer = ""
            spokenText = ""
            micNotice = null
        } else {
            val pct = ((correctCount.toFloat() / totalSteps.coerceAtLeast(1)) * 100f).toInt().coerceIn(50, 100)
            onComplete(pct)
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar with progress matching PDF
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("lesson_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back)
                }
                LinearProgressIndicator(
                    progress = { (safeStep + 1f) / totalSteps.coerceAtLeast(1) },
                    modifier = Modifier
                        .weight(1f)
                        .height(12.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = MintGreen,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round,
                )
                Spacer(Modifier.width(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = SunshineAmber, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(2.dp))
                    Text("${unit.xpReward}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(unit.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(14.dp))

            when (unit.skill) {
                SkillType.GRAMMAR -> {
                    val g = remember(unit, targetLang) { CurriculumData.grammarFor(unit.cefrLevel, targetLang) }
                    if (safeStep == 0) {
                        Surface(
                            shape = RoundedCornerShape(26.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 6.dp,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(g.ruleTitle, style = MaterialTheme.typography.titleLarge, color = LinguaPurpleDark, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(SkyBlue.copy(alpha = 0.16f))
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                ) {
                                    Text(g.formula, style = MaterialTheme.typography.titleMedium, color = SkyBlueDark, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(g.explanation, style = MaterialTheme.typography.bodyLarge)
                                Spacer(Modifier.height(12.dp))
                                g.examples.forEach { (lang, ex) ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { speechController.speak(ex, lang) }
                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        CircularFlag(language = lang, size = 26.dp)
                                        Spacer(Modifier.width(10.dp))
                                        Text(ex, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                        Icon(Icons.Rounded.VolumeUp, contentDescription = strings.replayAudio, tint = SkyBlueDark, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        GlossyGradientButton(
                            text = strings.next,
                            onClick = { correctCount++; advanceOrFinish() },
                            colors = listOf(LinguaPurple, LinguaPurpleDark),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        MultipleChoiceBlock(
                            prompt = g.question,
                            options = g.options,
                            correctIndex = g.correctIndex,
                            selectedIndex = selectedOption,
                            checked = checked,
                            onSelect = { selectedOption = it },
                            onCheck = {
                                checked = true
                                if (selectedOption == g.correctIndex) {
                                    correctCount++
                                    audioEngine.playSfx(SoundEffect.CORRECT)
                                } else audioEngine.playSfx(SoundEffect.INCORRECT)
                            },
                            onNext = ::advanceOrFinish,
                        )
                    }
                }

                SkillType.READING -> {
                    val story = CurriculumData.stories.first()
                    val sents = story.sentences[targetLang] ?: story.sentences[AppLanguage.ENGLISH].orEmpty()
                    if (safeStep == 0) {
                        Surface(
                            shape = RoundedCornerShape(26.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 6.dp,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(story.title[targetLang].orEmpty(), style = MaterialTheme.typography.headlineMedium, color = SkyBlueDark, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(12.dp))
                                sents.forEach { sentence ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { speechController.speak(sentence, targetLang) }
                                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(sentence, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                        Icon(Icons.Rounded.VolumeUp, contentDescription = strings.replayAudio, tint = SkyBlueDark)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        GlossyGradientButton(
                            text = strings.next,
                            onClick = { correctCount++; advanceOrFinish() },
                            colors = listOf(LinguaPurple, LinguaPurpleDark),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        val opts = story.options[targetLang] ?: story.options[AppLanguage.ENGLISH].orEmpty()
                        MultipleChoiceBlock(
                            prompt = story.question[targetLang].orEmpty(),
                            options = opts,
                            correctIndex = story.correctIndex,
                            selectedIndex = selectedOption,
                            checked = checked,
                            onSelect = { selectedOption = it },
                            onCheck = {
                                checked = true
                                if (selectedOption == story.correctIndex) {
                                    correctCount++
                                    audioEngine.playSfx(SoundEffect.CORRECT)
                                } else audioEngine.playSfx(SoundEffect.INCORRECT)
                            },
                            onNext = ::advanceOrFinish,
                        )
                    }
                }

                SkillType.WRITING -> {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 6.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            VocabPictureCard(wordKey = currentItem.key, size = 112.dp)
                            Spacer(Modifier.height(10.dp))
                            Text(currentItem.word(nativeLang), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                            Text("Type in ${targetLang.englishName}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { speechController.speak(currentItem.word(targetLang), targetLang) }) {
                                    Icon(Icons.Rounded.VolumeUp, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.replayAudio)
                                }
                                Button(
                                    onClick = { speechController.speak(currentItem.word(targetLang), targetLang, slow = true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = LinguaPurple),
                                ) {
                                    Icon(Icons.Rounded.SlowMotionVideo, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.slowAudio)
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            OutlinedTextField(
                                value = typedAnswer,
                                onValueChange = { typedAnswer = it },
                                label = { Text("${strings.writing} (${targetLang.nativeName})") },
                                singleLine = true,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.fillMaxWidth().testTag("writing_input"),
                            )
                            if (checked) {
                                Spacer(Modifier.height(10.dp))
                                val ok = typedAnswer.trim().equals(currentItem.word(targetLang).trim(), ignoreCase = true)
                                Text(
                                    text = if (ok) "${strings.excellent} ${currentItem.word(targetLang)}" else "${strings.hint}: ${currentItem.word(targetLang)}",
                                    color = if (ok) MintGreenDark else CoralPink,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    GlossyGradientButton(
                        text = if (checked) strings.next else strings.checkAnswer,
                        onClick = {
                            if (!checked) {
                                checked = true
                                val ok = typedAnswer.trim().equals(currentItem.word(targetLang).trim(), ignoreCase = true)
                                if (ok) {
                                    correctCount++
                                    audioEngine.playSfx(SoundEffect.CORRECT)
                                } else audioEngine.playSfx(SoundEffect.INCORRECT)
                            } else advanceOrFinish()
                        },
                        colors = listOf(LinguaPurple, LinguaPurpleDark),
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "lesson_action_btn",
                    )
                }

                SkillType.SPEAKING -> {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 6.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            VocabPictureCard(wordKey = currentItem.key, size = 112.dp)
                            Spacer(Modifier.height(10.dp))
                            Text(currentItem.word(targetLang), style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold)
                            Text(currentItem.phonetic(targetLang), style = MaterialTheme.typography.titleMedium, color = SkyBlueDark)
                            Text(currentItem.word(nativeLang), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(onClick = { speechController.speak(currentItem.word(targetLang), targetLang) }) {
                                    Icon(Icons.Rounded.VolumeUp, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.replayAudio)
                                }
                                Button(
                                    onClick = { startSpeechPractice(currentItem.word(targetLang)) },
                                    colors = ButtonDefaults.buttonColors(containerColor = if (isListeningMic) CoralPink else MintGreen),
                                    modifier = Modifier.testTag("speaking_mic_btn"),
                                ) {
                                    Icon(Icons.Rounded.Mic, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (isListeningMic) strings.listeningNow else strings.tapToSpeak)
                                }
                            }
                            if (spokenText.isNotBlank()) {
                                Spacer(Modifier.height(10.dp))
                                Text("Heard: \"$spokenText\"", style = MaterialTheme.typography.bodyLarge, color = LinguaPurpleDark, fontWeight = FontWeight.Bold)
                            }
                            if (micNotice != null) {
                                Spacer(Modifier.height(8.dp))
                                Text(micNotice.orEmpty(), style = MaterialTheme.typography.bodySmall, color = CoralPink, textAlign = TextAlign.Center)
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    GlossyGradientButton(
                        text = strings.next,
                        onClick = {
                            if (!checked) correctCount++
                            advanceOrFinish()
                        },
                        colors = listOf(LinguaPurple, LinguaPurpleDark),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                SkillType.VOCAB, SkillType.LISTENING -> {
                    // Glossy Lesson Card matching PDF (Apple + Speaker + 4 choices!)
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 6.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                IconButton(
                                    onClick = { onSaveWord(currentItem) },
                                    modifier = Modifier.testTag("lesson_save_word_btn"),
                                ) {
                                    Icon(Icons.Rounded.BookmarkAdd, contentDescription = strings.saveWord, tint = LinguaPurple)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    IconButton(onClick = { speechController.speak(currentItem.word(targetLang), targetLang, slow = true) }) {
                                        Icon(Icons.Rounded.SlowMotionVideo, contentDescription = strings.slowAudio, tint = LinguaPurple)
                                    }
                                    IconButton(
                                        onClick = { speechController.speak(currentItem.word(targetLang), targetLang) },
                                        modifier = Modifier.testTag("lesson_speak_btn"),
                                    ) {
                                        Icon(Icons.Rounded.VolumeUp, contentDescription = strings.replayAudio, tint = SkyBlueDark)
                                    }
                                }
                            }
                            if (unit.skill == SkillType.VOCAB) {
                                VocabPictureCard(wordKey = currentItem.key, size = 122.dp)
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = currentItem.word(nativeLang),
                                    style = MaterialTheme.typography.displayMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "What is the translation in ${targetLang.englishName}?",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(110.dp)
                                        .clip(CircleShape)
                                        .background(SkyBlue.copy(alpha = 0.16f))
                                        .clickable { speechController.speak(currentItem.word(targetLang), targetLang) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Rounded.VolumeUp, contentDescription = strings.replayAudio, tint = SkyBlueDark, modifier = Modifier.size(54.dp))
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = "Tap the speaker and pick what you hear!",
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    val optionLabels = quizOptions.map {
                        if (unit.skill == SkillType.LISTENING) it.word(nativeLang) else it.word(targetLang)
                    }
                    MultipleChoiceBlock(
                        prompt = null,
                        options = optionLabels,
                        correctIndex = correctOptIdx,
                        selectedIndex = selectedOption,
                        checked = checked,
                        flag = targetLang,
                        onSelect = { idx ->
                            selectedOption = idx
                            if (unit.skill == SkillType.VOCAB) {
                                speechController.speak(quizOptions[idx].word(targetLang), targetLang)
                            }
                        },
                        onCheck = {
                            checked = true
                            if (selectedOption == correctOptIdx) {
                                correctCount++
                                audioEngine.playSfx(SoundEffect.CORRECT)
                            } else {
                                audioEngine.playSfx(SoundEffect.INCORRECT)
                            }
                        },
                        onNext = ::advanceOrFinish,
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun MultipleChoiceBlock(
    prompt: String?,
    options: List<String>,
    correctIndex: Int,
    selectedIndex: Int?,
    checked: Boolean,
    flag: AppLanguage? = null,
    onSelect: (Int) -> Unit,
    onCheck: () -> Unit,
    onNext: () -> Unit,
) {
    val strings = LocalStrings.current
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (!prompt.isNullOrBlank()) {
            Text(prompt, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        options.forEachIndexed { idx, label ->
            val isSelected = selectedIndex == idx
            val isCorrect = idx == correctIndex
            val bg = when {
                checked && isCorrect -> MintGreen.copy(alpha = 0.22f)
                checked && isSelected && !isCorrect -> CoralPink.copy(alpha = 0.20f)
                isSelected -> SkyBlue.copy(alpha = 0.20f)
                else -> MaterialTheme.colorScheme.surface
            }
            val borderColor = when {
                checked && isCorrect -> MintGreenDark
                checked && isSelected && !isCorrect -> CoralPink
                isSelected -> SkyBlueDark
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, borderColor, RoundedCornerShape(20.dp))
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(enabled = !checked) { onSelect(idx) }
                    .testTag("quiz_option_$idx"),
                color = bg,
                shape = RoundedCornerShape(20.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (flag != null) {
                        CircularFlag(language = flag, size = 30.dp)
                        Spacer(Modifier.width(12.dp))
                    }
                    Text(label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    if (checked && isCorrect) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Correct", tint = MintGreenDark)
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        GlossyGradientButton(
            text = if (checked) strings.next else strings.checkAnswer,
            enabled = checked || selectedIndex != null,
            colors = if (checked) listOf(MintGreen, MintGreenDark) else listOf(LinguaPurple, LinguaPurpleDark),
            onClick = { if (checked) onNext() else onCheck() },
            modifier = Modifier.fillMaxWidth(),
            testTag = "quiz_action_btn",
        )
    }
}
