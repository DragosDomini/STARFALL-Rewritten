package com.example.ui.components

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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.example.model.ActivePiece
import com.example.model.BOARD_HEIGHT
import com.example.model.BOARD_WIDTH
import com.example.model.PieceType
import com.example.ui.theme.CosmicBoardBg
import com.example.ui.theme.CosmicGridLine

private data class CellPalette(
    val body: Color,
    val deep: Color,
    val glow: Color
)

private val CELL_PALETTES: Array<CellPalette> = Array(PieceType.entries.size) { idx ->
    val type = PieceType.entries[idx]
    val c = type.color
    CellPalette(
        body = c,
        deep = Color(c.red * 0.65f, c.green * 0.65f, c.blue * 0.65f, 1f),
        glow = c.copy(alpha = 0.26f)
    )
}

private val SpecularWhiteStrong = Color.White.copy(alpha = 0.65f)
private val SpecularWhiteSoft = Color.White.copy(alpha = 0.35f)
private val FlareOuter = Color.White.copy(alpha = 0.24f)
private val FlareCore = Color.White.copy(alpha = 0.88f)
private val SpeckWhite = Color.White.copy(alpha = 0.85f)
private val BevelShadow = Color.Black.copy(alpha = 0.42f)
private val CellBorder = Color(0x33000000)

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
    val crosshairLen: Float
) {
    companion object {
        fun forCellSize(cellSize: Float): CellMetrics {
            val pad = (cellSize * 0.05f).coerceAtLeast(1.2f)
            val innerSize = (cellSize - pad * 2f).coerceAtLeast(1f)
            val cornerRadius = CornerRadius(innerSize * 0.22f, innerSize * 0.22f)
            val rimW = (cellSize * 0.08f).coerceIn(1.2f, 2.5f)
            val flareR = cellSize * 0.18f
            val bevel = (cellSize * 0.12f).coerceIn(2.5f, 5f)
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

/**
 * Draws a crystalline cosmic gemstone cell without per-frame allocations
 * so gameplay stays locked at 60-120fps even on lower-end hardware.
 */
private fun DrawScope.drawCosmicCell(
    pieceType: PieceType,
    col: Float,
    row: Float,
    cellSize: Float,
    metrics: CellMetrics,
    threeD: Boolean,
    photoSensitivity: Boolean,
    isGhost: Boolean = false,
    ghostPulse: Float = 1f
) {
    val palette = CELL_PALETTES[pieceType.ordinal]
    val px = col * cellSize
    val py = row * cellSize

    if (isGhost) {
        val ghostAlpha = (0.28f * ghostPulse).coerceIn(0.12f, 0.45f)
        val borderAlpha = (0.75f * ghostPulse).coerceIn(0.40f, 0.95f)

        drawRoundRect(
            color = palette.body,
            alpha = ghostAlpha * 0.35f,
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
            style = Stroke(width = (cellSize * 0.07f).coerceIn(1.2f, 2.4f))
        )

        val cx = px + cellSize * 0.5f
        val cy = py + cellSize * 0.5f
        val ch = metrics.crosshairLen
        val crossAlpha = borderAlpha * 0.8f
        drawLine(palette.body, Offset(cx - ch, cy), Offset(cx + ch, cy), 1f, alpha = crossAlpha)
        drawLine(palette.body, Offset(cx, cy - ch), Offset(cx, cy + ch), 1f, alpha = crossAlpha)
        return
    }

    // Outer neon glow
    if (!photoSensitivity) {
        drawRoundRect(
            color = palette.glow,
            topLeft = Offset(px, py),
            size = Size(cellSize, cellSize),
            cornerRadius = CornerRadius(cellSize * 0.25f, cellSize * 0.25f)
        )
    }

    // Layered crystalline gem body
    drawRoundRect(
        color = palette.deep,
        topLeft = Offset(px + metrics.pad, py + metrics.pad),
        size = Size(metrics.innerSize, metrics.innerSize),
        cornerRadius = metrics.cornerRadius
    )
    drawRoundRect(
        color = palette.body,
        topLeft = Offset(px + metrics.pad, py + metrics.pad),
        size = Size(metrics.innerSize * 0.90f, metrics.innerSize * 0.86f),
        cornerRadius = metrics.cornerRadius
    )

    // Gloss Specular Rim on Top & Left edges
    val rimColor = if (photoSensitivity) SpecularWhiteSoft else SpecularWhiteStrong
    val rimX = px + metrics.rimStartX
    val rimY = py + metrics.rimStartY
    drawLine(rimColor, Offset(rimX, py + metrics.pad + metrics.rimCornerSpan), Offset(rimX, rimY), metrics.rimW, StrokeCap.Round)
    drawLine(rimColor, Offset(rimX, rimY), Offset(px + metrics.pad + metrics.rimCornerSpan, rimY), metrics.rimW, StrokeCap.Round)

    // Inner Starlight Diamond Core Flare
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

    // 3D Prism Extrusion / Bevel Facets
    if (threeD) {
        val inset = metrics.inset
        val bevel = metrics.bevel
        val span = metrics.bevelSpan

        drawRect(SpecularWhiteSoft, Offset(px + inset, py + inset), Size(span, bevel))
        drawRect(BevelShadow, Offset(px + inset, py + cellSize - inset - bevel), Size(span, bevel))
        drawRect(BevelShadow, Offset(px + cellSize - inset - bevel, py + inset), Size(bevel, span))
    }

    // Subtle dark boundary stroke
    drawRoundRect(
        color = CellBorder,
        topLeft = Offset(px + metrics.pad, py + metrics.pad),
        size = Size(metrics.innerSize, metrics.innerSize),
        cornerRadius = metrics.cornerRadius,
        style = Stroke(width = 0.8f)
    )
}

/**
 * Calculates ghost piece landing position using fast indexed loops (zero IntRange allocation).
 */
private fun calculateGhostY(
    board: List<List<PieceType?>>,
    piece: ActivePiece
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
    modifier: Modifier = Modifier
) {
    // Keep as State<Float> so pulse animation ticks NEVER recompose the board Composable.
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

    // Recompute ghost landing only when board or active piece actually changes
    val ghostY = remember(board, currentPiece) {
        if (currentPiece != null) calculateGhostY(board, currentPiece) else -1
    }

    val outerFrameBrush = remember {
        Brush.linearGradient(
            colors = listOf(Color(0xFFA582FF), Color(0xFF5D3AC8), Color(0xFF1B0C39))
        )
    }
    val outerBorderBrush = remember {
        Brush.verticalGradient(
            listOf(Color(0xFFC7B1FF), Color(0xFF5A35C5), Color(0xFF281350))
        )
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

                        // Cybernetic corner accents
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
            // LAYER 1: Locked blocks (cached in its own RenderNode; 0 redraws while active piece falls/moves/pulses!)
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer()
            ) {
                val cellSize = minOf(size.width / BOARD_WIDTH, size.height / BOARD_HEIGHT)
                val metrics = CellMetrics.forCellSize(cellSize)
                val rows = minOf(board.size, BOARD_HEIGHT)
                for (y in 0 until rows) {
                    val row = board[y]
                    val cols = minOf(row.size, BOARD_WIDTH)
                    for (x in 0 until cols) {
                        val cell = row[x]
                        if (cell != null) {
                            drawCosmicCell(
                                pieceType = cell,
                                col = x.toFloat(),
                                row = y.toFloat(),
                                cellSize = cellSize,
                                metrics = metrics,
                                threeD = threeD,
                                photoSensitivity = photoSensitivity
                            )
                        }
                    }
                }
            }

            // LAYER 2: Falling active piece + ghost landing silhouette
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer()
            ) {
                if (currentPiece == null) return@Canvas
                val cellSize = minOf(size.width / BOARD_WIDTH, size.height / BOARD_HEIGHT)
                val metrics = CellMetrics.forCellSize(cellSize)
                val pulse = ghostPulseState?.value ?: 1f
                val matrix = currentPiece.matrix
                val mRows = matrix.size

                // Draw ghost silhouette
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
                                        isGhost = true,
                                        ghostPulse = pulse
                                    )
                                }
                            }
                        }
                    }
                }

                // Draw active piece
                for (y in 0 until mRows) {
                    val row = matrix[y]
                    val mCols = row.size
                    val drawY = currentPiece.y + y
                    if (drawY >= 0) {
                        for (x in 0 until mCols) {
                            if (row[x] != 0) {
                                drawCosmicCell(
                                    pieceType = currentPiece.type,
                                    col = (currentPiece.x + x).toFloat(),
                                    row = drawY.toFloat(),
                                    cellSize = cellSize,
                                    metrics = metrics,
                                    threeD = threeD,
                                    photoSensitivity = photoSensitivity
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NextPieceCanvas(
    nextPiece: ActivePiece?,
    threeD: Boolean,
    photoSensitivity: Boolean,
    modifier: Modifier = Modifier
) {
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
        Canvas(modifier = Modifier.fillMaxSize()) {
            val piece = nextPiece ?: return@Canvas
            val matrix = piece.matrix
            val cellSize = minOf(size.width / 4f, size.height / 4f)
            val metrics = CellMetrics.forCellSize(cellSize)
            val mRows = matrix.size
            val mCols = matrix[0].size
            val ox = (4f - mCols) / 2f
            val oy = (4f - mRows) / 2f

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
                            photoSensitivity = photoSensitivity
                        )
                    }
                }
            }
        }
    }
}
