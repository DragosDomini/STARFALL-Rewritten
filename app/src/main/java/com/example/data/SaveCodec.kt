package com.example.data

import android.util.Base64
import com.example.model.BlockSfxPackOption
import com.example.model.BlockSkinOption
import com.example.model.ClearFxOption
import com.example.model.GameMode
import com.example.model.GameplayMusicTrack
import com.example.model.GhostStyleOption
import com.example.model.HighScoreEntry
import com.example.model.SaveData
import com.example.model.StarfallThemeOption
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Encodes and decodes STARFALL_SAVE_V2 portable save files using the exact
 * Caesar(+7) + Base64 + JSON format from the original web game.js.
 */
object SaveCodec {
    private const val SAVE_PREFIX = "STARFALL_SAVE_V2:"
    private const val SAVE_FORMAT = "STARFALL_SAVE_V2"
    private const val SAVE_SHIFT = 7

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
        starterId: String
    ): List<String> = buildList {
        val arr = data.optJSONArray(key)
        if (arr != null) {
            for (i in 0 until arr.length()) {
                val item = arr.optString(i)
                if (item in validIds && item !in this) {
                    add(item)
                }
            }
        }
        if (starterId !in this) {
            add(0, starterId)
        }
    }

    fun encodeSave(save: SaveData): String {
        val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val payload = JSONObject().apply {
            put("format", SAVE_FORMAT)
            put("exportedAt", isoFormat.format(Date()))
            put("data", saveDataToJson(save))
        }
        val b64 = Base64.encodeToString(
            payload.toString().toByteArray(Charsets.UTF_8),
            Base64.NO_WRAP
        )
        return SAVE_PREFIX + caesarEncode(b64)
    }

    fun decodeSave(rawText: String, current: SaveData): Result<SaveData> = runCatching {
        val text = rawText.trim()
        require(text.startsWith(SAVE_PREFIX)) {
            "This is not a STARFALL save file."
        }
        val encodedBody = text.removePrefix(SAVE_PREFIX)
        val b64 = caesarDecode(encodedBody)
        val jsonText = String(Base64.decode(b64, Base64.DEFAULT), Charsets.UTF_8)
        val payload = JSONObject(jsonText)

        require(payload.optString("format") == SAVE_FORMAT) {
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

        val ownedThemes = buildList {
            val arr = data.optJSONArray("ownedThemes")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val t = arr.optString(i)
                    if (t in StarfallThemeOption.validIds && t !in this) {
                        add(t)
                    }
                }
            }
            if (StarfallThemeOption.Classic.id !in this) {
                add(0, StarfallThemeOption.Classic.id)
            }
        }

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

        val ownedBlockSkins = parseOwnedList(data, "ownedBlockSkins", BlockSkinOption.validIds, BlockSkinOption.Classic.id)
        val ownedMusicTracks = parseOwnedList(data, "ownedMusicTracks", GameplayMusicTrack.validIds, GameplayMusicTrack.Classic.id)
            .filter { it != GameplayMusicTrack.Auto.id }
        val ownedBlockSfxPacks = parseOwnedList(data, "ownedBlockSfxPacks", BlockSfxPackOption.validIds, BlockSfxPackOption.Classic.id)
        val ownedClearFx = parseOwnedList(data, "ownedClearFx", ClearFxOption.validIds, ClearFxOption.Classic.id)
        val ownedGhostStyles = parseOwnedList(data, "ownedGhostStyles", GhostStyleOption.validIds, GhostStyleOption.Classic.id)

        val blockSkin = data.optString("blockSkin", current.blockSkin)
            .takeIf { it in ownedBlockSkins } ?: BlockSkinOption.Classic.id
        val blockSfxPack = data.optString("blockSfxPack", current.blockSfxPack)
            .takeIf { it in ownedBlockSfxPacks } ?: BlockSfxPackOption.Classic.id
        val clearFx = data.optString("clearFx", current.clearFx)
            .takeIf { it in ownedClearFx } ?: ClearFxOption.Classic.id
        val ghostStyle = data.optString("ghostStyle", current.ghostStyle)
            .takeIf { it in ownedGhostStyles } ?: GhostStyleOption.Classic.id
        val musicTrackRaw = data.optString("musicTrack", current.musicTrack)
            .takeIf { it in GameplayMusicTrack.validIds } ?: GameplayMusicTrack.Auto.id
        val musicTrack = if (musicTrackRaw == GameplayMusicTrack.Auto.id || musicTrackRaw in ownedMusicTracks) {
            musicTrackRaw
        } else {
            GameplayMusicTrack.Auto.id
        }

        current.copy(
            highScore = data.optInt("highScore", current.highScore).coerceAtLeast(0),
            totalLines = data.optInt("totalLines", current.totalLines).coerceAtLeast(0),
            bestCombo = data.optInt("bestCombo", current.bestCombo).coerceAtLeast(0),
            stardust = data.optInt("stardust", current.stardust).coerceAtLeast(0),
            quantumDust = data.optInt("quantumDust", current.quantumDust).coerceAtLeast(0),
            gameMode = data.optString("gameMode", current.gameMode).takeIf { it in GameMode.validIds } ?: GameMode.CASUAL.id,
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
            ownedMusicTracks = ownedMusicTracks,
            blockSfxPack = blockSfxPack,
            ownedBlockSfxPacks = ownedBlockSfxPacks,
            clearFx = clearFx,
            ownedClearFx = ownedClearFx,
            ghostStyle = ghostStyle,
            ownedGhostStyles = ownedGhostStyles,
            hasCustomBlockImage = data.optBoolean("hasCustomBlockImage", current.hasCustomBlockImage),
            highscores = highscores,
            achievements = achievements
        )
    }

    fun saveDataToJson(save: SaveData): JSONObject = JSONObject().apply {
        put("highScore", save.highScore)
        put("totalLines", save.totalLines)
        put("bestCombo", save.bestCombo)
        put("stardust", save.stardust)
        put("quantumDust", save.quantumDust)
        put("gameMode", save.gameMode)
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
        put("ownedMusicTracks", JSONArray(save.ownedMusicTracks))
        put("blockSfxPack", save.blockSfxPack)
        put("ownedBlockSfxPacks", JSONArray(save.ownedBlockSfxPacks))
        put("clearFx", save.clearFx)
        put("ownedClearFx", JSONArray(save.ownedClearFx))
        put("ghostStyle", save.ghostStyle)
        put("ownedGhostStyles", JSONArray(save.ownedGhostStyles))
        put("hasCustomBlockImage", save.hasCustomBlockImage)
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

    fun parseLocalJson(jsonString: String): SaveData {
        if (jsonString.isBlank()) return SaveData()
        return runCatching {
            val data = JSONObject(jsonString)
            val owned = buildList {
                val arr = data.optJSONArray("ownedThemes")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val t = arr.optString(i)
                        if (t in StarfallThemeOption.validIds && t !in this) add(t)
                    }
                }
                if (StarfallThemeOption.Classic.id !in this) add(0, StarfallThemeOption.Classic.id)
            }
            val scores = buildList {
                val arr = data.optJSONArray("highscores")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        add(HighScoreEntry(obj.optString("name", "PLAYER"), obj.optInt("score", 0)))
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
            val ownedBlockSkins = parseOwnedList(data, "ownedBlockSkins", BlockSkinOption.validIds, BlockSkinOption.Classic.id)
            val ownedMusicTracks = parseOwnedList(data, "ownedMusicTracks", GameplayMusicTrack.validIds, GameplayMusicTrack.Classic.id)
                .filter { it != GameplayMusicTrack.Auto.id }
            val ownedBlockSfxPacks = parseOwnedList(data, "ownedBlockSfxPacks", BlockSfxPackOption.validIds, BlockSfxPackOption.Classic.id)
            val ownedClearFx = parseOwnedList(data, "ownedClearFx", ClearFxOption.validIds, ClearFxOption.Classic.id)
            val ownedGhostStyles = parseOwnedList(data, "ownedGhostStyles", GhostStyleOption.validIds, GhostStyleOption.Classic.id)

            val theme = data.optString("theme", StarfallThemeOption.Classic.id)
                .takeIf { it in StarfallThemeOption.validIds } ?: StarfallThemeOption.Classic.id
            val rawTrack = data.optString("musicTrack", GameplayMusicTrack.Auto.id)
                .takeIf { it in GameplayMusicTrack.validIds } ?: GameplayMusicTrack.Auto.id
            val musicTrack = if (rawTrack == GameplayMusicTrack.Auto.id || rawTrack in ownedMusicTracks) {
                rawTrack
            } else {
                GameplayMusicTrack.Auto.id
            }

            SaveData(
                highScore = data.optInt("highScore", 0),
                totalLines = data.optInt("totalLines", 0),
                bestCombo = data.optInt("bestCombo", 0),
                stardust = data.optInt("stardust", 0).coerceAtLeast(0),
                quantumDust = data.optInt("quantumDust", 0).coerceAtLeast(0),
                gameMode = data.optString("gameMode", GameMode.CASUAL.id).takeIf { it in GameMode.validIds } ?: GameMode.CASUAL.id,
                evilShopClicks = data.optInt("evilShopClicks", 0).coerceAtLeast(0),
                evilShopUnlocked = data.optBoolean("evilShopUnlocked", false),
                theme = theme,
                ownedThemes = owned,
                music = data.optBoolean("music", true),
                sfx = data.optBoolean("sfx", true),
                muted = data.optBoolean("muted", false),
                musicVolume = data.optInt("musicVolume", 45).coerceIn(0, 100),
                sfxVolume = data.optInt("sfxVolume", 32).coerceIn(0, 100),
                musicTrack = musicTrack,
                threeD = data.optBoolean("threeD", true),
                photoSensitivity = data.optBoolean("photoSensitivity", false),
                shopkeeperClicks = data.optInt("shopkeeperClicks", 0).coerceAtLeast(0),
                blockSkin = data.optString("blockSkin", BlockSkinOption.Classic.id)
                    .takeIf { it in ownedBlockSkins } ?: BlockSkinOption.Classic.id,
                ownedBlockSkins = ownedBlockSkins,
                ownedMusicTracks = ownedMusicTracks,
                blockSfxPack = data.optString("blockSfxPack", BlockSfxPackOption.Classic.id)
                    .takeIf { it in ownedBlockSfxPacks } ?: BlockSfxPackOption.Classic.id,
                ownedBlockSfxPacks = ownedBlockSfxPacks,
                clearFx = data.optString("clearFx", ClearFxOption.Classic.id)
                    .takeIf { it in ownedClearFx } ?: ClearFxOption.Classic.id,
                ownedClearFx = ownedClearFx,
                ghostStyle = data.optString("ghostStyle", GhostStyleOption.Classic.id)
                    .takeIf { it in ownedGhostStyles } ?: GhostStyleOption.Classic.id,
                ownedGhostStyles = ownedGhostStyles,
                hasCustomBlockImage = data.optBoolean("hasCustomBlockImage", false),
                highscores = scores,
                achievements = achievements
            )
        }.getOrDefault(SaveData())
    }
}
