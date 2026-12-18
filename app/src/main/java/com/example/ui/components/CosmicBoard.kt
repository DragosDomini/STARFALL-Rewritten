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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.model.ActivePiece
import com.example.model.BOARD_HEIGHT
import com.example.model.BOARD_WIDTH
import com.example.model.PieceType
import com.example.ui.theme.CosmicBoardBg
import com.example.ui.theme.CosmicBorderPrimary
import com.example.ui.theme.CosmicGridLine

/**
 * Draws a high-end cosmic gemstone cell with crystalline reflections and starlight core.
 */
private fun DrawScope.drawCosmicCell(
    color: Color,
    col: Float,
    row: Float,
    cellSize: Float,
    threeD: Boolean,
    photoSensitivity: Boolean,
    isGhost: Boolean = false,
    ghostPulse: Float = 1f
) {
    val px = col * cellSize
    val py = row * cellSize
    val pad = (cellSize * 0.05f).coerceAtLeast(1.2f)
    val innerSize = (cellSize - pad * 2f).coerceAtLeast(1f)
    val cornerRadius = CornerRadius(innerSize * 0.22f, innerSize * 0.22f)

    if (isGhost) {
        // Holographic neon ghost landing projection
        val ghostAlpha = (0.28f * ghostPulse).coerceIn(0.12f, 0.45f)
        val borderAlpha = (0.75f * ghostPulse).coerceIn(0.40f, 0.95f)

        // Soft holographic fill
        drawRoundRect(
            color = color.copy(alpha = ghostAlpha * 0.35f),
            topLeft = Offset(px + pad, py + pad),
            size = Size(innerSize, innerSize),
            cornerRadius = cornerRadius
        )

        // Crisp neon outline
        drawRoundRect(
            color = color.copy(alpha = borderAlpha),
            topLeft = Offset(px + pad + 0.5f, py + pad + 0.5f),
            size = Size(innerSize - 1f, innerSize - 1f),
            cornerRadius = cornerRadius,
            style = Stroke(width = (cellSize * 0.07f).coerceIn(1.2f, 2.4f))
        )

        // Tiny crosshair in center
        val cx = px + cellSize * 0.5f
        val cy = py + cellSize * 0.5f
        val ch = cellSize * 0.15f
        drawLine(
            color = color.copy(alpha = borderAlpha * 0.8f),
            start = Offset(cx - ch, cy),
            end = Offset(cx + ch, cy),
            strokeWidth = 1f
        )
        drawLine(
            color = color.copy(alpha = borderAlpha * 0.8f),
            start = Offset(cx, cy - ch),
            end = Offset(cx, cy + ch),
            strokeWidth = 1f
        )
        return
    }

    // Outer neon glow
    if (!photoSensitivity) {
        drawRoundRect(
            color = color.copy(alpha = 0.26f),
            topLeft = Offset(px, py),
            size = Size(cellSize, cellSize),
            cornerRadius = CornerRadius(cellSize * 0.25f, cellSize * 0.25f)
        )
    }

    // Main Crystal Gem Body with Multi-stop Gradient
    val gemBrush = Brush.linearGradient(
        colors = listOf(
            color.copy(alpha = 0.98f),
            color,
            color.copy(red = (color.red * 0.65f), green = (color.green * 0.65f), blue = (color.blue * 0.65f))
        ),
        start = Offset(px + pad, py + pad),
        end = Offset(px + cellSize - pad, py + cellSize - pad)
    )

    drawRoundRect(
        brush = gemBrush,
        topLeft = Offset(px + pad, py + pad),
        size = Size(innerSize, innerSize),
        cornerRadius = cornerRadius
    )

    // Gloss Specular Rim on Top & Left edges
    val highlightPath = Path().apply {
        moveTo(px + pad + innerSize * 0.15f, py + pad + innerSize * 0.85f)
        lineTo(px + pad + innerSize * 0.15f, py + pad + innerSize * 0.2f)
        lineTo(px + pad + innerSize * 0.85f, py + pad + innerSize * 0.2f)
    }
    drawPath(
        path = highlightPath,
        color = Color.White.copy(alpha = if (photoSensitivity) 0.35f else 0.65f),
        style = Stroke(width = (cellSize * 0.08f).coerceIn(1.2f, 2.5f), cap = StrokeCap.Round)
    )

    // Inner Starlight Diamond Core Flare
    if (!photoSensitivity) {
        val cx = px + cellSize * 0.42f
        val cy = py + cellSize * 0.40f
        val flareR = cellSize * 0.18f

        // Starburst center glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.90f), Color.White.copy(alpha = 0.15f), Color.Transparent),
                center = Offset(cx, cy),
                radius = flareR
            ),
            radius = flareR,
            center = Offset(cx, cy)
        )

        // Micro Starlight Specks
        val speckColor = Color.White.copy(alpha = 0.85f)
        drawCircle(speckColor, 1.2f, Offset(px + cellSize * 0.26f, py + cellSize * 0.26f))
        drawCircle(speckColor, 0.8f, Offset(px + cellSize * 0.72f, py + cellSize * 0.28f))
        drawCircle(speckColor, 0.9f, Offset(px + cellSize * 0.38f, py + cellSize * 0.70f))
        drawCircle(speckColor, 0.7f, Offset(px + cellSize * 0.76f, py + cellSize * 0.68f))
    }

    // 3D Prism Extrusion / Bevel Facets
    if (threeD) {
        val bevel = (cellSize * 0.12f).coerceIn(2.5f, 5f)
        val inset = pad + 0.5f

        // Top Highlight Bevel
        drawRect(
            color = Color.White.copy(alpha = 0.35f),
            topLeft = Offset(px + inset, py + inset),
            size = Size((cellSize - inset * 2f).coerceAtLeast(1f), bevel)
        )
        // Bottom Shadow Bevel
        drawRect(
            color = Color.Black.copy(alpha = 0.42f),
            topLeft = Offset(px + inset, py + cellSize - inset - bevel),
            size = Size((cellSize - inset * 2f).coerceAtLeast(1f), bevel)
        )
        // Right Shadow Bevel
        drawRect(
            color = Color.Black.copy(alpha = 0.42f),
            topLeft = Offset(px + cellSize - inset - bevel, py + inset),
            size = Size(bevel, (cellSize - inset * 2f).coerceAtLeast(1f))
        )
    }

    // Subtle dark boundary stroke
    drawRoundRect(
        color = Color(0x33000000),
        topLeft = Offset(px + pad, py + pad),
        size = Size(innerSize, innerSize),
        cornerRadius = cornerRadius,
        style = Stroke(width = 0.8f)
    )
}

/**
 * Calculates ghost piece landing position (hard drop target).
 */
private fun calculateGhostY(
    board: List<List<PieceType?>>,
    piece: ActivePiece
): Int {
    var ghostY = piece.y
    while (true) {
        val nextY = ghostY + 1
        var collides = false
        for (y in piece.matrix.indices) {
            for (x in piece.matrix[y].indices) {
                if (piece.matrix[y][x] == 0) continue
                val nx = piece.x + x
                val ny = nextY + y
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
    val infiniteTransition = rememberInfiniteTransition(label = "board_ghost_pulse")
    val ghostPulse by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ghost_pulse"
    )

    Box(
        modifier = modifier
            .aspectRatio(BOARD_WIDTH.toFloat() / BOARD_HEIGHT.toFloat())
            .shadow(
                elevation = if (photoSensitivity) 6.dp else 22.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = Color(0xFF6B45F2),
                spotColor = Color(0xFF9F7AFF)
            )
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFA582FF),
                        Color(0xFF5D3AC8),
                        Color(0xFF1B0C39)
                    )
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFC7B1FF), Color(0xFF5A35C5), Color(0xFF281350))
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(6.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(14.dp))
                .background(CosmicBoardBg)
        ) {
            val cellSize = minOf(size.width / BOARD_WIDTH, size.height / BOARD_HEIGHT)
            val boardW = cellSize * BOARD_WIDTH
            val boardH = cellSize * BOARD_HEIGHT

            // Grid lines with cosmic styling
            for (x in 0..BOARD_WIDTH) {
                drawLine(
                    color = CosmicGridLine,
                    start = Offset(x * cellSize, 0f),
                    end = Offset(x * cellSize, boardH),
                    strokeWidth = 0.8f
                )
            }
            for (y in 0..BOARD_HEIGHT) {
                drawLine(
                    color = CosmicGridLine,
                    start = Offset(0f, y * cellSize),
                    end = Offset(boardW, y * cellSize),
                    strokeWidth = 0.8f
                )
            }

            // Grid intersection stars
            if (!photoSensitivity) {
                val dotColor = Color(0x66B794FF)
                for (x in 1 until BOARD_WIDTH) {
                    for (y in 1 until BOARD_HEIGHT step 2) {
                        drawCircle(dotColor, 1.0f, Offset(x * cellSize, y * cellSize))
                    }
                }
            }

            // 1. Locked Board Blocks
            for (y in 0 until minOf(board.size, BOARD_HEIGHT)) {
                val row = board[y]
                for (x in 0 until minOf(row.size, BOARD_WIDTH)) {
                    val cell = row[x]
                    if (cell != null) {
                        drawCosmicCell(
                            color = cell.color,
                            col = x.toFloat(),
                            row = y.toFloat(),
                            cellSize = cellSize,
                            threeD = threeD,
                            photoSensitivity = photoSensitivity
                        )
                    }
                }
            }

            // 2. Ghost Landing Silhouette
            if (currentPiece != null) {
                val ghostY = calculateGhostY(board, currentPiece)
                // Only draw ghost piece if it's lower than current piece position
                if (ghostY > currentPiece.y) {
                    val matrix = currentPiece.matrix
                    for (y in matrix.indices) {
                        for (x in matrix[y].indices) {
                            if (matrix[y][x] != 0) {
                                val drawY = ghostY + y
                                val drawX = currentPiece.x + x
                                if (drawY >= 0) {
                                    drawCosmicCell(
                                        color = currentPiece.type.color,
                                        col = drawX.toFloat(),
                                        row = drawY.toFloat(),
                                        cellSize = cellSize,
                                        threeD = false,
                                        photoSensitivity = photoSensitivity,
                                        isGhost = true,
                                        ghostPulse = if (photoSensitivity) 1f else ghostPulse
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Active Falling Piece
                val matrix = currentPiece.matrix
                for (y in matrix.indices) {
                    for (x in matrix[y].indices) {
                        if (matrix[y][x] != 0) {
                            val drawY = currentPiece.y + y
                            val drawX = currentPiece.x + x
                            if (drawY >= 0) {
                                drawCosmicCell(
                                    color = currentPiece.type.color,
                                    col = drawX.toFloat(),
                                    row = drawY.toFloat(),
                                    cellSize = cellSize,
                                    threeD = threeD,
                                    photoSensitivity = photoSensitivity
                                )
                            }
                        }
                    }
                }
            }

            // Cybernetic Corner Accents
            val bracketLen = cellSize * 0.9f
            val bracketColor = Color(0xFFC0A4FF)
            val strokeW = 2.2f

            // Top Left Bracket
            drawLine(bracketColor, Offset(3f, 3f), Offset(3f + bracketLen, 3f), strokeW, StrokeCap.Round)
            drawLine(bracketColor, Offset(3f, 3f), Offset(3f, 3f + bracketLen), strokeW, StrokeCap.Round)

            // Top Right Bracket
            drawLine(bracketColor, Offset(boardW - 3f, 3f), Offset(boardW - 3f - bracketLen, 3f), strokeW, StrokeCap.Round)
            drawLine(bracketColor, Offset(boardW - 3f, 3f), Offset(boardW - 3f, 3f + bracketLen), strokeW, StrokeCap.Round)

            // Bottom Left Bracket
            drawLine(bracketColor, Offset(3f, boardH - 3f), Offset(3f + bracketLen, boardH - 3f), strokeW, StrokeCap.Round)
            drawLine(bracketColor, Offset(3f, boardH - 3f), Offset(3f, boardH - 3f - bracketLen), strokeW, StrokeCap.Round)

            // Bottom Right Bracket
            drawLine(bracketColor, Offset(boardW - 3f, boardH - 3f), Offset(boardW - 3f - bracketLen, boardH - 3f), strokeW, StrokeCap.Round)
            drawLine(bracketColor, Offset(boardW - 3f, boardH - 3f), Offset(boardW - 3f, boardH - 3f - bracketLen), strokeW, StrokeCap.Round)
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
            val ox = (4f - matrix[0].size) / 2f
            val oy = (4f - matrix.size) / 2f

            for (y in matrix.indices) {
                for (x in matrix[y].indices) {
                    if (matrix[y][x] != 0) {
                        drawCosmicCell(
                            color = piece.type.color,
                            col = ox + x,
                            row = oy + y,
                            cellSize = cellSize,
                            threeD = threeD,
                            photoSensitivity = photoSensitivity
                        )
                    }
                }
            }
        }
    }
}
