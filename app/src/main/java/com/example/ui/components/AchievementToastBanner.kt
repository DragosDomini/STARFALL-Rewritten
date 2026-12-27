package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AchievementDef
import com.example.ui.theme.CosmicMuted
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StardustGold

private val SecretCyan = Color(0xFF00F0FF)
private val SecretCrimson = Color(0xFFFF2B60)

/**
 * Xbox / PlayStation-inspired floating pill popup toast displayed whenever an achievement unlocks.
 */
@Composable
fun AchievementToastBanner(
    achievement: AchievementDef?,
    photoSensitivity: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visible = achievement != null
    val pulse = if (photoSensitivity || !visible) {
        1f
    } else {
        val transition = rememberInfiniteTransition(label = "achievement_halo")
        transition.animateFloat(
            initialValue = 0.92f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 720, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "halo_scale"
        ).value
    }

    AnimatedVisibility(
        visible = visible,
        enter = if (photoSensitivity) {
            fadeIn(tween(220))
        } else {
            slideInVertically(
                initialOffsetY = { -it - 48 },
                animationSpec = tween(360, easing = FastOutSlowInEasing)
            ) + fadeIn(tween(260)) + scaleIn(
                initialScale = 0.88f,
                animationSpec = tween(340, easing = FastOutSlowInEasing)
            )
        },
        exit = if (photoSensitivity) {
            fadeOut(tween(220))
        } else {
            slideOutVertically(
                targetOffsetY = { -it - 48 },
                animationSpec = tween(300, easing = FastOutSlowInEasing)
            ) + fadeOut(tween(240)) + scaleOut(
                targetScale = 0.92f,
                animationSpec = tween(260)
            )
        },
        modifier = modifier
    ) {
        if (achievement != null) {
            val isSecret = achievement.isSecret
            val accent = if (isSecret) SecretCyan else StardustGold
            val bgBrush = remember(isSecret) {
                if (isSecret) {
                    Brush.horizontalGradient(
                        listOf(Color(0xF511051D), Color(0xF50B1626), Color(0xF521071A))
                    )
                } else {
                    Brush.horizontalGradient(
                        listOf(Color(0xF5120A26), Color(0xF51E1342), Color(0xF5150D2C))
                    )
                }
            }
            val borderBrush = remember(isSecret) {
                if (isSecret) {
                    Brush.horizontalGradient(listOf(SecretCyan, Color.White, SecretCrimson))
                } else {
                    Brush.horizontalGradient(listOf(StardustGold, Color(0xFFFFF3B0), Color(0xFFB58BFF)))
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 410.dp)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("achievement_toast_banner")
                    .shadow(
                        elevation = if (photoSensitivity) 6.dp else 18.dp,
                        shape = RoundedCornerShape(999.dp),
                        spotColor = accent,
                        ambientColor = Color.Black
                    )
                    .clip(RoundedCornerShape(999.dp))
                    .background(bgBrush)
                    .border(1.6.dp, borderBrush, RoundedCornerShape(999.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Console-style circular glowing trophy medallion
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .graphicsLayer {
                            scaleX = pulse
                            scaleY = pulse
                        }
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    accent.copy(alpha = 0.34f),
                                    if (isSecret) Color(0xFF0A1D2B) else Color(0xFF2B1C4C)
                                )
                            )
                        )
                        .border(1.4.dp, accent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isSecret) Icons.Rounded.AutoAwesome else Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = stringResource(
                            if (isSecret) R.string.achievement_toast_secret
                            else R.string.achievement_toast_unlocked
                        ),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        letterSpacing = 1.4.sp,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = achievement.title,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = achievement.description,
                        fontFamily = SpaceGroteskFontFamily,
                        fontSize = 11.sp,
                        color = CosmicMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Subtle rare trophy sparkle pill on right edge
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.16f))
                        .border(1.dp, accent.copy(alpha = 0.55f), CircleShape)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isSecret) "SECRET" else "TROPHY",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        letterSpacing = 0.9.sp,
                        color = accent
                    )
                }
            }
        }
    }
}
