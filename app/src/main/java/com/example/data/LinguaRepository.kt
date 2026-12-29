package com.example.data

import com.example.localization.AppLanguage
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class LinguaRepository(
    private val db: FirebaseFirestore,
) {
    private val est = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE

    // --- PROFILE ---
    fun observeProfile(userId: String): Flow<UserProfile?> =
        db.collection("users").document(userId)
            .snapshots()
            .map { snap ->
                if (snap.exists()) snap.toObject(UserProfile::class.java, est) else null
            }
            .catch { error ->
                logAndRethrowIfPureCancel(error, userId, OperationType.GET, "users/$userId")
            }

    suspend fun ensureProfile(
        userId: String,
        displayName: String,
        email: String?,
        initialUiLang: AppLanguage = AppLanguage.ENGLISH,
    ): Result<UserProfile> {
        val path = "users/$userId"
        return try {
            val docRef = db.collection("users").document(userId)
            val snap = docRef.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(UserProfile::class.java, est)
                if (existing != null) return Result.success(existing)
            }
            val safeName = displayName.trim().ifBlank { "Student" }.take(60)
            val payload = mapOf(
                "userId" to userId,
                "displayName" to safeName,
                "email" to email?.take(160),
                "avatarId" to "owl",
                "uiLanguage" to initialUiLang.name,
                "learningLanguage" to if (initialUiLang == AppLanguage.GERMAN) "ENGLISH" else "GERMAN",
                "learningLanguages" to listOf("ENGLISH", "GERMAN"),
                "cefrLevel" to "A1",
                "xp" to 0L,
                "streakDays" to 1L,
                "lastStudyDate" to todayDateKey(),
                "dailyGoalXp" to 100L,
                "todayXp" to 0L,
                "lessonsCompletedCount" to 0L,
                "gamesPlayedCount" to 0L,
                "perfectScoresCount" to 0L,
                "wordsSavedCount" to 0L,
                "aiMessagesCount" to 0L,
                "musicEnabled" to true,
                "musicVolume" to 0.35,
                "musicTrack" to "HOME",
                "sfxEnabled" to true,
                "sfxVolume" to 0.75,
                "speechRate" to 0.9,
                "darkMode" to false,
                "largeText" to false,
                "notificationsEnabled" to true,
                "reminderHour" to 18L,
                "reminderMinute" to 0L,
                "onboardingCompleted" to false,
                "weeklyXp" to listOf(0L, 0L, 0L, 0L, 0L, 0L, 0L),
                "skillScores" to emptyMap<String, Long>(),
                "claimedChallenges" to emptyList<String>(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(
                UserProfile(
                    id = userId,
                    userId = userId,
                    displayName = safeName,
                    email = email,
                    uiLanguage = initialUiLang.name,
                    learningLanguage = if (initialUiLang == AppLanguage.GERMAN) "ENGLISH" else "GERMAN",
                    learningLanguages = listOf("ENGLISH", "GERMAN"),
                    streakDays = 1L,
                    lastStudyDate = todayDateKey(),
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfileFields(userId: String, updates: Map<String, Any?>): Result<Unit> {
        val path = "users/$userId"
        return try {
            val clean = updates.filterValues { it != null }.toMutableMap()
            clean["updatedAt"] = FieldValue.serverTimestamp()
            db.collection("users").document(userId).update(clean).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- LESSON PROGRESS ---
    fun observeLessonProgress(userId: String): Flow<List<LessonProgress>> =
        db.collection("users").document(userId).collection("lessonProgress")
            .snapshots()
            .map { snap -> snap.toObjects(LessonProgress::class.java, est) }
            .catch { error ->
                logAndRethrowIfPureCancel(error, userId, OperationType.LIST, "users/$userId/lessonProgress")
            }

    suspend fun recordLessonCompletion(
        userId: String,
        currentProfile: UserProfile,
        lessonId: String,
        language: AppLanguage,
        cefrLevel: CefrLevel,
        skill: SkillType,
        scorePercent: Int,
        xpReward: Int,
    ): Result<List<BadgeDef>> {
        val docId = CurriculumData.sanitizeWordId("${language.code}_$lessonId")
        val path = "users/$userId/lessonProgress/$docId"
        return try {
            val docRef = db.collection("users").document(userId)
                .collection("lessonProgress").document(docId)
            val snap = docRef.get().await()
            val safeScore = scorePercent.coerceIn(0, 100).toLong()
            val safeXp = xpReward.coerceIn(10, 500).toLong()
            if (snap.exists()) {
                val prevBest = snap.getLong("bestScore") ?: 0L
                val prevAttempts = snap.getLong("attempts") ?: 0L
                val prevXp = snap.getLong("xpEarned") ?: 0L
                docRef.update(
                    mapOf(
                        "completed" to true,
                        "bestScore" to maxOf(prevBest, safeScore),
                        "attempts" to (prevAttempts + 1L),
                        "xpEarned" to (prevXp + safeXp),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to userId,
                        "lessonId" to lessonId.take(80),
                        "language" to language.name,
                        "cefrLevel" to cefrLevel.name,
                        "skill" to skill.name,
                        "completed" to true,
                        "bestScore" to safeScore,
                        "attempts" to 1L,
                        "xpEarned" to safeXp,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }

            val updatedWeekly = updatedWeeklyXp(currentProfile, safeXp)
            val updatedSkills = currentProfile.skillScores.toMutableMap()
            updatedSkills[skill.name] = (updatedSkills[skill.name] ?: 0L) + 1L
            val newStreak = computeNewStreak(currentProfile.lastStudyDate, currentProfile.streakDays)
            val newXp = currentProfile.xp + safeXp
            val newTodayXp = if (currentProfile.lastStudyDate == todayDateKey()) currentProfile.todayXp + safeXp else safeXp
            val newLessons = currentProfile.lessonsCompletedCount + 1L
            val newPerfect = currentProfile.perfectScoresCount + (if (safeScore >= 100L) 1L else 0L)

            val profileUpdates = mapOf(
                "xp" to newXp,
                "cefrLevel" to CurriculumData.cefrForXp(newXp).name,
                "streakDays" to newStreak,
                "lastStudyDate" to todayDateKey(),
                "todayXp" to newTodayXp,
                "lessonsCompletedCount" to newLessons,
                "perfectScoresCount" to newPerfect,
                "weeklyXp" to updatedWeekly,
                "skillScores" to updatedSkills,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection("users").document(userId).update(profileUpdates).await()

            val projected = currentProfile.copy(
                xp = newXp,
                streakDays = newStreak,
                lessonsCompletedCount = newLessons,
                perfectScoresCount = newPerfect,
            )
            val unlocked = checkAndUnlockBadges(userId, projected)
            Result.success(unlocked)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- VOCABULARY LIBRARY ---
    fun observeVocabulary(userId: String): Flow<List<VocabularyWord>> =
        db.collection("users").document(userId).collection("vocabulary")
            .snapshots()
            .map { snap ->
                snap.toObjects(VocabularyWord::class.java, est)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                logAndRethrowIfPureCancel(error, userId, OperationType.LIST, "users/$userId/vocabulary")
            }

    suspend fun saveVocabularyWord(
        userId: String,
        currentProfile: UserProfile,
        language: AppLanguage,
        nativeLanguage: AppLanguage,
        wordKey: String,
        term: String,
        translation: String,
        phonetic: String,
        example: String,
        category: String,
    ): Result<Unit> {
        val docId = CurriculumData.sanitizeWordId("${language.code}_$wordKey")
        val path = "users/$userId/vocabulary/$docId"
        return try {
            val docRef = db.collection("users").document(userId)
                .collection("vocabulary").document(docId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "term" to term.take(120),
                        "translation" to translation.take(160),
                        "phonetic" to phonetic.take(120),
                        "example" to example.take(300),
                        "category" to category.take(60),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to userId,
                        "wordKey" to wordKey.take(120),
                        "language" to language.name,
                        "nativeLanguage" to nativeLanguage.name,
                        "term" to term.take(120),
                        "translation" to translation.take(160),
                        "phonetic" to phonetic.take(120),
                        "example" to example.take(300),
                        "category" to category.take(60),
                        "mastered" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
                db.collection("users").document(userId).update(
                    mapOf(
                        "wordsSavedCount" to (currentProfile.wordsSavedCount + 1L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
                checkAndUnlockBadges(
                    userId,
                    currentProfile.copy(wordsSavedCount = currentProfile.wordsSavedCount + 1L),
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleWordMastered(userId: String, wordId: String, mastered: Boolean): Result<Unit> {
        val path = "users/$userId/vocabulary/$wordId"
        return try {
            db.collection("users").document(userId).collection("vocabulary").document(wordId)
                .update(
                    mapOf(
                        "mastered" to mastered,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteVocabularyWord(userId: String, wordId: String): Result<Unit> {
        val path = "users/$userId/vocabulary/$wordId"
        return try {
            db.collection("users").document(userId).collection("vocabulary").document(wordId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- GAMES ---
    fun observeGameResults(userId: String): Flow<List<GameResult>> =
        db.collection("users").document(userId).collection("gameResults")
            .snapshots()
            .map { snap ->
                snap.toObjects(GameResult::class.java, est)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                logAndRethrowIfPureCancel(error, userId, OperationType.LIST, "users/$userId/gameResults")
            }

    suspend fun recordGameResult(
        userId: String,
        currentProfile: UserProfile,
        gameType: GameType,
        language: AppLanguage,
        score: Int,
        xpEarned: Int,
        accuracy: Int,
    ): Result<List<BadgeDef>> {
        val docRef = db.collection("users").document(userId).collection("gameResults").document()
        return try {
            val safeXp = xpEarned.coerceIn(5, 300).toLong()
            docRef.set(
                mapOf(
                    "userId" to userId,
                    "gameType" to gameType.name,
                    "language" to language.name,
                    "score" to score.coerceIn(0, 100000).toLong(),
                    "xpEarned" to safeXp,
                    "accuracy" to accuracy.coerceIn(0, 100).toLong(),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            val newXp = currentProfile.xp + safeXp
            val newGames = currentProfile.gamesPlayedCount + 1L
            val newStreak = computeNewStreak(currentProfile.lastStudyDate, currentProfile.streakDays)
            val newTodayXp = if (currentProfile.lastStudyDate == todayDateKey()) currentProfile.todayXp + safeXp else safeXp
            db.collection("users").document(userId).update(
                mapOf(
                    "xp" to newXp,
                    "cefrLevel" to CurriculumData.cefrForXp(newXp).name,
                    "gamesPlayedCount" to newGames,
                    "streakDays" to newStreak,
                    "lastStudyDate" to todayDateKey(),
                    "todayXp" to newTodayXp,
                    "weeklyXp" to updatedWeeklyXp(currentProfile, safeXp),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            val unlocked = checkAndUnlockBadges(
                userId,
                currentProfile.copy(xp = newXp, gamesPlayedCount = newGames, streakDays = newStreak),
            )
            Result.success(unlocked)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    // --- ACHIEVEMENTS ---
    fun observeAchievements(userId: String): Flow<List<AchievementUnlock>> =
        db.collection("users").document(userId).collection("achievements")
            .snapshots()
            .map { snap -> snap.toObjects(AchievementUnlock::class.java, est) }
            .catch { error ->
                logAndRethrowIfPureCancel(error, userId, OperationType.LIST, "users/$userId/achievements")
            }

    suspend fun checkAndUnlockBadges(userId: String, profile: UserProfile): List<BadgeDef> {
        val unlockedNow = mutableListOf<BadgeDef>()
        try {
            val col = db.collection("users").document(userId).collection("achievements")
            val existingIds = col.get().await().documents.map { it.id }.toSet()
            var bonusXp = 0L
            for (badge in CurriculumData.badges) {
                if (badge.id !in existingIds && badge.isUnlocked(profile)) {
                    col.document(badge.id).set(
                        mapOf(
                            "userId" to userId,
                            "badgeId" to badge.id,
                            "xpBonus" to badge.xpBonus.toLong(),
                            "createdAt" to FieldValue.serverTimestamp(),
                        )
                    ).await()
                    bonusXp += badge.xpBonus.toLong()
                    unlockedNow.add(badge)
                }
            }
            if (bonusXp > 0L) {
                db.collection("users").document(userId).update(
                    mapOf(
                        "xp" to (profile.xp + bonusXp),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$userId/achievements")
        }
        return unlockedNow
    }

    suspend fun claimDailyChallenge(
        userId: String,
        currentProfile: UserProfile,
        challenge: DailyChallengeDef,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            if (challenge.id in currentProfile.claimedChallenges) return Result.success(Unit)
            val newClaimed = (currentProfile.claimedChallenges + challenge.id).distinct().take(20)
            val newXp = currentProfile.xp + challenge.xpReward.toLong()
            db.collection("users").document(userId).update(
                mapOf(
                    "xp" to newXp,
                    "claimedChallenges" to newClaimed,
                    "todayXp" to (currentProfile.todayXp + challenge.xpReward.toLong()),
                    "weeklyXp" to updatedWeeklyXp(currentProfile, challenge.xpReward.toLong()),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- AI TUTOR CONVERSATIONS ---
    fun observeConversations(userId: String): Flow<List<AiConversation>> =
        db.collection("users").document(userId).collection("aiConversations")
            .snapshots()
            .map { snap ->
                snap.toObjects(AiConversation::class.java, est)
                    .sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                logAndRethrowIfPureCancel(error, userId, OperationType.LIST, "users/$userId/aiConversations")
            }

    fun observeMessages(userId: String, conversationId: String): Flow<List<AiMessage>> =
        db.collection("users").document(userId)
            .collection("aiConversations").document(conversationId)
            .collection("messages")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .snapshots()
            .map { snap -> snap.toObjects(AiMessage::class.java, est) }
            .catch { error ->
                logAndRethrowIfPureCancel(
                    error,
                    userId,
                    OperationType.LIST,
                    "users/$userId/aiConversations/$conversationId/messages",
                )
            }

    suspend fun createConversation(
        userId: String,
        title: String,
        language: AppLanguage,
        topic: String,
        welcomeMessage: String,
    ): Result<String> {
        val convRef = db.collection("users").document(userId).collection("aiConversations").document()
        return try {
            convRef.set(
                mapOf(
                    "userId" to userId,
                    "title" to title.trim().ifBlank { "New Chat" }.take(120),
                    "language" to language.name,
                    "topic" to topic.trim().ifBlank { "General" }.take(60),
                    "lastMessage" to welcomeMessage.take(300),
                    "messageCount" to 1L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            convRef.collection("messages").document().set(
                mapOf(
                    "userId" to userId,
                    "role" to "model",
                    "text" to welcomeMessage.take(8000),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(convRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, convRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveAiMessage(
        userId: String,
        conversationId: String,
        role: String,
        text: String,
        newMessageCount: Long,
        incrementUserAiCounter: Boolean,
    ): Result<Unit> {
        val convRef = db.collection("users").document(userId)
            .collection("aiConversations").document(conversationId)
        return try {
            val safeText = text.trim().take(8000)
            if (safeText.isBlank()) return Result.success(Unit)
            convRef.collection("messages").document().set(
                mapOf(
                    "userId" to userId,
                    "role" to if (role == "user") "user" else "model",
                    "text" to safeText,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            convRef.update(
                mapOf(
                    "lastMessage" to safeText.take(300),
                    "messageCount" to newMessageCount,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            if (incrementUserAiCounter) {
                db.collection("users").document(userId).update(
                    mapOf(
                        "aiMessagesCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, convRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteConversation(userId: String, conversationId: String): Result<Unit> {
        val convRef = db.collection("users").document(userId)
            .collection("aiConversations").document(conversationId)
        return try {
            val msgs = convRef.collection("messages").get().await()
            for (doc in msgs.documents) {
                doc.reference.delete().await()
            }
            convRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, convRef.path)
            Result.failure(e)
        }
    }

    // --- ADMIN CONTENT MANAGEMENT ---
    fun observeCustomLessons(isAdmin: Boolean, userId: String): Flow<List<CustomLesson>> {
        // Query aligned strictly with firestore.rules (rules are not filters!)
        val query = if (isAdmin) {
            db.collection("customLessons")
        } else {
            db.collection("customLessons").whereEqualTo("published", true)
        }
        return query.snapshots()
            .map { snap ->
                snap.toObjects(CustomLesson::class.java, est)
                    .sortedByDescending { it.updatedAt?.seconds ?: 0L }
            }
            .catch { error ->
                logAndRethrowIfPureCancel(error, userId, OperationType.LIST, "customLessons")
            }
    }

    suspend fun saveCustomLesson(
        userId: String,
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
    ): Result<Unit> {
        val col = db.collection("customLessons")
        val docRef = if (lessonId.isNullOrBlank()) col.document() else col.document(lessonId)
        return try {
            if (lessonId.isNullOrBlank()) {
                docRef.set(
                    mapOf(
                        "authorId" to userId,
                        "title" to title.trim().take(100),
                        "description" to description.trim().take(400),
                        "language" to language.name,
                        "cefrLevel" to cefrLevel.name,
                        "skill" to skill.name,
                        "wordTerm" to wordTerm.trim().take(120),
                        "wordTranslation" to wordTranslation.trim().take(160),
                        "exampleSentence" to exampleSentence.trim().take(300),
                        "published" to published,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "title" to title.trim().take(100),
                        "description" to description.trim().take(400),
                        "language" to language.name,
                        "cefrLevel" to cefrLevel.name,
                        "skill" to skill.name,
                        "wordTerm" to wordTerm.trim().take(120),
                        "wordTranslation" to wordTranslation.trim().take(160),
                        "exampleSentence" to exampleSentence.trim().take(300),
                        "published" to published,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteCustomLesson(lessonId: String): Result<Unit> {
        val path = "customLessons/$lessonId"
        return try {
            db.collection("customLessons").document(lessonId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun logAndRethrowIfPureCancel(
        error: Throwable,
        userId: String,
        op: OperationType,
        path: String,
    ): Nothing {
        val fsError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsError == null && error is CancellationException) throw error
        handleFirestoreError(fsError ?: error, op, path)
        throw (fsError ?: error)
    }

    private fun todayDateKey(): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(Date())
    }

    private fun computeNewStreak(lastDate: String, currentStreak: Long): Long {
        val today = todayDateKey()
        if (lastDate == today) return currentStreak.coerceAtLeast(1L)
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val yesterday = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
        return if (lastDate == yesterday) currentStreak + 1L else 1L
    }

    private fun updatedWeeklyXp(profile: UserProfile, addXp: Long): List<Long> {
        val list = profile.weeklyXp.toMutableList()
        while (list.size < 7) list.add(0L)
        val dayIdx = (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7 // Mon=0..Sun=6
        list[dayIdx] = list[dayIdx] + addXp
        return list.take(7)
    }
}
