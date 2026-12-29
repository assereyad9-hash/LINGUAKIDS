package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.SpeechController
import com.example.data.VocabularyWord
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.ui.components.CircularFlag
import com.example.ui.components.OwlMascot
import com.example.ui.components.OwlMood
import com.example.ui.theme.CoralPink
import com.example.ui.theme.LinguaPurple
import com.example.ui.theme.MintGreenDark
import com.example.ui.theme.SkyBlueDark

@Composable
fun VocabLibraryScreen(
    words: List<VocabularyWord>,
    learningLang: AppLanguage,
    nativeLang: AppLanguage,
    speechController: SpeechController,
    onAddWord: (term: String, translation: String, phonetic: String, example: String, category: String) -> Unit,
    onToggleMastered: (VocabularyWord) -> Unit,
    onDeleteWord: (VocabularyWord) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val strings = LocalStrings.current
    var query by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    val filtered = remember(words, query) {
        if (query.isBlank()) words
        else words.filter {
            it.term.contains(query, ignoreCase = true) ||
                it.translation.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("vocab_back_btn")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back)
                    }
                    Text(strings.myVocabulary, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("${words.size}", style = MaterialTheme.typography.titleMedium, color = LinguaPurple, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    placeholder = { Text(strings.searchWords) },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth().testTag("vocab_search_input"),
                )
                Spacer(Modifier.height(12.dp))
                if (filtered.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        OwlMascot(size = 96.dp, mood = OwlMood.HAPPY)
                        Spacer(Modifier.height(10.dp))
                        Text(strings.noWordsYet, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 84.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(filtered, key = { it.id }) { word ->
                            val lang = AppLanguage.fromNameSafe(word.language)
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = 3.dp,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    CircularFlag(language = lang, size = 34.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(word.term, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(word.translation, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        if (word.phonetic.isNotBlank()) {
                                            Text("/${word.phonetic}/", style = MaterialTheme.typography.labelSmall, color = SkyBlueDark)
                                        }
                                    }
                                    IconButton(onClick = { speechController.speak(word.term, lang) }) {
                                        Icon(Icons.Rounded.VolumeUp, contentDescription = strings.replayAudio, tint = SkyBlueDark)
                                    }
                                    IconButton(onClick = { onToggleMastered(word) }) {
                                        Icon(
                                            imageVector = if (word.mastered) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                            contentDescription = strings.mastered,
                                            tint = if (word.mastered) MintGreenDark else MaterialTheme.colorScheme.outline,
                                        )
                                    }
                                    IconButton(onClick = { onDeleteWord(word) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = CoralPink)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = LinguaPurple,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("vocab_add_fab"),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = strings.addWord)
        }
    }

    if (showAddDialog) {
        var term by remember { mutableStateOf("") }
        var trans by remember { mutableStateOf("") }
        var phonetic by remember { mutableStateOf("") }
        var example by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("${strings.addWord} (${learningLang.nativeName})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = term, onValueChange = { term = it }, label = { Text("Word (${learningLang.englishName})") }, singleLine = true)
                    OutlinedTextField(value = trans, onValueChange = { trans = it }, label = { Text("Translation (${nativeLang.englishName})") }, singleLine = true)
                    OutlinedTextField(value = phonetic, onValueChange = { phonetic = it }, label = { Text("Pronunciation hint") }, singleLine = true)
                    OutlinedTextField(value = example, onValueChange = { example = it }, label = { Text("Example sentence") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onAddWord(term, trans, phonetic, example, "Personal")
                        showAddDialog = false
                    },
                ) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text(strings.cancel) }
            },
        )
    }
}
