package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.IntSize
import com.example.model.ShopkeeperReaction
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/**
 * Runtime-sampled seam-matching colors from the actual portrait bitmaps so dynamic eye gaze
 * and ear twitches blend invisibly with zero color mismatch across color profiles.
 */
internal data class ShopkeeperSampledColors(
    val bgTopCorner: Color = Color(0xFF0A0618),
    val scleraLeft: Color = Color(0xFFF3F4FF),
    val scleraRight: Color = Color(0xFFF3F4FF),
    val irisMaskShadow: Color = Color(0xFFCFD4F2)
)

internal fun sampleNormalPortraitColors(bitmap: ImageBitmap?): ShopkeeperSampledColors {
    if (bitmap == null) return ShopkeeperSampledColors()
    val w = bitmap.width
    val h = bitmap.height
    if (w < 100 || h < 100) return ShopkeeperSampledColors()
    return runCatching {
        val px = IntArray(1)
        fun sample(normX: Float, normY: Float, fallback: Color): Color {
            val x = (normX * w).roundToInt().coerceIn(0, w - 1)
            val y = (normY * h).roundToInt().coerceIn(0, h - 1)
            bitmap.readPixels(px, startX = x, startY = y, width = 1, height = 1)
            return Color(px[0]).takeIf { it.alpha > 0.5f } ?: fallback
        }
        ShopkeeperSampledColors(
            bgTopCorner = sample(0.06f, 0.12f, Color(0xFF0A0618)),
            scleraLeft = sample(338f / 896f, 396f / 1200f, Color(0xFFF3F4FF)),
            scleraRight = sample(558f / 896f, 396f / 1200f, Color(0xFFF3F4FF)),
            irisMaskShadow = Color(0xFFCBD2EE)
        )
    }.getOrDefault(ShopkeeperSampledColors())
}

/**
 * Reusable geometry buffers so 60–120fps animated drawing never allocates Path/Brush garbage.
 */
internal class ShopkeeperPathCache {
    val leftEyeClip = Path()
    val rightEyeClip = Path()
    val leftIrisClip = Path()
    val rightIrisClip = Path()
    val leftLensClip = Path()
    val rightLensClip = Path()
    val leftEarClip = Path()
    val rightEarClip = Path()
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
    val sparklePath = Path()
    val glintPath = Path()
    val eyebrowPath = Path()
}

internal data class AmbientMote(
    val baseX: Float,
    val baseY: Float,
    val radius: Float,
    val speed: Float,
    val phase: Float,
    val driftAmp: Float,
    val isStar: Boolean,
    val tint: Color
)

internal fun createAmbientMotes(isDemon: Boolean): List<AmbientMote> {
    val rng = Random(if (isDemon) 66613 else 42077)
    val count = if (isDemon) 26 else 22
    val palette = if (isDemon) {
        listOf(
            Color(0xFFFFD07A),
            Color(0xFFFF7A52),
            Color(0xFFDC5CFF),
            Color(0xFFFFEAB8)
        )
    } else {
        listOf(
            Color(0xFFE7D9FF),
            Color(0xFFA9B8FF),
            Color(0xFFFFE09B),
            Color(0xFFC596FF)
        )
    }

    return List(count) { i ->
        // Bias motes to the outer flanks and upper cosmic arch so they never clutter the eyes/mouth
        val side = if (i % 2 == 0) rng.nextFloat() * 0.28f else 0.72f + rng.nextFloat() * 0.28f
        val topBand = i % 5 == 0
        val bx = if (topBand) 0.14f + rng.nextFloat() * 0.72f else side
        val by = if (topBand) 0.04f + rng.nextFloat() * 0.14f else rng.nextFloat()
        AmbientMote(
            baseX = bx,
            baseY = by,
            radius = if (isDemon) 1.5f + rng.nextFloat() * 3.0f else 1.2f + rng.nextFloat() * 2.4f,
            speed = if (isDemon) 0.09f + rng.nextFloat() * 0.14f else 0.028f + rng.nextFloat() * 0.048f,
            phase = rng.nextFloat() * (2f * PI.toFloat()),
            driftAmp = 0.012f + rng.nextFloat() * 0.026f,
            isStar = if (isDemon) (i % 4 == 0) else (i % 3 == 0),
            tint = palette[i % palette.size]
        )
    }
}

internal data class BurstSpark(
    val originX: Float,
    val originY: Float,
    val vx: Float,
    val vy: Float,
    val radius: Float,
    val isStar: Boolean,
    val colorOffset: Float
)

internal fun createBurstSparks(): List<BurstSpark> {
    val rng = Random(91827)
    return List(18) { i ->
        val angle = (i / 18f) * 2f * PI.toFloat() + (rng.nextFloat() - 0.5f) * 0.28f
        val speed = 0.16f + rng.nextFloat() * 0.28f
        // Launch from mid-frame cosmic shoulders / counter area
        val ox = if (i % 2 == 0) 0.20f + rng.nextFloat() * 0.16f else 0.64f + rng.nextFloat() * 0.16f
        val oy = 0.48f + rng.nextFloat() * 0.36f
        BurstSpark(
            originX = ox,
            originY = oy,
            vx = cos(angle) * speed * 0.85f,
            vy = sin(angle) * speed - 0.22f,
            radius = 3.0f + rng.nextFloat() * 4.5f,
            isStar = i % 2 == 0,
            colorOffset = rng.nextFloat()
        )
    }
}

internal fun DrawScope.drawFourPointStar(
    center: Offset,
    radius: Float,
    color: Color,
    alpha: Float,
    path: Path
) {
    if (alpha <= 0.01f || radius <= 0.5f) return
    val inner = radius * 0.26f
    path.reset()
    path.moveTo(center.x, center.y - radius)
    path.lineTo(center.x + inner, center.y - inner)
    path.lineTo(center.x + radius, center.y)
    path.lineTo(center.x + inner, center.y + inner)
    path.lineTo(center.x, center.y + radius)
    path.lineTo(center.x - inner, center.y + inner)
    path.lineTo(center.x - radius, center.y)
    path.lineTo(center.x - inner, center.y - inner)
    path.close()
    drawPath(path = path, color = color.copy(alpha = alpha.coerceIn(0f, 1f)))
}

/**
 * Draws slowly drifting stardust motes (normal) or rising glowing embers (demon).
 */
internal fun DrawScope.drawAmbientMotes(
    w: Float,
    h: Float,
    timeSec: Float,
    motes: List<AmbientMote>,
    isDemon: Boolean,
    cache: ShopkeeperPathCache
) {
    val sx = w / 896f
    for (i in motes.indices) {
        val m = motes[i]
        val yProgress = (m.baseY - timeSec * m.speed) % 1f
        val ny = if (yProgress < 0f) yProgress + 1f else yProgress
        val nx = (m.baseX + sin(timeSec * (if (isDemon) 2.2f else 0.9f) + m.phase) * m.driftAmp)
            .coerceIn(0.02f, 0.98f)
        val twinkle = 0.5f + 0.5f * sin(timeSec * (if (isDemon) 3.8f else 2.1f) + m.phase * 1.7f)
        val edgeFade = when {
            ny < 0.08f -> ny / 0.08f
            ny > 0.92f -> (1f - ny) / 0.08f
            else -> 1f
        }
        val alpha = (if (isDemon) 0.25f + 0.58f * twinkle else 0.18f + 0.62f * twinkle) * edgeFade
        if (alpha <= 0.02f) continue

        val cx = nx * w
        val cy = ny * h
        val r = m.radius * sx * (0.85f + 0.3f * twinkle)

        // Soft outer halo for bright embers/stars
        if (isDemon || m.isStar) {
            drawCircle(
                color = m.tint,
                radius = r * (if (isDemon) 2.7f else 2.3f),
                center = Offset(cx, cy),
                alpha = alpha * (if (isDemon) 0.24f else 0.16f),
                blendMode = BlendMode.Plus
            )
        }
        if (m.isStar) {
            drawFourPointStar(
                center = Offset(cx, cy),
                radius = r * 2.1f,
                color = m.tint,
                alpha = alpha,
                path = cache.sparklePath
            )
        } else {
            drawCircle(
                color = m.tint,
                radius = r,
                center = Offset(cx, cy),
                alpha = alpha
            )
        }
    }
}

/**
 * Draws celebratory stardust/spark bursts reacting to purchases, equips, or Demon Mode surges.
 */
internal fun DrawScope.drawReactionBurst(
    w: Float,
    h: Float,
    progress: Float,
    reaction: ShopkeeperReaction,
    sparks: List<BurstSpark>,
    cache: ShopkeeperPathCache
) {
    if (progress <= 0.001f || progress >= 0.999f) return
    val sx = w / 896f
    val easeOut = 1f - (1f - progress) * (1f - progress)
    val fade = (1f - progress) * (1f - progress * 0.45f)

    val (c1, c2) = when (reaction) {
        ShopkeeperReaction.PURCHASE -> Color(0xFFFFD86E) to Color(0xFFE5B5FF)
        ShopkeeperReaction.EQUIP -> Color(0xFF7BE3FF) to Color(0xFFCBB2FF)
        ShopkeeperReaction.DEMON_SURGE -> Color(0xFFFF7A4A) to Color(0xFFDA4BFF)
        ShopkeeperReaction.GREET -> Color(0xFFD5BEFF) to Color(0xFFFFE59D)
        else -> return
    }

    for (i in sparks.indices) {
        val sp = sparks[i]
        val cx = (sp.originX + sp.vx * easeOut) * w
        val cy = (sp.originY + sp.vy * easeOut + 0.18f * progress * progress) * h
        val col = if (sp.colorOffset > 0.48f) c1 else c2
        val r = sp.radius * sx * (1f - progress * 0.35f)
        val alpha = (fade * (if (reaction == ShopkeeperReaction.GREET) 0.55f else 0.92f)).coerceIn(0f, 1f)

        drawCircle(
            color = col,
            radius = r * 2.2f,
            center = Offset(cx, cy),
            alpha = alpha * 0.28f,
            blendMode = BlendMode.Plus
        )
        if (sp.isStar) {
            drawFourPointStar(
                center = Offset(cx, cy),
                radius = r * 2.0f,
                color = col,
                alpha = alpha,
                path = cache.sparklePath
            )
        } else {
            drawCircle(
                color = col,
                radius = r,
                center = Offset(cx, cy),
                alpha = alpha
            )
        }
    }
}

/**
 * Subtle organic lynx ear twitch above the forehead silhouette where background is clean dark indigo.
 */
internal fun DrawScope.drawNormalEarTwitches(
    w: Float,
    h: Float,
    leftDeg: Float,
    rightDeg: Float,
    bitmap: ImageBitmap,
    sampled: ShopkeeperSampledColors,
    cache: ShopkeeperPathCache
) {
    val sx = w / 896f
    val sy = h / 1200f
    val dstSize = IntSize(w.roundToInt(), h.roundToInt())

    if (kotlin.math.abs(leftDeg) > 0.08f) {
        val earClip = cache.leftEarClip.apply {
            reset()
            moveTo(188f * sx, 258f * sy)
            lineTo(192f * sx, 56f * sy)
            lineTo(344f * sx, 56f * sy)
            lineTo(342f * sx, 240f * sy)
            lineTo(298f * sx, 260f * sy)
            close()
        }
        drawPath(path = earClip, color = sampled.bgTopCorner)
        withTransform({
            rotate(degrees = leftDeg, pivot = Offset(290f * sx, 248f * sy))
        }) {
            clipPath(earClip) {
                drawImage(image = bitmap, dstSize = dstSize)
            }
        }
    }

    if (kotlin.math.abs(rightDeg) > 0.08f) {
        val earClip = cache.rightEarClip.apply {
            reset()
            moveTo(554f * sx, 240f * sy)
            lineTo(552f * sx, 56f * sy)
            lineTo(704f * sx, 56f * sy)
            lineTo(708f * sx, 258f * sy)
            lineTo(598f * sx, 260f * sy)
            close()
        }
        drawPath(path = earClip, color = sampled.bgTopCorner)
        withTransform({
            rotate(degrees = rightDeg, pivot = Offset(606f * sx, 248f * sy))
        }) {
            clipPath(earClip) {
                drawImage(image = bitmap, dstSize = dstSize)
            }
        }
    }
}

/**
 * Shifts the normal shopkeeper's actual illustrated blue irises inside his sclera openings
 * so he naturally glances toward the shop stand, checks the counter, and tracks the user.
 */
internal fun DrawScope.drawNormalEyeGaze(
    w: Float,
    h: Float,
    gazeX: Float,
    gazeY: Float,
    bitmap: ImageBitmap,
    sampled: ShopkeeperSampledColors,
    cache: ShopkeeperPathCache
) {
    if (kotlin.math.abs(gazeX) < 0.05f && kotlin.math.abs(gazeY) < 0.05f) return

    val sx = w / 896f
    val sy = h / 1200f
    val dx = (gazeX.coerceIn(-1f, 1f) * 8.0f) * sx
    val dy = (gazeY.coerceIn(-1f, 1f) * 4.5f) * sy
    val dstSize = IntSize(w.roundToInt(), h.roundToInt())

    // Left eye (viewer's left)
    val leftEyeClip = cache.leftEyeClip.apply {
        reset()
        moveTo(319f * sx, 396f * sy)
        cubicTo(327f * sx, 362f * sy, 395f * sx, 360f * sy, 408f * sx, 401f * sy)
        cubicTo(380f * sx, 426f * sy, 338f * sx, 424f * sy, 319f * sx, 396f * sy)
        close()
    }
    clipPath(leftEyeClip) {
        drawRect(
            color = sampled.scleraLeft,
            topLeft = Offset(314f * sx, 356f * sy),
            size = Size(100f * sx, 74f * sy)
        )
        // Soft shadow right under the upper lid for natural depth
        drawRect(
            color = sampled.irisMaskShadow,
            alpha = 0.35f,
            topLeft = Offset(314f * sx, 356f * sy),
            size = Size(100f * sx, 16f * sy)
        )
        val irisLeft = cache.leftIrisClip.apply {
            reset()
            addOval(Rect(350f * sx, 362f * sy, 405f * sx, 424f * sy))
        }
        withTransform({ translate(left = dx, top = dy) }) {
            clipPath(irisLeft) {
                drawImage(image = bitmap, dstSize = dstSize)
            }
        }
    }

    // Right eye (viewer's right)
    val rightEyeClip = cache.rightEyeClip.apply {
        reset()
        moveTo(487f * sx, 401f * sy)
        cubicTo(500f * sx, 360f * sy, 568f * sx, 362f * sy, 576f * sx, 396f * sy)
        cubicTo(557f * sx, 424f * sy, 515f * sx, 426f * sy, 487f * sx, 401f * sy)
        close()
    }
    clipPath(rightEyeClip) {
        drawRect(
            color = sampled.scleraRight,
            topLeft = Offset(481f * sx, 356f * sy),
            size = Size(100f * sx, 74f * sy)
        )
        drawRect(
            color = sampled.irisMaskShadow,
            alpha = 0.35f,
            topLeft = Offset(481f * sx, 356f * sy),
            size = Size(100f * sx, 16f * sy)
        )
        val irisRight = cache.rightIrisClip.apply {
            reset()
            addOval(Rect(491f * sx, 362f * sy, 546f * sx, 424f * sy))
        }
        withTransform({ translate(left = dx, top = dy) }) {
            clipPath(irisRight) {
                drawImage(image = bitmap, dstSize = dstSize)
            }
        }
    }
}

/**
 * Diagonal soft light sheen gliding across both round glasses lenses.
 * Sweep value in [-0.2..1.2]; hidden outside (0..1).
 */
internal fun DrawScope.drawGlassesGlint(
    w: Float,
    h: Float,
    sweep: Float,
    cache: ShopkeeperPathCache
) {
    if (sweep <= 0f || sweep >= 1f) return
    val sx = w / 896f
    val sy = h / 1200f
    val alpha = (sin(sweep * PI.toFloat()) * 0.28f).coerceIn(0f, 0.28f)
    if (alpha <= 0.01f) return

    val offset = (sweep - 0.5f) * 165f * sx
    val bandW = 24f * sx

    val leftLens = cache.leftLensClip.apply {
        reset()
        addOval(Rect(306f * sx, 336f * sy, 420f * sx, 448f * sy))
    }
    clipPath(leftLens) {
        val cx = 363f * sx + offset
        val p = cache.glintPath.apply {
            reset()
            moveTo(cx - bandW, 330f * sy)
            lineTo(cx + bandW * 0.5f, 330f * sy)
            lineTo(cx - bandW * 0.8f, 456f * sy)
            lineTo(cx - bandW * 2.3f, 456f * sy)
            close()
        }
        drawPath(path = p, color = Color(0xFFEFF4FF).copy(alpha = alpha), blendMode = BlendMode.Plus)
        // Secondary crisp thin highlight stripe
        drawLine(
            color = Color.White.copy(alpha = alpha * 0.8f),
            start = Offset(cx + bandW * 0.85f, 330f * sy),
            end = Offset(cx - bandW * 0.45f, 456f * sy),
            strokeWidth = (4.5f * sx).coerceAtLeast(1.5f),
            blendMode = BlendMode.Plus
        )
    }

    val rightLens = cache.rightLensClip.apply {
        reset()
        addOval(Rect(475f * sx, 336f * sy, 589f * sx, 448f * sy))
    }
    clipPath(rightLens) {
        val cx = 532f * sx + offset
        val p = cache.glintPath.apply {
            reset()
            moveTo(cx - bandW, 330f * sy)
            lineTo(cx + bandW * 0.5f, 330f * sy)
            lineTo(cx - bandW * 0.8f, 456f * sy)
            lineTo(cx - bandW * 2.3f, 456f * sy)
            close()
        }
        drawPath(path = p, color = Color(0xFFEFF4FF).copy(alpha = alpha), blendMode = BlendMode.Plus)
        drawLine(
            color = Color.White.copy(alpha = alpha * 0.8f),
            start = Offset(cx + bandW * 0.85f, 330f * sy),
            end = Offset(cx - bandW * 0.45f, 456f * sy),
            strokeWidth = (4.5f * sx).coerceAtLeast(1.5f),
            blendMode = BlendMode.Plus
        )
    }
}

/**
 * Subtle warm mood-tinted counter bounce glow along the bottom of the normal shopkeeper frame
 * so his paws look grounded behind the shop stand.
 */
internal fun DrawScope.drawCounterRimGlow(
    w: Float,
    h: Float,
    breath: Float,
    isPeeved: Boolean,
    isDemon: Boolean,
    purchaseGlow: Float
) {
    val baseColor = when {
        isDemon -> Color(0xFFD04BFF)
        purchaseGlow > 0.05f -> Color(0xFFFFD878)
        isPeeved -> Color(0xFFA040D8)
        else -> Color(0xFF9C7AFF)
    }
    val alpha = (0.10f + 0.05f * breath + purchaseGlow * 0.24f).coerceIn(0f, 0.42f)
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, baseColor.copy(alpha = alpha)),
            startY = h * 0.84f,
            endY = h
        ),
        topLeft = Offset(0f, h * 0.84f),
        size = Size(w, h * 0.16f)
    )
}

/**
 * Living cosmic glow on the demon shopkeeper's curved glowing horns, cheek/neck/shoulder scars,
 * and amber eyes — breathes smoothly with zero harsh strobing.
 */
internal fun DrawScope.drawDemonLivingAura(
    w: Float,
    h: Float,
    breathPhase: Float,
    surge: Float,
    mouthOpen: Float,
    cache: ShopkeeperPathCache
) {
    val sx = w / 896f
    val sy = h / 1200f
    val pulse = 0.5f + 0.5f * sin(breathPhase)
    val hornAlpha = (0.10f + 0.12f * pulse + surge * 0.22f).coerceIn(0f, 0.45f)
    val scarAlpha = (0.08f + 0.14f * pulse + surge * 0.28f).coerceIn(0f, 0.52f)
    val eyeAlpha = (0.12f + 0.18f * pulse + mouthOpen * 0.16f + surge * 0.24f).coerceIn(0f, 0.55f)

    // Horn crown blooms (matches left and right sweeping horns)
    val hornGlowColor = Color(0xFFFFDFC8)
    drawCircle(
        color = hornGlowColor,
        radius = 128f * sx,
        center = Offset(270f * sx, 210f * sy),
        alpha = hornAlpha * 0.65f,
        blendMode = BlendMode.Plus
    )
    drawCircle(
        color = hornGlowColor,
        radius = 148f * sx,
        center = Offset(665f * sx, 195f * sy),
        alpha = hornAlpha * 0.72f,
        blendMode = BlendMode.Plus
    )

    // Glowing plasma scar/vein nodes on neck, shoulder, and forearms
    val veinColor = Color(0xFFDD4CFF)
    drawCircle(
        color = veinColor,
        radius = 60f * sx,
        center = Offset(534f * sx, 492f * sy),
        alpha = scarAlpha * 0.75f,
        blendMode = BlendMode.Plus
    )
    drawCircle(
        color = veinColor,
        radius = 86f * sx,
        center = Offset(724f * sx, 688f * sy),
        alpha = scarAlpha * 0.85f,
        blendMode = BlendMode.Plus
    )
    drawCircle(
        color = veinColor,
        radius = 78f * sx,
        center = Offset(102f * sx, 1020f * sy),
        alpha = scarAlpha * 0.68f,
        blendMode = BlendMode.Plus
    )
    drawCircle(
        color = veinColor,
        radius = 82f * sx,
        center = Offset(788f * sx, 1045f * sy),
        alpha = scarAlpha * 0.68f,
        blendMode = BlendMode.Plus
    )

    // Glowing amber eye shimmer
    val eyeGlow = Color(0xFFFFA838)
    drawCircle(
        color = eyeGlow,
        radius = 28f * sx,
        center = Offset(350f * sx, 370f * sy),
        alpha = eyeAlpha,
        blendMode = BlendMode.Plus
    )
    drawCircle(
        color = eyeGlow,
        radius = 30f * sx,
        center = Offset(464f * sx, 358f * sy),
        alpha = eyeAlpha,
        blendMode = BlendMode.Plus
    )

    // Extra subtle crimson energy flare inside upper mouth rim when roaring/speaking
    if (mouthOpen > 0.12f) {
        val roarPath = cache.eyebrowPath.apply {
            reset()
            moveTo(356f * sx, 476f * sy)
            quadraticTo(412f * sx, 486f * sy, 474f * sx, 456f * sy)
        }
        drawPath(
            path = roarPath,
            color = Color(0xFFFF4B7A).copy(alpha = (mouthOpen * 0.35f).coerceIn(0f, 0.35f)),
            style = Stroke(width = (7f * sx).coerceAtLeast(2f), cap = StrokeCap.Round),
            blendMode = BlendMode.Plus
        )
    }
}
