package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.localization.AppLanguage

private val LinguaLightColorScheme = lightColorScheme(
    primary = SkyBlue,
    onPrimary = Color.White,
    primaryContainer = SkyBlueSoft,
    onPrimaryContainer = SkyBlueDark,
    secondary = LinguaPurple,
    onSecondary = Color.White,
    secondaryContainer = LinguaPurpleSoft,
    onSecondaryContainer = LinguaPurpleDark,
    tertiary = MintGreen,
    onTertiary = Color.White,
    tertiaryContainer = MintGreenSoft,
    onTertiaryContainer = MintGreenDark,
    error = CoralPink,
    onError = Color.White,
    errorContainer = CoralPinkSoft,
    onErrorContainer = CoralPinkDark,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
)

private val LinguaDarkColorScheme = darkColorScheme(
    primary = Color(0xFF54BCFF),
    onPrimary = Color(0xFF0A2540),
    primaryContainer = Color(0xFF163B6B),
    onPrimaryContainer = Color(0xFFD6EEFF),
    secondary = Color(0xFFB388FF),
    onSecondary = Color(0xFF280E5C),
    secondaryContainer = Color(0xFF3E2278),
    onSecondaryContainer = Color(0xFFEDE4FF),
    tertiary = Color(0xFF52E58E),
    onTertiary = Color(0xFF063A1B),
    tertiaryContainer = Color(0xFF144B2D),
    onTertiaryContainer = Color(0xFFD5FBE4),
    error = Color(0xFFFF7A96),
    onError = Color(0xFF4B091A),
    errorContainer = Color(0xFF6B1830),
    onErrorContainer = Color(0xFFFFDCE3),
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
)

val LinguaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun LinguaKidsTheme(
    darkTheme: Boolean = false,
    uiLanguage: AppLanguage = AppLanguage.ENGLISH,
    largeText: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) LinguaDarkColorScheme else LinguaLightColorScheme
    val layoutDirection = if (uiLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val typography = linguaTypography(isArabic = uiLanguage.isRtl, largeText = largeText)

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = LinguaShapes,
            content = content,
        )
    }
}
