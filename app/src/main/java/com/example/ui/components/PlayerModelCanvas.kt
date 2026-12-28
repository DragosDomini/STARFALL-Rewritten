package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.model.HexColorUtils
import com.example.model.PlayerModelConfig
import kotlin.math.cos
import kotlin.math.sin

/**
 * Procedural vector pilot avatar driven live by [PlayerModelConfig].
 * Rendered inside Inventory's Player Model studio, GameScreen HUD, and Boss battles.
 */
@Composable
fun PlayerModelCanvas(
    config: PlayerModelConfig,
    photoSensitivity: Boolean,
    modifier: Modifier = Modifier,
    testTag: String = "player_model_canvas"
) {
    val primaryColor = remember(config.primaryColorHex) {
        Color(HexColorUtils.parseColorIntOrNull(config.primaryColorHex) ?: 0xFF8F68FF.toInt())
    }
    val accentColor = remember(config.accentColorHex) {
        Color(HexColorUtils.parseColorIntOrNull(config.accentColorHex) ?: 0xFFFFE15B.toInt())
    }

    val bobPhase = if (photoSensitivity) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "pilot_bob")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = 6.2831855f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "bob"
        )
        value
    }

    val bgBrush = remember(config.materialId, primaryColor, accentColor) {
        when (config.materialId) {
            "mat_gilded" -> Brush.radialGradient(listOf(accentColor.copy(alpha = 0.28f), Color(0xFF140B2A)))
            "mat_voidglass" -> Brush.radialGradient(listOf(Color(0x4400E5FF), Color(0xFF0A0314)))
            else -> Brush.radialGradient(listOf(primaryColor.copy(alpha = 0.28f), Color(0xFF0E081E)))
        }
    }

    Box(
        modifier = modifier
            .testTag(testTag)
            .semantics {
                contentDescription = "STARFALL pilot avatar (${config.outfitId}, ${config.headId})"
            }
            .clip(RoundedCornerShape(16.dp))
            .background(bgBrush)
            .border(1.2.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val bobY = if (photoSensitivity) 0f else sin(bobPhase) * h * 0.022f
            val cyHead = h * 0.43f + bobY
            val headR = minOf(w, h) * 0.21f
            val darkTrim = Color(
                red = (primaryColor.red * 0.42f).coerceIn(0f, 1f),
                green = (primaryColor.green * 0.42f).coerceIn(0f, 1f),
                blue = (primaryColor.blue * 0.42f).coerceIn(0f, 1f),
                alpha = 1f
            )

            // 1. Back Accessories (Wings / Halo / Twin Satellites)
            when (config.accessoryId) {
                "acc_halo" -> {
                    val ringR = headR * 1.75f
                    drawCircle(
                        color = accentColor.copy(alpha = 0.72f),
                        radius = ringR,
                        center = Offset(cx, cyHead),
                        style = Stroke(width = (headR * 0.14f).coerceAtLeast(1.8f))
                    )
                    for (i in 0 until 4) {
                        val a = bobPhase * 0.5f + i * 1.5708f
                        drawCircle(
                            color = Color.White,
                            radius = (headR * 0.12f).coerceAtLeast(1.6f),
                            center = Offset(cx + cos(a) * ringR, cyHead + sin(a) * ringR),
                            alpha = 0.85f
                        )
                    }
                }
                "acc_wings" -> {
                    val wingTop = cyHead + headR * 0.2f
                    val leftWing = Path().apply {
                        moveTo(cx - headR * 0.4f, wingTop + headR * 0.4f)
                        lineTo(cx - headR * 2.2f, wingTop - headR * 0.7f)
                        lineTo(cx - headR * 1.7f, wingTop + headR * 0.8f)
                        lineTo(cx - headR * 1.95f, wingTop + headR * 1.4f)
                        close()
                    }
                    val rightWing = Path().apply {
                        moveTo(cx + headR * 0.4f, wingTop + headR * 0.4f)
                        lineTo(cx + headR * 2.2f, wingTop - headR * 0.7f)
                        lineTo(cx + headR * 1.7f, wingTop + headR * 0.8f)
                        lineTo(cx + headR * 1.95f, wingTop + headR * 1.4f)
                        close()
                    }
                    drawPath(leftWing, Color(0xCCFF2455))
                    drawPath(rightWing, Color(0xCCFF2455))
                    drawPath(leftWing, accentColor.copy(alpha = 0.85f), style = Stroke(width = 1.6f))
                    drawPath(rightWing, accentColor.copy(alpha = 0.85f), style = Stroke(width = 1.6f))
                }
                "acc_twinsat" -> {
                    val satOffset = headR * 1.8f
                    val floatDelta = if (photoSensitivity) 0f else cos(bobPhase * 1.4f) * headR * 0.25f
                    drawCircle(Color(0xFFFFD56B), headR * 0.28f, Offset(cx - satOffset, cyHead - floatDelta))
                    drawCircle(Color(0xFF00E5FF), headR * 0.28f, Offset(cx + satOffset, cyHead + floatDelta))
                    drawCircle(Color.White, headR * 0.12f, Offset(cx - satOffset, cyHead - floatDelta))
                    drawCircle(Color.White, headR * 0.12f, Offset(cx + satOffset, cyHead + floatDelta))
                }
                "acc_cape" -> {
                    val cape = Path().apply {
                        moveTo(cx - headR * 1.05f, cyHead + headR * 0.72f)
                        lineTo(cx + headR * 1.05f, cyHead + headR * 0.72f)
                        lineTo(cx + headR * 1.85f, h * 0.96f)
                        lineTo(cx - headR * 1.85f, h * 0.96f)
                        close()
                    }
                    drawPath(cape, Brush.verticalGradient(listOf(primaryColor.copy(alpha = 0.85f), Color(0xFF190C36))))
                    drawPath(cape, accentColor.copy(alpha = 0.7f), style = Stroke(width = 1.6f))
                    drawCircle(Color.White, 2.0f, Offset(cx - headR * 0.85f, cyHead + headR * 1.85f), alpha = 0.8f)
                    drawCircle(accentColor, 2.4f, Offset(cx + headR * 0.95f, cyHead + headR * 2.05f), alpha = 0.85f)
                }
                "acc_shadow_cloak" -> {
                    val sway = if (photoSensitivity) 0f else sin(bobPhase * 1.2f) * headR * 0.18f
                    val leftPlume = Path().apply {
                        moveTo(cx - headR * 0.6f, cyHead + headR * 0.4f)
                        quadraticTo(cx - headR * 2.1f, cyHead + headR * 0.9f + sway, cx - headR * 1.9f, cyHead + headR * 2.2f)
                        lineTo(cx - headR * 0.9f, cyHead + headR * 1.6f)
                        close()
                    }
                    val rightPlume = Path().apply {
                        moveTo(cx + headR * 0.6f, cyHead + headR * 0.4f)
                        quadraticTo(cx + headR * 2.1f, cyHead + headR * 0.9f - sway, cx + headR * 1.9f, cyHead + headR * 2.2f)
                        lineTo(cx + headR * 0.9f, cyHead + headR * 1.6f)
                        close()
                    }
                    drawPath(leftPlume, Color(0xDD1A0514))
                    drawPath(rightPlume, Color(0xDD1A0514))
                    drawPath(leftPlume, Color(0xFFFF3366), style = Stroke(width = 1.6f))
                    drawPath(rightPlume, Color(0xFF00E5FF), style = Stroke(width = 1.6f))
                }
                "acc_duality_wings" -> {
                    val wingTop = cyHead + headR * 0.16f
                    val leftWing = Path().apply {
                        moveTo(cx - headR * 0.4f, wingTop + headR * 0.42f)
                        lineTo(cx - headR * 2.35f, wingTop - headR * 0.78f)
                        lineTo(cx - headR * 1.80f, wingTop + headR * 0.78f)
                        lineTo(cx - headR * 2.05f, wingTop + headR * 1.48f)
                        close()
                    }
                    val rightWing = Path().apply {
                        moveTo(cx + headR * 0.4f, wingTop + headR * 0.42f)
                        lineTo(cx + headR * 2.35f, wingTop - headR * 0.78f)
                        lineTo(cx + headR * 1.80f, wingTop + headR * 0.78f)
                        lineTo(cx + headR * 2.05f, wingTop + headR * 1.48f)
                        close()
                    }
                    drawPath(leftWing, Color(0xCCFFD56B))
                    drawPath(leftWing, Color.White.copy(alpha = 0.85f), style = Stroke(width = 1.6f))
                    drawPath(rightWing, Color(0xCC1A0618))
                    drawPath(rightWing, Color(0xFFFF3366), style = Stroke(width = 1.8f))
                }
            }

            // 2. Outfit / Torso
            val torsoTop = cyHead + headR * 0.88f
            val torsoW = headR * 2.35f
            val torsoH = h * 0.36f
            val torsoPath = Path().apply {
                moveTo(cx - torsoW * 0.38f, torsoTop)
                lineTo(cx + torsoW * 0.38f, torsoTop)
                lineTo(cx + torsoW * 0.54f, torsoTop + torsoH)
                lineTo(cx - torsoW * 0.54f, torsoTop + torsoH)
                close()
            }
            val outfitFill = when (config.outfitId) {
                "outfit_sovereign" -> Brush.verticalGradient(listOf(primaryColor, Color(0xFF3A1A6E)))
                "outfit_warden" -> Brush.verticalGradient(listOf(Color(0xFF2B0B1E), Color(0xFF0C0514)))
                "outfit_eclipse_coat" -> Brush.verticalGradient(listOf(Color(0xFF1A0716), Color(0xFF09030D)))
                "outfit_emissary" -> Brush.horizontalGradient(listOf(Color(0xFF53289A), Color(0xFF102A3A), Color(0xFF7B163C)))
                else -> Brush.verticalGradient(listOf(primaryColor.copy(alpha = 0.92f), darkTrim))
            }
            drawPath(torsoPath, outfitFill)
            drawPath(torsoPath, accentColor.copy(alpha = 0.78f), style = Stroke(width = (headR * 0.11f).coerceAtLeast(1.4f)))

            // Collar / Emblem by Outfit
            when (config.outfitId) {
                "outfit_sovereign" -> {
                    // High starlight collar
                    drawLine(accentColor, Offset(cx - torsoW * 0.48f, torsoTop - headR * 0.28f), Offset(cx, torsoTop + headR * 0.55f), 2.5f)
                    drawLine(accentColor, Offset(cx + torsoW * 0.48f, torsoTop - headR * 0.28f), Offset(cx, torsoTop + headR * 0.55f), 2.5f)
                }
                "outfit_warden" -> {
                    // Neon shoulder pauldrons & chest core
                    drawLine(Color(0xFFFF3366), Offset(cx - torsoW * 0.48f, torsoTop + 3f), Offset(cx + torsoW * 0.48f, torsoTop + 3f), 3.0f)
                    drawCircle(Color(0xFF00E5FF), headR * 0.22f, Offset(cx, torsoTop + torsoH * 0.42f))
                }
                "outfit_eclipse_coat" -> {
                    drawLine(Color(0xFFFF6D3D), Offset(cx - torsoW * 0.42f, torsoTop + 2f), Offset(cx, torsoTop + torsoH * 0.75f), 2.4f)
                    drawLine(Color(0xFFFF3366), Offset(cx + torsoW * 0.42f, torsoTop + 2f), Offset(cx, torsoTop + torsoH * 0.75f), 2.4f)
                    drawCircle(Color(0xFFFFD56B), headR * 0.16f, Offset(cx, torsoTop + torsoH * 0.34f))
                }
                "outfit_emissary" -> {
                    drawCircle(Color(0xFFFFE15B), headR * 0.24f, Offset(cx - headR * 0.14f, torsoTop + torsoH * 0.4f))
                    drawCircle(Color(0xFF00E5FF), headR * 0.24f, Offset(cx + headR * 0.14f, torsoTop + torsoH * 0.4f))
                }
                else -> {
                    drawCircle(accentColor, headR * 0.18f, Offset(cx, torsoTop + torsoH * 0.40f))
                }
            }

            // 3. Back Hair Layer
            when (config.hairId) {
                "hair_nebula" -> {
                    drawCircle(primaryColor.copy(alpha = 0.85f), headR * 1.24f, Offset(cx, cyHead - headR * 0.12f))
                    drawCircle(accentColor.copy(alpha = 0.45f), headR * 0.35f, Offset(cx - headR * 0.85f, cyHead - headR * 0.35f))
                    drawCircle(accentColor.copy(alpha = 0.45f), headR * 0.32f, Offset(cx + headR * 0.88f, cyHead - headR * 0.25f))
                }
                "hair_spikes" -> {
                    val spikes = Path().apply {
                        moveTo(cx - headR * 1.15f, cyHead)
                        lineTo(cx - headR * 1.45f, cyHead - headR * 0.72f)
                        lineTo(cx - headR * 0.65f, cyHead - headR * 0.95f)
                        lineTo(cx, cyHead - headR * 1.55f)
                        lineTo(cx + headR * 0.65f, cyHead - headR * 0.95f)
                        lineTo(cx + headR * 1.45f, cyHead - headR * 0.72f)
                        lineTo(cx + headR * 1.15f, cyHead)
                        close()
                    }
                    drawPath(spikes, Color(0xFF1A0928))
                    drawPath(spikes, Color(0xFF00E5FF), style = Stroke(width = 1.6f))
                }
                "hair_braids" -> {
                    drawCircle(primaryColor.copy(alpha = 0.9f), headR * 1.12f, Offset(cx, cyHead - headR * 0.18f))
                    drawRoundRect(
                        color = primaryColor,
                        topLeft = Offset(cx - headR * 1.24f, cyHead + headR * 0.05f),
                        size = Size(headR * 0.34f, headR * 1.35f),
                        cornerRadius = CornerRadius(headR * 0.18f, headR * 0.18f)
                    )
                    drawRoundRect(
                        color = primaryColor,
                        topLeft = Offset(cx + headR * 0.90f, cyHead + headR * 0.05f),
                        size = Size(headR * 0.34f, headR * 1.35f),
                        cornerRadius = CornerRadius(headR * 0.18f, headR * 0.18f)
                    )
                    drawCircle(accentColor, headR * 0.16f, Offset(cx - headR * 1.07f, cyHead + headR * 1.2f))
                    drawCircle(accentColor, headR * 0.16f, Offset(cx + headR * 1.07f, cyHead + headR * 1.2f))
                }
                "hair_duality" -> {
                    drawCircle(
                        brush = Brush.horizontalGradient(listOf(Color(0xFFFFD56B), Color(0xFF1A0826))),
                        radius = headR * 1.2f,
                        center = Offset(cx, cyHead - headR * 0.16f)
                    )
                    drawCircle(
                        brush = Brush.horizontalGradient(listOf(Color(0xFFFFE15B), Color(0xFF00E5FF))),
                        radius = headR * 1.2f,
                        center = Offset(cx, cyHead - headR * 0.16f),
                        style = Stroke(width = 1.6f)
                    )
                }
                else -> {
                    drawCircle(darkTrim, headR * 1.08f, Offset(cx, cyHead - headR * 0.18f))
                }
            }

            // 4. Head Base + Material Finish
            drawCircle(
                color = if (config.outfitId == "outfit_warden" || config.outfitId == "outfit_eclipse_coat") Color(0xFFF3E9F5) else Color(0xFFEDE8FF),
                radius = headR,
                center = Offset(cx, cyHead)
            )
            when (config.materialId) {
                "mat_gilded" -> drawCircle(
                    color = accentColor,
                    radius = headR,
                    center = Offset(cx, cyHead),
                    style = Stroke(width = (headR * 0.14f).coerceAtLeast(1.8f))
                )
                "mat_prism" -> drawCircle(
                    brush = Brush.sweepGradient(listOf(Color(0xFF00E5FF), Color(0xFFFFE15B), Color(0xFFBD67FF), Color(0xFF00E5FF))),
                    radius = headR * 1.04f,
                    center = Offset(cx, cyHead),
                    style = Stroke(width = (headR * 0.15f).coerceAtLeast(2.0f))
                )
                "mat_duality" -> {
                    drawCircle(
                        brush = Brush.horizontalGradient(listOf(Color(0xFFFFE15B), Color(0xFFFF3366), Color(0xFF00E5FF))),
                        radius = headR * 1.1f,
                        center = Offset(cx, cyHead),
                        style = Stroke(width = (headR * 0.16f).coerceAtLeast(2.2f))
                    )
                }
                "mat_voidglass" -> {
                    drawCircle(
                        brush = Brush.linearGradient(listOf(Color(0x5500E5FF), Color(0x55FF3366))),
                        radius = headR,
                        center = Offset(cx, cyHead)
                    )
                    drawCircle(Color(0xFF00E5FF), headR, Offset(cx, cyHead), style = Stroke(width = 1.8f))
                }
                else -> drawCircle(
                    color = primaryColor.copy(alpha = 0.75f),
                    radius = headR,
                    center = Offset(cx, cyHead),
                    style = Stroke(width = 1.5f)
                )
            }

            // 5. Eyes / Face
            val eyeY = cyHead + headR * 0.05f
            val eyeDx = headR * 0.36f
            when (config.faceId) {
                "face_glitched" -> {
                    val visW = headR * 1.48f
                    val visH = headR * 0.56f
                    drawRoundRect(
                        color = Color(0xFF090314),
                        topLeft = Offset(cx - visW * 0.5f, eyeY - visH * 0.5f),
                        size = Size(visW, visH),
                        cornerRadius = CornerRadius(visH * 0.35f, visH * 0.35f)
                    )
                    drawLine(Color(0xFF00F0FF), Offset(cx - visW * 0.35f, eyeY - 2f), Offset(cx + visW * 0.35f, eyeY - 2f), 2.2f)
                    drawLine(Color(0xFFFF2B60), Offset(cx - visW * 0.25f, eyeY + 3f), Offset(cx + visW * 0.38f, eyeY + 3f), 2.0f)
                }
                "face_slit" -> {
                    drawOval(Color(0xFFFF2455), Offset(cx - eyeDx - headR * 0.14f, eyeY - headR * 0.14f), Size(headR * 0.28f, headR * 0.26f))
                    drawOval(Color(0xFFFF2455), Offset(cx + eyeDx - headR * 0.14f, eyeY - headR * 0.14f), Size(headR * 0.28f, headR * 0.26f))
                    drawLine(Color.Black, Offset(cx - eyeDx, eyeY - headR * 0.11f), Offset(cx - eyeDx, eyeY + headR * 0.11f), 2.0f)
                    drawLine(Color.Black, Offset(cx + eyeDx, eyeY - headR * 0.11f), Offset(cx + eyeDx, eyeY + headR * 0.11f), 2.0f)
                }
                "face_starry" -> {
                    val r = headR * 0.18f
                    drawCircle(primaryColor, r, Offset(cx - eyeDx, eyeY))
                    drawCircle(primaryColor, r, Offset(cx + eyeDx, eyeY))
                    drawCircle(accentColor, r * 0.55f, Offset(cx - eyeDx, eyeY))
                    drawCircle(accentColor, r * 0.55f, Offset(cx + eyeDx, eyeY))
                    drawCircle(Color.White, r * 0.25f, Offset(cx - eyeDx - 1.5f, eyeY - 1.5f))
                    drawCircle(Color.White, r * 0.25f, Offset(cx + eyeDx - 1.5f, eyeY - 1.5f))
                }
                "face_glasses" -> {
                    val r = headR * 0.15f
                    drawCircle(Color(0xFF1F163D), r, Offset(cx - eyeDx, eyeY))
                    drawCircle(Color(0xFF1F163D), r, Offset(cx + eyeDx, eyeY))
                    drawCircle(Color.White, r * 0.35f, Offset(cx - eyeDx - 1f, eyeY - 1f))
                    drawCircle(Color.White, r * 0.35f, Offset(cx + eyeDx - 1f, eyeY - 1f))
                    drawCircle(accentColor, headR * 0.27f, Offset(cx - eyeDx, eyeY), style = Stroke(width = 2.0f))
                    drawCircle(accentColor, headR * 0.27f, Offset(cx + eyeDx, eyeY), style = Stroke(width = 2.0f))
                    drawLine(accentColor, Offset(cx - eyeDx + headR * 0.27f, eyeY), Offset(cx + eyeDx - headR * 0.27f, eyeY), 2.0f)
                }
                "face_eclipse" -> {
                    val r = headR * 0.20f
                    drawCircle(Color(0xFF00E5FF), r * 1.15f, Offset(cx - eyeDx, eyeY))
                    drawCircle(Color(0xFF00E5FF), r * 1.15f, Offset(cx + eyeDx, eyeY))
                    drawCircle(Color.Black, r * 0.72f, Offset(cx - eyeDx, eyeY))
                    drawCircle(Color.Black, r * 0.72f, Offset(cx + eyeDx, eyeY))
                }
                else -> {
                    val r = headR * 0.16f
                    drawCircle(Color(0xFF1F163D), r, Offset(cx - eyeDx, eyeY))
                    drawCircle(Color(0xFF1F163D), r, Offset(cx + eyeDx, eyeY))
                    drawCircle(Color.White, r * 0.35f, Offset(cx - eyeDx - 1f, eyeY - 1f))
                    drawCircle(Color.White, r * 0.35f, Offset(cx + eyeDx - 1f, eyeY - 1f))
                }
            }
            // Smile / Determined Mouth
            drawLine(
                color = Color(0xFF281948),
                start = Offset(cx - headR * 0.20f, cyHead + headR * 0.48f),
                end = Offset(cx + headR * 0.20f, cyHead + headR * 0.45f),
                strokeWidth = (headR * 0.09f).coerceAtLeast(1.4f),
                cap = StrokeCap.Round
            )

            // 6. Headgear (Crown / Visor / Horns / Convergence)
            val headTop = cyHead - headR
            when (config.headId) {
                "head_crown" -> {
                    val crown = Path().apply {
                        moveTo(cx - headR * 0.72f, headTop + headR * 0.15f)
                        lineTo(cx - headR * 0.56f, headTop - headR * 0.45f)
                        lineTo(cx - headR * 0.22f, headTop - headR * 0.05f)
                        lineTo(cx, headTop - headR * 0.62f)
                        lineTo(cx + headR * 0.22f, headTop - headR * 0.05f)
                        lineTo(cx + headR * 0.56f, headTop - headR * 0.45f)
                        lineTo(cx + headR * 0.72f, headTop + headR * 0.15f)
                        close()
                    }
                    drawPath(crown, accentColor)
                    drawPath(crown, Color.White.copy(alpha = 0.7f), style = Stroke(width = 1.4f))
                }
                "head_horns" -> {
                    val lHorn = Path().apply {
                        moveTo(cx - headR * 0.55f, headTop + headR * 0.18f)
                        quadraticTo(cx - headR * 1.15f, headTop - headR * 0.35f, cx - headR * 0.78f, headTop - headR * 0.92f)
                        quadraticTo(cx - headR * 0.60f, headTop - headR * 0.32f, cx - headR * 0.30f, headTop + headR * 0.05f)
                        close()
                    }
                    val rHorn = Path().apply {
                        moveTo(cx + headR * 0.55f, headTop + headR * 0.18f)
                        quadraticTo(cx + headR * 1.15f, headTop - headR * 0.35f, cx + headR * 0.78f, headTop - headR * 0.92f)
                        quadraticTo(cx + headR * 0.60f, headTop - headR * 0.32f, cx + headR * 0.30f, headTop + headR * 0.05f)
                        close()
                    }
                    drawPath(lHorn, Color(0xFF1A0716))
                    drawPath(rHorn, Color(0xFF1A0716))
                    drawPath(lHorn, Color(0xFFFF3366), style = Stroke(width = 1.5f))
                    drawPath(rHorn, Color(0xFF00E5FF), style = Stroke(width = 1.5f))
                }
                "head_convergence" -> {
                    val crown = Path().apply {
                        moveTo(cx - headR * 0.55f, headTop + headR * 0.1f)
                        lineTo(cx, headTop - headR * 0.68f)
                        lineTo(cx + headR * 0.55f, headTop + headR * 0.1f)
                        close()
                    }
                    drawPath(crown, accentColor)
                    drawLine(Color(0xFFFF3366), Offset(cx - headR * 0.5f, headTop), Offset(cx - headR * 1.0f, headTop - headR * 0.8f), 3.0f, StrokeCap.Round)
                    drawLine(Color(0xFF00E5FF), Offset(cx + headR * 0.5f, headTop), Offset(cx + headR * 1.0f, headTop - headR * 0.8f), 3.0f, StrokeCap.Round)
                }
                "head_halo_band" -> {
                    drawLine(accentColor, Offset(cx - headR * 0.85f, headTop + headR * 0.22f), Offset(cx + headR * 0.85f, headTop + headR * 0.22f), 3.2f, StrokeCap.Round)
                    val gem = Path().apply {
                        moveTo(cx, headTop - headR * 0.12f)
                        lineTo(cx + headR * 0.22f, headTop + headR * 0.22f)
                        lineTo(cx, headTop + headR * 0.48f)
                        lineTo(cx - headR * 0.22f, headTop + headR * 0.22f)
                        close()
                    }
                    drawPath(gem, Color(0xFF72F1FF))
                    drawPath(gem, Color.White, style = Stroke(width = 1.4f))
                }
                "head_mask" -> {
                    val mask = Path().apply {
                        moveTo(cx - headR * 0.88f, cyHead + headR * 0.12f)
                        lineTo(cx + headR * 0.88f, cyHead + headR * 0.12f)
                        lineTo(cx + headR * 0.65f, cyHead + headR * 0.82f)
                        lineTo(cx, cyHead + headR * 0.96f)
                        lineTo(cx - headR * 0.65f, cyHead + headR * 0.82f)
                        close()
                    }
                    drawPath(mask, Color(0xEE180614))
                    drawPath(mask, Color(0xFFFF3366), style = Stroke(width = 1.6f))
                    drawLine(Color(0xFF00E5FF), Offset(cx - headR * 0.45f, cyHead + headR * 0.45f), Offset(cx + headR * 0.45f, cyHead + headR * 0.45f), 1.8f)
                }
                else -> {
                    // Astral Pilot Visor rim on forehead
                    drawRoundRect(
                        brush = Brush.horizontalGradient(listOf(Color(0xAA00E5FF), primaryColor.copy(alpha = 0.85f))),
                        topLeft = Offset(cx - headR * 0.82f, headTop + headR * 0.05f),
                        size = Size(headR * 1.64f, headR * 0.34f),
                        cornerRadius = CornerRadius(headR * 0.18f, headR * 0.18f)
                    )
                }
            }
        }
    }
}
