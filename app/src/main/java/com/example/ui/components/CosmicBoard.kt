package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import com.example.model.ActivePiece
import com.example.model.BOARD_HEIGHT
import com.example.model.BOARD_WIDTH
import com.example.model.PieceType
import com.example.ui.theme.CosmicBoardBg
import com.example.ui.theme.CosmicGridLine

private fun DrawScope.drawCosmicCell(
    color: Color,
    col: Float,
    row: Float,
    cellSize: Float,
    threeD: Boolean,
    photoSensitivity: Boolean
) {
    val px = col * cellSize
    val py = row * cellSize
    val pad = (cellSize * 0.035f).coerceAtLeast(1f)
    val innerSize = (cellSize - pad * 2f).coerceAtLeast(1f)

    // Outer glow aura
    if (!photoSensitivity) {
        drawRect(
            color = color.copy(alpha = 0.22f),
            topLeft = Offset(px - 2f, py - 2f),
            size = Size(cellSize + 4f, cellSize + 4f)
        )
    }

    // Solid base color
    drawRect(
        color = color,
        topLeft = Offset(px + pad, py + pad),
        size = Size(innerSize, innerSize)
    )

    // Cosmic radial highlight/shade matching game.js
    val radial = Brush.radialGradient(
        colorStops = arrayOf(
            0.00f to Color.White.copy(alpha = 0.38f),
            0.25f to Color.White.copy(alpha = 0.10f),
            0.70f to Color.Black.copy(alpha = 0.10f),
            1.00f to Color.Black.copy(alpha = 0.35f)
        ),
        center = Offset(px + cellSize * 0.32f, py + cellSize * 0.25f),
        radius = cellSize * 0.78f
    )
    drawRect(
        brush = radial,
        topLeft = Offset(px + pad, py + pad),
        size = Size(innerSize, innerSize)
    )

    // Tiny starlight specks inside each block
    val speckColor = Color.White.copy(alpha = 0.75f)
    val scale = (cellSize / 30f).coerceAtLeast(0.6f)
    drawCircle(speckColor, 1.1f * scale, Offset(px + cellSize * 0.22f, py + cellSize * 0.28f))
    drawCircle(speckColor, 0.7f * scale, Offset(px + cellSize * 0.68f, py + cellSize * 0.18f))
    drawCircle(speckColor, 0.8f * scale, Offset(px + cellSize * 0.48f, py + cellSize * 0.62f))
    drawCircle(speckColor, 0.55f * scale, Offset(px + cellSize * 0.78f, py + cellSize * 0.73f))

    // Optional 3D bevel
    if (threeD) {
        val bevel = (cellSize * 0.10f).coerceIn(2f, 4.5f)
        val inset = pad + 1f
        // Top highlight
        drawRect(
            color = Color.White.copy(alpha = 0.26f),
            topLeft = Offset(px + inset, py + inset),
            size = Size((cellSize - inset * 2f).coerceAtLeast(1f), bevel)
        )
        // Bottom shadow
        drawRect(
            color = Color.Black.copy(alpha = 0.32f),
            topLeft = Offset(px + inset, py + cellSize - inset - bevel),
            size = Size((cellSize - inset * 2f).coerceAtLeast(1f), bevel)
        )
        // Right shadow
        drawRect(
            color = Color.Black.copy(alpha = 0.32f),
            topLeft = Offset(px + cellSize - inset - bevel, py + inset),
            size = Size(bevel, (cellSize - inset * 2f).coerceAtLeast(1f))
        )
    }
}

@Composable
fun CosmicBoardCanvas(
    board: List<List<PieceType?>>,
    currentPiece: ActivePiece?,
    threeD: Boolean,
    photoSensitivity: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(BOARD_WIDTH.toFloat() / BOARD_HEIGHT.toFloat())
            .shadow(
                elevation = if (photoSensitivity) 4.dp else 18.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = Color(0xFF5B3CC5),
                spotColor = Color(0xFF8C68FF)
            )
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF8C68FF), Color(0xFF241448))
                )
            )
            .padding(5.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(11.dp))
                .background(CosmicBoardBg)
        ) {
            val cellSize = minOf(size.width / BOARD_WIDTH, size.height / BOARD_HEIGHT)
            val boardW = cellSize * BOARD_WIDTH
            val boardH = cellSize * BOARD_HEIGHT

            // Subtle purple grid lines
            for (x in 0..BOARD_WIDTH) {
                drawLine(
                    color = CosmicGridLine,
                    start = Offset(x * cellSize, 0f),
                    end = Offset(x * cellSize, boardH),
                    strokeWidth = 1f
                )
            }
            for (y in 0..BOARD_HEIGHT) {
                drawLine(
                    color = CosmicGridLine,
                    start = Offset(0f, y * cellSize),
                    end = Offset(boardW, y * cellSize),
                    strokeWidth = 1f
                )
            }

            // Locked board blocks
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

            // Active falling piece
            if (currentPiece != null) {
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
            .clip(RoundedCornerShape(10.dp))
            .background(CosmicBoardBg)
            .border(1.dp, Color(0xFF36245D), RoundedCornerShape(10.dp))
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
