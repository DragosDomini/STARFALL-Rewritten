package com.example.data

import android.util.Base64
import com.example.model.BlockCreationOverride
import com.example.model.BlockCreationSlot
import com.example.model.BlockSfxPackOption
import com.example.model.BlockSkinOption
import com.example.model.BlockTextureOption
import com.example.model.BossId
import com.example.model.CURRENT_SAVE_VERSION
import com.example.model.ClearFxOption
import com.example.model.GameMode
import com.example.model.GameplayMusicTrack
import com.example.model.GhostStyleOption
import com.example.model.HexColorUtils
import com.example.model.HighScoreEntry
import com.example.model.LoadoutSnapshot
import com.example.model.ParticleStyleOption
import com.example.model.PlayCategory
import com.example.model.PlayerModelConfig
import com.example.model.STARFALL_CHARACTER_ITEMS
import com.example.model.STARFALL_COLLECTIONS
import com.example.model.SaveData
import com.example.model.StarfallThemeOption
import com.example.model.UiBorderOption
import com.example.model.UiButtonOption
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Versioned portable save codec supporting STARFALL_SAVE_V3 and backward-compatible STARFALL_SAVE_V2 imports
 * as well as local DataStore migration and Google Play Games compact JSON snapshots.
 */
object SaveCodec {
    private const val SAVE_PREFIX_V2 = "STARFALL_SAVE_V2:"
    private const val SAVE_FORMAT_V2 = "STARFALL_SAVE_V2"
    private const val SAVE_PREFIX_V3 = "STARFALL_SAVE_V3:"
    private const val SAVE_FORMAT_V3 = "STARFALL_SAVE_V3"
    private const val SAVE_SHIFT = 7

    private val validCharIds: Set<String> = STARFALL_CHARACTER_ITEMS.map { it.id }.toSet()
    private val starterCharIds: List<String> = STARFALL_CHARACTER_ITEMS.filter { it.isStarter }.map { it.id }
    private val validBossIds: Set<String> = BossId.entries.map { it.id }.toSet()
    private val validCollectionIds: Set<String> = STARFALL_COLLECTIONS.map { it.id }.toSet()

    private fun caesarEncode(text: String, shift: Int = SAVE_SHIFT): String {
        val normalizedShift = ((shift % 26) + 26) % 26
        val sb = StringBuilder(text.length)
        for (ch in text) {
            when (ch) {
                in 'A'..'Z' -> sb.append((((ch - 'A') + normalizedShift) % 26 + 'A'.code).toChar())
                in 'a'..'z' -> sb.append((((ch - 'a') + normalizedShift) % 26 + 'a'.code).toChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun caesarDecode(text: String, shift: Int = SAVE_SHIFT): String =
        caesarEncode(text, 26 - (shift % 26))

    private fun parseOwnedList(
        data: JSONObject,
        key: String,
        validIds: Set<String>,
        starterIds: List<String>
    ): List<String> = buildList {
        val arr = data.optJSONArray(key)
        if (arr != null) {
            for (i in 0 until arr.length()) {
                val item = arr.optString(i)
                if (item in validIds && item !in this) add(item)
            }
        }
        for (starter in starterIds) {
            if (starter !in this) add(0, starter)
        }
    }

    private fun parseStringList(data: JSONObject, key: String, maxItems: Int = 10, validIds: Set<String>? = null): List<String> = buildList {
        val arr = data.optJSONArray(key) ?: return@buildList
        for (i in 0 until arr.length()) {
            val s = arr.optString(i)
            if (s.isNotBlank() && (validIds == null || s in validIds) && s !in this) {
                add(s)
                if (size >= maxItems) break
            }
        }
    }

    fun encodeSave(save: SaveData): String {
        val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val payload = JSONObject().apply {
            put("format", SAVE_FORMAT_V3)
            put("saveVersion", CURRENT_SAVE_VERSION)
            put("exportedAt", isoFormat.format(Date()))
            put("data", saveDataToJson(save))
        }
        val b64 = Base64.encodeToString(
            payload.toString().toByteArray(Charsets.UTF_8),
            Base64.NO_WRAP
        )
        return SAVE_PREFIX_V3 + caesarEncode(b64)
    }

    fun decodeSave(rawText: String, current: SaveData): Result<SaveData> = runCatching {
        val text = rawText.trim()
        val encodedBody = when {
            text.startsWith(SAVE_PREFIX_V3) -> text.removePrefix(SAVE_PREFIX_V3)
            text.startsWith(SAVE_PREFIX_V2) -> text.removePrefix(SAVE_PREFIX_V2)
            else -> throw IllegalArgumentException("This is not a STARFALL save file.")
        }
        val b64 = caesarDecode(encodedBody)
        val jsonText = String(Base64.decode(b64, Base64.DEFAULT), Charsets.UTF_8)
        val payload = JSONObject(jsonText)

        val fmt = payload.optString("format")
        require(fmt == SAVE_FORMAT_V3 || fmt == SAVE_FORMAT_V2) {
            "Unsupported save version."
        }
        val data = payload.optJSONObject("data")
            ?: throw IllegalArgumentException("Invalid save data.")

        require(data.has("stardust") && data.opt("stardust") is Number) {
            "Invalid progression data."
        }
        require(data.has("highScore") && data.opt("highScore") is Number) {
            "Invalid progression data."
        }
        val theme = data.optString("theme")
        require(theme in StarfallThemeOption.validIds) {
            "Unknown theme."
        }

        migrateJsonToSaveData(data, current)
    }

    fun encodeCloudSnapshotBytes(save: SaveData): ByteArray =
        saveDataToJson(save).toString().toByteArray(Charsets.UTF_8)

    fun decodeCloudSnapshotBytes(bytes: ByteArray, current: SaveData): Result<SaveData> = runCatching {
        val jsonText = String(bytes, Charsets.UTF_8)
        val data = JSONObject(jsonText)
        migrateJsonToSaveData(data, current)
    }

    fun parseLocalJson(jsonString: String): SaveData {
        if (jsonString.isBlank()) return SaveData()
        return runCatching {
            val data = JSONObject(jsonString)
            migrateJsonToSaveData(data, SaveData())
        }.getOrDefault(SaveData())
    }

    fun migrateJsonToSaveData(data: JSONObject, current: SaveData): SaveData {
        val ownedThemes = parseOwnedList(data, "ownedThemes", StarfallThemeOption.validIds, listOf(StarfallThemeOption.Classic.id))
        val ownedBlockSkins = parseOwnedList(data, "ownedBlockSkins", BlockSkinOption.validIds, listOf(BlockSkinOption.Classic.id))
        val ownedBlockTextures = parseOwnedList(data, "ownedBlockTextures", BlockTextureOption.validIds, listOf(BlockTextureOption.None.id))
        val ownedParticleStyles = parseOwnedList(data, "ownedParticleStyles", ParticleStyleOption.validIds, listOf(ParticleStyleOption.Classic.id))
        val ownedBorderStyles = parseOwnedList(data, "ownedBorderStyles", UiBorderOption.validIds, listOf(UiBorderOption.Classic.id))
        val ownedButtonStyles = parseOwnedList(data, "ownedButtonStyles", UiButtonOption.validIds, listOf(UiButtonOption.Classic.id))
        val ownedMusicTracks = parseOwnedList(data, "ownedMusicTracks", GameplayMusicTrack.validIds, listOf(GameplayMusicTrack.Classic.id))
            .filter { it != GameplayMusicTrack.Auto.id }
        val ownedBlockSfxPacks = parseOwnedList(data, "ownedBlockSfxPacks", BlockSfxPackOption.validIds, listOf(BlockSfxPackOption.Classic.id))
        val ownedClearFx = parseOwnedList(data, "ownedClearFx", ClearFxOption.validIds, listOf(ClearFxOption.Classic.id))
        val ownedGhostStyles = parseOwnedList(data, "ownedGhostStyles", GhostStyleOption.validIds, listOf(GhostStyleOption.Classic.id))
        val ownedCharacterItems = parseOwnedList(data, "ownedCharacterItems", validCharIds, starterCharIds)

        val highscores = buildList {
            val arr = data.optJSONArray("highscores")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    val name = item.optString("name", "PLAYER")
                        .uppercase(Locale.US)
                        .replace(Regex("[^A-Z0-9 ]"), "")
                        .trim()
                        .take(8)
                        .ifEmpty { "PLAYER" }
                    val score = item.optInt("score", 0).coerceAtLeast(0)
                    add(HighScoreEntry(name, score))
                }
            }
        }.sortedByDescending { it.score }.take(10)

        val achievements = buildMap {
            val obj = data.optJSONObject("achievements")
            if (obj != null) {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    if (k != "demon") {
                        put(k, obj.optBoolean(k, false))
                    }
                }
            }
        }

        val rawHasCustomBlock = data.optBoolean("hasCustomBlockImage", current.hasCustomBlockImage)
        val parsedOverrides = buildMap {
            val obj = data.optJSONObject("creationOverrides")
            if (obj != null) {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val o = obj.optJSONObject(key) ?: continue
                    val slot = BlockCreationSlot.fromId(o.optString("slot")) ?: continue
                    val itemId = o.optString("itemId").takeIf { it.isNotBlank() } ?: continue
                    val colorHex = o.optString("customColorHex", "").takeIf { HexColorUtils.isValidHex(it) }
                    put(
                        key,
                        BlockCreationOverride(
                            key = key,
                            slot = slot,
                            itemId = itemId,
                            customColorHex = colorHex,
                            useCustomImage = o.optBoolean("useCustomImage", false),
                            imageScale = o.optDouble("imageScale", 1.0).toFloat().coerceIn(0.5f, 2.0f)
                        )
                    )
                }
            }
            val bocKey = BlockCreationOverride.buildKey(BlockCreationSlot.BLOCK_SKIN, BlockSkinOption.BlockOfCreation.id)
            if (rawHasCustomBlock && !containsKey(bocKey)) {
                put(
                    bocKey,
                    BlockCreationOverride(
                        key = bocKey,
                        slot = BlockCreationSlot.BLOCK_SKIN,
                        itemId = BlockSkinOption.BlockOfCreation.id,
                        useCustomImage = true
                    )
                )
            }
        }

        val playerObj = data.optJSONObject("playerModel")
        val playerModel = if (playerObj != null) {
            PlayerModelConfig(
                headId = playerObj.optString("headId", "head_pilot").takeIf { it in ownedCharacterItems } ?: "head_pilot",
                faceId = playerObj.optString("faceId", "face_determined").takeIf { it in ownedCharacterItems } ?: "face_determined",
                hairId = playerObj.optString("hairId", "hair_classic").takeIf { it in ownedCharacterItems } ?: "hair_classic",
                outfitId = playerObj.optString("outfitId", "outfit_cadet").takeIf { it in ownedCharacterItems } ?: "outfit_cadet",
                accessoryId = playerObj.optString("accessoryId", "acc_none").takeIf { it in ownedCharacterItems } ?: "acc_none",
                materialId = playerObj.optString("materialId", "mat_matte").takeIf { it in ownedCharacterItems } ?: "mat_matte",
                primaryColorHex = HexColorUtils.normalizeHex(playerObj.optString("primaryColorHex", "#8F68FF"), "#8F68FF"),
                accentColorHex = HexColorUtils.normalizeHex(playerObj.optString("accentColorHex", "#FFE15B"), "#FFE15B")
            )
        } else {
            current.playerModel
        }

        val snapObj = data.optJSONObject("preCollectionSnapshot")
        val snapshot = snapObj?.let { s ->
            val snapMusicRaw = s.optString("musicTrack", GameplayMusicTrack.Auto.id)
                .takeIf { it in GameplayMusicTrack.validIds } ?: GameplayMusicTrack.Auto.id
            val snapMusic = if (snapMusicRaw == GameplayMusicTrack.Auto.id || snapMusicRaw in ownedMusicTracks) {
                snapMusicRaw
            } else {
                GameplayMusicTrack.Auto.id
            }
            LoadoutSnapshot(
                theme = s.optString("theme", StarfallThemeOption.Classic.id).takeIf { it in ownedThemes } ?: StarfallThemeOption.Classic.id,
                blockSkin = s.optString("blockSkin", BlockSkinOption.Classic.id).takeIf { it in ownedBlockSkins } ?: BlockSkinOption.Classic.id,
                blockTexture = s.optString("blockTexture", BlockTextureOption.None.id).takeIf { it in ownedBlockTextures } ?: BlockTextureOption.None.id,
                particleStyle = s.optString("particleStyle", ParticleStyleOption.Classic.id).takeIf { it in ownedParticleStyles } ?: ParticleStyleOption.Classic.id,
                borderStyle = s.optString("borderStyle", UiBorderOption.Classic.id).takeIf { it in ownedBorderStyles } ?: UiBorderOption.Classic.id,
                buttonStyle = s.optString("buttonStyle", UiButtonOption.Classic.id).takeIf { it in ownedButtonStyles } ?: UiButtonOption.Classic.id,
                clearFx = s.optString("clearFx", ClearFxOption.Classic.id).takeIf { it in ownedClearFx } ?: ClearFxOption.Classic.id,
                ghostStyle = s.optString("ghostStyle", GhostStyleOption.Classic.id).takeIf { it in ownedGhostStyles } ?: GhostStyleOption.Classic.id,
                musicTrack = snapMusic,
                blockSfxPack = s.optString("blockSfxPack", BlockSfxPackOption.Classic.id).takeIf { it in ownedBlockSfxPacks } ?: BlockSfxPackOption.Classic.id,
                playerOutfitId = s.optString("playerOutfitId", "outfit_cadet").takeIf { it in ownedCharacterItems } ?: "outfit_cadet",
                playerFaceId = s.optString("playerFaceId", "face_determined").takeIf { it in ownedCharacterItems } ?: "face_determined"
            )
        }

        val theme = data.optString("theme", current.theme).takeIf { it in ownedThemes } ?: StarfallThemeOption.Classic.id
        val blockSkin = data.optString("blockSkin", current.blockSkin).takeIf { it in ownedBlockSkins } ?: BlockSkinOption.Classic.id
        val blockTexture = data.optString("blockTexture", BlockTextureOption.None.id).takeIf { it in ownedBlockTextures } ?: BlockTextureOption.None.id
        val particleStyle = data.optString("particleStyle", ParticleStyleOption.Classic.id).takeIf { it in ownedParticleStyles } ?: ParticleStyleOption.Classic.id
        val borderStyle = data.optString("borderStyle", UiBorderOption.Classic.id).takeIf { it in ownedBorderStyles } ?: UiBorderOption.Classic.id
        val buttonStyle = data.optString("buttonStyle", UiButtonOption.Classic.id).takeIf { it in ownedButtonStyles } ?: UiButtonOption.Classic.id
        val blockSfxPack = data.optString("blockSfxPack", current.blockSfxPack).takeIf { it in ownedBlockSfxPacks } ?: BlockSfxPackOption.Classic.id
        val clearFx = data.optString("clearFx", current.clearFx).takeIf { it in ownedClearFx } ?: ClearFxOption.Classic.id
        val ghostStyle = data.optString("ghostStyle", current.ghostStyle).takeIf { it in ownedGhostStyles } ?: GhostStyleOption.Classic.id
        val musicTrackRaw = data.optString("musicTrack", current.musicTrack).takeIf { it in GameplayMusicTrack.validIds } ?: GameplayMusicTrack.Auto.id
        val musicTrack = if (musicTrackRaw == GameplayMusicTrack.Auto.id || musicTrackRaw in ownedMusicTracks) musicTrackRaw else GameplayMusicTrack.Auto.id

        val convergenceDefeated = data.optBoolean("convergenceDefeated", current.convergenceDefeated)

        return current.copy(
            saveVersion = CURRENT_SAVE_VERSION,
            highScore = data.optInt("highScore", current.highScore).coerceAtLeast(0),
            totalLines = data.optInt("totalLines", current.totalLines).coerceAtLeast(0),
            bestCombo = data.optInt("bestCombo", current.bestCombo).coerceAtLeast(0),
            stardust = data.optInt("stardust", current.stardust).coerceAtLeast(0),
            quantumDust = data.optInt("quantumDust", current.quantumDust).coerceAtLeast(0),
            gameMode = data.optString("gameMode", current.gameMode).takeIf { it in GameMode.validIds } ?: GameMode.CASUAL.id,
            playCategory = data.optString("playCategory", PlayCategory.FREE_PLAY.id).let { PlayCategory.fromId(it).id },
            evilShopClicks = data.optInt("evilShopClicks", current.evilShopClicks).coerceAtLeast(0),
            evilShopUnlocked = data.optBoolean("evilShopUnlocked", current.evilShopUnlocked),
            theme = theme,
            ownedThemes = ownedThemes,
            music = data.optBoolean("music", current.music),
            sfx = data.optBoolean("sfx", current.sfx),
            muted = data.optBoolean("muted", current.muted),
            musicVolume = data.optInt("musicVolume", current.musicVolume).coerceIn(0, 100),
            sfxVolume = data.optInt("sfxVolume", current.sfxVolume).coerceIn(0, 100),
            musicTrack = musicTrack,
            threeD = data.optBoolean("threeD", current.threeD),
            photoSensitivity = data.optBoolean("photoSensitivity", current.photoSensitivity),
            shopkeeperClicks = data.optInt("shopkeeperClicks", current.shopkeeperClicks).coerceAtLeast(0),
            blockSkin = blockSkin,
            ownedBlockSkins = ownedBlockSkins,
            blockTexture = blockTexture,
            ownedBlockTextures = ownedBlockTextures,
            particleStyle = particleStyle,
            ownedParticleStyles = ownedParticleStyles,
            borderStyle = borderStyle,
            ownedBorderStyles = ownedBorderStyles,
            buttonStyle = buttonStyle,
            ownedButtonStyles = ownedButtonStyles,
            ownedMusicTracks = ownedMusicTracks,
            blockSfxPack = blockSfxPack,
            ownedBlockSfxPacks = ownedBlockSfxPacks,
            clearFx = clearFx,
            ownedClearFx = ownedClearFx,
            ghostStyle = ghostStyle,
            ownedGhostStyles = ownedGhostStyles,
            ownedCharacterItems = ownedCharacterItems,
            playerModel = playerModel,
            hasCustomBlockImage = rawHasCustomBlock || parsedOverrides.values.any { it.useCustomImage },
            creationOverrides = parsedOverrides,
            activeCollectionId = data.optString("activeCollectionId", "").takeIf { it in validCollectionIds },
            preCollectionSnapshot = snapshot,
            storyCurrentLevel = data.optInt("storyCurrentLevel", 1).coerceIn(1, 15),
            storyHighestLevelCleared = data.optInt("storyHighestLevelCleared", 0).coerceIn(0, 15),
            pilotCallsign = data.optString("pilotCallsign", "").trim().take(16),
            storyCharacterCreated = data.optBoolean("storyCharacterCreated", false),
            storyTutorialCompleted = data.optBoolean("storyTutorialCompleted", false),
            defeatedBossIds = parseStringList(data, "defeatedBossIds", maxItems = 10, validIds = validBossIds),
            convergenceDefeated = convergenceDefeated,
            bossRushUnlocked = data.optBoolean("bossRushUnlocked", convergenceDefeated) || convergenceDefeated,
            bossRushBestTimeMs = data.optLong("bossRushBestTimeMs", 0L).coerceAtLeast(0L),
            bossRushBestRank = data.optString("bossRushBestRank", ""),
            bossRushClears = data.optInt("bossRushClears", 0).coerceAtLeast(0),
            brothersReconciled = data.optBoolean("brothersReconciled", false),
            reconciliationCutsceneSeen = data.optBoolean("reconciliationCutsceneSeen", false),
            combinedShopIntroSeen = data.optBoolean("combinedShopIntroSeen", false),
            cosmicDialogueHistory = parseStringList(data, "cosmicDialogueHistory", maxItems = 10),
            evilDialogueHistory = parseStringList(data, "evilDialogueHistory", maxItems = 10),
            combinedDialogueHistory = parseStringList(data, "combinedDialogueHistory", maxItems = 10),
            lastCloudSyncMs = data.optLong("lastCloudSyncMs", 0L).coerceAtLeast(0L),
            pendingCloudUpload = data.optBoolean("pendingCloudUpload", false),
            cloudAutoSync = data.optBoolean("cloudAutoSync", true),
            lastModifiedMs = data.optLong("lastModifiedMs", 0L).coerceAtLeast(0L),
            highscores = highscores,
            achievements = achievements
        )
    }

    fun saveDataToJson(save: SaveData): JSONObject = JSONObject().apply {
        put("saveVersion", CURRENT_SAVE_VERSION)
        put("highScore", save.highScore)
        put("totalLines", save.totalLines)
        put("bestCombo", save.bestCombo)
        put("stardust", save.stardust)
        put("quantumDust", save.quantumDust)
        put("gameMode", save.gameMode)
        put("playCategory", save.playCategory)
        put("evilShopClicks", save.evilShopClicks)
        put("evilShopUnlocked", save.evilShopUnlocked)
        put("theme", save.theme)
        put("ownedThemes", JSONArray(save.ownedThemes))
        put("music", save.music)
        put("sfx", save.sfx)
        put("muted", save.muted)
        put("musicVolume", save.musicVolume)
        put("sfxVolume", save.sfxVolume)
        put("musicTrack", save.musicTrack)
        put("threeD", save.threeD)
        put("photoSensitivity", save.photoSensitivity)
        put("shopkeeperClicks", save.shopkeeperClicks)
        put("blockSkin", save.blockSkin)
        put("ownedBlockSkins", JSONArray(save.ownedBlockSkins))
        put("blockTexture", save.blockTexture)
        put("ownedBlockTextures", JSONArray(save.ownedBlockTextures))
        put("particleStyle", save.particleStyle)
        put("ownedParticleStyles", JSONArray(save.ownedParticleStyles))
        put("borderStyle", save.borderStyle)
        put("ownedBorderStyles", JSONArray(save.ownedBorderStyles))
        put("buttonStyle", save.buttonStyle)
        put("ownedButtonStyles", JSONArray(save.ownedButtonStyles))
        put("ownedMusicTracks", JSONArray(save.ownedMusicTracks))
        put("blockSfxPack", save.blockSfxPack)
        put("ownedBlockSfxPacks", JSONArray(save.ownedBlockSfxPacks))
        put("clearFx", save.clearFx)
        put("ownedClearFx", JSONArray(save.ownedClearFx))
        put("ghostStyle", save.ghostStyle)
        put("ownedGhostStyles", JSONArray(save.ownedGhostStyles))
        put("ownedCharacterItems", JSONArray(save.ownedCharacterItems))
        put("playerModel", JSONObject().apply {
            put("headId", save.playerModel.headId)
            put("faceId", save.playerModel.faceId)
            put("hairId", save.playerModel.hairId)
            put("outfitId", save.playerModel.outfitId)
            put("accessoryId", save.playerModel.accessoryId)
            put("materialId", save.playerModel.materialId)
            put("primaryColorHex", save.playerModel.primaryColorHex)
            put("accentColorHex", save.playerModel.accentColorHex)
        })
        put("hasCustomBlockImage", save.hasCustomBlockImage)
        put("creationOverrides", JSONObject().apply {
            save.creationOverrides.forEach { (k, v) ->
                put(k, JSONObject().apply {
                    put("slot", v.slot.id)
                    put("itemId", v.itemId)
                    if (v.customColorHex != null) put("customColorHex", v.customColorHex)
                    put("useCustomImage", v.useCustomImage)
                    put("imageScale", v.imageScale.toDouble())
                })
            }
        })
        if (save.activeCollectionId != null) put("activeCollectionId", save.activeCollectionId)
        save.preCollectionSnapshot?.let { s ->
            put("preCollectionSnapshot", JSONObject().apply {
                put("theme", s.theme)
                put("blockSkin", s.blockSkin)
                put("blockTexture", s.blockTexture)
                put("particleStyle", s.particleStyle)
                put("borderStyle", s.borderStyle)
                put("buttonStyle", s.buttonStyle)
                put("clearFx", s.clearFx)
                put("ghostStyle", s.ghostStyle)
                put("musicTrack", s.musicTrack)
                put("blockSfxPack", s.blockSfxPack)
                put("playerOutfitId", s.playerOutfitId)
                put("playerFaceId", s.playerFaceId)
            })
        }
        put("storyCurrentLevel", save.storyCurrentLevel)
        put("storyHighestLevelCleared", save.storyHighestLevelCleared)
        put("pilotCallsign", save.pilotCallsign.trim().take(16))
        put("storyCharacterCreated", save.storyCharacterCreated)
        put("storyTutorialCompleted", save.storyTutorialCompleted)
        put("defeatedBossIds", JSONArray(save.defeatedBossIds))
        put("convergenceDefeated", save.convergenceDefeated)
        put("bossRushUnlocked", save.bossRushUnlocked)
        put("bossRushBestTimeMs", save.bossRushBestTimeMs)
        put("bossRushBestRank", save.bossRushBestRank)
        put("bossRushClears", save.bossRushClears)
        put("brothersReconciled", save.brothersReconciled)
        put("reconciliationCutsceneSeen", save.reconciliationCutsceneSeen)
        put("combinedShopIntroSeen", save.combinedShopIntroSeen)
        put("cosmicDialogueHistory", JSONArray(save.cosmicDialogueHistory.takeLast(10)))
        put("evilDialogueHistory", JSONArray(save.evilDialogueHistory.takeLast(10)))
        put("combinedDialogueHistory", JSONArray(save.combinedDialogueHistory.takeLast(10)))
        put("lastCloudSyncMs", save.lastCloudSyncMs)
        put("pendingCloudUpload", save.pendingCloudUpload)
        put("cloudAutoSync", save.cloudAutoSync)
        put("lastModifiedMs", save.lastModifiedMs)
        put("highscores", JSONArray().apply {
            save.highscores.forEach { entry ->
                put(JSONObject().apply {
                    put("name", entry.name)
                    put("score", entry.score)
                })
            }
        })
        put("achievements", JSONObject().apply {
            save.achievements.forEach { (k, v) -> put(k, v) }
        })
    }
}
