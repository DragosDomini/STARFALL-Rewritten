package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RotateLeft
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VerticalAlignBottom
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ActivePiece
import com.example.model.BlockCreationOverride
import com.example.model.BlockTextureOption
import com.example.model.GameMode
import com.example.model.GameSessionState
import com.example.model.ParticleStyleOption
import com.example.model.PlayCategory
import com.example.model.PlayerModelConfig
import com.example.model.UiBorderOption
import com.example.ui.components.BossCombatHud
import com.example.ui.components.CosmicBoardCanvas
import com.example.ui.components.CosmicButton
import com.example.ui.components.CosmicButtonStyle
import com.example.ui.components.CosmicCard
import com.example.ui.components.NextPieceCanvas
import com.example.ui.components.PlayerModelCanvas
import com.example.ui.theme.CautionDark
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicBorderPrimary
import com.example.ui.theme.CosmicButtonBottom
import com.example.ui.theme.CosmicButtonTop
import com.example.ui.theme.CosmicPanelSolid
import com.example.ui.theme.CosmicPrimaryBottom
import com.example.ui.theme.CosmicPrimaryTop
import com.example.ui.theme.CosmicRed
import com.example.ui.theme.CosmicRedBright
import com.example.ui.theme.CosmicRedDark
import com.example.ui.theme.CosmicRedGlow
import com.example.ui.theme.CosmicRedLabel
import com.example.ui.theme.CosmicText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StardustGold
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun GameScreen(
    gameState: GameSessionState,
    stardust: Int,
    threeD: Boolean,
    photoSensitivity: Boolean,
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit,
    onSoftDrop: () -> Unit,
    onHardDrop: () -> Unit,
    onRotate: () -> Unit,
    onRotateCcw: () -> Unit,
    onHold: () -> Unit,
    onTogglePause: () -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onExitToMenu: () -> Unit,
    onSubmitScore: (String) -> Unit,
    modifier: Modifier = Modifier,
    quantumDust: Int = 0,
    blockSkinId: String = "Classic",
    ghostStyleId: String = "Classic",
    clearFxId: String = "Classic",
    blockTextureId: String = BlockTextureOption.None.id,
    particleStyleId: String = ParticleStyleOption.Classic.id,
    borderStyleId: String = UiBorderOption.Classic.id,
    creationOverrides: Map<String, BlockCreationOverride> = emptyMap(),
    creationImages: Map<String, ImageBitmap> = emptyMap(),
    playerModel: PlayerModelConfig = PlayerModelConfig(),
    pauseSettingsContent: (@Composable () -> Unit)? = null
) {
    BackHandler {
        if (gameState.gameOver) {
            onExitToMenu()
        } else {
            onTogglePause()
        }
    }

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { event ->
                if (gameState.gameOver || event.type != KeyEventType.KeyDown) {
                    false
                } else {
                    when (event.key) {
                        Key.DirectionLeft, Key.A -> {
                            onMoveLeft(); true
                        }
                        Key.DirectionRight, Key.D -> {
                            onMoveRight(); true
                        }
                        Key.DirectionDown, Key.S -> {
                            onSoftDrop(); true
                        }
                        Key.DirectionUp, Key.E, Key.X -> {
                            onRotate(); true
                        }
                        Key.Z, Key.Q -> {
                            onRotateCcw(); true
                        }
                        Key.C, Key.ShiftLeft, Key.ShiftRight -> {
                            onHold(); true
                        }
                        Key.Spacebar, Key.R -> {
                            onHardDrop(); true
                        }
                        Key.Escape -> {
                            onTogglePause(); true
                        }
                        else -> false
                    }
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top HUD
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HudStatBox(stringResource(R.string.hud_score), gameState.score.toString(), Modifier.weight(1.2f), highlight = gameState.score > 0)
                HudStatBox(stringResource(R.string.hud_level), gameState.level.toString(), Modifier.weight(0.85f))
                HudStatBox(stringResource(R.string.hud_lines), gameState.lines.toString(), Modifier.weight(0.85f))
                HudStatBox(stringResource(R.string.hud_combo), gameState.combo.toString(), Modifier.weight(0.85f), highlight = gameState.combo > 1)

                // Pause button (48dp+ min target)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("game_pause_button")
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xD90E0920))
                        .border(1.dp, Color(0xFF6546AA), RoundedCornerShape(10.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = CosmicBorderPrimary),
                            onClick = onTogglePause
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (gameState.paused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = stringResource(R.string.action_pause),
                        tint = CosmicText,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Menu button
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("game_menu_button")
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xD90E0920))
                        .border(1.dp, Color(0xFF6546AA), RoundedCornerShape(10.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = CosmicBorderPrimary),
                            onClick = onExitToMenu
                        )
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.action_menu),
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 0.8.sp,
                        color = CosmicText
                    )
                }
            }

            // Story Chapter Banner (when not in Boss combat)
            if (gameState.playCategory == PlayCategory.STORY && !gameState.bossState.active && gameState.storyChapterTitle.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                        .testTag("story_chapter_hud")
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xD8120B26))
                        .border(1.dp, Color(0x6672F1FF), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PlayerModelCanvas(
                        config = playerModel,
                        photoSensitivity = photoSensitivity,
                        modifier = Modifier.size(30.dp),
                        testTag = "story_hud_player_model"
                    )
                    Text(
                        text = gameState.storyChapterTitle,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = Color(0xFF9DF0FF),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (gameState.storyLinesTarget > 0) {
                        Text(
                            text = "${gameState.storyLinesInChapter}/${gameState.storyLinesTarget} LINES",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = StardustGold
                        )
                    }
                }
            }

            // Active Boss HUD (Story bosses + Boss Rush)
            if (gameState.bossState.active) {
                BossCombatHud(
                    bossState = gameState.bossState,
                    playerModel = playerModel,
                    photoSensitivity = photoSensitivity,
                    isBossRush = gameState.playCategory == PlayCategory.BOSS_RUSH,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                )
            }

            // Board + HOLD/NEXT side panel
            val isVeteran = gameState.gameMode == GameMode.VETERAN
            val queuePieces = remember(gameState.nextQueue, gameState.next) {
                if (gameState.nextQueue.isNotEmpty()) {
                    gameState.nextQueue.take(3).map { ActivePiece(it) }
                } else {
                    listOfNotNull(gameState.next)
                }
            }
            val controlsActive = gameState.running && !gameState.paused && !gameState.gameOver
            val currentBoardActive by rememberUpdatedState(controlsActive)
            val currentAllowSoftDrop by rememberUpdatedState(gameState.gameMode.allowSoftDrop)
            val currentMoveLeft by rememberUpdatedState(onMoveLeft)
            val currentMoveRight by rememberUpdatedState(onMoveRight)
            val currentSoftDrop by rememberUpdatedState(onSoftDrop)
            val currentHardDrop by rememberUpdatedState(onHardDrop)
            val currentRotate by rememberUpdatedState(onRotate)
            val boardHaptic = LocalHapticFeedback.current

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(vertical = 2.dp)
                        .pointerInput(Unit) {
                            val touchSlopPx = viewConfiguration.touchSlop
                            val moveStepPx = 26.dp.toPx()
                            val softDropStepPx = 22.dp.toPx()
                            val hardDropFlickVelocityPx = 1250.dp.toPx()
                            val hardDropMinDistancePx = 38.dp.toPx()

                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                if (!currentBoardActive) return@awaitEachGesture

                                val velocityTracker = VelocityTracker()
                                velocityTracker.addPosition(down.uptimeMillis, down.position)

                                var totalDx = 0f
                                var totalDy = 0f
                                var accumX = 0f
                                var accumY = 0f
                                var isDragging = false
                                var hardDroppedThisGesture = false

                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!change.pressed) {
                                        val velocity = velocityTracker.calculateVelocity()
                                        if (!isDragging) {
                                            if (currentBoardActive) {
                                                currentRotate()
                                                boardHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                        } else if (
                                            !hardDroppedThisGesture &&
                                            currentBoardActive &&
                                            totalDy >= hardDropMinDistancePx &&
                                            velocity.y >= hardDropFlickVelocityPx &&
                                            abs(totalDy) > abs(totalDx) * 1.4f
                                        ) {
                                            hardDroppedThisGesture = true
                                            currentHardDrop()
                                            boardHaptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        }
                                        break
                                    }

                                    velocityTracker.addPosition(change.uptimeMillis, change.position)
                                    val delta = change.position - change.previousPosition
                                    totalDx += delta.x
                                    totalDy += delta.y

                                    if (!isDragging && (abs(totalDx) > touchSlopPx || abs(totalDy) > touchSlopPx)) {
                                        isDragging = true
                                    }

                                    if (isDragging && currentBoardActive && !hardDroppedThisGesture) {
                                        accumX += delta.x
                                        while (accumX >= moveStepPx) {
                                            currentMoveRight()
                                            boardHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            accumX -= moveStepPx
                                            accumY = 0f
                                        }
                                        while (accumX <= -moveStepPx) {
                                            currentMoveLeft()
                                            boardHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            accumX += moveStepPx
                                            accumY = 0f
                                        }

                                        if (currentAllowSoftDrop && delta.y > 0f && abs(delta.y) >= abs(delta.x) * 0.8f) {
                                            accumY += delta.y
                                            while (accumY >= softDropStepPx) {
                                                currentSoftDrop()
                                                accumY -= softDropStepPx
                                            }
                                        }
                                        change.consume()
                                    }
                                }
                            }
                        },
                    contentAlignment = Alignment.TopCenter
                ) {
                    CosmicBoardCanvas(
                        board = gameState.board,
                        currentPiece = gameState.current,
                        threeD = threeD,
                        photoSensitivity = photoSensitivity,
                        blockSkinId = blockSkinId,
                        ghostStyleId = ghostStyleId,
                        clearFxId = clearFxId,
                        lastClearedRows = gameState.lastClearedRows,
                        blockTextureId = blockTextureId,
                        particleStyleId = particleStyleId,
                        borderStyleId = borderStyleId,
                        hazardCells = gameState.bossState.hazardCells,
                        creationOverrides = creationOverrides,
                        creationImages = creationImages,
                        modifier = Modifier.fillMaxHeight()
                    )

                    val badgeText = gameState.lastActionBadge
                    if (badgeText != null) {
                        Box(
                            modifier = Modifier
                                .padding(top = 18.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xE8120726))
                                .border(
                                    1.2.dp,
                                    if (isVeteran) QuantumCyan else StardustGold,
                                    RoundedCornerShape(10.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = badgeText,
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                letterSpacing = 1.4.sp,
                                color = if (isVeteran) QuantumCyan else StardustGold
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .width(96.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xE80E0920))
                        .border(
                            1.dp,
                            if (isVeteran) QuantumCrimson.copy(alpha = 0.8f) else Color(0xFF6247A5),
                            RoundedCornerShape(16.dp)
                        )
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Mode Badge
                    Text(
                        text = stringResource(if (isVeteran) R.string.mode_veteran else R.string.mode_casual),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 9.sp,
                        letterSpacing = 1.sp,
                        color = if (isVeteran) QuantumCyan else Color(0xFFCEB5FF),
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isVeteran) Color(0xCC3B081D) else Color(0xCC1E103D))
                            .border(
                                0.8.dp,
                                if (isVeteran) QuantumCrimson else Color(0xFF6A48BF),
                                RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )

                    // HOLD slot (tappable)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.hud_hold),
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            letterSpacing = 1.4.sp,
                            color = if (gameState.bossState.holdLockedByBoss) QuantumCrimson else CosmicText
                        )
                        if (gameState.bossState.holdLockedByBoss) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Hold locked by boss",
                                tint = QuantumCrimson,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                    NextPieceCanvas(
                        nextPiece = gameState.holdPiece?.let { ActivePiece(it) },
                        threeD = threeD,
                        photoSensitivity = photoSensitivity,
                        blockSkinId = blockSkinId,
                        blockTextureId = blockTextureId,
                        creationOverrides = creationOverrides,
                        creationImages = creationImages,
                        dimmed = gameState.holdUsedThisTurn || gameState.bossState.holdLockedByBoss,
                        modifier = Modifier
                            .size(56.dp)
                            .testTag("hud_hold_box")
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = CosmicBorderPrimary),
                                onClick = onHold
                            )
                    )

                    // NEXT 3-piece queue
                    Text(
                        text = if (gameState.bossState.scramblePreviewActive) "???" else stringResource(R.string.hud_next),
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 1.4.sp,
                        color = if (gameState.bossState.scramblePreviewActive) QuantumCrimson else CosmicText
                    )
                    if (gameState.bossState.scramblePreviewActive) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .testTag("hud_next_scrambled")
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xAA29071A))
                                .border(1.dp, QuantumCrimson, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "?!",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                color = QuantumCrimson
                            )
                        }
                    } else {
                        queuePieces.forEachIndexed { idx, piece ->
                            NextPieceCanvas(
                                nextPiece = piece,
                                threeD = threeD,
                                photoSensitivity = photoSensitivity,
                                blockSkinId = blockSkinId,
                                blockTextureId = blockTextureId,
                                creationOverrides = creationOverrides,
                                creationImages = creationImages,
                                modifier = Modifier.size(if (idx == 0) 62.dp else 44.dp)
                            )
                        }
                    }

                    // Currencies
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = StardustGold,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = stardust.toString(),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = CosmicText
                        )
                    }
                    if (isVeteran || quantumDust > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BlurOn,
                                contentDescription = null,
                                tint = QuantumCyan,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (isVeteran) "+${gameState.quantumDustEarnedThisRun}" else "$quantumDust",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = QuantumCyan
                            )
                        }
                    }
                }
            }

            // Dual-Thumb Arcade Deck:
            // Left thumb = Movement D-Pad (LEFT / RIGHT + hold-to-repeat SLOW)
            // Right thumb = Action Cluster (CCW / ROTATE + HOLD / Hard DROP)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // LEFT THUMB ZONE: Directional Pad
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ArcadeControlButton(
                            text = stringResource(R.string.ctrl_left),
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            onTrigger = onMoveLeft,
                            testTag = "ctrl_left_button",
                            tone = ArcadeButtonTone.Move,
                            holdToRepeat = true,
                            initialRepeatDelayMs = 150L,
                            repeatIntervalMs = 46L,
                            enabled = controlsActive,
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                        )
                        ArcadeControlButton(
                            text = stringResource(R.string.ctrl_right),
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            onTrigger = onMoveRight,
                            testTag = "ctrl_right_button",
                            tone = ArcadeButtonTone.Move,
                            holdToRepeat = true,
                            initialRepeatDelayMs = 150L,
                            repeatIntervalMs = 46L,
                            enabled = controlsActive,
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                        )
                    }

                    if (gameState.gameMode.allowSoftDrop) {
                        ArcadeControlButton(
                            text = stringResource(R.string.ctrl_slow),
                            icon = Icons.Rounded.ArrowDownward,
                            onTrigger = onSoftDrop,
                            testTag = "ctrl_slow_button",
                            tone = ArcadeButtonTone.Move,
                            holdToRepeat = true,
                            initialRepeatDelayMs = 85L,
                            repeatIntervalMs = 42L,
                            enabled = controlsActive,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        )
                    } else {
                        // Veteran mode: SLOW is disabled and visibly locked
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("ctrl_slow_locked")
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x99240914))
                                .border(1.dp, Color(0x66FF3366), RoundedCornerShape(12.dp))
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = stringResource(R.string.ctrl_slow_locked),
                                tint = QuantumCrimson.copy(alpha = 0.8f),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.size(5.dp))
                            Text(
                                text = stringResource(R.string.ctrl_slow_locked),
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                letterSpacing = 0.8.sp,
                                color = QuantumCrimson.copy(alpha = 0.8f),
                                maxLines = 1
                            )
                        }
                    }
                }

                // RIGHT THUMB ZONE: Rotation, Hold & Hard Drop
                Column(
                    modifier = Modifier.weight(1.08f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ArcadeControlButton(
                            text = stringResource(R.string.ctrl_ccw),
                            icon = Icons.Rounded.RotateLeft,
                            onTrigger = onRotateCcw,
                            testTag = "ctrl_ccw_button",
                            tone = ArcadeButtonTone.SecondaryAction,
                            enabled = controlsActive,
                            modifier = Modifier
                                .weight(0.92f)
                                .height(56.dp)
                        )
                        ArcadeControlButton(
                            text = stringResource(R.string.ctrl_rotate),
                            icon = Icons.Rounded.RotateRight,
                            onTrigger = onRotate,
                            testTag = "ctrl_rotate_button",
                            tone = ArcadeButtonTone.PrimaryRotate,
                            enabled = controlsActive,
                            modifier = Modifier
                                .weight(1.32f)
                                .height(56.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ArcadeControlButton(
                            text = stringResource(R.string.hud_hold),
                            icon = Icons.Rounded.SwapHoriz,
                            onTrigger = onHold,
                            testTag = "ctrl_hold_button",
                            tone = ArcadeButtonTone.SecondaryAction,
                            enabled = controlsActive,
                            dimmed = gameState.holdUsedThisTurn,
                            modifier = Modifier
                                .weight(0.92f)
                                .height(48.dp)
                        )
                        ArcadeControlButton(
                            text = stringResource(R.string.ctrl_drop),
                            icon = Icons.Rounded.VerticalAlignBottom,
                            onTrigger = onHardDrop,
                            testTag = "ctrl_drop_button",
                            tone = ArcadeButtonTone.HardDrop,
                            enabled = controlsActive,
                            hapticFeedbackType = HapticFeedbackType.LongPress,
                            modifier = Modifier
                                .weight(1.32f)
                                .height(48.dp)
                        )
                    }
                }
            }
        }

        // PAUSE OVERLAY (tabbed basic in-game settings with pinned left rail)
        if (gameState.paused && !gameState.gameOver) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xCC030208)),
                contentAlignment = Alignment.Center
            ) {
                CosmicCard(
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .widthIn(max = 580.dp)
                        .padding(vertical = 12.dp),
                    borderColor = CosmicBorder,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.paused_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = CosmicText
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CosmicButton(
                                text = stringResource(R.string.action_resume),
                                style = CosmicButtonStyle.Primary,
                                onClick = onResume,
                                testTag = "pause_resume_button",
                                modifier = Modifier.weight(1f)
                            )
                            CosmicButton(
                                text = stringResource(R.string.action_back_menu),
                                onClick = onExitToMenu,
                                testTag = "pause_menu_button",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pauseSettingsContent != null) {
                            pauseSettingsContent()
                        }
                    }
                }
            }
        }

        // GAME OVER / VICTORY OVERLAY
        if (gameState.gameOver) {
            GameOverOverlay(
                score = gameState.score,
                quantumEarned = if (gameState.gameMode == GameMode.VETERAN) gameState.quantumDustEarnedThisRun else 0,
                qualifiesForHighScore = gameState.qualifiesForHighScore,
                scoreSubmitted = gameState.scoreSubmitted,
                photoSensitivity = photoSensitivity,
                convergenceVictory = gameState.convergenceVictory,
                bossRushVictory = gameState.bossRushVictory,
                bossRushFinalRank = gameState.bossRushFinalRank,
                onSubmitScore = onSubmitScore,
                onRestart = onRestart,
                onExitToMenu = onExitToMenu
            )
        }
    }
}

@Composable
private fun HudStatBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    val borderColor = if (highlight) Color(0xFFB388FF) else Color(0xFF6546AA)
    val accentBrush = remember(highlight) {
        Brush.verticalGradient(
            listOf(
                if (highlight) Color(0xFF261448) else Color(0xE6120A28),
                Color(0xF0080414)
            )
        )
    }

    Column(
        modifier = modifier
            .shadow(4.dp, RoundedCornerShape(12.dp), spotColor = borderColor.copy(alpha = 0.35f))
            .clip(RoundedCornerShape(12.dp))
            .background(accentBrush)
            .border(1.2.dp, borderColor, RoundedCornerShape(12.dp))
            .padding(horizontal = 6.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 9.sp,
            letterSpacing = 1.2.sp,
            color = if (highlight) Color(0xFFCEB5FF) else Color(0xFFA89BC7),
            maxLines = 1
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.sp,
            color = if (highlight) Color(0xFFFFF275) else CosmicText,
            maxLines = 1
        )
    }
}

@Composable
private fun GameOverOverlay(
    score: Int,
    quantumEarned: Int,
    qualifiesForHighScore: Boolean,
    scoreSubmitted: Boolean,
    photoSensitivity: Boolean,
    convergenceVictory: Boolean = false,
    bossRushVictory: Boolean = false,
    bossRushFinalRank: String = "",
    onSubmitScore: (String) -> Unit,
    onRestart: () -> Unit,
    onExitToMenu: () -> Unit
) {
    var nameInput by remember { mutableStateOf("") }
    val isVictory = convergenceVictory || bossRushVictory

    val transition = rememberInfiniteTransition(label = "gameover")
    val cautionOffset by transition.animateFloat(
        initialValue = 0f,
        targetValue = 48f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "caution_slide"
    )
    val jitterStep by transition.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(160, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "jitter"
    )

    val jx = if (photoSensitivity) 0 else when (jitterStep.toInt() % 4) {
        0 -> -2; 1 -> 2; 2 -> 1; else -> -1
    }
    val jy = if (photoSensitivity) 0 else when (jitterStep.toInt() % 4) {
        0 -> 1; 1 -> -1; 2 -> 2; else -> -2
    }
    val jRot = if (photoSensitivity) 0f else when (jitterStep.toInt() % 4) {
        0 -> -0.4f; 1 -> 0.4f; 2 -> -0.2f; else -> 0.2f
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xAA4C0710), Color(0xDF070207)),
                    radius = 900f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Animated diagonal caution stripe behind card (reused Path avoids GC churn)
        val stripePath = remember { Path() }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
                .align(Alignment.Center)
        ) {
            val stripeW = 24.dp.toPx()
            val h = size.height
            val shift = if (photoSensitivity) 0f else (cautionOffset / 48f) * (stripeW * 2f)
            var x = -stripeW * 4f + shift
            while (x < size.width + stripeW * 4f) {
                stripePath.reset()
                stripePath.moveTo(x, h)
                stripePath.lineTo(x + stripeW, h)
                stripePath.lineTo(x + stripeW + h, 0f)
                stripePath.lineTo(x + h, 0f)
                stripePath.close()
                drawPath(stripePath, color = CosmicRed)

                stripePath.reset()
                stripePath.moveTo(x + stripeW, h)
                stripePath.lineTo(x + stripeW * 2f, h)
                stripePath.lineTo(x + stripeW * 2f + h, 0f)
                stripePath.lineTo(x + stripeW + h, 0f)
                stripePath.close()
                drawPath(stripePath, color = CautionDark)
                x += stripeW * 2f
            }
            drawLine(CosmicRedBright, Offset(0f, 0f), Offset(size.width, 0f), 2.dp.toPx())
            drawLine(Color(0xFF7D0719), Offset(0f, h), Offset(size.width, h), 2.dp.toPx())
        }

        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 480.dp)
                .verticalScroll(rememberScrollState())
                .shadow(
                    elevation = if (photoSensitivity) 6.dp else 24.dp,
                    shape = RoundedCornerShape(20.dp),
                    ambientColor = CosmicRed,
                    spotColor = CosmicRed
                )
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(CosmicRedDark.copy(alpha = 0.96f), Color(0xF5080207))
                    )
                )
                .border(1.dp, CosmicRedGlow, RoundedCornerShape(20.dp))
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = when {
                    bossRushVictory -> "RUSH COMPLETE"
                    convergenceVictory -> "VICTORY!"
                    else -> stringResource(R.string.game_over_title)
                },
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (isVictory) 32.sp else 36.sp,
                letterSpacing = 4.sp,
                color = if (isVictory) StardustGold else CosmicRedBright,
                textAlign = TextAlign.Center,
                modifier = if (isVictory) {
                    Modifier
                } else {
                    Modifier
                        .offset { IntOffset(jx.dp.toPx().roundToInt(), jy.dp.toPx().roundToInt()) }
                        .rotate(jRot)
                }
            )
            if (bossRushVictory && bossRushFinalRank.isNotBlank()) {
                Text(
                    text = "RANK $bossRushFinalRank",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = QuantumCyan
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.game_over_score_label),
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = 15.sp,
                    letterSpacing = 2.sp,
                    color = Color(0xFFD8B9C0)
                )
                Text(
                    text = score.toString(),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = CosmicText
                )
            }

            if (quantumEarned > 0) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xCC0D1B2A))
                        .border(1.dp, QuantumCyan.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.BlurOn, null, tint = QuantumCyan, modifier = Modifier.size(16.dp))
                    Text(
                        text = stringResource(R.string.gameover_quantum_earned, quantumEarned),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = QuantumCyan
                    )
                }
            }

            if (qualifiesForHighScore && !scoreSubmitted) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xAA210811))
                        .border(1.dp, Color(0xFF8F2339), RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.new_high_score),
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        letterSpacing = 2.sp,
                        color = CosmicRedLabel
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { raw ->
                                nameInput = raw.uppercase()
                                    .replace(Regex("[^A-Z0-9 ]"), "")
                                    .take(8)
                            },
                            singleLine = true,
                            placeholder = { Text(stringResource(R.string.name_entry_placeholder)) },
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Characters,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { onSubmitScore(nameInput) }
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFF08050F),
                                unfocusedContainerColor = Color(0xFF08050F),
                                focusedBorderColor = CosmicBorderPrimary,
                                unfocusedBorderColor = CosmicBorder,
                                focusedTextColor = CosmicText,
                                unfocusedTextColor = CosmicText
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("highscore_name_input")
                        )

                        CosmicButton(
                            text = stringResource(R.string.action_enter),
                            style = CosmicButtonStyle.Primary,
                            onClick = { onSubmitScore(nameInput) },
                            testTag = "submit_score_button",
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
                        )
                    }

                    Text(
                        text = stringResource(R.string.name_entry_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFAA9CBF),
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CosmicButton(
                    text = stringResource(R.string.action_play_again),
                    icon = Icons.Rounded.Refresh,
                    style = CosmicButtonStyle.Primary,
                    onClick = onRestart,
                    testTag = "gameover_restart_button",
                    modifier = Modifier.weight(1f)
                )
                CosmicButton(
                    text = stringResource(R.string.action_back_menu),
                    onClick = onExitToMenu,
                    testTag = "gameover_menu_button",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

private enum class ArcadeButtonTone {
    Move,
    SecondaryAction,
    PrimaryRotate,
    HardDrop
}

@Composable
private fun ArcadeControlButton(
    text: String,
    icon: ImageVector,
    onTrigger: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    tone: ArcadeButtonTone = ArcadeButtonTone.Move,
    holdToRepeat: Boolean = false,
    initialRepeatDelayMs: Long = 150L,
    repeatIntervalMs: Long = 46L,
    enabled: Boolean = true,
    dimmed: Boolean = false,
    hapticFeedbackType: HapticFeedbackType = HapticFeedbackType.TextHandleMove
) {
    val currentOnTrigger by rememberUpdatedState(onTrigger)
    val currentEnabled by rememberUpdatedState(enabled)
    val currentHaptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val shape = RoundedCornerShape(12.dp)
    val brush = when (tone) {
        ArcadeButtonTone.Move -> Brush.verticalGradient(listOf(CosmicButtonTop, CosmicButtonBottom))
        ArcadeButtonTone.SecondaryAction -> Brush.verticalGradient(listOf(Color(0xFF231547), Color(0xFF130B28)))
        ArcadeButtonTone.PrimaryRotate -> Brush.verticalGradient(listOf(CosmicPrimaryTop, CosmicPrimaryBottom))
        ArcadeButtonTone.HardDrop -> Brush.verticalGradient(listOf(Color(0xFF472909), Color(0xFF221204)))
    }
    val baseBorderColor = when (tone) {
        ArcadeButtonTone.Move -> CosmicBorder
        ArcadeButtonTone.SecondaryAction -> Color(0xFF694EB8)
        ArcadeButtonTone.PrimaryRotate -> CosmicBorderPrimary
        ArcadeButtonTone.HardDrop -> StardustGold.copy(alpha = 0.85f)
    }
    val pressedBorderColor = when (tone) {
        ArcadeButtonTone.HardDrop -> Color(0xFFFFF29C)
        ArcadeButtonTone.PrimaryRotate -> Color.White.copy(alpha = 0.9f)
        else -> CosmicBorderPrimary
    }
    val activeBorder = if (isPressed && enabled) pressedBorderColor else baseBorderColor
    val contentTint = if (tone == ArcadeButtonTone.HardDrop) StardustGold else CosmicText
    val rippleColor = if (tone == ArcadeButtonTone.HardDrop) StardustGold else CosmicBorderPrimary

    Box(
        modifier = modifier
            .testTag(testTag)
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .graphicsLayer {
                val scale = if (isPressed && currentEnabled) 0.96f else 1f
                scaleX = scale
                scaleY = scale
                alpha = if (dimmed) 0.52f else 1f
            }
            .shadow(
                elevation = if (isPressed && enabled) 2.dp else 6.dp,
                shape = shape,
                ambientColor = Color.Black,
                spotColor = baseBorderColor.copy(alpha = 0.48f)
            )
            .clip(shape)
            .background(brush)
            .border(if (isPressed && enabled) 1.5.dp else 1.1.dp, activeBorder, shape)
            .indication(interactionSource, ripple(color = rippleColor))
            .semantics(mergeDescendants = true) {
                role = Role.Button
                onClick(label = text) {
                    if (currentEnabled) {
                        currentOnTrigger()
                        true
                    } else {
                        false
                    }
                }
            }
            .pointerInput(holdToRepeat, initialRepeatDelayMs, repeatIntervalMs) {
                coroutineScope {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        if (!currentEnabled) return@awaitEachGesture
                        down.consume()
                        val press = PressInteraction.Press(down.position)
                        val emitPress = launch { interactionSource.emit(press) }
                        currentOnTrigger()
                        currentHaptic.performHapticFeedback(hapticFeedbackType)

                        val repeatJob = if (holdToRepeat) {
                            launch {
                                delay(initialRepeatDelayMs)
                                while (currentEnabled) {
                                    currentOnTrigger()
                                    delay(repeatIntervalMs)
                                }
                            }
                        } else {
                            null
                        }

                        val up = waitForUpOrCancellation()
                        repeatJob?.cancel()
                        launch {
                            emitPress.join()
                            interactionSource.emit(
                                if (up != null) PressInteraction.Release(press) else PressInteraction.Cancel(press)
                            )
                        }
                    }
                }
            }
            .padding(horizontal = 6.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentTint,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = text,
                color = contentTint,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 0.6.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

