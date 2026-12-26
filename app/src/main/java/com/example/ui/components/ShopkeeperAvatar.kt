package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CosmicBorderPrimary
import com.example.ui.theme.ShopDemonBorder
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

private class ShopkeeperPathCache {
    val leftEyeClip = Path()
    val rightEyeClip = Path()
    val lashPath = Path()
    val maskPath = Path()
    val cavity = Path()
    val tonguePath = Path()
    val tongueHighlight = Path()
    val leftFang = Path()
    val rightFang = Path()
    val upperLip = Path()
    val lowerLip = Path()
    val chinShadow = Path()
    val mawPath = Path()
    val jawClip = Path()
}

/**
 * Interactive shopkeeper portrait with:
 * - Zero bouncing/shaking when speaking
 * - Realistic smooth blinking (randomized intervals, occasional double-blink)
 * - Audio-synced talking mouth strictly driven by real-time RMS voice amplitude
 *   (only active when quoted speech audio is playing, never during `* narration` lines)
 */
@Composable
fun ShopkeeperAvatar(
    isDemon: Boolean,
    showDemonArt: Boolean,
    isSpeaking: Boolean,
    voiceAmplitude: Float,
    photoSensitivity: Boolean,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val clickScale = remember { Animatable(1f) }

    // Only animate mouth when audio is genuinely playing
    val targetOpen = if (isSpeaking && !photoSensitivity) {
        voiceAmplitude.coerceIn(0f, 1f)
    } else {
        0f
    }

    // Natural smooth attack/release kept as State<Float> so mouth animation never recomposes the avatar
    val smoothMouthOpenState: State<Float> = animateFloatAsState(
        targetValue = targetOpen,
        animationSpec = tween(
            durationMillis = if (targetOpen > 0.05f) 45 else 75,
            easing = LinearEasing
        ),
        label = "mouth_open_synced"
    )

    val pathCache = remember { ShopkeeperPathCache() }

    // Realistic randomized blinking loop (0f = open, 1f = fully closed)
    val blinkProgress = remember { Animatable(0f) }
    LaunchedEffect(photoSensitivity, showDemonArt) {
        blinkProgress.snapTo(0f)
        if (photoSensitivity) return@LaunchedEffect
        val rng = Random(System.currentTimeMillis())
        while (true) {
            delay(rng.nextLong(2600L, 5200L))
            blinkProgress.animateTo(1f, tween(70, easing = FastOutSlowInEasing))
            delay(35L)
            blinkProgress.animateTo(0f, tween(95, easing = FastOutSlowInEasing))
            if (rng.nextInt(5) == 0) {
                delay(140L)
                blinkProgress.animateTo(1f, tween(65, easing = FastOutSlowInEasing))
                delay(25L)
                blinkProgress.animateTo(0f, tween(85, easing = FastOutSlowInEasing))
            }
        }
    }

    val resources = LocalContext.current.resources
    val demonBitmap = remember(showDemonArt, resources) {
        if (showDemonArt) {
            ImageBitmap.imageResource(resources, R.drawable.img_shopkeeper_demon)
        } else {
            null
        }
    }

    val borderColor = if (showDemonArt) ShopDemonBorder else CosmicBorderPrimary
    val shadowColor = if (showDemonArt) Color(0xFFC838FF) else Color(0xFF6E40EC)

    Box(
        modifier = modifier
            .testTag("shopkeeper_button")
            .shadow(
                elevation = if (photoSensitivity) 4.dp else 16.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = Color.Black,
                spotColor = shadowColor
            )
            .clip(RoundedCornerShape(22.dp))
            .border(
                width = 1.5.dp,
                color = borderColor.copy(alpha = if (isSpeaking) 0.95f else 0.7f),
                shape = RoundedCornerShape(22.dp)
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = borderColor),
                onClick = {
                    coroutineScope.launch {
                        clickScale.snapTo(0.96f)
                        clickScale.animateTo(1f, tween(140, easing = FastOutSlowInEasing))
                    }
                    onTap()
                }
            )
            .graphicsLayer {
                val s = clickScale.value
                scaleX = s
                scaleY = s
            },
        contentAlignment = Alignment.Center
    ) {
        // Fixed 896:1200 portrait aspect ratio so facial overlays align pixel-for-pixel (NO BOUNCING)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(896f / 1200f)
        ) {
            Image(
                painter = painterResource(
                    id = if (showDemonArt) R.drawable.img_shopkeeper_demon else R.drawable.img_shopkeeper_normal
                ),
                contentDescription = stringResource(R.string.shopkeeper_desc),
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize()
            )

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer()
            ) {
                val w = size.width
                val h = size.height
                val blink = blinkProgress.value
                val smoothMouthOpen = smoothMouthOpenState.value

                if (!showDemonArt) {
                    if (smoothMouthOpen > 0.04f) {
                        drawNormalTalkingMouth(w, h, smoothMouthOpen, pathCache)
                    }
                    if (blink > 0.02f) {
                        drawNormalBlink(w, h, blink, pathCache)
                    }
                } else {
                    if (smoothMouthOpen > 0.04f && demonBitmap != null) {
                        drawDemonTalkingJaw(w, h, smoothMouthOpen, demonBitmap, pathCache)
                    }
                    if (blink > 0.02f) {
                        drawDemonBlink(w, h, blink, pathCache)
                    }
                }
            }
        }

        // Audio-reactive equalizer badge (only visible while spoken voice audio is playing)
        if (isSpeaking && !photoSensitivity) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xD90D061A))
                    .border(1.2.dp, borderColor.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Canvas(modifier = Modifier.size(22.dp, 14.dp)) {
                    val barWidth = 3.5.dp.toPx()
                    val barSpacing = 2.5.dp.toPx()
                    val barColor = if (showDemonArt) Color(0xFFFF3060) else CosmicBorderPrimary
                    val amp = smoothMouthOpenState.value.coerceIn(0f, 1f)
                    val corner = CornerRadius(2f, 2f)
                    val h0 = (size.height * (0.22f + amp * 0.58f)).coerceIn(2.5.dp.toPx(), size.height)
                    val h1 = (size.height * (0.28f + amp * 0.72f)).coerceIn(2.5.dp.toPx(), size.height)
                    val h2 = (size.height * (0.20f + amp * 0.50f)).coerceIn(2.5.dp.toPx(), size.height)
                    drawRoundRect(barColor, Offset(0f, size.height - h0), Size(barWidth, h0), corner)
                    drawRoundRect(barColor, Offset(barWidth + barSpacing, size.height - h1), Size(barWidth, h1), corner)
                    drawRoundRect(barColor, Offset((barWidth + barSpacing) * 2f, size.height - h2), Size(barWidth, h2), corner)
                }
            }
        }
    }
}

/**
 * Draws the normal shopkeeper's blinking eyelids clipped snugly inside his round glasses
 * so the dark glasses rims remain sharp and untouched.
 * Coordinates mapped directly from the 896x1200 illustration.
 */
private fun DrawScope.drawNormalBlink(
    w: Float,
    h: Float,
    blink: Float,
    cache: ShopkeeperPathCache
) {
    val sx = w / 896f
    val sy = h / 1200f
    val ink = Color(0xFF0E0923)
    val strokeW = (5.0f * sx).coerceAtLeast(1.8f)

    // Left eye (viewer's left) — clipped to the exact almond eye opening inside the lens
    val leftEyeClip = cache.leftEyeClip.apply {
        reset()
        moveTo(318f * sx, 396f * sy)
        cubicTo(326f * sx, 360f * sy, 396f * sx, 358f * sy, 409f * sx, 402f * sy)
        cubicTo(380f * sx, 428f * sy, 338f * sx, 426f * sy, 318f * sx, 396f * sy)
        close()
    }
    clipPath(leftEyeClip) {
        val topY = 356f * sy
        val fullH = 74f * sy
        val lidBottomY = topY + fullH * blink
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF7D74B7), Color(0xFF716AB6)),
                startY = topY,
                endY = lidBottomY
            ),
            topLeft = Offset(312f * sx, topY),
            size = Size(104f * sx, (lidBottomY - topY).coerceAtLeast(1f))
        )
        val lashY = if (blink > 0.72f) {
            (395f + (blink - 0.72f) * 20f) * sy
        } else {
            lidBottomY
        }
        val lashPath = cache.lashPath.apply {
            reset()
            moveTo(320f * sx, (lashY - 6f * sy))
            quadraticTo(364f * sx, lashY + (12f * blink) * sy, 408f * sx, lashY - 3f * sy)
        }
        drawPath(
            path = lashPath,
            color = ink,
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )
    }

    // Right eye (viewer's right) — clipped inside the lens
    val rightEyeClip = cache.rightEyeClip.apply {
        reset()
        moveTo(486f * sx, 402f * sy)
        cubicTo(499f * sx, 358f * sy, 569f * sx, 360f * sy, 577f * sx, 396f * sy)
        cubicTo(557f * sx, 426f * sy, 515f * sx, 428f * sy, 486f * sx, 402f * sy)
        close()
    }
    clipPath(rightEyeClip) {
        val topY = 356f * sy
        val fullH = 74f * sy
        val lidBottomY = topY + fullH * blink
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF7D74B7), Color(0xFF716AB6)),
                startY = topY,
                endY = lidBottomY
            ),
            topLeft = Offset(480f * sx, topY),
            size = Size(104f * sx, (lidBottomY - topY).coerceAtLeast(1f))
        )
        val lashY = if (blink > 0.72f) {
            (395f + (blink - 0.72f) * 20f) * sy
        } else {
            lidBottomY
        }
        val lashPath = cache.lashPath.apply {
            reset()
            moveTo(487f * sx, lashY - 3f * sy)
            quadraticTo(531f * sx, lashY + (12f * blink) * sy, 575f * sx, lashY - 6f * sy)
        }
        drawPath(
            path = lashPath,
            color = ink,
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )
    }
}

/**
 * Draws a clean, comic-ink cat/fox talking mouth precisely aligned to the normal shopkeeper's
 * resting smile curve (corners at x=370 & 526, y=485; center dip at x=448, y=501).
 */
private fun DrawScope.drawNormalTalkingMouth(
    w: Float,
    h: Float,
    open: Float,
    cache: ShopkeeperPathCache
) {
    val sx = w / 896f
    val sy = h / 1200f
    val ink = Color(0xFF0E0923)
    val inkWidth = (4.0f * sx).coerceAtLeast(1.5f)
    val clamped = open.coerceIn(0f, 1f)

    // Seamless muzzle cover matching the artist's sampled fur gradient (#9D7DD2 -> #9D7ED3)
    val maskBottomY = (534f + clamped * 6f) * sy
    val maskPath = cache.maskPath.apply {
        reset()
        moveTo(362f * sx, 482f * sy)
        cubicTo(400f * sx, 474f * sy, 496f * sx, 474f * sy, 534f * sx, 482f * sy)
        cubicTo(528f * sx, maskBottomY, 492f * sx, maskBottomY + 4f * sy, 448f * sx, maskBottomY + 4f * sy)
        cubicTo(404f * sx, maskBottomY + 4f * sy, 368f * sx, maskBottomY, 362f * sx, 482f * sy)
        close()
    }
    drawPath(
        path = maskPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF9D7DCE), Color(0xFF9D7ED3)),
            startY = 478f * sy,
            endY = maskBottomY
        )
    )

    // Slight natural corner pull & smooth jaw drop proportional to real audio amplitude
    val leftX = (372f + (1f - clamped) * 4f) * sx
    val rightX = (524f - (1f - clamped) * 4f) * sx
    val cornerY = 485f * sy
    val centerX = 448f * sx
    val apexY = 501f * sy
    val jawDropPx = (clamped * 36f) * sy
    val lowerY = apexY + jawDropPx

    // Open mouth interior shape (follows the exact cat `w` upper lip!)
    val cavity = cache.cavity.apply {
        reset()
        moveTo(leftX, cornerY)
        quadraticTo(408f * sx, 509f * sy, centerX, apexY)
        quadraticTo(488f * sx, 509f * sy, rightX, cornerY)
        cubicTo(
            (rightX - 10f * sx), lowerY + 2f * sy,
            (centerX + 34f * sx), lowerY + 5f * sy,
            centerX, lowerY + 5f * sy
        )
        cubicTo(
            (centerX - 34f * sx), lowerY + 5f * sy,
            (leftX + 10f * sx), lowerY + 2f * sy,
            leftX, cornerY
        )
        close()
    }

    drawPath(
        path = cavity,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF200A28), Color(0xFF3E163B)),
            startY = cornerY,
            endY = lowerY + 5f * sy
        )
    )

    // Clip tongue & fangs cleanly inside the mouth cavity so nothing leaks outside!
    clipPath(cavity) {
        if (clamped > 0.18f) {
            val tongueRise = (clamped * 16f) * sy
            val tongueTop = lowerY - tongueRise + 4f * sy
            val tonguePath = cache.tonguePath.apply {
                reset()
                moveTo(414f * sx, lowerY + 12f * sy)
                quadraticTo(448f * sx, tongueTop, 482f * sx, lowerY + 12f * sy)
                close()
            }
            drawPath(path = tonguePath, color = Color(0xFFD96488))
            val tongueHighlight = cache.tongueHighlight.apply {
                reset()
                moveTo(426f * sx, lowerY + 8f * sy)
                quadraticTo(448f * sx, tongueTop + 3.5f * sy, 470f * sx, lowerY + 8f * sy)
            }
            drawPath(
                path = tongueHighlight,
                color = Color(0xFFEE8EAA).copy(alpha = 0.55f),
                style = Stroke(width = (3.0f * sx).coerceAtLeast(1f), cap = StrokeCap.Round)
            )
        }

        // Cute small upper cat fangs tucked neatly along the upper lip
        if (clamped > 0.30f) {
            val fangLen = (clamped * 9.5f).coerceAtMost(8.5f) * sy
            val leftFang = cache.leftFang.apply {
                reset()
                moveTo(400f * sx, 500f * sy)
                lineTo(405f * sx, 500f * sy + fangLen)
                lineTo(410f * sx, 501f * sy)
                close()
            }
            drawPath(leftFang, Color(0xFFF7F4FF))
            drawPath(leftFang, ink, style = Stroke(width = (1.3f * sx).coerceAtLeast(0.8f)))

            val rightFang = cache.rightFang.apply {
                reset()
                moveTo(486f * sx, 501f * sy)
                lineTo(491f * sx, 500f * sy + fangLen)
                lineTo(496f * sx, 500f * sy)
                close()
            }
            drawPath(rightFang, Color(0xFFF7F4FF))
            drawPath(rightFang, ink, style = Stroke(width = (1.3f * sx).coerceAtLeast(0.8f)))
        }
    }

    // Crisp outer comic ink border (drawn WITHOUT auto-closing so zero stray horizontal bar!)
    val upperLip = cache.upperLip.apply {
        reset()
        moveTo(370f * sx, 485f * sy)
        quadraticTo(408f * sx, 509f * sy, centerX, apexY)
        quadraticTo(488f * sx, 509f * sy, 526f * sx, 485f * sy)
    }
    drawPath(
        path = upperLip,
        color = ink,
        style = Stroke(width = inkWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    val lowerLip = cache.lowerLip.apply {
        reset()
        moveTo(leftX + 1.5f * sx, cornerY + 2f * sy)
        cubicTo(
            leftX + 12f * sx, lowerY + 2f * sy,
            centerX - 34f * sx, lowerY + 5f * sy,
            centerX, lowerY + 5f * sy
        )
        cubicTo(
            centerX + 34f * sx, lowerY + 5f * sy,
            rightX - 12f * sx, lowerY + 2f * sy,
            rightX - 1.5f * sx, cornerY + 2f * sy
        )
    }
    drawPath(
        path = lowerLip,
        color = ink,
        style = Stroke(width = (inkWidth * 0.88f).coerceAtLeast(1.3f), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    // Restore crisp philtrum line from nose down to the upper lip center apex
    drawLine(
        color = ink,
        start = Offset(centerX, 479f * sy),
        end = Offset(centerX, apexY),
        strokeWidth = (1.4f * sx).coerceAtLeast(0.8f)
    )

    // Subtle under-lip shadow arc that shifts naturally with the jaw
    val chinShadow = cache.chinShadow.apply {
        reset()
        moveTo(432f * sx, lowerY + 12f * sy)
        quadraticTo(centerX, lowerY + 15.5f * sy, 464f * sx, lowerY + 12f * sy)
    }
    drawPath(
        path = chinShadow,
        color = Color(0xFF7254AD).copy(alpha = 0.72f),
        style = Stroke(width = (2.0f * sx).coerceAtLeast(1f), cap = StrokeCap.Round)
    )
}

/**
 * Animates the demon shopkeeper using his actual illustrated lower jaw sliced from the portrait,
 * hinged downward along his fierce angled jawline to reveal a dark crimson-violet maw cavity.
 */
private fun DrawScope.drawDemonTalkingJaw(
    w: Float,
    h: Float,
    open: Float,
    bitmap: ImageBitmap,
    cache: ShopkeeperPathCache
) {
    val sx = w / 896f
    val sy = h / 1200f
    val clamped = open.coerceIn(0f, 1f)
    val dropPx = (clamped * 20f) * sy

    // Deep dark cosmic-crimson maw revealed behind the shifted lower jaw
    val mawPath = cache.mawPath.apply {
        reset()
        moveTo(346f * sx, 474f * sy)
        quadraticTo(410f * sx, 480f * sy, 478f * sx, 452f * sy)
        lineTo(482f * sx, 458f * sy + dropPx)
        quadraticTo(416f * sx, 496f * sy + dropPx, 344f * sx, 492f * sy + dropPx)
        close()
    }
    drawPath(
        path = mawPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF0E020A), Color(0xFF3A0A22)),
            startY = 468f * sy,
            endY = 496f * sy + dropPx
        )
    )

    // Clip his actual illustrated lower jaw, teeth, and chin beard and shift it smoothly downward
    val jawClip = cache.jawClip.apply {
        reset()
        moveTo(334f * sx, 484f * sy)
        quadraticTo(372f * sx, 486f * sy, 412f * sx, 486f * sy)
        quadraticTo(452f * sx, 478f * sy, 486f * sx, 444f * sy)
        lineTo(494f * sx, 514f * sy)
        quadraticTo(452f * sx, 548f * sy, 404f * sx, 558f * sy)
        quadraticTo(360f * sx, 554f * sy, 338f * sx, 522f * sy)
        close()
    }
    withTransform({
        translate(left = -clamped * 1.5f * sx, top = dropPx)
    }) {
        clipPath(jawClip) {
            drawImage(
                image = bitmap,
                dstSize = IntSize(w.roundToInt(), h.roundToInt())
            )
        }
    }
}

/**
 * Draws slanted eyelids closing smoothly down over the demon shopkeeper's glowing amber eyes.
 */
private fun DrawScope.drawDemonBlink(
    w: Float,
    h: Float,
    blink: Float,
    cache: ShopkeeperPathCache
) {
    val sx = w / 896f
    val sy = h / 1200f
    val ink = Color(0xFF1A0716)
    val strokeW = (4.2f * sx).coerceAtLeast(1.6f)

    // Left eye (viewer's left)
    val leftEye = cache.leftEyeClip.apply {
        reset()
        moveTo(324f * sx, 362f * sy)
        quadraticTo(352f * sx, 350f * sy, 373f * sx, 374f * sy)
        quadraticTo(348f * sx, 392f * sy, 324f * sx, 362f * sy)
        close()
    }
    clipPath(leftEye) {
        val topY = 348f * sy
        val lidH = 44f * sy * blink
        drawRect(
            color = Color(0xFF62254B),
            topLeft = Offset(320f * sx, topY),
            size = Size(58f * sx, lidH.coerceAtLeast(1f))
        )
        drawLine(
            color = ink,
            start = Offset(323f * sx, topY + lidH),
            end = Offset(374f * sx, topY + lidH + 3f * sy),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
    }

    // Right eye (viewer's right)
    val rightEye = cache.rightEyeClip.apply {
        reset()
        moveTo(436f * sx, 366f * sy)
        quadraticTo(462f * sx, 342f * sy, 491f * sx, 350f * sy)
        quadraticTo(468f * sx, 382f * sy, 436f * sx, 366f * sy)
        close()
    }
    clipPath(rightEye) {
        val topY = 338f * sy
        val lidH = 46f * sy * blink
        drawRect(
            color = Color(0xFF471A3C),
            topLeft = Offset(432f * sx, topY),
            size = Size(64f * sx, lidH.coerceAtLeast(1f))
        )
        drawLine(
            color = ink,
            start = Offset(435f * sx, topY + lidH + 3f * sy),
            end = Offset(492f * sx, topY + lidH - 2f * sy),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
    }
}
