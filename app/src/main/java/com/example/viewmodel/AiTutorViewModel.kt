package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.LinguaAudioEngine
import com.example.audio.SoundEffect
import com.example.data.AiConversation
import com.example.data.AiMessage
import com.example.data.AiTutorRepository
import com.example.data.LinguaRepository
import com.example.data.UiState
import com.example.localization.AppLanguage
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "AiTutorVM"

sealed interface TutorReplyState {
    data object Idle : TutorReplyState
    data object Loading : TutorReplyState
    data class Streaming(val partialText: String) : TutorReplyState
    data class Error(val message: String) : TutorReplyState
}

@OptIn(ExperimentalCoroutinesApi::class)
class AiTutorViewModel(
    private val firestoreRepo: LinguaRepository,
    private val aiRepo: AiTutorRepository,
    private val audioEngine: LinguaAudioEngine,
    private val userId: String,
) : ViewModel() {

    private val _activeConversationId = MutableStateFlow<String?>(null)
    val activeConversationId: StateFlow<String?> = _activeConversationId.asStateFlow()

    private val _replyState = MutableStateFlow<TutorReplyState>(TutorReplyState.Idle)
    val replyState: StateFlow<TutorReplyState> = _replyState.asStateFlow()

    val conversationsState: StateFlow<UiState<List<AiConversation>>> =
        firestoreRepo.observeConversations(userId)
            .map<List<AiConversation>, UiState<List<AiConversation>>> { list ->
                if (_activeConversationId.value == null && list.isNotEmpty()) {
                    _activeConversationId.value = list.first().id
                }
                UiState.Success(list)
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                emit(UiState.Error((fsError ?: error).message ?: "Failed to load chats"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val messagesState: StateFlow<List<AiMessage>> = _activeConversationId
        .flatMapLatest { convId ->
            if (convId.isNullOrBlank()) flowOf(emptyList())
            else firestoreRepo.observeMessages(userId, convId)
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    Log.w(TAG, "Error observing messages", fsError ?: error)
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun selectConversation(id: String) {
        _activeConversationId.value = id
        _replyState.value = TutorReplyState.Idle
    }

    fun startNewConversation(
        title: String,
        topic: String,
        targetLanguage: AppLanguage,
        welcomeMessage: String,
    ) {
        viewModelScope.launch {
            firestoreRepo.createConversation(
                userId = userId,
                title = title,
                language = targetLanguage,
                topic = topic,
                welcomeMessage = welcomeMessage,
            ).onSuccess { newId ->
                _activeConversationId.value = newId
                _replyState.value = TutorReplyState.Idle
                audioEngine.playSfx(SoundEffect.BUTTON_TAP)
            }.onFailure { e ->
                _replyState.value = TutorReplyState.Error(e.localizedMessage ?: "Could not create chat.")
            }
        }
    }

    fun deleteConversation(conversationId: String) {
        viewModelScope.launch {
            firestoreRepo.deleteConversation(userId, conversationId)
                .onSuccess {
                    if (_activeConversationId.value == conversationId) {
                        _activeConversationId.value = null
                    }
                }
                .onFailure { e ->
                    _replyState.value = TutorReplyState.Error(e.localizedMessage ?: "Could not delete chat.")
                }
        }
    }

    fun sendMessage(
        prompt: String,
        uiLanguage: AppLanguage,
        targetLanguage: AppLanguage,
        topic: String,
        studentName: String,
        welcomeMessage: String,
    ) {
        val trimmed = prompt.trim()
        if (trimmed.isBlank() || _replyState.value is TutorReplyState.Loading || _replyState.value is TutorReplyState.Streaming) {
            return
        }
        viewModelScope.launch {
            _replyState.value = TutorReplyState.Loading
            audioEngine.playSfx(SoundEffect.BUTTON_TAP)
            try {
                var convId = _activeConversationId.value
                if (convId.isNullOrBlank()) {
                    val created = firestoreRepo.createConversation(
                        userId = userId,
                        title = trimmed.take(36),
                        language = targetLanguage,
                        topic = topic,
                        welcomeMessage = welcomeMessage,
                    )
                    convId = created.getOrElse { e ->
                        _replyState.value = TutorReplyState.Error(e.localizedMessage ?: "Could not start chat.")
                        return@launch
                    }
                    _activeConversationId.value = convId
                }

                val historySnapshot = messagesState.value
                val userCount = historySnapshot.size.toLong() + 1L
                firestoreRepo.saveAiMessage(
                    userId = userId,
                    conversationId = convId,
                    role = "user",
                    text = trimmed,
                    newMessageCount = userCount,
                    incrementUserAiCounter = true,
                )

                val fullReply = aiRepo.streamReply(
                    uiLanguage = uiLanguage,
                    targetLanguage = targetLanguage,
                    topic = topic,
                    studentName = studentName,
                    historyMessages = historySnapshot,
                    userPrompt = trimmed,
                    onChunk = { partial ->
                        _replyState.value = TutorReplyState.Streaming(partial)
                    },
                )

                if (fullReply.isNotBlank()) {
                    firestoreRepo.saveAiMessage(
                        userId = userId,
                        conversationId = convId,
                        role = "model",
                        text = fullReply,
                        newMessageCount = userCount + 1L,
                        incrementUserAiCounter = false,
                    )
                    audioEngine.playSfx(SoundEffect.CORRECT)
                    _replyState.value = TutorReplyState.Idle
                } else {
                    _replyState.value = TutorReplyState.Error("Oli returned an empty reply. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Tutor timed out", e)
                _replyState.value = TutorReplyState.Error("Response timed out. Please tap Retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Tutor request failed", e)
                _replyState.value = TutorReplyState.Error(
                    e.localizedMessage ?: "Could not reach Oli AI Tutor. Please check connection and retry."
                )
            }
        }
    }

    fun clearError() {
        _replyState.value = TutorReplyState.Idle
    }
}
