package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPrefsStore
import com.example.audio.LinguaAudioEngine
import com.example.audio.LocalAudioPrefs
import com.example.audio.MusicTrack
import com.example.audio.SoundEffect
import com.example.audio.SpeechController
import com.example.data.AchievementUnlock
import com.example.data.BadgeDef
import com.example.data.CefrLevel
import com.example.data.CustomLesson
import com.example.data.DailyChallengeDef
import com.example.data.GameResult
import com.example.data.GameType
import com.example.data.LessonProgress
import com.example.data.LinguaRepository
import com.example.data.SkillType
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.VocabItem
import com.example.data.VocabularyWord
import com.example.localization.AppLanguage
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "LinguaViewModel"
private const val STOP_TIMEOUT_MS = 5000L
private const val BOOTSTRAPPED_ADMIN_EMAIL = "assereyad9@gmail.com"

data class CelebrationEvent(
    val title: String,
    val xpEarned: Int,
    val unlockedBadges: List<BadgeDef> = emptyList(),
)

class LinguaViewModel(
    private val repository: LinguaRepository,
    private val prefsStore: AudioPrefsStore,
    val audioEngine: LinguaAudioEngine,
    val speechController: SpeechController,
    private val userId: String,
    private val initialDisplayName: String,
    private val userEmail: String?,
    private val isEmailVerified: Boolean,
) : ViewModel() {

    val isAdmin: Boolean =
        userEmail.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true) && isEmailVerified

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _celebration = MutableStateFlow<CelebrationEvent?>(null)
    val celebration: StateFlow<CelebrationEvent?> = _celebration.asStateFlow()

    private val _profileError = MutableStateFlow<String?>(null)
    val profileError: StateFlow<String?> = _profileError.asStateFlow()

    val profileState: StateFlow<UiState<UserProfile>> = repository.observeProfile(userId)
        .map<UserProfile?, UiState<UserProfile>> { profile ->
            if (profile != null) {
                syncAudioAndPrefs(profile)
                UiState.Success(profile)
            } else {
                UiState.Loading
            }
        }
        .catch { error -> emitUnwrappedError(error, "Failed to load profile") }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val lessonProgressState: StateFlow<UiState<List<LessonProgress>>> =
        repository.observeLessonProgress(userId)
            .map<List<LessonProgress>, UiState<List<LessonProgress>>> { UiState.Success(it) }
            .catch { error -> emitUnwrappedError(error, "Failed to load lesson progress") }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val vocabularyState: StateFlow<UiState<List<VocabularyWord>>> =
        repository.observeVocabulary(userId)
            .map<List<VocabularyWord>, UiState<List<VocabularyWord>>> { UiState.Success(it) }
            .catch { error -> emitUnwrappedError(error, "Failed to load vocabulary") }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val gameResultsState: StateFlow<UiState<List<GameResult>>> =
        repository.observeGameResults(userId)
            .map<List<GameResult>, UiState<List<GameResult>>> { UiState.Success(it) }
            .catch { error -> emitUnwrappedError(error, "Failed to load game history") }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val achievementsState: StateFlow<UiState<List<AchievementUnlock>>> =
        repository.observeAchievements(userId)
            .map<List<AchievementUnlock>, UiState<List<AchievementUnlock>>> { UiState.Success(it) }
            .catch { error -> emitUnwrappedError(error, "Failed to load badges") }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val customLessonsState: StateFlow<UiState<List<CustomLesson>>> =
        repository.observeCustomLessons(isAdmin = isAdmin, userId = userId)
            .map<List<CustomLesson>, UiState<List<CustomLesson>>> { UiState.Success(it) }
            .catch { error -> emitUnwrappedError(error, "Failed to load custom lessons") }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    init {
        viewModelScope.launch {
            val result = repository.ensureProfile(
                userId = userId,
                displayName = initialDisplayName,
                email = userEmail,
            )
            result.onFailure { e ->
                _profileError.value = e.localizedMessage ?: "Could not initialize student profile."
            }
        }
    }

    private fun currentProfileOrNull(): UserProfile? =
        (profileState.value as? UiState.Success)?.data

    private fun syncAudioAndPrefs(profile: UserProfile) {
        val track = MusicTrack.fromNameSafe(profile.musicTrack)
        val uiLang = AppLanguage.fromNameSafe(profile.uiLanguage)
        audioEngine.updateSettings(
            musicEnabled = profile.musicEnabled,
            musicVolume = profile.musicVolume.toFloat(),
            sfxEnabled = profile.sfxEnabled,
            sfxVolume = profile.sfxVolume.toFloat(),
            preferredTrack = track,
        )
        speechController.setSpeechRate(profile.speechRate.toFloat())
        viewModelScope.launch {
            prefsStore.savePrefs(
                LocalAudioPrefs(
                    musicEnabled = profile.musicEnabled,
                    musicVolume = profile.musicVolume.toFloat(),
                    musicTrack = track,
                    sfxEnabled = profile.sfxEnabled,
                    sfxVolume = profile.sfxVolume.toFloat(),
                    speechRate = profile.speechRate.toFloat(),
                    darkMode = profile.darkMode,
                    largeText = profile.largeText,
                    uiLanguage = uiLang,
                )
            )
        }
    }

    fun playTap() = audioEngine.playSfx(SoundEffect.BUTTON_TAP)

    fun clearToast() {
        _toastMessage.value = null
    }

    fun dismissCelebration() {
        _celebration.value = null
    }

    fun updateSettings(updates: Map<String, Any?>) {
        viewModelScope.launch {
            repository.updateProfileFields(userId, updates)
                .onFailure { e -> _toastMessage.value = e.localizedMessage ?: "Could not save setting." }
        }
    }

    fun completeOnboarding(uiLang: AppLanguage, learningLang: AppLanguage, name: String) {
        val existing = currentProfileOrNull()?.learningLanguages ?: emptyList()
        val langs = (listOf(learningLang.name) + existing).distinct().take(5)
        updateSettings(
            mapOf(
                "uiLanguage" to uiLang.name,
                "learningLanguage" to learningLang.name,
                "learningLanguages" to langs,
                "displayName" to name.trim().ifBlank { initialDisplayName }.take(60),
                "onboardingCompleted" to true,
            )
        )
        audioEngine.playSfx(SoundEffect.XP_REWARD)
    }

    fun setLearningLanguage(language: AppLanguage) {
        val profile = currentProfileOrNull()
        val existing = profile?.learningLanguages ?: emptyList()
        val langs = (existing + language.name).distinct().take(5)
        updateSettings(
            mapOf(
                "learningLanguage" to language.name,
                "learningLanguages" to langs,
            )
        )
        audioEngine.playSfx(SoundEffect.BUTTON_TAP)
    }

    fun completeLesson(
        lessonId: String,
        language: AppLanguage,
        cefrLevel: CefrLevel,
        skill: SkillType,
        scorePercent: Int,
        xpReward: Int,
    ) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.recordLessonCompletion(
                userId = userId,
                currentProfile = profile,
                lessonId = lessonId,
                language = language,
                cefrLevel = cefrLevel,
                skill = skill,
                scorePercent = scorePercent,
                xpReward = xpReward,
            ).onSuccess { badges ->
                audioEngine.playSfx(
                    if (badges.isNotEmpty()) SoundEffect.ACHIEVEMENT_UNLOCKED else SoundEffect.LESSON_COMPLETE
                )
                _celebration.value = CelebrationEvent(
                    title = "Excellent!",
                    xpEarned = xpReward,
                    unlockedBadges = badges,
                )
            }.onFailure { e ->
                _toastMessage.value = e.localizedMessage ?: "Failed to save lesson progress."
            }
        }
    }

    fun saveWordFromCurriculum(item: VocabItem, targetLang: AppLanguage, nativeLang: AppLanguage) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.saveVocabularyWord(
                userId = userId,
                currentProfile = profile,
                language = targetLang,
                nativeLanguage = nativeLang,
                wordKey = item.key,
                term = item.word(targetLang),
                translation = item.word(nativeLang),
                phonetic = item.phonetic(targetLang),
                example = item.example(targetLang),
                category = item.category,
            ).onSuccess {
                audioEngine.playSfx(SoundEffect.CORRECT)
                _toastMessage.value = "Saved \"${item.word(targetLang)}\" to My Vocabulary!"
            }.onFailure { e ->
                _toastMessage.value = e.localizedMessage ?: "Could not save word."
            }
        }
    }

    fun addCustomVocabularyWord(
        term: String,
        translation: String,
        phonetic: String,
        example: String,
        category: String,
        language: AppLanguage,
        nativeLang: AppLanguage,
    ) {
        val profile = currentProfileOrNull() ?: return
        if (term.isBlank() || translation.isBlank()) {
            _toastMessage.value = "Please enter both word and translation."
            return
        }
        viewModelScope.launch {
            repository.saveVocabularyWord(
                userId = userId,
                currentProfile = profile,
                language = language,
                nativeLanguage = nativeLang,
                wordKey = term.trim().lowercase(),
                term = term.trim(),
                translation = translation.trim(),
                phonetic = phonetic.trim(),
                example = example.trim(),
                category = category.trim().ifBlank { "Personal" },
            ).onSuccess {
                audioEngine.playSfx(SoundEffect.XP_REWARD)
                _toastMessage.value = "Word added!"
            }.onFailure { e ->
                _toastMessage.value = e.localizedMessage ?: "Could not add word."
            }
        }
    }

    fun toggleMastered(word: VocabularyWord) {
        viewModelScope.launch {
            repository.toggleWordMastered(userId, word.id, !word.mastered)
                .onSuccess { audioEngine.playSfx(SoundEffect.BUTTON_TAP) }
                .onFailure { e -> _toastMessage.value = e.localizedMessage ?: "Update failed." }
        }
    }

    fun deleteWord(word: VocabularyWord) {
        viewModelScope.launch {
            repository.deleteVocabularyWord(userId, word.id)
                .onFailure { e -> _toastMessage.value = e.localizedMessage ?: "Delete failed." }
        }
    }

    fun recordGame(gameType: GameType, language: AppLanguage, score: Int, xpEarned: Int, accuracy: Int) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.recordGameResult(
                userId = userId,
                currentProfile = profile,
                gameType = gameType,
                language = language,
                score = score,
                xpEarned = xpEarned,
                accuracy = accuracy,
            ).onSuccess { badges ->
                audioEngine.playSfx(
                    if (badges.isNotEmpty()) SoundEffect.ACHIEVEMENT_UNLOCKED else SoundEffect.XP_REWARD
                )
                _celebration.value = CelebrationEvent(
                    title = "Awesome Play!",
                    xpEarned = xpEarned,
                    unlockedBadges = badges,
                )
            }.onFailure { e ->
                _toastMessage.value = e.localizedMessage ?: "Could not save game score."
            }
        }
    }

    fun claimChallenge(challenge: DailyChallengeDef) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            repository.claimDailyChallenge(userId, profile, challenge)
                .onSuccess {
                    audioEngine.playSfx(SoundEffect.XP_REWARD)
                    _toastMessage.value = "+${challenge.xpReward} XP claimed!"
                }
                .onFailure { e -> _toastMessage.value = e.localizedMessage ?: "Could not claim challenge." }
        }
    }

    fun saveCustomLesson(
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
    ) {
        if (!isAdmin) {
            _toastMessage.value = "Admin account required to manage global lessons."
            return
        }
        viewModelScope.launch {
            repository.saveCustomLesson(
                userId = userId,
                lessonId = lessonId,
                title = title,
                description = description,
                language = language,
                cefrLevel = cefrLevel,
                skill = skill,
                wordTerm = wordTerm,
                wordTranslation = wordTranslation,
                exampleSentence = exampleSentence,
                published = published,
            ).onSuccess {
                audioEngine.playSfx(SoundEffect.CORRECT)
                _toastMessage.value = "Custom lesson saved!"
            }.onFailure { e ->
                _toastMessage.value = e.localizedMessage ?: "Failed to save lesson."
            }
        }
    }

    fun deleteCustomLesson(lessonId: String) {
        if (!isAdmin) return
        viewModelScope.launch {
            repository.deleteCustomLesson(lessonId)
                .onSuccess { _toastMessage.value = "Lesson deleted." }
                .onFailure { e -> _toastMessage.value = e.localizedMessage ?: "Delete failed." }
        }
    }

    private suspend fun <T> kotlinx.coroutines.flow.FlowCollector<UiState<T>>.emitUnwrappedError(
        error: Throwable,
        fallback: String,
    ) {
        val fsError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsError == null && error is CancellationException) throw error
        val root = fsError ?: error
        Log.w(TAG, fallback, root)
        emit(UiState.Error(root.message ?: fallback))
    }
}
