package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.CosmicButton
import com.example.ui.components.CosmicButtonStyle
import com.example.ui.components.CosmicCard
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicBorderPrimary
import com.example.ui.theme.CosmicMuted
import com.example.ui.theme.CosmicText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StardustGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.ripple
import androidx.compose.runtime.remember
import com.example.model.GameMode
import com.example.model.PlayCategory
import com.example.model.STARFALL_STORY_LEVELS

@Composable
fun MainMenuScreen(
    onPlay: () -> Unit,
    onShop: () -> Unit,
    onInventory: () -> Unit,
    onSettings: () -> Unit,
    onHighScores: () -> Unit,
    onSelectMode: (GameMode) -> Unit,
    modifier: Modifier = Modifier,
    highScore: Int = 0,
    stardust: Int = 0,
    quantumDust: Int = 0,
    selectedMode: GameMode = GameMode.CASUAL,
    selectedCategory: PlayCategory = PlayCategory.FREE_PLAY,
    storyCurrentLevel: Int = 1,
    storyHighestCleared: Int = 0,
    bossRushUnlocked: Boolean = false,
    bossRushBestRank: String = "",
    bossRushBestTimeMs: Long = 0L,
    photoSensitivity: Boolean = false,
    onSelectCategory: (PlayCategory) -> Unit = {},
    onResetStory: () -> Unit = {},
    onPlayGlitchSfx: () -> Unit = {},
    onLogoEasterEgg: () -> Unit = {},
    onLoreBook: () -> Unit = {}
) {
    val infiniteTransition = rememberInfiniteTransition(label = "logo_float")
    val floatY = infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_y"
    )

    val scope = rememberCoroutineScope()
    var logoTapCount by remember { mutableIntStateOf(0) }
    var lastTapTimeMs by remember { mutableLongStateOf(0L) }
    var glitchActive by remember { mutableStateOf(false) }
    var glitchProgress by remember { mutableFloatStateOf(0f) }

    val showTetrisLogo = glitchActive && glitchProgress in 0.14f..0.82f
    val inBurst = glitchActive && !photoSensitivity && (
        glitchProgress < 0.22f || glitchProgress > 0.74f
    )
    val jitterX = if (inBurst) {
        sin(glitchProgress * 190f) * 14f
    } else if (glitchActive && !photoSensitivity && showTetrisLogo) {
        sin(glitchProgress * 95f) * 2.5f
    } else {
        0f
    }
    val jitterY = if (inBurst) {
        sin(glitchProgress * 260f + 1.4f) * 4f
    } else {
        0f
    }
    val tetrisAlpha = when {
        !glitchActive -> 0f
        photoSensitivity -> when {
            glitchProgress < 0.18f -> (glitchProgress / 0.18f).coerceIn(0f, 1f)
            glitchProgress > 0.82f -> ((1f - glitchProgress) / 0.18f).coerceIn(0f, 1f)
            else -> 1f
        }
        else -> if (showTetrisLogo) 1f else 0f
    }
    val starfallAlpha = when {
        !glitchActive -> 1f
        photoSensitivity -> 1f - tetrisAlpha
        else -> if (showTetrisLogo) 0f else 1f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        CosmicCard(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 580.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Floating Cosmic Logo (7 taps triggers the Tetris glitch easter egg)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(118.dp)
                        .padding(horizontal = 4.dp)
                        .graphicsLayer {
                            translationY = floatY.value * density + jitterY * density
                            translationX = jitterX * density
                        }
                        .testTag("menu_logo_button")
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (glitchActive) return@clickable
                            val now = System.currentTimeMillis()
                            logoTapCount = if (now - lastTapTimeMs > 3000L) 1 else logoTapCount + 1
                            lastTapTimeMs = now
                            if (logoTapCount >= 7) {
                                logoTapCount = 0
                                glitchActive = true
                                glitchProgress = 0f
                                onPlayGlitchSfx()
                                scope.launch {
                                    val totalMs = 1520L
                                    val stepMs = 24L
                                    var elapsed = 0L
                                    while (elapsed < totalMs) {
                                        glitchProgress = (elapsed.toFloat() / totalMs).coerceIn(0f, 1f)
                                        delay(stepMs)
                                        elapsed += stepMs
                                    }
                                    glitchProgress = 1f
                                    glitchActive = false
                                    glitchProgress = 0f
                                    onLogoEasterEgg()
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    // Starfall base logo (plus RGB ghost layers during glitch burst)
                    if (starfallAlpha > 0.01f) {
                        if (inBurst) {
                            Image(
                                painter = painterResource(id = R.drawable.img_starfall_logo),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                colorFilter = ColorFilter.tint(Color(0xAA00F0FF), BlendMode.SrcAtop),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { translationX = -8f * density }
                                    .alpha(0.65f)
                            )
                            Image(
                                painter = painterResource(id = R.drawable.img_starfall_logo),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                colorFilter = ColorFilter.tint(Color(0xAAFF2B60), BlendMode.SrcAtop),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { translationX = 8f * density }
                                    .alpha(0.65f)
                            )
                        }
                        Image(
                            painter = painterResource(id = R.drawable.img_starfall_logo),
                            contentDescription = stringResource(R.string.logo_desc),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .alpha(starfallAlpha)
                        )
                    }

                    // Retro Tetris logo during glitch reveal
                    if (tetrisAlpha > 0.01f) {
                        if (!photoSensitivity) {
                            Image(
                                painter = painterResource(id = R.drawable.img_tetris_glitch_logo),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                colorFilter = ColorFilter.tint(Color(0x8800F0FF), BlendMode.SrcAtop),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(vertical = 8.dp)
                                    .graphicsLayer {
                                        translationX = (if (inBurst) -9f else -2.5f) * density
                                    }
                                    .alpha(if (inBurst) 0.7f else 0.35f)
                            )
                            Image(
                                painter = painterResource(id = R.drawable.img_tetris_glitch_logo),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                colorFilter = ColorFilter.tint(Color(0x88FF2B60), BlendMode.SrcAtop),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(vertical = 8.dp)
                                    .graphicsLayer {
                                        translationX = (if (inBurst) 9f else 2.5f) * density
                                    }
                                    .alpha(if (inBurst) 0.7f else 0.35f)
                            )
                        }
                        Image(
                            painter = painterResource(id = R.drawable.img_tetris_glitch_logo),
                            contentDescription = stringResource(R.string.tetris_logo_desc),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(vertical = 8.dp)
                                .alpha(tetrisAlpha)
                        )
                    }

                    // Scanlines & glitch bar overlay
                    if (glitchActive && !photoSensitivity) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val lineStep = 6.dp.toPx()
                            var y = 0f
                            while (y < size.height) {
                                drawRect(
                                    color = Color.Black.copy(alpha = 0.24f),
                                    topLeft = Offset(0f, y),
                                    size = Size(size.width, 1.5.dp.toPx())
                                )
                                y += lineStep
                            }
                            if (inBurst) {
                                val sliceY1 = ((glitchProgress * 5.7f) % 0.8f) * size.height
                                val sliceY2 = ((glitchProgress * 3.1f + 0.42f) % 0.85f) * size.height
                                drawRect(
                                    color = Color(0x5500F0FF),
                                    topLeft = Offset(0f, sliceY1),
                                    size = Size(size.width, 6.dp.toPx())
                                )
                                drawRect(
                                    color = Color(0x55FF2B60),
                                    topLeft = Offset(0f, sliceY2),
                                    size = Size(size.width, 4.dp.toPx())
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Tagline with glowing gradient
                Text(
                    text = stringResource(R.string.tagline),
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    letterSpacing = 1.8.sp,
                    color = CosmicText,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(R.string.subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = CosmicMuted,
                    textAlign = TextAlign.Center
                )

                // High score, Stardust & Quantum Dust telemetry pill
                if (highScore > 0 || stardust > 0 || quantumDust > 0) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xD9100824))
                            .border(1.dp, Color(0xFF5D3EB5), RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (highScore > 0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.EmojiEvents, null, tint = StardustGold, modifier = Modifier.size(15.dp))
                                Text(
                                    text = "BEST $highScore",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = CosmicText
                                )
                            }
                        }
                        if (stardust > 0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, null, tint = StardustGold, modifier = Modifier.size(15.dp))
                                Text(
                                    text = "$stardust",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = CosmicText
                                )
                            }
                        }
                        if (quantumDust > 0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.BlurOn, null, tint = QuantumCyan, modifier = Modifier.size(15.dp))
                                Text(
                                    text = "$quantumDust",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = QuantumCyan
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 2-Mode Toggle: CASUAL vs VETERAN
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xD90E0820))
                        .border(1.dp, Color(0xFF4C338C), RoundedCornerShape(14.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GameMode.entries.forEach { mode ->
                        val active = mode == selectedMode
                        val isVeteran = mode == GameMode.VETERAN
                        val bg = when {
                            active && isVeteran -> Brush.horizontalGradient(
                                listOf(Color(0xFF6B0B2E), Color(0xFF9E1442))
                            )
                            active -> Brush.horizontalGradient(
                                listOf(Color(0xFF5632B8), Color(0xFF7D4CE0))
                            )
                            else -> Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                        }
                        val borderCol = when {
                            active && isVeteran -> QuantumCyan
                            active -> StardustGold
                            else -> Color.Transparent
                        }
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(bg)
                                .border(if (active) 1.2.dp else 0.dp, borderCol, RoundedCornerShape(10.dp))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = if (isVeteran) QuantumCyan else StardustGold),
                                    onClick = { onSelectMode(mode) }
                                )
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (isVeteran) Icons.Rounded.Bolt else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = when {
                                    active && isVeteran -> QuantumCyan
                                    active -> StardustGold
                                    else -> CosmicMuted
                                },
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(
                                text = stringResource(if (isVeteran) R.string.mode_veteran else R.string.mode_casual),
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                letterSpacing = 1.2.sp,
                                color = if (active) Color.White else CosmicMuted
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(
                        if (selectedMode == GameMode.VETERAN) R.string.mode_veteran_desc
                        else R.string.mode_casual_desc
                    ),
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = 11.sp,
                    color = if (selectedMode == GameMode.VETERAN) QuantumCyan else CosmicMuted,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 3-Category Toggle: FREE PLAY / STORY / BOSS RUSH
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xD90E0820))
                        .border(1.dp, Color(0xFF4C338C), RoundedCornerShape(14.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PlayCategory.entries.forEach { cat ->
                        val active = cat == selectedCategory
                        val locked = cat == PlayCategory.BOSS_RUSH && !bossRushUnlocked
                        val accent = when (cat) {
                            PlayCategory.FREE_PLAY -> StardustGold
                            PlayCategory.STORY -> Color(0xFF72F1FF)
                            PlayCategory.BOSS_RUSH -> QuantumCrimson
                        }
                        val icon = when {
                            locked -> Icons.Rounded.Lock
                            cat == PlayCategory.FREE_PLAY -> Icons.Rounded.PlayArrow
                            cat == PlayCategory.STORY -> Icons.Rounded.AutoStories
                            else -> Icons.Rounded.Whatshot
                        }
                        val label = when (cat) {
                            PlayCategory.FREE_PLAY -> "FREE PLAY"
                            PlayCategory.STORY -> "STORY"
                            PlayCategory.BOSS_RUSH -> "BOSS RUSH"
                        }
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("menu_category_${cat.id}")
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (active) Color(0xFF3A1E7A)
                                    else if (locked) Color(0x66160B22)
                                    else Color.Transparent
                                )
                                .border(
                                    width = if (active) 1.2.dp else 0.dp,
                                    color = if (active) accent else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = accent),
                                    onClick = { onSelectCategory(cat) }
                                )
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = when {
                                    locked -> CosmicMuted.copy(alpha = 0.65f)
                                    active -> accent
                                    else -> CosmicMuted
                                },
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.size(3.dp))
                            Text(
                                text = label,
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                letterSpacing = 0.5.sp,
                                maxLines = 1,
                                color = when {
                                    locked -> CosmicMuted.copy(alpha = 0.65f)
                                    active -> Color.White
                                    else -> CosmicMuted
                                }
                            )
                        }
                    }
                }

                // Story / Boss Rush status strip
                when (selectedCategory) {
                    PlayCategory.STORY -> {
                        val safeCh = storyCurrentLevel.coerceIn(1, STARFALL_STORY_LEVELS.size)
                        val chTitle = remember(safeCh) {
                            STARFALL_STORY_LEVELS.firstOrNull { it.level == safeCh }?.chapterTitle ?: "Chapter $safeCh"
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xB3120B26))
                                .border(1.dp, Color(0x5572F1FF), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "CH.$safeCh/${STARFALL_STORY_LEVELS.size} • $chTitle",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = Color(0xFF9DF0FF),
                                    maxLines = 1
                                )
                                Text(
                                    text = "Cleared: $storyHighestCleared/${STARFALL_STORY_LEVELS.size} • 6 Bosses",
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontSize = 10.sp,
                                    color = CosmicMuted
                                )
                            }
                            if (storyCurrentLevel > 1 || storyHighestCleared > 0) {
                                Row(
                                    modifier = Modifier
                                        .testTag("menu_story_reset_button")
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = ripple(color = StardustGold),
                                            onClick = onResetStory
                                        )
                                        .padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = "Reset story progress", tint = StardustGold, modifier = Modifier.size(15.dp))
                                    Text(
                                        text = "RESET",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = StardustGold
                                    )
                                }
                            }
                        }
                    }
                    PlayCategory.BOSS_RUSH -> {
                        Spacer(modifier = Modifier.height(6.dp))
                        val timeText = if (bossRushBestTimeMs > 0L) {
                            val totalSec = bossRushBestTimeMs / 1000L
                            String.format("%d:%02d", totalSec / 60L, totalSec % 60L)
                        } else {
                            "--:--"
                        }
                        Text(
                            text = if (bossRushUnlocked) {
                                "Best Rank: ${bossRushBestRank.ifBlank { "—" }} • Best Time: $timeText"
                            } else {
                                "Defeat The Convergence in Story Ch.15 to unlock."
                            },
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = if (bossRushUnlocked) QuantumCrimson else CosmicMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                    PlayCategory.FREE_PLAY -> Unit
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Action Menu Grid
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CosmicButton(
                            text = stringResource(R.string.action_play),
                            icon = Icons.Rounded.PlayArrow,
                            style = CosmicButtonStyle.Primary,
                            onClick = onPlay,
                            testTag = "menu_play_button",
                            modifier = Modifier.weight(1f)
                        )
                        CosmicButton(
                            text = stringResource(R.string.action_shop),
                            icon = Icons.Rounded.AutoAwesome,
                            onClick = onShop,
                            testTag = "menu_shop_button",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CosmicButton(
                            text = stringResource(R.string.action_inventory),
                            icon = Icons.Rounded.Inventory2,
                            onClick = onInventory,
                            testTag = "menu_inventory_button",
                            modifier = Modifier.weight(1f)
                        )
                        CosmicButton(
                            text = "LORE BOOK",
                            icon = Icons.Rounded.AutoStories,
                            onClick = onLoreBook,
                            testTag = "menu_lore_book_button",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CosmicButton(
                            text = stringResource(R.string.action_settings),
                            icon = Icons.Rounded.Settings,
                            onClick = onSettings,
                            testTag = "menu_settings_button",
                            modifier = Modifier.weight(1f)
                        )
                        CosmicButton(
                            text = stringResource(R.string.action_highscores),
                            icon = Icons.Rounded.EmojiEvents,
                            onClick = onHighScores,
                            testTag = "menu_highscores_button",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
