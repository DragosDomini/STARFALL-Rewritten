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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.example.model.BlockCreationOverride
import com.example.model.BlockCreationSlot
import com.example.model.HexColorUtils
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
    modifier: Modifier = Modifier,
    creationOverrides: Map<String, BlockCreationOverride> = emptyMap()
) {
    val customThemeTint = remember(themeOption, creationOverrides) {
        val hex = creationOverrides[BlockCreationOverride.buildKey(BlockCreationSlot.THEME, themeOption.id)]?.customColorHex
        hex?.let { HexColorUtils.parseColorIntOrNull(it)?.let { c -> Color(c) } }
    }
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
            StarfallThemeOption.Handheld89 -> Modifier.background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF1F3814),
                        0.5f to Color(0xFF284819),
                        1.0f to Color(0xFF0F1F09)
                    )
                )
            )
            StarfallThemeOption.EventHorizon -> Modifier.background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF070106),
                        0.55f to Color(0xFF1B0411),
                        1.0f to Color(0xFF09020B)
                    )
                )
            )
            StarfallThemeOption.EclipseRift -> Modifier.background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF030106),
                        0.45f to Color(0xFF120312),
                        1.0f to Color(0xFF020C14)
                    )
                )
            )
            StarfallThemeOption.AuroraBorealis -> Modifier.background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF03191D),
                        0.48f to Color(0xFF0B2F3B),
                        1.0f to Color(0xFF080D24)
                    )
                )
            )
            StarfallThemeOption.SolarFlare -> Modifier.background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF280B04),
                        0.5f to Color(0xFF1B0706),
                        1.0f to Color(0xFF0B0308)
                    )
                )
            )
            StarfallThemeOption.CrimsonAbyss -> Modifier.background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF15020C),
                        0.55f to Color(0xFF09010B),
                        1.0f to Color(0xFF040006)
                    )
                )
            )
            StarfallThemeOption.CelestialSanctum -> Modifier.background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF19123B),
                        0.5f to Color(0xFF23184E),
                        1.0f to Color(0xFF0A081A)
                    )
                )
            )
            StarfallThemeOption.DarkNova -> Modifier.background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF1A040E),
                        0.52f to Color(0xFF2D0A1B),
                        1.0f to Color(0xFF07020A)
                    )
                )
            )
            StarfallThemeOption.TwinHarmony -> Modifier.background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF1E1338),
                        0.5f to Color(0xFF0E1D34),
                        1.0f to Color(0xFF070614)
                    )
                )
            )
            StarfallThemeOption.Glitched -> Modifier.background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF030109),
                        0.48f to Color(0xFF0E041A),
                        1.0f to Color(0xFF020C14)
                    )
                )
            )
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
                    StarfallThemeOption.Handheld89 -> Triple(
                        Brush.radialGradient(
                            colors = listOf(Color(0x668BAC0F), Color.Transparent),
                            center = Offset(w * 0.5f, h * 0.35f),
                            radius = maxDim * 0.58f
                        ),
                        Offset(w * 0.5f, h * 0.35f),
                        maxDim * 0.58f
                    )
                    StarfallThemeOption.EventHorizon -> Triple(
                        Brush.radialGradient(
                            colors = listOf(Color(0x66FF2A5F), Color.Transparent),
                            center = Offset(w * 0.28f, h * 0.26f),
                            radius = maxDim * 0.50f
                        ),
                        Offset(w * 0.28f, h * 0.26f),
                        maxDim * 0.50f
                    )
                    StarfallThemeOption.EclipseRift -> Triple(
                        Brush.radialGradient(
                            colors = listOf(Color(0x5500E5FF), Color(0x28FF2A5F), Color.Transparent),
                            center = Offset(w * 0.5f, h * 0.28f),
                            radius = maxDim * 0.54f
                        ),
                        Offset(w * 0.5f, h * 0.28f),
                        maxDim * 0.54f
                    )
                    StarfallThemeOption.AuroraBorealis -> Triple(
                        Brush.radialGradient(
                            colors = listOf(Color(0x6619FFB5), Color(0x337E4FFF), Color.Transparent),
                            center = Offset(w * 0.35f, h * 0.22f),
                            radius = maxDim * 0.62f
                        ),
                        Offset(w * 0.35f, h * 0.22f),
                        maxDim * 0.62f
                    )
                    StarfallThemeOption.SolarFlare -> Triple(
                        Brush.radialGradient(
                            colors = listOf(Color(0x66FF9E2C), Color(0x33FF3B1F), Color.Transparent),
                            center = Offset(w * 0.5f, h * 0.18f),
                            radius = maxDim * 0.58f
                        ),
                        Offset(w * 0.5f, h * 0.18f),
                        maxDim * 0.58f
                    )
                    StarfallThemeOption.CrimsonAbyss -> Triple(
                        Brush.radialGradient(
                            colors = listOf(Color(0x66D61349), Color.Transparent),
                            center = Offset(w * 0.5f, h * 0.26f),
                            radius = maxDim * 0.54f
                        ),
                        Offset(w * 0.5f, h * 0.26f),
                        maxDim * 0.54f
                    )
                    StarfallThemeOption.CelestialSanctum -> Triple(
                        Brush.radialGradient(
                            colors = listOf(Color(0x66FFE57F), Color(0x337E4FFF), Color.Transparent),
                            center = Offset(w * 0.5f, h * 0.24f),
                            radius = maxDim * 0.56f
                        ),
                        Offset(w * 0.5f, h * 0.24f),
                        maxDim * 0.56f
                    )
                    StarfallThemeOption.DarkNova -> Triple(
                        Brush.radialGradient(
                            colors = listOf(Color(0x66FF4D6D), Color(0x337C123A), Color.Transparent),
                            center = Offset(w * 0.48f, h * 0.30f),
                            radius = maxDim * 0.56f
                        ),
                        Offset(w * 0.48f, h * 0.30f),
                        maxDim * 0.56f
                    )
                    StarfallThemeOption.TwinHarmony -> Triple(
                        Brush.radialGradient(
                            colors = listOf(Color(0x66FFD56B), Color.Transparent),
                            center = Offset(w * 0.24f, h * 0.24f),
                            radius = maxDim * 0.52f
                        ),
                        Offset(w * 0.24f, h * 0.24f),
                        maxDim * 0.52f
                    )
                    StarfallThemeOption.Glitched -> Triple(
                        Brush.radialGradient(
                            colors = listOf(Color(0x5500F0FF), Color(0x285BFF7B), Color.Transparent),
                            center = Offset(w * 0.28f, h * 0.25f),
                            radius = maxDim * 0.54f
                        ),
                        Offset(w * 0.28f, h * 0.25f),
                        maxDim * 0.54f
                    )
                }

                val nebula2 = when (themeOption) {
                    StarfallThemeOption.Supernova -> Triple(
                        Brush.radialGradient(
                            colors = listOf(Color(0x55174C7C), Color.Transparent),
                            center = Offset(w * 0.8f, h * 0.7f),
                            radius = maxDim * 0.45f
                        ),
                        Offset(w * 0.8f, h * 0.7f),
                        maxDim * 0.45f
                    )
                    StarfallThemeOption.EventHorizon -> Triple(
                        Brush.radialGradient(
                            colors = listOf(Color(0x4800E5FF), Color.Transparent),
                            center = Offset(w * 0.76f, h * 0.72f),
                            radius = maxDim * 0.44f
                        ),
                        Offset(w * 0.76f, h * 0.72f),
                        maxDim * 0.44f
                    )
                    StarfallThemeOption.EclipseRift -> Triple(
                        Brush.radialGradient(
                            colors = listOf(Color(0x52FF3366), Color.Transparent),
                            center = Offset(w * 0.5f, h * 0.78f),
                            radius = maxDim * 0.48f
                        ),
                        Offset(w * 0.5f, h * 0.78f),
                        maxDim * 0.48f
                    )
                    StarfallThemeOption.AuroraBorealis -> Triple(
                        Brush.radialGradient(
                            colors = listOf(Color(0x5264E8FF), Color.Transparent),
                            center = Offset(w * 0.72f, h * 0.72f),
                            radius = maxDim * 0.50f
                        ),
                        Offset(w * 0.72f, h * 0.72f),
                        maxDim * 0.50f
                    )
                    StarfallThemeOption.SolarFlare -> Triple(
                        Brush.radialGradient(
                            colors = listOf(Color(0x44FF5722), Color.Transparent),
                            center = Offset(w * 0.25f, h * 0.80f),
                            radius = maxDim * 0.44f
                        ),
                        Offset(w * 0.25f, h * 0.80f),
                        maxDim * 0.44f
                    )
                    StarfallThemeOption.CrimsonAbyss -> Triple(
                        Brush.radialGradient(
                            colors = listOf(Color(0x487A0940), Color.Transparent),
                            center = Offset(w * 0.5f, h * 0.82f),
                            radius = maxDim * 0.48f
                        ),
                        Offset(w * 0.5f, h * 0.82f),
                        maxDim * 0.48f
                    )
                    StarfallThemeOption.TwinHarmony -> Triple(
                        Brush.radialGradient(
                            colors = listOf(Color(0x5500E5FF), Color.Transparent),
                            center = Offset(w * 0.78f, h * 0.76f),
                            radius = maxDim * 0.50f
                        ),
                        Offset(w * 0.78f, h * 0.76f),
                        maxDim * 0.50f
                    )
                    StarfallThemeOption.Glitched -> Triple(
                        Brush.radialGradient(
                            colors = listOf(Color(0x55FF2B60), Color.Transparent),
                            center = Offset(w * 0.74f, h * 0.76f),
                            radius = maxDim * 0.48f
                        ),
                        Offset(w * 0.74f, h * 0.76f),
                        maxDim * 0.48f
                    )
                    else -> null
                }

                onDrawBehind {
                    nebula1?.let { (brush, center, radius) ->
                        drawCircle(brush = brush, radius = radius, center = center)
                    }
                    nebula2?.let { (brush, center, radius) ->
                        drawCircle(brush = brush, radius = radius, center = center)
                    }
                    if (customThemeTint != null) {
                        drawRect(color = customThemeTint.copy(alpha = 0.18f), size = size)
                    }
                    if (themeOption == StarfallThemeOption.Handheld89) {
                        val step = 18.dp.toPx()
                        val gridColor = Color(0x1F9BBC0F)
                        var gx = 0f
                        while (gx < size.width) {
                            drawLine(gridColor, Offset(gx, 0f), Offset(gx, size.height), 1f)
                            gx += step
                        }
                        var gy = 0f
                        while (gy < size.height) {
                            drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), 1f)
                            gy += step
                        }
                    } else if (themeOption == StarfallThemeOption.EclipseRift) {
                        val eclipseCenter = Offset(size.width * 0.5f, size.height * 0.28f)
                        val r = minOf(size.width, size.height) * 0.23f
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x6600E5FF), Color(0x44FF3366), Color.Transparent),
                                center = eclipseCenter,
                                radius = r * 1.65f
                            ),
                            radius = r * 1.65f,
                            center = eclipseCenter
                        )
                        drawCircle(
                            color = Color(0xFF040107),
                            radius = r,
                            center = eclipseCenter
                        )
                        drawCircle(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color(0xAA00E5FF), Color(0xAAFF3366)),
                                startX = eclipseCenter.x - r,
                                endX = eclipseCenter.x + r
                            ),
                            radius = r,
                            center = eclipseCenter,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.5.dp.toPx())
                        )
                    } else if (themeOption == StarfallThemeOption.CrimsonAbyss) {
                        val step = 14.dp.toPx()
                        var gy = 0f
                        val scanColor = Color(0x16FF3366)
                        while (gy < size.height) {
                            drawLine(scanColor, Offset(0f, gy), Offset(size.width, gy), 1f)
                            gy += step
                        }
                    } else if (themeOption == StarfallThemeOption.Glitched) {
                        val step = 10.dp.toPx()
                        var gy = 0f
                        val scanColor = Color(0x1400F0FF)
                        while (gy < size.height) {
                            drawLine(scanColor, Offset(0f, gy), Offset(size.width, gy), 1f)
                            gy += step
                        }
                        if (!photoSensitivity) {
                            val blockColors = listOf(
                                Color(0x2800F0FF),
                                Color(0x28FF2B60),
                                Color(0x245BFF7B)
                            )
                            val blockH = 5.dp.toPx()
                            for (i in 0 until 9) {
                                val bx = ((i * 0.37f) % 0.82f) * size.width
                                val by = ((i * 0.29f + 0.08f) % 0.88f) * size.height
                                val bw = (32 + (i % 4) * 26).dp.toPx()
                                drawRect(
                                    color = blockColors[i % blockColors.size],
                                    topLeft = Offset(bx, by),
                                    size = Size(bw, blockH)
                                )
                            }
                        }
                    }
                }
            }
    ) {
        val glitchPalette = remember {
            listOf(Color(0xFF00F0FF), Color(0xFFFF2B60), Color(0xFF5BFF7B))
        }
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
            val isGlitched = themeOption == StarfallThemeOption.Glitched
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
                val specificColor = when {
                    isSupernova -> supernovaColors[idx % 3]
                    isGlitched -> glitchPalette[idx % 3]
                    else -> starTint
                }
                val center = Offset(x, y)

                if (isGlitched) {
                    val sz = radiusPx * 2.1f
                    if (!photoSensitivity) {
                        drawRect(
                            color = Color(0xFF00F0FF),
                            topLeft = Offset(x - sz * 0.5f - d * 1.5f, y - sz * 0.5f),
                            size = Size(sz, sz),
                            alpha = finalAlpha * 0.35f
                        )
                        drawRect(
                            color = Color(0xFFFF2B60),
                            topLeft = Offset(x - sz * 0.5f + d * 1.5f, y - sz * 0.5f),
                            size = Size(sz, sz),
                            alpha = finalAlpha * 0.35f
                        )
                    }
                    drawRect(
                        color = specificColor,
                        topLeft = Offset(x - sz * 0.5f, y - sz * 0.5f),
                        size = Size(sz, sz),
                        alpha = finalAlpha
                    )
                } else {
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
}
