package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CharacterItemSlot
import com.example.model.HexColorUtils
import com.example.model.PlayerModelConfig
import com.example.model.STARFALL_CHARACTER_ITEMS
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

private val PilotPrimarySwatches = listOf(
    "#8F68FF" to "Nebula Violet",
    "#00C2FF" to "Astral Cyan",
    "#FF4D79" to "Crimson Nova",
    "#36E29B" to "Emerald Orbit",
    "#FF8A3D" to "Solar Amber",
    "#5E7BFF" to "Deep Indigo",
    "#E35CFF" to "Plasma Magenta",
    "#C8D6F0" to "Starlight Silver"
)

private val PilotAccentSwatches = listOf(
    "#FFE15B" to "Stardust Gold",
    "#00E5FF" to "Quantum Cyan",
    "#FF5D7A" to "Rift Rose",
    "#FFFFFF" to "Pure Radiance",
    "#5CFF87" to "Neon Mint",
    "#BD67FF" to "Prism Violet",
    "#FFAA40" to "Dawn Bronze",
    "#72F1FF" to "Glacier Glow"
)

@Composable
fun StoryCharacterCreatorScreen(
    saveData: SaveData,
    onBack: () -> Unit,
    onConfirmPilot: (callsign: String, config: PlayerModelConfig) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var callsign by rememberSaveable { mutableStateOf(saveData.pilotCallsign) }
    var headId by rememberSaveable { mutableStateOf(saveData.playerModel.headId) }
    var faceId by rememberSaveable { mutableStateOf(saveData.playerModel.faceId) }
    var hairId by rememberSaveable { mutableStateOf(saveData.playerModel.hairId) }
    var outfitId by rememberSaveable { mutableStateOf(saveData.playerModel.outfitId) }
    var accessoryId by rememberSaveable { mutableStateOf(saveData.playerModel.accessoryId) }
    var materialId by rememberSaveable { mutableStateOf(saveData.playerModel.materialId) }
    var primaryHex by rememberSaveable { mutableStateOf(saveData.playerModel.primaryColorHex) }
    var accentHex by rememberSaveable { mutableStateOf(saveData.playerModel.accentColorHex) }
    var validationMessage by rememberSaveable { mutableStateOf<String?>(null) }

    val draftConfig = remember(headId, faceId, hairId, outfitId, accessoryId, materialId, primaryHex, accentHex) {
        PlayerModelConfig(
            headId = headId,
            faceId = faceId,
            hairId = hairId,
            outfitId = outfitId,
            accessoryId = accessoryId,
            materialId = materialId,
            primaryColorHex = primaryHex,
            accentColorHex = accentHex
        )
    }

    val ownedGearBySlot = remember(saveData.ownedCharacterItems) {
        STARFALL_CHARACTER_ITEMS
            .filter { it.id in saveData.ownedCharacterItems }
            .groupBy { it.slot }
    }

    val trimmedCallsign = callsign.trim()
    val canConfirm = trimmedCallsign.isNotEmpty()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("story_character_creator_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        CosmicBackRow(
            label = "BACK TO MENU",
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            onClick = onBack,
            testTag = "creator_back_button"
        )

        // Header + Step Indicator
        CosmicCard(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Person, contentDescription = null, tint = Color(0xFF72F1FF), modifier = Modifier.size(18.dp))
                    Text(
                        text = "STORY ONBOARDING • STEP 1 OF 2",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.4.sp,
                        color = Color(0xFF72F1FF)
                    )
                }

                Text(
                    text = "CREATE YOUR PILOT",
                    style = MaterialTheme.typography.headlineSmall,
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    color = CosmicText,
                    letterSpacing = 1.2.sp
                )

                Text(
                    text = "Before entering Chapter 1, forge your pilot identity and choose your flight suit colors.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CosmicMuted,
                    textAlign = TextAlign.Center
                )

                // Live Pilot Avatar Preview
                Box(
                    modifier = Modifier
                        .size(164.dp)
                        .padding(top = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PlayerModelCanvas(
                        config = draftConfig,
                        photoSensitivity = saveData.photoSensitivity,
                        modifier = Modifier.fillMaxSize(),
                        testTag = "creator_pilot_preview"
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF281948), Color(0xFF172742))
                            )
                        )
                        .border(1.dp, StardustGold.copy(alpha = 0.6f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (trimmedCallsign.isNotEmpty()) trimmedCallsign.uppercase() else "UNNAMED PILOT",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.5.sp,
                        color = if (trimmedCallsign.isNotEmpty()) StardustGold else CosmicMuted
                    )
                }
            }
        }

        // Callsign Input Card
        CosmicCard(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "PILOT CALLSIGN",
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    letterSpacing = 1.sp,
                    color = StardustGold
                )

                OutlinedTextField(
                    value = callsign,
                    onValueChange = { raw ->
                        callsign = raw.take(16)
                        if (validationMessage != null && raw.isNotBlank()) {
                            validationMessage = null
                        }
                    },
                    singleLine = true,
                    placeholder = {
                        Text("Enter your callsign (e.g. NOVA)", color = CosmicMuted.copy(alpha = 0.7f))
                    },
                    supportingText = {
                        Text(
                            text = validationMessage ?: "${trimmedCallsign.length} / 16 characters",
                            color = if (validationMessage != null) Color(0xFFFF80A0) else CosmicMuted,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp
                        )
                    },
                    isError = validationMessage != null,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = CosmicText,
                        unfocusedTextColor = CosmicText,
                        focusedBorderColor = Color(0xFF72F1FF),
                        unfocusedBorderColor = CosmicBorder,
                        focusedContainerColor = Color(0xAA160C2E),
                        unfocusedContainerColor = Color(0x88160C2E),
                        cursorColor = StardustGold
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pilot_callsign_input")
                )
            }
        }

        // Colors & Gear Card
        CosmicCard(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ColorSwatchRow(
                    label = "PRIMARY SUIT COLOR",
                    swatches = PilotPrimarySwatches,
                    selectedHex = primaryHex,
                    onSelect = { primaryHex = it },
                    testTagPrefix = "creator_primary_swatch"
                )

                HorizontalDivider(color = CosmicBorder)

                ColorSwatchRow(
                    label = "TRIM & GLOW ACCENT",
                    swatches = PilotAccentSwatches,
                    selectedHex = accentHex,
                    onSelect = { accentHex = it },
                    testTagPrefix = "creator_accent_swatch"
                )

                // Show owned gear pickers only for slots with more than 1 owned option
                val customizableSlots = remember(ownedGearBySlot) {
                    CharacterItemSlot.entries.filter { (ownedGearBySlot[it]?.size ?: 0) > 1 }
                }
                if (customizableSlots.isNotEmpty()) {
                    HorizontalDivider(color = CosmicBorder)
                    Text(
                        text = "UNLOCKED GEAR",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp,
                        color = Color(0xFF72F1FF)
                    )
                    customizableSlots.forEach { slot ->
                        val items = ownedGearBySlot[slot].orEmpty()
                        val activeId = when (slot) {
                            CharacterItemSlot.HEAD -> headId
                            CharacterItemSlot.FACE -> faceId
                            CharacterItemSlot.HAIR -> hairId
                            CharacterItemSlot.OUTFIT -> outfitId
                            CharacterItemSlot.ACCESSORY -> accessoryId
                            CharacterItemSlot.MATERIAL -> materialId
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = slot.name,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = CosmicMuted
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items.forEach { item ->
                                    val selected = item.id == activeId
                                    Box(
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("creator_gear_${item.id}")
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (selected) Color(0xFF33205B) else Color(0x99140A26))
                                            .border(
                                                width = if (selected) 1.6.dp else 1.dp,
                                                color = if (selected) StardustGold else CosmicBorder,
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = ripple(color = StardustGold)
                                            ) {
                                                when (slot) {
                                                    CharacterItemSlot.HEAD -> headId = item.id
                                                    CharacterItemSlot.FACE -> faceId = item.id
                                                    CharacterItemSlot.HAIR -> hairId = item.id
                                                    CharacterItemSlot.OUTFIT -> outfitId = item.id
                                                    CharacterItemSlot.ACCESSORY -> accessoryId = item.id
                                                    CharacterItemSlot.MATERIAL -> materialId = item.id
                                                }
                                            }
                                            .padding(horizontal = 14.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = item.displayName,
                                            fontFamily = SpaceGroteskFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = if (selected) StardustGold else CosmicText
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, null, tint = StardustGold, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Earn Stardust in Story Mode to unlock more visors, outfits, and accessories in the Cosmic Shop.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CosmicMuted
                        )
                    }
                }
            }
        }

        // Confirm Button
        CosmicButton(
            text = if (canConfirm) "CONFIRM PILOT & START TUTORIAL" else "ENTER A CALLSIGN TO CONTINUE",
            icon = Icons.AutoMirrored.Rounded.ArrowForward,
            style = if (canConfirm) CosmicButtonStyle.Primary else CosmicButtonStyle.Secondary,
            onClick = {
                if (trimmedCallsign.isEmpty()) {
                    validationMessage = "Please enter a pilot callsign before starting."
                } else {
                    onConfirmPilot(trimmedCallsign, draftConfig)
                }
            },
            testTag = "creator_confirm_button",
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun ColorSwatchRow(
    label: String,
    swatches: List<Pair<String, String>>,
    selectedHex: String,
    onSelect: (String) -> Unit,
    testTagPrefix: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            letterSpacing = 1.sp,
            color = StardustGold
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            swatches.forEach { (hex, name) ->
                val color = remember(hex) {
                    Color(HexColorUtils.parseColorIntOrNull(hex) ?: 0xFF8F68FF.toInt())
                }
                val isSelected = selectedHex.equals(hex, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .testTag("${testTagPrefix}_${hex.removePrefix("#")}")
                        .semantics { contentDescription = "$name swatch" }
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.22f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = false, color = color)
                        ) { onSelect(hex) },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.35f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected",
                                tint = if (hex.equals("#FFFFFF", true) || hex.equals("#FFE15B", true)) Color.Black else Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
