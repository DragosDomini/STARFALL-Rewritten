package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp
import com.example.model.ShopkeeperReaction
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Reusable geometry buffers so 60–120fps smooth drawing never allocates Path garbage.
 */
internal class ShopkeeperPathCache {
    val leftEyeClip = Path()
    val rightEyeClip = Path()
    val leftSocketClip = Path()
    val rightSocketClip = Path()
    val lidPath = Path()
    val irisPath = Path()
    val pupilPath = Path()
    val leftLensClip = Path()
    val rightLensClip = Path()
    val lashPath = Path()
    val lowerRimPath = Path()
    val maskPath = Path()
    val cavity = Path()
    val tonguePath = Path()
    val tongueHighlight = Path()
    val leftFang = Path()
    val rightFang = Path()
    val upperLip = Path()
    val lowerLip = Path()
    val chinShadow = Path()
    val sparklePath = Path()
    val glintPath = Path()
    val eyebrowPath = Path()
    val handPath = Path()
    val propArmPath = Path()
    val tapArmPath = Path()
    val propPawPath = Path()
    val foldedLeftPath = Path()
    val foldedRightPath = Path()
    val bottlePath = Path()
    val giftBoxPath = Path()
    val sighPath = Path()
    val gestureArmPath = Path()
    val pointArmPath = Path()
}

internal fun lerpFloat(a: Float, b: Float, t: Float): Float = a + (b - a) * t

internal fun DrawScope.drawExpressiveBrows(
    w: Float,
    h: Float,
    annoyedAmount: Float,
    curiousAmount: Float = 0f,
    happyAmount: Float = 0f,
    cache: ShopkeeperPathCache
) {
    if (annoyedAmount <= 0.01f && curiousAmount <= 0.01f && happyAmount <= 0.01f) return
    val sx = w / 896f
    val sy = h / 1200f
    val ink = Color(0xFF0E0923)
    val browW = (4.5f * sx).coerceAtLeast(1.8f)

    // Left brow
    val leftLift = (happyAmount * 5f - annoyedAmount * 6f - curiousAmount * 2f) * sy
    val leftInnerDip = (annoyedAmount * 8f - happyAmount * 3f + curiousAmount * 4f) * sy
    val leftBrow = cache.eyebrowPath.apply {
        reset()
        moveTo(330f * sx, 352f * sy + leftLift)
        quadraticTo(370f * sx, 342f * sy - happyAmount * 4f * sy + annoyedAmount * 6f * sy, 412f * sx, 356f * sy + leftInnerDip)
    }
    drawPath(
        path = leftBrow,
        color = ink,
        style = Stroke(width = browW, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    // Right brow (curiousAmount arches this one distinctly higher)
    val rightLift = (happyAmount * 5f - annoyedAmount * 6f - curiousAmount * 10f) * sy
    val rightInnerDip = (annoyedAmount * 8f - happyAmount * 3f - curiousAmount * 5f) * sy
    val rightBrow = cache.eyebrowPath.apply {
        reset()
        moveTo(566f * sx, 352f * sy + rightLift)
        quadraticTo(526f * sx, 342f * sy - (happyAmount * 4f + curiousAmount * 8f) * sy + annoyedAmount * 6f * sy, 484f * sx, 356f * sy + rightInnerDip)
    }
    drawPath(
        path = rightBrow,
        color = ink,
        style = Stroke(width = browW, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

/**
 * Exact pixel-measured inner eyeball opening of the normal shopkeeper's left eye
 * (896x1200 coords verified pixel-by-pixel against img_shopkeeper_normal.jpg).
 */
internal fun ShopkeeperPathCache.buildNormalLeftEyePath(sx: Float, sy: Float): Path {
    return leftEyeClip.apply {
        reset()
        moveTo(336f * sx, 396f * sy)
        cubicTo(345f * sx, 370f * sy, 392f * sx, 369f * sy, 405f * sx, 399f * sy)
        cubicTo(408f * sx, 412f * sy, 397f * sx, 421f * sy, 374f * sx, 421f * sy)
        cubicTo(352f * sx, 421f * sy, 339f * sx, 410f * sy, 336f * sx, 396f * sy)
        close()
    }
}

/**
 * Exact mirror inner eyeball opening of the normal shopkeeper's right eye across x = 448.
 */
internal fun ShopkeeperPathCache.buildNormalRightEyePath(sx: Float, sy: Float): Path {
    return rightEyeClip.apply {
        reset()
        moveTo(491f * sx, 399f * sy)
        cubicTo(504f * sx, 369f * sy, 551f * sx, 370f * sy, 560f * sx, 396f * sy)
        cubicTo(557f * sx, 410f * sy, 544f * sx, 421f * sy, 522f * sx, 421f * sy)
        cubicTo(499f * sx, 421f * sy, 488f * sx, 412f * sy, 491f * sx, 399f * sy)
        close()
    }
}

/**
 * Outer socket mask including the static upper eyelash (y=364..423) inside the glasses lens,
 * so when the eyelid descends it cleanly covers & replaces the static upper lash instead of
 * leaving a second frozen black arch above the closed eye.
 */
internal fun ShopkeeperPathCache.buildNormalLeftSocketPath(sx: Float, sy: Float): Path {
    return leftSocketClip.apply {
        reset()
        moveTo(328f * sx, 394f * sy)
        cubicTo(339f * sx, 363f * sy, 394f * sx, 362f * sy, 409f * sx, 400f * sy)
        cubicTo(410f * sx, 414f * sy, 398f * sx, 423f * sy, 374f * sx, 423f * sy)
        cubicTo(349f * sx, 423f * sy, 333f * sx, 411f * sy, 328f * sx, 394f * sy)
        close()
    }
}

internal fun ShopkeeperPathCache.buildNormalRightSocketPath(sx: Float, sy: Float): Path {
    return rightSocketClip.apply {
        reset()
        moveTo(487f * sx, 400f * sy)
        cubicTo(502f * sx, 362f * sy, 557f * sx, 363f * sy, 568f * sx, 394f * sy)
        cubicTo(563f * sx, 411f * sy, 547f * sx, 423f * sy, 522f * sx, 423f * sy)
        cubicTo(498f * sx, 423f * sy, 486f * sx, 414f * sy, 487f * sx, 400f * sy)
        close()
    }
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

internal fun createAmbientMotes(): List<AmbientMote> {
    val rng = Random(42077)
    val count = 20
    val palette = listOf(
        Color(0xFFFFE4A8),
        Color(0xFFE7D9FF),
        Color(0xFFB3C4FF),
        Color(0xFFD2A8FF)
    )

    return List(count) { i ->
        val side = if (i % 2 == 0) rng.nextFloat() * 0.25f else 0.75f + rng.nextFloat() * 0.25f
        val topBand = i % 5 == 0
        val bx = if (topBand) 0.14f + rng.nextFloat() * 0.72f else side
        val by = if (topBand) 0.04f + rng.nextFloat() * 0.14f else rng.nextFloat()
        AmbientMote(
            baseX = bx,
            baseY = by,
            radius = 1.2f + rng.nextFloat() * 2.2f,
            speed = 0.020f + rng.nextFloat() * 0.032f,
            phase = rng.nextFloat() * (2f * PI.toFloat()),
            driftAmp = 0.010f + rng.nextFloat() * 0.020f,
            isStar = i % 3 == 0,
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
    return List(16) { i ->
        val angle = (i / 16f) * 2f * PI.toFloat() + (rng.nextFloat() - 0.5f) * 0.22f
        val speed = 0.09f + rng.nextFloat() * 0.14f
        val ox = if (i % 2 == 0) 0.18f + rng.nextFloat() * 0.14f else 0.68f + rng.nextFloat() * 0.14f
        val oy = 0.56f + rng.nextFloat() * 0.28f
        BurstSpark(
            originX = ox,
            originY = oy,
            vx = cos(angle) * speed * 0.65f,
            vy = -0.14f - rng.nextFloat() * 0.18f,
            radius = 2.8f + rng.nextFloat() * 4.0f,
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
 * Soft warm amber & lavender lantern light pools matching the cosmic shop interior background.
 */
internal fun DrawScope.drawShopLanternAmbience(
    w: Float,
    h: Float,
    breath01: Float,
    isPeeved: Boolean
) {
    val sway = 0.5f + 0.5f * breath01
    val leftColor = if (isPeeved) Color(0xFFBA68FF) else Color(0xFFFFC978)
    val rightColor = Color(0xFFBE96FF)
    val leftAlpha = 0.14f + 0.04f * sway
    val rightAlpha = 0.12f + 0.04f * sway

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(leftColor.copy(alpha = leftAlpha), Color.Transparent),
            center = Offset(w * 0.08f, h * 0.06f),
            radius = w * 0.72f
        ),
        radius = w * 0.72f,
        center = Offset(w * 0.08f, h * 0.06f),
        blendMode = BlendMode.Plus
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(rightColor.copy(alpha = rightAlpha), Color.Transparent),
            center = Offset(w * 0.92f, h * 0.08f),
            radius = w * 0.68f
        ),
        radius = w * 0.68f,
        center = Offset(w * 0.92f, h * 0.08f),
        blendMode = BlendMode.Plus
    )
}

/**
 * Draws slowly drifting dust motes/sparkles in warm lantern light.
 */
internal fun DrawScope.drawAmbientMotes(
    w: Float,
    h: Float,
    timeSec: Float,
    motes: List<AmbientMote>,
    cache: ShopkeeperPathCache
) {
    val sx = w / 896f
    for (i in motes.indices) {
        val m = motes[i]
        val yProgress = (m.baseY - timeSec * m.speed) % 1f
        val ny = if (yProgress < 0f) yProgress + 1f else yProgress
        val nx = (m.baseX + sin(timeSec * 0.65f + m.phase) * m.driftAmp)
            .coerceIn(0.02f, 0.98f)
        val twinkle = 0.5f + 0.5f * sin(timeSec * 1.4f + m.phase * 1.7f)
        val edgeFade = when {
            ny < 0.09f -> ny / 0.09f
            ny > 0.90f -> (1f - ny) / 0.10f
            else -> 1f
        }
        val alpha = (0.16f + 0.52f * twinkle) * edgeFade
        if (alpha <= 0.02f) continue

        val cx = nx * w
        val cy = ny * h
        val r = m.radius * sx * (0.88f + 0.22f * twinkle)

        if (m.isStar) {
            drawCircle(
                color = m.tint,
                radius = r * 2.2f,
                center = Offset(cx, cy),
                alpha = alpha * 0.14f,
                blendMode = BlendMode.Plus
            )
            drawFourPointStar(
                center = Offset(cx, cy),
                radius = r * 1.9f,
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
 * Draws gentle rising stardust/shimmer reacting to purchases, equips, or greetings.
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
    val inv = 1f - progress
    val easeOut = 1f - inv * inv * inv
    val fadeIn = (progress / 0.18f).coerceIn(0f, 1f)
    val fadeOut = (1f - progress) * (1f - progress * 0.35f)
    val envelope = fadeIn * fadeOut

    val (c1, c2) = when (reaction) {
        ShopkeeperReaction.PURCHASE -> Color(0xFFFFD86E) to Color(0xFFE8C0FF)
        ShopkeeperReaction.EQUIP -> Color(0xFF7BE3FF) to Color(0xFFCBB2FF)
        ShopkeeperReaction.GREET -> Color(0xFFFFE5A5) to Color(0xFFD5BEFF)
        else -> return
    }

    for (i in sparks.indices) {
        val sp = sparks[i]
        val cx = (sp.originX + sp.vx * easeOut) * w
        val cy = (sp.originY + sp.vy * easeOut) * h
        val col = if (sp.colorOffset > 0.48f) c1 else c2
        val r = sp.radius * sx * (0.9f + 0.15f * sin(progress * PI.toFloat()))
        val alpha = (envelope * (if (reaction == ShopkeeperReaction.GREET) 0.50f else 0.85f)).coerceIn(0f, 1f)

        drawCircle(
            color = col,
            radius = r * 2.1f,
            center = Offset(cx, cy),
            alpha = alpha * 0.24f,
            blendMode = BlendMode.Plus
        )
        if (sp.isStar) {
            drawFourPointStar(
                center = Offset(cx, cy),
                radius = r * 1.9f,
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
 * Draws crisp vector-matched eyes over 100% PURE CRISP WHITE sclera (#FFFFFF) on every frame —
 * completely eliminating the JPG's bluish-lavender sclera shading, jagged JPG edges, and clipped
 * eyelash slices during gaze shifts.
 */
internal fun DrawScope.drawNormalCleanEyes(
    w: Float,
    h: Float,
    gazeX: Float,
    gazeY: Float,
    cache: ShopkeeperPathCache
) {
    val sx = w / 896f
    val sy = h / 1200f
    val dx = (gazeX.coerceIn(-1f, 1f) * 6.5f) * sx
    val dy = (gazeY.coerceIn(-1f, 1f) * 3.0f) * sy

    // Left eye (viewer's left)
    val leftEyeClip = cache.buildNormalLeftEyePath(sx, sy)
    clipPath(leftEyeClip) {
        drawRect(
            color = Color.White,
            topLeft = Offset(332f * sx, 366f * sy),
            size = Size(80f * sx, 60f * sy)
        )
        drawNormalIris(
            cx = 379.5f * sx + dx,
            cy = 396.5f * sy + dy,
            rx = 20.0f * sx,
            ry = 22.0f * sy,
            sx = sx,
            cache = cache
        )
    }

    // Right eye (viewer's right, exact mirror across x = 448)
    val rightEyeClip = cache.buildNormalRightEyePath(sx, sy)
    clipPath(rightEyeClip) {
        drawRect(
            color = Color.White,
            topLeft = Offset(484f * sx, 366f * sy),
            size = Size(80f * sx, 60f * sy)
        )
        drawNormalIris(
            cx = 516.5f * sx + dx,
            cy = 396.5f * sy + dy,
            rx = 20.0f * sx,
            ry = 22.0f * sy,
            sx = sx,
            cache = cache
        )
    }
}

private fun DrawScope.drawNormalIris(
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float,
    sx: Float,
    cache: ShopkeeperPathCache
) {
    val irisPath = cache.irisPath.apply {
        reset()
        addOval(Rect(cx - rx, cy - ry, cx + rx, cy + ry))
    }
    drawPath(
        path = irisPath,
        brush = Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to Color(0xFF284890),
                0.48f to Color(0xFF4C83D4),
                1.0f to Color(0xFF88CBFA)
            ),
            startY = cy - ry,
            endY = cy + ry
        )
    )
    // Dark navy outer limbal ring
    drawPath(
        path = irisPath,
        color = Color(0xFF0A1638),
        style = Stroke(width = (2.4f * sx).coerceAtLeast(1.0f))
    )

    // Midnight pupil
    val pupilRx = rx * 0.46f
    val pupilRy = ry * 0.46f
    val pupilY = cy - ry * 0.06f
    val pupilPath = cache.pupilPath.apply {
        reset()
        addOval(Rect(cx - pupilRx, pupilY - pupilRy, cx + pupilRx, pupilY + pupilRy))
    }
    drawPath(path = pupilPath, color = Color(0xFF101B3E))

    // Signature crisp white specular highlights (consistent upper-left illumination)
    drawCircle(
        color = Color.White,
        radius = (4.6f * sx).coerceAtLeast(1.6f),
        center = Offset(cx - rx * 0.46f, cy - ry * 0.42f)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.85f),
        radius = (1.9f * sx).coerceAtLeast(0.8f),
        center = Offset(cx + rx * 0.34f, cy + ry * 0.38f)
    )
}

/**
 * Diagonal soft light sheen gliding across both round glasses lenses.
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
    val alpha = (sin(sweep * PI.toFloat()) * 0.24f).coerceIn(0f, 0.24f)
    if (alpha <= 0.01f) return

    val offset = (sweep - 0.5f) * 165f * sx
    val bandW = 22f * sx

    val leftLens = cache.leftLensClip.apply {
        reset()
        addOval(Rect(307f * sx, 338f * sy, 418f * sx, 443f * sy))
    }
    clipPath(leftLens) {
        val cx = 362f * sx + offset
        val p = cache.glintPath.apply {
            reset()
            moveTo(cx - bandW, 332f * sy)
            lineTo(cx + bandW * 0.5f, 332f * sy)
            lineTo(cx - bandW * 0.8f, 450f * sy)
            lineTo(cx - bandW * 2.3f, 450f * sy)
            close()
        }
        drawPath(path = p, color = Color(0xFFFFFBF2).copy(alpha = alpha), blendMode = BlendMode.Plus)
        drawLine(
            color = Color.White.copy(alpha = alpha * 0.72f),
            start = Offset(cx + bandW * 0.85f, 332f * sy),
            end = Offset(cx - bandW * 0.45f, 450f * sy),
            strokeWidth = (3.8f * sx).coerceAtLeast(1.4f),
            blendMode = BlendMode.Plus
        )
    }

    val rightLens = cache.rightLensClip.apply {
        reset()
        addOval(Rect(478f * sx, 338f * sy, 589f * sx, 443f * sy))
    }
    clipPath(rightLens) {
        val cx = 534f * sx + offset
        val p = cache.glintPath.apply {
            reset()
            moveTo(cx - bandW, 332f * sy)
            lineTo(cx + bandW * 0.5f, 332f * sy)
            lineTo(cx - bandW * 0.8f, 450f * sy)
            lineTo(cx - bandW * 2.3f, 450f * sy)
            close()
        }
        drawPath(path = p, color = Color(0xFFFFFBF2).copy(alpha = alpha), blendMode = BlendMode.Plus)
        drawLine(
            color = Color.White.copy(alpha = alpha * 0.72f),
            start = Offset(cx + bandW * 0.85f, 332f * sy),
            end = Offset(cx - bandW * 0.45f, 450f * sy),
            strokeWidth = (3.8f * sx).coerceAtLeast(1.4f),
            blendMode = BlendMode.Plus
        )
    }
}

/**
 * Sleek dark-walnut and antique-brass cosmic shop counter edge anchored cleanly across the bottom
 * so the shopkeeper's paws stay clearly visible right behind the brass trim.
 */
internal fun DrawScope.drawShopCounterLedge(
    w: Float,
    h: Float,
    breath01: Float,
    isPeeved: Boolean,
    purchaseGlow: Float
) {
    val counterH = h * 0.036f
    val topY = h - counterH
    val rimColor = when {
        purchaseGlow > 0.05f -> Color(0xFFFFD97D)
        isPeeved -> Color(0xFF9F62DF)
        else -> Color(0xFFD3A86C)
    }
    val glowAlpha = (0.12f + 0.04f * breath01 + purchaseGlow * 0.25f).coerceIn(0f, 0.42f)

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, rimColor.copy(alpha = glowAlpha)),
            startY = topY - h * 0.075f,
            endY = topY
        ),
        topLeft = Offset(0f, topY - h * 0.075f),
        size = Size(w, h * 0.075f)
    )

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF392638), Color(0xFF1A101E)),
            startY = topY,
            endY = h
        ),
        topLeft = Offset(0f, topY),
        size = Size(w, counterH)
    )

    drawLine(
        brush = Brush.horizontalGradient(
            colors = listOf(
                rimColor.copy(alpha = 0.26f),
                rimColor.copy(alpha = 0.85f + purchaseGlow * 0.15f),
                rimColor.copy(alpha = 0.26f)
            )
        ),
        start = Offset(0f, topY + 1f),
        end = Offset(w, topY + 1f),
        strokeWidth = (h * 0.0042f).coerceAtLeast(1.4f)
    )

    val plateW = w * 0.18f
    val plateH = counterH * 0.36f
    val plateX = (w - plateW) / 2f
    val plateY = topY + (counterH - plateH) / 2f + 1f
    drawRoundRect(
        color = rimColor.copy(alpha = 0.22f + purchaseGlow * 0.22f),
        topLeft = Offset(plateX, plateY),
        size = Size(plateW, plateH),
        cornerRadius = CornerRadius(plateH / 2f, plateH / 2f)
    )
    drawRoundRect(
        color = rimColor.copy(alpha = 0.65f),
        topLeft = Offset(plateX, plateY),
        size = Size(plateW, plateH),
        cornerRadius = CornerRadius(plateH / 2f, plateH / 2f),
        style = Stroke(width = 1.0f)
    )
}

/**
 * Idle animation of him resting his cheek in his left paw and gently tapping the counter bored
 * with his right hand's claws in a realistic rhythmic sequence.
 */
internal fun DrawScope.drawShopkeeperIdleBoredPose(
    w: Float,
    h: Float,
    idleProgress: Float,
    timeSec: Float,
    cache: ShopkeeperPathCache
) {
    if (idleProgress <= 0.01f) return
    val sx = w / 896f
    val sy = h / 1200f
    val ink = Color(0xFF1E1035)
    val inkW = (2.2f * sx).coerceAtLeast(1.2f)

    // Palette matching the nekodragon's lavender/lilac coat
    val furTop = Color(0xFFB4A4EE)
    val furMid = Color(0xFF8F7DCB)
    val furShadow = Color(0xFF6553A2)
    val pawPadPink = Color(0xFFE0AEC9)

    // 1. LEFT ARM & PAW PROPPING JAW/CHEEK (viewer's left: x ~ 290..370, y ~ 460..660)
    // Soft shadow under jaw from propping paw
    drawCircle(
        color = Color(0xFF382352).copy(alpha = 0.32f * idleProgress),
        radius = 28f * sx,
        center = Offset(348f * sx, 495f * sy)
    )

    val armPath = cache.propArmPath.apply {
        reset()
        moveTo(246f * sx, 680f * sy)
        cubicTo(260f * sx, 580f * sy, 305f * sx, 520f * sy, 342f * sx, 492f * sy)
        lineTo(368f * sx, 502f * sy)
        cubicTo(342f * sx, 545f * sy, 302f * sx, 615f * sy, 290f * sx, 690f * sy)
        close()
    }
    drawPath(
        path = armPath,
        brush = Brush.linearGradient(
            colors = listOf(furTop, furMid, furShadow),
            start = Offset(340f * sx, 490f * sy),
            end = Offset(250f * sx, 680f * sy)
        ),
        alpha = idleProgress
    )
    drawPath(path = armPath, color = ink, style = Stroke(width = inkW, cap = StrokeCap.Round), alpha = idleProgress)

    // Curled paw propping cheek
    val pawPath = cache.propPawPath.apply {
        reset()
        // Wrist base
        moveTo(340f * sx, 500f * sy)
        // Back of hand curving around jaw
        cubicTo(320f * sx, 492f * sy, 312f * sx, 468f * sy, 332f * sx, 456f * sy)
        // Fingers curled along cheek
        cubicTo(348f * sx, 448f * sy, 368f * sx, 452f * sy, 372f * sx, 472f * sy)
        // Thumb resting under chin
        cubicTo(376f * sx, 488f * sy, 362f * sx, 510f * sy, 345f * sx, 506f * sy)
        close()
    }
    drawPath(
        path = pawPath,
        brush = Brush.verticalGradient(
            colors = listOf(furTop, furMid),
            startY = 448f * sy,
            endY = 512f * sy
        ),
        alpha = idleProgress
    )
    drawPath(path = pawPath, color = ink, style = Stroke(width = inkW, cap = StrokeCap.Round), alpha = idleProgress)

    // Finger separation creases & cute paw pad hint
    drawLine(
        color = ink,
        start = Offset(344f * sx, 452f * sy),
        end = Offset(348f * sx, 475f * sy),
        strokeWidth = inkW * 0.8f,
        alpha = idleProgress
    )
    drawLine(
        color = ink,
        start = Offset(358f * sx, 454f * sy),
        end = Offset(362f * sx, 478f * sy),
        strokeWidth = inkW * 0.8f,
        alpha = idleProgress
    )
    drawCircle(
        color = pawPadPink.copy(alpha = 0.55f * idleProgress),
        radius = 5.5f * sx,
        center = Offset(342f * sx, 484f * sy)
    )

    // 2. RIGHT PAW ON COUNTER LEDGE WITH 4 RHYTHMICALLY TAPPING CLAWS
    val counterH = h * 0.036f
    val topY = h - counterH

    // Wrist / arm resting forward on counter
    val tapArm = cache.tapArmPath.apply {
        reset()
        moveTo(618f * sx, topY - 74f * sy)
        cubicTo(600f * sx, topY - 44f * sy, 574f * sx, topY - 22f * sy, 545f * sx, topY - 8f * sy)
        lineTo(584f * sx, topY + 4f * sy)
        cubicTo(612f * sx, topY - 14f * sy, 638f * sx, topY - 38f * sy, 650f * sx, topY - 68f * sy)
        close()
    }
    drawPath(
        path = tapArm,
        brush = Brush.verticalGradient(
            colors = listOf(furMid, furShadow),
            startY = topY - 74f * sy,
            endY = topY + 4f * sy
        ),
        alpha = idleProgress
    )
    drawPath(path = tapArm, color = ink, style = Stroke(width = inkW, cap = StrokeCap.Round), alpha = idleProgress)

    // Tapping cycle over 2.2 seconds:
    // 4 fingers tap in sequence: Pinky (F4), Ring (F3), Middle (F2), Index (F1)
    val cycle = ((timeSec * 2.2f) % 2.4f)
    val tapLifts = FloatArray(4)
    val tapRipples = FloatArray(4)

    val fingerSlots = arrayOf(0.00f to 0.20f, 0.16f to 0.36f, 0.32f to 0.52f, 0.48f to 0.68f)
    for (i in 0..3) {
        val (st, en) = fingerSlots[i]
        if (cycle in st..en) {
            val norm = (cycle - st) / (en - st)
            tapLifts[i] = sin(norm * PI.toFloat()) * 6.5f * sy
        }
        val strikeTime = st + (en - st) * 0.85f
        if (cycle >= strikeTime && cycle <= strikeTime + 0.35f) {
            tapRipples[i] = 1f - ((cycle - strikeTime) / 0.35f)
        }
    }

    val fingerX = floatArrayOf(522f, 538f, 554f, 570f)
    val fingerLengths = floatArrayOf(22f, 26f, 25f, 20f)

    for (i in 0..3) {
        val fx = fingerX[i] * sx
        val baseFy = topY - 6f * sy
        val tipFy = topY + 2f * sy - tapLifts[i]
        val fLen = fingerLengths[i] * sy

        val fPath = cache.handPath.apply {
            reset()
            moveTo(fx - 6f * sx, baseFy - fLen * 0.4f)
            cubicTo(fx - 7f * sx, tipFy - 6f * sy, fx - 5f * sx, tipFy, fx, tipFy + 2f * sy)
            cubicTo(fx + 5f * sx, tipFy, fx + 7f * sx, tipFy - 6f * sy, fx + 6f * sx, baseFy - fLen * 0.4f)
            close()
        }
        drawPath(
            path = fPath,
            brush = Brush.verticalGradient(
                colors = listOf(furTop, furMid),
                startY = baseFy - fLen,
                endY = tipFy + 2f * sy
            ),
            alpha = idleProgress
        )
        drawPath(path = fPath, color = ink, style = Stroke(width = inkW * 0.85f, cap = StrokeCap.Round), alpha = idleProgress)

        // Cute dark claw tip
        drawCircle(
            color = ink,
            radius = 1.6f * sx,
            center = Offset(fx, tipFy + 1f * sy),
            alpha = idleProgress
        )

        // Golden counter tap ripple
        if (tapRipples[i] > 0.05f) {
            val ripR = (6f + (1f - tapRipples[i]) * 14f) * sx
            val ripAlpha = tapRipples[i] * 0.55f * idleProgress
            drawCircle(
                color = Color(0xFFFFDF74).copy(alpha = ripAlpha),
                radius = ripR,
                center = Offset(fx, topY + 1f * sy),
                style = Stroke(width = 1.2f)
            )
        }
    }
}

/**
 * Action: "* The shopkeeper folds their arms."
 */
internal fun DrawScope.drawActionFoldedArms(
    w: Float,
    h: Float,
    progress: Float,
    cache: ShopkeeperPathCache
) {
    if (progress <= 0.01f) return
    val sx = w / 896f
    val sy = h / 1200f
    val ink = Color(0xFF1E1035)
    val inkW = (2.2f * sx).coerceAtLeast(1.2f)
    val furTop = Color(0xFFB4A4EE)
    val furMid = Color(0xFF8F7DCB)
    val furShadow = Color(0xFF6553A2)

    val p = progress.coerceIn(0f, 1f)
    val ease = sin(p * (PI.toFloat() * 0.5f))
    val yOff = (1f - ease) * 45f * sy

    // Shadow cast on chest
    drawOval(
        color = Color(0xFF26153E).copy(alpha = 0.35f * ease),
        topLeft = Offset(310f * sx, (585f + yOff) * sy),
        size = Size(276f * sx, 45f * sy)
    )

    // Left folded arm (underneath)
    val leftFold = cache.foldedLeftPath.apply {
        reset()
        moveTo(280f * sx, (620f + yOff) * sy)
        cubicTo(330f * sx, (640f + yOff) * sy, 450f * sx, (635f + yOff) * sy, 510f * sx, (605f + yOff) * sy)
        cubicTo(522f * sx, (595f + yOff) * sy, 516f * sx, (580f + yOff) * sy, 502f * sx, (582f + yOff) * sy)
        cubicTo(440f * sx, (605f + yOff) * sy, 340f * sx, (600f + yOff) * sy, 300f * sx, (575f + yOff) * sy)
        close()
    }
    drawPath(
        path = leftFold,
        brush = Brush.linearGradient(
            colors = listOf(furMid, furShadow),
            start = Offset(280f * sx, 600f * sy),
            end = Offset(510f * sx, 620f * sy)
        ),
        alpha = ease
    )
    drawPath(path = leftFold, color = ink, style = Stroke(width = inkW, cap = StrokeCap.Round), alpha = ease)

    // Right folded arm (overtop)
    val rightFold = cache.foldedRightPath.apply {
        reset()
        moveTo(616f * sx, (620f + yOff) * sy)
        cubicTo(560f * sx, (645f + yOff) * sy, 440f * sx, (645f + yOff) * sy, 380f * sx, (605f + yOff) * sy)
        cubicTo(368f * sx, (595f + yOff) * sy, 376f * sx, (578f + yOff) * sy, 392f * sx, (580f + yOff) * sy)
        cubicTo(455f * sx, (612f + yOff) * sy, 555f * sx, (608f + yOff) * sy, 596f * sx, (575f + yOff) * sy)
        close()
    }
    drawPath(
        path = rightFold,
        brush = Brush.linearGradient(
            colors = listOf(furTop, furMid),
            start = Offset(596f * sx, 580f * sy),
            end = Offset(380f * sx, 620f * sy)
        ),
        alpha = ease
    )
    drawPath(path = rightFold, color = ink, style = Stroke(width = inkW, cap = StrokeCap.Round), alpha = ease)
}

/**
 * Action: "* The shopkeeper straightens a few things on the stand."
 */
internal fun DrawScope.drawActionStraightenStand(
    w: Float,
    h: Float,
    progress: Float,
    timeSec: Float,
    cache: ShopkeeperPathCache
) {
    if (progress <= 0.01f) return
    val sx = w / 896f
    val sy = h / 1200f
    val ink = Color(0xFF1E1035)
    val inkW = (2.2f * sx).coerceAtLeast(1.2f)
    val furTop = Color(0xFFB4A4EE)
    val furMid = Color(0xFF8F7DCB)

    // Bottle position on right shop shelf
    val bx = 745f * sx
    val by = 540f * sy
    val bottleW = 28f * sx
    val bottleH = 46f * sy

    // Stand shelf ledge
    drawRoundRect(
        color = Color(0xFF321E42),
        topLeft = Offset(bx - 18f * sx, by + bottleH),
        size = Size(bottleW + 36f * sx, 10f * sy),
        cornerRadius = CornerRadius(4f * sx, 4f * sy),
        alpha = progress
    )

    // Little cosmic star potion bottle
    val bottleTilt = if (progress in 0.35f..0.75f) sin(timeSec * 14f) * 4f else 0f
    val bPath = cache.bottlePath.apply {
        reset()
        moveTo(bx, by + bottleH)
        lineTo(bx + bottleW, by + bottleH)
        lineTo(bx + bottleW, by + bottleH * 0.45f)
        cubicTo(bx + bottleW, by + bottleH * 0.2f, bx + bottleW * 0.7f, by + bottleH * 0.15f, bx + bottleW * 0.65f, by + bottleH * 0.1f)
        lineTo(bx + bottleW * 0.65f, by)
        lineTo(bx + bottleW * 0.35f, by)
        lineTo(bx + bottleW * 0.35f, by + bottleH * 0.1f)
        cubicTo(bx + bottleW * 0.3f, by + bottleH * 0.15f, bx, by + bottleH * 0.2f, bx, by + bottleH * 0.45f)
        close()
    }
    drawPath(
        path = bPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF8CE4FF).copy(alpha = 0.85f), Color(0xFF5B78EE).copy(alpha = 0.85f)),
            startY = by,
            endY = by + bottleH
        ),
        alpha = progress
    )
    drawPath(path = bPath, color = ink, style = Stroke(width = 1.4f), alpha = progress)

    // Star cork on top
    drawCircle(
        color = Color(0xFFFFE072),
        radius = 4f * sx,
        center = Offset(bx + bottleW * 0.5f, by - 3f * sy),
        alpha = progress
    )

    // Paw extending over to straighten the bottle (progress 0.25..0.85)
    val reach = (sin(progress * PI.toFloat()) * 1.1f).coerceIn(0f, 1f)
    if (reach > 0.05f) {
        val targetX = bx + bottleW * 0.5f + (sin(timeSec * 14f) * 3f * sx)
        val targetY = by + bottleH * 0.4f
        val startX = 640f * sx
        val startY = 660f * sy

        val armPath = cache.gestureArmPath.apply {
            reset()
            moveTo(startX, startY)
            cubicTo(startX + 40f * sx, startY - 60f * sy, targetX - 40f * sx, targetY + 30f * sy, targetX, targetY)
            cubicTo(targetX + 16f * sx, targetY - 14f * sy, targetX + 8f * sx, targetY - 26f * sy, targetX - 10f * sx, targetY - 18f * sy)
            cubicTo(targetX - 25f * sx, targetY + 10f * sy, startX + 10f * sx, startY - 70f * sy, startX - 25f * sx, startY - 15f * sy)
            close()
        }
        drawPath(
            path = armPath,
            brush = Brush.linearGradient(
                colors = listOf(furTop, furMid),
                start = Offset(startX, startY),
                end = Offset(targetX, targetY)
            ),
            alpha = reach
        )
        drawPath(path = armPath, color = ink, style = Stroke(width = inkW, cap = StrokeCap.Round), alpha = reach)

        // Sparkle glint on bottle when straightened
        if (progress > 0.6f) {
            drawFourPointStar(
                center = Offset(bx + bottleW * 0.85f, by + 4f * sy),
                radius = 7f * sx,
                color = Color.White,
                alpha = reach,
                path = cache.sparklePath
            )
        }
    }
}

/**
 * Action: "* The shopkeeper sighs."
 * Renders an expressive, soft translucent dream sigh puff drifting from mouth.
 */
internal fun DrawScope.drawActionSighPuff(
    w: Float,
    h: Float,
    progress: Float,
    cache: ShopkeeperPathCache
) {
    if (progress < 0.38f) return
    val sx = w / 896f
    val sy = h / 1200f
    val norm = ((progress - 0.38f) / 0.62f).coerceIn(0f, 1f)
    val alpha = (sin(norm * PI.toFloat()) * 0.62f).coerceIn(0f, 0.62f)
    if (alpha <= 0.02f) return

    val startX = 415f * sx
    val startY = 502f * sy
    val driftX = -norm * 75f * sx
    val driftY = -norm * 55f * sy
    val scale = 0.6f + norm * 0.9f

    val cloudCol = Color(0xFFF3EDFF).copy(alpha = alpha)
    val inkCol = Color(0xFF2E1C48).copy(alpha = alpha * 0.7f)

    val cx = startX + driftX
    val cy = startY + driftY

    // 3 connected soft puff circles forming an anime sigh puff
    drawCircle(color = cloudCol, radius = 9f * sx * scale, center = Offset(cx, cy))
    drawCircle(color = inkCol, radius = 9f * sx * scale, center = Offset(cx, cy), style = Stroke(width = 1.2f))

    drawCircle(color = cloudCol, radius = 13f * sx * scale, center = Offset(cx - 10f * sx * scale, cy - 6f * sy * scale))
    drawCircle(color = inkCol, radius = 13f * sx * scale, center = Offset(cx - 10f * sx * scale, cy - 6f * sy * scale), style = Stroke(width = 1.2f))

    drawCircle(color = cloudCol, radius = 8f * sx * scale, center = Offset(cx + 9f * sx * scale, cy - 3f * sy * scale))
    drawCircle(color = inkCol, radius = 8f * sx * scale, center = Offset(cx + 9f * sx * scale, cy - 3f * sy * scale), style = Stroke(width = 1.2f))

    // Tiny trailing puff
    drawCircle(color = cloudCol, radius = 4f * sx * scale, center = Offset(cx + 20f * sx * scale, cy + 4f * sy * scale))
}

/**
 * Action: "* The shopkeeper gestures toward the theme."
 */
internal fun DrawScope.drawActionGesturesTheme(
    w: Float,
    h: Float,
    progress: Float,
    timeSec: Float,
    cache: ShopkeeperPathCache
) {
    if (progress <= 0.01f) return
    val sx = w / 896f
    val sy = h / 1200f
    val ink = Color(0xFF1E1035)
    val inkW = (2.2f * sx).coerceAtLeast(1.2f)
    val furTop = Color(0xFFB4A4EE)
    val furMid = Color(0xFF8F7DCB)

    val sweep = (sin(progress * PI.toFloat()) * 1.15f).coerceIn(0f, 1f)
    if (sweep <= 0.02f) return

    val targetX = 660f * sx
    val targetY = 520f * sy
    val startX = 570f * sx
    val startY = 680f * sy

    val armPath = cache.gestureArmPath.apply {
        reset()
        moveTo(startX, startY)
        cubicTo(startX + 30f * sx, startY - 80f * sy, targetX - 50f * sx, targetY + 40f * sy, targetX, targetY)
        // Open upturned palm
        cubicTo(targetX + 30f * sx, targetY - 10f * sy, targetX + 40f * sx, targetY - 30f * sy, targetX + 10f * sx, targetY - 26f * sy)
        cubicTo(targetX - 25f * sx, targetY - 10f * sy, startX + 15f * sx, startY - 95f * sy, startX - 25f * sx, startY - 25f * sy)
        close()
    }
    drawPath(
        path = armPath,
        brush = Brush.linearGradient(
            colors = listOf(furTop, furMid),
            start = Offset(startX, startY),
            end = Offset(targetX, targetY)
        ),
        alpha = sweep
    )
    drawPath(path = armPath, color = ink, style = Stroke(width = inkW, cap = StrokeCap.Round), alpha = sweep)

    // Rising stardust swirls off fingertips
    val starColor = Color(0xFFFFE072)
    for (i in 0..4) {
        val sOff = (timeSec * 1.8f + i * 0.4f) % 1f
        val stX = targetX + 24f * sx + sOff * 55f * sx
        val stY = targetY - 10f * sy - sOff * 40f * sy
        val stAlpha = (sin(sOff * PI.toFloat()) * sweep * 0.85f).coerceIn(0f, 1f)
        if (stAlpha > 0.05f) {
            drawFourPointStar(
                center = Offset(stX, stY),
                radius = (5f + i * 1.2f) * sx,
                color = starColor,
                alpha = stAlpha,
                path = cache.sparklePath
            )
        }
    }
}

/**
 * Action: "* The shopkeeper hands over the theme."
 */
internal fun DrawScope.drawActionHandsOverTheme(
    w: Float,
    h: Float,
    progress: Float,
    cache: ShopkeeperPathCache
) {
    if (progress <= 0.01f) return
    val sx = w / 896f
    val sy = h / 1200f
    val ink = Color(0xFF1E1035)
    val inkW = (2.2f * sx).coerceAtLeast(1.2f)
    val furTop = Color(0xFFB4A4EE)
    val furMid = Color(0xFF8F7DCB)

    val counterH = h * 0.036f
    val topY = h - counterH

    val p = (sin(progress * PI.toFloat()) * 1.15f).coerceIn(0f, 1f)
    if (p <= 0.02f) return

    val boxW = 54f * sx
    val boxH = 44f * sy
    val boxX = (w - boxW) * 0.5f
    val boxY = topY - boxH - (1f - p) * 35f * sy

    // Glowing halo behind gift box
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFDF74).copy(alpha = 0.55f * p), Color.Transparent),
            center = Offset(w * 0.5f, boxY + boxH * 0.5f),
            radius = boxW * 1.2f
        ),
        radius = boxW * 1.2f,
        center = Offset(w * 0.5f, boxY + boxH * 0.5f),
        blendMode = BlendMode.Plus
    )

    // Left and right paws holding the gift box
    val leftPaw = cache.handPath.apply {
        reset()
        moveTo(boxX - 16f * sx, boxY + boxH)
        cubicTo(boxX - 22f * sx, boxY + boxH * 0.3f, boxX - 4f * sx, boxY, boxX + 6f * sx, boxY + 4f * sy)
        lineTo(boxX + 2f * sx, boxY + boxH)
        close()
    }
    drawPath(path = leftPaw, brush = Brush.verticalGradient(listOf(furTop, furMid)), alpha = p)
    drawPath(path = leftPaw, color = ink, style = Stroke(width = inkW), alpha = p)

    val rightPaw = cache.giftBoxPath.apply {
        reset()
        moveTo(boxX + boxW + 16f * sx, boxY + boxH)
        cubicTo(boxX + boxW + 22f * sx, boxY + boxH * 0.3f, boxX + boxW + 4f * sx, boxY, boxX + boxW - 6f * sx, boxY + 4f * sy)
        lineTo(boxX + boxW - 2f * sx, boxY + boxH)
        close()
    }
    drawPath(path = rightPaw, brush = Brush.verticalGradient(listOf(furTop, furMid)), alpha = p)
    drawPath(path = rightPaw, color = ink, style = Stroke(width = inkW), alpha = p)

    // Glowing cosmic gift box with gold star ribbon
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF8B57F8), Color(0xFF49219A)),
            startY = boxY,
            endY = boxY + boxH
        ),
        topLeft = Offset(boxX, boxY),
        size = Size(boxW, boxH),
        cornerRadius = CornerRadius(8f * sx, 8f * sy),
        alpha = p
    )
    drawRoundRect(
        color = ink,
        topLeft = Offset(boxX, boxY),
        size = Size(boxW, boxH),
        cornerRadius = CornerRadius(8f * sx, 8f * sy),
        style = Stroke(width = inkW),
        alpha = p
    )

    // Gold ribbon cross
    drawRect(
        color = Color(0xFFFFDF74).copy(alpha = p),
        topLeft = Offset(boxX + boxW * 0.45f, boxY),
        size = Size(boxW * 0.1f, boxH)
    )
    drawRect(
        color = Color(0xFFFFDF74).copy(alpha = p),
        topLeft = Offset(boxX, boxY + boxH * 0.42f),
        size = Size(boxW, boxH * 0.16f)
    )

    // Star ribbon bow
    drawFourPointStar(
        center = Offset(boxX + boxW * 0.5f, boxY),
        radius = 11f * sx,
        color = Color(0xFFFFEE98),
        alpha = p,
        path = cache.sparklePath
    )
}

/**
 * Action: "* The shopkeeper smiles."
 * Draws rosy blush and happy sparkles.
 */
internal fun DrawScope.drawActionSmiles(
    w: Float,
    h: Float,
    progress: Float,
    cache: ShopkeeperPathCache
) {
    if (progress <= 0.01f) return
    val sx = w / 896f
    val sy = h / 1200f
    val ease = (sin(progress * PI.toFloat()) * 1.15f).coerceIn(0f, 1f)
    val blushAlpha = ease * 0.38f

    // Soft rosy anime cheek blush
    drawOval(
        color = Color(0xFFFF85A8).copy(alpha = blushAlpha),
        topLeft = Offset(318f * sx, 436f * sy),
        size = Size(42f * sx, 20f * sy)
    )
    drawOval(
        color = Color(0xFFFF85A8).copy(alpha = blushAlpha),
        topLeft = Offset(536f * sx, 436f * sy),
        size = Size(42f * sx, 20f * sy)
    )

    // Twinkling cheek sparkles
    drawFourPointStar(
        center = Offset(310f * sx, 430f * sy),
        radius = 6.5f * sx,
        color = Color.White,
        alpha = ease * 0.8f,
        path = cache.sparklePath
    )
    drawFourPointStar(
        center = Offset(586f * sx, 430f * sy),
        radius = 6.5f * sx,
        color = Color.White,
        alpha = ease * 0.8f,
        path = cache.sparklePath
    )
}

/**
 * Action: "* The shopkeeper looks at your Stardust."
 */
internal fun DrawScope.drawActionLooksAtStardust(
    w: Float,
    h: Float,
    progress: Float,
    cache: ShopkeeperPathCache
) {
    if (progress <= 0.01f) return
    val sx = w / 896f
    val sy = h / 1200f
    val ink = Color(0xFF1E1035)
    val inkW = (2.2f * sx).coerceAtLeast(1.2f)
    val furTop = Color(0xFFB4A4EE)
    val furMid = Color(0xFF8F7DCB)

    val p = (sin(progress * PI.toFloat()) * 1.15f).coerceIn(0f, 1f)
    if (p <= 0.02f) return

    val counterH = h * 0.036f
    val topY = h - counterH

    // Paw pointing toward the stardust coin plate
    val targetX = w * 0.42f
    val targetY = topY - 14f * sy
    val startX = w * 0.28f
    val startY = topY - 80f * sy

    val armPath = cache.pointArmPath.apply {
        reset()
        moveTo(startX, startY)
        cubicTo(startX + 10f * sx, startY + 30f * sy, targetX - 40f * sx, targetY - 20f * sy, targetX, targetY)
        lineTo(targetX + 12f * sx, targetY + 6f * sy)
        cubicTo(targetX - 20f * sx, targetY + 12f * sy, startX + 30f * sx, startY + 35f * sy, startX + 24f * sx, startY)
        close()
    }
    drawPath(
        path = armPath,
        brush = Brush.verticalGradient(listOf(furTop, furMid)),
        alpha = p
    )
    drawPath(path = armPath, color = ink, style = Stroke(width = inkW, cap = StrokeCap.Round), alpha = p)
}
