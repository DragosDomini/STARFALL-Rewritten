package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ShopkeeperReaction
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private val EvilSmoothEase = CubicBezierEasing(0.32f, 0.0f, 0.2f, 1.0f)
private val EvilCrimson = Color(0xFFFF2455)
private val EvilCyan = Color(0xFF00E5FF)
private val EvilLidTop = Color(0xFF544951)
private val EvilLidBot = Color(0xFF38353C)
private val EvilChin = Color(0xFF342C36)
private val EvilInk = Color(0xFF050206)

/**
 * Animated Evil Twin Shopkeeper portrait.
 * - When [revealed] is false: shrouded in a deep obsidian silhouette with ONLY his glowing
 *   crimson slit eyes blinking & tracking in the dark.
 * - When [revealed] is true: full animated face with crimson slit-eye tracking, dark-charcoal
 *   eyelid blinks, sharp-fanged talking smirk synced to [isSpeaking]/[voiceAmplitude], sly/angry
 *   eyebrows, cracked-glasses sheen sweep, rune shimmer, and swirling crimson/cyan rift embers.
 */
@Composable
fun EvilShopkeeperAvatar(
    revealed: Boolean,
    isSpeaking: Boolean,
    voiceAmplitude: Float,
    photoSensitivity: Boolean,
    isPeeved: Boolean,
    reactionToken: Int,
    reactionType: ShopkeeperReaction,
    revealFlash: Float,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animTimeSec = remember { mutableFloatStateOf(0f) }
    val blinkProgress = remember { Animatable(0f) }
    val gazeX = remember { Animatable(0f) }
    val gazeY = remember { Animatable(0f) }
    val glassesSweep = remember { Animatable(0f) }
    val smoothMouthOpen = remember { Animatable(0f) }
    val tiltDeg = remember { Animatable(0f) }
    val angryBrow = remember { Animatable(if (isPeeved) 0.7f else 0.15f) }
    val reactionBurst = remember { Animatable(0f) }
    val pathCache = remember { ShopkeeperPathCache() }

    val embers = remember {
        val rng = Random(66613)
        List(18) { i ->
            Triple(
                rng.nextFloat(),
                rng.nextFloat(),
                Triple(0.03f + rng.nextFloat() * 0.04f, rng.nextFloat() * 6.28f, i % 3 == 0)
            )
        }
    }

    // Continuous smooth time clock
    LaunchedEffect(photoSensitivity) {
        if (photoSensitivity) return@LaunchedEffect
        val startNanos = withFrameNanos { it }
        while (isActive) {
            withFrameNanos { now ->
                animTimeSec.floatValue = (now - startNanos) / 1_000_000_000f
            }
        }
    }

    // Blink loop (slower & more menacing in shadow mode)
    LaunchedEffect(photoSensitivity, revealed) {
        val rng = Random(1984)
        while (isActive) {
            delay(if (revealed) rng.nextLong(2200L, 4800L) else rng.nextLong(2600L, 5600L))
            if (photoSensitivity) continue
            blinkProgress.animateTo(1f, tween(115, easing = EvilSmoothEase))
            delay(55L)
            blinkProgress.animateTo(0f, tween(190, easing = EvilSmoothEase))
        }
    }

    // Smooth menacing eye-tracking loop
    LaunchedEffect(photoSensitivity, isSpeaking) {
        val rng = Random(4411)
        while (isActive) {
            if (photoSensitivity) {
                gazeX.snapTo(0f)
                gazeY.snapTo(0f)
                delay(1000L)
                continue
            }
            val targetX = if (isSpeaking) (rng.nextFloat() - 0.5f) * 0.4f else (rng.nextFloat() - 0.5f) * 1.4f
            val targetY = (rng.nextFloat() - 0.5f) * 0.6f
            launch { gazeX.animateTo(targetX.coerceIn(-1f, 1f), tween(560, easing = EvilSmoothEase)) }
            launch { gazeY.animateTo(targetY.coerceIn(-0.8f, 0.8f), tween(560, easing = EvilSmoothEase)) }
            delay(rng.nextLong(1700L, 3800L))
        }
    }

    // Cracked-glasses sheen sweep when revealed
    LaunchedEffect(photoSensitivity, revealed) {
        if (photoSensitivity || !revealed) return@LaunchedEffect
        while (isActive) {
            delay(4600L)
            glassesSweep.snapTo(0f)
            glassesSweep.animateTo(1f, tween(920, easing = FastOutSlowInEasing))
            glassesSweep.snapTo(0f)
        }
    }

    // Smooth mouth amplitude tracking
    LaunchedEffect(isSpeaking, voiceAmplitude, photoSensitivity) {
        val target = if (isSpeaking) {
            if (photoSensitivity) 0.42f else voiceAmplitude.coerceIn(0f, 1f)
        } else {
            0f
        }
        smoothMouthOpen.animateTo(
            targetValue = target,
            animationSpec = tween(durationMillis = if (target > smoothMouthOpen.value) 55 else 90)
        )
    }

    // Angry/sly brow posture
    LaunchedEffect(isPeeved, reactionType, reactionToken) {
        val target = when {
            isPeeved || reactionType == ShopkeeperReaction.PEEVED -> 0.88f
            reactionType == ShopkeeperReaction.SHORT -> 0.62f
            reactionType == ShopkeeperReaction.PURCHASE -> 0.0f
            else -> 0.25f
        }
        angryBrow.animateTo(target, tween(340, easing = EvilSmoothEase))
    }

    // Reaction tilt & rift ember burst
    LaunchedEffect(reactionToken) {
        if (reactionToken <= 0 || photoSensitivity) return@LaunchedEffect
        when (reactionType) {
            ShopkeeperReaction.PURCHASE, ShopkeeperReaction.EQUIP -> {
                launch {
                    reactionBurst.snapTo(0f)
                    reactionBurst.animateTo(1f, tween(950, easing = LinearEasing))
                    reactionBurst.snapTo(0f)
                }
                launch {
                    tiltDeg.animateTo(-1.8f, tween(220, easing = EvilSmoothEase))
                    tiltDeg.animateTo(0f, tween(420, easing = EvilSmoothEase))
                }
            }
            ShopkeeperReaction.PEEVED, ShopkeeperReaction.SHORT -> {
                launch {
                    tiltDeg.animateTo(2.1f, tween(180, easing = EvilSmoothEase))
                    tiltDeg.animateTo(-1.2f, tween(160, easing = EvilSmoothEase))
                    tiltDeg.animateTo(0f, tween(320, easing = EvilSmoothEase))
                }
                launch {
                    blinkProgress.animateTo(1f, tween(110, easing = EvilSmoothEase))
                    delay(80L)
                    blinkProgress.animateTo(0f, tween(200, easing = EvilSmoothEase))
                }
            }
            else -> Unit
        }
    }

    val pulse = if (photoSensitivity) {
        0.5f
    } else {
        val inf = rememberInfiniteTransition(label = "evil_avatar_pulse")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(2200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "evil_border_pulse"
        ).value
    }

    Box(
        modifier = modifier
            .testTag("evil_shopkeeper_button")
            .shadow(if (revealed) 18.dp else 4.dp, RoundedCornerShape(22.dp), spotColor = if (revealed) EvilCrimson else Color.Black)
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF010003))
            .border(
                width = if (revealed) 1.6.dp else 1.dp,
                color = if (revealed) {
                    lerp(EvilCrimson, EvilCyan, pulse * 0.48f)
                } else {
                    Color(0xFF14050B)
                },
                shape = RoundedCornerShape(22.dp)
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = EvilCrimson),
                onClick = onTap
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(896f / 1200f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        if (!photoSensitivity) {
                            val t = animTimeSec.floatValue
                            val breath = sin(t * 1.1f)
                            val nod = if (isSpeaking && revealed) smoothMouthOpen.value * 2.2f else 0f
                            transformOrigin = TransformOrigin(0.5f, 0.96f)
                            scaleX = 1.02f + breath * 0.005f
                            scaleY = 1.02f + breath * 0.009f
                            rotationZ = tiltDeg.value + sin(t * 0.48f) * (if (revealed) 0.35f else 0.18f)
                            translationY = -breath * 2.5f + nod
                        }
                    }
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_evil_shopkeeper),
                    contentDescription = stringResource(R.string.evil_shopkeeper_desc),
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )

                // Shroud portrait in deep shadow BEFORE unlock, leaving ONLY glowing crimson slit eyes
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val sx = w / 896f
                    val sy = h / 1200f
                    val t = animTimeSec.floatValue
                    val blink = blinkProgress.value
                    val gx = if (photoSensitivity) 0f else gazeX.value
                    val gy = if (photoSensitivity) 0f else gazeY.value

                    if (!revealed) {
                        // Pitch-black darkness hiding EVERYTHING except glowing crimson slit eyes
                        drawRect(color = Color(0xFF010003))
                        drawShadowGlowingEyes(w, h, gx, gy, blink, t, photoSensitivity, pathCache)
                    } else {
                        // Full animated face on the unveiled Evil Twin!
                        drawEvilAnimatedEyes(w, h, gx, gy, blink, t, photoSensitivity, pathCache)

                        if (smoothMouthOpen.value > 0.03f) {
                            drawEvilTalkingMouth(w, h, smoothMouthOpen.value, pathCache)
                        }

                        drawEvilBrows(w, h, angryBrow.value, smoothMouthOpen.value, pathCache)

                        if (!photoSensitivity) {
                            drawEvilGlassesGlint(w, h, glassesSweep.value, pathCache)
                            // Horn rune shimmer
                            val runeAlpha = (0.30f + 0.25f * sin(t * 2.2f)).coerceIn(0f, 0.7f)
                            drawCircle(
                                color = EvilCrimson,
                                radius = 22f * sx,
                                center = Offset(310f * sx, 225f * sy),
                                alpha = runeAlpha * 0.4f,
                                blendMode = BlendMode.Plus
                            )
                            drawCircle(
                                color = EvilCyan,
                                radius = 22f * sx,
                                center = Offset(586f * sx, 225f * sy),
                                alpha = runeAlpha * 0.35f,
                                blendMode = BlendMode.Plus
                            )
                        }
                    }

                    // Drifting crimson & cyan rift embers (only visible once unlocked)
                    if (!photoSensitivity && revealed) {
                        for ((bx, by, meta) in embers) {
                            val (speed, phase, isCyan) = meta
                            val ny = ((by - t * speed) % 1f + 1f) % 1f
                            val nx = (bx + sin(t * 0.8f + phase) * 0.025f).coerceIn(0.03f, 0.97f)
                            val edge = minOf(ny / 0.1f, (1f - ny) / 0.1f).coerceIn(0f, 1f)
                            val col = if (isCyan) EvilCyan else EvilCrimson
                            drawCircle(
                                color = col,
                                radius = (2.4f + (phase % 2.4f)) * sx,
                                center = Offset(nx * w, ny * h),
                                alpha = edge * 0.58f
                            )
                        }
                    }

                    // Purchase/equip rift spark burst
                    if (reactionBurst.value > 0.01f && !photoSensitivity && revealed) {
                        val p = reactionBurst.value
                        val a = (1f - p) * 0.85f
                        drawCircle(
                            color = EvilCyan,
                            radius = w * (0.14f + p * 0.55f),
                            center = Offset(w * 0.5f, h * 0.52f),
                            alpha = a * 0.55f,
                            style = Stroke(width = (8f * (1f - p)).coerceAtLeast(1.5f))
                        )
                    }

                    // Dramatic reveal flash when the 6,666 Stardust veil shatters
                    if (revealFlash > 0.005f) {
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.White, EvilCyan.copy(alpha = 0.8f), EvilCrimson.copy(alpha = 0.45f)),
                                center = Offset(w * 0.5f, h * 0.40f),
                                radius = w * 1.1f
                            ),
                            alpha = revealFlash.coerceIn(0f, 1f)
                        )
                    }

                    // Bottom counter edge accent line (only when revealed)
                    if (revealed) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.Transparent, EvilCrimson.copy(alpha = 0.24f + pulse * 0.10f)),
                                startY = h * 0.78f,
                                endY = h
                            )
                        )
                        drawLine(
                            brush = Brush.horizontalGradient(
                                listOf(Color.Transparent, EvilCyan.copy(alpha = 0.85f), EvilCrimson, Color.Transparent)
                            ),
                            start = Offset(0f, h * 0.965f),
                            end = Offset(w, h * 0.965f),
                            strokeWidth = 3f
                        )
                    }
                }
            }

            // Stationary polished walnut & brass counter edge anchored along bottom of portrait frame
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer()
            ) {
                val breath01 = 0.5f + 0.5f * sin(animTimeSec.floatValue * 1.15f)
                drawShopCounterLedge(
                    w = size.width,
                    h = size.height,
                    breath01 = breath01,
                    isPeeved = isPeeved,
                    purchaseGlow = reactionBurst.value
                )
            }
        }
    }
}

private fun DrawScope.drawShadowGlowingEyes(
    w: Float,
    h: Float,
    gazeX: Float,
    gazeY: Float,
    blink: Float,
    timeSec: Float,
    photoSensitivity: Boolean,
    cache: ShopkeeperPathCache
) {
    val sx = w / 896f
    val sy = h / 1200f
    val openScale = (1f - blink.coerceIn(0f, 1f)).coerceAtLeast(0.06f)
    val glowPulse = if (photoSensitivity) 0.9f else (0.82f + 0.18f * sin(timeSec * 2.1f))
    val dx = gazeX * 5.0f * sx
    val dy = gazeY * 2.5f * sy

    val eyes = listOf(373f to 406f, 524f to 404f)
    for ((ex, ey) in eyes) {
        val cx = ex * sx + dx
        val cy = ey * sy + dy
        val rx = 25f * sx
        val ry = 11.5f * sy * openScale

        // Outer crimson halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(EvilCrimson.copy(alpha = 0.65f * glowPulse * openScale), Color.Transparent),
                center = Offset(cx, cy),
                radius = rx * 2.6f
            ),
            radius = rx * 2.6f,
            center = Offset(cx, cy),
            blendMode = BlendMode.Plus
        )

        // Glowing almond eye silhouette
        val eyePath = cache.irisPath.apply {
            reset()
            moveTo(cx - rx, cy)
            quadraticTo(cx, cy - ry * 1.45f, cx + rx, cy)
            quadraticTo(cx, cy + ry * 1.15f, cx - rx, cy)
            close()
        }
        drawPath(eyePath, EvilCrimson.copy(alpha = 0.95f * glowPulse))

        if (openScale > 0.25f) {
            // Intense pale-pink slit core
            drawOval(
                color = Color(0xFFFFD6DF),
                topLeft = Offset(cx - 4.2f * sx, cy - ry * 0.72f),
                size = Size(8.4f * sx, (ry * 1.44f).coerceAtLeast(1.5f))
            )
        }
    }
}

private fun DrawScope.drawEvilAnimatedEyes(
    w: Float,
    h: Float,
    gazeX: Float,
    gazeY: Float,
    blink: Float,
    timeSec: Float,
    photoSensitivity: Boolean,
    cache: ShopkeeperPathCache
) {
    val sx = w / 896f
    val sy = h / 1200f
    val dx = gazeX * 5.8f * sx
    val dy = gazeY * 2.6f * sy
    val t = blink.coerceIn(0f, 1f)
    val glowPulse = if (photoSensitivity) 0.9f else (0.85f + 0.15f * sin(timeSec * 2.4f))

    val eyeDefs = listOf(
        Triple(373f, 406f, true),
        Triple(524f, 404f, false)
    )
    for ((ex, ey, isLeft) in eyeDefs) {
        val leftX = (ex - 36f) * sx
        val rightX = (ex + 36f) * sx
        val topY = (ey - 17f) * sy
        val botY = (ey + 18f) * sy
        val midY = ey * sy

        val socketPath = (if (isLeft) cache.leftEyeClip else cache.rightEyeClip).apply {
            reset()
            moveTo(leftX, midY)
            cubicTo(leftX + 16f * sx, topY, rightX - 16f * sx, topY, rightX, midY + (if (isLeft) 2f else -2f) * sy)
            cubicTo(rightX - 18f * sx, botY, leftX + 18f * sx, botY, leftX, midY)
            close()
        }

        clipPath(socketPath) {
            if (t < 0.96f) {
                // Dark shadowed sclera + bright crimson iris with vertical reptilian slit pupil
                drawRect(
                    color = Color(0xFF1A0710),
                    topLeft = Offset(leftX - 4f, topY - 4f),
                    size = Size(80f * sx, 44f * sy)
                )
                val ix = ex * sx + dx
                val iy = ey * sy + dy
                val irisR = 16.5f * sx
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFF6D90), EvilCrimson, Color(0xFF6B001F)),
                        center = Offset(ix, iy),
                        radius = irisR
                    ),
                    radius = irisR,
                    center = Offset(ix, iy)
                )
                // Slit pupil
                drawOval(
                    color = Color(0xFF0A0104),
                    topLeft = Offset(ix - 3.2f * sx, iy - 12.5f * sy),
                    size = Size(6.4f * sx, 25f * sy)
                )
                // Crisp specular glint
                drawCircle(
                    color = Color(0xFFFFECEF),
                    radius = 3.2f * sx,
                    center = Offset(ix - 5.5f * sx, iy - 5.5f * sy),
                    alpha = glowPulse
                )
            }

            // Smooth dark-charcoal upper eyelid descending during blink
            if (t > 0.02f) {
                val lidBottomY = lerpFloat(ey - 16f, ey + 15f, t) * sy
                val lidPath = cache.lidPath.apply {
                    reset()
                    moveTo(leftX - 4f, topY - 6f)
                    lineTo(rightX + 4f, topY - 6f)
                    lineTo(rightX + 4f, lidBottomY)
                    quadraticTo(ex * sx, lidBottomY + 4f * sy, leftX - 4f, lidBottomY)
                    close()
                }
                drawPath(
                    path = lidPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(EvilLidTop, EvilLidBot),
                        startY = topY - 6f,
                        endY = lidBottomY + 4f * sy
                    )
                )
                drawLine(
                    color = EvilInk,
                    start = Offset(leftX, lidBottomY),
                    end = Offset(rightX, lidBottomY),
                    strokeWidth = (4.8f * sx).coerceAtLeast(1.8f),
                    cap = StrokeCap.Round
                )
            }
        }
        // Subtle outer crimson glow
        if (t < 0.7f && !photoSensitivity) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(EvilCrimson.copy(alpha = 0.24f * glowPulse * (1f - t)), Color.Transparent),
                    center = Offset(ex * sx, ey * sy),
                    radius = 38f * sx
                ),
                radius = 38f * sx,
                center = Offset(ex * sx, ey * sy),
                blendMode = BlendMode.Plus
            )
        }
    }
}

private fun DrawScope.drawEvilTalkingMouth(
    w: Float,
    h: Float,
    open: Float,
    cache: ShopkeeperPathCache
) {
    val clamped = open.coerceIn(0f, 1f)
    if (clamped <= 0.03f) return
    val sx = w / 896f
    val sy = h / 1200f
    val centerX = 448f * sx
    val topY = 500f * sy
    val leftX = (392f + (1f - clamped) * 6f) * sx
    val rightX = (506f - (1f - clamped) * 6f) * sx
    val leftCornerY = 510f * sy
    val rightCornerY = 502f * sy // signature wicked asymmetric smirk
    val jawDrop = (clamped * 28f) * sy
    val lowerY = 512f * sy + jawDrop

    // Subtle dark-charcoal chin mask
    val maskPath = cache.maskPath.apply {
        reset()
        moveTo(leftX - 12f * sx, leftCornerY - 4f * sy)
        quadraticTo(centerX, topY - 8f * sy, rightX + 12f * sx, rightCornerY - 4f * sy)
        cubicTo(rightX + 12f * sx, lowerY + 12f * sy, leftX - 12f * sx, lowerY + 12f * sy, leftX - 12f * sx, leftCornerY - 4f * sy)
        close()
    }
    drawPath(
        path = maskPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF28222B), EvilChin, Color(0xFF231820)),
            startY = topY - 8f * sy,
            endY = lowerY + 12f * sy
        )
    )

    val cavity = cache.cavity.apply {
        reset()
        moveTo(leftX, leftCornerY)
        quadraticTo(centerX, topY + 10f * sy, rightX, rightCornerY)
        cubicTo(
            rightX - 10f * sx, lowerY,
            centerX + 24f * sx, lowerY + 5f * sy,
            centerX, lowerY + 5f * sy
        )
        cubicTo(
            centerX - 24f * sx, lowerY + 5f * sy,
            leftX + 10f * sx, lowerY,
            leftX, leftCornerY
        )
        close()
    }
    drawPath(
        path = cavity,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF100208), Color(0xFF3E081B)),
            startY = topY,
            endY = lowerY + 5f * sy
        )
    )

    clipPath(cavity) {
        // Sharp glowing white smirk teeth / twin fangs
        val fangLen = (8.5f + clamped * 4.5f) * sy
        val leftFang = cache.leftFang.apply {
            reset()
            moveTo(410f * sx, 507f * sy)
            lineTo(416f * sx, 507f * sy + fangLen)
            lineTo(422f * sx, 509f * sy)
            close()
        }
        drawPath(leftFang, Color(0xFFFFEDF2))

        val rightFang = cache.rightFang.apply {
            reset()
            moveTo(476f * sx, 506f * sy)
            lineTo(482f * sx, 506f * sy + fangLen)
            lineTo(488f * sx, 504f * sy)
            close()
        }
        drawPath(rightFang, Color(0xFFFFEDF2))

        if (clamped > 0.25f) {
            val tonguePath = cache.tonguePath.apply {
                reset()
                moveTo(422f * sx, lowerY + 8f * sy)
                quadraticTo(centerX, lowerY - clamped * 12f * sy + 3f * sy, 474f * sx, lowerY + 8f * sy)
                close()
            }
            drawPath(tonguePath, Color(0xFFB31E49))
        }
    }

    val upperLip = cache.upperLip.apply {
        reset()
        moveTo(leftX, leftCornerY)
        quadraticTo(centerX, topY + 10f * sy, rightX, rightCornerY)
    }
    drawPath(upperLip, EvilInk, style = Stroke(width = (4.2f * sx).coerceAtLeast(1.5f), cap = StrokeCap.Round))

    val lowerLip = cache.lowerLip.apply {
        reset()
        moveTo(leftX, leftCornerY)
        cubicTo(
            leftX + 10f * sx, lowerY,
            centerX - 24f * sx, lowerY + 5f * sy,
            centerX, lowerY + 5f * sy
        )
        cubicTo(
            centerX + 24f * sx, lowerY + 5f * sy,
            rightX - 10f * sx, lowerY,
            rightX, rightCornerY
        )
    }
    drawPath(lowerLip, EvilInk, style = Stroke(width = (3.4f * sx).coerceAtLeast(1.3f), cap = StrokeCap.Round))
}

private fun DrawScope.drawEvilBrows(
    w: Float,
    h: Float,
    angryAmount: Float,
    speakPulse: Float,
    cache: ShopkeeperPathCache
) {
    val sx = w / 896f
    val sy = h / 1200f
    val browW = (4.8f * sx).coerceAtLeast(1.8f)
    val dip = angryAmount * 11f * sy
    val lift = -speakPulse * 3.5f * sy

    val leftBrow = cache.eyebrowPath.apply {
        reset()
        moveTo(332f * sx, 368f * sy + lift - angryAmount * 4f * sy)
        quadraticTo(372f * sx, 362f * sy + lift, 412f * sx, 372f * sy + lift + dip)
    }
    drawPath(leftBrow, Color(0xFF0A030B), style = Stroke(width = browW, cap = StrokeCap.Round, join = StrokeJoin.Round))

    val rightBrow = cache.eyebrowPath.apply {
        reset()
        moveTo(564f * sx, 366f * sy + lift - angryAmount * 5f * sy)
        quadraticTo(524f * sx, 360f * sy + lift, 484f * sx, 372f * sy + lift + dip)
    }
    drawPath(rightBrow, Color(0xFF0A030B), style = Stroke(width = browW, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawEvilGlassesGlint(
    w: Float,
    h: Float,
    sweep: Float,
    cache: ShopkeeperPathCache
) {
    if (sweep <= 0f || sweep >= 1f) return
    val sx = w / 896f
    val sy = h / 1200f
    val alpha = (sin(sweep * PI.toFloat()) * 0.28f).coerceIn(0f, 0.28f)
    val offset = (sweep - 0.5f) * 160f * sx
    val bandW = 20f * sx

    val centers = listOf(373f * sx to 406f * sy, 524f * sx to 404f * sy)
    for ((idx, pair) in centers.withIndex()) {
        val (cx, cy) = pair
        val clip = (if (idx == 0) cache.leftLensClip else cache.rightLensClip).apply {
            reset()
            addOval(Rect(cx - 56f * sx, cy - 42f * sy, cx + 56f * sx, cy + 42f * sy))
        }
        clipPath(clip) {
            val sheen = cache.glintPath.apply {
                reset()
                moveTo(cx + offset - bandW, cy - 52f * sy)
                lineTo(cx + offset, cy - 52f * sy)
                lineTo(cx + offset - 32f * sx, cy + 52f * sy)
                lineTo(cx + offset - bandW - 32f * sx, cy + 52f * sy)
                close()
            }
            drawPath(sheen, EvilCyan.copy(alpha = alpha), blendMode = BlendMode.Plus)
        }
    }
}
