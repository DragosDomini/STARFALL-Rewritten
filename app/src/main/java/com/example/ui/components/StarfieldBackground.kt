package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.model.StarfallThemeOption
import kotlin.random.Random

private data class StarParticle(
    val xFrac: Float,
    val dxFrac: Float,
    val yOffset: Float,
    val speedFactor: Float,
    val radiusDp: Float,
    val alpha: Float
)

@Composable
fun StarfieldBackground(
    themeOption: StarfallThemeOption,
    photoSensitivity: Boolean,
    modifier: Modifier = Modifier
) {
    val stars = remember {
        val rng = Random(42)
        List(45) {
            StarParticle(
                xFrac = rng.nextFloat(),
                dxFrac = (rng.nextFloat() * 0.18f) - 0.09f,
                yOffset = rng.nextFloat(),
                speedFactor = 0.55f + rng.nextFloat() * 0.95f,
                radiusDp = 0.7f + rng.nextFloat() * 1.8f,
                alpha = 0.35f + rng.nextFloat() * 0.65f
            )
        }
    }

    val driftProgress = if (photoSensitivity) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "starfield")
        val anim by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 16000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "star_drift"
        )
        anim
    }

    val baseBackgroundModifier = when (themeOption) {
        StarfallThemeOption.Starlight -> Modifier.background(
            Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color(0xFF0D3152),
                    0.5f to Color(0xFF142F4A),
                    1.0f to Color(0xFF09101E)
                )
            )
        )
        StarfallThemeOption.Nebula -> Modifier.background(Color(0xFF070516))
        StarfallThemeOption.Supernova -> Modifier.background(Color(0xFF09040C))
        StarfallThemeOption.Void -> Modifier.background(Color(0xFF030106))
        StarfallThemeOption.Classic -> Modifier.background(Color(0xFF05040B))
    }

    Box(modifier = modifier.fillMaxSize().then(baseBackgroundModifier)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Theme-matched radial nebula glows from style.css
            when (themeOption) {
                StarfallThemeOption.Classic -> {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x6628105C), Color.Transparent),
                            center = Offset(w * 0.5f, h * 0.2f),
                            radius = maxOf(w, h) * 0.52f
                        ),
                        radius = maxOf(w, h) * 0.52f,
                        center = Offset(w * 0.5f, h * 0.2f)
                    )
                }
                StarfallThemeOption.Nebula -> {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xAA2F1677), Color.Transparent),
                            center = Offset(w * 0.5f, h * 0.2f),
                            radius = maxOf(w, h) * 0.56f
                        ),
                        radius = maxOf(w, h) * 0.56f,
                        center = Offset(w * 0.5f, h * 0.2f)
                    )
                }
                StarfallThemeOption.Supernova -> {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x557B1738), Color.Transparent),
                            center = Offset(w * 0.2f, h * 0.3f),
                            radius = maxOf(w, h) * 0.42f
                        ),
                        radius = maxOf(w, h) * 0.42f,
                        center = Offset(w * 0.2f, h * 0.3f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x55174C7C), Color.Transparent),
                            center = Offset(w * 0.8f, h * 0.7f),
                            radius = maxOf(w, h) * 0.45f
                        ),
                        radius = maxOf(w, h) * 0.45f,
                        center = Offset(w * 0.8f, h * 0.7f)
                    )
                }
                StarfallThemeOption.Void -> {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x8842126C), Color.Transparent),
                            center = Offset(w * 0.5f, h * 0.4f),
                            radius = maxOf(w, h) * 0.50f
                        ),
                        radius = maxOf(w, h) * 0.50f,
                        center = Offset(w * 0.5f, h * 0.4f)
                    )
                }
                StarfallThemeOption.Starlight -> Unit
            }

            // Drifting cosmic stars
            val starTint = themeOption.starColor
            stars.forEachIndexed { idx, s ->
                val cycle = (s.yOffset + driftProgress * s.speedFactor) % 1f
                val y = h * (1.08f - cycle * 1.18f)
                val x = w * (s.xFrac + s.dxFrac * cycle)
                val fade = when {
                    cycle < 0.12f -> cycle / 0.12f
                    cycle > 0.88f -> (1f - cycle) / 0.12f
                    else -> 1f
                }
                val finalAlpha = (s.alpha * if (photoSensitivity) 0.7f else fade).coerceIn(0f, 1f)
                val radiusPx = s.radiusDp * density
                val specificColor = when (themeOption) {
                    StarfallThemeOption.Supernova -> when (idx % 3) {
                        0 -> Color(0xFFFF92A5)
                        1 -> Color(0xFF7BFFAD)
                        else -> Color(0xFF7BCBFF)
                    }
                    else -> starTint
                }

                // Soft outer glow
                if (!photoSensitivity) {
                    drawCircle(
                        color = specificColor.copy(alpha = finalAlpha * 0.25f),
                        radius = radiusPx * 2.4f,
                        center = Offset(x, y)
                    )
                }
                drawCircle(
                    color = specificColor.copy(alpha = finalAlpha),
                    radius = radiusPx,
                    center = Offset(x, y)
                )
            }
        }
    }
}
