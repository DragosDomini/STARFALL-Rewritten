package com.example.data

import android.util.Base64
import com.example.model.GameplayMusicTrack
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
        require(data.has("demonModeUnlocked") && data.opt("demonModeUnlocked") is Boolean) {
            "Invalid Demon Mode data."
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
                    put(k, obj.optBoolean(k, false))
                }
            }
        }

        current.copy(
            highScore = data.optInt("highScore", current.highScore).coerceAtLeast(0),
            totalLines = data.optInt("totalLines", current.totalLines).coerceAtLeast(0),
            bestCombo = data.optInt("bestCombo", current.bestCombo).coerceAtLeast(0),
            stardust = data.optInt("stardust", current.stardust).coerceAtLeast(0),
            theme = theme,
            ownedThemes = ownedThemes,
            music = data.optBoolean("music", current.music),
            sfx = data.optBoolean("sfx", current.sfx),
            muted = data.optBoolean("muted", current.muted),
            musicVolume = data.optInt("musicVolume", current.musicVolume).coerceIn(0, 100),
            sfxVolume = data.optInt("sfxVolume", current.sfxVolume).coerceIn(0, 100),
            musicTrack = data.optString("musicTrack", current.musicTrack)
                .takeIf { it in GameplayMusicTrack.validIds } ?: GameplayMusicTrack.Auto.id,
            threeD = data.optBoolean("threeD", current.threeD),
            photoSensitivity = data.optBoolean("photoSensitivity", current.photoSensitivity),
            shopkeeperClicks = data.optInt("shopkeeperClicks", current.shopkeeperClicks).coerceAtLeast(0),
            demonModeUnlocked = data.optBoolean("demonModeUnlocked", current.demonModeUnlocked),
            demonMode = data.optBoolean("demonMode", current.demonMode),
            highscores = highscores,
            achievements = achievements
        )
    }

    fun saveDataToJson(save: SaveData): JSONObject = JSONObject().apply {
        put("highScore", save.highScore)
        put("totalLines", save.totalLines)
        put("bestCombo", save.bestCombo)
        put("stardust", save.stardust)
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
        put("demonModeUnlocked", save.demonModeUnlocked)
        put("demonMode", save.demonMode)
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
                        put(k, obj.optBoolean(k, false))
                    }
                }
            }
            val theme = data.optString("theme", StarfallThemeOption.Classic.id)
                .takeIf { it in StarfallThemeOption.validIds } ?: StarfallThemeOption.Classic.id
            SaveData(
                highScore = data.optInt("highScore", 0),
                totalLines = data.optInt("totalLines", 0),
                bestCombo = data.optInt("bestCombo", 0),
                stardust = data.optInt("stardust", 0),
                theme = theme,
                ownedThemes = owned,
                music = data.optBoolean("music", true),
                sfx = data.optBoolean("sfx", true),
                muted = data.optBoolean("muted", false),
                musicVolume = data.optInt("musicVolume", 45).coerceIn(0, 100),
                sfxVolume = data.optInt("sfxVolume", 32).coerceIn(0, 100),
                musicTrack = data.optString("musicTrack", GameplayMusicTrack.Auto.id)
                    .takeIf { it in GameplayMusicTrack.validIds } ?: GameplayMusicTrack.Auto.id,
                threeD = data.optBoolean("threeD", true),
                photoSensitivity = data.optBoolean("photoSensitivity", false),
                shopkeeperClicks = data.optInt("shopkeeperClicks", 0).coerceAtLeast(0),
                demonModeUnlocked = data.optBoolean("demonModeUnlocked", false),
                demonMode = data.optBoolean("demonMode", false),
                highscores = scores,
                achievements = achievements
            )
        }.getOrDefault(SaveData())
    }
}
