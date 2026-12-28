package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GameplayMusicTrack
import com.example.model.STARFALL_ACHIEVEMENTS
import com.example.model.SaveData
import com.example.ui.theme.CosmicBorderPrimary
import com.example.ui.theme.CosmicDivider
import com.example.ui.theme.CosmicMuted
import com.example.ui.theme.CosmicOwned
import com.example.ui.theme.CosmicPurple
import com.example.ui.theme.CosmicText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StardustGold
import kotlin.math.roundToInt

/**
 * Sorted tabs shown on the left rail of the in-game Pause Menu.
 * Intentionally limited to essential in-game options: Audio (volumes & mutes),
 * Music (track switcher), and Achievements — keeping advanced options exclusively
 * in the main-menu Settings screen.
 */
enum class PauseMenuTab(
    val labelRes: Int,
    val icon: ImageVector,
    val testTag: String
) {
    AUDIO(R.string.pause_tab_audio, Icons.Rounded.GraphicEq, "pause_tab_audio"),
    MUSIC(R.string.pause_tab_music, Icons.Rounded.MusicNote, "pause_tab_music"),
    ACHIEVEMENTS(R.string.pause_tab_achievements, Icons.Rounded.EmojiEvents, "pause_tab_achievements")
}

@Composable
fun PauseMenuPanel(
    saveData: SaveData,
    onMusicToggle: (Boolean) -> Unit,
    onSfxToggle: (Boolean) -> Unit,
    onMusicVolumeChange: (Int) -> Unit,
    onSfxVolumeChange: (Int) -> Unit,
    onMusicTrackChange: (String) -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(PauseMenuTab.AUDIO) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(352.dp)
            .testTag("pause_menu_panel")
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xEA0C071A))
            .border(1.2.dp, Color(0xFF6D50B6), RoundedCornerShape(18.dp))
    ) {
        // Pinned Left-Side Tab Rail
        Column(
            modifier = Modifier
                .width(108.dp)
                .fillMaxHeight()
                .background(Color(0xCC070412))
                .padding(vertical = 10.dp, horizontal = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PauseMenuTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                val label = stringResource(tab.labelRes)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 58.dp)
                        .testTag(tab.testTag)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) {
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF43238C), Color(0xFF22114A))
                                )
                            } else {
                                Brush.horizontalGradient(
                                    listOf(Color.Transparent, Color.Transparent)
                                )
                            }
                        )
                        .border(
                            width = if (isSelected) 1.dp else 0.dp,
                            color = if (isSelected) CosmicBorderPrimary.copy(alpha = 0.85f) else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = CosmicBorderPrimary),
                            onClick = { selectedTab = tab }
                        )
                        .padding(end = 6.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(28.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (isSelected) StardustGold else Color.Transparent)
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = label,
                            tint = if (isSelected) StardustGold else CosmicMuted,
                            modifier = Modifier.size(19.dp)
                        )
                        Text(
                            text = label,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 11.sp,
                            color = if (isSelected) Color.White else Color(0xFFA799CA),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        VerticalDivider(
            thickness = 1.dp,
            color = Color(0xFF3F2B6B)
        )

        // Scrollable Right Content Pane
        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = {
                fadeIn(tween(150, easing = FastOutSlowInEasing)) togetherWith
                    fadeOut(tween(120, easing = FastOutSlowInEasing))
            },
            label = "pause_tab_content",
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) { tab ->
            when (tab) {
                PauseMenuTab.AUDIO -> PauseAudioPane(
                    saveData = saveData,
                    onMusicToggle = onMusicToggle,
                    onSfxToggle = onSfxToggle,
                    onMusicVolumeChange = onMusicVolumeChange,
                    onSfxVolumeChange = onSfxVolumeChange,
                    onToggleMute = onToggleMute
                )

                PauseMenuTab.MUSIC -> PauseMusicPane(
                    saveData = saveData,
                    onMusicTrackChange = onMusicTrackChange
                )

                PauseMenuTab.ACHIEVEMENTS -> PauseAchievementsPane(
                    unlockedMap = saveData.achievements
                )
            }
        }
    }
}

@Composable
private fun PausePaneHeader(title: String) {
    Text(
        text = title,
        fontFamily = SpaceGroteskFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        letterSpacing = 1.5.sp,
        color = StardustGold
    )
}

@Composable
private fun PauseAudioPane(
    saveData: SaveData,
    onMusicToggle: (Boolean) -> Unit,
    onSfxToggle: (Boolean) -> Unit,
    onMusicVolumeChange: (Int) -> Unit,
    onSfxVolumeChange: (Int) -> Unit,
    onToggleMute: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("pause_pane_audio")
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PausePaneHeader(stringResource(R.string.pause_audio_heading))

        // Music Mute Switch
        PauseMuteSwitchRow(
            icon = if (saveData.music && !saveData.muted) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
            label = stringResource(R.string.settings_music),
            statusLabel = if (saveData.music && !saveData.muted) {
                stringResource(R.string.pause_status_on)
            } else {
                stringResource(R.string.pause_status_muted)
            },
            checked = saveData.music,
            onCheckedChange = onMusicToggle,
            testTag = "pause_music_mute_toggle"
        )

        PauseVolumeRow(
            label = stringResource(R.string.settings_music_vol),
            value = saveData.musicVolume,
            enabled = saveData.music && !saveData.muted,
            onValueChange = onMusicVolumeChange,
            testTag = "pause_music_volume_slider"
        )

        HorizontalDivider(color = CosmicDivider)

        // SFX Mute Switch
        PauseMuteSwitchRow(
            icon = if (saveData.sfx && !saveData.muted) {
                Icons.AutoMirrored.Rounded.VolumeUp
            } else {
                Icons.AutoMirrored.Rounded.VolumeOff
            },
            label = stringResource(R.string.settings_sfx),
            statusLabel = if (saveData.sfx && !saveData.muted) {
                stringResource(R.string.pause_status_on)
            } else {
                stringResource(R.string.pause_status_muted)
            },
            checked = saveData.sfx,
            onCheckedChange = onSfxToggle,
            testTag = "pause_sfx_mute_toggle"
        )

        PauseVolumeRow(
            label = stringResource(R.string.settings_sfx_vol),
            value = saveData.sfxVolume,
            enabled = saveData.sfx && !saveData.muted,
            onValueChange = onSfxVolumeChange,
            testTag = "pause_sfx_volume_slider"
        )

        Spacer(modifier = Modifier.height(2.dp))

        CosmicButton(
            text = if (saveData.muted) stringResource(R.string.pause_master_unmute)
            else stringResource(R.string.pause_master_mute),
            icon = if (saveData.muted) Icons.AutoMirrored.Rounded.VolumeUp
            else Icons.AutoMirrored.Rounded.VolumeOff,
            style = if (saveData.muted) CosmicButtonStyle.Primary else CosmicButtonStyle.Secondary,
            onClick = onToggleMute,
            testTag = "pause_master_mute_button",
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun PauseMuteSwitchRow(
    icon: ImageVector,
    label: String,
    statusLabel: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (checked) CosmicBorderPrimary else Color(0xFF7B6B9B),
            modifier = Modifier.size(18.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = CosmicText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = statusLabel,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                color = if (checked) CosmicOwned else Color(0xFFFF88A2)
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFF5138A1),
                checkedBorderColor = Color(0xFF8D67FF),
                uncheckedThumbColor = Color(0xFFA89BC7),
                uncheckedTrackColor = Color(0xFF332548),
                uncheckedBorderColor = Color(0xFF6D50A7)
            )
        )
    }
}

@Composable
private fun PauseVolumeRow(
    label: String,
    value: Int,
    enabled: Boolean,
    onValueChange: (Int) -> Unit,
    testTag: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = if (enabled) Color(0xFFD8D0E9) else CosmicMuted,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$value%",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = if (enabled) Color(0xFFCBBBF0) else CosmicMuted
            )
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.roundToInt()) },
            valueRange = 0f..100f,
            modifier = Modifier.testTag(testTag),
            colors = SliderDefaults.colors(
                thumbColor = if (enabled) CosmicBorderPrimary else Color(0xFF6A5C8A),
                activeTrackColor = if (enabled) CosmicPurple else Color(0xFF473A63),
                inactiveTrackColor = Color(0xFF281D3B)
            )
        )
    }
}

@Composable
private fun PauseMusicPane(
    saveData: SaveData,
    onMusicTrackChange: (String) -> Unit
) {
    val selected = GameplayMusicTrack.fromId(saveData.musicTrack)
    val visibleTracks = remember(saveData.ownedMusicTracks, saveData.evilShopUnlocked) {
        GameplayMusicTrack.entries.filter {
            (!it.isSecret || it.id in saveData.ownedMusicTracks) &&
                (!it.isEvilShop || saveData.evilShopUnlocked || it.id in saveData.ownedMusicTracks)
        }
    }
    val unlockedTracks = remember(visibleTracks, saveData.ownedMusicTracks) {
        visibleTracks.filter { it == GameplayMusicTrack.Auto || it.id in saveData.ownedMusicTracks }
    }
    val lockedTracks = remember(visibleTracks, saveData.ownedMusicTracks) {
        visibleTracks.filter { it != GameplayMusicTrack.Auto && it.id !in saveData.ownedMusicTracks }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("pause_pane_music")
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PausePaneHeader(stringResource(R.string.pause_music_heading))
        Text(
            text = stringResource(R.string.pause_now_playing, selected.label),
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            color = CosmicOwned,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        unlockedTracks.forEach { track ->
            val isSelected = track == selected
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("pause_track_${track.id.lowercase()}")
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) Color(0xFF3E2285) else Color(0xBB160E2B))
                    .border(
                        width = if (isSelected) 1.4.dp else 1.dp,
                        color = if (isSelected) StardustGold else Color(0xFF4A3570),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = StardustGold),
                        onClick = { onMusicTrackChange(track.id) }
                    )
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = if (isSelected) StardustGold else CosmicBorderPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.label,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (isSelected) Color.White else CosmicText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = track.description,
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 10.sp,
                        color = CosmicMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (lockedTracks.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.pause_locked_tracks),
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                letterSpacing = 1.sp,
                color = Color(0xFF8C7DB0)
            )
            lockedTracks.forEach { track ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("pause_track_locked_${track.id.lowercase()}")
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x66100A1D))
                        .border(1.dp, Color(0xFF2D2047), RoundedCornerShape(12.dp))
                        .clickable(onClick = { onMusicTrackChange(track.id) })
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = Color(0xFF7B6B9B),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = track.label,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = Color(0xFF8678A6),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun PauseAchievementsPane(
    unlockedMap: Map<String, Boolean>
) {
    val totalCount = STARFALL_ACHIEVEMENTS.size
    val unlockedCount = STARFALL_ACHIEVEMENTS.count { unlockedMap[it.key] == true }
    val progress = if (totalCount > 0) unlockedCount.toFloat() / totalCount.toFloat() else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("pause_pane_achievements")
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PausePaneHeader(stringResource(R.string.pause_achievements_heading))

        // Compact progress header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xCC160D2B))
                .border(1.dp, Color(0xFF5D41A1), RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.achievements_unlocked_count, unlockedCount, totalCount),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = StardustGold
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = CosmicText
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xFF261A40))
            ) {
                if (progress > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress.coerceIn(0f, 1f))
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF9B73E8), StardustGold, Color(0xFF00E5FF))
                                )
                            )
                    )
                }
            }
        }

        STARFALL_ACHIEVEMENTS.forEach { achievement ->
            val isUnlocked = unlockedMap[achievement.key] == true
            val isSecretHidden = achievement.isSecret && !isUnlocked
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        when {
                            isUnlocked && achievement.isSecret -> Color(0xE01D1230)
                            isSecretHidden -> Color(0xCC14091A)
                            else -> Color(0xCC110B20)
                        }
                    )
                    .border(
                        width = 1.dp,
                        color = when {
                            isUnlocked && achievement.isSecret -> StardustGold
                            isUnlocked -> Color(0xFF8C66DC)
                            isSecretHidden -> Color(0xFF5D243F)
                            else -> Color(0xFF392B56)
                        },
                        shape = RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = when {
                        isSecretHidden -> Icons.Rounded.Lock
                        isUnlocked -> Icons.Rounded.Star
                        else -> Icons.Rounded.StarOutline
                    },
                    contentDescription = when {
                        isUnlocked -> "Unlocked"
                        isSecretHidden -> "Secret locked"
                        else -> "Locked"
                    },
                    tint = when {
                        isUnlocked -> StardustGold
                        isSecretHidden -> Color(0xFFFF6688)
                        else -> Color(0xFF7B69A8)
                    },
                    modifier = Modifier.size(18.dp)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = if (isSecretHidden) "???" else achievement.title,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (isSecretHidden) Color(0xFFD6B8CC) else CosmicText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isSecretHidden) {
                            stringResource(R.string.achievements_secret_hint)
                        } else {
                            achievement.description
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 10.sp,
                        color = CosmicMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
