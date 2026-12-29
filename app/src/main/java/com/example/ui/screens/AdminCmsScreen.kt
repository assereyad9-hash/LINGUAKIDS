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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CefrLevel
import com.example.data.CustomLesson
import com.example.data.SkillType
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.ui.theme.CoralPink
import com.example.ui.theme.LinguaPurple
import com.example.ui.theme.MintGreenDark

@Composable
fun AdminCmsScreen(
    lessons: List<CustomLesson>,
    onSaveLesson: (
        lessonId: String?,
        title: String,
        description: String,
        language: AppLanguage,
        cefrLevel: CefrLevel,
        skill: SkillType,
        wordTerm: String,
        wordTranslation: String,
        exampleSentence: String,
        published: Boolean,
    ) -> Unit,
    onDeleteLesson: (String) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val strings = LocalStrings.current
    var showCreate by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .padding(16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_btn")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back)
                    }
                    Text(strings.adminContent, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 84.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(lessons, key = { it.id }) { item ->
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 3.dp,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${item.language} • ${item.cefrLevel} • ${item.title}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("${item.wordTerm} — ${item.wordTranslation}", style = MaterialTheme.typography.bodyMedium)
                                    Text(if (item.published) "Published" else "Draft", style = MaterialTheme.typography.labelSmall, color = MintGreenDark)
                                }
                                IconButton(onClick = { onDeleteLesson(item.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = CoralPink)
                                }
                            }
                        }
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { showCreate = true },
            containerColor = LinguaPurple,
            contentColor = Color.White,
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp).testTag("admin_add_lesson_fab"),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = strings.createLesson)
        }
    }

    if (showCreate) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var term by remember { mutableStateOf("") }
        var trans by remember { mutableStateOf("") }
        var ex by remember { mutableStateOf("") }
        var published by remember { mutableStateOf(true) }
        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text(strings.createLesson) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Lesson Title") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, singleLine = true)
                    OutlinedTextField(value = term, onValueChange = { term = it }, label = { Text("Key Word") }, singleLine = true)
                    OutlinedTextField(value = trans, onValueChange = { trans = it }, label = { Text("Translation") }, singleLine = true)
                    OutlinedTextField(value = ex, onValueChange = { ex = it }, label = { Text("Example Sentence") }, singleLine = true)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(strings.publish, modifier = Modifier.weight(1f))
                        Switch(checked = published, onCheckedChange = { published = it })
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (title.length >= 2 && term.isNotBlank() && trans.isNotBlank()) {
                            onSaveLesson(null, title, desc, AppLanguage.ENGLISH, CefrLevel.A1, SkillType.VOCAB, term, trans, ex, published)
                            showCreate = false
                        }
                    },
                ) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showCreate = false }) { Text(strings.cancel) }
            },
        )
    }
}
