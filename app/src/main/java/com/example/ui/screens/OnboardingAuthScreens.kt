package com.example.ui.screens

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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.auth.onGoogleSignInClicked
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.ui.components.CircularFlag
import com.example.ui.components.GlossyGradientButton
import com.example.ui.components.OwlMascot
import com.example.ui.components.OwlMood
import com.example.ui.theme.CoralPink
import com.example.ui.theme.LinguaPurple
import com.example.ui.theme.LinguaPurpleDark
import com.example.ui.theme.MintGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueDark
import com.example.ui.theme.SunshineYellow
import com.google.firebase.auth.FirebaseUser

@Composable
fun AuthWelcomeScreen(
    selectedUiLanguage: AppLanguage,
    onSelectUiLanguage: (AppLanguage) -> Unit,
    onSignedIn: (FirebaseUser) -> Unit,
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SkyBlue, Color(0xFF60C0FF), Color(0xFFEAF7FF))
                )
            )
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top mini language strip matching visual concept
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(top = 6.dp),
            ) {
                AppLanguage.entries.forEach { lang ->
                    val active = lang == selectedUiLanguage
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .border(
                                width = if (active) 3.dp else 1.dp,
                                color = if (active) SunshineYellow else Color.White.copy(alpha = 0.7f),
                                shape = CircleShape,
                            )
                            .clickable { onSelectUiLanguage(lang) }
                            .testTag("auth_lang_${lang.code}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularFlag(language = lang, size = 38.dp)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Hero Owl Mascot with globe
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                OwlMascot(size = 168.dp, mood = OwlMood.WAVING, showGlobe = true)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = strings.appName,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    style = MaterialTheme.typography.displayLarge,
                )
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.horizontalGradient(listOf(LinguaPurple, CoralPink)))
                        .padding(horizontal = 18.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = strings.tagline,
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = strings.heroSubtitle,
                    color = Color(0xFF1E3A8A),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(Modifier.height(20.dp))

            // Sign-In Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(30.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 10.dp,
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = SunshineYellow, modifier = Modifier.size(22.dp))
                        Text(
                            text = "${strings.lessons} • ${strings.games} • ${strings.aiTutor}",
                            style = MaterialTheme.typography.labelLarge,
                            color = LinguaPurpleDark,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = strings.signInSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    if (errorMessage != null) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = CoralPink.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = errorMessage.orEmpty(),
                                color = Color(0xFFB91C1C),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(10.dp),
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    if (isLoading) {
                        CircularProgressIndicator(color = LinguaPurple, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.height(6.dp))
                        Text(strings.signingIn, style = MaterialTheme.typography.labelLarge)
                    } else {
                        GlossyGradientButton(
                            text = strings.signInWithGoogle,
                            icon = Icons.Rounded.Login,
                            colors = listOf(LinguaPurple, Color(0xFF6B2FF5)),
                            onClick = {
                                errorMessage = null
                                isLoading = true
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = { user ->
                                        isLoading = false
                                        onSignedIn(user)
                                    },
                                    onAuthError = { msg ->
                                        isLoading = false
                                        errorMessage = msg
                                    },
                                    onAuthCancelled = {
                                        isLoading = false
                                    },
                                    scope = scope,
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "google_sign_in_button",
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
fun OnboardingLanguageFlow(
    initialName: String,
    currentUiLang: AppLanguage,
    currentLearningLang: AppLanguage,
    onPreviewUiLang: (AppLanguage) -> Unit,
    onComplete: (AppLanguage, AppLanguage, String) -> Unit,
) {
    val strings = LocalStrings.current
    var step by remember { mutableStateOf(0) } // 0 = UI lang, 1 = Learning lang + name
    var selectedUi by remember { mutableStateOf(currentUiLang) }
    var selectedLearn by remember { mutableStateOf(currentLearningLang) }
    var studentName by remember { mutableStateOf(initialName.ifBlank { "" }) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF7FD1FF), MaterialTheme.colorScheme.background)
                )
            )
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Language, contentDescription = null, tint = SkyBlueDark, modifier = Modifier.size(36.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = if (step == 0) strings.chooseUiLanguage else strings.chooseLearningLanguage,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(18.dp))

            AppLanguage.entries.forEach { lang ->
                val isSelected = if (step == 0) selectedUi == lang else selectedLearn == lang
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clickable {
                            if (step == 0) {
                                selectedUi = lang
                                onPreviewUiLang(lang)
                            } else {
                                selectedLearn = lang
                            }
                        }
                        .testTag("onboarding_lang_${step}_${lang.code}"),
                    shape = RoundedCornerShape(22.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    border = if (isSelected) androidx.compose.foundation.BorderStroke(2.5.dp, SkyBlue) else null,
                    shadowElevation = if (isSelected) 5.dp else 2.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularFlag(language = lang, size = 40.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(lang.nativeName, style = MaterialTheme.typography.titleMedium)
                            Text(lang.englishName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (isSelected) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = MintGreen, modifier = Modifier.size(28.dp))
                        }
                    }
                }
            }

            if (step == 1) {
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = studentName,
                    onValueChange = { if (it.length <= 40) studentName = it },
                    label = { Text("Student Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_name_input"),
                )
            }

            Spacer(Modifier.height(22.dp))
            GlossyGradientButton(
                text = if (step == 0) strings.next else strings.getStarted,
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                colors = listOf(LinguaPurple, LinguaPurpleDark),
                onClick = {
                    if (step == 0) step = 1
                    else onComplete(selectedUi, selectedLearn, studentName.ifBlank { initialName })
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "onboarding_next_button",
            )
        }
    }
}
