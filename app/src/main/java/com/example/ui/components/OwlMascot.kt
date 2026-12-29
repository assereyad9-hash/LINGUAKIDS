package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.MintGreen
import com.example.ui.theme.OrangePop
import com.example.ui.theme.OwlBrown
import com.example.ui.theme.OwlBrownDark
import com.example.ui.theme.OwlCream
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueDark
import com.example.ui.theme.SunshineYellow

enum class OwlMood {
    HAPPY,
    WAVING,
    CELEBRATING,
    THINKING,
}

@Composable
fun OwlMascot(
    modifier: Modifier = Modifier,
    size: Dp = 112.dp,
    mood: OwlMood = OwlMood.HAPPY,
    showGlobe: Boolean = false,
) {
    val transition = rememberInfiniteTransition(label = "owl_anim")
    val bobY by transition.animateFloat(
        initialValue = 0f,
        targetValue = if (mood == OwlMood.CELEBRATING) -10f else -4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (mood == OwlMood.CELEBRATING) 550 else 1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bob",
    )
    val wingAngle by transition.animateFloat(
        initialValue = if (mood == OwlMood.WAVING || mood == OwlMood.CELEBRATING) -28f else -4f,
        targetValue = if (mood == OwlMood.WAVING || mood == OwlMood.CELEBRATING) 18f else 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "wing",
    )

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Oli the friendly LinguaKids owl mascot" }
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val yOff = bobY * (h / 120f)

        // Soft shadow
        drawOval(
            color = Color.Black.copy(alpha = 0.14f),
            topLeft = Offset(cx - w * 0.28f, h * 0.89f),
            size = Size(w * 0.56f, h * 0.08f),
        )

        // Feet
        drawOval(
            color = OrangePop,
            topLeft = Offset(cx - w * 0.19f, h * 0.80f + yOff),
            size = Size(w * 0.13f, h * 0.08f),
        )
        drawOval(
            color = OrangePop,
            topLeft = Offset(cx + w * 0.06f, h * 0.80f + yOff),
            size = Size(w * 0.13f, h * 0.08f),
        )

        // Left Wing
        rotate(degrees = if (mood == OwlMood.CELEBRATING) -wingAngle else 0f, pivot = Offset(cx - w * 0.28f, h * 0.56f + yOff)) {
            drawOval(
                color = OwlBrownDark,
                topLeft = Offset(cx - w * 0.42f, h * 0.48f + yOff),
                size = Size(w * 0.20f, h * 0.28f),
            )
        }

        // Right Wing (waves warmly!)
        rotate(degrees = wingAngle, pivot = Offset(cx + w * 0.28f, h * 0.56f + yOff)) {
            drawOval(
                color = OwlBrownDark,
                topLeft = Offset(cx + w * 0.22f, h * 0.48f + yOff),
                size = Size(w * 0.20f, h * 0.28f),
            )
        }

        // Body
        drawOval(
            color = OwlBrown,
            topLeft = Offset(cx - w * 0.30f, h * 0.25f + yOff),
            size = Size(w * 0.60f, h * 0.60f),
        )

        // Warm Cream Belly
        drawOval(
            color = OwlCream,
            topLeft = Offset(cx - w * 0.20f, h * 0.53f + yOff),
            size = Size(w * 0.40f, h * 0.29f),
        )

        // Cute belly feather arcs
        val featherColor = Color(0xFFD5A671)
        drawArc(
            color = featherColor,
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cx - w * 0.12f, h * 0.62f + yOff),
            size = Size(w * 0.10f, h * 0.06f),
            style = Stroke(width = w * 0.018f, cap = StrokeCap.Round),
        )
        drawArc(
            color = featherColor,
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cx + w * 0.02f, h * 0.62f + yOff),
            size = Size(w * 0.10f, h * 0.06f),
            style = Stroke(width = w * 0.018f, cap = StrokeCap.Round),
        )
        drawArc(
            color = featherColor,
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cx - w * 0.05f, h * 0.70f + yOff),
            size = Size(w * 0.10f, h * 0.06f),
            style = Stroke(width = w * 0.018f, cap = StrokeCap.Round),
        )

        // Rosy cheeks
        drawOval(
            color = Color(0xFFFF8FA3).copy(alpha = 0.45f),
            topLeft = Offset(cx - w * 0.25f, h * 0.50f + yOff),
            size = Size(w * 0.10f, h * 0.06f),
        )
        drawOval(
            color = Color(0xFFFF8FA3).copy(alpha = 0.45f),
            topLeft = Offset(cx + w * 0.15f, h * 0.50f + yOff),
            size = Size(w * 0.10f, h * 0.06f),
        )

        // Eyes
        val eyeY = h * 0.43f + yOff
        val eyeR = w * 0.115f
        val eyeOffset = w * 0.12f
        drawCircle(Color.White, radius = eyeR, center = Offset(cx - eyeOffset, eyeY))
        drawCircle(Color.White, radius = eyeR, center = Offset(cx + eyeOffset, eyeY))

        val pupilColor = Color(0xFF1E293B)
        val pupilShift = if (mood == OwlMood.THINKING) -w * 0.02f else 0f
        drawCircle(pupilColor, radius = eyeR * 0.56f, center = Offset(cx - eyeOffset + w * 0.012f, eyeY + pupilShift))
        drawCircle(pupilColor, radius = eyeR * 0.56f, center = Offset(cx + eyeOffset - w * 0.012f, eyeY + pupilShift))

        // Sparkles
        drawCircle(Color.White, radius = eyeR * 0.22f, center = Offset(cx - eyeOffset - w * 0.015f, eyeY - eyeR * 0.24f + pupilShift))
        drawCircle(Color.White, radius = eyeR * 0.22f, center = Offset(cx + eyeOffset - w * 0.035f, eyeY - eyeR * 0.24f + pupilShift))

        // Beak
        val beakPath = Path().apply {
            moveTo(cx, h * 0.47f + yOff)
            lineTo(cx - w * 0.06f, h * 0.54f + yOff)
            lineTo(cx, h * 0.60f + yOff)
            lineTo(cx + w * 0.06f, h * 0.54f + yOff)
            close()
        }
        drawPath(beakPath, color = SunshineYellow)
        val beakLower = Path().apply {
            moveTo(cx, h * 0.54f + yOff)
            lineTo(cx - w * 0.06f, h * 0.54f + yOff)
            lineTo(cx, h * 0.60f + yOff)
            lineTo(cx + w * 0.06f, h * 0.54f + yOff)
            close()
        }
        drawPath(beakLower, color = OrangePop)

        // Blue Graduation Cap
        drawRoundRect(
            color = SkyBlueDark,
            topLeft = Offset(cx - w * 0.17f, h * 0.20f + yOff),
            size = Size(w * 0.34f, h * 0.10f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
        )
        val capTop = Path().apply {
            moveTo(cx, h * 0.07f + yOff)
            lineTo(cx + w * 0.30f, h * 0.17f + yOff)
            lineTo(cx, h * 0.27f + yOff)
            lineTo(cx - w * 0.30f, h * 0.17f + yOff)
            close()
        }
        drawPath(capTop, color = SkyBlue)
        drawPath(capTop, color = Color.White.copy(alpha = 0.25f), style = Stroke(width = w * 0.012f))

        // Sunshine Tassel
        drawLine(
            color = SunshineYellow,
            start = Offset(cx, h * 0.17f + yOff),
            end = Offset(cx + w * 0.23f, h * 0.22f + yOff),
            strokeWidth = w * 0.024f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = SunshineYellow,
            start = Offset(cx + w * 0.23f, h * 0.22f + yOff),
            end = Offset(cx + w * 0.23f, h * 0.32f + yOff),
            strokeWidth = w * 0.024f,
            cap = StrokeCap.Round,
        )
        drawCircle(SunshineYellow, radius = w * 0.032f, center = Offset(cx + w * 0.23f, h * 0.34f + yOff))

        // Optional Earth Globe held under wing!
        if (showGlobe) {
            val gx = cx - w * 0.24f
            val gy = h * 0.67f + yOff
            val gr = w * 0.145f
            drawCircle(Color.White, radius = gr + w * 0.018f, center = Offset(gx, gy))
            drawCircle(SkyBlue, radius = gr, center = Offset(gx, gy))
            drawOval(
                color = MintGreen,
                topLeft = Offset(gx - gr * 0.65f, gy - gr * 0.45f),
                size = Size(gr * 0.72f, gr * 0.55f),
            )
            drawOval(
                color = MintGreen,
                topLeft = Offset(gx + gr * 0.05f, gy - gr * 0.05f),
                size = Size(gr * 0.62f, gr * 0.62f),
            )
        }

        // Celebration stars
        if (mood == OwlMood.CELEBRATING) {
            drawCircle(SunshineYellow, radius = w * 0.035f, center = Offset(cx - w * 0.38f, h * 0.20f - yOff))
            drawCircle(MintGreen, radius = w * 0.028f, center = Offset(cx + w * 0.38f, h * 0.16f + yOff))
            drawCircle(Color(0xFFFF5E7E), radius = w * 0.024f, center = Offset(cx - w * 0.40f, h * 0.38f + yOff))
        }
    }
}
