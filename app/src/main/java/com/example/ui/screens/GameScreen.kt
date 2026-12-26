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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RotateRight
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GameSessionState
import com.example.ui.components.CosmicBoardCanvas
import com.example.ui.components.CosmicButton
import com.example.ui.components.CosmicButtonStyle
import com.example.ui.components.CosmicCard
import com.example.ui.components.NextPieceCanvas
import com.example.ui.theme.CautionDark
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicBorderPrimary
import com.example.ui.theme.CosmicPanelSolid
import com.example.ui.theme.CosmicRed
import com.example.ui.theme.CosmicRedBright
import com.example.ui.theme.CosmicRedDark
import com.example.ui.theme.CosmicRedGlow
import com.example.ui.theme.CosmicRedLabel
import com.example.ui.theme.CosmicText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StardustGold
import kotlin.math.roundToInt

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
    onTogglePause: () -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onExitToMenu: () -> Unit,
    onSubmitScore: (String) -> Unit,
    modifier: Modifier = Modifier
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
                        Key.DirectionUp, Key.E -> {
                            onRotate(); true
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

            // Board + NEXT panel
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.Top
            ) {
                CosmicBoardCanvas(
                    board = gameState.board,
                    currentPiece = gameState.current,
                    threeD = threeD,
                    photoSensitivity = photoSensitivity,
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(vertical = 2.dp)
                )

                Column(
                    modifier = Modifier
                        .width(106.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xE80E0920))
                        .border(1.dp, Color(0xFF6247A5), RoundedCornerShape(16.dp))
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = CosmicBorderPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = stringResource(R.string.hud_next),
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 1.6.sp,
                            color = CosmicText
                        )
                    }

                    NextPieceCanvas(
                        nextPiece = gameState.next,
                        threeD = threeD,
                        photoSensitivity = photoSensitivity,
                        modifier = Modifier.size(82.dp)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = StardustGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = stardust.toString(),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = CosmicText
                        )
                    }
                }
            }

            // Dedicated mobile controls matching original index.html layout
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .padding(bottom = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CosmicButton(
                        text = stringResource(R.string.ctrl_left),
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        onClick = onMoveLeft,
                        testTag = "ctrl_left_button",
                        modifier = Modifier.weight(1f).height(54.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    )
                    CosmicButton(
                        text = stringResource(R.string.ctrl_drop),
                        icon = Icons.Rounded.VerticalAlignBottom,
                        style = CosmicButtonStyle.Primary,
                        onClick = onHardDrop,
                        testTag = "ctrl_drop_button",
                        modifier = Modifier.weight(1f).height(54.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    )
                    CosmicButton(
                        text = stringResource(R.string.ctrl_right),
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        onClick = onMoveRight,
                        testTag = "ctrl_right_button",
                        modifier = Modifier.weight(1f).height(54.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CosmicButton(
                        text = stringResource(R.string.ctrl_slow),
                        icon = Icons.Rounded.ArrowDownward,
                        onClick = onSoftDrop,
                        testTag = "ctrl_slow_button",
                        modifier = Modifier.weight(1f).height(54.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    )
                    CosmicButton(
                        text = stringResource(R.string.ctrl_rotate),
                        icon = Icons.Rounded.RotateRight,
                        onClick = onRotate,
                        testTag = "ctrl_rotate_button",
                        modifier = Modifier.weight(1f).height(54.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }

        // PAUSE OVERLAY
        if (gameState.paused && !gameState.gameOver) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xCC030208)),
                contentAlignment = Alignment.Center
            ) {
                CosmicCard(
                    modifier = Modifier
                        .fillMaxWidth(0.86f)
                        .widthIn(max = 360.dp),
                    borderColor = CosmicBorder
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
                        CosmicButton(
                            text = stringResource(R.string.action_resume),
                            style = CosmicButtonStyle.Primary,
                            onClick = onResume,
                            testTag = "pause_resume_button",
                            modifier = Modifier.fillMaxWidth()
                        )
                        CosmicButton(
                            text = stringResource(R.string.action_back_menu),
                            onClick = onExitToMenu,
                            testTag = "pause_menu_button",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // GAME OVER OVERLAY
        if (gameState.gameOver) {
            GameOverOverlay(
                score = gameState.score,
                qualifiesForHighScore = gameState.qualifiesForHighScore,
                scoreSubmitted = gameState.scoreSubmitted,
                photoSensitivity = photoSensitivity,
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
    qualifiesForHighScore: Boolean,
    scoreSubmitted: Boolean,
    photoSensitivity: Boolean,
    onSubmitScore: (String) -> Unit,
    onRestart: () -> Unit,
    onExitToMenu: () -> Unit
) {
    var nameInput by remember { mutableStateOf("") }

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
                text = stringResource(R.string.game_over_title),
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 36.sp,
                letterSpacing = 4.sp,
                color = CosmicRedBright,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .offset { IntOffset(jx.dp.toPx().roundToInt(), jy.dp.toPx().roundToInt()) }
                    .rotate(jRot)
            )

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
