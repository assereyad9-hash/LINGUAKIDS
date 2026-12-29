package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BakeryDining
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material.icons.rounded.SetMeal
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CoralPink
import com.example.ui.theme.LinguaPurple
import com.example.ui.theme.MintGreen
import com.example.ui.theme.OrangePop
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunshineYellow

@Composable
fun VocabPictureCard(
    wordKey: String,
    size: Dp = 108.dp,
    modifier: Modifier = Modifier,
) {
    val palette = when (wordKey) {
        "apple", "heart" -> listOf(Color(0xFFFFE0E6), CoralPink)
        "water", "fish", "plane" -> listOf(Color(0xFFD6F0FF), SkyBlue)
        "bread", "dog", "house" -> listOf(Color(0xFFFFEBD6), OrangePop)
        "milk", "book", "school", "moon" -> listOf(Color(0xFFEDE2FF), LinguaPurple)
        "sun", "star", "clock", "car", "happy" -> listOf(Color(0xFFFFF5CC), Color(0xFFF59E0B))
        "tree", "flower", "bird", "rainbow" -> listOf(Color(0xFFDDFBE9), MintGreen)
        else -> listOf(Color(0xFFE3F4FF), SkyBlue)
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.24f))
            .background(Brush.linearGradient(listOf(Color.White, palette[0])))
            .border(2.5.dp, palette[1].copy(alpha = 0.45f), RoundedCornerShape(size * 0.24f)),
        contentAlignment = Alignment.Center,
    ) {
        when (wordKey) {
            "apple" -> {
                // Glossy hand-drawn apple matching the visual concept!
                Canvas(modifier = Modifier.fillMaxSize().padding(size * 0.14f)) {
                    val w = this.size.width
                    val h = this.size.height
                    // Leaf
                    val leaf = Path().apply {
                        moveTo(w * 0.52f, h * 0.22f)
                        quadraticTo(w * 0.65f, h * 0.02f, w * 0.80f, h * 0.14f)
                        quadraticTo(w * 0.68f, h * 0.26f, w * 0.52f, h * 0.22f)
                    }
                    drawPath(leaf, color = Color(0xFF2ED573))
                    // Stem
                    drawLine(
                        color = Color(0xFF7A4A23),
                        start = Offset(w * 0.50f, h * 0.26f),
                        end = Offset(w * 0.54f, h * 0.06f),
                        strokeWidth = w * 0.06f,
                    )
                    // Apple lobes
                    drawCircle(Color(0xFFFF3B5C), radius = w * 0.30f, center = Offset(w * 0.37f, h * 0.55f))
                    drawCircle(Color(0xFFE11D48), radius = w * 0.30f, center = Offset(w * 0.63f, h * 0.55f))
                    drawCircle(Color(0xFFFF4D6D), radius = w * 0.24f, center = Offset(w * 0.50f, h * 0.63f))
                    // Highlight gloss
                    drawCircle(Color.White.copy(alpha = 0.55f), radius = w * 0.08f, center = Offset(w * 0.30f, h * 0.44f))
                }
            }
            else -> {
                Icon(
                    imageVector = vocabIconFor(wordKey),
                    contentDescription = wordKey,
                    tint = palette[1],
                    modifier = Modifier.size(size * 0.52f),
                )
            }
        }
    }
}

private fun vocabIconFor(key: String): ImageVector = when (key) {
    "water" -> Icons.Rounded.WaterDrop
    "bread" -> Icons.Rounded.BakeryDining
    "milk" -> Icons.Rounded.LocalDrink
    "cat", "dog" -> Icons.Rounded.Pets
    "bird" -> Icons.Rounded.AutoAwesome
    "fish" -> Icons.Rounded.SetMeal
    "sun" -> Icons.Rounded.WbSunny
    "moon" -> Icons.Rounded.Bedtime
    "star" -> Icons.Rounded.Star
    "flower" -> Icons.Rounded.LocalFlorist
    "tree" -> Icons.Rounded.Park
    "book" -> Icons.Rounded.MenuBook
    "school" -> Icons.Rounded.School
    "house" -> Icons.Rounded.Home
    "friend" -> Icons.Rounded.People
    "music" -> Icons.Rounded.MusicNote
    "heart" -> Icons.Rounded.Favorite
    "rainbow" -> Icons.Rounded.AutoAwesome
    "plane" -> Icons.Rounded.AirplanemodeActive
    "clock" -> Icons.Rounded.Schedule
    "car" -> Icons.Rounded.DirectionsCar
    "happy" -> Icons.Rounded.SentimentVerySatisfied
    else -> Icons.Rounded.Star
}
