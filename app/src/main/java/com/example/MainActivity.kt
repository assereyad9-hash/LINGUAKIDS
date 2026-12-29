package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.audio.AudioPrefsStore
import com.example.audio.LinguaAudioEngine
import com.example.audio.LocalAudioPrefs
import com.example.audio.MusicTrack
import com.example.audio.SoundEffect
import com.example.audio.SpeechController
import com.example.auth.attemptAutoSignIn
import com.example.auth.performSignOut
import com.example.data.AiTutorRepository
import com.example.data.CurriculumData
import com.example.data.GameType
import com.example.data.LessonUnit
import com.example.data.LinguaRepository
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.configureAppCheck
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.localization.stringsFor
import com.example.notifications.ReminderNotificationHelper
import com.example.ui.components.CelebrationModal
import com.example.ui.components.SkyBackdrop
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.AdminCmsScreen
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.AuthWelcomeScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GamePlayScreen
import com.example.ui.screens.GamesHubScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.LessonPlayerScreen
import com.example.ui.screens.OnboardingLanguageFlow
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VocabLibraryScreen
import com.example.ui.theme.LinguaKidsTheme
import com.example.viewmodel.AiTutorViewModel
import com.example.viewmodel.LinguaViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

sealed interface AppTab {
    data object Home : AppTab
    data object Learn : AppTab
    data object Games : AppTab
    data object Badges : AppTab
    data object Profile : AppTab
}

sealed interface OverlayScreen {
    data class Lesson(val unit: LessonUnit) : OverlayScreen
    data class Game(val type: GameType) : OverlayScreen
    data object AiTutor : OverlayScreen
    data object VocabLibrary : OverlayScreen
    data object Analytics : OverlayScreen
    data object Settings : OverlayScreen
    data object AdminCms : OverlayScreen
}

class MainActivity : ComponentActivity() {
    private lateinit var audioEngine: LinguaAudioEngine
    private lateinit var speechController: SpeechController
    private lateinit var prefsStore: AudioPrefsStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // CRITICAL: Configure Firebase App Check with launch intent BEFORE setContent, ViewModels, or Firebase calls.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        ReminderNotificationHelper.ensureChannel(this)

        audioEngine = LinguaAudioEngine()
        speechController = SpeechController(this)
        prefsStore = AudioPrefsStore(this)

        setContent {
            val localPrefs by prefsStore.prefsFlow.collectAsStateWithLifecycle(initialValue = LocalAudioPrefs())
            val lifecycleOwner = LocalLifecycleOwner.current

            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_START, Lifecycle.Event.ON_RESUME -> audioEngine.onForeground()
                        Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                            audioEngine.onBackground()
                            speechController.stop()
                        }
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            LinguaKidsRoot(
                localPrefs = localPrefs,
                audioEngine = audioEngine,
                speechController = speechController,
                prefsStore = prefsStore,
            )
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::audioEngine.isInitialized) audioEngine.release()
        if (::speechController.isInitialized) speechController.release()
    }
}

@Composable
private fun LinguaKidsRoot(
    localPrefs: LocalAudioPrefs,
    audioEngine: LinguaAudioEngine,
    speechController: SpeechController,
    prefsStore: AudioPrefsStore,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }
    var previewUiLang by remember { mutableStateOf<AppLanguage?>(null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (Firebase.auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { user -> currentUser = user },
                onUnauthenticated = {},
                scope = scope,
            )
        }
    }

    val user = currentUser
    if (user == null) {
        val activeLang = previewUiLang ?: localPrefs.uiLanguage
        LinguaKidsTheme(
            darkTheme = localPrefs.darkMode,
            uiLanguage = activeLang,
            largeText = localPrefs.largeText,
        ) {
            CompositionLocalProvider(LocalStrings provides stringsFor(activeLang)) {
                AuthWelcomeScreen(
                    selectedUiLanguage = activeLang,
                    onSelectUiLanguage = { previewUiLang = it },
                    onSignedIn = { currentUser = it },
                )
            }
        }
    } else {
        // Key by uid so account switches cleanly rebuild ViewModels and Firestore listeners.
        key(user.uid) {
            val linguaVm: LinguaViewModel = viewModel(
                key = "lingua_${user.uid}",
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val dbId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(dbId)
                        LinguaViewModel(
                            repository = LinguaRepository(db),
                            prefsStore = prefsStore,
                            audioEngine = audioEngine,
                            speechController = speechController,
                            userId = user.uid,
                            initialDisplayName = user.displayName ?: "Student",
                            userEmail = user.email,
                            isEmailVerified = user.isEmailVerified,
                        )
                    }
                },
            )
            val aiVm: AiTutorViewModel = viewModel(
                key = "ai_${user.uid}",
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val dbId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(dbId)
                        AiTutorViewModel(
                            firestoreRepo = LinguaRepository(db),
                            aiRepo = AiTutorRepository(),
                            audioEngine = audioEngine,
                            userId = user.uid,
                        )
                    }
                },
            )

            AuthenticatedAppShell(
                linguaVm = linguaVm,
                aiVm = aiVm,
                fallbackPrefs = localPrefs,
                audioEngine = audioEngine,
                speechController = speechController,
                onSignOut = {
                    performSignOut(credentialManager, scope) {
                        currentUser = null
                    }
                },
            )
        }
    }
}

@Composable
private fun AuthenticatedAppShell(
    linguaVm: LinguaViewModel,
    aiVm: AiTutorViewModel,
    fallbackPrefs: LocalAudioPrefs,
    audioEngine: LinguaAudioEngine,
    speechController: SpeechController,
    onSignOut: () -> Unit,
) {
    val profileState by linguaVm.profileState.collectAsStateWithLifecycle()
    val lessonsProgressState by linguaVm.lessonProgressState.collectAsStateWithLifecycle()
    val vocabState by linguaVm.vocabularyState.collectAsStateWithLifecycle()
    val gamesState by linguaVm.gameResultsState.collectAsStateWithLifecycle()
    val achievementsState by linguaVm.achievementsState.collectAsStateWithLifecycle()
    val customLessonsState by linguaVm.customLessonsState.collectAsStateWithLifecycle()
    val toastMsg by linguaVm.toastMessage.collectAsStateWithLifecycle()
    val celebration by linguaVm.celebration.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf<AppTab>(AppTab.Home) }
    var overlay by remember { mutableStateOf<OverlayScreen?>(null) }
    var onboardingUiPreview by remember { mutableStateOf<AppLanguage?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMsg) {
        val m = toastMsg
        if (m != null) {
            snackbarHostState.showSnackbar(m)
            linguaVm.clearToast()
        }
    }

    val profile = (profileState as? UiState.Success)?.data
    val uiLang = onboardingUiPreview
        ?: profile?.let { AppLanguage.fromNameSafe(it.uiLanguage) }
        ?: fallbackPrefs.uiLanguage
    val darkTheme = profile?.darkMode ?: fallbackPrefs.darkMode
    val largeText = profile?.largeText ?: fallbackPrefs.largeText

    // Context-aware background music track switching
    LaunchedEffect(currentTab, overlay, profile?.musicEnabled) {
        if (profile?.musicEnabled == true) {
            val targetTrack = when {
                overlay is OverlayScreen.Game || currentTab == AppTab.Games -> MusicTrack.GAMES
                overlay is OverlayScreen.Lesson || currentTab == AppTab.Learn -> MusicTrack.LESSONS
                else -> MusicTrack.HOME
            }
            audioEngine.setTrack(targetTrack)
        }
    }

    LinguaKidsTheme(
        darkTheme = darkTheme,
        uiLanguage = uiLang,
        largeText = largeText,
    ) {
        CompositionLocalProvider(LocalStrings provides stringsFor(uiLang)) {
            val strings = LocalStrings.current

            if (profile == null) {
                SkyBackdrop {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                return@CompositionLocalProvider
            }

            val learningLang = AppLanguage.fromNameSafe(profile.learningLanguage)

            if (!profile.onboardingCompleted) {
                OnboardingLanguageFlow(
                    initialName = profile.displayName,
                    currentUiLang = uiLang,
                    currentLearningLang = learningLang,
                    onPreviewUiLang = { onboardingUiPreview = it },
                    onComplete = { selUi, selLearn, name ->
                        onboardingUiPreview = null
                        linguaVm.completeOnboarding(selUi, selLearn, name)
                    },
                )
                return@CompositionLocalProvider
            }

            val lessonProgress = (lessonsProgressState as? UiState.Success)?.data ?: emptyList()
            val vocabWords = (vocabState as? UiState.Success)?.data ?: emptyList()
            val gameResults = (gamesState as? UiState.Success)?.data ?: emptyList()
            val unlocks = (achievementsState as? UiState.Success)?.data ?: emptyList()
            val customLessons = (customLessonsState as? UiState.Success)?.data ?: emptyList()

            val navItems = listOf(
                Triple(AppTab.Home, strings.navHome, Icons.Rounded.Home),
                Triple(AppTab.Learn, strings.navLearn, Icons.Rounded.Book),
                Triple(AppTab.Games, strings.navGames, Icons.Rounded.SportsEsports),
                Triple(AppTab.Badges, strings.navAchievements, Icons.Rounded.EmojiEvents),
                Triple(AppTab.Profile, strings.navProfile, Icons.Rounded.Person),
            )

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWide = maxWidth >= 840.dp
                val showNav = overlay == null

                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (showNav && !isWide) {
                            NavigationBar {
                                navItems.forEach { (tab, label, icon) ->
                                    NavigationBarItem(
                                        selected = currentTab == tab,
                                        onClick = {
                                            currentTab = tab
                                            linguaVm.playTap()
                                        },
                                        icon = { Icon(icon, contentDescription = label) },
                                        label = { Text(label, maxLines = 1) },
                                        modifier = Modifier.testTag("nav_${label.lowercase()}"),
                                    )
                                }
                            }
                        }
                    },
                ) { padding ->
                    SkyBackdrop(modifier = Modifier.padding(padding)) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            if (showNav && isWide) {
                                NavigationRail {
                                    navItems.forEach { (tab, label, icon) ->
                                        NavigationRailItem(
                                            selected = currentTab == tab,
                                            onClick = {
                                                currentTab = tab
                                                linguaVm.playTap()
                                            },
                                            icon = { Icon(icon, contentDescription = label) },
                                            label = { Text(label, maxLines = 1) },
                                        )
                                    }
                                }
                            }

                            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                                when (val ov = overlay) {
                                    is OverlayScreen.Lesson -> LessonPlayerScreen(
                                        unit = ov.unit,
                                        targetLang = learningLang,
                                        nativeLang = uiLang,
                                        speechController = speechController,
                                        audioEngine = audioEngine,
                                        onSaveWord = { item -> linguaVm.saveWordFromCurriculum(item, learningLang, uiLang) },
                                        onComplete = { score ->
                                            linguaVm.completeLesson(
                                                lessonId = ov.unit.id,
                                                language = learningLang,
                                                cefrLevel = ov.unit.cefrLevel,
                                                skill = ov.unit.skill,
                                                scorePercent = score,
                                                xpReward = ov.unit.xpReward,
                                            )
                                            overlay = null
                                        },
                                        onBack = { overlay = null },
                                    )

                                    is OverlayScreen.Game -> GamePlayScreen(
                                        gameType = ov.type,
                                        targetLang = learningLang,
                                        nativeLang = uiLang,
                                        speechController = speechController,
                                        audioEngine = audioEngine,
                                        onGameFinished = { score, xp, acc ->
                                            linguaVm.recordGame(ov.type, learningLang, score, xp, acc)
                                            overlay = null
                                        },
                                        onBack = { overlay = null },
                                    )

                                    OverlayScreen.AiTutor -> AiTutorScreen(
                                        aiViewModel = aiVm,
                                        speechController = speechController,
                                        uiLanguage = uiLang,
                                        targetLanguage = learningLang,
                                        studentName = profile.displayName,
                                        onBack = { overlay = null },
                                    )

                                    OverlayScreen.VocabLibrary -> VocabLibraryScreen(
                                        words = vocabWords,
                                        learningLang = learningLang,
                                        nativeLang = uiLang,
                                        speechController = speechController,
                                        onAddWord = { term, trans, ph, ex, cat ->
                                            linguaVm.addCustomVocabularyWord(term, trans, ph, ex, cat, learningLang, uiLang)
                                        },
                                        onToggleMastered = linguaVm::toggleMastered,
                                        onDeleteWord = linguaVm::deleteWord,
                                        onBack = { overlay = null },
                                    )

                                    OverlayScreen.Analytics -> AnalyticsScreen(
                                        profile = profile,
                                        lessonProgress = lessonProgress,
                                        onBack = { overlay = null },
                                    )

                                    OverlayScreen.Settings -> SettingsScreen(
                                        profile = profile,
                                        speechController = speechController,
                                        onUpdateSettings = linguaVm::updateSettings,
                                        onTestSfx = { audioEngine.playSfx(SoundEffect.XP_REWARD) },
                                        onBack = { overlay = null },
                                    )

                                    OverlayScreen.AdminCms -> AdminCmsScreen(
                                        lessons = customLessons,
                                        onSaveLesson = linguaVm::saveCustomLesson,
                                        onDeleteLesson = linguaVm::deleteCustomLesson,
                                        onBack = { overlay = null },
                                    )

                                    null -> when (currentTab) {
                                        AppTab.Home -> DashboardScreen(
                                            profile = profile,
                                            unlockedBadgesCount = maxOf(unlocks.size, CurriculumData.badges.count { it.isUnlocked(profile) }),
                                            onOpenLearn = { currentTab = AppTab.Learn },
                                            onOpenGames = { currentTab = AppTab.Games },
                                            onOpenAiTutor = { overlay = OverlayScreen.AiTutor },
                                            onOpenQuickQuiz = {
                                                overlay = OverlayScreen.Lesson(CurriculumData.lessons.first())
                                            },
                                            onOpenVocabLibrary = { overlay = OverlayScreen.VocabLibrary },
                                            onOpenAnalytics = { overlay = OverlayScreen.Analytics },
                                            onOpenSettings = { overlay = OverlayScreen.Settings },
                                            onClaimChallenge = linguaVm::claimChallenge,
                                            onSwitchLanguage = { overlay = OverlayScreen.Settings },
                                            onSpeakGreeting = { lang ->
                                                speechController.speak("${lang.greeting}, ${profile.displayName}!", lang)
                                            },
                                        )

                                        AppTab.Learn -> LearnScreen(
                                            learningLanguage = learningLang,
                                            progressList = lessonProgress,
                                            customLessons = customLessons,
                                            onStartLesson = { overlay = OverlayScreen.Lesson(it) },
                                            onChangeLanguage = linguaVm::setLearningLanguage,
                                        )

                                        AppTab.Games -> GamesHubScreen(
                                            recentResults = gameResults,
                                            onOpenGame = { overlay = OverlayScreen.Game(it) },
                                        )

                                        AppTab.Badges -> AchievementsScreen(
                                            profile = profile,
                                            unlocks = unlocks,
                                        )

                                        AppTab.Profile -> ProfileScreen(
                                            profile = profile,
                                            isAdmin = linguaVm.isAdmin,
                                            onUpdateName = { name ->
                                                if (name.isNotBlank()) linguaVm.updateSettings(mapOf("displayName" to name.trim().take(60)))
                                            },
                                            onToggleLanguage = linguaVm::setLearningLanguage,
                                            onOpenVocab = { overlay = OverlayScreen.VocabLibrary },
                                            onOpenAnalytics = { overlay = OverlayScreen.Analytics },
                                            onOpenSettings = { overlay = OverlayScreen.Settings },
                                            onOpenAdminCms = { overlay = OverlayScreen.AdminCms },
                                            onSignOut = onSignOut,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            celebration?.let { ev ->
                CelebrationModal(event = ev, onDismiss = { linguaVm.dismissCelebration() })
            }
        }
    }
}
