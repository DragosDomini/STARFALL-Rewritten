package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CloudConflictProposal
import com.example.model.BossId
import com.example.model.BossSessionState
import com.example.model.PlayerModelConfig
import com.example.model.ShopkeeperAction
import com.example.model.ShopkeeperReaction
import com.example.ui.theme.CosmicMuted
import com.example.ui.theme.CosmicText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StardustGold
import com.example.viewmodel.ActiveCutsceneState
import com.example.viewmodel.CutsceneKind
import java.text.DateFormat
import java.util.Date

@Composable
fun BossCombatHud(
    bossState: BossSessionState,
    playerModel: PlayerModelConfig,
    photoSensitivity: Boolean,
    isBossRush: Boolean,
    modifier: Modifier = Modifier
) {
    val boss = bossState.bossId ?: return
    val bossFraction = (bossState.bossHp.toFloat() / bossState.bossMaxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
    val playerFraction = (bossState.playerHp.toFloat() / bossState.playerMaxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
    val countdownFraction = (bossState.attackCountdownMs.toFloat() / boss.attackIntervalMs.coerceAtLeast(1L)).coerceIn(0f, 1f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("boss_combat_hud")
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xD8150618))
            .border(1.3.dp, boss.accentColor.copy(alpha = 0.78f), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PlayerModelCanvas(
                config = playerModel,
                photoSensitivity = photoSensitivity,
                modifier = Modifier.size(38.dp),
                testTag = "boss_hud_player_model"
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = buildString {
                            append(boss.title)
                            if (bossState.maxPhases > 1) append(" • P${bossState.phase}/${bossState.maxPhases}")
                            if (isBossRush) append(" • RUSH ${bossState.bossRushIndex + 1}/${bossState.bossRushTotal}")
                        },
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = boss.accentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${bossState.bossHp}/${bossState.bossMaxHp} HP",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = Color.White
                    )
                }
                LinearProgressIndicator(
                    progress = { bossFraction },
                    color = boss.accentColor,
                    trackColor = Color(0xFF28102D),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }
        }

        // Player HP bar + Attack Telegraph Countdown
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(Icons.Rounded.Favorite, null, tint = Color(0xFF5CFF9B), modifier = Modifier.size(13.dp))
                LinearProgressIndicator(
                    progress = { playerFraction },
                    color = if (playerFraction > 0.35f) Color(0xFF5CFF9B) else Color(0xFFFF4D6D),
                    trackColor = Color(0xFF19242C),
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
                Text(
                    text = "${bossState.playerHp}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = Color.White
                )
            }
            Row(
                modifier = Modifier.weight(0.75f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(Icons.Rounded.Bolt, null, tint = StardustGold, modifier = Modifier.size(13.dp))
                LinearProgressIndicator(
                    progress = { 1f - countdownFraction },
                    color = StardustGold,
                    trackColor = Color(0xFF251A3B),
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
                Text(
                    text = "${((bossState.attackCountdownMs + 999L) / 1000L).coerceAtLeast(0L)}s",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = StardustGold
                )
            }
        }

        AnimatedVisibility(
            visible = !bossState.warningBanner.isNullOrBlank(),
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0x55FF3366))
                    .border(1.dp, Color(0xFFFF5E84), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.WarningAmber, null, tint = Color(0xFFFFE15B), modifier = Modifier.size(14.dp))
                Text(
                    text = bossState.warningBanner.orEmpty(),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = Color(0xFFFFE8EE),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun CutsceneOverlay(
    cutscene: ActiveCutsceneState,
    photoSensitivity: Boolean,
    onAdvance: () -> Unit,
    onSkip: () -> Unit
) {
    val beat = cutscene.beats.getOrNull(cutscene.stepIndex) ?: return
    val isReconciliation = cutscene.kind == CutsceneKind.RECONCILIATION || cutscene.kind == CutsceneKind.COMBINED_INTRO

    Dialog(
        onDismissRequest = onSkip,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xF5070312), Color(0xF8130826), Color(0xF505020A))
                    )
                )
                .padding(20.dp)
                .testTag("cutscene_overlay"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xEE140C2A))
                    .border(
                        1.8.dp,
                        Brush.horizontalGradient(listOf(StardustGold, Color(0xFF00E5FF))),
                        RoundedCornerShape(24.dp)
                    )
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = when (cutscene.kind) {
                        CutsceneKind.RECONCILIATION -> "BROTHERS RECONCILED"
                        CutsceneKind.COMBINED_INTRO -> "TWIN STAR EMPORIUM"
                        CutsceneKind.CONVERGENCE_DEFEAT -> "FINALE: THE CONVERGENCE"
                    },
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    letterSpacing = 1.6.sp,
                    color = StardustGold
                )

                if (isReconciliation) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val cosmicActive = beat.speaker == "COSMIC" || beat.speaker == "BOTH"
                            val evilActive = beat.speaker == "EVIL" || beat.speaker == "BOTH"
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(155.dp)
                                    .border(
                                        width = if (cosmicActive) 2.dp else 1.dp,
                                        color = if (cosmicActive) StardustGold else Color(0x337558B0),
                                        shape = RoundedCornerShape(18.dp)
                                    )
                            ) {
                                ShopkeeperAvatar(
                                    isSpeaking = cosmicActive && !photoSensitivity,
                                    voiceAmplitude = if (cosmicActive) 0.55f else 0f,
                                    photoSensitivity = photoSensitivity,
                                    onTap = onAdvance,
                                    reactionToken = cutscene.stepIndex,
                                    reactionType = if (cosmicActive) ShopkeeperReaction.GREET else ShopkeeperReaction.NONE,
                                    activeAction = ShopkeeperAction.SMILES,
                                    actionToken = cutscene.stepIndex,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(155.dp)
                                    .border(
                                        width = if (evilActive) 2.dp else 1.dp,
                                        color = if (evilActive) Color(0xFF00E5FF) else Color(0x33FF3366),
                                        shape = RoundedCornerShape(18.dp)
                                    )
                            ) {
                                EvilShopkeeperAvatar(
                                    revealed = true,
                                    isSpeaking = evilActive && !photoSensitivity,
                                    voiceAmplitude = if (evilActive) 0.55f else 0f,
                                    photoSensitivity = photoSensitivity,
                                    isPeeved = false,
                                    reactionToken = cutscene.stepIndex,
                                    reactionType = if (evilActive) ShopkeeperReaction.GREET else ShopkeeperReaction.NONE,
                                    revealFlash = 0f,
                                    onTap = onAdvance,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Brush.horizontalGradient(listOf(Color(0xFF6E5216), Color(0xFF0B4D5C))))
                                .border(1.2.dp, Brush.horizontalGradient(listOf(StardustGold, Color(0xFF00E5FF))), RoundedCornerShape(10.dp))
                                .padding(vertical = 6.dp, horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "CYNDYRAETERNUM & DRAGOSDOMINI EMBRACE • HUGGING IN HARMONY",
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                letterSpacing = 1.2.sp,
                                color = Color.White
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFF280B3B), Color(0xFF082438))))
                            .border(1.5.dp, BossId.CONVERGENCE.accentColor, RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "STARLIGHT RESTORED • ${BossId.CONVERGENCE.title} DEFEATED",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF72F1FF),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Text(
                    text = beat.line,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = beat.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF9DF0FF),
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Scene ${cutscene.stepIndex + 1} / ${cutscene.beats.size}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = CosmicMuted
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CosmicButton(
                        text = "SKIP",
                        icon = Icons.Rounded.SkipNext,
                        onClick = onSkip,
                        testTag = "cutscene_skip_button",
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    )
                    CosmicButton(
                        text = if (cutscene.stepIndex + 1 >= cutscene.beats.size) "FINISH" else "NEXT",
                        icon = Icons.Rounded.PlayArrow,
                        style = CosmicButtonStyle.Primary,
                        onClick = onAdvance,
                        testTag = "cutscene_next_button",
                        modifier = Modifier.weight(1.2f),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CloudConflictDialog(
    conflict: CloudConflictProposal,
    onKeepLocal: () -> Unit,
    onUseCloud: () -> Unit,
    onDismiss: () -> Unit
) {
    val dateFmt = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("cloud_conflict_dialog"),
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF130B28)
        ) {
            Column(
                modifier = Modifier
                    .border(1.4.dp, Color(0xFF5DE6FF), RoundedCornerShape(22.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.CloudDone, null, tint = Color(0xFF5DE6FF))
                    Text(
                        text = "CLOUD SAVE CONFLICT",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = CosmicText
                    )
                }
                Text(
                    text = "Your Play Games cloud save differs from local progress. Choose which save to keep:",
                    style = MaterialTheme.typography.bodySmall,
                    color = CosmicMuted
                )

                ConflictSummaryCard(
                    title = "THIS DEVICE (LOCAL)",
                    highScore = conflict.localSave.highScore,
                    stardust = conflict.localSave.stardust,
                    quantumDust = conflict.localSave.quantumDust,
                    storyLevel = conflict.localSave.storyCurrentLevel,
                    timestamp = if (conflict.localSave.lastModifiedMs > 0L) dateFmt.format(Date(conflict.localSave.lastModifiedMs)) else "Recent",
                    accent = StardustGold
                )
                ConflictSummaryCard(
                    title = "GOOGLE PLAY GAMES (CLOUD)",
                    highScore = conflict.cloudSave.highScore,
                    stardust = conflict.cloudSave.stardust,
                    quantumDust = conflict.cloudSave.quantumDust,
                    storyLevel = conflict.cloudSave.storyCurrentLevel,
                    timestamp = if (conflict.cloudTimestampMs > 0L) dateFmt.format(Date(conflict.cloudTimestampMs)) else "Cloud Snapshot",
                    accent = Color(0xFF5DE6FF)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CosmicButton(
                        text = "KEEP LOCAL",
                        onClick = onKeepLocal,
                        testTag = "cloud_keep_local_button",
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    )
                    CosmicButton(
                        text = "USE CLOUD",
                        style = CosmicButtonStyle.Primary,
                        onClick = onUseCloud,
                        testTag = "cloud_use_cloud_button",
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ConflictSummaryCard(
    title: String,
    highScore: Int,
    stardust: Int,
    quantumDust: Int,
    storyLevel: Int,
    timestamp: String,
    accent: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1B1136))
            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(title, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = accent)
        Text(
            text = "High Score: $highScore • Story Ch.$storyLevel",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            color = Color.White
        )
        Text(
            text = "Stardust: $stardust • Quantum: $quantumDust • $timestamp",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            color = CosmicMuted
        )
    }
}
