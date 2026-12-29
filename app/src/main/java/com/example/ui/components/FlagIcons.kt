package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.localization.AppLanguage

@Composable
fun CircularFlag(
    language: AppLanguage,
    size: Dp = 40.dp,
    borderColor: Color = Color.White,
    borderWidth: Dp = 2.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(borderWidth, borderColor, CircleShape)
            .semantics { contentDescription = "${language.englishName} flag" }
    ) {
        val w = this.size.width
        val h = this.size.height
        when (language) {
            AppLanguage.ENGLISH -> {
                // Stylized UK Union Jack
                drawRect(Color(0xFF012169))
                drawLine(Color.White, Offset(0f, 0f), Offset(w, h), strokeWidth = w * 0.22f)
                drawLine(Color.White, Offset(w, 0f), Offset(0f, h), strokeWidth = w * 0.22f)
                drawLine(Color(0xFFC8102E), Offset(0f, 0f), Offset(w, h), strokeWidth = w * 0.10f)
                drawLine(Color(0xFFC8102E), Offset(w, 0f), Offset(0f, h), strokeWidth = w * 0.10f)
                drawRect(Color.White, Offset(w * 0.36f, 0f), Size(w * 0.28f, h))
                drawRect(Color.White, Offset(0f, h * 0.36f), Size(w, h * 0.28f))
                drawRect(Color(0xFFC8102E), Offset(w * 0.42f, 0f), Size(w * 0.16f, h))
                drawRect(Color(0xFFC8102E), Offset(0f, h * 0.42f), Size(w, h * 0.16f))
            }
            AppLanguage.FRENCH -> {
                drawRect(Color(0xFF0055A4), Offset(0f, 0f), Size(w / 3f, h))
                drawRect(Color.White, Offset(w / 3f, 0f), Size(w / 3f, h))
                drawRect(Color(0xFFEF4135), Offset(2f * w / 3f, 0f), Size(w / 3f, h))
            }
            AppLanguage.GERMAN -> {
                drawRect(Color(0xFF1A1A1A), Offset(0f, 0f), Size(w, h / 3f))
                drawRect(Color(0xFFDD0000), Offset(0f, h / 3f), Size(w, h / 3f))
                drawRect(Color(0xFFFFCE00), Offset(0f, 2f * h / 3f), Size(w, h / 3f))
            }
            AppLanguage.ITALIAN -> {
                drawRect(Color(0xFF009246), Offset(0f, 0f), Size(w / 3f, h))
                drawRect(Color.White, Offset(w / 3f, 0f), Size(w / 3f, h))
                drawRect(Color(0xFFCE2B37), Offset(2f * w / 3f, 0f), Size(w / 3f, h))
            }
            AppLanguage.ARABIC -> {
                // Warm emerald pan-Arabic crescent emblem flag
                drawRect(Color(0xFF006C35))
                drawCircle(Color.White, radius = w * 0.24f, center = Offset(w * 0.48f, h * 0.50f))
                drawCircle(Color(0xFF006C35), radius = w * 0.19f, center = Offset(w * 0.54f, h * 0.48f))
                val star = Path().apply {
                    val cx = w * 0.64f
                    val cy = h * 0.44f
                    val r = w * 0.08f
                    moveTo(cx, cy - r)
                    lineTo(cx + r * 0.35f, cy - r * 0.35f)
                    lineTo(cx + r, cy)
                    lineTo(cx + r * 0.35f, cy + r * 0.35f)
                    lineTo(cx, cy + r)
                    lineTo(cx - r * 0.35f, cy + r * 0.35f)
                    lineTo(cx - r, cy)
                    lineTo(cx - r * 0.35f, cy - r * 0.35f)
                    close()
                }
                drawPath(star, color = Color(0xFFFFD43B))
            }
        }
    }
}
