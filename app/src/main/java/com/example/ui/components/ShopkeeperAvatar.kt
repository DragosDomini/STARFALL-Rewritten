package com.example.ui.components

import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CosmicBorderPrimary
import com.example.ui.theme.ShopDemonBorder
import kotlinx.coroutines.launch

@Composable
fun ShopkeeperAvatar(
    isDemon: Boolean,
    showDemonArt: Boolean,
    isTalking: Boolean,
    photoSensitivity: Boolean,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
    heightDp: Int = 290
) {
    val coroutineScope = rememberCoroutineScope()
    val clickScale = remember { Animatable(1f) }

    val infiniteTransition = rememberInfiniteTransition(label = "shopkeeper_talk_engine")

    // Realistic blinking animation (occasional blink every ~3.5 seconds, lasting 180ms)
    val blinkAnim by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "blink"
    )

    // Natural talking mouth movements ONLY when isTalking is true
    val mouthAnim by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(120, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mouth_talking"
    )

    // Voice Equalizer bar heights (only active when talking)
    val eq1 by infiniteTransition.animateFloat(
        initialValue = 4f,
        targetValue = 16f,
        animationSpec = infiniteRepeatable(tween(110, easing = LinearEasing), RepeatMode.Reverse),
        label = "eq1"
    )
    val eq2 by infiniteTransition.animateFloat(
        initialValue = 16f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(150, easing = LinearEasing), RepeatMode.Reverse),
        label = "eq2"
    )
    val eq3 by infiniteTransition.animateFloat(
        initialValue = 6f,
        targetValue = 20f,
        animationSpec = infiniteRepeatable(tween(130, easing = LinearEasing), RepeatMode.Reverse),
        label = "eq3"
    )

    // Blink calculation: active when blinkAnim is between 0.88 and 0.94
    val isBlinking = !photoSensitivity && (blinkAnim in 0.88f..0.94f)
    val mouthOpen = if (isTalking && !photoSensitivity) mouthAnim else 0f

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
                color = borderColor.copy(alpha = if (isTalking) 0.95f else 0.7f),
                shape = RoundedCornerShape(22.dp)
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = borderColor),
                onClick = {
                    coroutineScope.launch {
                        clickScale.snapTo(0.93f)
                        clickScale.animateTo(1f, tween(180, easing = FastOutSlowInEasing))
                    }
                    onTap()
                }
            )
            .scale(clickScale.value),
        contentAlignment = Alignment.Center
    ) {
        // Container with fixed 896:1200 aspect ratio matching artwork perfectly (NO BOUNCING)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(896f / 1200f)
        ) {
            // 1. Base Shopkeeper Artwork
            Image(
                painter = painterResource(
                    id = if (showDemonArt) R.drawable.img_shopkeeper_demon else R.drawable.img_shopkeeper_normal
                ),
                contentDescription = stringResource(R.string.shopkeeper_desc),
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize()
            )

            // 2. Realistic Blinking & Synced Talking Mouth Overlay Canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                if (!showDemonArt) {
                    // ==========================================
                    // NORMAL SHOPKEEPER (Clean, Natural Overlay)
                    // ==========================================

                    // Only redraw/animate mouth if actively speaking
                    if (mouthOpen > 0.05f) {
                        // The character's smile line center is around x = 50% width, y = 41.5% height
                        val cx = w * 0.50f
                        val cy = h * 0.412f
                        val mouthW = w * 0.12f
                        val mouthH = h * 0.035f * mouthOpen

                        // Subtle dark interior ellipse for natural talking mouth
                        drawOval(
                            color = Color(0xFF1E0A1B),
                            topLeft = Offset(cx - mouthW * 0.5f, cy - mouthH * 0.4f),
                            size = Size(mouthW, mouthH * 1.8f)
                        )

                        // Cute pink tongue visible when talking open
                        if (mouthOpen > 0.35f) {
                            drawOval(
                                color = Color(0xFFD65C7F),
                                topLeft = Offset(cx - mouthW * 0.28f, cy + mouthH * 0.1f),
                                size = Size(mouthW * 0.56f, mouthH * 0.9f)
                            )
                        }

                        // Soft upper lip curve & dark outline
                        drawArc(
                            color = Color(0xFF28183B),
                            startAngle = 0f,
                            sweepAngle = 180f,
                            useCenter = false,
                            topLeft = Offset(cx - mouthW * 0.52f, cy - mouthH * 0.5f),
                            size = Size(mouthW * 1.04f, mouthH * 1.2f),
                            style = Stroke(width = 2.5f, cap = StrokeCap.Round)
                        )
                    }

                    // Natural Blinking Overlay (draws skin-colored eyelid over eyes using drawRoundRect)
                    if (isBlinking) {
                        val lidColor = Color(0xFF4A3275) // Matching fur/skin tone
                        // Left eye lid
                        drawRoundRect(
                            color = lidColor,
                            topLeft = Offset(w * 0.36f, h * 0.315f),
                            size = Size(w * 0.11f, h * 0.045f),
                            cornerRadius = CornerRadius(8f, 8f)
                        )
                        // Right eye lid
                        drawRoundRect(
                            color = lidColor,
                            topLeft = Offset(w * 0.53f, h * 0.315f),
                            size = Size(w * 0.11f, h * 0.045f),
                            cornerRadius = CornerRadius(8f, 8f)
                        )
                    }
                } else {
                    // ==========================================
                    // DEMON SHOPKEEPER (Fiery Maw & Fangs)
                    // ==========================================
                    if (mouthOpen > 0.05f) {
                        val cx = w * 0.452f
                        val cy = h * 0.405f
                        val mouthW = w * 0.16f
                        val mouthH = h * 0.05f * mouthOpen

                        // Gaping demonic maw
                        drawOval(
                            color = Color(0xFF0D0205),
                            topLeft = Offset(cx - mouthW * 0.5f, cy - mouthH * 0.5f),
                            size = Size(mouthW, mouthH * 2.2f)
                        )

                        // Inner fire glow
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFFF3B19), Color(0xFF8A0A18), Color.Transparent),
                                center = Offset(cx, cy + mouthH * 0.5f),
                                radius = mouthH * 1.5f
                            ),
                            radius = mouthH * 1.5f,
                            center = Offset(cx, cy + mouthH * 0.5f)
                        )
                    }

                    // Demon blink
                    if (isBlinking) {
                        val demonLid = Color(0xFF421C35)
                        drawRoundRect(
                            color = demonLid,
                            topLeft = Offset(w * 0.33f, h * 0.285f),
                            size = Size(w * 0.12f, h * 0.04f),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                        drawRoundRect(
                            color = demonLid,
                            topLeft = Offset(w * 0.47f, h * 0.285f),
                            size = Size(w * 0.12f, h * 0.04f),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                    }
                }
            }
        }

        // Voice Equalizer / Speaking Indicator Badge when talking
        if (isTalking) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xD90D061A))
                    .border(1.2.dp, borderColor.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Canvas(modifier = Modifier.size(24.dp, 16.dp)) {
                    val barWidth = 3.5.dp.toPx()
                    val barSpacing = 2.5.dp.toPx()
                    val barColor = if (showDemonArt) Color(0xFFFF3060) else CosmicBorderPrimary
                    val heights = listOf(eq1, eq2, eq3)

                        heights.forEachIndexed { idx, hDp ->
                        val hPx = hDp.dp.toPx().coerceIn(3f, size.height)
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(idx * (barWidth + barSpacing), size.height - hPx),
                            size = Size(barWidth, hPx),
                            cornerRadius = CornerRadius(2f, 2f)
                        )
                    }
                }
            }
        }
    }
}
