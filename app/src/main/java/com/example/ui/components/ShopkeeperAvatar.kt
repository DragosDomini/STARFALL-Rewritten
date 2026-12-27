package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ShopkeeperAction
import com.example.model.ShopkeeperReaction
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private val SmoothEase = CubicBezierEasing(0.37f, 0f, 0.63f, 1f)

/**
 * Matching illustrated pose frames using strictly the shopkeeper's own two galaxy paws.
 * Frames marked supportsNormalFaceOverlay=true share exact pixel-matched eyes/mouth with NORMAL.
 */
private enum class ShopkeeperPose(
    val drawableRes: Int,
    val supportsNormalFaceOverlay: Boolean
) {
    NORMAL(R.drawable.img_shopkeeper_normal, true),
    IDLE_BORED(R.drawable.img_shopkeeper_idle_bored, false),
    ARMS_FOLDED(R.drawable.img_shopkeeper_arms_folded, false),
    GESTURE(R.drawable.img_shopkeeper_gesture, true),
    PRESENT(R.drawable.img_shopkeeper_present, true),
    SIGH(R.drawable.img_shopkeeper_sigh, false)
}

/**
 * Interactive, calm & smooth shopkeeper portrait framed behind a polished walnut-and-brass
 * cosmic shop counter:
 * - Smoothly crossfades between pixel-matched illustrated pose frames using his own real hands
 * - Zero extra drawn vector arms/hands and zero bouncing or clipping artifacts
 * - Pixel-measured eye & blink masks keeping sclera 100% pure crisp white on compatible frames
 * - Slow serene breathing torso & gentle sway behind the stationary counter rail
 * - Smooth blinking, glasses sheen, warm lantern glow, sigh puff, and sparkle accents
 * - Talking mouth strictly synced to real-time speech audio RMS (never during `* narration`)
 */
@Composable
fun ShopkeeperAvatar(
    isSpeaking: Boolean,
    voiceAmplitude: Float,
    photoSensitivity: Boolean,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
    isPeeved: Boolean = false,
    reactionToken: Int = 0,
    reactionType: ShopkeeperReaction = ShopkeeperReaction.NONE,
    dialogueText: String = "",
    activeAction: ShopkeeperAction = ShopkeeperAction.NONE,
    actionToken: Int = 0
) {
    val targetOpen = if (isSpeaking && !photoSensitivity) {
        voiceAmplitude.coerceIn(0f, 1f)
    } else {
        0f
    }

    val smoothMouthOpenState: State<Float> = animateFloatAsState(
        targetValue = targetOpen,
        animationSpec = tween(
            durationMillis = if (targetOpen > 0.05f) 60 else 95,
            easing = FastOutSlowInEasing
        ),
        label = "mouth_open_synced"
    )

    val pathCache = remember { ShopkeeperPathCache() }
    val ambientMotes = remember { createAmbientMotes() }
    val burstSparks = remember { createBurstSparks() }

    val animTimeSec = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(photoSensitivity) {
        if (photoSensitivity) return@LaunchedEffect
        var startNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (startNanos == 0L) startNanos = now
                animTimeSec.floatValue = (now - startNanos) * 1e-9f
            }
        }
    }

    // Action animation progress driver
    val actionProgress = remember { Animatable(0f) }
    LaunchedEffect(actionToken, activeAction, photoSensitivity) {
        if (photoSensitivity || actionToken == 0 || activeAction == ShopkeeperAction.NONE) {
            actionProgress.snapTo(0f)
            return@LaunchedEffect
        }
        actionProgress.snapTo(0f)
        val duration = when (activeAction) {
            ShopkeeperAction.SLOWLY_LOOKS_UP -> 2400
            ShopkeeperAction.SIGHS -> 2400
            ShopkeeperAction.STRAIGHTENS_STAND -> 2100
            ShopkeeperAction.HANDS_OVER_THEME -> 2300
            ShopkeeperAction.GESTURES_THEME -> 2000
            ShopkeeperAction.CHECKS_PRICE -> 2200
            ShopkeeperAction.LOOKS_AT_STARDUST -> 2000
            ShopkeeperAction.FOLDS_ARMS -> 800
            ShopkeeperAction.SMILES -> 1800
            ShopkeeperAction.WATCHES -> 2200
            ShopkeeperAction.LOOKS_UP -> 1500
            ShopkeeperAction.NONE -> 0
        }
        if (activeAction == ShopkeeperAction.FOLDS_ARMS) {
            actionProgress.animateTo(1f, tween(duration, easing = SmoothEase))
        } else {
            actionProgress.animateTo(1f, tween(duration, easing = LinearEasing))
        }
    }

    // Unhurried smooth blinking loop strictly inside the real eye openings
    val blinkProgress = remember { Animatable(0f) }
    LaunchedEffect(photoSensitivity) {
        blinkProgress.snapTo(0f)
        if (photoSensitivity) return@LaunchedEffect
        val rng = Random(System.currentTimeMillis())
        while (true) {
            delay(rng.nextLong(2800L, 5400L))
            blinkProgress.animateTo(1f, tween(110, easing = SmoothEase))
            delay(45L)
            blinkProgress.animateTo(0f, tween(155, easing = SmoothEase))
            if (rng.nextInt(5) == 0) {
                delay(180L)
                blinkProgress.animateTo(1f, tween(100, easing = SmoothEase))
                delay(35L)
                blinkProgress.animateTo(0f, tween(145, easing = SmoothEase))
            }
        }
    }

    // Smooth eye gaze gliding over pure crisp white sclera
    val gazeX = remember { Animatable(0f) }
    val gazeY = remember { Animatable(0f) }
    LaunchedEffect(photoSensitivity, isSpeaking, activeAction, actionToken) {
        if (photoSensitivity) {
            gazeX.snapTo(0f)
            gazeY.snapTo(0f)
            return@LaunchedEffect
        }

        if (activeAction != ShopkeeperAction.NONE) {
            when (activeAction) {
                ShopkeeperAction.LOOKS_UP -> {
                    gazeX.snapTo(0f)
                    gazeY.snapTo(0.85f)
                    delay(250L)
                    launch { gazeY.animateTo(0f, tween(1100, easing = SmoothEase)) }
                }
                ShopkeeperAction.SLOWLY_LOOKS_UP -> {
                    gazeX.snapTo(0.08f)
                    gazeY.snapTo(0.95f)
                    delay(350L)
                    launch {
                        gazeX.animateTo(0f, tween(1700, easing = SmoothEase))
                        gazeY.animateTo(0f, tween(1700, easing = SmoothEase))
                    }
                }
                ShopkeeperAction.SIGHS -> {
                    launch { gazeX.animateTo(0.68f, tween(500, easing = SmoothEase)) }
                    launch { gazeY.animateTo(0.20f, tween(500, easing = SmoothEase)) }
                    delay(1100L)
                    launch { gazeX.animateTo(0f, tween(700, easing = SmoothEase)) }
                    launch { gazeY.animateTo(0f, tween(700, easing = SmoothEase)) }
                }
                ShopkeeperAction.WATCHES -> {
                    launch { gazeX.animateTo(0f, tween(300, easing = SmoothEase)) }
                    launch { gazeY.animateTo(-0.06f, tween(300, easing = SmoothEase)) }
                }
                ShopkeeperAction.CHECKS_PRICE -> {
                    launch { gazeX.animateTo(0.86f, tween(420, easing = SmoothEase)) }
                    launch { gazeY.animateTo(0.24f, tween(420, easing = SmoothEase)) }
                    delay(1000L)
                    launch { gazeX.animateTo(0f, tween(550, easing = SmoothEase)) }
                    launch { gazeY.animateTo(0f, tween(550, easing = SmoothEase)) }
                }
                ShopkeeperAction.STRAIGHTENS_STAND -> {
                    launch { gazeX.animateTo(0.82f, tween(420, easing = SmoothEase)) }
                    launch { gazeY.animateTo(0.36f, tween(420, easing = SmoothEase)) }
                    delay(1200L)
                    launch { gazeX.animateTo(0f, tween(500, easing = SmoothEase)) }
                    launch { gazeY.animateTo(0f, tween(500, easing = SmoothEase)) }
                }
                ShopkeeperAction.GESTURES_THEME -> {
                    delay(200L)
                    launch { gazeX.animateTo(0.72f, tween(500, easing = SmoothEase)) }
                    launch { gazeY.animateTo(0.18f, tween(500, easing = SmoothEase)) }
                    delay(1100L)
                    launch { gazeX.animateTo(0f, tween(600, easing = SmoothEase)) }
                    launch { gazeY.animateTo(0f, tween(600, easing = SmoothEase)) }
                }
                ShopkeeperAction.LOOKS_AT_STARDUST -> {
                    launch { gazeX.animateTo(-0.62f, tween(480, easing = SmoothEase)) }
                    launch { gazeY.animateTo(0.88f, tween(480, easing = SmoothEase)) }
                }
                ShopkeeperAction.FOLDS_ARMS -> {
                    launch { gazeX.animateTo(0f, tween(400, easing = SmoothEase)) }
                    launch { gazeY.animateTo(0.12f, tween(400, easing = SmoothEase)) }
                }
                ShopkeeperAction.SMILES -> {
                    launch { gazeX.animateTo(0f, tween(350, easing = SmoothEase)) }
                    launch { gazeY.animateTo(-0.02f, tween(350, easing = SmoothEase)) }
                }
                ShopkeeperAction.HANDS_OVER_THEME -> {
                    launch { gazeX.animateTo(0f, tween(400, easing = SmoothEase)) }
                    launch { gazeY.animateTo(0.45f, tween(400, easing = SmoothEase)) }
                    delay(900L)
                    launch { gazeY.animateTo(0f, tween(600, easing = SmoothEase)) }
                }
                ShopkeeperAction.NONE -> Unit
            }
            return@LaunchedEffect
        }

        if (isSpeaking) {
            launch { gazeX.animateTo(0f, tween(340, easing = SmoothEase)) }
            launch { gazeY.animateTo(0f, tween(340, easing = SmoothEase)) }
            return@LaunchedEffect
        }

        val rng = Random(System.currentTimeMillis() xor 0x51A7L)
        while (true) {
            delay(rng.nextLong(2400L, 4800L))
            val pick = rng.nextInt(5)
            val (tx, ty) = when (pick) {
                0 -> 0.85f to 0.12f    // Glance toward the shop stand / wares
                1 -> -0.75f to 0.05f   // Glance toward the shelves
                2 -> 0.12f to 0.65f    // Look calmly at the counter
                3 -> 0.65f to 0.42f    // Check lower-right shelf
                else -> 0f to 0f       // Look warmly back at player
            }
            launch { gazeX.animateTo(tx, tween(420, easing = SmoothEase)) }
            launch { gazeY.animateTo(ty, tween(420, easing = SmoothEase)) }
            delay(rng.nextLong(1400L, 2600L))
            launch { gazeX.animateTo(0f, tween(480, easing = SmoothEase)) }
            launch { gazeY.animateTo(0f, tween(480, easing = SmoothEase)) }
        }
    }

    // Slow dreamy diagonal glasses sheen sweep
    val glassesSweep = remember { Animatable(-0.2f) }
    LaunchedEffect(photoSensitivity) {
        glassesSweep.snapTo(-0.2f)
        if (photoSensitivity) return@LaunchedEffect
        while (true) {
            delay(7600L)
            glassesSweep.snapTo(0f)
            glassesSweep.animateTo(1f, tween(1200, easing = SmoothEase))
            glassesSweep.snapTo(-0.2f)
        }
    }

    // Annoyed emotion: strong brow furrow, tired half-lidded gaze, sigh puff
    val isAnnoyed = isPeeved ||
        reactionType == ShopkeeperReaction.PEEVED ||
        reactionType == ShopkeeperReaction.SHORT ||
        activeAction == ShopkeeperAction.SIGHS ||
        dialogueText.contains("sighs", ignoreCase = true) ||
        dialogueText.contains("again?", ignoreCase = true) ||
        dialogueText.contains("still here", ignoreCase = true) ||
        dialogueText.contains("buy something", ignoreCase = true) ||
        dialogueText.contains("short", ignoreCase = true) ||
        dialogueText.contains("credit", ignoreCase = true)

    val isCurious = activeAction == ShopkeeperAction.WATCHES ||
        activeAction == ShopkeeperAction.CHECKS_PRICE ||
        dialogueText.contains("See anything", ignoreCase = true)

    val isHappy = activeAction == ShopkeeperAction.SMILES ||
        activeAction == ShopkeeperAction.HANDS_OVER_THEME ||
        reactionType == ShopkeeperReaction.PURCHASE ||
        reactionType == ShopkeeperReaction.EQUIP ||
        dialogueText.contains("Welcome", ignoreCase = true) ||
        dialogueText.contains("Pleasure", ignoreCase = true) ||
        dialogueText.contains("Take your time", ignoreCase = true)

    val annoyedProgress = animateFloatAsState(
        targetValue = if (isAnnoyed) 1f else 0f,
        animationSpec = tween(400, easing = SmoothEase),
        label = "annoyed_brows"
    )

    val curiousProgress = animateFloatAsState(
        targetValue = if (isCurious) 1f else 0f,
        animationSpec = tween(380, easing = SmoothEase),
        label = "curious_brows"
    )

    val happyProgress = animateFloatAsState(
        targetValue = if (isHappy) 1f else 0f,
        animationSpec = tween(400, easing = SmoothEase),
        label = "happy_brows"
    )

    // Interaction timer for idle bored pose (crossfades smoothly into img_shopkeeper_idle_bored)
    val lastInteractionTime = remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(reactionToken, isSpeaking, dialogueText, actionToken) {
        lastInteractionTime.longValue = System.currentTimeMillis()
    }

    val isIdleBored = remember { mutableStateOf(false) }
    LaunchedEffect(photoSensitivity, isSpeaking, activeAction) {
        if (photoSensitivity) {
            isIdleBored.value = false
            return@LaunchedEffect
        }
        if (isSpeaking || activeAction != ShopkeeperAction.NONE) {
            isIdleBored.value = false
            return@LaunchedEffect
        }
        while (true) {
            val elapsed = System.currentTimeMillis() - lastInteractionTime.longValue
            isIdleBored.value = elapsed >= 3500L
            delay(300L)
        }
    }

    val idleProgressState = animateFloatAsState(
        targetValue = if (isIdleBored.value) 1f else 0f,
        animationSpec = tween(if (photoSensitivity) 0 else 520, easing = SmoothEase),
        label = "idle_bored_pose"
    )

    // Choose the matching illustrated pose frame (strictly using his real two galaxy paws)
    val targetPose = when {
        activeAction == ShopkeeperAction.FOLDS_ARMS -> ShopkeeperPose.ARMS_FOLDED
        activeAction == ShopkeeperAction.SIGHS -> ShopkeeperPose.SIGH
        activeAction == ShopkeeperAction.GESTURES_THEME ||
            activeAction == ShopkeeperAction.STRAIGHTENS_STAND -> ShopkeeperPose.GESTURE
        activeAction == ShopkeeperAction.HANDS_OVER_THEME -> ShopkeeperPose.PRESENT
        isIdleBored.value && activeAction == ShopkeeperAction.NONE -> ShopkeeperPose.IDLE_BORED
        else -> ShopkeeperPose.NORMAL
    }

    // Opaque base + fading incoming layer guarantees 100% solid coverage (zero crossfade darkening)
    var basePose by remember { mutableStateOf(targetPose) }
    var incomingPose by remember { mutableStateOf(targetPose) }
    val poseTransition = remember { Animatable(1f) }
    LaunchedEffect(targetPose, photoSensitivity) {
        if (targetPose == incomingPose) return@LaunchedEffect
        basePose = if (poseTransition.value >= 0.5f) incomingPose else basePose
        incomingPose = targetPose
        if (photoSensitivity) {
            poseTransition.snapTo(1f)
            basePose = targetPose
        } else {
            poseTransition.snapTo(0f)
            val durationMs = when {
                targetPose == ShopkeeperPose.IDLE_BORED -> 560
                basePose == ShopkeeperPose.IDLE_BORED -> 440
                else -> 380
            }
            poseTransition.animateTo(1f, tween(durationMs, easing = SmoothEase))
            basePose = targetPose
        }
    }

    // Preload all 6 matching pose painters so transitions never stall on first decode
    val normalPainter = painterResource(id = R.drawable.img_shopkeeper_normal)
    val idleBoredPainter = painterResource(id = R.drawable.img_shopkeeper_idle_bored)
    val armsFoldedPainter = painterResource(id = R.drawable.img_shopkeeper_arms_folded)
    val gesturePainter = painterResource(id = R.drawable.img_shopkeeper_gesture)
    val presentPainter = painterResource(id = R.drawable.img_shopkeeper_present)
    val sighPainter = painterResource(id = R.drawable.img_shopkeeper_sigh)
    val posePainter: (ShopkeeperPose) -> androidx.compose.ui.graphics.painter.Painter = { pose ->
        when (pose) {
            ShopkeeperPose.NORMAL -> normalPainter
            ShopkeeperPose.IDLE_BORED -> idleBoredPainter
            ShopkeeperPose.ARMS_FOLDED -> armsFoldedPainter
            ShopkeeperPose.GESTURE -> gesturePainter
            ShopkeeperPose.PRESENT -> presentPainter
            ShopkeeperPose.SIGH -> sighPainter
        }
    }

    // Mood-based resting eyelid posture (applied on NORMAL/GESTURE/PRESENT compatible faces)
    val reactionSquint = remember { Animatable(0f) }
    val baseSquint = when {
        isAnnoyed -> 0.30f
        isPeeved -> 0.18f
        isHappy -> 0.12f
        else -> 0f
    }
    val squintState = animateFloatAsState(
        targetValue = baseSquint,
        animationSpec = tween(380, easing = SmoothEase),
        label = "mood_squint"
    )

    // Smooth non-bouncy event reactions
    val reactionTiltDeg = remember { Animatable(0f) }
    val reactionBurst = remember { Animatable(0f) }
    val reactionGlow = remember { Animatable(0f) }

    LaunchedEffect(reactionToken) {
        if (reactionToken == 0 || photoSensitivity) return@LaunchedEffect
        when (reactionType) {
            ShopkeeperReaction.PURCHASE -> {
                launch {
                    reactionBurst.snapTo(0f)
                    reactionBurst.animateTo(1f, tween(1400, easing = LinearEasing))
                    reactionBurst.snapTo(0f)
                }
                launch {
                    reactionGlow.animateTo(1f, tween(260, easing = SmoothEase))
                    reactionGlow.animateTo(0f, tween(1100, easing = SmoothEase))
                }
                launch {
                    glassesSweep.snapTo(0f)
                    glassesSweep.animateTo(1f, tween(980, easing = SmoothEase))
                    glassesSweep.snapTo(-0.2f)
                }
            }
            ShopkeeperReaction.EQUIP -> {
                launch {
                    reactionBurst.snapTo(0f)
                    reactionBurst.animateTo(1f, tween(1250, easing = LinearEasing))
                    reactionBurst.snapTo(0f)
                }
                launch {
                    reactionGlow.animateTo(0.75f, tween(260, easing = SmoothEase))
                    reactionGlow.animateTo(0f, tween(900, easing = SmoothEase))
                }
                launch {
                    glassesSweep.snapTo(0f)
                    glassesSweep.animateTo(1f, tween(900, easing = SmoothEase))
                    glassesSweep.snapTo(-0.2f)
                }
            }
            ShopkeeperReaction.SHORT -> {
                launch {
                    reactionTiltDeg.animateTo(-0.8f, tween(420, easing = SmoothEase))
                    delay(480L)
                    reactionTiltDeg.animateTo(0f, tween(580, easing = SmoothEase))
                }
                launch {
                    reactionSquint.animateTo(0.18f, tween(260, easing = SmoothEase))
                    delay(560L)
                    reactionSquint.animateTo(0f, tween(420, easing = SmoothEase))
                }
                launch {
                    gazeX.animateTo(0.80f, tween(340, easing = SmoothEase))
                    delay(520L)
                    gazeX.animateTo(0f, tween(420, easing = SmoothEase))
                }
            }
            ShopkeeperReaction.PEEVED -> {
                launch {
                    reactionTiltDeg.animateTo(0.8f, tween(420, easing = SmoothEase))
                    delay(420L)
                    reactionTiltDeg.animateTo(0f, tween(560, easing = SmoothEase))
                }
                launch {
                    blinkProgress.animateTo(1f, tween(140, easing = SmoothEase))
                    delay(110L)
                    blinkProgress.animateTo(0f, tween(220, easing = SmoothEase))
                }
                launch {
                    reactionSquint.animateTo(0.18f, tween(240, easing = SmoothEase))
                    delay(600L)
                    reactionSquint.animateTo(0f, tween(440, easing = SmoothEase))
                }
            }
            ShopkeeperReaction.GREET -> {
                launch {
                    reactionBurst.snapTo(0f)
                    reactionBurst.animateTo(1f, tween(1150, easing = LinearEasing))
                    reactionBurst.snapTo(0f)
                }
                launch {
                    reactionGlow.animateTo(0.5f, tween(240, easing = SmoothEase))
                    reactionGlow.animateTo(0f, tween(760, easing = SmoothEase))
                }
            }
            ShopkeeperReaction.NONE -> Unit
        }
    }

    val borderColor = if (isPeeved) Color(0xFF9F62DF) else Color(0xFFC8A16E)
    val shadowColor = Color(0xFF4F2B9D)
    val frameBgColor = Color(0xFF0E0B1A)

    Box(
        modifier = modifier
            .testTag("shopkeeper_button")
            .shadow(
                elevation = if (photoSensitivity) 4.dp else 18.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = Color.Black,
                spotColor = shadowColor
            )
            .clip(RoundedCornerShape(22.dp))
            .background(frameBgColor)
            .border(
                width = 1.6.dp,
                color = borderColor.copy(alpha = if (isSpeaking) 0.96f else 0.76f),
                shape = RoundedCornerShape(22.dp)
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = borderColor),
                onClick = {
                    lastInteractionTime.longValue = System.currentTimeMillis()
                    onTap()
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(896f / 1200f)
        ) {
            // Smooth gentle breathing & sway anchored at bottom behind the stationary counter rail
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        if (!photoSensitivity) {
                            val t = animTimeSec.floatValue
                            val idleProg = idleProgressState.value
                            val swayDamp = (if (isSpeaking) 0.25f else 1f) * (1f - idleProg * 0.6f)
                            val breathWave = sin(t * 1.15f)
                            val swayWave = sin(t * 0.42f + 0.7f)
                            val baseScale = 1.022f

                            // Subtle calm head tilt when resting cheek on his real paw
                            val idleTilt = -0.55f * idleProg

                            // Action-specific smooth posture motion (no bouncy pops)
                            var actionTilt = 0f
                            var actionShiftX = 0f
                            var actionShiftY = 0f
                            var actionScaleY = 0f

                            val ap = actionProgress.value
                            when (activeAction) {
                                ShopkeeperAction.LOOKS_UP -> {
                                    actionShiftY = (1f - ap) * 12f
                                }
                                ShopkeeperAction.SLOWLY_LOOKS_UP -> {
                                    actionShiftY = (1f - ap) * 16f
                                }
                                ShopkeeperAction.SIGHS -> {
                                    if (ap < 0.35f) {
                                        val inNorm = ap / 0.35f
                                        actionScaleY = inNorm * 0.022f
                                        actionShiftY = -inNorm * 5f
                                    } else {
                                        val outNorm = ((ap - 0.35f) / 0.65f).coerceIn(0f, 1f)
                                        actionScaleY = (1f - outNorm) * 0.022f - outNorm * 0.014f
                                        actionShiftY = -5f + outNorm * 13f
                                        actionTilt = outNorm * 1.2f
                                    }
                                }
                                ShopkeeperAction.WATCHES -> {
                                    actionTilt = -2.2f * sin(ap * PI.toFloat())
                                }
                                ShopkeeperAction.SMILES -> {
                                    actionTilt = 1.4f * sin(ap * PI.toFloat())
                                    actionShiftY = -2.5f * sin(ap * PI.toFloat())
                                }
                                ShopkeeperAction.CHECKS_PRICE -> {
                                    val turn = sin(ap * PI.toFloat())
                                    actionShiftX = turn * 5.5f
                                    actionTilt = turn * 1.0f
                                }
                                ShopkeeperAction.STRAIGHTENS_STAND -> {
                                    val lean = sin(ap * PI.toFloat())
                                    actionShiftX = lean * 5f
                                    actionShiftY = lean * 2f
                                }
                                ShopkeeperAction.FOLDS_ARMS -> {
                                    actionTilt = 1.2f * ap
                                    actionShiftY = -1.5f * ap
                                }
                                ShopkeeperAction.GESTURES_THEME -> {
                                    val gLean = sin(ap * PI.toFloat())
                                    actionShiftX = gLean * 4f
                                }
                                ShopkeeperAction.HANDS_OVER_THEME -> {
                                    val hLean = sin(ap * PI.toFloat())
                                    actionShiftY = hLean * 5f
                                }
                                ShopkeeperAction.LOOKS_AT_STARDUST -> {
                                    val stLean = sin(ap * PI.toFloat())
                                    actionShiftX = -stLean * 4.5f
                                    actionShiftY = stLean * 7f
                                }
                                ShopkeeperAction.NONE -> Unit
                            }

                            // Very gentle expressive voice cadence nod across speaking poses
                            val speakNod = if (isSpeaking) {
                                smoothMouthOpenState.value * 1.4f
                            } else {
                                0f
                            }

                            transformOrigin = TransformOrigin(0.5f, 0.96f)
                            scaleX = baseScale + breathWave * 0.004f
                            scaleY = baseScale + breathWave * 0.008f + actionScaleY
                            rotationZ = swayWave * 0.22f * swayDamp + reactionTiltDeg.value + idleTilt + actionTilt
                            translationX = swayWave * 1.2f * swayDamp + actionShiftX
                            translationY = actionShiftY + speakNod
                        }
                    }
            ) {
                val shopkeeperDesc = stringResource(R.string.shopkeeper_desc)
                val transitionVal = poseTransition.value

                // Base solid pose frame (100% opaque — eliminates mid-transition darkening)
                Image(
                    painter = posePainter(basePose),
                    contentDescription = shopkeeperDesc,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )

                // Incoming pose frame dissolving cleanly over the base frame
                if (incomingPose != basePose && transitionVal > 0.002f) {
                    Image(
                        painter = posePainter(incomingPose),
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = transitionVal }
                    )
                }

                // Ambient shop lantern glow & drifting dust motes behind face details
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer()
                ) {
                    if (!photoSensitivity) {
                        val breath01 = 0.5f + 0.5f * sin(animTimeSec.floatValue * 1.15f)
                        drawShopLanternAmbience(size.width, size.height, breath01, isPeeved)
                        drawAmbientMotes(size.width, size.height, animTimeSec.floatValue, ambientMotes, cache = pathCache)
                    }
                }

                // Pose-matched face animations across ALL 6 illustrated poses:
                // - NORMAL/GESTURE/PRESENT: full pure-white-sclera eyes, gaze, blink, mouth, and brows
                // - IDLE_BORED/ARMS_FOLDED: resting half-lidded eyes kept untouched; smooth blink & flat talking mouth
                // - SIGH: narrow exasperated slits kept untouched; smooth slit blink & frown talking mouth
                val bothNormalCompat = basePose.supportsNormalFaceOverlay && incomingPose.supportsNormalFaceOverlay
                val activeFacePose = if (transitionVal >= 0.5f) incomingPose else basePose
                val activeFaceAlpha = if (basePose == incomingPose || bothNormalCompat) {
                    1f
                } else {
                    (kotlin.math.abs(transitionVal - 0.5f) * 2f).coerceIn(0f, 1f)
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = activeFaceAlpha }
                ) {
                    val w = size.width
                    val h = size.height
                    val rawBlink = blinkProgress.value
                    val smoothMouthOpen = smoothMouthOpenState.value

                    when (activeFacePose) {
                        ShopkeeperPose.NORMAL,
                        ShopkeeperPose.GESTURE,
                        ShopkeeperPose.PRESENT -> {
                            val effectiveBlink = maxOf(rawBlink, maxOf(squintState.value, reactionSquint.value))

                            if (effectiveBlink < 0.98f) {
                                drawNormalCleanEyes(
                                    w = w,
                                    h = h,
                                    gazeX = if (photoSensitivity) 0f else gazeX.value,
                                    gazeY = if (photoSensitivity) 0f else gazeY.value,
                                    cache = pathCache
                                )
                            }

                            if (smoothMouthOpen > 0.04f) {
                                drawNormalTalkingMouth(w, h, smoothMouthOpen, pathCache)
                            }

                            drawNormalBlink(w, h, effectiveBlink, pathCache)

                            drawExpressiveBrows(
                                w = w,
                                h = h,
                                annoyedAmount = annoyedProgress.value,
                                curiousAmount = curiousProgress.value,
                                happyAmount = happyProgress.value,
                                cache = pathCache
                            )
                        }

                        ShopkeeperPose.IDLE_BORED -> {
                            val gx = if (photoSensitivity) 0f else gazeX.value
                            val gy = if (photoSensitivity) 0f else gazeY.value
                            if (rawBlink < 0.96f) {
                                drawHalfLiddedEyeGaze(
                                    w = w,
                                    h = h,
                                    upperY = 386f,
                                    gazeX = gx,
                                    gazeY = gy,
                                    cache = pathCache
                                )
                            }
                            if (smoothMouthOpen > 0.04f) {
                                drawFlatTalkingMouth(
                                    w = w,
                                    h = h,
                                    open = smoothMouthOpen,
                                    mouthCenterY = 508f,
                                    chinColor = Color(0xFF9E7CD2),
                                    cache = pathCache
                                )
                            }
                            if (rawBlink > 0.02f) {
                                drawHalfLiddedBlink(
                                    w = w,
                                    h = h,
                                    blink = rawBlink,
                                    upperY = 386f,
                                    lidTopColor = Color(0xFF9481D0),
                                    lidBottomColor = Color(0xFF8B7BC4),
                                    cache = pathCache
                                )
                            }
                            drawPoseBrows(
                                w = w,
                                h = h,
                                baseOffsetY = 2f,
                                annoyedAmount = annoyedProgress.value,
                                speakPulse = smoothMouthOpen,
                                isSigh = false,
                                cache = pathCache
                            )
                        }

                        ShopkeeperPose.ARMS_FOLDED -> {
                            val gx = if (photoSensitivity) 0f else gazeX.value
                            val gy = if (photoSensitivity) 0f else gazeY.value
                            if (rawBlink < 0.96f) {
                                drawHalfLiddedEyeGaze(
                                    w = w,
                                    h = h,
                                    upperY = 383f,
                                    gazeX = gx,
                                    gazeY = gy,
                                    cache = pathCache
                                )
                            }
                            if (smoothMouthOpen > 0.04f) {
                                drawFlatTalkingMouth(
                                    w = w,
                                    h = h,
                                    open = smoothMouthOpen,
                                    mouthCenterY = 506f,
                                    chinColor = Color(0xFF9B7ED0),
                                    cache = pathCache
                                )
                            }
                            if (rawBlink > 0.02f) {
                                drawHalfLiddedBlink(
                                    w = w,
                                    h = h,
                                    blink = rawBlink,
                                    upperY = 383f,
                                    lidTopColor = Color(0xFF8E83C5),
                                    lidBottomColor = Color(0xFF8577BE),
                                    cache = pathCache
                                )
                            }
                            drawPoseBrows(
                                w = w,
                                h = h,
                                baseOffsetY = 0f,
                                annoyedAmount = maxOf(annoyedProgress.value, 0.35f),
                                speakPulse = smoothMouthOpen,
                                isSigh = false,
                                cache = pathCache
                            )
                        }

                        ShopkeeperPose.SIGH -> {
                            val gx = if (photoSensitivity) 0f else gazeX.value
                            val gy = if (photoSensitivity) 0f else gazeY.value
                            if (rawBlink < 0.94f) {
                                drawSighEyeGaze(
                                    w = w,
                                    h = h,
                                    gazeX = gx,
                                    gazeY = gy,
                                    cache = pathCache
                                )
                            }
                            if (smoothMouthOpen > 0.04f) {
                                drawSighTalkingMouth(w, h, smoothMouthOpen, pathCache)
                            }
                            if (rawBlink > 0.02f) {
                                drawSighBlink(w, h, rawBlink, pathCache)
                            }
                            drawPoseBrows(
                                w = w,
                                h = h,
                                baseOffsetY = 6f,
                                annoyedAmount = maxOf(annoyedProgress.value, 0.55f),
                                speakPulse = smoothMouthOpen,
                                isSigh = true,
                                cache = pathCache
                            )
                        }
                    }
                }

                // Full-opacity subtle polish effects matching all 6 illustrated poses (no extra hands)
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer()
                ) {
                    if (photoSensitivity) return@Canvas
                    val w = size.width
                    val h = size.height
                    val t = animTimeSec.floatValue

                    // Glasses sheen works identically across every pose frame
                    drawGlassesGlint(w, h, glassesSweep.value, pathCache)

                    // Pose-synced ambient sparkle / sigh puff accents
                    val gestureWeight = (if (basePose == ShopkeeperPose.GESTURE) 1f - transitionVal else 0f) +
                        (if (incomingPose == ShopkeeperPose.GESTURE) transitionVal else 0f)
                    if (gestureWeight > 0.02f) {
                        drawGestureSparkles(w, h, t, gestureWeight.coerceIn(0f, 1f), pathCache)
                    }

                    val presentWeight = (if (basePose == ShopkeeperPose.PRESENT) 1f - transitionVal else 0f) +
                        (if (incomingPose == ShopkeeperPose.PRESENT) transitionVal else 0f)
                    if (presentWeight > 0.02f) {
                        drawGiftBoxGlow(w, h, t, presentWeight.coerceIn(0f, 1f), pathCache)
                    }

                    when (activeAction) {
                        ShopkeeperAction.SIGHS ->
                            drawActionSighPuff(w, h, actionProgress.value)
                        ShopkeeperAction.SMILES ->
                            drawActionSmiles(w, h, actionProgress.value, pathCache)
                        else -> Unit
                    }

                    if (reactionBurst.value > 0.001f) {
                        drawReactionBurst(
                            w = w,
                            h = h,
                            progress = reactionBurst.value,
                            reaction = reactionType,
                            sparks = burstSparks,
                            cache = pathCache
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
                    purchaseGlow = reactionGlow.value
                )
            }
        }
    }
}

/**
 * Draws the normal shopkeeper's upper eyelids & lashes descending seamlessly over the eye socket
 * (covering the static upper lash so there are never double lashes, detached purple blocks, or
 * leftover rims when closed).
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
    val t = blink.coerceIn(0f, 1f)
    val bottomFade = ((t - 0.72f) / 0.28f).coerceIn(0f, 1f)

    // Left eye (viewer's left)
    if (t > 0.02f) {
        val leftSocket = cache.buildNormalLeftSocketPath(sx, sy)
        clipPath(leftSocket) {
            if (bottomFade > 0.01f) {
                // Smoothly blend the lower rim into cheek fur (#8A7DCA -> #8377CB) as eye shuts
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF8A7DCA), Color(0xFF8377CB)),
                        startY = 398f * sy,
                        endY = 424f * sy
                    ),
                    topLeft = Offset(326f * sx, 396f * sy),
                    size = Size(86f * sx, 28f * sy),
                    alpha = bottomFade
                )
            }

            // Moving lash curve interpolating smoothly from upper arch (t=0) to closed smile crescent (t=1)
            val p0x = 330f * sx
            val p0y = lerpFloat(393f, 404f, t) * sy
            val p1x = 346f * sx
            val p1y = lerpFloat(364f, 424f, t) * sy
            val p2x = 391f * sx
            val p2y = lerpFloat(364f, 424f, t) * sy
            val p3x = 408f * sx
            val p3y = lerpFloat(400f, 408f, t) * sy

            val lidPath = cache.lidPath.apply {
                reset()
                moveTo(328f * sx, 394f * sy)
                cubicTo(339f * sx, 362f * sy, 394f * sx, 361f * sy, 409f * sx, 400f * sy)
                lineTo(p3x, p3y)
                cubicTo(p2x, p2y, p1x, p1y, p0x, p0y)
                close()
            }
            drawPath(
                path = lidPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF9284CF), Color(0xFF8779C7)),
                    startY = 364f * sy,
                    endY = maxOf(p1y, p0y) + 2f * sy
                )
            )
            // Subtle eyelid crease shadow just above the moving lash
            val lashPath = cache.lashPath.apply {
                reset()
                moveTo(p0x, p0y)
                cubicTo(p1x, p1y, p2x, p2y, p3x, p3y)
            }
            drawPath(
                path = lashPath,
                color = ink,
                style = Stroke(
                    width = (lerpFloat(6.0f, 4.6f, t) * sx).coerceAtLeast(1.8f),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
    } else {
        // Crisp open upper lash + subtle lower contour framing our pure-white vector eyes
        val lashPath = cache.lashPath.apply {
            reset()
            moveTo(335f * sx, 395f * sy)
            cubicTo(345f * sx, 369f * sy, 392f * sx, 368f * sy, 406f * sx, 399f * sy)
        }
        drawPath(
            path = lashPath,
            color = ink,
            style = Stroke(width = (6.0f * sx).coerceAtLeast(2.0f), cap = StrokeCap.Round)
        )
    }

    if (bottomFade < 0.98f) {
        val lowerRim = cache.lowerRimPath.apply {
            reset()
            moveTo(338f * sx, 404f * sy)
            cubicTo(352f * sx, 421f * sy, 394f * sx, 422f * sy, 406f * sx, 407f * sy)
        }
        drawPath(
            path = lowerRim,
            color = ink.copy(alpha = (1f - bottomFade) * 0.72f),
            style = Stroke(width = (2.2f * sx).coerceAtLeast(1.0f), cap = StrokeCap.Round)
        )
    }

    // Right eye (viewer's right — exact mirror across x = 448)
    if (t > 0.02f) {
        val rightSocket = cache.buildNormalRightSocketPath(sx, sy)
        clipPath(rightSocket) {
            if (bottomFade > 0.01f) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF8A7DCA), Color(0xFF8377CB)),
                        startY = 398f * sy,
                        endY = 424f * sy
                    ),
                    topLeft = Offset(484f * sx, 396f * sy),
                    size = Size(86f * sx, 28f * sy),
                    alpha = bottomFade
                )
            }

            val p0x = 488f * sx
            val p0y = lerpFloat(400f, 408f, t) * sy
            val p1x = 505f * sx
            val p1y = lerpFloat(364f, 424f, t) * sy
            val p2x = 550f * sx
            val p2y = lerpFloat(364f, 424f, t) * sy
            val p3x = 566f * sx
            val p3y = lerpFloat(393f, 404f, t) * sy

            val lidPath = cache.lidPath.apply {
                reset()
                moveTo(487f * sx, 400f * sy)
                cubicTo(502f * sx, 361f * sy, 557f * sx, 362f * sy, 568f * sx, 394f * sy)
                lineTo(p3x, p3y)
                cubicTo(p2x, p2y, p1x, p1y, p0x, p0y)
                close()
            }
            drawPath(
                path = lidPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF9284CF), Color(0xFF8779C7)),
                    startY = 364f * sy,
                    endY = maxOf(p1y, p0y) + 2f * sy
                )
            )
            val lashPath = cache.lashPath.apply {
                reset()
                moveTo(p0x, p0y)
                cubicTo(p1x, p1y, p2x, p2y, p3x, p3y)
            }
            drawPath(
                path = lashPath,
                color = ink,
                style = Stroke(
                    width = (lerpFloat(6.0f, 4.6f, t) * sx).coerceAtLeast(1.8f),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
    } else {
        val lashPath = cache.lashPath.apply {
            reset()
            moveTo(490f * sx, 399f * sy)
            cubicTo(504f * sx, 368f * sy, 551f * sx, 369f * sy, 561f * sx, 395f * sy)
        }
        drawPath(
            path = lashPath,
            color = ink,
            style = Stroke(width = (6.0f * sx).coerceAtLeast(2.0f), cap = StrokeCap.Round)
        )
    }

    if (bottomFade < 0.98f) {
        val lowerRim = cache.lowerRimPath.apply {
            reset()
            moveTo(490f * sx, 407f * sy)
            cubicTo(502f * sx, 422f * sy, 544f * sx, 421f * sy, 558f * sx, 404f * sy)
        }
        drawPath(
            path = lowerRim,
            color = ink.copy(alpha = (1f - bottomFade) * 0.72f),
            style = Stroke(width = (2.2f * sx).coerceAtLeast(1.0f), cap = StrokeCap.Round)
        )
    }
}

/**
 * Draws a clean, comic-ink cat/fox talking mouth precisely aligned to the normal shopkeeper's
 * measured smile curve (corners at x=375 & 525, y=485; center dip at x=448, y=504).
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

    val leftX = (372f + (1f - clamped) * 4f) * sx
    val rightX = (524f - (1f - clamped) * 4f) * sx
    val cornerY = 485f * sy
    val centerX = 448f * sx
    val apexY = 504f * sy
    val jawDropPx = (clamped * 34f) * sy
    val lowerY = apexY + jawDropPx

    val cavity = cache.cavity.apply {
        reset()
        moveTo(leftX, cornerY)
        quadraticTo(410f * sx, 513f * sy, centerX, apexY)
        quadraticTo(486f * sx, 513f * sy, rightX, cornerY)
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

    clipPath(cavity) {
        if (clamped > 0.18f) {
            val tongueRise = (clamped * 15f) * sy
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

        if (clamped > 0.30f) {
            val fangLen = (clamped * 9.5f).coerceAtMost(8.5f) * sy
            val leftFang = cache.leftFang.apply {
                reset()
                moveTo(400f * sx, 503f * sy)
                lineTo(405f * sx, 503f * sy + fangLen)
                lineTo(410f * sx, 504f * sy)
                close()
            }
            drawPath(leftFang, Color(0xFFF7F4FF))
            drawPath(leftFang, ink, style = Stroke(width = (1.3f * sx).coerceAtLeast(0.8f)))

            val rightFang = cache.rightFang.apply {
                reset()
                moveTo(486f * sx, 504f * sy)
                lineTo(491f * sx, 503f * sy + fangLen)
                lineTo(496f * sx, 503f * sy)
                close()
            }
            drawPath(rightFang, Color(0xFFF7F4FF))
            drawPath(rightFang, ink, style = Stroke(width = (1.3f * sx).coerceAtLeast(0.8f)))
        }
    }

    val upperLip = cache.upperLip.apply {
        reset()
        moveTo(372f * sx, 485f * sy)
        quadraticTo(410f * sx, 513f * sy, centerX, apexY)
        quadraticTo(486f * sx, 513f * sy, 524f * sx, 485f * sy)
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

    drawLine(
        color = ink,
        start = Offset(centerX, 479f * sy),
        end = Offset(centerX, apexY),
        strokeWidth = (1.4f * sx).coerceAtLeast(0.8f)
    )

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
