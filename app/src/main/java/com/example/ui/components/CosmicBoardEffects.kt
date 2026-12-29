package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.model.BlockCreationOverride
import com.example.model.BlockCreationSlot
import com.example.model.BlockSkinOption
import com.example.model.BlockTextureOption
import com.example.model.ClearFxOption
import com.example.model.GhostStyleOption
import com.example.model.HexColorUtils
import com.example.model.ParticleStyleOption
import com.example.model.UiBorderOption
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class ClearParticle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val radius: Float
)

fun overrideColorFor(
    overrides: Map<String, BlockCreationOverride>,
    slot: BlockCreationSlot,
    itemId: String
): Color? {
    val hex = overrides[BlockCreationOverride.buildKey(slot, itemId)]?.customColorHex ?: return null
    return HexColorUtils.parseColorIntOrNull(hex)?.let { Color(it) }
}

fun boardFrameColors(
    borderOption: UiBorderOption,
    overrides: Map<String, BlockCreationOverride>
): Pair<List<Color>, Color> {
    val custom = overrideColorFor(overrides, BlockCreationSlot.BORDER, borderOption.id)
    val accent = custom ?: borderOption.accentColor
    val stops = when (borderOption) {
        UiBorderOption.StarlightFiligree -> listOf(Color(0xFF422C10), Color(0xFF1D1233), Color(0xFF422C10))
        UiBorderOption.NeonCircuit -> listOf(Color(0xFF0A2E3D), Color(0xFF0C1226), Color(0xFF0A2E3D))
        UiBorderOption.CrimsonRunes -> listOf(Color(0xFF3A0818), Color(0xFF120612), Color(0xFF3A0818))
        UiBorderOption.ObsidianEdge -> listOf(Color(0xFF0A2029), Color(0xFF09060E), Color(0xFF2B0A18))
        UiBorderOption.TwinConvergence -> listOf(Color(0xFF3E2D0F), Color(0xFF151029), Color(0xFF0C3A47))
        UiBorderOption.Glitched -> listOf(Color(0xFF093844), Color(0xFF220A2A), Color(0xFF3D0C20))
        UiBorderOption.Classic -> listOf(Color(0xFF201442), Color(0xFF120A26), Color(0xFF201442))
    }
    return stops to accent
}

fun DrawScope.drawCustomScaledCellBitmap(
    bitmap: ImageBitmap,
    x0: Float,
    y0: Float,
    sizePx: Float,
    cornerRadius: CornerRadius,
    imageScale: Float,
    clipPathBuf: Path,
    tintOverlay: Color?
) {
    clipPathBuf.reset()
    clipPathBuf.addRoundRect(RoundRect(x0, y0, x0 + sizePx, y0 + sizePx, cornerRadius))
    val scaled = sizePx * imageScale.coerceIn(0.5f, 2.0f)
    val dx = (x0 + (sizePx - scaled) * 0.5f).toInt()
    val dy = (y0 + (sizePx - scaled) * 0.5f).toInt()
    val dst = IntSize(scaled.toInt().coerceAtLeast(1), scaled.toInt().coerceAtLeast(1))
    clipPath(clipPathBuf) {
        drawImage(
            image = bitmap,
            dstOffset = IntOffset(dx, dy),
            dstSize = dst
        )
        if (tintOverlay != null) {
            drawRect(tintOverlay.copy(alpha = 0.25f), Offset(x0, y0), Size(sizePx, sizePx))
        }
    }
}

fun DrawScope.drawBlockTextureOverlay(
    texture: BlockTextureOption,
    x0: Float,
    y0: Float,
    s: Float,
    cornerRadius: CornerRadius,
    colIndex: Int,
    rowIndex: Int,
    textureTint: Color?,
    customTexBitmap: ImageBitmap?,
    customTexScale: Float,
    clipPathBuf: Path
) {
    if (customTexBitmap != null) {
        drawCustomScaledCellBitmap(
            bitmap = customTexBitmap,
            x0 = x0,
            y0 = y0,
            sizePx = s,
            cornerRadius = cornerRadius,
            imageScale = customTexScale,
            clipPathBuf = clipPathBuf,
            tintOverlay = textureTint
        )
        return
    }
    if (texture == BlockTextureOption.None) return

    val stroke = (s * 0.045f).coerceIn(0.7f, 1.8f)
    val tint = textureTint ?: Color.White
    clipPathBuf.reset()
    clipPathBuf.addRoundRect(RoundRect(x0, y0, x0 + s, y0 + s, cornerRadius))
    clipPath(clipPathBuf) {
        when (texture) {
            BlockTextureOption.None -> Unit
            BlockTextureOption.BrushedMetal -> {
                for (i in 0..3) {
                    val off = (i * 0.28f) * s
                    drawLine(tint.copy(alpha = 0.18f), Offset(x0, y0 + off), Offset(x0 + s, y0 + off - s * 0.25f), strokeWidth = stroke)
                }
            }
            BlockTextureOption.NebulaDust -> {
                val seed = (colIndex * 31 + rowIndex * 17)
                val rng = Random(seed)
                repeat(4) {
                    val sx = x0 + rng.nextFloat() * s
                    val sy = y0 + rng.nextFloat() * s
                    drawCircle(tint.copy(alpha = 0.55f), radius = (s * 0.055f).coerceAtLeast(1f), center = Offset(sx, sy))
                }
            }
            BlockTextureOption.CrystalFacet -> {
                drawLine(tint.copy(alpha = 0.28f), Offset(x0, y0), Offset(x0 + s, y0 + s), strokeWidth = stroke)
                drawLine(tint.copy(alpha = 0.2f), Offset(x0 + s, y0), Offset(x0, y0 + s), strokeWidth = stroke)
            }
            BlockTextureOption.CircuitEtch -> {
                drawLine(tint.copy(alpha = 0.35f), Offset(x0 + s * 0.2f, y0 + s * 0.5f), Offset(x0 + s * 0.8f, y0 + s * 0.5f), strokeWidth = stroke)
                drawCircle(tint.copy(alpha = 0.45f), radius = s * 0.08f, center = Offset(x0 + s * 0.5f, y0 + s * 0.5f))
            }
            BlockTextureOption.ObsidianGrain -> {
                val crackColor = textureTint ?: Color(0xFFFF4D6D)
                drawLine(crackColor.copy(alpha = 0.55f), Offset(x0 + s * 0.15f, y0 + s * 0.2f), Offset(x0 + s * 0.55f, y0 + s * 0.6f), strokeWidth = stroke)
                drawLine(crackColor.copy(alpha = 0.45f), Offset(x0 + s * 0.55f, y0 + s * 0.6f), Offset(x0 + s * 0.85f, y0 + s * 0.42f), strokeWidth = stroke)
            }
            BlockTextureOption.VoidRune -> {
                val runeColor = textureTint ?: Color(0xFF00E5FF)
                drawRect(
                    runeColor.copy(alpha = 0.42f),
                    Offset(x0 + s * 0.26f, y0 + s * 0.26f),
                    Size(s * 0.48f, s * 0.48f),
                    style = Stroke(width = stroke)
                )
            }
            BlockTextureOption.TwinGlyph -> {
                val gold = textureTint ?: Color(0xFFFFE15B)
                val cyan = Color(0xFF00E5FF)
                drawLine(gold.copy(alpha = 0.5f), Offset(x0 + s * 0.2f, y0 + s * 0.2f), Offset(x0 + s * 0.8f, y0 + s * 0.8f), strokeWidth = stroke)
                drawLine(cyan.copy(alpha = 0.5f), Offset(x0 + s * 0.8f, y0 + s * 0.2f), Offset(x0 + s * 0.2f, y0 + s * 0.8f), strokeWidth = stroke)
            }
            BlockTextureOption.Glitched -> {
                drawRect(Color(0xFF00F0FF).copy(alpha = 0.35f), Offset(x0, y0 + s * 0.25f), Size(s, s * 0.12f))
                drawRect(Color(0xFFFF2A6D).copy(alpha = 0.35f), Offset(x0, y0 + s * 0.62f), Size(s, s * 0.12f))
            }
        }
    }
}

fun DrawScope.drawNewBlockSkinCell(
    skin: BlockSkinOption,
    x0: Float,
    y0: Float,
    s: Float,
    cornerRadius: CornerRadius,
    baseColor: Color,
    brightColor: Color,
    threeD: Boolean,
    customTint: Color?
) {
    val body = customTint ?: baseColor
    when (skin) {
        BlockSkinOption.TwinFlame -> {
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFD75B), body, Color(0xFFFF3366)),
                    start = Offset(x0, y0),
                    end = Offset(x0 + s, y0 + s)
                ),
                topLeft = Offset(x0, y0),
                size = Size(s, s),
                cornerRadius = cornerRadius
            )
            if (threeD) {
                drawRoundRect(
                    Color.White.copy(alpha = 0.38f),
                    Offset(x0 + s * 0.14f, y0 + s * 0.12f),
                    Size(s * 0.72f, s * 0.2f),
                    cornerRadius
                )
            }
            drawRoundRect(
                Color(0xFF00E5FF).copy(alpha = 0.75f),
                Offset(x0, y0),
                Size(s, s),
                cornerRadius,
                style = Stroke(width = (s * 0.06f).coerceIn(1f, 2f))
            )
        }
        else -> {
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(brightColor, body, body.copy(alpha = 0.85f)),
                    start = Offset(x0, y0),
                    end = Offset(x0 + s, y0 + s)
                ),
                topLeft = Offset(x0, y0),
                size = Size(s, s),
                cornerRadius = cornerRadius
            )
            drawCircle(
                Color.White.copy(alpha = 0.5f),
                radius = s * 0.12f,
                center = Offset(x0 + s * 0.5f, y0 + s * 0.5f)
            )
            drawRoundRect(
                Color(0xFFFFE8A3).copy(alpha = 0.65f),
                Offset(x0, y0),
                Size(s, s),
                cornerRadius,
                style = Stroke(width = (s * 0.055f).coerceIn(0.9f, 1.8f))
            )
        }
    }
}

fun DrawScope.drawNewGhostStyleCell(
    style: GhostStyleOption,
    px: Float,
    py: Float,
    cellSize: Float,
    pad: Float,
    innerSize: Float,
    cornerRadius: CornerRadius,
    ghostPulse: Float,
    customTint: Color?,
    strokeW: Float
) {
    val x0 = px + pad
    val y0 = py + pad
    val a = (0.82f * ghostPulse).coerceIn(0.35f, 0.95f)
    val base = customTint ?: when (style) {
        GhostStyleOption.StarlightOutline -> Color(0xFFFFE15B)
        GhostStyleOption.PrismShimmer -> Color(0xFF8BE9FD)
        GhostStyleOption.VoidPulse -> Color(0xFFFF3366)
        GhostStyleOption.TwinPhase -> Color(0xFF00E5FF)
        else -> Color.White
    }
    when (style) {
        GhostStyleOption.StarlightOutline -> {
            drawRoundRect(base.copy(alpha = a), Offset(x0, y0), Size(innerSize, innerSize), cornerRadius, style = Stroke(strokeW))
            drawCircle(base.copy(alpha = a), radius = (cellSize * 0.07f).coerceAtLeast(1.2f), center = Offset(x0 + 2f, y0 + 2f))
            drawCircle(base.copy(alpha = a), radius = (cellSize * 0.07f).coerceAtLeast(1.2f), center = Offset(x0 + innerSize - 2f, y0 + innerSize - 2f))
        }
        GhostStyleOption.PrismShimmer -> {
            drawRoundRect(
                brush = Brush.linearGradient(listOf(base.copy(alpha = a), Color(0xFFFF79C6).copy(alpha = a))),
                topLeft = Offset(x0, y0),
                size = Size(innerSize, innerSize),
                cornerRadius = cornerRadius,
                style = Stroke(strokeW * 1.1f)
            )
        }
        GhostStyleOption.VoidPulse -> {
            drawRoundRect(base.copy(alpha = a * 0.25f), Offset(x0, y0), Size(innerSize, innerSize), cornerRadius)
            drawRoundRect(Color(0xFF00E5FF).copy(alpha = a), Offset(x0, y0), Size(innerSize, innerSize), cornerRadius, style = Stroke(strokeW))
        }
        GhostStyleOption.TwinPhase -> {
            drawRoundRect(Color(0xFFFFE15B).copy(alpha = a), Offset(x0, y0), Size(innerSize, innerSize), cornerRadius, style = Stroke(strokeW))
            drawRoundRect(base.copy(alpha = a * 0.8f), Offset(x0 + 3f, y0 + 3f), Size((innerSize - 6f).coerceAtLeast(1f), (innerSize - 6f).coerceAtLeast(1f)), cornerRadius, style = Stroke(strokeW * 0.7f))
        }
        else -> {
            drawRoundRect(base.copy(alpha = a), Offset(x0, y0), Size(innerSize, innerSize), cornerRadius, style = Stroke(strokeW))
        }
    }
}

fun DrawScope.drawNewClearFxRow(
    clearFx: ClearFxOption,
    yTop: Float,
    yMid: Float,
    cellSize: Float,
    boardW: Float,
    progress: Float,
    fade: Float,
    safeMult: Float,
    customTint: Color?
) {
    val alpha = (fade * safeMult).coerceIn(0f, 1f)
    when (clearFx) {
        ClearFxOption.StardustCascade -> {
            val c = customTint ?: Color(0xFFFFE15B)
            val sweepX = boardW * progress
            drawRect(
                brush = Brush.horizontalGradient(listOf(Color.Transparent, c.copy(alpha = alpha), Color.Transparent), startX = sweepX - cellSize * 2f, endX = sweepX + cellSize * 2f),
                topLeft = Offset(0f, yTop),
                size = Size(boardW, cellSize)
            )
        }
        ClearFxOption.CrimsonEclipse -> {
            val c = customTint ?: Color(0xFFFF3366)
            drawRect(c.copy(alpha = alpha * 0.8f), Offset(0f, yTop), Size(boardW, cellSize))
            drawLine(Color.White.copy(alpha = alpha), Offset(0f, yMid), Offset(boardW, yMid), strokeWidth = (cellSize * 0.16f).coerceAtLeast(2f))
        }
        ClearFxOption.ConvergenceBurst -> {
            val gold = customTint ?: Color(0xFFFFE15B)
            val cyan = Color(0xFF00E5FF)
            drawRect(
                brush = Brush.horizontalGradient(listOf(gold.copy(alpha = alpha * 0.85f), Color.White.copy(alpha = alpha), cyan.copy(alpha = alpha * 0.85f))),
                topLeft = Offset(0f, yTop + cellSize * 0.1f),
                size = Size(boardW, cellSize * 0.8f)
            )
        }
        else -> {
            val c = customTint ?: Color.White
            drawRect(c.copy(alpha = alpha * 0.7f), Offset(0f, yTop), Size(boardW, cellSize))
        }
    }
}

fun DrawScope.drawHazardCellOverlay(
    hx: Int,
    hy: Int,
    cellSize: Float,
    photoSensitivity: Boolean
) {
    val px = hx * cellSize
    val py = hy * cellSize
    val alpha = if (photoSensitivity) 0.55f else 0.85f
    drawRect(Color(0xFF2B0816).copy(alpha = alpha), Offset(px + 1f, py + 1f), Size(cellSize - 2f, cellSize - 2f))
    drawRect(
        Color(0xFFFF3366).copy(alpha = alpha),
        Offset(px + 1f, py + 1f),
        Size(cellSize - 2f, cellSize - 2f),
        style = Stroke(width = (cellSize * 0.08f).coerceIn(1.2f, 2.5f))
    )
    drawLine(Color(0xFFFF88AA).copy(alpha = alpha), Offset(px + 4f, py + 4f), Offset(px + cellSize - 4f, py + cellSize - 4f), strokeWidth = 1.6f)
    drawLine(Color(0xFFFF88AA).copy(alpha = alpha), Offset(px + cellSize - 4f, py + 4f), Offset(px + 4f, py + cellSize - 4f), strokeWidth = 1.6f)
}

fun spawnParticleBurst(
    particleStyle: ParticleStyleOption,
    colIdx: Int,
    rowIdx: Int,
    cellSize: Float,
    customTint: Color?
): List<ClearParticle> {
    val cx = (colIdx + 0.5f) * cellSize
    val cy = (rowIdx + 0.5f) * cellSize
    val rng = Random(colIdx * 73 + rowIdx * 19 + particleStyle.ordinal * 13)
    val baseColors = when {
        customTint != null -> listOf(customTint, Color.White)
        particleStyle == ParticleStyleOption.StarDust -> listOf(Color(0xFFFFE15B), Color.White)
        particleStyle == ParticleStyleOption.CometTrail -> listOf(Color(0xFF72F1FF), Color(0xFFFFE15B))
        particleStyle == ParticleStyleOption.PrismSpark -> listOf(Color(0xFFFF79C6), Color(0xFF8BE9FD), Color(0xFF50FA7B))
        particleStyle == ParticleStyleOption.VoidAsh -> listOf(Color(0xFFFF3366), Color(0xFF6B0B24))
        particleStyle == ParticleStyleOption.QuantumBits -> listOf(Color(0xFF00E5FF), Color(0xFFB197FC))
        particleStyle == ParticleStyleOption.TwinSupernova -> listOf(Color(0xFFFFE15B), Color(0xFF00E5FF))
        particleStyle == ParticleStyleOption.Glitched -> listOf(Color(0xFF00F0FF), Color(0xFFFF2A6D), Color.White)
        else -> listOf(Color(0xFFB79CFF), Color.White)
    }
    return List(4) { i ->
        val angle = (i * (PI / 2.0)) + rng.nextDouble(-0.5, 0.5)
        val speed = (cellSize * (1.2f + rng.nextFloat() * 1.4f))
        ClearParticle(
            x = cx,
            y = cy,
            vx = (cos(angle) * speed).toFloat(),
            vy = (sin(angle) * speed).toFloat(),
            color = baseColors[i % baseColors.size],
            radius = (cellSize * (0.09f + rng.nextFloat() * 0.08f)).coerceIn(1.5f, 4.8f)
        )
    }
}
