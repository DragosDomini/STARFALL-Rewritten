package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SaveData
import com.example.ui.components.CosmicBackRow
import com.example.ui.components.CosmicButton
import com.example.ui.components.CosmicButtonStyle
import com.example.ui.components.CosmicCard
import com.example.ui.components.PlayerModelCanvas
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicMuted
import com.example.ui.theme.CosmicText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StardustGold

private const val TUT_COLS = 8
private const val TUT_ROWS = 6

private data class MiniCell(val x: Int, val y: Int)

private val tPieceRotations: List<List<MiniCell>> = listOf(
    listOf(MiniCell(0, -1), MiniCell(-1, 0), MiniCell(0, 0), MiniCell(1, 0)), // pointing up
    listOf(MiniCell(0, -1), MiniCell(0, 0), MiniCell(1, 0), MiniCell(0, 1)),  // pointing right
    listOf(MiniCell(-1, 0), MiniCell(0, 0), MiniCell(1, 0), MiniCell(0, 1)),  // pointing down
    listOf(MiniCell(0, -1), MiniCell(-1, 0), MiniCell(0, 0), MiniCell(0, 1))  // pointing left
)

@Composable
fun StoryTutorialScreen(
    saveData: SaveData,
    onBack: () -> Unit,
    onCompleteTutorial: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var step by rememberSaveable { mutableIntStateOf(0) } // 0: Move, 1: Rotate, 2: Drop & Clear, 3: Hold, 4: Done
    var pieceX by rememberSaveable { mutableIntStateOf(3) }
    var pieceY by rememberSaveable { mutableIntStateOf(1) }
    var rotationIdx by rememberSaveable { mutableIntStateOf(0) }
    var movedLeft by rememberSaveable { mutableStateOf(false) }
    var movedRight by rememberSaveable { mutableStateOf(false) }
    var rotationCount by rememberSaveable { mutableIntStateOf(0) }
    var lineCleared by rememberSaveable { mutableStateOf(false) }
    var heldPiece by rememberSaveable { mutableStateOf(false) }
    var currentIsBar by rememberSaveable { mutableStateOf(false) }
    var feedbackText by rememberSaveable {
        mutableStateOf("Use LEFT and RIGHT to slide your falling block across the astral grid.")
    }

    val activeCells = remember(pieceX, pieceY, rotationIdx, currentIsBar) {
        if (currentIsBar) {
            // Vertical I-piece preview for Hold demonstration
            listOf(MiniCell(pieceX, pieceY), MiniCell(pieceX, pieceY + 1), MiniCell(pieceX, pieceY + 2))
        } else {
            tPieceRotations[rotationIdx % 4].map { MiniCell(pieceX + it.x, pieceY + it.y) }
        }
    }

    val isDropGapAligned = !lineCleared && rotationIdx % 4 == 2 && pieceX in 2..4

    val progressFraction = (step.coerceIn(0, 4)) / 4f
    val borderGlow by animateColorAsState(
        targetValue = when {
            step >= 4 -> Color(0xFF5CFF87)
            step == 2 && isDropGapAligned -> StardustGold
            else -> Color(0xFF72F1FF)
        },
        animationSpec = tween(250),
        label = "tut_border_glow"
    )

    fun moveHorizontal(delta: Int) {
        if (currentIsBar) {
            val nextX = (pieceX + delta).coerceIn(0, TUT_COLS - 1)
            pieceX = nextX
            return
        }
        val minOffset = tPieceRotations[rotationIdx % 4].minOf { it.x }
        val maxOffset = tPieceRotations[rotationIdx % 4].maxOf { it.x }
        val nextX = (pieceX + delta).coerceIn(-minOffset, TUT_COLS - 1 - maxOffset)
        if (nextX != pieceX) {
            pieceX = nextX
            if (delta < 0) movedLeft = true
            if (delta > 0) movedRight = true
            if (step == 0 && movedLeft && movedRight) {
                step = 1
                feedbackText = "Great steering! Now tap ROTATE twice to spin your block."
            } else if (step == 2) {
                feedbackText = if (rotationIdx % 4 == 2 && pieceX == 3) {
                    "Perfect alignment! Tap DROP to clear the glowing row!"
                } else {
                    "Rotate the T-piece so it points down, center it at the gap, then tap DROP."
                }
            }
        }
    }

    fun rotatePiece() {
        if (currentIsBar) return
        val nextRot = (rotationIdx + 1) % 4
        val minOffset = tPieceRotations[nextRot].minOf { it.x }
        val maxOffset = tPieceRotations[nextRot].maxOf { it.x }
        pieceX = pieceX.coerceIn(-minOffset, TUT_COLS - 1 - maxOffset)
        rotationIdx = nextRot
        rotationCount++
        if (step == 1 && rotationCount >= 2) {
            step = 2
            rotationIdx = 0
            pieceX = 1
            pieceY = 1
            feedbackText = "Nice spin! Point the T-piece DOWN over the bottom gap (center) and tap DROP to clear a line."
        } else if (step == 2) {
            feedbackText = if (rotationIdx % 4 == 2 && pieceX == 3) {
                "Locked on! Tap DROP to shatter the bottom row!"
            } else {
                "Align the downward prong with the open slot in the middle, then tap DROP."
            }
        }
    }

    fun dropPiece() {
        if (step < 2) {
            feedbackText = if (step == 0) {
                "Try moving both LEFT and RIGHT first!"
            } else {
                "Tap ROTATE ${2 - rotationCount} more time(s) first!"
            }
            return
        }
        if (step == 2) {
            if (rotationIdx % 4 == 2 && pieceX == 3) {
                lineCleared = true
                step = 3
                pieceX = 3
                pieceY = 1
                rotationIdx = 0
                feedbackText = "Line cleared! Now tap HOLD to swap your active piece into reserve — vital during Story Boss fights."
            } else {
                feedbackText = "Almost! Spin the T-piece until it points DOWN and slide it to the center gap, then tap DROP."
            }
            return
        }
        if (step == 3) {
            feedbackText = "Tap HOLD to store your piece and complete Flight Training!"
        }
    }

    fun holdSwap() {
        if (step < 3) {
            feedbackText = "Complete the current drill first, then we'll practice HOLD."
            return
        }
        if (step == 3) {
            currentIsBar = !currentIsBar
            heldPiece = true
            step = 4
            feedbackText = "All drills complete! You are cleared for Story Chapter 1."
        } else {
            currentIsBar = !currentIsBar
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("story_tutorial_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CosmicBackRow(
            label = "BACK TO MENU",
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            onClick = onBack,
            testTag = "tutorial_back_button"
        )

        // Pilot Briefing Header
        CosmicCard(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PlayerModelCanvas(
                    config = saveData.playerModel,
                    photoSensitivity = saveData.photoSensitivity,
                    modifier = Modifier.size(64.dp),
                    testTag = "tutorial_pilot_avatar"
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.School, null, tint = Color(0xFF72F1FF), modifier = Modifier.size(16.dp))
                        Text(
                            text = "STEP 2 OF 2 • FLIGHT TRAINING",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            letterSpacing = 1.2.sp,
                            color = Color(0xFF72F1FF)
                        )
                    }
                    Text(
                        text = "WELCOME, ${saveData.pilotCallsign.ifBlank { "PILOT" }.uppercase()}",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        color = CosmicText
                    )
                    Text(
                        text = feedbackText,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (step >= 4) Color(0xFF5CFF87) else StardustGold,
                        lineHeight = 17.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Drill Progress Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "DRILLS COMPLETED",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = CosmicMuted
                )
                Text(
                    text = "${step.coerceAtMost(4)} / 4",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = StardustGold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xFF23163B))
            ) {
                if (progressFraction > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progressFraction)
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF72F1FF), StardustGold, Color(0xFF5CFF87))
                                )
                            )
                    )
                }
            }
        }

        // Interactive Mini Matrix Board + Hold Preview
        CosmicCard(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Mini Board
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(TUT_COLS.toFloat() / TUT_ROWS.toFloat())
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF0A0517))
                        .border(1.8.dp, borderGlow, RoundedCornerShape(14.dp))
                        .padding(4.dp)
                        .testTag("tutorial_mini_board")
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cw = size.width / TUT_COLS
                        val ch = size.height / TUT_ROWS

                        // Subtle grid lines
                        for (c in 1 until TUT_COLS) {
                            drawLine(
                                color = Color(0x2272F1FF),
                                start = Offset(c * cw, 0f),
                                end = Offset(c * cw, size.height),
                                strokeWidth = 1f
                            )
                        }
                        for (r in 1 until TUT_ROWS) {
                            drawLine(
                                color = Color(0x2272F1FF),
                                start = Offset(0f, r * ch),
                                end = Offset(size.width, r * ch),
                                strokeWidth = 1f
                            )
                        }

                        // Pre-filled bottom row for Step 2 (Line Clear drill)
                        if (step == 2 && !lineCleared) {
                            val bottomY = (TUT_ROWS - 1) * ch
                            for (c in 0 until TUT_COLS) {
                                if (c == 3) {
                                    // Highlight target gap slot
                                    drawRoundRect(
                                        color = StardustGold.copy(alpha = 0.25f),
                                        topLeft = Offset(c * cw + 2f, bottomY + 2f),
                                        size = Size(cw - 4f, ch - 4f),
                                        cornerRadius = CornerRadius(5f, 5f)
                                    )
                                    drawRoundRect(
                                        color = StardustGold,
                                        topLeft = Offset(c * cw + 2f, bottomY + 2f),
                                        size = Size(cw - 4f, ch - 4f),
                                        cornerRadius = CornerRadius(5f, 5f),
                                        style = Stroke(width = 2f)
                                    )
                                } else {
                                    drawRoundRect(
                                        color = Color(0xFF4F3888),
                                        topLeft = Offset(c * cw + 2f, bottomY + 2f),
                                        size = Size(cw - 4f, ch - 4f),
                                        cornerRadius = CornerRadius(5f, 5f)
                                    )
                                }
                            }
                            // Guide cells directly above the gap row (row TUT_ROWS - 2)
                            val secondY = (TUT_ROWS - 2) * ch
                            for (c in 0 until TUT_COLS) {
                                if (c in 2..4) continue
                                drawRoundRect(
                                    color = Color(0xFF3E2C6E),
                                    topLeft = Offset(c * cw + 2f, secondY + 2f),
                                    size = Size(cw - 4f, ch - 4f),
                                    cornerRadius = CornerRadius(5f, 5f)
                                )
                            }
                        }

                        // Active piece blocks
                        val pieceColor = if (currentIsBar) Color(0xFF00E5FF) else Color(0xFFBD67FF)
                        activeCells.forEach { cell ->
                            if (cell.x in 0 until TUT_COLS && cell.y in 0 until TUT_ROWS) {
                                val tl = Offset(cell.x * cw + 2.5f, cell.y * ch + 2.5f)
                                val sz = Size(cw - 5f, ch - 5f)
                                drawRoundRect(
                                    color = pieceColor,
                                    topLeft = tl,
                                    size = sz,
                                    cornerRadius = CornerRadius(6f, 6f)
                                )
                                drawRoundRect(
                                    color = Color.White.copy(alpha = 0.55f),
                                    topLeft = tl,
                                    size = sz,
                                    cornerRadius = CornerRadius(6f, 6f),
                                    style = Stroke(width = 1.6f)
                                )
                            }
                        }
                    }
                }

                // Hold Slot Side Card
                Column(
                    modifier = Modifier
                        .widthIn(min = 84.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF140A29))
                        .border(
                            width = 1.2.dp,
                            color = if (step == 3) StardustGold else CosmicBorder,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "HOLD",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = if (step == 3) StardustGold else CosmicMuted
                    )
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF090414)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (currentIsBar) "T" else "I",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp,
                            color = if (currentIsBar) Color(0xFFBD67FF) else Color(0xFF00E5FF)
                        )
                    }
                    Text(
                        text = if (heldPiece) "READY" else "RESERVE",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.sp,
                        color = if (heldPiece) Color(0xFF5CFF87) else CosmicMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Drill Checklist Chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                TutorialCheckRow("1. Slide Left & Right", done = step > 0)
                TutorialCheckRow("2. Rotate Block Twice", done = step > 1)
                TutorialCheckRow("3. Align & Drop to Clear Row", done = step > 2)
                TutorialCheckRow("4. Swap Reserve Piece with Hold", done = step > 3)
            }
        }

        // Control Pad
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CosmicButton(
                text = "LEFT",
                onClick = { moveHorizontal(-1) },
                testTag = "tut_left_button",
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 12.dp)
            )
            CosmicButton(
                text = "RIGHT",
                onClick = { moveHorizontal(1) },
                testTag = "tut_right_button",
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 12.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CosmicButton(
                text = "ROTATE",
                icon = Icons.Rounded.RotateRight,
                style = if (step == 1) CosmicButtonStyle.Primary else CosmicButtonStyle.Secondary,
                onClick = { rotatePiece() },
                testTag = "tut_rotate_button",
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 12.dp)
            )
            CosmicButton(
                text = "DROP",
                icon = Icons.Rounded.KeyboardArrowDown,
                style = if (step == 2) CosmicButtonStyle.Primary else CosmicButtonStyle.Secondary,
                onClick = { dropPiece() },
                testTag = "tut_drop_button",
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 12.dp)
            )
            CosmicButton(
                text = "HOLD",
                icon = Icons.Rounded.SwapHoriz,
                style = if (step == 3) CosmicButtonStyle.Primary else CosmicButtonStyle.Secondary,
                onClick = { holdSwap() },
                testTag = "tut_hold_button",
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 12.dp)
            )
        }

        if (step >= 4) {
            CosmicButton(
                text = "LAUNCH CHAPTER 1",
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                style = CosmicButtonStyle.Primary,
                onClick = onCompleteTutorial,
                testTag = "tut_launch_story_button",
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
            )
        } else {
            Text(
                text = "Complete all 4 training drills to unlock Story Chapter 1.",
                style = MaterialTheme.typography.bodySmall,
                color = CosmicMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun TutorialCheckRow(label: String, done: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (done) Color(0x2838E58B) else Color(0x33160D2A))
            .border(
                width = 1.dp,
                color = if (done) Color(0xFF5CFF87) else CosmicBorder,
                shape = RoundedCornerShape(10.dp)
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = if (done) "Completed" else "Pending",
            tint = if (done) Color(0xFF5CFF87) else CosmicMuted.copy(alpha = 0.45f),
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = if (done) FontWeight.Bold else FontWeight.Normal,
            fontSize = 12.sp,
            color = if (done) Color(0xFFC8FFD9) else CosmicText
        )
    }
}
