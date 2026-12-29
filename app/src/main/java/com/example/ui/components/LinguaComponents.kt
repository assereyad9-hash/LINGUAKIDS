package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.localization.LocalStrings
import com.example.ui.theme.CoralPink
import com.example.ui.theme.LinguaPurple
import com.example.ui.theme.LinguaPurpleDark
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenDark
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueDark
import com.example.ui.theme.SunshineAmber
import com.example.ui.theme.SunshineYellow
import com.example.viewmodel.CelebrationEvent
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GlossyGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colors: List<Color> = listOf(LinguaPurple, Color(0xFF6B2FF5)),
    icon: ImageVector? = null,
    enabled: Boolean = true,
    testTag: String = "glossy_button",
) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .height(54.dp)
            .shadow(if (enabled) 6.dp else 0.dp, shape)
            .clip(shape)
            .background(
                if (enabled) Brush.verticalGradient(colors)
                else Brush.verticalGradient(listOf(Color.Gray.copy(alpha = 0.4f), Color.Gray.copy(alpha = 0.5f)))
            )
            .border(1.5.dp, Color.White.copy(alpha = 0.4f), shape)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun StatTileCard(
    value: String,
    label: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = label, tint = accentColor, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun QuickAccessTile(
    title: String,
    icon: ImageVector,
    colors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "quick_tile",
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .height(92.dp)
            .shadow(4.dp, shape)
            .clip(shape)
            .background(Brush.verticalGradient(colors))
            .border(1.5.dp, Color.White.copy(alpha = 0.35f), shape)
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = title, tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = title,
                color = Color.White,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun SkyBackdrop(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.25f),
                    )
                )
            )
    ) {
        content()
    }
}

@Composable
fun CelebrationModal(
    event: CelebrationEvent,
    onDismiss: () -> Unit,
) {
    val strings = LocalStrings.current
    val anim = rememberInfiniteTransition(label = "confetti")
    val progress by anim.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing)),
        label = "confetti_p",
    )

    Dialog(onDismissRequest = onDismiss) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(340.dp)) {
                val confettiColors = listOf(SkyBlue, LinguaPurple, SunshineYellow, MintGreen, CoralPink)
                for (i in 0 until 20) {
                    val angle = (i * 18f) * (Math.PI / 180.0)
                    val radius = (60f + progress * 110f) * (if (i % 2 == 0) 1f else 0.78f)
                    val cx = size.width / 2f + (cos(angle) * radius).toFloat()
                    val cy = size.height / 2f + (sin(angle) * radius).toFloat()
                    drawCircle(
                        color = confettiColors[i % confettiColors.size].copy(alpha = (1f - progress * 0.6f)),
                        radius = 6f + (i % 3) * 2f,
                        center = Offset(cx, cy),
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(32.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 12.dp,
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brush.horizontalGradient(listOf(MintGreen, Color(0xFF10B981))))
                            .padding(horizontal = 24.dp, vertical = 10.dp),
                    ) {
                        Text(
                            text = strings.excellent,
                            color = Color.White,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = strings.earnedPoints,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = SunshineAmber, modifier = Modifier.size(34.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "+${event.xpEarned} ${strings.points}",
                            style = MaterialTheme.typography.displayMedium,
                            color = SunshineAmber,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    OwlMascot(size = 120.dp, mood = OwlMood.CELEBRATING)
                    if (event.unlockedBadges.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        event.unlockedBadges.forEach { badge ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = SunshineYellow.copy(alpha = 0.25f),
                                modifier = Modifier.padding(vertical = 3.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Rounded.MilitaryTech, contentDescription = null, tint = SunshineAmber)
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        "${badge.title} (+${badge.xpBonus} XP)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    GlossyGradientButton(
                        text = strings.continueBtn,
                        onClick = onDismiss,
                        colors = listOf(LinguaPurple, LinguaPurpleDark),
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "celebration_continue_btn",
                    )
                }
            }
        }
    }
}

@Composable
fun BadgeMedallion(
    icon: ImageVector,
    color: Color,
    unlocked: Boolean,
    sizeDp: Int = 64,
) {
    val bg = if (unlocked) {
        Brush.verticalGradient(listOf(color.copy(alpha = 0.85f), color))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFB0BEC5), Color(0xFF90A4AE)))
    }
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .shadow(if (unlocked) 5.dp else 1.dp, CircleShape)
            .clip(CircleShape)
            .background(bg)
            .border(3.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (unlocked) Color.White else Color.White.copy(alpha = 0.65f),
            modifier = Modifier.size((sizeDp * 0.52f).dp),
        )
    }
}

fun badgeIconFor(id: String): Pair<ImageVector, Color> = when (id) {
    "first_lesson" -> Icons.Rounded.Star to SunshineAmber
    "vocab_master" -> Icons.Rounded.AutoAwesome to SkyBlue
    "quiz_star" -> Icons.Rounded.EmojiEvents to LinguaPurple
    "streak_7" -> Icons.Rounded.LocalFireDepartment to CoralPink
    "explorer" -> Icons.Rounded.MilitaryTech to MintGreen
    "perfect_score" -> Icons.Rounded.EmojiEvents to SunshineYellow
    "game_champ" -> Icons.Rounded.Star to Color(0xFFFF8C42)
    "ai_friend" -> Icons.Rounded.AutoAwesome to SkyBlueDark
    "scholar" -> Icons.Rounded.MilitaryTech to MintGreenDark
    else -> Icons.Rounded.EmojiEvents to LinguaPurpleDark
}
