package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.SpeechController
import com.example.data.AiConversation
import com.example.data.UiState
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.ui.components.OwlMascot
import com.example.ui.components.OwlMood
import com.example.ui.theme.CoralPink
import com.example.ui.theme.LinguaPurple
import com.example.ui.theme.MintGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueDark
import com.example.viewmodel.AiTutorViewModel
import com.example.viewmodel.TutorReplyState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiTutorScreen(
    aiViewModel: AiTutorViewModel,
    speechController: SpeechController,
    uiLanguage: AppLanguage,
    targetLanguage: AppLanguage,
    studentName: String,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val strings = LocalStrings.current
    val conversationsState by aiViewModel.conversationsState.collectAsStateWithLifecycle()
    val messages by aiViewModel.messagesState.collectAsStateWithLifecycle()
    val activeConvId by aiViewModel.activeConversationId.collectAsStateWithLifecycle()
    val replyState by aiViewModel.replyState.collectAsStateWithLifecycle()

    var inputText by remember { mutableStateOf("") }
    var selectedTopic by remember { mutableStateOf("Grammar") }
    var showConversationsSheet by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, replyState) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem((messages.size - 1).coerceAtLeast(0))
        }
    }

    val conversations = (conversationsState as? UiState.Success<List<AiConversation>>)?.data ?: emptyList()

    Box(modifier = Modifier.fillMaxSize().imePadding(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
        ) {
            // Header bar matching PDF
            Surface(
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(SkyBlue, LinguaPurple))),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("ai_back_btn")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back, tint = Color.White)
                    }
                    OwlMascot(size = 44.dp, mood = if (replyState is TutorReplyState.Loading || replyState is TutorReplyState.Streaming) OwlMood.THINKING else OwlMood.HAPPY)
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.aiTutor, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(MintGreen))
                            Spacer(Modifier.width(4.dp))
                            Text("${strings.aiOnline} • ${targetLanguage.nativeName}", color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    IconButton(
                        onClick = { showConversationsSheet = true },
                        modifier = Modifier.testTag("ai_conversations_btn"),
                    ) {
                        Icon(Icons.Rounded.Forum, contentDescription = strings.conversations, tint = Color.White)
                    }
                    IconButton(
                        onClick = {
                            aiViewModel.startNewConversation(
                                title = "$selectedTopic • ${targetLanguage.englishName}",
                                topic = selectedTopic,
                                targetLanguage = targetLanguage,
                                welcomeMessage = strings.aiWelcome,
                            )
                        },
                        modifier = Modifier.testTag("ai_new_chat_btn"),
                    ) {
                        Icon(Icons.Rounded.AddComment, contentDescription = strings.newChat, tint = Color.White)
                    }
                }
            }

            // Messages List
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (messages.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 2.dp,
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                OwlMascot(size = 52.dp, mood = OwlMood.WAVING)
                                Spacer(Modifier.width(10.dp))
                                Text(strings.aiWelcome, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
                items(messages, key = { it.id.ifBlank { "${it.role}_${it.text.hashCode()}" } }) { msg ->
                    val isUser = msg.role == "user"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 20.dp,
                                topEnd = 20.dp,
                                bottomStart = if (isUser) 20.dp else 4.dp,
                                bottomEnd = if (isUser) 4.dp else 20.dp,
                            ),
                            color = if (isUser) SkyBlueDark else MaterialTheme.colorScheme.surface,
                            shadowElevation = 2.dp,
                            modifier = Modifier.widthIn(max = 310.dp),
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                Text(
                                    text = msg.text,
                                    color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                                if (!isUser) {
                                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                        IconButton(
                                            onClick = { speechController.speak(msg.text, targetLanguage) },
                                        ) {
                                            Icon(Icons.Rounded.VolumeUp, contentDescription = strings.replayAudio, tint = SkyBlueDark, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                when (val rs = replyState) {
                    is TutorReplyState.Loading -> {
                        item {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = LinguaPurple)
                                Spacer(Modifier.width(10.dp))
                                Text("Oli is thinking...", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    is TutorReplyState.Streaming -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = 2.dp,
                                modifier = Modifier.widthIn(max = 310.dp),
                            ) {
                                Text(
                                    text = rs.partialText,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.padding(14.dp),
                                )
                            }
                        }
                    }
                    is TutorReplyState.Error -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = CoralPink.copy(alpha = 0.14f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(rs.message, style = MaterialTheme.typography.bodySmall, color = Color(0xFFB91C1C), modifier = Modifier.weight(1f))
                                    TextButton(onClick = { aiViewModel.clearError() }) {
                                        Text(strings.dismissOrRetry(strings.close))
                                    }
                                }
                            }
                        }
                    }
                    TutorReplyState.Idle -> Unit
                }
            }

            // Topic Suggestion Chips matching PDF
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    "Grammar" to strings.grammar,
                    "Vocabulary" to strings.vocab,
                    "Practice" to strings.practice,
                ).forEach { (key, label) ->
                    AssistChip(
                        onClick = {
                            selectedTopic = key
                            val prompt = when (key) {
                                "Grammar" -> "Please explain a simple A1 grammar rule in ${targetLanguage.englishName}."
                                "Vocabulary" -> "Teach me 3 fun words in ${targetLanguage.englishName} with pronunciations."
                                else -> "Let's practice a short friendly greeting conversation in ${targetLanguage.englishName}!"
                            }
                            aiViewModel.sendMessage(prompt, uiLanguage, targetLanguage, key, studentName, strings.aiWelcome)
                        },
                        label = { Text(label) },
                        leadingIcon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp), tint = LinguaPurple) },
                    )
                }
            }

            // Input bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { if (it.length <= 500) inputText = it },
                        placeholder = { Text(strings.aiPlaceholder) },
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.weight(1f).testTag("ai_message_input"),
                    )
                    Spacer(Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            val toSend = inputText
                            inputText = ""
                            aiViewModel.sendMessage(toSend, uiLanguage, targetLanguage, selectedTopic, studentName, strings.aiWelcome)
                        },
                        enabled = inputText.isNotBlank() && replyState !is TutorReplyState.Loading && replyState !is TutorReplyState.Streaming,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(LinguaPurple)
                            .testTag("ai_send_btn"),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = Color.White)
                    }
                }
            }
        }
    }

    if (showConversationsSheet) {
        ModalBottomSheet(onDismissRequest = { showConversationsSheet = false }) {
            Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(strings.conversations, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    TextButton(
                        onClick = {
                            aiViewModel.startNewConversation(
                                title = "Chat ${conversations.size + 1}",
                                topic = selectedTopic,
                                targetLanguage = targetLanguage,
                                welcomeMessage = strings.aiWelcome,
                            )
                            showConversationsSheet = false
                        },
                    ) {
                        Text("+ ${strings.newChat}")
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (conversations.isEmpty()) {
                    Text("No saved conversations yet.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    conversations.forEach { conv ->
                        val active = conv.id == activeConvId
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    aiViewModel.selectConversation(conv.id)
                                    showConversationsSheet = false
                                },
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(conv.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                                    Text("${conv.language} • ${conv.lastMessage}", style = MaterialTheme.typography.bodySmall, maxLines = 1, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { aiViewModel.deleteConversation(conv.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = CoralPink)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

private fun com.example.localization.LinguaStrings.dismissOrRetry(label: String): String = label
