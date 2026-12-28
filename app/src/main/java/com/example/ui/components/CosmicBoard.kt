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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.model.ActivePiece
import com.example.model.BOARD_HEIGHT
import com.example.model.BOARD_WIDTH
import com.example.model.BlockCreationOverride
import com.example.model.BlockCreationSlot
import com.example.model.BlockSkinOption
import com.example.model.BlockTextureOption
import com.example.model.ClearFxOption
import com.example.model.GhostStyleOption
import com.example.model.ParticleStyleOption
import com.example.model.UiBorderOption
import com.example.model.PieceType
import com.example.ui.theme.CosmicBoardBg
import com.example.ui.theme.CosmicGridLine
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

private data class CellPalette(
    val body: Color,
    val deep: Color,
    val bright: Color,
    val glow: Color
)

private fun paletteFor(color: Color): CellPalette = CellPalette(
    body = color,
    deep = Color(color.red * 0.58f, color.green * 0.58f, color.blue * 0.58f, 1f),
    bright = Color(
        red = (color.red + (1f - color.red) * 0.45f).coerceIn(0f, 1f),
        green = (color.green + (1f - color.green) * 0.45f).coerceIn(0f, 1f),
        blue = (color.blue + (1f - color.blue) * 0.45f).coerceIn(0f, 1f),
        alpha = 1f
    ),
    glow = color.copy(alpha = 0.28f)
)

private val CELL_PALETTES: Array<CellPalette> = Array(PieceType.entries.size) { idx ->
    paletteFor(PieceType.entries[idx].color)
}

private val PASTEL_PALETTES: Array<CellPalette> = arrayOf(
    paletteFor(Color(0xFF9BE7FF)), // I
    paletteFor(Color(0xFFFFF0A6)), // O
    paletteFor(Color(0xFFD9B3FF)), // T
    paletteFor(Color(0xFFA8F0C6)), // S
    paletteFor(Color(0xFFFFB0C1)), // Z
    paletteFor(Color(0xFFA8C8FF)), // J
    paletteFor(Color(0xFFFFCAA0))  // L
)

private val GOLD_PALETTES: Array<CellPalette> = arrayOf(
    paletteFor(Color(0xFFFFDF7E)), // I
    paletteFor(Color(0xFFFFC94D)), // O
    paletteFor(Color(0xFFF5A623)), // T
    paletteFor(Color(0xFFEBD27C)), // S
    paletteFor(Color(0xFFE68A2E)), // Z
    paletteFor(Color(0xFFD4AF37)), // J
    paletteFor(Color(0xFFFFB347))  // L
)

// Classic 4-shade 1989 pocket handheld olive-green LCD palette
private val DMG_DARKEST = Color(0xFF0F380F)
private val DMG_DARK = Color(0xFF306230)
private val DMG_LIGHT = Color(0xFF8BAC0F)
private val DMG_LIGHTEST = Color(0xFF9BBC0F)
private val DMG_PALETTE = CellPalette(
    body = DMG_LIGHT,
    deep = DMG_DARK,
    bright = DMG_LIGHTEST,
    glow = DMG_LIGHT.copy(alpha = 0.25f)
)
private val ABYSSAL_CORE = Color(0xFF160913)
private val ABYSSAL_CRIMSON = Color(0xFFFF3366)
private val QUANTUM_CYAN = Color(0xFF00E5FF)
private val QUANTUM_DARK = Color(0xFF0D1426)
private val ABYSSAL_PALETTE = CellPalette(
    body = Color(0xFF280B1C),
    deep = Color(0xFF0F040C),
    bright = ABYSSAL_CRIMSON,
    glow = ABYSSAL_CRIMSON.copy(alpha = 0.30f)
)
private val QUANTUM_PALETTE = CellPalette(
    body = Color(0xFF12263A),
    deep = Color(0xFF090F1E),
    bright = QUANTUM_CYAN,
    glow = QUANTUM_CYAN.copy(alpha = 0.30f)
)
private val VOID_CIRCUIT_PALETTE = CellPalette(
    body = Color(0xFF14111E),
    deep = Color(0xFF07050D),
    bright = Color(0xFF53F3D9),
    glow = Color(0xFF00E5FF).copy(alpha = 0.28f)
)

private val SpecularWhiteStrong = Color.White.copy(alpha = 0.65f)
private val SpecularWhiteSoft = Color.White.copy(alpha = 0.35f)
private val FlareOuter = Color.White.copy(alpha = 0.24f)
private val FlareCore = Color.White.copy(alpha = 0.88f)
private val SpeckWhite = Color.White.copy(alpha = 0.85f)
private val BevelShadow = Color.Black.copy(alpha = 0.42f)
private val CellBorder = Color(0x33000000)
private val NeonCoreDark = Color(0xCC070514)
private val GoldRimColor = Color(0xFFFFF3B0)
private val GoldDeepBorder = Color(0xFF6B4200)
private val PixelWhiteHighlight = Color.White.copy(alpha = 0.72f)
private val PixelBlackShadow = Color.Black.copy(alpha = 0.48f)
private val CandyGloss = Color.White.copy(alpha = 0.62f)
private val DashEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f)
private val PrismColors = listOf(
    Color(0xFFFF6AD5),
    Color(0xFF9F7AFF),
    Color(0xFF38E8FF),
    Color(0xFF8CFFAE),
    Color(0xFFFFEC8B)
)

private val GLITCH_CYAN = Color(0xFF00F0FF)
private val GLITCH_CRIMSON = Color(0xFFFF2B60)
private val GLITCH_GREEN = Color(0xFF5BFF7B)

// Crisp 3x5 arcade ROM bitmap glyphs (each Int is 5 rows of 3-bit masks packed LSB-first)
private val ARCADE_GLYPH_0 = intArrayOf(0b111, 0b101, 0b101, 0b101, 0b111)
private val ARCADE_GLYPH_1 = intArrayOf(0b010, 0b110, 0b010, 0b010, 0b111)
private val ARCADE_GLYPH_A = intArrayOf(0b010, 0b101, 0b111, 0b101, 0b101)
private val ARCADE_GLYPH_B = intArrayOf(0b110, 0b101, 0b110, 0b101, 0b110)
private val ARCADE_GLYPH_C = intArrayOf(0b111, 0b100, 0b100, 0b100, 0b111)
private val ARCADE_GLYPH_D = intArrayOf(0b110, 0b101, 0b101, 0b101, 0b110)
private val ARCADE_GLYPH_E = intArrayOf(0b111, 0b100, 0b110, 0b100, 0b111)
private val ARCADE_GLYPH_F = intArrayOf(0b111, 0b100, 0b110, 0b100, 0b100)
private val ARCADE_BINARY_GLYPHS = arrayOf(ARCADE_GLYPH_1, ARCADE_GLYPH_0)
private val ARCADE_ALPHA_GLYPHS = arrayOf(
    ARCADE_GLYPH_A, ARCADE_GLYPH_B, ARCADE_GLYPH_C,
    ARCADE_GLYPH_D, ARCADE_GLYPH_E, ARCADE_GLYPH_F
)

private fun DrawScope.drawArcadeGlyph(
    rows: IntArray,
    x: Float,
    y: Float,
    pxW: Float,
    pxH: Float,
    color: Color,
    alpha: Float = 1f
) {
    for (r in 0 until 5) {
        val bits = rows[r]
        for (c in 0 until 3) {
            if ((bits and (1 shl (2 - c))) != 0) {
                drawRect(
                    color = color,
                    topLeft = Offset(x + c * pxW, y + r * pxH),
                    size = Size(pxW * 0.94f, pxH * 0.94f),
                    alpha = alpha
                )
            }
        }
    }
}

private fun cellPaletteForSkin(pieceType: PieceType, skin: BlockSkinOption): CellPalette = when (skin) {
    BlockSkinOption.PastelCandy -> PASTEL_PALETTES[pieceType.ordinal]
    BlockSkinOption.SolarGold -> GOLD_PALETTES[pieceType.ordinal]
    BlockSkinOption.TetroClassic -> DMG_PALETTE
    BlockSkinOption.AbyssalShard, BlockSkinOption.BloodMoon -> ABYSSAL_PALETTE
    BlockSkinOption.QuantumRift, BlockSkinOption.Singularity -> QUANTUM_PALETTE
    BlockSkinOption.VoidCircuit -> VOID_CIRCUIT_PALETTE
    else -> CELL_PALETTES[pieceType.ordinal]
}

private class CellMetrics(
    val pad: Float,
    val innerSize: Float,
    val cornerRadius: CornerRadius,
    val rimW: Float,
    val rimStartX: Float,
    val rimStartY: Float,
    val rimCornerSpan: Float,
    val flareR: Float,
    val flareCoreR: Float,
    val flareCenterX: Float,
    val flareCenterY: Float,
    val speck1X: Float, val speck1Y: Float,
    val speck2X: Float, val speck2Y: Float,
    val speck3X: Float, val speck3Y: Float,
    val speck4X: Float, val speck4Y: Float,
    val bevel: Float,
    val inset: Float,
    val bevelSpan: Float,
    val crosshairLen: Float,
    val tempPath: Path = Path()
) {
    companion object {
        fun forCellSize(cellSize: Float): CellMetrics {
            val pad = (cellSize * 0.05f).coerceAtLeast(1.2f)
            val innerSize = (cellSize - pad * 2f).coerceAtLeast(1f)
            val cornerRadius = CornerRadius(innerSize * 0.22f, innerSize * 0.22f)
            val rimW = (cellSize * 0.08f).coerceIn(1.2f, 2.5f)
            val flareR = cellSize * 0.18f
            val bevel = (cellSize * 0.15f).coerceIn(2.4f, 6.0f)
            val inset = pad + 0.5f
            val span = (cellSize - inset * 2f).coerceAtLeast(1f)
            return CellMetrics(
                pad = pad,
                innerSize = innerSize,
                cornerRadius = cornerRadius,
                rimW = rimW,
                rimStartX = pad + innerSize * 0.15f,
                rimStartY = pad + innerSize * 0.20f,
                rimCornerSpan = innerSize * 0.84f,
                flareR = flareR,
                flareCoreR = flareR * 0.45f,
                flareCenterX = cellSize * 0.42f,
                flareCenterY = cellSize * 0.40f,
                speck1X = cellSize * 0.26f, speck1Y = cellSize * 0.26f,
                speck2X = cellSize * 0.72f, speck2Y = cellSize * 0.28f,
                speck3X = cellSize * 0.38f, speck3Y = cellSize * 0.70f,
                speck4X = cellSize * 0.76f, speck4Y = cellSize * 0.68f,
                bevel = bevel,
                inset = inset,
                bevelSpan = span,
                crosshairLen = cellSize * 0.15f
            )
        }
    }
}

private fun DrawScope.drawChamferedBevel(
    path: Path,
    x0: Float,
    y0: Float,
    s: Float,
    b: Float,
    topColor: Color,
    leftColor: Color,
    rightColor: Color,
    bottomColor: Color
) {
    val x1 = x0 + s
    val y1 = y0 + s
    val ix0 = x0 + b
    val iy0 = y0 + b
    val ix1 = x1 - b
    val iy1 = y1 - b
    if (ix1 <= ix0 || iy1 <= iy0) return

    // Top lit facet
    path.reset()
    path.moveTo(x0, y0)
    path.lineTo(x1, y0)
    path.lineTo(ix1, iy0)
    path.lineTo(ix0, iy0)
    path.close()
    drawPath(path, topColor)

    // Left soft lit facet
    path.reset()
    path.moveTo(x0, y0)
    path.lineTo(ix0, iy0)
    path.lineTo(ix0, iy1)
    path.lineTo(x0, y1)
    path.close()
    drawPath(path, leftColor)

    // Right shaded facet
    path.reset()
    path.moveTo(x1, y0)
    path.lineTo(x1, y1)
    path.lineTo(ix1, iy1)
    path.lineTo(ix1, iy0)
    path.close()
    drawPath(path, rightColor)

    // Bottom deep shaded facet
    path.reset()
    path.moveTo(x0, y1)
    path.lineTo(ix1, iy1)
    path.lineTo(x1, y1)
    path.close()
    path.reset()
    path.moveTo(x0, y1)
    path.lineTo(ix0, iy1)
    path.lineTo(ix1, iy1)
    path.lineTo(x1, y1)
    path.close()
    drawPath(path, bottomColor)
}

private fun DrawScope.drawWireframeDepthBox(
    x0: Float,
    y0: Float,
    s: Float,
    depth: Float,
    color: Color,
    strokeW: Float,
    cornerRadius: CornerRadius
) {
    val bx = x0 + depth
    val by = y0 + depth
    val bs = (s - depth).coerceAtLeast(1f)
    val fs = (s - depth * 0.55f).coerceAtLeast(1f)
    drawRoundRect(
        color = color.copy(alpha = 0.36f),
        topLeft = Offset(bx, by),
        size = Size(bs, bs),
        cornerRadius = cornerRadius,
        style = Stroke(width = (strokeW * 0.65f).coerceAtLeast(1f))
    )
    // Corner perspective struts connecting back cube corners to front face
    val strutW = (strokeW * 0.55f).coerceAtLeast(0.9f)
    drawLine(color.copy(alpha = 0.45f), Offset(x0 + fs, y0), Offset(bx + bs, by), strutW)
    drawLine(color.copy(alpha = 0.45f), Offset(x0, y0 + fs), Offset(bx, by + bs), strutW)
    drawLine(color.copy(alpha = 0.55f), Offset(x0 + fs, y0 + fs), Offset(bx + bs, by + bs), strutW)
}

private class JellyPhysicsState {
    var activeShearX = 0f
    var activeShearVel = 0f
    var activeSquashY = 0f
    var activeSquashVel = 0f

    var stackSquashY = 0f
    var stackSquashVel = 0f
    var stackSwayX = 0f
    var stackSwayVel = 0f

    var impactRow = 18f
    var impactCol = 5f
    var impactWaveAmp = 0f
    var impactWaveVel = 0f

    var elapsedSec = 0f

    fun step(dtSec: Float) {
        val dt = dtSec.coerceIn(0.001f, 0.033f)
        elapsedSec += dt

        val shearAcc = -210f * activeShearX - 9.2f * activeShearVel
        activeShearVel += shearAcc * dt
        activeShearX = (activeShearX + activeShearVel * dt).coerceIn(-0.48f, 0.48f)

        val squashAcc = -235f * activeSquashY - 10.0f * activeSquashVel
        activeSquashVel += squashAcc * dt
        activeSquashY = (activeSquashY + activeSquashVel * dt).coerceIn(-0.42f, 0.42f)

        val stackSqAcc = -190f * stackSquashY - 8.0f * stackSquashVel
        stackSquashVel += stackSqAcc * dt
        stackSquashY = (stackSquashY + stackSquashVel * dt).coerceIn(-0.36f, 0.36f)

        val stackSwAcc = -170f * stackSwayX - 7.6f * stackSwayVel
        stackSwayVel += stackSwAcc * dt
        stackSwayX = (stackSwayX + stackSwayVel * dt).coerceIn(-0.38f, 0.38f)

        val waveAcc = -165f * impactWaveAmp - 6.8f * impactWaveVel
        impactWaveVel += waveAcc * dt
        impactWaveAmp = (impactWaveAmp + impactWaveVel * dt).coerceIn(-0.45f, 0.45f)
    }
}

private fun buildJellyBlobPath(
    path: Path,
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    shearPx: Float,
    bulgePx: Float,
    topDomePx: Float
) {
    val hw = w * 0.5f
    val hh = h * 0.5f
    val tlX = cx - hw + shearPx
    val trX = cx + hw + shearPx
    val topY = cy - hh
    val blX = cx - hw - shearPx * 0.25f
    val brX = cx + hw - shearPx * 0.25f
    val botY = cy + hh

    val r = (minOf(w, h) * 0.24f).coerceAtLeast(1.5f)
    path.reset()
    path.moveTo(tlX + r, topY)
    path.quadraticTo((tlX + trX) * 0.5f, topY - topDomePx, trX - r, topY)
    path.quadraticTo(trX, topY, trX, topY + r)
    path.quadraticTo((trX + brX) * 0.5f + bulgePx, cy, brX, botY - r)
    path.quadraticTo(brX, botY, brX - r, botY)
    path.quadraticTo((blX + brX) * 0.5f, botY + bulgePx * 0.35f, blX + r, botY)
    path.quadraticTo(blX, botY, blX, botY - r)
    path.quadraticTo((tlX + blX) * 0.5f - bulgePx, cy, tlX, topY + r)
    path.quadraticTo(tlX, topY, tlX + r, topY)
    path.close()
}

private fun DrawScope.drawJellyCell(
    palette: CellPalette,
    px: Float,
    py: Float,
    cellSize: Float,
    metrics: CellMetrics,
    threeD: Boolean,
    photoSensitivity: Boolean,
    squashY: Float,
    shearX: Float
) {
    val s = metrics.innerSize
    val sy = (1f - squashY).coerceIn(0.68f, 1.32f)
    val sx = (1f + squashY * 0.72f).coerceIn(0.75f, 1.32f)
    val w = s * sx
    val h = s * sy
    val cx = px + cellSize * 0.5f
    val cy = py + cellSize * 0.5f + (1f - sy) * s * 0.34f
    val shearPx = shearX * s * 0.36f
    val bulgePx = ((1f - sy) * s * 0.28f + s * 0.045f).coerceAtLeast(1f)
    val topDomePx = (s * 0.05f + (-squashY).coerceAtLeast(0f) * s * 0.10f).coerceAtLeast(0.5f)
    val path = metrics.tempPath

    if (!photoSensitivity) {
        drawCircle(
            color = palette.body.copy(alpha = 0.22f),
            radius = s * 0.62f,
            center = Offset(cx + shearPx * 0.3f, cy)
        )
    }

    if (threeD) {
        val depthShift = (s * 0.09f).coerceIn(1.5f, 3.8f)
        buildJellyBlobPath(path, cx + depthShift * 0.35f, cy + depthShift, w, h, shearPx * 0.5f, bulgePx, topDomePx * 0.5f)
        drawPath(path, palette.deep.copy(alpha = 0.88f))
    }

    // Translucent gelatin body
    buildJellyBlobPath(path, cx, cy, w, h, shearPx, bulgePx, topDomePx)
    drawPath(path, palette.body.copy(alpha = 0.80f))

    // Subsurface illuminated gelatin core
    buildJellyBlobPath(
        path = path,
        cx = cx + shearPx * 0.18f,
        cy = cy - h * 0.04f,
        w = w * 0.72f,
        h = h * 0.68f,
        shearPx = shearPx * 0.7f,
        bulgePx = bulgePx * 0.5f,
        topDomePx = topDomePx * 0.6f
    )
    drawPath(path, palette.bright.copy(alpha = if (threeD) 0.44f else 0.34f))

    // Outer bouncy membrane rim
    buildJellyBlobPath(path, cx, cy, w, h, shearPx, bulgePx, topDomePx)
    drawPath(
        path = path,
        color = palette.bright.copy(alpha = 0.92f),
        style = Stroke(width = (cellSize * (if (threeD) 0.075f else 0.06f)).coerceIn(1.1f, 2.5f))
    )

    // Wet glossy specular highlight ribbon & bubble dot that shift with shear
    val specY = cy - h * 0.25f
    val specStartX = cx - w * 0.26f + shearPx * 0.85f
    val specEndX = cx + w * 0.16f + shearPx * 0.85f
    drawLine(
        color = Color.White.copy(alpha = if (photoSensitivity) 0.45f else 0.78f),
        start = Offset(specStartX, specY),
        end = Offset(specEndX, specY - topDomePx * 0.45f),
        strokeWidth = (cellSize * 0.095f).coerceIn(1.5f, 3.4f),
        cap = StrokeCap.Round
    )
    drawCircle(
        color = Color.White.copy(alpha = if (photoSensitivity) 0.55f else 0.88f),
        radius = (cellSize * 0.065f).coerceAtLeast(1.1f),
        center = Offset(cx + w * 0.26f + shearPx * 0.75f, specY + h * 0.08f)
    )
}

private fun DrawScope.drawGhostCell(
    palette: CellPalette,
    ghostStyle: GhostStyleOption,
    px: Float,
    py: Float,
    cellSize: Float,
    metrics: CellMetrics,
    ghostPulse: Float,
    customGhostTint: Color? = null
) {
    val strokeW = (cellSize * 0.075f).coerceIn(1.3f, 2.6f)
    val baseAlpha = (0.28f * ghostPulse).coerceIn(0.12f, 0.45f)
    val borderAlpha = (0.78f * ghostPulse).coerceIn(0.42f, 0.96f)
    val cx = px + cellSize * 0.5f
    val cy = py + cellSize * 0.5f

    when (ghostStyle) {
        GhostStyleOption.Classic -> {
            drawRoundRect(
                color = palette.body,
                alpha = baseAlpha * 0.35f,
                topLeft = Offset(px + metrics.pad, py + metrics.pad),
                size = Size(metrics.innerSize, metrics.innerSize),
                cornerRadius = metrics.cornerRadius
            )
            drawRoundRect(
                color = palette.body,
                alpha = borderAlpha,
                topLeft = Offset(px + metrics.pad + 0.5f, py + metrics.pad + 0.5f),
                size = Size(metrics.innerSize - 1f, metrics.innerSize - 1f),
                cornerRadius = metrics.cornerRadius,
                style = Stroke(width = strokeW)
            )
            val ch = metrics.crosshairLen
            val crossAlpha = borderAlpha * 0.8f
            drawLine(palette.body, Offset(cx - ch, cy), Offset(cx + ch, cy), 1f, alpha = crossAlpha)
            drawLine(palette.body, Offset(cx, cy - ch), Offset(cx, cy + ch), 1f, alpha = crossAlpha)
        }
        GhostStyleOption.DottedHalo -> {
            drawRoundRect(
                color = palette.body,
                alpha = borderAlpha * 0.92f,
                topLeft = Offset(px + metrics.pad + 0.8f, py + metrics.pad + 0.8f),
                size = Size(metrics.innerSize - 1.6f, metrics.innerSize - 1.6f),
                cornerRadius = metrics.cornerRadius,
                style = Stroke(width = strokeW, pathEffect = DashEffect)
            )
            drawCircle(
                color = palette.bright,
                radius = (cellSize * 0.11f).coerceAtLeast(1.8f),
                center = Offset(cx, cy),
                alpha = borderAlpha * 0.72f
            )
        }
        GhostStyleOption.NeonFrame -> {
            val len = cellSize * 0.28f
            val inset = metrics.pad + 1f
            val l = px + inset
            val t = py + inset
            val r = px + cellSize - inset
            val b = py + cellSize - inset
            drawRoundRect(
                color = palette.body,
                alpha = baseAlpha * 0.28f,
                topLeft = Offset(l, t),
                size = Size((r - l).coerceAtLeast(1f), (b - t).coerceAtLeast(1f)),
                cornerRadius = CornerRadius(cellSize * 0.12f, cellSize * 0.12f)
            )
            val w = (strokeW * 1.25f).coerceAtMost(3.2f)
            drawLine(palette.bright, Offset(l, t), Offset(l + len, t), w, StrokeCap.Round, alpha = borderAlpha)
            drawLine(palette.bright, Offset(l, t), Offset(l, t + len), w, StrokeCap.Round, alpha = borderAlpha)
            drawLine(palette.bright, Offset(r, t), Offset(r - len, t), w, StrokeCap.Round, alpha = borderAlpha)
            drawLine(palette.bright, Offset(r, t), Offset(r, t + len), w, StrokeCap.Round, alpha = borderAlpha)
            drawLine(palette.bright, Offset(l, b), Offset(l + len, b), w, StrokeCap.Round, alpha = borderAlpha)
            drawLine(palette.bright, Offset(l, b), Offset(l, b - len), w, StrokeCap.Round, alpha = borderAlpha)
            drawLine(palette.bright, Offset(r, b), Offset(r - len, b), w, StrokeCap.Round, alpha = borderAlpha)
            drawLine(palette.bright, Offset(r, b), Offset(r, b - len), w, StrokeCap.Round, alpha = borderAlpha)
        }
        GhostStyleOption.SolidTint -> {
            drawRoundRect(
                color = palette.body,
                alpha = (0.34f * ghostPulse).coerceIn(0.18f, 0.44f),
                topLeft = Offset(px + metrics.pad, py + metrics.pad),
                size = Size(metrics.innerSize, metrics.innerSize),
                cornerRadius = metrics.cornerRadius
            )
            drawRoundRect(
                color = palette.bright,
                alpha = (0.55f * ghostPulse).coerceIn(0.30f, 0.72f),
                topLeft = Offset(px + metrics.pad + 0.5f, py + metrics.pad + 0.5f),
                size = Size(metrics.innerSize - 1f, metrics.innerSize - 1f),
                cornerRadius = metrics.cornerRadius,
                style = Stroke(width = 1.1f)
            )
        }
        GhostStyleOption.Matrix89 -> {
            val pad = (cellSize * 0.06f).coerceAtLeast(1.2f)
            val s = (cellSize - pad * 2f).coerceAtLeast(1f)
            val x0 = px + pad
            val y0 = py + pad
            val pSz = (s * 0.16f).coerceAtLeast(1.6f)
            val a = (0.85f * ghostPulse).coerceIn(0.45f, 0.96f)
            drawRect(DMG_LIGHT, Offset(x0, y0), Size(s, s), alpha = a * 0.14f)
            drawRect(DMG_LIGHTEST, Offset(x0, y0), Size(s, s), alpha = a * 0.78f, style = Stroke(width = 1.3f))
            // Classic LCD pixel corner dots
            drawRect(DMG_LIGHTEST, Offset(x0 + 1f, y0 + 1f), Size(pSz, pSz), alpha = a)
            drawRect(DMG_LIGHTEST, Offset(x0 + s - pSz - 1f, y0 + 1f), Size(pSz, pSz), alpha = a)
            drawRect(DMG_LIGHTEST, Offset(x0 + 1f, y0 + s - pSz - 1f), Size(pSz, pSz), alpha = a)
            drawRect(DMG_LIGHTEST, Offset(x0 + s - pSz - 1f, y0 + s - pSz - 1f), Size(pSz, pSz), alpha = a)
        }
        GhostStyleOption.PhantomRift -> {
            val shift = (cellSize * 0.07f).coerceIn(1.2f, 2.8f)
            val a = (0.82f * ghostPulse).coerceIn(0.40f, 0.95f)
            val x0 = px + metrics.pad + 0.5f
            val y0 = py + metrics.pad + 0.5f
            val s = (metrics.innerSize - 1f).coerceAtLeast(1f)
            drawRoundRect(
                color = ABYSSAL_CRIMSON,
                alpha = a * 0.16f,
                topLeft = Offset(x0, y0),
                size = Size(s, s),
                cornerRadius = metrics.cornerRadius
            )
            // Dual chromatic hologram offset outlines
            drawRoundRect(
                color = ABYSSAL_CRIMSON,
                alpha = a * 0.85f,
                topLeft = Offset(x0 - shift * 0.45f, y0),
                size = Size(s, s),
                cornerRadius = metrics.cornerRadius,
                style = Stroke(width = strokeW * 0.85f, pathEffect = DashEffect)
            )
            drawRoundRect(
                color = QUANTUM_CYAN,
                alpha = a * 0.80f,
                topLeft = Offset(x0 + shift * 0.45f, y0),
                size = Size(s, s),
                cornerRadius = metrics.cornerRadius,
                style = Stroke(width = strokeW * 0.72f)
            )
            drawLine(
                color = QUANTUM_CYAN,
                start = Offset(x0 + s * 0.22f, y0 + s * 0.5f),
                end = Offset(x0 + s * 0.78f, y0 + s * 0.5f),
                strokeWidth = 1.2f,
                alpha = a * 0.75f
            )
        }
        GhostStyleOption.NullEcho -> {
            val a = (0.76f * ghostPulse).coerceIn(0.32f, 0.92f)
            val x0 = px + metrics.pad + 0.5f
            val y0 = py + metrics.pad + 0.5f
            val s = (metrics.innerSize - 1f).coerceAtLeast(1f)
            drawRect(
                color = Color(0xFF0D0414),
                alpha = a * 0.35f,
                topLeft = Offset(x0, y0),
                size = Size(s, s)
            )
            // Wireframe X cross + hollow scanline frame
            drawRect(
                color = Color(0xFF53F3D9),
                alpha = a * 0.85f,
                topLeft = Offset(x0, y0),
                size = Size(s, s),
                style = Stroke(width = strokeW * 0.72f, pathEffect = DashEffect)
            )
            drawLine(ABYSSAL_CRIMSON, Offset(x0 + s * 0.16f, y0 + s * 0.16f), Offset(x0 + s * 0.84f, y0 + s * 0.84f), 1.1f, alpha = a * 0.7f)
            drawLine(QUANTUM_CYAN, Offset(x0 + s * 0.84f, y0 + s * 0.16f), Offset(x0 + s * 0.16f, y0 + s * 0.84f), 1.1f, alpha = a * 0.7f)
        }
        GhostStyleOption.PulseBeam -> {
            val a = (0.86f * ghostPulse).coerceIn(0.42f, 0.96f)
            val x0 = px + metrics.pad + 1f
            val y0 = py + metrics.pad + 1f
            val s = (metrics.innerSize - 2f).coerceAtLeast(1f)
            val capW = (strokeW * 1.1f).coerceIn(1.4f, 2.8f)
            drawRoundRect(
                color = palette.body,
                alpha = a * 0.18f,
                topLeft = Offset(x0, y0),
                size = Size(s, s),
                cornerRadius = metrics.cornerRadius
            )
            // Horizontal laser bars top & bottom + core photon
            drawLine(palette.bright, Offset(x0 + s * 0.12f, y0), Offset(x0 + s * 0.88f, y0), capW, StrokeCap.Round, alpha = a)
            drawLine(palette.bright, Offset(x0 + s * 0.12f, y0 + s), Offset(x0 + s * 0.88f, y0 + s), capW, StrokeCap.Round, alpha = a)
            drawCircle(Color.White, (s * 0.14f).coerceAtLeast(1.8f), Offset(cx, cy), alpha = a * 0.85f)
        }
        GhostStyleOption.RuneLock -> {
            val a = (0.86f * ghostPulse).coerceIn(0.42f, 0.96f)
            val x0 = px + metrics.pad + 0.5f
            val y0 = py + metrics.pad + 0.5f
            val s = (metrics.innerSize - 1f).coerceAtLeast(1f)
            val r = s * 0.42f
            val runePath = Path().apply {
                moveTo(cx, cy - r)
                lineTo(cx + r, cy)
                lineTo(cx, cy + r)
                lineTo(cx - r, cy)
                close()
            }
            drawRoundRect(
                color = ABYSSAL_CRIMSON,
                alpha = a * 0.12f,
                topLeft = Offset(x0, y0),
                size = Size(s, s),
                cornerRadius = metrics.cornerRadius
            )
            drawPath(runePath, ABYSSAL_CRIMSON, alpha = a * 0.9f, style = Stroke(width = strokeW * 0.95f))
            drawCircle(Color(0xFFFFD56B), (s * 0.11f).coerceAtLeast(1.4f), Offset(cx, cy), alpha = a)
        }
        GhostStyleOption.Glitched -> {
            val a = (0.88f * ghostPulse).coerceIn(0.45f, 0.96f)
            val x0 = px + metrics.pad
            val y0 = py + metrics.pad
            val s = metrics.innerSize
            val shift = (cellSize * 0.06f).coerceIn(1f, 2.2f)
            drawRect(GLITCH_CYAN.copy(alpha = a * 0.72f), Offset(x0 - shift, y0), Size(s, s), style = Stroke(strokeW * 0.8f))
            drawRect(GLITCH_CRIMSON.copy(alpha = a * 0.72f), Offset(x0 + shift, y0), Size(s, s), style = Stroke(strokeW * 0.8f))
            drawRect(Color.White.copy(alpha = a * 0.45f), Offset(x0, y0 + s * 0.42f), Size(s, (s * 0.14f).coerceAtLeast(1.5f)))
        }
        GhostStyleOption.StarlightOutline,
        GhostStyleOption.PrismShimmer,
        GhostStyleOption.VoidPulse,
        GhostStyleOption.TwinPhase -> {
            drawNewGhostStyleCell(
                style = ghostStyle,
                px = px,
                py = py,
                cellSize = cellSize,
                pad = metrics.pad,
                innerSize = metrics.innerSize,
                cornerRadius = metrics.cornerRadius,
                ghostPulse = ghostPulse,
                customTint = customGhostTint,
                strokeW = strokeW
            )
        }
    }
}

/**
 * Draws a cell styled by the equipped [BlockSkinOption] or [GhostStyleOption]
 * with minimal per-frame allocations so gameplay remains silky smooth.
 */
private fun DrawScope.drawCosmicCell(
    pieceType: PieceType,
    col: Float,
    row: Float,
    cellSize: Float,
    metrics: CellMetrics,
    threeD: Boolean,
    photoSensitivity: Boolean,
    blockSkin: BlockSkinOption = BlockSkinOption.Classic,
    ghostStyle: GhostStyleOption = GhostStyleOption.Classic,
    isGhost: Boolean = false,
    ghostPulse: Float = 1f,
    jellySquashY: Float = 0f,
    jellyShearX: Float = 0f,
    blockTexture: BlockTextureOption = BlockTextureOption.None,
    creationOverrides: Map<String, BlockCreationOverride> = emptyMap(),
    creationImages: Map<String, ImageBitmap> = emptyMap()
) {
    val palette = cellPaletteForSkin(pieceType, blockSkin)
    val px = col * cellSize
    val py = row * cellSize

    if (isGhost) {
        val gTint = overrideColorFor(creationOverrides, BlockCreationSlot.GHOST_STYLE, ghostStyle.id)
        drawGhostCell(palette, ghostStyle, px, py, cellSize, metrics, ghostPulse, gTint)
        return
    }

    when (blockSkin) {
        BlockSkinOption.Jelly -> {
            drawJellyCell(
                palette = palette,
                px = px,
                py = py,
                cellSize = cellSize,
                metrics = metrics,
                threeD = threeD,
                photoSensitivity = photoSensitivity,
                squashY = jellySquashY,
                shearX = jellyShearX
            )
        }

        BlockSkinOption.NeonWire -> {
            if (!photoSensitivity) {
                drawRoundRect(
                    color = palette.glow,
                    topLeft = Offset(px, py),
                    size = Size(cellSize, cellSize),
                    cornerRadius = CornerRadius(cellSize * 0.24f, cellSize * 0.24f)
                )
            }
            val x0 = px + metrics.pad
            val y0 = py + metrics.pad
            val s = metrics.innerSize
            val outlineW = (cellSize * 0.11f).coerceIn(1.8f, 3.6f)
            if (threeD) {
                val depth = (s * 0.15f).coerceIn(2.2f, 5.2f)
                val fs = (s - depth * 0.55f).coerceAtLeast(1f)
                drawRoundRect(
                    color = NeonCoreDark,
                    topLeft = Offset(x0, y0),
                    size = Size(s, s),
                    cornerRadius = metrics.cornerRadius
                )
                drawWireframeDepthBox(x0, y0, s, depth, palette.bright, outlineW, metrics.cornerRadius)
                drawRoundRect(
                    color = palette.body,
                    alpha = 0.24f,
                    topLeft = Offset(x0, y0),
                    size = Size(fs, fs),
                    cornerRadius = metrics.cornerRadius
                )
                drawRoundRect(
                    color = palette.bright,
                    topLeft = Offset(x0 + outlineW * 0.3f, y0 + outlineW * 0.3f),
                    size = Size((fs - outlineW * 0.6f).coerceAtLeast(1f), (fs - outlineW * 0.6f).coerceAtLeast(1f)),
                    cornerRadius = metrics.cornerRadius,
                    style = Stroke(width = outlineW)
                )
                val coreR = (cellSize * 0.12f).coerceAtLeast(1.8f)
                drawCircle(palette.body, coreR, Offset(x0 + fs * 0.5f, y0 + fs * 0.5f), alpha = 0.9f)
                drawCircle(Color.White, coreR * 0.45f, Offset(x0 + fs * 0.5f, y0 + fs * 0.5f), alpha = 0.95f)
            } else {
                drawRoundRect(
                    color = NeonCoreDark,
                    topLeft = Offset(x0, y0),
                    size = Size(s, s),
                    cornerRadius = metrics.cornerRadius
                )
                drawRoundRect(
                    color = palette.body,
                    alpha = 0.22f,
                    topLeft = Offset(x0, y0),
                    size = Size(s, s),
                    cornerRadius = metrics.cornerRadius
                )
                drawRoundRect(
                    color = palette.bright,
                    topLeft = Offset(x0 + outlineW * 0.35f, y0 + outlineW * 0.35f),
                    size = Size(
                        (s - outlineW * 0.7f).coerceAtLeast(1f),
                        (s - outlineW * 0.7f).coerceAtLeast(1f)
                    ),
                    cornerRadius = metrics.cornerRadius,
                    style = Stroke(width = outlineW)
                )
                val coreR = (cellSize * 0.13f).coerceAtLeast(2f)
                drawCircle(palette.body, coreR, Offset(px + cellSize * 0.5f, py + cellSize * 0.5f), alpha = 0.85f)
                drawCircle(Color.White, coreR * 0.45f, Offset(px + cellSize * 0.5f, py + cellSize * 0.5f), alpha = 0.9f)
            }
        }

        BlockSkinOption.CrystalGem -> {
            val pad = metrics.pad
            val s = metrics.innerSize
            val x0 = px + pad
            val y0 = py + pad
            val faceS = if (threeD) (s * 0.92f).coerceAtLeast(1f) else s
            val x1 = x0 + faceS
            val y1 = y0 + faceS
            val cx = x0 + faceS * 0.5f
            val cy = y0 + faceS * 0.5f
            val m = faceS * 0.22f

            if (!photoSensitivity) {
                drawRoundRect(
                    color = palette.glow,
                    topLeft = Offset(px, py),
                    size = Size(cellSize, cellSize),
                    cornerRadius = CornerRadius(cellSize * 0.2f, cellSize * 0.2f)
                )
            }
            if (threeD) {
                drawRect(
                    color = palette.deep.copy(alpha = 0.95f),
                    topLeft = Offset(x0 + s * 0.08f, y0 + s * 0.08f),
                    size = Size(faceS, faceS)
                )
            }
            val facetPath = Path().apply {
                moveTo(x0, y0)
                lineTo(x1, y0)
                lineTo(cx, cy)
                close()
            }
            val rightPath = Path().apply {
                moveTo(x1, y0)
                lineTo(x1, y1)
                lineTo(cx, cy)
                close()
            }
            val bottomPath = Path().apply {
                moveTo(x1, y1)
                lineTo(x0, y1)
                lineTo(cx, cy)
                close()
            }
            val leftPath = Path().apply {
                moveTo(x0, y1)
                lineTo(x0, y0)
                lineTo(cx, cy)
                close()
            }
            drawPath(facetPath, palette.bright)
            drawPath(leftPath, palette.body)
            drawPath(rightPath, palette.body.copy(alpha = if (threeD) 0.72f else 0.88f))
            drawPath(bottomPath, palette.deep)

            val tablePath = Path().apply {
                moveTo(cx, y0 + m)
                lineTo(x1 - m, cy)
                lineTo(cx, y1 - m)
                lineTo(x0 + m, cy)
                close()
            }
            drawPath(tablePath, Color.White.copy(alpha = if (photoSensitivity) 0.16f else if (threeD) 0.40f else 0.24f))
            drawPath(tablePath, Color.White.copy(alpha = if (threeD) 0.82f else 0.55f), style = Stroke(width = if (threeD) 1.3f else 0.9f))
            if (threeD) {
                drawLine(Color.White.copy(alpha = 0.85f), Offset(x0, y0), Offset(x1, y0), 1.6f)
                drawLine(Color.White.copy(alpha = 0.55f), Offset(x0, y0), Offset(x0, y1), 1.4f)
            }
            drawRect(Color.White.copy(alpha = 0.35f), Offset(x0, y0), Size(faceS, faceS), style = Stroke(width = 0.9f))
        }

        BlockSkinOption.RetroPixel -> {
            val pad = (cellSize * 0.03f).coerceAtLeast(0.8f)
            val s = (cellSize - pad * 2f).coerceAtLeast(1f)
            val x0 = px + pad
            val y0 = py + pad
            val b = (s * 0.17f).coerceIn(2f, 5.8f)
            drawRect(palette.body, Offset(x0, y0), Size(s, s))
            if (threeD) {
                drawChamferedBevel(
                    path = metrics.tempPath,
                    x0 = x0,
                    y0 = y0,
                    s = s,
                    b = b,
                    topColor = PixelWhiteHighlight,
                    leftColor = Color.White.copy(alpha = 0.44f),
                    rightColor = Color.Black.copy(alpha = 0.36f),
                    bottomColor = PixelBlackShadow
                )
                drawRect(
                    Color.White.copy(alpha = 0.65f),
                    Offset(x0 + b * 1.25f, y0 + b * 1.25f),
                    Size(b * 1.0f, b * 1.0f)
                )
            } else {
                drawRect(
                    Color.White.copy(alpha = 0.38f),
                    Offset(x0 + s * 0.16f, y0 + s * 0.16f),
                    Size(s * 0.14f, s * 0.14f)
                )
            }
            drawRect(Color.Black.copy(alpha = 0.65f), Offset(x0, y0), Size(s, s), style = Stroke(width = 1.0f))
        }

        BlockSkinOption.PastelCandy -> {
            val radius = CornerRadius(metrics.innerSize * 0.36f, metrics.innerSize * 0.36f)
            if (threeD) {
                drawRoundRect(
                    color = palette.deep.copy(alpha = 0.96f),
                    topLeft = Offset(px + metrics.pad + 1f, py + metrics.pad + metrics.bevel * 0.55f),
                    size = Size(metrics.innerSize - 1f, (metrics.innerSize - metrics.bevel * 0.55f).coerceAtLeast(1f)),
                    cornerRadius = radius
                )
                drawRoundRect(
                    color = palette.body,
                    topLeft = Offset(px + metrics.pad, py + metrics.pad),
                    size = Size(metrics.innerSize * 0.94f, metrics.innerSize * 0.84f),
                    cornerRadius = radius
                )
            } else {
                drawRoundRect(
                    color = palette.body,
                    topLeft = Offset(px + metrics.pad, py + metrics.pad),
                    size = Size(metrics.innerSize, metrics.innerSize),
                    cornerRadius = radius
                )
                drawRoundRect(
                    color = palette.deep.copy(alpha = 0.45f),
                    topLeft = Offset(px + metrics.pad, py + metrics.pad),
                    size = Size(metrics.innerSize, metrics.innerSize),
                    cornerRadius = radius,
                    style = Stroke(width = 1.0f)
                )
            }
            drawRoundRect(
                color = CandyGloss,
                topLeft = Offset(px + metrics.pad + metrics.innerSize * 0.18f, py + metrics.pad + metrics.innerSize * 0.12f),
                size = Size(metrics.innerSize * 0.60f, metrics.innerSize * 0.20f),
                cornerRadius = CornerRadius(metrics.innerSize * 0.14f, metrics.innerSize * 0.14f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.72f),
                radius = (cellSize * 0.055f).coerceAtLeast(1f),
                center = Offset(px + cellSize * 0.70f, py + cellSize * 0.68f)
            )
        }

        BlockSkinOption.SolarGold -> {
            val x0 = px + metrics.pad
            val y0 = py + metrics.pad
            val s = metrics.innerSize
            if (!photoSensitivity) {
                drawRoundRect(
                    color = Color(0x44FFBE3B),
                    topLeft = Offset(px, py),
                    size = Size(cellSize, cellSize),
                    cornerRadius = CornerRadius(cellSize * 0.24f, cellSize * 0.24f)
                )
            }
            drawRoundRect(
                color = GoldDeepBorder,
                topLeft = Offset(x0, y0),
                size = Size(s, s),
                cornerRadius = metrics.cornerRadius
            )
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(palette.bright, palette.body, palette.deep),
                    start = Offset(px, py),
                    end = Offset(px + cellSize, py + cellSize)
                ),
                topLeft = Offset(x0 + 1f, y0 + 1f),
                size = Size((s - 2f).coerceAtLeast(1f), (s - 2f).coerceAtLeast(1f)),
                cornerRadius = metrics.cornerRadius
            )
            if (threeD) {
                drawChamferedBevel(
                    path = metrics.tempPath,
                    x0 = x0 + 1f,
                    y0 = y0 + 1f,
                    s = (s - 2f).coerceAtLeast(1f),
                    b = metrics.bevel * 0.85f,
                    topColor = Color.White.copy(alpha = 0.44f),
                    leftColor = Color.White.copy(alpha = 0.22f),
                    rightColor = GoldDeepBorder.copy(alpha = 0.48f),
                    bottomColor = GoldDeepBorder.copy(alpha = 0.68f)
                )
            }
            drawRoundRect(
                color = GoldRimColor.copy(alpha = 0.85f),
                topLeft = Offset(x0 + 1f, y0 + 1f),
                size = Size((s - 2f).coerceAtLeast(1f), (s - 2f).coerceAtLeast(1f)),
                cornerRadius = metrics.cornerRadius,
                style = Stroke(width = (cellSize * 0.075f).coerceIn(1.2f, 2.5f))
            )
            drawLine(
                color = Color.White.copy(alpha = if (photoSensitivity) 0.25f else 0.55f),
                start = Offset(px + cellSize * 0.24f, py + cellSize * 0.72f),
                end = Offset(px + cellSize * 0.74f, py + cellSize * 0.22f),
                strokeWidth = (cellSize * 0.09f).coerceIn(1.5f, 3.2f),
                cap = StrokeCap.Round
            )
        }

        BlockSkinOption.TetroClassic -> {
            val pad = (cellSize * 0.03f).coerceAtLeast(0.8f)
            val s = (cellSize - pad * 2f).coerceAtLeast(1f)
            val x0 = px + pad
            val y0 = py + pad
            val b = (s * 0.14f).coerceIn(1.8f, 4.5f)
            drawRect(DMG_LIGHTEST, Offset(x0, y0), Size(s, s))
            drawRect(DMG_DARKEST, Offset(x0, y0), Size(s, s), style = Stroke(width = b))
            when (pieceType) {
                PieceType.O -> {
                    drawRect(DMG_LIGHT, Offset(x0 + b, y0 + b), Size(s - b * 2f, s - b * 2f))
                    drawRect(DMG_LIGHTEST, Offset(x0 + b * 2.1f, y0 + b * 2.1f), Size((s - b * 4.2f).coerceAtLeast(1f), (s - b * 4.2f).coerceAtLeast(1f)))
                }
                PieceType.I -> {
                    drawRect(DMG_DARK, Offset(x0 + b * 0.8f, y0 + b * 0.8f), Size(s - b * 1.6f, s - b * 1.6f))
                    drawRect(DMG_LIGHT, Offset(x0 + b * 1.4f, y0 + b * 1.4f), Size((s - b * 2.8f).coerceAtLeast(1f), (s - b * 2.8f).coerceAtLeast(1f)))
                    drawRect(DMG_LIGHTEST, Offset(x0 + b * 1.6f, y0 + b * 1.6f), Size((s - b * 3.2f).coerceAtLeast(1f), (b * 1.0f).coerceAtLeast(1f)))
                }
                PieceType.T -> {
                    drawRect(DMG_LIGHT, Offset(x0 + b, y0 + b), Size(s - b * 2f, s - b * 2f))
                    val inner = (s * 0.42f).coerceAtLeast(2f)
                    drawRect(DMG_DARKEST, Offset(x0 + (s - inner) * 0.5f, y0 + (s - inner) * 0.5f), Size(inner, inner))
                }
                PieceType.S, PieceType.Z -> {
                    drawRect(DMG_DARK, Offset(x0 + b, y0 + b), Size(s - b * 2f, s - b * 2f))
                    val dot = (s * 0.28f).coerceAtLeast(1.8f)
                    drawRect(DMG_LIGHTEST, Offset(x0 + (s - dot) * 0.5f, y0 + (s - dot) * 0.5f), Size(dot, dot))
                }
                PieceType.J, PieceType.L -> {
                    drawRect(DMG_DARK, Offset(x0 + b, y0 + b), Size(s - b * 2f, s - b * 2f))
                    drawRect(DMG_DARKEST, Offset(x0 + b * 1.6f, y0 + b * 1.6f), Size((s - b * 3.2f).coerceAtLeast(1f), (s - b * 3.2f).coerceAtLeast(1f)))
                    drawRect(DMG_LIGHT, Offset(x0 + b * 1.6f, y0 + b * 1.6f), Size((b * 1.1f).coerceAtLeast(1f), (b * 1.1f).coerceAtLeast(1f)))
                }
            }
            if (threeD) {
                drawChamferedBevel(
                    path = metrics.tempPath,
                    x0 = x0,
                    y0 = y0,
                    s = s,
                    b = b * 1.05f,
                    topColor = DMG_LIGHTEST.copy(alpha = 0.72f),
                    leftColor = DMG_LIGHTEST.copy(alpha = 0.42f),
                    rightColor = DMG_DARKEST.copy(alpha = 0.48f),
                    bottomColor = DMG_DARKEST.copy(alpha = 0.68f)
                )
            }
        }

        BlockSkinOption.AbyssalShard -> {
            if (!photoSensitivity) {
                drawRoundRect(
                    color = ABYSSAL_CRIMSON.copy(alpha = 0.24f),
                    topLeft = Offset(px, py),
                    size = Size(cellSize, cellSize),
                    cornerRadius = CornerRadius(cellSize * 0.2f, cellSize * 0.2f)
                )
            }
            val x0 = px + metrics.pad
            val y0 = py + metrics.pad
            val s = metrics.innerSize
            drawRoundRect(
                color = ABYSSAL_CORE,
                topLeft = Offset(x0, y0),
                size = Size(s, s),
                cornerRadius = metrics.cornerRadius
            )
            val crackPath = Path().apply {
                moveTo(x0 + s * 0.18f, y0 + s * 0.80f)
                lineTo(x0 + s * 0.48f, y0 + s * 0.50f)
                lineTo(x0 + s * 0.36f, y0 + s * 0.34f)
                lineTo(x0 + s * 0.82f, y0 + s * 0.18f)
            }
            drawPath(
                path = crackPath,
                color = ABYSSAL_CRIMSON,
                style = Stroke(width = (cellSize * 0.10f).coerceIn(1.5f, 3.0f), cap = StrokeCap.Round)
            )
            drawPath(
                path = crackPath,
                color = Color(0xFFFFB3C6),
                style = Stroke(width = (cellSize * 0.04f).coerceIn(0.8f, 1.4f), cap = StrokeCap.Round)
            )
            if (threeD) {
                drawChamferedBevel(
                    path = metrics.tempPath,
                    x0 = x0,
                    y0 = y0,
                    s = s,
                    b = metrics.bevel * 0.85f,
                    topColor = ABYSSAL_CRIMSON.copy(alpha = 0.38f),
                    leftColor = ABYSSAL_CRIMSON.copy(alpha = 0.20f),
                    rightColor = Color.Black.copy(alpha = 0.52f),
                    bottomColor = Color.Black.copy(alpha = 0.72f)
                )
            }
            drawRoundRect(
                color = ABYSSAL_CRIMSON.copy(alpha = 0.90f),
                topLeft = Offset(x0, y0),
                size = Size(s, s),
                cornerRadius = metrics.cornerRadius,
                style = Stroke(width = (cellSize * 0.08f).coerceIn(1.2f, 2.4f))
            )
            drawCircle(
                color = ABYSSAL_CRIMSON,
                radius = (cellSize * 0.085f).coerceAtLeast(1.4f),
                center = Offset(x0 + s * 0.72f, y0 + s * 0.72f),
                alpha = 0.85f
            )
        }

        BlockSkinOption.QuantumRift -> {
            val x0 = px + metrics.pad
            val y0 = py + metrics.pad
            val s = metrics.innerSize
            if (!photoSensitivity) {
                drawRoundRect(
                    color = QUANTUM_CYAN.copy(alpha = 0.22f),
                    topLeft = Offset(px, py),
                    size = Size(cellSize, cellSize),
                    cornerRadius = CornerRadius(cellSize * 0.22f, cellSize * 0.22f)
                )
            }
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(QUANTUM_DARK, Color(0xFF2B0A22)),
                    start = Offset(x0, y0),
                    end = Offset(x0 + s, y0 + s)
                ),
                topLeft = Offset(x0, y0),
                size = Size(s, s),
                cornerRadius = metrics.cornerRadius
            )
            val topHalf = Path().apply {
                moveTo(x0 + s * 0.14f, y0 + s * 0.14f)
                lineTo(x0 + s * 0.86f, y0 + s * 0.14f)
                lineTo(x0 + s * 0.14f, y0 + s * 0.86f)
                close()
            }
            val botHalf = Path().apply {
                moveTo(x0 + s * 0.86f, y0 + s * 0.86f)
                lineTo(x0 + s * 0.86f, y0 + s * 0.14f)
                lineTo(x0 + s * 0.14f, y0 + s * 0.86f)
                close()
            }
            drawPath(topHalf, QUANTUM_CYAN.copy(alpha = 0.42f))
            drawPath(botHalf, ABYSSAL_CRIMSON.copy(alpha = 0.42f))
            if (threeD) {
                drawChamferedBevel(
                    path = metrics.tempPath,
                    x0 = x0,
                    y0 = y0,
                    s = s,
                    b = metrics.bevel * 0.85f,
                    topColor = QUANTUM_CYAN.copy(alpha = 0.36f),
                    leftColor = QUANTUM_CYAN.copy(alpha = 0.20f),
                    rightColor = Color.Black.copy(alpha = 0.50f),
                    bottomColor = Color.Black.copy(alpha = 0.68f)
                )
            }
            drawLine(
                color = Color.White.copy(alpha = 0.90f),
                start = Offset(x0 + s * 0.18f, y0 + s * 0.82f),
                end = Offset(x0 + s * 0.82f, y0 + s * 0.18f),
                strokeWidth = (cellSize * 0.06f).coerceIn(1.0f, 2.0f),
                cap = StrokeCap.Round
            )
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(QUANTUM_CYAN, ABYSSAL_CRIMSON),
                    start = Offset(x0, y0),
                    end = Offset(x0 + s, y0 + s)
                ),
                topLeft = Offset(x0, y0),
                size = Size(s, s),
                cornerRadius = metrics.cornerRadius,
                style = Stroke(width = (cellSize * 0.085f).coerceIn(1.3f, 2.6f))
            )
        }

        BlockSkinOption.VoidCircuit -> {
            val x0 = px + metrics.pad
            val y0 = py + metrics.pad
            val s = metrics.innerSize
            val cx = x0 + s * 0.5f
            val cy = y0 + s * 0.5f
            if (!photoSensitivity) {
                drawRoundRect(
                    color = Color(0x3300E5FF),
                    topLeft = Offset(px, py),
                    size = Size(cellSize, cellSize),
                    cornerRadius = CornerRadius(cellSize * 0.18f, cellSize * 0.18f)
                )
            }
            drawRoundRect(
                color = Color(0xFF100E1B),
                topLeft = Offset(x0, y0),
                size = Size(s, s),
                cornerRadius = CornerRadius(s * 0.16f, s * 0.16f)
            )
            val traceColor = if (pieceType.ordinal % 2 == 0) QUANTUM_CYAN else ABYSSAL_CRIMSON
            if (threeD) {
                drawChamferedBevel(
                    path = metrics.tempPath,
                    x0 = x0,
                    y0 = y0,
                    s = s,
                    b = metrics.bevel * 0.85f,
                    topColor = traceColor.copy(alpha = 0.34f),
                    leftColor = traceColor.copy(alpha = 0.18f),
                    rightColor = Color.Black.copy(alpha = 0.54f),
                    bottomColor = Color.Black.copy(alpha = 0.72f)
                )
            }
            val traceW = (cellSize * 0.065f).coerceIn(1.0f, 2.0f)
            drawLine(traceColor, Offset(x0 + s * 0.16f, cy), Offset(cx - s * 0.12f, cy), traceW, StrokeCap.Round)
            drawLine(traceColor, Offset(cx + s * 0.12f, cy), Offset(x0 + s * 0.84f, cy), traceW, StrokeCap.Round)
            drawLine(traceColor, Offset(cx, y0 + s * 0.16f), Offset(cx, cy - s * 0.12f), traceW, StrokeCap.Round)
            drawLine(traceColor, Offset(cx, cy + s * 0.12f), Offset(cx, y0 + s * 0.84f), traceW, StrokeCap.Round)
            drawCircle(traceColor, (s * 0.15f).coerceAtLeast(1.8f), Offset(cx, cy))
            drawCircle(Color.White, (s * 0.06f).coerceAtLeast(0.8f), Offset(cx, cy))
            drawRoundRect(
                color = traceColor.copy(alpha = 0.88f),
                topLeft = Offset(x0, y0),
                size = Size(s, s),
                cornerRadius = CornerRadius(s * 0.16f, s * 0.16f),
                style = Stroke(width = (cellSize * 0.07f).coerceIn(1.2f, 2.2f))
            )
        }

        BlockSkinOption.PlasmaCore -> {
            val x0 = px + metrics.pad
            val y0 = py + metrics.pad
            val s = metrics.innerSize
            val cx = x0 + s * 0.5f
            val cy = y0 + s * 0.5f
            if (!photoSensitivity) {
                drawRoundRect(
                    color = palette.glow,
                    topLeft = Offset(px, py),
                    size = Size(cellSize, cellSize),
                    cornerRadius = CornerRadius(cellSize * 0.25f, cellSize * 0.25f)
                )
            }
            drawRoundRect(
                color = Color(0xFF0E0820),
                topLeft = Offset(x0, y0),
                size = Size(s, s),
                cornerRadius = metrics.cornerRadius
            )
            if (threeD) {
                drawChamferedBevel(
                    path = metrics.tempPath,
                    x0 = x0,
                    y0 = y0,
                    s = s,
                    b = metrics.bevel * 0.85f,
                    topColor = palette.bright.copy(alpha = 0.36f),
                    leftColor = palette.bright.copy(alpha = 0.18f),
                    rightColor = Color.Black.copy(alpha = 0.48f),
                    bottomColor = Color.Black.copy(alpha = 0.68f)
                )
            }
            drawRoundRect(
                color = palette.body.copy(alpha = 0.85f),
                topLeft = Offset(x0, y0),
                size = Size(s, s),
                cornerRadius = metrics.cornerRadius,
                style = Stroke(width = (cellSize * 0.07f).coerceIn(1.1f, 2.2f))
            )
            drawCircle(palette.body, s * 0.34f, Offset(cx, cy), alpha = 0.55f)
            drawCircle(palette.bright, s * 0.23f, Offset(cx, cy), alpha = 0.92f)
            drawCircle(Color.White, (s * 0.11f).coerceAtLeast(1.4f), Offset(cx, cy), alpha = 0.96f)
        }

        BlockSkinOption.HoloMatrix -> {
            val x0 = px + metrics.pad
            val y0 = py + metrics.pad
            val s = metrics.innerSize
            val corner = CornerRadius(s * 0.15f, s * 0.15f)
            if (!photoSensitivity) {
                drawRoundRect(
                    color = palette.body.copy(alpha = 0.18f),
                    topLeft = Offset(px, py),
                    size = Size(cellSize, cellSize),
                    cornerRadius = CornerRadius(cellSize * 0.20f, cellSize * 0.20f)
                )
            }
            if (threeD) {
                val depth = (s * 0.14f).coerceIn(2f, 4.8f)
                val fs = (s - depth * 0.55f).coerceAtLeast(1f)
                val outlineW = (cellSize * 0.08f).coerceIn(1.2f, 2.4f)
                drawWireframeDepthBox(x0, y0, s, depth, palette.bright, outlineW, corner)
                drawRoundRect(
                    color = palette.body.copy(alpha = 0.28f),
                    topLeft = Offset(x0, y0),
                    size = Size(fs, fs),
                    cornerRadius = corner
                )
                drawLine(palette.bright.copy(alpha = 0.55f), Offset(x0 + fs * 0.1f, y0 + fs * 0.32f), Offset(x0 + fs * 0.9f, y0 + fs * 0.32f), 1.1f)
                drawLine(palette.bright.copy(alpha = 0.45f), Offset(x0 + fs * 0.1f, y0 + fs * 0.55f), Offset(x0 + fs * 0.9f, y0 + fs * 0.55f), 1.1f)
                drawLine(palette.bright.copy(alpha = 0.55f), Offset(x0 + fs * 0.1f, y0 + fs * 0.78f), Offset(x0 + fs * 0.9f, y0 + fs * 0.78f), 1.1f)
                drawRoundRect(
                    color = palette.bright,
                    topLeft = Offset(x0, y0),
                    size = Size(fs, fs),
                    cornerRadius = corner,
                    style = Stroke(width = outlineW)
                )
            } else {
                drawRoundRect(
                    color = palette.body.copy(alpha = 0.24f),
                    topLeft = Offset(x0, y0),
                    size = Size(s, s),
                    cornerRadius = corner
                )
                drawLine(palette.bright.copy(alpha = 0.55f), Offset(x0 + s * 0.1f, y0 + s * 0.32f), Offset(x0 + s * 0.9f, y0 + s * 0.32f), 1.1f)
                drawLine(palette.bright.copy(alpha = 0.45f), Offset(x0 + s * 0.1f, y0 + s * 0.55f), Offset(x0 + s * 0.9f, y0 + s * 0.55f), 1.1f)
                drawLine(palette.bright.copy(alpha = 0.55f), Offset(x0 + s * 0.1f, y0 + s * 0.78f), Offset(x0 + s * 0.9f, y0 + s * 0.78f), 1.1f)
                drawRoundRect(
                    color = palette.bright,
                    topLeft = Offset(x0, y0),
                    size = Size(s, s),
                    cornerRadius = corner,
                    style = Stroke(width = (cellSize * 0.08f).coerceIn(1.2f, 2.4f))
                )
            }
        }

        BlockSkinOption.BloodMoon -> {
            val x0 = px + metrics.pad
            val y0 = py + metrics.pad
            val s = metrics.innerSize
            val cx = x0 + s * 0.5f
            val cy = y0 + s * 0.5f
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF280614), Color(0xFF0C0209))),
                topLeft = Offset(x0, y0),
                size = Size(s, s),
                cornerRadius = metrics.cornerRadius
            )
            if (threeD) {
                drawChamferedBevel(
                    path = metrics.tempPath,
                    x0 = x0,
                    y0 = y0,
                    s = s,
                    b = metrics.bevel * 0.85f,
                    topColor = Color(0xFFFF6E91).copy(alpha = 0.34f),
                    leftColor = Color(0xFFFF6E91).copy(alpha = 0.18f),
                    rightColor = Color.Black.copy(alpha = 0.52f),
                    bottomColor = Color.Black.copy(alpha = 0.72f)
                )
            }
            drawCircle(ABYSSAL_CRIMSON, s * 0.28f, Offset(cx, cy), alpha = 0.90f)
            drawCircle(Color(0xFF14030B), s * 0.21f, Offset(cx + s * 0.08f, cy - s * 0.04f))
            drawRoundRect(
                color = Color(0xFFFF6E91).copy(alpha = 0.85f),
                topLeft = Offset(x0, y0),
                size = Size(s, s),
                cornerRadius = metrics.cornerRadius,
                style = Stroke(width = (cellSize * 0.07f).coerceIn(1.1f, 2.2f))
            )
        }

        BlockSkinOption.Singularity -> {
            val x0 = px + metrics.pad
            val y0 = py + metrics.pad
            val s = metrics.innerSize
            val cx = x0 + s * 0.5f
            val cy = y0 + s * 0.5f
            if (!photoSensitivity) {
                drawRoundRect(
                    color = Color(0x38FF3366),
                    topLeft = Offset(px, py),
                    size = Size(cellSize, cellSize),
                    cornerRadius = CornerRadius(cellSize * 0.24f, cellSize * 0.24f)
                )
            }
            drawRoundRect(
                color = Color(0xFF05020A),
                topLeft = Offset(x0, y0),
                size = Size(s, s),
                cornerRadius = metrics.cornerRadius
            )
            if (threeD) {
                drawChamferedBevel(
                    path = metrics.tempPath,
                    x0 = x0,
                    y0 = y0,
                    s = s,
                    b = metrics.bevel * 0.85f,
                    topColor = QUANTUM_CYAN.copy(alpha = 0.34f),
                    leftColor = QUANTUM_CYAN.copy(alpha = 0.18f),
                    rightColor = Color.Black.copy(alpha = 0.54f),
                    bottomColor = Color.Black.copy(alpha = 0.72f)
                )
            }
            drawCircle(
                brush = Brush.sweepGradient(listOf(QUANTUM_CYAN, ABYSSAL_CRIMSON, Color(0xFFFFE57F), QUANTUM_CYAN)),
                radius = s * 0.34f,
                center = Offset(cx, cy),
                style = Stroke(width = (cellSize * 0.09f).coerceIn(1.4f, 2.8f))
            )
            drawCircle(Color.Black, s * 0.20f, Offset(cx, cy))
            drawRoundRect(
                color = QUANTUM_CYAN.copy(alpha = 0.65f),
                topLeft = Offset(x0, y0),
                size = Size(s, s),
                cornerRadius = metrics.cornerRadius,
                style = Stroke(width = 1.0f)
            )
        }
        BlockSkinOption.BlockOfCreation -> {
            val x0 = px + metrics.pad
            val y0 = py + metrics.pad
            val s = metrics.innerSize

            // Deep celestial prism foundation.
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF25134D),
                        Color(0xFF10152F),
                        Color(0xFF32134D)
                    ),
                    start = Offset(x0, y0),
                    end = Offset(x0 + s, y0 + s)
                ),
                topLeft = Offset(x0, y0),
                size = Size(s, s),
                cornerRadius = metrics.cornerRadius
            )

            // Origin prism facets.
            metrics.tempPath.reset()
            metrics.tempPath.moveTo(x0 + s * 0.5f, y0 + s * 0.12f)
            metrics.tempPath.lineTo(x0 + s * 0.88f, y0 + s * 0.5f)
            metrics.tempPath.lineTo(x0 + s * 0.5f, y0 + s * 0.88f)
            metrics.tempPath.lineTo(x0 + s * 0.12f, y0 + s * 0.5f)
            metrics.tempPath.close()

            drawPath(
                metrics.tempPath,
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF72F1FF),
                        Color(0xFF9B72FF),
                        Color(0xFFFFD477)
                    ),
                    start = Offset(x0, y0),
                    end = Offset(x0 + s, y0 + s)
                )
            )

            // Dimensional bevel.
            if (threeD) {
                drawChamferedBevel(
                    path = metrics.tempPath,
                    x0 = x0,
                    y0 = y0,
                    s = s,
                    b = metrics.bevel * 0.72f,
                    topColor = Color.White.copy(alpha = 0.38f),
                    leftColor = Color(0xFF72F1FF).copy(alpha = 0.24f),
                    rightColor = Color(0xFF160B30).copy(alpha = 0.55f),
                    bottomColor = Color.Black.copy(alpha = 0.68f)
                )
            }

            drawRoundRect(
                color = Color(0xFFB9A0FF),
                topLeft = Offset(x0, y0),
                size = Size(s, s),
                cornerRadius = metrics.cornerRadius,
                style = Stroke(
                    width = (cellSize * 0.075f).coerceIn(1.1f, 2.3f)
                )
            )
        }
        BlockSkinOption.Glitched -> {
            val x0 = px + metrics.pad
            val y0 = py + metrics.pad
            val s = metrics.innerSize
            val shift = (cellSize * 0.06f).coerceIn(1.0f, 2.4f)
            val colI = col.toInt()
            val rowI = row.toInt()
            val seed = colI * 3 + rowI * 5 + pieceType.ordinal

            if (!photoSensitivity) {
                drawRect(
                    color = GLITCH_CYAN.copy(alpha = 0.55f),
                    topLeft = Offset(x0 - shift, y0),
                    size = Size(s, s),
                    style = Stroke(width = 1.2f)
                )
                drawRect(
                    color = GLITCH_CRIMSON.copy(alpha = 0.55f),
                    topLeft = Offset(x0 + shift, y0),
                    size = Size(s, s),
                    style = Stroke(width = 1.2f)
                )
            }

            drawRect(Color(0xFF06030D), Offset(x0, y0), Size(s, s))
            drawRect(palette.body.copy(alpha = 0.26f), Offset(x0, y0), Size(s, s))

            drawRect(
                color = GLITCH_CYAN.copy(alpha = 0.18f),
                topLeft = Offset(x0, y0 + s * 0.08f),
                size = Size(s, s * 0.40f)
            )
            drawRect(
                color = GLITCH_CRIMSON.copy(alpha = 0.16f),
                topLeft = Offset(x0, y0 + s * 0.52f),
                size = Size(s, s * 0.40f)
            )

            val usableW = s * 0.80f
            val unitW = usableW / 15f
            val unitH = unitW
            val gx0 = x0 + s * 0.10f
            val line1Y = y0 + s * 0.14f
            val line2Y = y0 + s * 0.56f
            val flipRow = (colI + rowI) % 2

            for (chIdx in 0 until 4) {
                val cx = gx0 + chIdx * 4f * unitW
                val binGlyph = ARCADE_BINARY_GLYPHS[(chIdx + flipRow) and 1]
                val binColor = if ((chIdx + flipRow) % 2 == 0) GLITCH_GREEN else GLITCH_CYAN
                drawArcadeGlyph(binGlyph, cx, line1Y, unitW, unitH, binColor, alpha = 0.96f)

                val alphaGlyph = ARCADE_ALPHA_GLYPHS[(seed + chIdx) % ARCADE_ALPHA_GLYPHS.size]
                val alphaColor = if (chIdx % 2 == 0) Color.White else palette.bright
                drawArcadeGlyph(alphaGlyph, cx, line2Y, unitW, unitH, alphaColor, alpha = 0.96f)
            }

            if (threeD) {
                drawChamferedBevel(
                    path = metrics.tempPath,
                    x0 = x0,
                    y0 = y0,
                    s = s,
                    b = metrics.bevel * 0.72f,
                    topColor = GLITCH_CYAN.copy(alpha = 0.40f),
                    leftColor = GLITCH_CYAN.copy(alpha = 0.22f),
                    rightColor = Color.Black.copy(alpha = 0.55f),
                    bottomColor = Color.Black.copy(alpha = 0.75f)
                )
            }

            drawRect(
                color = palette.bright.copy(alpha = 0.88f),
                topLeft = Offset(x0, y0),
                size = Size(s, s),
                style = Stroke(width = (cellSize * 0.065f).coerceIn(1.0f, 2.0f))
            )
        }

        BlockSkinOption.StardustWeave,
        BlockSkinOption.TwinFlame -> {
            drawNewBlockSkinCell(
                skin = blockSkin,
                x0 = px + metrics.pad,
                y0 = py + metrics.pad,
                s = metrics.innerSize,
                cornerRadius = metrics.cornerRadius,
                baseColor = palette.body,
                brightColor = palette.bright,
                threeD = threeD,
                customTint = overrideColorFor(creationOverrides, BlockCreationSlot.BLOCK_SKIN, blockSkin.id)
            )
        }

        BlockSkinOption.Classic -> {
            val x0 = px + metrics.pad
            val y0 = py + metrics.pad
            val s = metrics.innerSize
            if (!photoSensitivity) {
                drawRoundRect(
                    color = palette.glow,
                    topLeft = Offset(px, py),
                    size = Size(cellSize, cellSize),
                    cornerRadius = CornerRadius(cellSize * 0.25f, cellSize * 0.25f)
                )
            }

            if (threeD) {
                // Chunky extruded 3D cube with lit top/left facets and deep bottom/right facets
                drawRoundRect(
                    color = palette.deep,
                    topLeft = Offset(x0, y0),
                    size = Size(s, s),
                    cornerRadius = metrics.cornerRadius
                )
                drawRoundRect(
                    color = palette.body,
                    topLeft = Offset(x0, y0),
                    size = Size(s * 0.92f, s * 0.88f),
                    cornerRadius = metrics.cornerRadius
                )
                val b = metrics.bevel
                drawChamferedBevel(
                    path = metrics.tempPath,
                    x0 = x0,
                    y0 = y0,
                    s = s,
                    b = b,
                    topColor = Color.White.copy(alpha = if (photoSensitivity) 0.28f else 0.46f),
                    leftColor = Color.White.copy(alpha = if (photoSensitivity) 0.16f else 0.25f),
                    rightColor = Color.Black.copy(alpha = 0.34f),
                    bottomColor = Color.Black.copy(alpha = 0.52f)
                )
                val rimColor = if (photoSensitivity) SpecularWhiteSoft else SpecularWhiteStrong
                val rimX = px + metrics.rimStartX
                val rimY = py + metrics.rimStartY
                drawLine(rimColor, Offset(rimX, py + metrics.pad + metrics.rimCornerSpan * 0.82f), Offset(rimX, rimY), metrics.rimW, StrokeCap.Round)
                drawLine(rimColor, Offset(rimX, rimY), Offset(px + metrics.pad + metrics.rimCornerSpan * 0.82f, rimY), metrics.rimW, StrokeCap.Round)
            } else {
                // Crisp, clean flat 2D cosmic tile (no drop-shadow or heavy bevel)
                drawRoundRect(
                    color = palette.body,
                    topLeft = Offset(x0, y0),
                    size = Size(s, s),
                    cornerRadius = metrics.cornerRadius
                )
                drawRoundRect(
                    color = palette.bright.copy(alpha = 0.42f),
                    topLeft = Offset(x0 + 0.5f, y0 + 0.5f),
                    size = Size((s - 1f).coerceAtLeast(1f), (s - 1f).coerceAtLeast(1f)),
                    cornerRadius = metrics.cornerRadius,
                    style = Stroke(width = (cellSize * 0.055f).coerceIn(1.0f, 1.8f))
                )
            }

            if (!photoSensitivity) {
                val cx = px + metrics.flareCenterX
                val cy = py + metrics.flareCenterY
                drawCircle(FlareOuter, metrics.flareR, Offset(cx, cy))
                drawCircle(FlareCore, metrics.flareCoreR, Offset(cx, cy))
                drawCircle(SpeckWhite, 1.2f, Offset(px + metrics.speck1X, py + metrics.speck1Y))
                drawCircle(SpeckWhite, 0.8f, Offset(px + metrics.speck2X, py + metrics.speck2Y))
                drawCircle(SpeckWhite, 0.9f, Offset(px + metrics.speck3X, py + metrics.speck3Y))
                drawCircle(SpeckWhite, 0.7f, Offset(px + metrics.speck4X, py + metrics.speck4Y))
            }
            drawRoundRect(
                color = CellBorder,
                topLeft = Offset(x0, y0),
                size = Size(s, s),
                cornerRadius = metrics.cornerRadius,
                style = Stroke(width = 0.8f)
            )
        }
    }
    // Apply custom Block of Creation image on the equipped block skin if configured
    val skinKey = BlockCreationOverride.buildKey(BlockCreationSlot.BLOCK_SKIN, blockSkin.id)
    val skinOverride = creationOverrides[skinKey]
    val customSkinBmp = creationImages[skinKey]
    val skinTint = overrideColorFor(creationOverrides, BlockCreationSlot.BLOCK_SKIN, blockSkin.id)
    if (customSkinBmp != null && (skinOverride?.useCustomImage == true || blockSkin == BlockSkinOption.BlockOfCreation)) {
        drawCustomScaledCellBitmap(
            bitmap = customSkinBmp,
            x0 = px + metrics.pad,
            y0 = py + metrics.pad,
            sizePx = metrics.innerSize,
            cornerRadius = metrics.cornerRadius,
            imageScale = skinOverride?.imageScale ?: 1f,
            clipPathBuf = metrics.tempPath,
            tintOverlay = skinTint
        )
    }

    // Apply optional block texture overlay (or custom texture image)
    val texKey = BlockCreationOverride.buildKey(BlockCreationSlot.BLOCK_TEXTURE, blockTexture.id)
    val texOverride = creationOverrides[texKey]
    val texTint = overrideColorFor(creationOverrides, BlockCreationSlot.BLOCK_TEXTURE, blockTexture.id)
    drawBlockTextureOverlay(
        texture = blockTexture,
        x0 = px + metrics.pad,
        y0 = py + metrics.pad,
        s = metrics.innerSize,
        cornerRadius = metrics.cornerRadius,
        colIndex = col.toInt(),
        rowIndex = row.toInt(),
        textureTint = texTint,
        customTexBitmap = if (texOverride?.useCustomImage == true) creationImages[texKey] else null,
        customTexScale = texOverride?.imageScale ?: 1f,
        clipPathBuf = metrics.tempPath
    )
}

private fun DrawScope.drawLineClearFx(
    clearedRows: List<Int>,
    progress: Float,
    clearFx: ClearFxOption,
    cellSize: Float,
    boardW: Float,
    photoSensitivity: Boolean,
    customFxTint: Color? = null
) {
    if (clearedRows.isEmpty() || progress <= 0f || progress >= 1f) return
    val fade = (1f - progress).coerceIn(0f, 1f)
    val safeMult = if (photoSensitivity) 0.42f else 1f

    for (rowIdx in clearedRows) {
        val yTop = rowIdx * cellSize
        val yMid = yTop + cellSize * 0.5f

        when (clearFx) {
            ClearFxOption.Classic -> {
                drawRect(
                    color = Color.White,
                    alpha = 0.65f * fade * safeMult,
                    topLeft = Offset(0f, yTop),
                    size = Size(boardW, cellSize)
                )
            }
            ClearFxOption.Starburst -> {
                drawRect(
                    color = Color(0xFFFFE57F),
                    alpha = 0.34f * fade * safeMult,
                    topLeft = Offset(0f, yTop),
                    size = Size(boardW, cellSize)
                )
                val sparkCount = 12
                for (i in 0 until sparkCount) {
                    val baseX = (i + 0.5f) / sparkCount * boardW
                    val angle = (i * 1.17f + rowIdx * 0.7f)
                    val spread = progress * cellSize * (1.2f + (i % 3) * 0.35f)
                    val sx = baseX + cos(angle) * spread * 0.6f
                    val sy = yMid + sin(angle) * spread * 0.85f
                    val r = (cellSize * (0.14f + 0.08f * (i % 2)) * fade).coerceAtLeast(1f)
                    val color = if (i % 2 == 0) Color(0xFFFFF4B8) else Color(0xFF9DEFFF)
                    drawCircle(color, radius = r, center = Offset(sx, sy), alpha = fade * safeMult)
                }
            }
            ClearFxOption.PrismWave -> {
                val sweepX = boardW * (-0.25f + progress * 1.5f)
                val bandW = boardW * 0.55f
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = PrismColors,
                        startX = sweepX - bandW * 0.5f,
                        endX = sweepX + bandW * 0.5f
                    ),
                    alpha = 0.72f * fade * safeMult,
                    topLeft = Offset(0f, yTop),
                    size = Size(boardW, cellSize)
                )
                drawLine(
                    color = Color.White,
                    start = Offset(0f, yMid),
                    end = Offset(boardW, yMid),
                    strokeWidth = (cellSize * 0.22f * fade).coerceAtLeast(1f),
                    alpha = 0.65f * fade * safeMult
                )
            }
            ClearFxOption.SupernovaRing -> {
                val ringCenters = 3
                for (i in 0 until ringCenters) {
                    val cx = (i + 0.5f) / ringCenters * boardW
                    val maxR = boardW * 0.26f
                    val r = maxR * (0.2f + progress * 0.8f)
                    drawCircle(
                        color = if (i == 1) Color(0xFFFFE57F) else Color(0xFFBA9BFF),
                        radius = r,
                        center = Offset(cx, yMid),
                        alpha = fade * 0.85f * safeMult,
                        style = Stroke(width = (cellSize * 0.16f * fade).coerceAtLeast(1.2f))
                    )
                }
                drawRect(
                    color = Color(0xFFEBD9FF),
                    alpha = 0.25f * fade * safeMult,
                    topLeft = Offset(0f, yTop),
                    size = Size(boardW, cellSize)
                )
            }
            ClearFxOption.RetroBlink -> {
                // Classic 1989 4-line blink erase bar (smooth fade under photo sensitivity)
                val blink = if (photoSensitivity) {
                    fade * 0.55f
                } else {
                    if (((progress * 5f).toInt() % 2) == 0) 0.92f * fade else 0.22f * fade
                }
                drawRect(
                    color = DMG_LIGHTEST,
                    alpha = blink,
                    topLeft = Offset(0f, yTop),
                    size = Size(boardW, cellSize)
                )
                drawRect(
                    color = DMG_DARKEST,
                    alpha = blink * 0.55f,
                    topLeft = Offset(0f, yTop),
                    size = Size(boardW, cellSize),
                    style = Stroke(width = (cellSize * 0.14f).coerceAtLeast(1.5f))
                )
            }
            ClearFxOption.VoidShatter -> {
                val collapseH = (cellSize * fade).coerceAtLeast(1.5f)
                val cy = yMid - collapseH * 0.5f
                drawRect(
                    brush = Brush.horizontalGradient(
                        listOf(ABYSSAL_CRIMSON, Color(0xFF150410), QUANTUM_CYAN)
                    ),
                    alpha = 0.85f * fade * safeMult,
                    topLeft = Offset(0f, cy),
                    size = Size(boardW, collapseH)
                )
                val shardCount = 10
                for (i in 0 until shardCount) {
                    val sx = (i + 0.5f) / shardCount * boardW
                    val dir = if (i % 2 == 0) -1f else 1f
                    val sy = yMid + dir * progress * cellSize * (1.1f + (i % 3) * 0.3f)
                    val sSize = (cellSize * 0.22f * fade).coerceAtLeast(1.5f)
                    drawRect(
                        color = if (i % 2 == 0) ABYSSAL_CRIMSON else QUANTUM_CYAN,
                        topLeft = Offset(sx - sSize * 0.5f, sy - sSize * 0.5f),
                        size = Size(sSize, sSize),
                        alpha = fade * safeMult
                    )
                }
            }
            ClearFxOption.GlitchCollapse -> {
                // RGB scanline tear (calm gradient fade if photoSensitivity is enabled)
                val shift = if (photoSensitivity) 0f else sin(progress * 26f) * cellSize * 0.65f * fade
                val bandH = (cellSize * 0.28f).coerceAtLeast(2f)
                drawRect(
                    color = ABYSSAL_CRIMSON,
                    alpha = 0.78f * fade * safeMult,
                    topLeft = Offset(shift, yTop + cellSize * 0.08f),
                    size = Size(boardW, bandH)
                )
                drawRect(
                    color = Color.White,
                    alpha = 0.72f * fade * safeMult,
                    topLeft = Offset(-shift * 0.5f, yMid - bandH * 0.5f),
                    size = Size(boardW, bandH)
                )
                drawRect(
                    color = QUANTUM_CYAN,
                    alpha = 0.78f * fade * safeMult,
                    topLeft = Offset(-shift, yTop + cellSize * 0.64f),
                    size = Size(boardW, bandH)
                )
            }
            ClearFxOption.MeteorShower -> {
                val count = 6
                for (i in 0 until count) {
                    val sx = ((i + 0.5f) / count * boardW) + progress * cellSize * 1.4f
                    val sy = yMid - progress * cellSize * 0.8f
                    val color = if (i % 2 == 0) Color(0xFFFFE57F) else Color(0xFF5DE6FF)
                    drawLine(
                        color = color,
                        start = Offset(sx - cellSize * 0.9f, sy + cellSize * 0.5f),
                        end = Offset(sx, sy),
                        strokeWidth = (cellSize * 0.16f * fade).coerceAtLeast(1.4f),
                        cap = StrokeCap.Round,
                        alpha = fade * 0.92f * safeMult
                    )
                    drawCircle(Color.White, (cellSize * 0.11f * fade).coerceAtLeast(1.2f), Offset(sx, sy), alpha = fade * safeMult)
                }
            }
            ClearFxOption.SingularityImplosion -> {
                val center = Offset(boardW * 0.5f, yMid)
                val maxR = boardW * 0.45f
                val r1 = (maxR * (1f - progress * 0.82f)).coerceAtLeast(2f)
                val r2 = (maxR * 0.65f * (1f - progress * 0.75f)).coerceAtLeast(1.5f)
                drawRect(
                    color = Color(0xFF0A020E),
                    alpha = 0.45f * fade * safeMult,
                    topLeft = Offset(0f, yTop),
                    size = Size(boardW, cellSize)
                )
                drawCircle(ABYSSAL_CRIMSON, r1, center, alpha = fade * 0.85f * safeMult, style = Stroke(width = (cellSize * 0.15f).coerceAtLeast(1.5f)))
                drawCircle(QUANTUM_CYAN, r2, center, alpha = fade * 0.90f * safeMult, style = Stroke(width = (cellSize * 0.11f).coerceAtLeast(1.2f)))
            }
            ClearFxOption.Glitched -> {
                val shift = if (photoSensitivity) 0f else sin(progress * 32f) * cellSize * 0.55f * fade
                drawRect(
                    color = GLITCH_CYAN,
                    alpha = 0.34f * fade * safeMult,
                    topLeft = Offset(shift * 0.6f, yTop + cellSize * 0.08f),
                    size = Size(boardW, cellSize * 0.32f)
                )
                drawRect(
                    color = GLITCH_CRIMSON,
                    alpha = 0.34f * fade * safeMult,
                    topLeft = Offset(-shift * 0.6f, yTop + cellSize * 0.56f),
                    size = Size(boardW, cellSize * 0.32f)
                )
                val unit = (cellSize * 0.10f).coerceAtLeast(1.2f)
                val cols = 10
                for (i in 0 until cols) {
                    val gx = (i + 0.25f) / cols * boardW + (if (i % 2 == 0) shift * 0.35f else -shift * 0.35f)
                    val gy = yTop + cellSize * 0.22f + (if (i % 2 == 0) -progress else progress) * cellSize * 0.38f
                    val glyph = if ((i + rowIdx) % 2 == 0) {
                        ARCADE_BINARY_GLYPHS[i and 1]
                    } else {
                        ARCADE_ALPHA_GLYPHS[(i + rowIdx) % ARCADE_ALPHA_GLYPHS.size]
                    }
                    val color = when (i % 3) {
                        0 -> GLITCH_CYAN
                        1 -> GLITCH_GREEN
                        else -> GLITCH_CRIMSON
                    }
                    drawArcadeGlyph(glyph, gx, gy, unit, unit, color, alpha = fade * safeMult)
                }
            }
            ClearFxOption.StardustCascade,
            ClearFxOption.CrimsonEclipse,
            ClearFxOption.ConvergenceBurst -> {
                drawNewClearFxRow(
                    clearFx = clearFx,
                    yTop = yTop,
                    yMid = yMid,
                    cellSize = cellSize,
                    boardW = boardW,
                    progress = progress,
                    fade = fade,
                    safeMult = safeMult,
                    customTint = customFxTint
                )
            }
        }
    }
}

private fun calculateGhostY(
    board: List<List<PieceType?>>,
    piece: ActivePiece,
    hazardCells: List<Pair<Int, Int>> = emptyList()
): Int {
    var ghostY = piece.y
    val matrix = piece.matrix
    val mRows = matrix.size
    while (true) {
        val nextY = ghostY + 1
        var collides = false
        for (y in 0 until mRows) {
            val row = matrix[y]
            val mCols = row.size
            val ny = nextY + y
            for (x in 0 until mCols) {
                if (row[x] == 0) continue
                val nx = piece.x + x
                if (nx < 0 || nx >= BOARD_WIDTH || ny >= BOARD_HEIGHT) {
                    collides = true
                    break
                }
                if (ny >= 0 && ny < board.size && nx < board[ny].size && board[ny][nx] != null) {
                    collides = true
                    break
                }
                if (ny >= 0 && hazardCells.any { it.first == nx && it.second == ny }) {
                    collides = true
                    break
                }
            }
            if (collides) break
        }
        if (collides) break
        ghostY = nextY
    }
    return ghostY
}

@Composable
fun CosmicBoardCanvas(
    board: List<List<PieceType?>>,
    currentPiece: ActivePiece?,
    threeD: Boolean,
    photoSensitivity: Boolean,
    modifier: Modifier = Modifier,
    blockSkinId: String = BlockSkinOption.Classic.id,
    ghostStyleId: String = GhostStyleOption.Classic.id,
    clearFxId: String = ClearFxOption.Classic.id,
    lastClearedRows: List<Int> = emptyList(),
    blockTextureId: String = BlockTextureOption.None.id,
    particleStyleId: String = ParticleStyleOption.Classic.id,
    borderStyleId: String = UiBorderOption.Classic.id,
    hazardCells: List<Pair<Int, Int>> = emptyList(),
    creationOverrides: Map<String, BlockCreationOverride> = emptyMap(),
    creationImages: Map<String, ImageBitmap> = emptyMap()
) {
    val blockSkin = remember(blockSkinId) { BlockSkinOption.fromId(blockSkinId) }
    val blockTexture = remember(blockTextureId) { BlockTextureOption.fromId(blockTextureId) }
    val particleStyle = remember(particleStyleId) { ParticleStyleOption.fromId(particleStyleId) }
    val borderOption = remember(borderStyleId) { UiBorderOption.fromId(borderStyleId) }
    val ghostStyle = remember(ghostStyleId) { GhostStyleOption.fromId(ghostStyleId) }
    val clearFx = remember(clearFxId) { ClearFxOption.fromId(clearFxId) }

    val ghostPulseState = if (photoSensitivity) {
        null
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "board_ghost_pulse")
        infiniteTransition.animateFloat(
            initialValue = 0.7f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(750, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ghost_pulse"
        )
    }

    val clearProgress = remember { Animatable(1f) }
    LaunchedEffect(lastClearedRows) {
        if (lastClearedRows.isNotEmpty()) {
            clearProgress.snapTo(0.02f)
            clearProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 340, easing = FastOutSlowInEasing)
            )
        }
    }

    val jellyPhysics = remember { JellyPhysicsState() }
    var jellyFrameTick by remember { mutableIntStateOf(0) }
    var prevBoardCells by remember { mutableIntStateOf(0) }
    var prevPieceX by remember { mutableIntStateOf(Int.MIN_VALUE) }
    var prevPieceY by remember { mutableIntStateOf(Int.MIN_VALUE) }
    var prevRotIdx by remember { mutableIntStateOf(-1) }
    var prevPieceType by remember { mutableStateOf<PieceType?>(null) }

    val boardCellCount = remember(board) {
        var count = 0
        for (r in board) {
            for (c in r) {
                if (c != null) count++
            }
        }
        count
    }

    LaunchedEffect(blockSkin, boardCellCount, currentPiece?.x, currentPiece?.y, currentPiece?.rotationIndex, currentPiece?.type) {
        if (blockSkin != BlockSkinOption.Jelly) {
            prevBoardCells = boardCellCount
            prevPieceX = currentPiece?.x ?: Int.MIN_VALUE
            prevPieceY = currentPiece?.y ?: Int.MIN_VALUE
            prevRotIdx = currentPiece?.rotationIndex ?: -1
            prevPieceType = currentPiece?.type
            return@LaunchedEffect
        }

        val lockedPiece = boardCellCount > prevBoardCells || (
            currentPiece != null &&
                prevPieceType != null &&
                prevPieceY >= 3 &&
                currentPiece.y <= 1
            )
        if (lockedPiece) {
            jellyPhysics.impactRow = (if (prevPieceY != Int.MIN_VALUE) prevPieceY.toFloat() else 16f) + 1.5f
            jellyPhysics.impactCol = (if (prevPieceX != Int.MIN_VALUE) prevPieceX.toFloat() else 4f) + 1.5f
            jellyPhysics.stackSquashVel += 7.4f
            jellyPhysics.stackSwayVel += if ((prevPieceX != Int.MIN_VALUE && prevPieceX < 4)) -3.2f else 3.2f
            jellyPhysics.impactWaveVel += 9.8f
            jellyPhysics.activeSquashVel += 4.2f
        } else if (currentPiece != null && prevPieceX != Int.MIN_VALUE) {
            val dx = currentPiece.x - prevPieceX
            val dy = currentPiece.y - prevPieceY
            if (dx != 0) {
                jellyPhysics.activeShearVel -= dx * 5.4f
                jellyPhysics.activeSquashVel += 1.2f
            }
            if (dy == 1) {
                jellyPhysics.activeSquashVel -= 1.6f
            } else if (dy >= 2) {
                jellyPhysics.activeSquashVel -= 3.8f
            }
            if (currentPiece.rotationIndex != prevRotIdx) {
                jellyPhysics.activeShearVel += 4.6f
                jellyPhysics.activeSquashVel += 3.2f
            }
        }
        if (boardCellCount == 0 && prevBoardCells > 0) {
            jellyPhysics.stackSquashY = 0f
            jellyPhysics.stackSquashVel = 0f
            jellyPhysics.stackSwayX = 0f
            jellyPhysics.stackSwayVel = 0f
            jellyPhysics.impactWaveAmp = 0f
            jellyPhysics.impactWaveVel = 0f
        }

        prevBoardCells = boardCellCount
        prevPieceX = currentPiece?.x ?: Int.MIN_VALUE
        prevPieceY = currentPiece?.y ?: Int.MIN_VALUE
        prevRotIdx = currentPiece?.rotationIndex ?: -1
        prevPieceType = currentPiece?.type
    }

    LaunchedEffect(blockSkin, lastClearedRows) {
        if (blockSkin == BlockSkinOption.Jelly && lastClearedRows.isNotEmpty()) {
            jellyPhysics.impactRow = lastClearedRows.average().toFloat()
            jellyPhysics.impactCol = BOARD_WIDTH * 0.5f
            jellyPhysics.stackSquashVel += 8.6f
            jellyPhysics.stackSwayVel += 4.8f
            jellyPhysics.impactWaveVel += 11.2f
        }
    }

    LaunchedEffect(blockSkin, photoSensitivity) {
        if (blockSkin != BlockSkinOption.Jelly || photoSensitivity) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = (frameNanos - lastNanos) / 1_000_000_000f
                    jellyPhysics.step(dt)
                    jellyFrameTick = (jellyFrameTick + 1) and 0x3FFFFFFF
                }
                lastNanos = frameNanos
            }
        }
    }

    val ghostY = remember(board, currentPiece, hazardCells) {
        if (currentPiece != null) calculateGhostY(board, currentPiece, hazardCells) else -1
    }

    val (frameStops, frameAccent) = remember(borderOption, creationOverrides) {
        boardFrameColors(borderOption, creationOverrides)
    }
    val outerFrameBrush = remember(frameStops) {
        Brush.linearGradient(colors = frameStops)
    }
    val outerBorderBrush = remember(frameAccent) {
        Brush.verticalGradient(listOf(frameAccent, frameAccent.copy(alpha = 0.55f), Color(0xFF281350)))
    }

    Box(
        modifier = modifier
            .aspectRatio(BOARD_WIDTH.toFloat() / BOARD_HEIGHT.toFloat())
            .shadow(
                elevation = if (photoSensitivity) 6.dp else 18.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = Color(0xFF6B45F2),
                spotColor = Color(0xFF9F7AFF)
            )
            .clip(RoundedCornerShape(20.dp))
            .background(outerFrameBrush)
            .border(width = 1.5.dp, brush = outerBorderBrush, shape = RoundedCornerShape(20.dp))
            .padding(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(14.dp))
                .background(CosmicBoardBg)
                .drawWithCache {
                    val cellSize = minOf(size.width / BOARD_WIDTH, size.height / BOARD_HEIGHT)
                    val boardW = cellSize * BOARD_WIDTH
                    val boardH = cellSize * BOARD_HEIGHT
                    val bracketLen = cellSize * 0.9f
                    val bracketColor = Color(0xFFC0A4FF)
                    val strokeW = 2.2f
                    val dotColor = Color(0x66B794FF)

                    onDrawBehind {
                        for (x in 0..BOARD_WIDTH) {
                            val lx = x * cellSize
                            drawLine(CosmicGridLine, Offset(lx, 0f), Offset(lx, boardH), 0.8f)
                        }
                        for (y in 0..BOARD_HEIGHT) {
                            val ly = y * cellSize
                            drawLine(CosmicGridLine, Offset(0f, ly), Offset(boardW, ly), 0.8f)
                        }
                        if (!photoSensitivity) {
                            for (x in 1 until BOARD_WIDTH) {
                                val lx = x * cellSize
                                for (y in 1 until BOARD_HEIGHT step 2) {
                                    drawCircle(dotColor, 1.0f, Offset(lx, y * cellSize))
                                }
                            }
                        }

                        drawLine(bracketColor, Offset(3f, 3f), Offset(3f + bracketLen, 3f), strokeW, StrokeCap.Round)
                        drawLine(bracketColor, Offset(3f, 3f), Offset(3f, 3f + bracketLen), strokeW, StrokeCap.Round)
                        drawLine(bracketColor, Offset(boardW - 3f, 3f), Offset(boardW - 3f - bracketLen, 3f), strokeW, StrokeCap.Round)
                        drawLine(bracketColor, Offset(boardW - 3f, 3f), Offset(boardW - 3f, 3f + bracketLen), strokeW, StrokeCap.Round)
                        drawLine(bracketColor, Offset(3f, boardH - 3f), Offset(3f + bracketLen, boardH - 3f), strokeW, StrokeCap.Round)
                        drawLine(bracketColor, Offset(3f, boardH - 3f), Offset(3f, boardH - 3f - bracketLen), strokeW, StrokeCap.Round)
                        drawLine(bracketColor, Offset(boardW - 3f, boardH - 3f), Offset(boardW - 3f - bracketLen, boardH - 3f), strokeW, StrokeCap.Round)
                        drawLine(bracketColor, Offset(boardW - 3f, boardH - 3f), Offset(boardW - 3f, boardH - 3f - bracketLen), strokeW, StrokeCap.Round)
                    }
                }
        ) {
            // LAYER 1: Locked blocks
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer()
            ) {
                val frameTick = jellyFrameTick
                val isJelly = blockSkin == BlockSkinOption.Jelly
                val cellSize = minOf(size.width / BOARD_WIDTH, size.height / BOARD_HEIGHT)
                val metrics = CellMetrics.forCellSize(cellSize)
                val rows = minOf(board.size, BOARD_HEIGHT)
                for (y in 0 until rows) {
                    val row = board[y]
                    val cols = minOf(row.size, BOARD_WIDTH)
                    for (x in 0 until cols) {
                        val cell = row[x]
                        if (cell != null) {
                            var jSquash = 0f
                            var jShear = 0f
                            if (isJelly && !photoSensitivity) {
                                val dist = abs(y - jellyPhysics.impactRow) + abs(x - jellyPhysics.impactCol) * 0.65f
                                val atten = exp(-dist * 0.24f)
                                val idle = sin(jellyPhysics.elapsedSec * 4.2f + y * 0.7f + x * 0.45f) * 0.045f
                                jSquash = jellyPhysics.stackSquashY * (0.45f + 0.55f * atten) +
                                    jellyPhysics.impactWaveAmp * atten * 0.55f + idle
                                jShear = jellyPhysics.stackSwayX * (0.4f + 0.6f * ((BOARD_HEIGHT - y) / BOARD_HEIGHT.toFloat())) +
                                    cos(jellyPhysics.elapsedSec * 3.5f + y * 0.55f + x * 0.4f) * 0.04f
                            }
                            drawCosmicCell(
                                pieceType = cell,
                                col = x.toFloat(),
                                row = y.toFloat(),
                                cellSize = cellSize,
                                metrics = metrics,
                                threeD = threeD,
                                photoSensitivity = photoSensitivity,
                                blockSkin = blockSkin,
                                jellySquashY = jSquash,
                                jellyShearX = jShear,
                                blockTexture = blockTexture,
                                creationOverrides = creationOverrides,
                                creationImages = creationImages
                            )
                        }
                    }
                }
                for ((hx, hy) in hazardCells) {
                    drawHazardCellOverlay(hx, hy, cellSize, photoSensitivity)
                }
                if (frameTick < 0) Unit // anchor state read cleanly
            }

            // LAYER 2: Falling active piece + ghost landing silhouette + clear FX
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer()
            ) {
                val frameTick = jellyFrameTick
                val isJelly = blockSkin == BlockSkinOption.Jelly
                val cellSize = minOf(size.width / BOARD_WIDTH, size.height / BOARD_HEIGHT)
                val metrics = CellMetrics.forCellSize(cellSize)

                if (currentPiece != null) {
                    val pulse = ghostPulseState?.value ?: 1f
                    val matrix = currentPiece.matrix
                    val mRows = matrix.size

                    if (ghostY > currentPiece.y) {
                        for (y in 0 until mRows) {
                            val row = matrix[y]
                            val mCols = row.size
                            val drawY = ghostY + y
                            if (drawY >= 0) {
                                for (x in 0 until mCols) {
                                    if (row[x] != 0) {
                                        drawCosmicCell(
                                            pieceType = currentPiece.type,
                                            col = (currentPiece.x + x).toFloat(),
                                            row = drawY.toFloat(),
                                            cellSize = cellSize,
                                            metrics = metrics,
                                            threeD = false,
                                            photoSensitivity = photoSensitivity,
                                            blockSkin = blockSkin,
                                            ghostStyle = ghostStyle,
                                            isGhost = true,
                                            ghostPulse = pulse,
                                            blockTexture = blockTexture,
                                            creationOverrides = creationOverrides,
                                            creationImages = creationImages
                                        )
                                    }
                                }
                            }
                        }
                    }

                    for (y in 0 until mRows) {
                        val row = matrix[y]
                        val mCols = row.size
                        val drawY = currentPiece.y + y
                        if (drawY >= 0) {
                            for (x in 0 until mCols) {
                                if (row[x] != 0) {
                                    var jSquash = 0f
                                    var jShear = 0f
                                    if (isJelly && !photoSensitivity) {
                                        val idle = sin(jellyPhysics.elapsedSec * 5.2f + y * 0.85f + x * 0.55f) * 0.055f
                                        jSquash = jellyPhysics.activeSquashY + idle
                                        jShear = jellyPhysics.activeShearX + cos(jellyPhysics.elapsedSec * 4.4f + y * 0.6f) * 0.05f
                                    }
                                    drawCosmicCell(
                                        pieceType = currentPiece.type,
                                        col = (currentPiece.x + x).toFloat(),
                                        row = drawY.toFloat(),
                                        cellSize = cellSize,
                                        metrics = metrics,
                                        threeD = threeD,
                                        photoSensitivity = photoSensitivity,
                                        blockSkin = blockSkin,
                                        jellySquashY = jSquash,
                                        jellyShearX = jShear,
                                        blockTexture = blockTexture,
                                        creationOverrides = creationOverrides,
                                        creationImages = creationImages
                                    )
                                }
                            }
                        }
                    }
                }

                if (lastClearedRows.isNotEmpty() && clearProgress.value < 1f) {
                    val fxTint = overrideColorFor(creationOverrides, BlockCreationSlot.CLEAR_FX, clearFx.id)
                    val pTint = overrideColorFor(creationOverrides, BlockCreationSlot.PARTICLE, particleStyle.id)
                    drawLineClearFx(
                        clearedRows = lastClearedRows,
                        progress = clearProgress.value,
                        clearFx = clearFx,
                        cellSize = cellSize,
                        boardW = cellSize * BOARD_WIDTH,
                        photoSensitivity = photoSensitivity,
                        customFxTint = fxTint
                    )
                    if (!photoSensitivity) {
                        val pProgress = clearProgress.value
                        lastClearedRows.forEach { rowIdx ->
                            for (colIdx in 0 until BOARD_WIDTH step 2) {
                                val burst = spawnParticleBurst(particleStyle, colIdx, rowIdx, cellSize, pTint)
                                burst.forEach { p ->
                                    val px = p.x + p.vx * pProgress * 0.55f
                                    val py = p.y + p.vy * pProgress * 0.55f
                                    val alpha = (1f - pProgress).coerceIn(0f, 1f)
                                    drawCircle(p.color, p.radius * (0.5f + 0.5f * alpha), Offset(px, py), alpha = alpha)
                                }
                            }
                        }
                    }
                }
                if (frameTick < 0) Unit
            }
        }
    }
}

@Composable
fun NextPieceCanvas(
    nextPiece: ActivePiece?,
    threeD: Boolean,
    photoSensitivity: Boolean,
    modifier: Modifier = Modifier,
    blockSkinId: String = BlockSkinOption.Classic.id,
    blockTextureId: String = BlockTextureOption.None.id,
    creationOverrides: Map<String, BlockCreationOverride> = emptyMap(),
    creationImages: Map<String, ImageBitmap> = emptyMap(),
    dimmed: Boolean = false
) {
    val blockSkin = remember(blockSkinId) { BlockSkinOption.fromId(blockSkinId) }
    val blockTexture = remember(blockTextureId) { BlockTextureOption.fromId(blockTextureId) }
    val nextBounce = remember { Animatable(0f) }
    LaunchedEffect(nextPiece?.type, blockSkin, photoSensitivity) {
        if (blockSkin == BlockSkinOption.Jelly && !photoSensitivity && nextPiece != null) {
            nextBounce.snapTo(0.28f)
            nextBounce.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
            )
        } else {
            nextBounce.snapTo(0f)
        }
    }
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .shadow(6.dp, RoundedCornerShape(12.dp), spotColor = Color(0x666546AA))
            .clip(RoundedCornerShape(12.dp))
            .background(CosmicBoardBg)
            .border(
                width = 1.2.dp,
                brush = Brush.verticalGradient(listOf(Color(0xFF7852D1), Color(0xFF2C194E))),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(4.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = if (dimmed) 0.42f else 1f }
        ) {
            val piece = nextPiece ?: return@Canvas
            val matrix = piece.type.previewMatrix
            val cellSize = minOf(size.width / 4f, size.height / 3f)
            val metrics = CellMetrics.forCellSize(cellSize)
            val mRows = matrix.size
            val mCols = matrix[0].size
            val ox = (size.width - mCols * cellSize) * 0.5f / cellSize
            val oy = (size.height - mRows * cellSize) * 0.5f / cellSize
            val bounceVal = nextBounce.value

            for (y in 0 until mRows) {
                val row = matrix[y]
                val cols = row.size
                for (x in 0 until cols) {
                    if (row[x] != 0) {
                        drawCosmicCell(
                            pieceType = piece.type,
                            col = ox + x,
                            row = oy + y,
                            cellSize = cellSize,
                            metrics = metrics,
                            threeD = threeD,
                            photoSensitivity = photoSensitivity,
                            blockSkin = blockSkin,
                            jellySquashY = if (blockSkin == BlockSkinOption.Jelly && !photoSensitivity) {
                                sin(bounceVal * 16f) * bounceVal
                            } else 0f,
                            jellyShearX = if (blockSkin == BlockSkinOption.Jelly && !photoSensitivity) {
                                cos(bounceVal * 12f) * bounceVal * 0.6f
                            } else 0f,
                            blockTexture = blockTexture,
                            creationOverrides = creationOverrides,
                            creationImages = creationImages
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BlockSkinPreviewSwatch(
    skin: BlockSkinOption,
    photoSensitivity: Boolean,
    modifier: Modifier = Modifier,
    threeD: Boolean = true
) {
    var jellyPhase by remember { mutableIntStateOf(0) }
    LaunchedEffect(skin, photoSensitivity) {
        if (skin != BlockSkinOption.Jelly || photoSensitivity) return@LaunchedEffect
        var startNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (startNanos == 0L) startNanos = frameNanos
                jellyPhase = (((frameNanos - startNanos) / 16_000_000L).toInt()) and 0x3FFFFFFF
            }
        }
    }

    Canvas(modifier = modifier) {
        val t = jellyPhase * 0.08f
        val isJelly = skin == BlockSkinOption.Jelly && !photoSensitivity
        val sq1 = if (isJelly) sin(t) * 0.14f else 0f
        val sh1 = if (isJelly) cos(t * 0.85f) * 0.16f else 0f
        val sq2 = if (isJelly) sin(t + 1.1f) * 0.14f else 0f
        val sh2 = if (isJelly) cos(t * 0.85f + 0.9f) * 0.16f else 0f
        val cellSize = minOf(size.width / 4f, size.height / 2f)
        val metrics = CellMetrics.forCellSize(cellSize)
        val ox = (size.width - cellSize * 4f) * 0.5f / cellSize
        val oy = (size.height - cellSize * 2f) * 0.5f / cellSize
        // Mini T + S-like multi-color showcase row
        drawCosmicCell(PieceType.T, ox + 1f, oy + 0f, cellSize, metrics, threeD = threeD, photoSensitivity = photoSensitivity, blockSkin = skin, jellySquashY = sq1, jellyShearX = sh1)
        drawCosmicCell(PieceType.I, ox + 0f, oy + 1f, cellSize, metrics, threeD = threeD, photoSensitivity = photoSensitivity, blockSkin = skin, jellySquashY = sq2, jellyShearX = sh2)
        drawCosmicCell(PieceType.T, ox + 1f, oy + 1f, cellSize, metrics, threeD = threeD, photoSensitivity = photoSensitivity, blockSkin = skin, jellySquashY = sq1, jellyShearX = sh1)
        drawCosmicCell(PieceType.O, ox + 2f, oy + 1f, cellSize, metrics, threeD = threeD, photoSensitivity = photoSensitivity, blockSkin = skin, jellySquashY = sq2, jellyShearX = sh2)
        drawCosmicCell(PieceType.Z, ox + 3f, oy + 1f, cellSize, metrics, threeD = threeD, photoSensitivity = photoSensitivity, blockSkin = skin, jellySquashY = sq1, jellyShearX = sh1)
    }
}

@Composable
fun GhostStylePreviewSwatch(
    ghostStyle: GhostStyleOption,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cellSize = minOf(size.width / 3f, size.height / 2f)
        val metrics = CellMetrics.forCellSize(cellSize)
        val ox = (size.width - cellSize * 3f) * 0.5f
        val oy = (size.height - cellSize * 2f) * 0.5f
        val p = cellPaletteForSkin(PieceType.I, BlockSkinOption.Classic)
        drawGhostCell(p, ghostStyle, ox + cellSize, oy, cellSize, metrics, 1f)
        drawGhostCell(p, ghostStyle, ox, oy + cellSize, cellSize, metrics, 1f)
        drawGhostCell(p, ghostStyle, ox + cellSize, oy + cellSize, cellSize, metrics, 1f)
        drawGhostCell(p, ghostStyle, ox + cellSize * 2f, oy + cellSize, cellSize, metrics, 1f)
    }
}

@Composable
fun ClearFxPreviewSwatch(
    clearFx: ClearFxOption,
    photoSensitivity: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cellSize = size.height * 0.72f
        val yMid = size.height * 0.5f
        val yTop = yMid - cellSize * 0.5f
        when (clearFx) {
            ClearFxOption.Classic -> {
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.7f),
                    topLeft = Offset(size.width * 0.08f, yTop + cellSize * 0.18f),
                    size = Size(size.width * 0.84f, cellSize * 0.64f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
            }
            ClearFxOption.Starburst -> {
                for (i in 0..6) {
                    val cx = size.width * (0.14f + i * 0.12f)
                    val cy = yMid + if (i % 2 == 0) -4f else 4f
                    val r = (cellSize * (if (i % 2 == 0) 0.22f else 0.14f))
                    drawCircle(
                        color = if (i % 2 == 0) Color(0xFFFFEC8B) else Color(0xFF9DEFFF),
                        radius = r,
                        center = Offset(cx, cy),
                        alpha = if (photoSensitivity) 0.55f else 0.92f
                    )
                }
            }
            ClearFxOption.PrismWave -> {
                drawRoundRect(
                    brush = Brush.horizontalGradient(PrismColors),
                    topLeft = Offset(size.width * 0.06f, yTop + cellSize * 0.2f),
                    size = Size(size.width * 0.88f, cellSize * 0.6f),
                    cornerRadius = CornerRadius(cellSize * 0.3f, cellSize * 0.3f),
                    alpha = if (photoSensitivity) 0.55f else 0.92f
                )
            }
            ClearFxOption.SupernovaRing -> {
                for (i in 0..2) {
                    val cx = size.width * (0.24f + i * 0.26f)
                    drawCircle(
                        color = if (i == 1) Color(0xFFFFE57F) else Color(0xFFBA9BFF),
                        radius = cellSize * 0.42f,
                        center = Offset(cx, yMid),
                        style = Stroke(width = 2.6f),
                        alpha = if (photoSensitivity) 0.55f else 0.92f
                    )
                }
            }
            ClearFxOption.RetroBlink -> {
                val segW = size.width * 0.18f
                for (i in 0..3) {
                    val sx = size.width * (0.06f + i * 0.23f)
                    drawRect(
                        color = if (i % 2 == 0) DMG_LIGHTEST else DMG_LIGHT,
                        topLeft = Offset(sx, yTop + cellSize * 0.18f),
                        size = Size(segW, cellSize * 0.64f)
                    )
                    drawRect(
                        color = DMG_DARKEST,
                        topLeft = Offset(sx, yTop + cellSize * 0.18f),
                        size = Size(segW, cellSize * 0.64f),
                        style = Stroke(width = 2f)
                    )
                }
            }
            ClearFxOption.VoidShatter -> {
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(ABYSSAL_CRIMSON, Color(0xFF150410), QUANTUM_CYAN)),
                    topLeft = Offset(size.width * 0.06f, yTop + cellSize * 0.22f),
                    size = Size(size.width * 0.88f, cellSize * 0.56f),
                    cornerRadius = CornerRadius(4f, 4f),
                    alpha = if (photoSensitivity) 0.60f else 0.94f
                )
                for (i in 0..4) {
                    val sx = size.width * (0.14f + i * 0.18f)
                    val sy = yMid + if (i % 2 == 0) -cellSize * 0.34f else cellSize * 0.34f
                    drawRect(
                        color = if (i % 2 == 0) ABYSSAL_CRIMSON else QUANTUM_CYAN,
                        topLeft = Offset(sx - 3f, sy - 3f),
                        size = Size(6f, 6f),
                        alpha = if (photoSensitivity) 0.55f else 0.92f
                    )
                }
            }
            ClearFxOption.GlitchCollapse -> {
                val bandH = (cellSize * 0.24f).coerceAtLeast(2f)
                drawRect(ABYSSAL_CRIMSON, Offset(size.width * 0.12f, yTop + cellSize * 0.08f), Size(size.width * 0.78f, bandH), alpha = if (photoSensitivity) 0.5f else 0.92f)
                drawRect(Color.White, Offset(size.width * 0.06f, yMid - bandH * 0.5f), Size(size.width * 0.88f, bandH), alpha = if (photoSensitivity) 0.5f else 0.88f)
                drawRect(QUANTUM_CYAN, Offset(size.width * 0.16f, yTop + cellSize * 0.68f), Size(size.width * 0.76f, bandH), alpha = if (photoSensitivity) 0.5f else 0.92f)
            }
            ClearFxOption.MeteorShower -> {
                for (i in 0..3) {
                    val sx = size.width * (0.22f + i * 0.20f)
                    val sy = yMid + if (i % 2 == 0) -cellSize * 0.14f else cellSize * 0.14f
                    val col = if (i % 2 == 0) Color(0xFFFFE57F) else Color(0xFF5DE6FF)
                    drawLine(col, Offset(sx - 18f, sy + 9f), Offset(sx, sy), 2.8f, StrokeCap.Round, alpha = if (photoSensitivity) 0.55f else 0.92f)
                    drawCircle(Color.White, 2.5f, Offset(sx, sy), alpha = if (photoSensitivity) 0.55f else 0.95f)
                }
            }
            ClearFxOption.SingularityImplosion -> {
                val c = Offset(size.width * 0.5f, yMid)
                drawCircle(ABYSSAL_CRIMSON, cellSize * 0.44f, c, style = Stroke(2.4f), alpha = if (photoSensitivity) 0.55f else 0.92f)
                drawCircle(QUANTUM_CYAN, cellSize * 0.26f, c, style = Stroke(2.0f), alpha = if (photoSensitivity) 0.55f else 0.92f)
                drawCircle(Color.Black, cellSize * 0.12f, c)
            }
            ClearFxOption.Glitched -> {
                val unit = (cellSize * 0.13f).coerceAtLeast(1.6f)
                val a = if (photoSensitivity) 0.55f else 0.92f
                drawRect(GLITCH_CYAN.copy(alpha = 0.26f), Offset(size.width * 0.06f, yTop + cellSize * 0.12f), Size(size.width * 0.86f, cellSize * 0.30f))
                drawRect(GLITCH_CRIMSON.copy(alpha = 0.26f), Offset(size.width * 0.10f, yTop + cellSize * 0.54f), Size(size.width * 0.84f, cellSize * 0.30f))
                val glyphs = arrayOf(ARCADE_GLYPH_1, ARCADE_GLYPH_0, ARCADE_GLYPH_A, ARCADE_GLYPH_B, ARCADE_GLYPH_C)
                val cols = arrayOf(GLITCH_GREEN, GLITCH_CYAN, Color.White, GLITCH_CRIMSON, GLITCH_GREEN)
                for (i in glyphs.indices) {
                    val gx = size.width * (0.12f + i * 0.17f)
                    val gy = yMid - unit * 2.5f
                    drawArcadeGlyph(glyphs[i], gx, gy, unit, unit, cols[i], alpha = a)
                }
            }
            ClearFxOption.StardustCascade,
            ClearFxOption.CrimsonEclipse,
            ClearFxOption.ConvergenceBurst -> {
                drawNewClearFxRow(
                    clearFx = clearFx,
                    yTop = yTop,
                    yMid = yMid,
                    cellSize = cellSize,
                    boardW = size.width,
                    progress = 0.45f,
                    fade = 0.9f,
                    safeMult = if (photoSensitivity) 0.55f else 1f,
                    customTint = null
                )
            }
        }
    }
}

