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
 * Action: "* The shopkeeper sighs."
 * Renders a soft, translucent dream sigh puff drifting gently from his mouth.
 */
internal fun DrawScope.drawActionSighPuff(
    w: Float,
    h: Float,
    progress: Float
) {
    if (progress < 0.25f) return
    val sx = w / 896f
    val sy = h / 1200f
    val norm = ((progress - 0.25f) / 0.75f).coerceIn(0f, 1f)
    val alpha = (sin(norm * PI.toFloat()) * 0.58f).coerceIn(0f, 0.58f)
    if (alpha <= 0.02f) return

    val startX = 415f * sx
    val startY = 496f * sy
    val driftX = -norm * 72f * sx
    val driftY = -norm * 54f * sy
    val scale = 0.62f + norm * 0.85f

    val cloudCol = Color(0xFFF3EDFF).copy(alpha = alpha)
    val inkCol = Color(0xFF2E1C48).copy(alpha = alpha * 0.55f)

    val cx = startX + driftX
    val cy = startY + driftY

    drawCircle(color = cloudCol, radius = 9f * sx * scale, center = Offset(cx, cy))
    drawCircle(color = inkCol, radius = 9f * sx * scale, center = Offset(cx, cy), style = Stroke(width = 1.2f))

    drawCircle(color = cloudCol, radius = 12.5f * sx * scale, center = Offset(cx - 10f * sx * scale, cy - 6f * sy * scale))
    drawCircle(color = inkCol, radius = 12.5f * sx * scale, center = Offset(cx - 10f * sx * scale, cy - 6f * sy * scale), style = Stroke(width = 1.2f))

    drawCircle(color = cloudCol, radius = 7.5f * sx * scale, center = Offset(cx + 9f * sx * scale, cy - 3f * sy * scale))
    drawCircle(color = inkCol, radius = 7.5f * sx * scale, center = Offset(cx + 9f * sx * scale, cy - 3f * sy * scale), style = Stroke(width = 1.2f))

    drawCircle(color = cloudCol, radius = 4f * sx * scale, center = Offset(cx + 19f * sx * scale, cy + 4f * sy * scale))
}

/**
 * Subtle rising stardust sparkles hovering above his real open upturned paw
 * in img_shopkeeper_gesture.jpg (viewer's right side, palm around x=775, y=675).
 */
internal fun DrawScope.drawGestureSparkles(
    w: Float,
    h: Float,
    timeSec: Float,
    intensity: Float,
    cache: ShopkeeperPathCache
) {
    if (intensity <= 0.02f) return
    val sx = w / 896f
    val sy = h / 1200f
    val starColor = Color(0xFFFFE58F)
    val lavender = Color(0xFFD6B8FF)
    for (i in 0..4) {
        val phase = (timeSec * 0.65f + i * 0.21f) % 1f
        val stX = (760f + sin(timeSec * 1.4f + i * 1.7f) * 26f + (i - 2) * 14f) * sx
        val stY = (650f - phase * 95f) * sy
        val stAlpha = (sin(phase * PI.toFloat()) * intensity * 0.78f).coerceIn(0f, 1f)
        if (stAlpha > 0.04f) {
            drawFourPointStar(
                center = Offset(stX, stY),
                radius = (4.8f + (i % 3) * 2.0f) * sx,
                color = if (i % 2 == 0) starColor else lavender,
                alpha = stAlpha,
                path = cache.sparklePath
            )
        }
    }
}

/**
 * Soft golden shimmer halo and rising sparkles around the real cosmic gift box
 * held in his own galaxy paws in img_shopkeeper_present.jpg (center around x=448, y=975).
 */
internal fun DrawScope.drawGiftBoxGlow(
    w: Float,
    h: Float,
    timeSec: Float,
    intensity: Float,
    cache: ShopkeeperPathCache
) {
    if (intensity <= 0.02f) return
    val sx = w / 896f
    val sy = h / 1200f
    val pulse = 0.85f + 0.15f * sin(timeSec * 2.2f)
    val center = Offset(448f * sx, 975f * sy)

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFDF74).copy(alpha = 0.34f * intensity * pulse), Color.Transparent),
            center = center,
            radius = 155f * sx
        ),
        radius = 155f * sx,
        center = center,
        blendMode = BlendMode.Plus
    )

    for (i in 0..5) {
        val phase = (timeSec * 0.55f + i * 0.17f) % 1f
        val stX = (448f + (i - 2.5f) * 34f + sin(timeSec * 1.1f + i) * 10f) * sx
        val stY = (915f - phase * 82f) * sy
        val stAlpha = (sin(phase * PI.toFloat()) * intensity * 0.82f).coerceIn(0f, 1f)
        if (stAlpha > 0.04f) {
            drawFourPointStar(
                center = Offset(stX, stY),
                radius = (4.5f + (i % 3) * 1.9f) * sx,
                color = if (i % 2 == 0) Color(0xFFFFF1A8) else Color(0xFFE0B8FF),
                alpha = stAlpha,
                path = cache.sparklePath
            )
        }
    }
}

/**
 * Action: "* The shopkeeper smiles."
 * Draws soft rosy cheek blush and subtle twinkling sparkles (no extra hands).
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
    val blushAlpha = ease * 0.34f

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

    drawFourPointStar(
        center = Offset(310f * sx, 430f * sy),
        radius = 6.5f * sx,
        color = Color.White,
        alpha = ease * 0.78f,
        path = cache.sparklePath
    )
    drawFourPointStar(
        center = Offset(586f * sx, 430f * sy),
        radius = 6.5f * sx,
        color = Color.White,
        alpha = ease * 0.78f,
        path = cache.sparklePath
    )
}

/**
 * Smooth eyelid blink strictly fitted inside the half-lidded eye openings of
 * img_shopkeeper_idle_bored (upperY=386f, #9181CA) and img_shopkeeper_arms_folded (upperY=383f, #8B80C4).
 * Leaves the painted resting half-lidded eyes 100% untouched when blink <= 0.02f.
 */
internal fun DrawScope.drawHalfLiddedBlink(
    w: Float,
    h: Float,
    blink: Float,
    upperY: Float,
    lidTopColor: Color,
    lidBottomColor: Color,
    cache: ShopkeeperPathCache
) {
    val t = blink.coerceIn(0f, 1f)
    if (t <= 0.02f) return
    val sx = w / 896f
    val sy = h / 1200f
    val ink = Color(0xFF0E0923)
    val bottomFade = ((t - 0.65f) / 0.35f).coerceIn(0f, 1f)
    val closedCenterY = 413f

    // Left eye (viewer's left, x=332..410)
    val leftSocket = cache.leftSocketClip.apply {
        reset()
        moveTo(332f * sx, (upperY + 2f) * sy)
        cubicTo(342f * sx, (upperY - 6f) * sy, 396f * sx, (upperY - 6f) * sy, 410f * sx, (upperY + 4f) * sy)
        cubicTo(410f * sx, 416f * sy, 397f * sx, 424f * sy, 372f * sx, 424f * sy)
        cubicTo(348f * sx, 424f * sy, 333f * sx, 414f * sy, 332f * sx, (upperY + 2f) * sy)
        close()
    }
    clipPath(leftSocket) {
        if (bottomFade > 0.01f) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(lidBottomColor, Color(0xFF8575BE)),
                    startY = 402f * sy,
                    endY = 425f * sy
                ),
                topLeft = Offset(330f * sx, 400f * sy),
                size = Size(84f * sx, 26f * sy),
                alpha = bottomFade
            )
        }
        val p0x = 333f * sx
        val p0y = lerpFloat(upperY + 2f, 408f, t) * sy
        val p1x = 348f * sx
        val p1y = lerpFloat(upperY - 2f, closedCenterY + 5f, t) * sy
        val p2x = 392f * sx
        val p2y = lerpFloat(upperY - 2f, closedCenterY + 5f, t) * sy
        val p3x = 409f * sx
        val p3y = lerpFloat(upperY + 4f, 410f, t) * sy

        val lid = cache.lidPath.apply {
            reset()
            moveTo(330f * sx, (upperY - 6f) * sy)
            lineTo(412f * sx, (upperY - 6f) * sy)
            lineTo(p3x, p3y)
            cubicTo(p2x, p2y, p1x, p1y, p0x, p0y)
            close()
        }
        drawPath(
            path = lid,
            brush = Brush.verticalGradient(
                colors = listOf(lidTopColor, lidBottomColor),
                startY = (upperY - 6f) * sy,
                endY = maxOf(p1y, p0y) + 2f * sy
            )
        )
        val lash = cache.lashPath.apply {
            reset()
            moveTo(p0x, p0y)
            cubicTo(p1x, p1y, p2x, p2y, p3x, p3y)
        }
        drawPath(
            path = lash,
            color = ink,
            style = Stroke(
                width = (lerpFloat(5.2f, 4.4f, t) * sx).coerceAtLeast(1.7f),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }

    // Right eye (exact mirror across x = 448)
    val rightSocket = cache.rightSocketClip.apply {
        reset()
        moveTo(486f * sx, (upperY + 4f) * sy)
        cubicTo(500f * sx, (upperY - 6f) * sy, 554f * sx, (upperY - 6f) * sy, 564f * sx, (upperY + 2f) * sy)
        cubicTo(563f * sx, 414f * sy, 548f * sx, 424f * sy, 524f * sx, 424f * sy)
        cubicTo(499f * sx, 424f * sy, 486f * sx, 416f * sy, 486f * sx, (upperY + 4f) * sy)
        close()
    }
    clipPath(rightSocket) {
        if (bottomFade > 0.01f) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(lidBottomColor, Color(0xFF8575BE)),
                    startY = 402f * sy,
                    endY = 425f * sy
                ),
                topLeft = Offset(484f * sx, 400f * sy),
                size = Size(84f * sx, 26f * sy),
                alpha = bottomFade
            )
        }
        val p0x = 487f * sx
        val p0y = lerpFloat(upperY + 4f, 410f, t) * sy
        val p1x = 504f * sx
        val p1y = lerpFloat(upperY - 2f, closedCenterY + 5f, t) * sy
        val p2x = 548f * sx
        val p2y = lerpFloat(upperY - 2f, closedCenterY + 5f, t) * sy
        val p3x = 563f * sx
        val p3y = lerpFloat(upperY + 2f, 408f, t) * sy

        val lid = cache.lidPath.apply {
            reset()
            moveTo(484f * sx, (upperY - 6f) * sy)
            lineTo(566f * sx, (upperY - 6f) * sy)
            lineTo(p3x, p3y)
            cubicTo(p2x, p2y, p1x, p1y, p0x, p0y)
            close()
        }
        drawPath(
            path = lid,
            brush = Brush.verticalGradient(
                colors = listOf(lidTopColor, lidBottomColor),
                startY = (upperY - 6f) * sy,
                endY = maxOf(p1y, p0y) + 2f * sy
            )
        )
        val lash = cache.lashPath.apply {
            reset()
            moveTo(p0x, p0y)
            cubicTo(p1x, p1y, p2x, p2y, p3x, p3y)
        }
        drawPath(
            path = lash,
            color = ink,
            style = Stroke(
                width = (lerpFloat(5.2f, 4.4f, t) * sx).coerceAtLeast(1.7f),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

/**
 * Smooth eyelid blink fitted strictly inside the narrow exasperated eye slits of img_shopkeeper_sigh.
 * (Left eye sclera y=397..409, upper lash y=395; right eye exact mirror across x=448.)
 */
internal fun DrawScope.drawSighBlink(
    w: Float,
    h: Float,
    blink: Float,
    cache: ShopkeeperPathCache
) {
    val t = blink.coerceIn(0f, 1f)
    if (t <= 0.02f) return
    val sx = w / 896f
    val sy = h / 1200f
    val ink = Color(0xFF0E0923)
    val lidTop = Color(0xFF9384CD)
    val lidBot = Color(0xFF7D72BC)
    val bottomFade = ((t - 0.62f) / 0.38f).coerceIn(0f, 1f)

    // Left narrow slit
    val leftSocket = cache.leftSocketClip.apply {
        reset()
        moveTo(334f * sx, 393f * sy)
        cubicTo(354f * sx, 390f * sy, 390f * sx, 391f * sy, 409f * sx, 397f * sy)
        cubicTo(409f * sx, 408f * sy, 394f * sx, 412f * sy, 370f * sx, 412f * sy)
        cubicTo(348f * sx, 412f * sy, 335f * sx, 405f * sy, 334f * sx, 393f * sy)
        close()
    }
    clipPath(leftSocket) {
        if (bottomFade > 0.01f) {
            drawRect(
                color = lidBot,
                topLeft = Offset(332f * sx, 400f * sy),
                size = Size(80f * sx, 14f * sy),
                alpha = bottomFade
            )
        }
        val p0x = 335f * sx
        val p0y = lerpFloat(395f, 404f, t) * sy
        val p1x = 354f * sx
        val p1y = lerpFloat(393f, 409f, t) * sy
        val p2x = 390f * sx
        val p2y = lerpFloat(394f, 411f, t) * sy
        val p3x = 408f * sx
        val p3y = lerpFloat(399f, 406f, t) * sy

        val lid = cache.lidPath.apply {
            reset()
            moveTo(332f * sx, 389f * sy)
            lineTo(411f * sx, 392f * sy)
            lineTo(p3x, p3y)
            cubicTo(p2x, p2y, p1x, p1y, p0x, p0y)
            close()
        }
        drawPath(
            path = lid,
            brush = Brush.verticalGradient(
                colors = listOf(lidTop, lidBot),
                startY = 390f * sy,
                endY = maxOf(p1y, p2y) + 2f * sy
            )
        )
        val lash = cache.lashPath.apply {
            reset()
            moveTo(p0x, p0y)
            cubicTo(p1x, p1y, p2x, p2y, p3x, p3y)
        }
        drawPath(
            path = lash,
            color = ink,
            style = Stroke(width = (4.6f * sx).coerceAtLeast(1.6f), cap = StrokeCap.Round)
        )
    }

    // Right narrow slit (mirror across x = 448)
    val rightSocket = cache.rightSocketClip.apply {
        reset()
        moveTo(487f * sx, 397f * sy)
        cubicTo(506f * sx, 391f * sy, 542f * sx, 390f * sy, 562f * sx, 393f * sy)
        cubicTo(561f * sx, 405f * sy, 548f * sx, 412f * sy, 526f * sx, 412f * sy)
        cubicTo(502f * sx, 412f * sy, 487f * sx, 408f * sy, 487f * sx, 397f * sy)
        close()
    }
    clipPath(rightSocket) {
        if (bottomFade > 0.01f) {
            drawRect(
                color = lidBot,
                topLeft = Offset(484f * sx, 400f * sy),
                size = Size(80f * sx, 14f * sy),
                alpha = bottomFade
            )
        }
        val p0x = 488f * sx
        val p0y = lerpFloat(399f, 406f, t) * sy
        val p1x = 506f * sx
        val p1y = lerpFloat(394f, 411f, t) * sy
        val p2x = 542f * sx
        val p2y = lerpFloat(393f, 409f, t) * sy
        val p3x = 561f * sx
        val p3y = lerpFloat(395f, 404f, t) * sy

        val lid = cache.lidPath.apply {
            reset()
            moveTo(485f * sx, 392f * sy)
            lineTo(564f * sx, 389f * sy)
            lineTo(p3x, p3y)
            cubicTo(p2x, p2y, p1x, p1y, p0x, p0y)
            close()
        }
        drawPath(
            path = lid,
            brush = Brush.verticalGradient(
                colors = listOf(lidTop, lidBot),
                startY = 390f * sy,
                endY = maxOf(p1y, p2y) + 2f * sy
            )
        )
        val lash = cache.lashPath.apply {
            reset()
            moveTo(p0x, p0y)
            cubicTo(p1x, p1y, p2x, p2y, p3x, p3y)
        }
        drawPath(
            path = lash,
            color = ink,
            style = Stroke(width = (4.6f * sx).coerceAtLeast(1.6f), cap = StrokeCap.Round)
        )
    }
}

/**
 * Voice-synced talking mouth strictly below the nose/philtrum for the flat/slight-frown poses
 * (IDLE_BORED: mouthY=508f, chin=#9E7CD2; ARMS_FOLDED: mouthY=506f, chin=#9B7ED0).
 */
internal fun DrawScope.drawFlatTalkingMouth(
    w: Float,
    h: Float,
    open: Float,
    mouthCenterY: Float,
    chinColor: Color,
    cache: ShopkeeperPathCache
) {
    val clamped = open.coerceIn(0f, 1f)
    if (clamped <= 0.04f) return
    val sx = w / 896f
    val sy = h / 1200f
    val ink = Color(0xFF0E0923)
    val inkWidth = (3.8f * sx).coerceAtLeast(1.4f)
    val centerX = 448f * sx
    val topY = mouthCenterY * sy
    val cornerY = (mouthCenterY + 6.5f) * sy
    val jawDropPx = (clamped * 26f) * sy
    val lowerY = cornerY + jawDropPx

    // Smooth chin fur patch strictly below the philtrum (y >= mouthCenterY - 2)
    val maskTop = (mouthCenterY - 2.5f) * sy
    val maskBot = lowerY + 12f * sy
    val maskPath = cache.maskPath.apply {
        reset()
        moveTo(405f * sx, maskTop + 4f * sy)
        quadraticTo(centerX, maskTop - 1f * sy, 491f * sx, maskTop + 4f * sy)
        cubicTo(492f * sx, maskBot, 474f * sx, maskBot + 3f * sy, centerX, maskBot + 3f * sy)
        cubicTo(422f * sx, maskBot + 3f * sy, 404f * sx, maskBot, 405f * sx, maskTop + 4f * sy)
        close()
    }
    drawPath(
        path = maskPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF9474C6), chinColor, Color(0xFF9376C8)),
            startY = maskTop,
            endY = maskBot
        )
    )

    val leftX = (413f + (1f - clamped) * 3f) * sx
    val rightX = (483f - (1f - clamped) * 3f) * sx

    val cavity = cache.cavity.apply {
        reset()
        moveTo(leftX, cornerY)
        quadraticTo(centerX, topY - 1.5f * sy, rightX, cornerY)
        cubicTo(
            rightX - 6f * sx, lowerY + 1f * sy,
            centerX + 20f * sx, lowerY + 4f * sy,
            centerX, lowerY + 4f * sy
        )
        cubicTo(
            centerX - 20f * sx, lowerY + 4f * sy,
            leftX + 6f * sx, lowerY + 1f * sy,
            leftX, cornerY
        )
        close()
    }
    drawPath(
        path = cavity,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF200A28), Color(0xFF3E163B)),
            startY = topY,
            endY = lowerY + 4f * sy
        )
    )

    clipPath(cavity) {
        if (clamped > 0.22f) {
            val tongueTop = lowerY - (clamped * 11f) * sy + 3f * sy
            val tonguePath = cache.tonguePath.apply {
                reset()
                moveTo(424f * sx, lowerY + 10f * sy)
                quadraticTo(centerX, tongueTop, 472f * sx, lowerY + 10f * sy)
                close()
            }
            drawPath(path = tonguePath, color = Color(0xFFD96488))
            val tongueHi = cache.tongueHighlight.apply {
                reset()
                moveTo(432f * sx, lowerY + 7f * sy)
                quadraticTo(centerX, tongueTop + 3f * sy, 464f * sx, lowerY + 7f * sy)
            }
            drawPath(
                path = tongueHi,
                color = Color(0xFFEE8EAA).copy(alpha = 0.50f),
                style = Stroke(width = (2.4f * sx).coerceAtLeast(0.9f), cap = StrokeCap.Round)
            )
        }
    }

    // Upper slight-frown lip line matching his painted expression
    val upperLip = cache.upperLip.apply {
        reset()
        moveTo(leftX, cornerY)
        quadraticTo(centerX, topY - 1.5f * sy, rightX, cornerY)
    }
    drawPath(
        path = upperLip,
        color = ink,
        style = Stroke(width = inkWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    val lowerLip = cache.lowerLip.apply {
        reset()
        moveTo(leftX + 1.5f * sx, cornerY + 1.5f * sy)
        cubicTo(
            leftX + 8f * sx, lowerY + 1f * sy,
            centerX - 20f * sx, lowerY + 4f * sy,
            centerX, lowerY + 4f * sy
        )
        cubicTo(
            centerX + 20f * sx, lowerY + 4f * sy,
            rightX - 8f * sx, lowerY + 1f * sy,
            rightX - 1.5f * sx, cornerY + 1.5f * sy
        )
    }
    drawPath(
        path = lowerLip,
        color = ink,
        style = Stroke(width = (inkWidth * 0.85f).coerceAtLeast(1.2f), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    val chinShadow = cache.chinShadow.apply {
        reset()
        moveTo(434f * sx, lowerY + 9.5f * sy)
        quadraticTo(centerX, lowerY + 12f * sy, 462f * sx, lowerY + 9.5f * sy)
    }
    drawPath(
        path = chinShadow,
        color = Color(0xFF7254AD).copy(alpha = 0.65f),
        style = Stroke(width = (1.8f * sx).coerceAtLeast(0.9f), cap = StrokeCap.Round)
    )
}

/**
 * Voice-synced talking mouth preserving the exasperated open frown and tiny corner fangs
 * of img_shopkeeper_sigh (upper arch peak (448,500), corners (406,520) & (490,520)).
 */
internal fun DrawScope.drawSighTalkingMouth(
    w: Float,
    h: Float,
    open: Float,
    cache: ShopkeeperPathCache
) {
    val clamped = open.coerceIn(0f, 1f)
    if (clamped <= 0.04f) return
    val sx = w / 896f
    val sy = h / 1200f
    val ink = Color(0xFF0E0923)
    val inkWidth = (3.8f * sx).coerceAtLeast(1.4f)
    val centerX = 448f * sx
    val topArchY = 500f * sy
    val leftX = 406f * sx
    val rightX = 490f * sx
    val cornerY = 521f * sy
    val lowerCenterY = (522f + clamped * 21f) * sy

    // Smooth chin fur patch strictly below y=497
    val maskTop = 497f * sy
    val maskBot = lowerCenterY + 12f * sy
    val maskPath = cache.maskPath.apply {
        reset()
        moveTo(398f * sx, cornerY + 2f * sy)
        cubicTo(410f * sx, maskTop, 486f * sx, maskTop, 498f * sx, cornerY + 2f * sy)
        cubicTo(496f * sx, maskBot, 478f * sx, maskBot + 3f * sy, centerX, maskBot + 3f * sy)
        cubicTo(418f * sx, maskBot + 3f * sy, 400f * sx, maskBot, 398f * sx, cornerY + 2f * sy)
        close()
    }
    drawPath(
        path = maskPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF9979CA), Color(0xFF9F80D0), Color(0xFF9477CB)),
            startY = maskTop,
            endY = maskBot
        )
    )

    val cavity = cache.cavity.apply {
        reset()
        moveTo(leftX, cornerY)
        cubicTo(418f * sx, 502f * sy, 478f * sx, 502f * sy, rightX, cornerY)
        cubicTo(
            rightX - 10f * sx, lowerCenterY + 1f * sy,
            centerX + 22f * sx, lowerCenterY + 3f * sy,
            centerX, lowerCenterY + 3f * sy
        )
        cubicTo(
            centerX - 22f * sx, lowerCenterY + 3f * sy,
            leftX + 10f * sx, lowerCenterY + 1f * sy,
            leftX, cornerY
        )
        close()
    }
    drawPath(
        path = cavity,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF200A28), Color(0xFF3E163B)),
            startY = topArchY,
            endY = lowerCenterY + 3f * sy
        )
    )

    clipPath(cavity) {
        if (clamped > 0.20f) {
            val tongueTop = lowerCenterY - (clamped * 11f) * sy + 2f * sy
            val tonguePath = cache.tonguePath.apply {
                reset()
                moveTo(422f * sx, lowerCenterY + 9f * sy)
                quadraticTo(centerX, tongueTop, 474f * sx, lowerCenterY + 9f * sy)
                close()
            }
            drawPath(path = tonguePath, color = Color(0xFFD96488))
        }

        // Preserve signature tiny lower fangs on the frown corners
        val fangBaseY = lowerCenterY + 1f * sy
        val leftFang = cache.leftFang.apply {
            reset()
            moveTo(416f * sx, fangBaseY)
            lineTo(421f * sx, fangBaseY - 7.5f * sy)
            lineTo(426f * sx, fangBaseY)
            close()
        }
        drawPath(leftFang, Color(0xFFF7F4FF))
        drawPath(leftFang, ink, style = Stroke(width = (1.2f * sx).coerceAtLeast(0.7f)))

        val rightFang = cache.rightFang.apply {
            reset()
            moveTo(470f * sx, fangBaseY)
            lineTo(475f * sx, fangBaseY - 7.5f * sy)
            lineTo(480f * sx, fangBaseY)
            close()
        }
        drawPath(rightFang, Color(0xFFF7F4FF))
        drawPath(rightFang, ink, style = Stroke(width = (1.2f * sx).coerceAtLeast(0.7f)))
    }

    val upperLip = cache.upperLip.apply {
        reset()
        moveTo(leftX, cornerY)
        cubicTo(418f * sx, 502f * sy, 478f * sx, 502f * sy, rightX, cornerY)
    }
    drawPath(
        path = upperLip,
        color = ink,
        style = Stroke(width = inkWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    val lowerLip = cache.lowerLip.apply {
        reset()
        moveTo(leftX, cornerY)
        cubicTo(
            leftX + 10f * sx, lowerCenterY + 1f * sy,
            centerX - 22f * sx, lowerCenterY + 3f * sy,
            centerX, lowerCenterY + 3f * sy
        )
        cubicTo(
            centerX + 22f * sx, lowerCenterY + 3f * sy,
            rightX - 10f * sx, lowerCenterY + 1f * sy,
            rightX, cornerY
        )
    }
    drawPath(
        path = lowerLip,
        color = ink,
        style = Stroke(width = (inkWidth * 0.85f).coerceAtLeast(1.2f), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

/**
 * Clean vector-clipped gaze tracking strictly inside the half-lidded eye openings
 * of IDLE_BORED (upperY=386) and ARMS_FOLDED (upperY=383).
 */
internal fun DrawScope.drawHalfLiddedEyeGaze(
    w: Float,
    h: Float,
    upperY: Float,
    gazeX: Float,
    gazeY: Float,
    cache: ShopkeeperPathCache
) {
    val sx = w / 896f
    val sy = h / 1200f
    val dx = (gazeX.coerceIn(-1f, 1f) * 5.2f) * sx
    val dy = (gazeY.coerceIn(-1f, 1f) * 2.2f) * sy
    val ink = Color(0xFF0E0923)
    val irisCenterY = (upperY + 17.5f) * sy + dy

    // Left half-lidded eye
    val leftClip = cache.leftEyeClip.apply {
        reset()
        moveTo(334f * sx, (upperY + 4f) * sy)
        cubicTo(354f * sx, (upperY - 1f) * sy, 388f * sx, (upperY - 1f) * sy, 408f * sx, (upperY + 6f) * sy)
        cubicTo(409f * sx, 415f * sy, 396f * sx, 421f * sy, 372f * sx, 421f * sy)
        cubicTo(349f * sx, 421f * sy, 336f * sx, 413f * sy, 334f * sx, (upperY + 4f) * sy)
        close()
    }
    clipPath(leftClip) {
        drawRect(
            color = Color.White,
            topLeft = Offset(332f * sx, (upperY - 2f) * sy),
            size = Size(80f * sx, 46f * sy)
        )
        drawNormalIris(
            cx = 374f * sx + dx,
            cy = irisCenterY,
            rx = 18.0f * sx,
            ry = 19.0f * sy,
            sx = sx,
            cache = cache
        )
    }
    // Crisp flat upper lid line framing the half-lidded expression
    val leftLash = cache.lashPath.apply {
        reset()
        moveTo(333f * sx, (upperY + 4f) * sy)
        cubicTo(354f * sx, (upperY - 1f) * sy, 388f * sx, (upperY - 1f) * sy, 409f * sx, (upperY + 6f) * sy)
    }
    drawPath(leftLash, ink, style = Stroke(width = (5.0f * sx).coerceAtLeast(1.8f), cap = StrokeCap.Round))

    // Right half-lidded eye (mirror across x = 448)
    val rightClip = cache.rightEyeClip.apply {
        reset()
        moveTo(488f * sx, (upperY + 6f) * sy)
        cubicTo(508f * sx, (upperY - 1f) * sy, 542f * sx, (upperY - 1f) * sy, 562f * sx, (upperY + 4f) * sy)
        cubicTo(560f * sx, 413f * sy, 547f * sx, 421f * sy, 524f * sx, 421f * sy)
        cubicTo(500f * sx, 421f * sy, 487f * sx, 415f * sy, 488f * sx, (upperY + 6f) * sy)
        close()
    }
    clipPath(rightClip) {
        drawRect(
            color = Color.White,
            topLeft = Offset(484f * sx, (upperY - 2f) * sy),
            size = Size(80f * sx, 46f * sy)
        )
        drawNormalIris(
            cx = 522f * sx + dx,
            cy = irisCenterY,
            rx = 18.0f * sx,
            ry = 19.0f * sy,
            sx = sx,
            cache = cache
        )
    }
    val rightLash = cache.lashPath.apply {
        reset()
        moveTo(487f * sx, (upperY + 6f) * sy)
        cubicTo(508f * sx, (upperY - 1f) * sy, 542f * sx, (upperY - 1f) * sy, 563f * sx, (upperY + 4f) * sy)
    }
    drawPath(rightLash, ink, style = Stroke(width = (5.0f * sx).coerceAtLeast(1.8f), cap = StrokeCap.Round))
}

/**
 * Subtle iris drift strictly inside the narrow exasperated eye slits of img_shopkeeper_sigh.
 */
internal fun DrawScope.drawSighEyeGaze(
    w: Float,
    h: Float,
    gazeX: Float,
    gazeY: Float,
    cache: ShopkeeperPathCache
) {
    val sx = w / 896f
    val sy = h / 1200f
    val dx = (gazeX.coerceIn(-1f, 1f) * 4.5f) * sx
    val dy = (gazeY.coerceIn(-1f, 1f) * 1.4f) * sy
    val ink = Color(0xFF0E0923)

    val leftClip = cache.leftEyeClip.apply {
        reset()
        moveTo(336f * sx, 395f * sy)
        cubicTo(354f * sx, 393f * sy, 390f * sx, 394f * sy, 407f * sx, 399f * sy)
        cubicTo(407f * sx, 407f * sy, 392f * sx, 410f * sy, 370f * sx, 410f * sy)
        cubicTo(348f * sx, 410f * sy, 336f * sx, 404f * sy, 336f * sx, 395f * sy)
        close()
    }
    clipPath(leftClip) {
        drawRect(Color.White, Offset(334f * sx, 392f * sy), Size(76f * sx, 20f * sy))
        drawNormalIris(374f * sx + dx, 402f * sy + dy, 15.5f * sx, 13.5f * sy, sx, cache)
    }
    val leftLash = cache.lashPath.apply {
        reset()
        moveTo(335f * sx, 395f * sy)
        cubicTo(354f * sx, 393f * sy, 390f * sx, 394f * sy, 408f * sx, 399f * sy)
    }
    drawPath(leftLash, ink, style = Stroke(width = (4.6f * sx).coerceAtLeast(1.6f), cap = StrokeCap.Round))

    val rightClip = cache.rightEyeClip.apply {
        reset()
        moveTo(489f * sx, 399f * sy)
        cubicTo(506f * sx, 394f * sy, 542f * sx, 393f * sy, 560f * sx, 395f * sy)
        cubicTo(560f * sx, 404f * sy, 548f * sx, 410f * sy, 526f * sx, 410f * sy)
        cubicTo(504f * sx, 410f * sy, 489f * sx, 407f * sy, 489f * sx, 399f * sy)
        close()
    }
    clipPath(rightClip) {
        drawRect(Color.White, Offset(486f * sx, 392f * sy), Size(76f * sx, 20f * sy))
        drawNormalIris(522f * sx + dx, 402f * sy + dy, 15.5f * sx, 13.5f * sy, sx, cache)
    }
    val rightLash = cache.lashPath.apply {
        reset()
        moveTo(488f * sx, 399f * sy)
        cubicTo(506f * sx, 394f * sy, 542f * sx, 393f * sy, 561f * sx, 395f * sy)
    }
    drawPath(rightLash, ink, style = Stroke(width = (4.6f * sx).coerceAtLeast(1.6f), cap = StrokeCap.Round))
}

/**
 * Animated expressive eyebrows tailored for IDLE_BORED, ARMS_FOLDED, and SIGH poses.
 */
internal fun DrawScope.drawPoseBrows(
    w: Float,
    h: Float,
    baseOffsetY: Float,
    annoyedAmount: Float,
    speakPulse: Float,
    isSigh: Boolean,
    cache: ShopkeeperPathCache
) {
    val sx = w / 896f
    val sy = h / 1200f
    val ink = Color(0xFF0E0923)
    val browW = (4.2f * sx).coerceAtLeast(1.7f)
    val lift = -speakPulse * 3.5f * sy
    val innerDip = if (isSigh) (3f + annoyedAmount * 5f) * sy else (annoyedAmount * 7f) * sy
    val outerLift = if (isSigh) -3f * sy else (annoyedAmount * -3f) * sy

    val leftBrow = cache.eyebrowPath.apply {
        reset()
        moveTo(334f * sx, (356f + baseOffsetY) * sy + lift + outerLift)
        quadraticTo(
            372f * sx,
            (350f + baseOffsetY) * sy + lift + innerDip * 0.4f,
            408f * sx,
            (360f + baseOffsetY) * sy + lift + innerDip
        )
    }
    drawPath(leftBrow, ink, style = Stroke(width = browW, cap = StrokeCap.Round, join = StrokeJoin.Round))

    val rightBrow = cache.eyebrowPath.apply {
        reset()
        moveTo(562f * sx, (356f + baseOffsetY) * sy + lift + outerLift)
        quadraticTo(
            524f * sx,
            (350f + baseOffsetY) * sy + lift + innerDip * 0.4f,
            488f * sx,
            (360f + baseOffsetY) * sy + lift + innerDip
        )
    }
    drawPath(rightBrow, ink, style = Stroke(width = browW, cap = StrokeCap.Round, join = StrokeJoin.Round))
}


