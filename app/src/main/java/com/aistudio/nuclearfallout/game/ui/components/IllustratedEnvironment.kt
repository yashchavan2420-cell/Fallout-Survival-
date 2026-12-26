package com.aistudio.nuclearfallout.game.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.aistudio.nuclearfallout.game.model.EnvironmentType
import com.example.R

@Composable
fun environmentDrawableRes(environmentType: EnvironmentType): Int {
    return when (environmentType) {
        EnvironmentType.SUPERMARKET -> R.drawable.img_bg_supermarket_1798283741483
        EnvironmentType.STREETS,
        EnvironmentType.SHELTER_ENTRANCE -> R.drawable.img_bg_streets_1798283757649
        EnvironmentType.UNDERGROUND_SHELTER -> R.drawable.img_bg_shelter_b1_1798283741862
        EnvironmentType.WASTELAND,
        EnvironmentType.DEAD_CITY,
        EnvironmentType.DEAD_ZONE -> R.drawable.img_bg_wasteland_1798283756371
        EnvironmentType.UNDERGROUND_BUNKER,
        EnvironmentType.RESEARCH_LAB,
        EnvironmentType.RESISTANCE_HQ,
        EnvironmentType.LAST_HOPE -> R.drawable.img_bg_lab_1798283756815
    }
}

@Composable
fun IllustratedEnvironment(
    environmentType: EnvironmentType,
    modifier: Modifier = Modifier,
    showCharacter: Boolean = true,
    viewMode: SurvivorViewMode = SurvivorViewMode.FRONT_WALK,
    expression: SurvivorExpression = SurvivorExpression.NEUTRAL
) {
    val bgRes = environmentDrawableRes(environmentType)
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(bgRes)
    } else {
        null
    }

    val infiniteTransition = rememberInfiniteTransition(label = "env_fx")
    val dustDrift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(7500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dust"
    )
    val lampPulse by infiniteTransition.animateFloat(
        initialValue = 0.04f,
        targetValue = 0.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "lamp"
    )

    Box(modifier = modifier.fillMaxSize()) {
        // 1. Crisp Cel-Shaded Cartoon Background Artwork
        AsyncImage(
            model = bgRes,
            contentDescription = "Game environment",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // 2. Subtle Atmospheric Lighting & Drifting Dust Motes
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            when (environmentType) {
                EnvironmentType.UNDERGROUND_SHELTER,
                EnvironmentType.UNDERGROUND_BUNKER,
                EnvironmentType.RESEARCH_LAB -> {
                    // Warm overhead bulb gentle flicker halo
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFFD166).copy(alpha = lampPulse),
                                Color.Transparent
                            ),
                            center = Offset(w * 0.5f, h * 0.30f),
                            radius = w * 0.58f
                        ),
                        center = Offset(w * 0.5f, h * 0.30f),
                        radius = w * 0.58f
                    )
                }
                EnvironmentType.STREETS,
                EnvironmentType.SHELTER_ENTRANCE -> {
                    // Subtle siren red-amber atmospheric pulse at top edge
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFD9302E).copy(alpha = lampPulse * 1.15f),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = h * 0.38f
                        )
                    )
                }
                else -> {}
            }

            // Soft floating dust / ash motes
            val particleColor = when (environmentType) {
                EnvironmentType.WASTELAND,
                EnvironmentType.DEAD_CITY,
                EnvironmentType.DEAD_ZONE -> Color(0xFFE5D2B5)
                EnvironmentType.SUPERMARKET -> Color.White.copy(alpha = 0.25f)
                else -> Color(0xFFF6D79A)
            }
            val moteCount = if (environmentType == EnvironmentType.SUPERMARKET) 8 else 18
            for (i in 0 until moteCount) {
                val baseX = ((i * 97f) % 100f) / 100f
                val baseY = ((i * 61f) % 100f) / 100f
                val x = ((baseX + dustDrift * (0.12f + (i % 3) * 0.04f)) % 1f) * w
                val y = ((baseY + dustDrift * (0.18f + (i % 4) * 0.03f)) % 1f) * h
                val radius = 2.0f + (i % 3) * 1.4f
                val alpha = 0.12f + (i % 4) * 0.06f
                drawCircle(
                    color = particleColor.copy(alpha = alpha),
                    radius = radius,
                    center = Offset(x, y)
                )
            }

            // Gentle bottom vignette so white outlined floating text pops cleanly
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFF0E141C).copy(alpha = 0.28f),
                        Color(0xFF0E141C).copy(alpha = 0.62f)
                    ),
                    startY = h * 0.66f,
                    endY = h
                )
            )
            // Gentle top vignette so HUD pills stay razor sharp
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0E141C).copy(alpha = 0.58f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = h * 0.22f
                )
            )
        }

        // 3. Large Hero Cartoon Survivor with Smooth Walk / Idle Animation
        if (showCharacter) {
            SurvivorCharacter(
                viewMode = viewMode,
                expression = expression,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(0.72f)
                    .fillMaxHeight(0.56f)
                    .offset(y = (-68).dp)
            )
        }
    }
}
