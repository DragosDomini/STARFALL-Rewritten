package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.BlockCreationOverride
import com.example.model.BlockCreationSlot
import com.example.model.BlockSkinOption
import com.example.model.BlockTextureOption
import com.example.model.ClearFxOption
import com.example.model.GhostStyleOption
import com.example.model.HexColorUtils
import com.example.model.ParticleStyleOption
import com.example.model.SaveData
import com.example.model.StarfallThemeOption
import com.example.model.UiBorderOption
import com.example.model.UiButtonOption
import com.example.ui.screens.QuantumCyan
import com.example.ui.theme.CosmicMuted
import com.example.ui.theme.CosmicText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PieceCyan
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StardustGold

@Composable
fun CreationStudioDialog(
    saveData: SaveData,
    creationImages: Map<String, ImageBitmap>,
    photoSensitivity: Boolean,
    onApply: (BlockCreationSlot, String, String?, Boolean, Float) -> Unit,
    onPickImage: (BlockCreationSlot, String) -> Unit,
    onRestoreDefault: (BlockCreationSlot, String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedSlot by remember { mutableStateOf(BlockCreationSlot.BLOCK_SKIN) }

    val ownedItemsForSlot: List<Pair<String, String>> = remember(saveData, selectedSlot) {
        when (selectedSlot) {
            BlockCreationSlot.BLOCK_SKIN -> saveData.ownedBlockSkins.map { it to BlockSkinOption.fromId(it).displayName }
            BlockCreationSlot.BLOCK_TEXTURE -> saveData.ownedBlockTextures.map { it to BlockTextureOption.fromId(it).displayName }
            BlockCreationSlot.THEME -> saveData.ownedThemes.map { it to StarfallThemeOption.fromId(it).displayName }
            BlockCreationSlot.BORDER -> saveData.ownedBorderStyles.map { it to UiBorderOption.fromId(it).displayName }
            BlockCreationSlot.BUTTON -> saveData.ownedButtonStyles.map { it to UiButtonOption.fromId(it).displayName }
            BlockCreationSlot.GHOST_STYLE -> saveData.ownedGhostStyles.map { it to GhostStyleOption.fromId(it).displayName }
            BlockCreationSlot.CLEAR_FX -> saveData.ownedClearFx.map { it to ClearFxOption.fromId(it).displayName }
            BlockCreationSlot.PARTICLE -> saveData.ownedParticleStyles.map { it to ParticleStyleOption.fromId(it).displayName }
        }
    }

    var selectedItemId by remember(selectedSlot, ownedItemsForSlot) {
        mutableStateOf(ownedItemsForSlot.firstOrNull()?.first.orEmpty())
    }

    val currentKey = BlockCreationOverride.buildKey(selectedSlot, selectedItemId)
    val existing = saveData.creationOverrides[currentKey]
    val customBitmap = creationImages[currentKey]

    var hexText by remember(currentKey, existing?.customColorHex) {
        mutableStateOf(existing?.customColorHex ?: "#8F68FF")
    }
    var useCustomColor by remember(currentKey, existing?.customColorHex) {
        mutableStateOf(existing?.customColorHex != null)
    }
    var useCustomImage by remember(currentKey, existing?.useCustomImage) {
        mutableStateOf(existing?.useCustomImage == true)
    }
    var imageScale by remember(currentKey, existing?.imageScale) {
        mutableFloatStateOf(existing?.imageScale ?: 1f)
    }

    LaunchedEffect(ownedItemsForSlot) {
        if (ownedItemsForSlot.none { it.first == selectedItemId }) {
            selectedItemId = ownedItemsForSlot.firstOrNull()?.first.orEmpty()
        }
    }

    val swatches = listOf("#8F68FF", "#FFE15B", "#00E5FF", "#FF4D6D", "#5CFF9B", "#FF9040", "#FFFFFF")
    val previewTint = if (useCustomColor && HexColorUtils.isValidHex(hexText)) {
        HexColorUtils.parseColorIntOrNull(hexText)?.let { Color(it) }
    } else null

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .clip(RoundedCornerShape(22.dp))
                .border(1.5.dp, Brush.horizontalGradient(listOf(StardustGold, PieceCyan)), RoundedCornerShape(22.dp))
                .testTag("creation_studio_dialog"),
            color = Color(0xFF120926)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = StardustGold)
                        Column {
                            Text(
                                text = "BLOCK OF CREATION STUDIO",
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = CosmicText
                            )
                            Text(
                                text = "Customize tints and artwork on owned items",
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 11.sp,
                                color = CosmicMuted
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("creation_studio_close_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close studio", tint = CosmicMuted)
                    }
                }

                // Category tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BlockCreationSlot.entries.forEach { slot ->
                        val active = slot == selectedSlot
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) Color(0xFF3A1E7A) else Color(0xFF1A1032))
                                .border(
                                    width = if (active) 1.2.dp else 1.dp,
                                    color = if (active) StardustGold else Color(0x447558B0),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = StardustGold),
                                    onClick = { selectedSlot = slot }
                                )
                                .padding(horizontal = 12.dp)
                                .testTag("creation_slot_${slot.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = slot.displayName.uppercase(),
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (active) Color.White else CosmicMuted
                            )
                        }
                    }
                }

                // Item picker within slot
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ownedItemsForSlot.forEach { (id, label) ->
                        val active = id == selectedItemId
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) Color(0xFF0E3C4C) else Color(0xFF160D2B))
                                .border(
                                    width = if (active) 1.2.dp else 1.dp,
                                    color = if (active) QuantumCyan else Color(0x337558B0),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = QuantumCyan),
                                    onClick = { selectedItemId = id }
                                )
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                color = if (active) Color.White else CosmicMuted
                            )
                        }
                    }
                }

                // Live Preview tile
                val pathBuf = remember { Path() }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF0C071A))
                        .border(1.dp, Color(0x557558B0), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(62.dp)) {
                        val s = size.minDimension
                        val cr = CornerRadius(8f, 8f)
                        val base = previewTint ?: Color(0xFF8F68FF)
                        drawRoundRect(base, Offset.Zero, Size(s, s), cr)
                        if (selectedSlot.supportsCustomImage && useCustomImage && customBitmap != null) {
                            drawCustomScaledCellBitmap(
                                bitmap = customBitmap,
                                x0 = 0f,
                                y0 = 0f,
                                sizePx = s,
                                cornerRadius = cr,
                                imageScale = imageScale,
                                clipPathBuf = pathBuf,
                                tintOverlay = previewTint
                            )
                        } else if (selectedSlot == BlockCreationSlot.BLOCK_TEXTURE) {
                            drawBlockTextureOverlay(
                                texture = BlockTextureOption.fromId(selectedItemId),
                                x0 = 0f,
                                y0 = 0f,
                                s = s,
                                cornerRadius = cr,
                                colIndex = 0,
                                rowIndex = 0,
                                textureTint = previewTint,
                                customTexBitmap = null,
                                customTexScale = imageScale,
                                clipPathBuf = pathBuf
                            )
                        }
                        if (!photoSensitivity) {
                            drawRoundRect(
                                Color.White.copy(alpha = 0.25f),
                                Offset(2f, 2f),
                                Size(s - 4f, s * 0.22f),
                                cr
                            )
                        }
                    }
                }

                // Color tint controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Custom Tint Color",
                        style = MaterialTheme.typography.titleSmall,
                        color = CosmicText
                    )
                    Switch(
                        checked = useCustomColor,
                        onCheckedChange = { useCustomColor = it },
                        modifier = Modifier.testTag("creation_color_toggle")
                    )
                }

                if (useCustomColor) {
                    OutlinedTextField(
                        value = hexText,
                        onValueChange = { hexText = it.take(7).uppercase() },
                        label = { Text("Hex Color (#RRGGBB)") },
                        singleLine = true,
                        isError = !HexColorUtils.isValidHex(hexText),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("creation_hex_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        swatches.forEach { hex ->
                            val c = Color(HexColorUtils.parseColorIntOrNull(hex) ?: 0xFF8F68FF.toInt())
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(c)
                                    .border(
                                        width = if (hexText == hex) 2.dp else 1.dp,
                                        color = if (hexText == hex) StardustGold else Color.White.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { hexText = hex }
                            )
                        }
                    }
                }

                // Custom image controls (for Block Skins & Textures)
                if (selectedSlot.supportsCustomImage) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Use Custom Artwork",
                            style = MaterialTheme.typography.titleSmall,
                            color = CosmicText
                        )
                        Switch(
                            checked = useCustomImage,
                            onCheckedChange = { useCustomImage = it },
                            modifier = Modifier.testTag("creation_image_toggle")
                        )
                    }
                    CosmicButton(
                        text = if (customBitmap != null) "REPLACE IMAGE" else "PICK IMAGE",
                        icon = Icons.Rounded.Image,
                        onClick = {
                            if (selectedItemId.isNotBlank()) {
                                onPickImage(selectedSlot, selectedItemId)
                            }
                        },
                        testTag = "creation_pick_image_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (useCustomImage) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Image Scale: ${String.format("%.2f", imageScale)}x",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = CosmicMuted
                            )
                            Slider(
                                value = imageScale,
                                onValueChange = { imageScale = it },
                                valueRange = 0.5f..2.0f,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CosmicButton(
                        text = "DEFAULT",
                        icon = Icons.Rounded.Refresh,
                        onClick = {
                            if (selectedItemId.isNotBlank()) {
                                onRestoreDefault(selectedSlot, selectedItemId)
                            }
                        },
                        testTag = "creation_restore_button",
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                    )
                    CosmicButton(
                        text = "APPLY",
                        icon = Icons.Rounded.Save,
                        style = CosmicButtonStyle.Primary,
                        onClick = {
                            if (selectedItemId.isNotBlank()) {
                                onApply(
                                    selectedSlot,
                                    selectedItemId,
                                    if (useCustomColor && HexColorUtils.isValidHex(hexText)) hexText else null,
                                    selectedSlot.supportsCustomImage && useCustomImage,
                                    imageScale
                                )
                            }
                        },
                        testTag = "creation_apply_button",
                        modifier = Modifier.weight(1.2f),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}
