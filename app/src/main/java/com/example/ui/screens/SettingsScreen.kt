package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.data.CloudSyncUiState
import com.example.model.GameplayMusicTrack
import com.example.model.SaveData
import com.example.ui.components.CosmicBackRow
import com.example.ui.components.CosmicButton
import com.example.ui.components.CosmicButtonStyle
import com.example.ui.theme.CosmicBorderPrimary
import com.example.ui.theme.CosmicDivider
import com.example.ui.theme.CosmicMuted
import com.example.ui.theme.CosmicPurple
import com.example.ui.theme.CosmicSubtle
import com.example.ui.theme.CosmicText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    saveData: SaveData,
    onBack: () -> Unit,
    onMusicToggle: (Boolean) -> Unit,
    onSfxToggle: (Boolean) -> Unit,
    onMusicVolumeChange: (Int) -> Unit,
    onSfxVolumeChange: (Int) -> Unit,
    onMusicTrackChange: (String) -> Unit,
    onToggleMute: () -> Unit,
    onThreeDToggle: (Boolean) -> Unit,
    onPhotoSensitivityToggle: (Boolean) -> Unit,
    onExportSave: () -> Unit,
    onImportSave: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenEvilShop: () -> Unit,
    modifier: Modifier = Modifier,
    cloudSyncState: CloudSyncUiState = CloudSyncUiState(),
    onCloudAutoSyncToggle: (Boolean) -> Unit = {},
    onCloudSignIn: () -> Unit = {},
    onCloudSyncNow: () -> Unit = {}
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        CosmicBackRow(
            label = stringResource(R.string.action_back_menu),
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            onClick = onBack,
            testTag = "settings_back_button"
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 580.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xE8100A20))
                .border(1.dp, Color(0xFF6D50B6), RoundedCornerShape(22.dp))
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                Icon(Icons.Rounded.Settings, null, tint = CosmicBorderPrimary, modifier = Modifier.size(24.dp))
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = CosmicText
                )
            }

            SettingSwitchRow(
                icon = Icons.Rounded.MusicNote,
                label = stringResource(R.string.settings_music),
                checked = saveData.music,
                onCheckedChange = onMusicToggle,
                testTag = "settings_music_toggle"
            )
            HorizontalDivider(color = CosmicDivider)

            SettingSwitchRow(
                icon = Icons.Rounded.GraphicEq,
                label = stringResource(R.string.settings_sfx),
                checked = saveData.sfx,
                onCheckedChange = onSfxToggle,
                testTag = "settings_sfx_toggle"
            )
            HorizontalDivider(color = CosmicDivider)

            VolumeSliderRow(
                label = stringResource(R.string.settings_music_vol),
                value = saveData.musicVolume,
                onValueChange = onMusicVolumeChange
            )
            HorizontalDivider(color = CosmicDivider)

            VolumeSliderRow(
                label = stringResource(R.string.settings_sfx_vol),
                value = saveData.sfxVolume,
                onValueChange = onSfxVolumeChange
            )
            HorizontalDivider(color = CosmicDivider)

            MusicTrackSelectorRow(
                selectedTrackId = saveData.musicTrack,
                ownedTrackIds = saveData.ownedMusicTracks,
                showEvilTracks = saveData.evilShopUnlocked,
                onSelectTrack = onMusicTrackChange
            )

            CosmicButton(
                text = if (saveData.muted) stringResource(R.string.action_unmute)
                else stringResource(R.string.action_mute),
                icon = if (saveData.muted) Icons.AutoMirrored.Rounded.VolumeUp
                else Icons.AutoMirrored.Rounded.VolumeOff,
                onClick = onToggleMute,
                testTag = "settings_mute_button",
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider(color = CosmicDivider)

            Text(
                text = stringResource(R.string.settings_display),
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 2.sp,
                color = Color(0xFFC7B7ED),
                modifier = Modifier.padding(top = 4.dp)
            )

            SettingSwitchRow(
                icon = Icons.Rounded.ViewInAr,
                label = stringResource(R.string.settings_3d_blocks),
                checked = saveData.threeD,
                onCheckedChange = onThreeDToggle,
                testTag = "settings_3d_toggle"
            )
            HorizontalDivider(color = CosmicDivider)

            SettingSwitchRow(
                icon = Icons.Rounded.WarningAmber,
                label = stringResource(R.string.settings_photo_sensitivity),
                checked = saveData.photoSensitivity,
                onCheckedChange = onPhotoSensitivityToggle,
                testTag = "settings_photosensitivity_toggle"
            )
            Text(
                text = stringResource(R.string.settings_photo_sensitivity_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = CosmicSubtle,
                fontSize = 12.sp
            )

            // Save Data Panel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xAA0B0714))
                    .border(1.dp, Color(0xFF3D2A5E), RoundedCornerShape(14.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Save, null, tint = CosmicBorderPrimary, modifier = Modifier.size(18.dp))
                    Text(
                        text = stringResource(R.string.settings_save_data),
                        style = MaterialTheme.typography.titleMedium,
                        color = CosmicText
                    )
                }
                Text(
                    text = stringResource(R.string.settings_save_data_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = CosmicMuted
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CosmicButton(
                        text = stringResource(R.string.action_export_save),
                        icon = Icons.Rounded.Upload,
                        onClick = onExportSave,
                        testTag = "settings_export_save_button",
                        modifier = Modifier.weight(1f)
                    )
                    CosmicButton(
                        text = stringResource(R.string.action_import_save),
                        icon = Icons.Rounded.Download,
                        onClick = onImportSave,
                        testTag = "settings_import_save_button",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Google Play Games Cloud Sync Panel
            Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .testTag("settings_cloud_sync_card")
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xAA08111E))
                        .border(1.dp, Color(0x665DE6FF), RoundedCornerShape(14.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = when {
                                cloudSyncState.syncing -> Icons.Rounded.CloudSync
                                cloudSyncState.isSignedIn -> Icons.Rounded.CloudDone
                                else -> Icons.Rounded.CloudOff
                            },
                            contentDescription = null,
                            tint = if (cloudSyncState.isSignedIn) QuantumCyan else CosmicMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CLOUD SAVES (PLAY GAMES)",
                                style = MaterialTheme.typography.titleSmall,
                                color = CosmicText
                            )
                            Text(
                                text = cloudSyncState.playerDisplayName,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = if (cloudSyncState.isSignedIn) QuantumCyan else CosmicMuted
                            )
                        }
                    }

                    if (cloudSyncState.statusNote.isNotBlank()) {
                        Text(
                            text = cloudSyncState.statusNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = CosmicSubtle,
                            fontSize = 11.sp
                        )
                    }

                    SettingSwitchRow(
                        icon = Icons.Rounded.CloudSync,
                        label = "Auto-Sync Cloud Save",
                        checked = saveData.cloudAutoSync,
                        onCheckedChange = onCloudAutoSyncToggle,
                        testTag = "settings_cloud_autosync_toggle"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CosmicButton(
                            text = if (cloudSyncState.isSignedIn) "CONNECTED" else "SIGN IN",
                            style = if (cloudSyncState.isSignedIn) CosmicButtonStyle.Secondary else CosmicButtonStyle.Primary,
                            onClick = onCloudSignIn,
                            testTag = "settings_cloud_signin_button",
                            modifier = Modifier.weight(1f)
                        )
                        CosmicButton(
                            text = if (cloudSyncState.syncing) "SYNCING…" else "SYNC NOW",
                            onClick = onCloudSyncNow,
                            testTag = "settings_cloud_sync_now_button",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

            CosmicButton(
                text = stringResource(R.string.action_achievements),
                icon = Icons.Rounded.EmojiEvents,
                onClick = onOpenAchievements,
                testTag = "settings_achievements_button",
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
            )

            // Hidden Geometry Dash-style secret vault door leading to the Evil Shopkeeper
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("settings_evil_shop_door")
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xD9190512))
                    .border(1.2.dp, Color(0x99FF3366), RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenEvilShop)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = if (saveData.evilShopUnlocked) Icons.Rounded.BlurOn else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = if (saveData.evilShopUnlocked) QuantumCyan else QuantumCrimson,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(
                            if (saveData.evilShopUnlocked) R.string.settings_secret_vault_title
                            else R.string.settings_secret_vault_hidden_title
                        ),
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        letterSpacing = 1.6.sp,
                        color = Color(0xFFFFC9D6)
                    )
                    Text(
                        text = stringResource(
                            if (saveData.evilShopUnlocked) R.string.settings_secret_vault_unlocked
                            else R.string.settings_secret_vault_hidden_subtitle
                        ),
                        fontSize = 10.sp,
                        color = if (saveData.evilShopUnlocked) QuantumCyan else Color(0xFFB38FA0),
                        maxLines = 1
                    )
                }
                if (saveData.evilShopUnlocked) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(Icons.Rounded.BlurOn, null, tint = QuantumCyan, modifier = Modifier.size(16.dp))
                        Text(
                            text = saveData.quantumDust.toString(),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = QuantumCyan
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, null, tint = CosmicBorderPrimary, modifier = Modifier.size(20.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = CosmicText,
            modifier = Modifier.weight(1f)
        )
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
private fun VolumeSliderRow(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFFD8D0E9),
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "$value%",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Color(0xFFBBA8E7),
                textAlign = TextAlign.End
            )
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.roundToInt()) },
            valueRange = 0f..100f,
            colors = SliderDefaults.colors(
                thumbColor = CosmicBorderPrimary,
                activeTrackColor = CosmicPurple,
                inactiveTrackColor = Color(0xFF332548)
            )
        )
    }
}

@Composable
private fun MusicTrackSelectorRow(
    selectedTrackId: String,
    ownedTrackIds: List<String>,
    showEvilTracks: Boolean,
    onSelectTrack: (String) -> Unit
) {
    val selected = GameplayMusicTrack.fromId(selectedTrackId)
    val visibleTracks = GameplayMusicTrack.entries.filter {
        (!it.isSecret || it.id in ownedTrackIds) &&
            (!it.isEvilShop || showEvilTracks || it.id in ownedTrackIds)
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_music_track),
            style = MaterialTheme.typography.bodyLarge,
            color = Color(0xFFD8D0E9)
        )
        val rows = visibleTracks.chunked(2)
        rows.forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pair.forEach { track ->
                    val isOwned = track == GameplayMusicTrack.Auto || track.id in ownedTrackIds
                    val isSelected = track == selected
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("settings_track_${track.id.lowercase()}")
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                when {
                                    isSelected -> Color(0xFF472C94)
                                    isOwned -> Color(0xAA0B0714)
                                    else -> Color(0x66090611)
                                }
                            )
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = when {
                                    isSelected -> CosmicBorderPrimary
                                    isOwned -> Color(0xFF4A3570)
                                    else -> Color(0xFF312446)
                                },
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelectTrack(track.id) }
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isOwned) track.label else "${track.label} • SHOP",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (isOwned) 11.sp else 10.sp,
                            letterSpacing = 0.8.sp,
                            color = when {
                                isSelected -> Color.White
                                isOwned -> Color(0xFFC2B4E0)
                                else -> Color(0xFF7B6B9B)
                            },
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
