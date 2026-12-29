package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class CefrLevel(val label: String, val xpThreshold: Int) {
    A1("Beginner", 0),
    A2("Elementary", 250),
    B1("Intermediate", 650),
    B2("Upper Int.", 1200),
    C1("Advanced", 2000),
    C2("Mastery", 3000);

    companion object {
        fun fromNameSafe(name: String?): CefrLevel =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: A1
    }
}

enum class SkillType {
    VOCAB,
    GRAMMAR,
    LISTENING,
    READING,
    WRITING,
    SPEAKING;

    companion object {
        fun fromNameSafe(name: String?): SkillType =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: VOCAB
    }
}

enum class GameType {
    WORD_MATCH,
    SENTENCE_ORDER,
    MEMORY,
    WORD_GUESS;

    companion object {
        fun fromNameSafe(name: String?): GameType =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: WORD_MATCH
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Learner",
    val email: String? = null,
    val avatarId: String = "owl",
    val uiLanguage: String = "ENGLISH",
    val learningLanguage: String = "GERMAN",
    val learningLanguages: List<String> = listOf("GERMAN", "ENGLISH"),
    val cefrLevel: String = "A1",
    val xp: Long = 0L,
    val streakDays: Long = 0L,
    val lastStudyDate: String = "",
    val dailyGoalXp: Long = 100L,
    val todayXp: Long = 0L,
    val lessonsCompletedCount: Long = 0L,
    val gamesPlayedCount: Long = 0L,
    val perfectScoresCount: Long = 0L,
    val wordsSavedCount: Long = 0L,
    val aiMessagesCount: Long = 0L,
    val musicEnabled: Boolean = true,
    val musicVolume: Double = 0.35,
    val musicTrack: String = "HOME",
    val sfxEnabled: Boolean = true,
    val sfxVolume: Double = 0.75,
    val speechRate: Double = 0.9,
    val darkMode: Boolean = false,
    val largeText: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val reminderHour: Long = 18L,
    val reminderMinute: Long = 0L,
    val onboardingCompleted: Boolean = false,
    val weeklyXp: List<Long> = listOf(0L, 0L, 0L, 0L, 0L, 0L, 0L),
    val skillScores: Map<String, Long> = emptyMap(),
    val claimedChallenges: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class LessonProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val lessonId: String = "",
    val language: String = "ENGLISH",
    val cefrLevel: String = "A1",
    val skill: String = "VOCAB",
    val completed: Boolean = false,
    val bestScore: Long = 0L,
    val attempts: Long = 0L,
    val xpEarned: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class VocabularyWord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val wordKey: String = "",
    val language: String = "ENGLISH",
    val nativeLanguage: String = "ENGLISH",
    val term: String = "",
    val translation: String = "",
    val phonetic: String = "",
    val example: String = "",
    val category: String = "Basics",
    val mastered: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class GameResult(
    @DocumentId val id: String = "",
    val userId: String = "",
    val gameType: String = "WORD_MATCH",
    val language: String = "ENGLISH",
    val score: Long = 0L,
    val xpEarned: Long = 0L,
    val accuracy: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AiConversation(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "New Chat",
    val language: String = "ENGLISH",
    val topic: String = "General",
    val lastMessage: String = "",
    val messageCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AiMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "user",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AchievementUnlock(
    @DocumentId val id: String = "",
    val userId: String = "",
    val badgeId: String = "",
    val xpBonus: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CustomLesson(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val title: String = "",
    val description: String = "",
    val language: String = "ENGLISH",
    val cefrLevel: String = "A1",
    val skill: String = "VOCAB",
    val wordTerm: String = "",
    val wordTranslation: String = "",
    val exampleSentence: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)
