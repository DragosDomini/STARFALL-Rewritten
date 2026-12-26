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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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

    val supernovaColors = remember {
        listOf(Color(0xFFFF92A5), Color(0xFF7BFFAD), Color(0xFF7BCBFF))
    }

    // Keep as State<Float> so animation ticks NEVER trigger recomposition.
    val driftState = if (photoSensitivity) {
        null
    } else {
        val transition = rememberInfiniteTransition(label = "starfield")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 16000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "star_drift"
        )
    }

    val baseBackgroundModifier = remember(themeOption) {
        when (themeOption) {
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
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(baseBackgroundModifier)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val maxDim = maxOf(w, h)

                // Cache radial nebula gradients once per size/theme change
                val nebula1 = when (themeOption) {
                    StarfallThemeOption.Classic -> Triple(
                        Brush.radialGradient(
                            colors = listOf(Color(0x6628105C), Color.Transparent),
                            center = Offset(w * 0.5f, h * 0.2f),
                            radius = maxDim * 0.52f
                        ),
                        Offset(w * 0.5f, h * 0.2f),
                        maxDim * 0.52f
                    )
                    StarfallThemeOption.Nebula -> Triple(
                        Brush.radialGradient(
                            colors = listOf(Color(0xAA2F1677), Color.Transparent),
                            center = Offset(w * 0.5f, h * 0.2f),
                            radius = maxDim * 0.56f
                        ),
                        Offset(w * 0.5f, h * 0.2f),
                        maxDim * 0.56f
                    )
                    StarfallThemeOption.Supernova -> Triple(
                        Brush.radialGradient(
                            colors = listOf(Color(0x557B1738), Color.Transparent),
                            center = Offset(w * 0.2f, h * 0.3f),
                            radius = maxDim * 0.42f
                        ),
                        Offset(w * 0.2f, h * 0.3f),
                        maxDim * 0.42f
                    )
                    StarfallThemeOption.Void -> Triple(
                        Brush.radialGradient(
                            colors = listOf(Color(0x8842126C), Color.Transparent),
                            center = Offset(w * 0.5f, h * 0.4f),
                            radius = maxDim * 0.50f
                        ),
                        Offset(w * 0.5f, h * 0.4f),
                        maxDim * 0.50f
                    )
                    StarfallThemeOption.Starlight -> null
                }

                val nebula2 = if (themeOption == StarfallThemeOption.Supernova) {
                    Triple(
                        Brush.radialGradient(
                            colors = listOf(Color(0x55174C7C), Color.Transparent),
                            center = Offset(w * 0.8f, h * 0.7f),
                            radius = maxDim * 0.45f
                        ),
                        Offset(w * 0.8f, h * 0.7f),
                        maxDim * 0.45f
                    )
                } else null

                onDrawBehind {
                    nebula1?.let { (brush, center, radius) ->
                        drawCircle(brush = brush, radius = radius, center = center)
                    }
                    nebula2?.let { (brush, center, radius) ->
                        drawCircle(brush = brush, radius = radius, center = center)
                    }
                }
            }
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer()
        ) {
            val w = size.width
            val h = size.height
            val driftProgress = driftState?.value ?: 0f
            val starTint = themeOption.starColor
            val isSupernova = themeOption == StarfallThemeOption.Supernova
            val d = density

            for (idx in stars.indices) {
                val s = stars[idx]
                val cycle = (s.yOffset + driftProgress * s.speedFactor) % 1f
                val y = h * (1.08f - cycle * 1.18f)
                val x = w * (s.xFrac + s.dxFrac * cycle)
                val fade = when {
                    cycle < 0.12f -> cycle / 0.12f
                    cycle > 0.88f -> (1f - cycle) / 0.12f
                    else -> 1f
                }
                val finalAlpha = (s.alpha * if (photoSensitivity) 0.7f else fade).coerceIn(0f, 1f)
                val radiusPx = s.radiusDp * d
                val specificColor = if (isSupernova) supernovaColors[idx % 3] else starTint
                val center = Offset(x, y)

                if (!photoSensitivity) {
                    drawCircle(
                        color = specificColor,
                        radius = radiusPx * 2.4f,
                        center = center,
                        alpha = finalAlpha * 0.25f
                    )
                }
                drawCircle(
                    color = specificColor,
                    radius = radiusPx,
                    center = center,
                    alpha = finalAlpha
                )
            }
        }
    }
}
