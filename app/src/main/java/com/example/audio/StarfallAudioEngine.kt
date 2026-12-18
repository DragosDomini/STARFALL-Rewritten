package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.SoundPool
import com.example.R
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.concurrent.thread

enum class SfxType(val resId: Int) {
    MOVE(R.raw.sfx_move),
    ROTATE(R.raw.sfx_rotate),
    DROP(R.raw.sfx_drop),
    LINE_CLEAR(R.raw.sfx_line_clear),
    MENU(R.raw.sfx_menu),
    PAUSE(R.raw.sfx_pause),
    GAME_OVER(R.raw.sfx_game_over),
    DIALOGUE(R.raw.sfx_dialogue),
    DEMON_LAUGH(R.raw.sfx_demon_laugh),
    VOICE_WELCOME(R.raw.sfx_voice_welcome),
    VOICE_TAKE_YOUR_TIME(R.raw.sfx_voice_take_your_time),
    VOICE_SEE_ANYTHING(R.raw.sfx_voice_see_anything),
    VOICE_PLEASURE(R.raw.sfx_voice_pleasure),
    VOICE_ALREADY_YOURS(R.raw.sfx_voice_already_yours),
    VOICE_AGAIN(R.raw.sfx_voice_again),
    VOICE_STILL_HERE(R.raw.sfx_voice_still_here),
    VOICE_ACTUALLY_BUY(R.raw.sfx_voice_actually_buy),
    VOICE_MMMM_RICHER(R.raw.sfx_voice_mmmm_richer),
    VOICE_LITTLE_SHORT(R.raw.sfx_voice_little_short),
    VOICE_NOT_ENOUGH(R.raw.sfx_voice_not_enough_stardust),
    VOICE_YOU_DID_THIS(R.raw.sfx_voice_you_did_this),
    VOICE_LETS_SEE(R.raw.sfx_voice_lets_see)
}

class StarfallAudioEngine(private val context: Context) {
    private val soundPool: SoundPool
    private val soundIds = mutableMapOf<SfxType, Int>()
    private var musicPlayer: MediaPlayer? = null
    private var gameEndPlayer: MediaPlayer? = null

    private var reversedPauseSamples: ShortArray? = null
    private var reversedPauseSampleRate: Int = 44100
    private var reversedPauseChannels: Int = 1

    private var activeVoiceTrack: AudioTrack? = null

    private var musicEnabled = true
    private var sfxEnabled = true
    private var muted = false
    private var musicVolume = 0.45f
    private var sfxVolume = 0.32f
    private var shouldPlayMusic = false

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(8)
            .setAudioAttributes(attrs)
            .build()

        SfxType.entries.forEach { sfx ->
            soundIds[sfx] = soundPool.load(context, sfx.resId, 1)
        }

        prepareReversedPause()
    }

    fun updateSettings(
        musicEnabled: Boolean,
        sfxEnabled: Boolean,
        muted: Boolean,
        musicVolumePercent: Int,
        sfxVolumePercent: Int
    ) {
        this.musicEnabled = musicEnabled
        this.sfxEnabled = sfxEnabled
        this.muted = muted
        this.musicVolume = (musicVolumePercent / 100f).coerceIn(0f, 1f)
        this.sfxVolume = (sfxVolumePercent / 100f).coerceIn(0f, 1f)

        musicPlayer?.setVolume(musicVolume, musicVolume)
        gameEndPlayer?.setVolume(musicVolume, musicVolume)

        if (!musicEnabled || muted) {
            pauseMusic()
        } else if (shouldPlayMusic) {
            startMusicInternal()
        }
    }

    fun playSfx(type: SfxType) {
        if (!sfxEnabled || muted || sfxVolume <= 0f) return
        val id = soundIds[type] ?: return
        soundPool.play(id, sfxVolume, sfxVolume, 1, 0, 1f)
    }

    fun playShopkeeperVoice(type: SfxType, isDemon: Boolean) {
        if (!sfxEnabled || muted || sfxVolume <= 0f) return

        // Immediately cut off any currently playing shopkeeper voice on every click
        runCatching {
            activeVoiceTrack?.stop()
            activeVoiceTrack?.release()
            activeVoiceTrack = null
        }

        val resId = type.resId
        val vol = sfxVolume

        thread(isDaemon = true, name = "starfall-shopkeeper-voice") {
            runCatching {
                val bytes = context.resources.openRawResource(resId).use { it.readBytes() }
                if (bytes.size < 44) return@runCatching
                val header = ByteBuffer.wrap(bytes, 0, bytes.size).order(ByteOrder.LITTLE_ENDIAN)
                val channels = header.getShort(22).toInt().coerceAtLeast(1)
                val sampleRate = header.getInt(24).coerceAtLeast(8000)
                val bitsPerSample = header.getShort(34).toInt()
                if (bitsPerSample != 16) return@runCatching

                var pos = 12
                var dataStart = -1
                var dataSize = 0
                while (pos + 8 <= bytes.size) {
                    val chunkId = String(bytes, pos, 4, Charsets.US_ASCII)
                    val chunkSize = header.getInt(pos + 4)
                    if (chunkId == "data") {
                        dataStart = pos + 8
                        dataSize = chunkSize.coerceAtMost(bytes.size - dataStart)
                        break
                    }
                    pos += 8 + chunkSize
                }
                if (dataStart < 0 || dataSize <= 0) return@runCatching

                val sampleCount = dataSize / 2
                val samples = ShortArray(sampleCount)
                val dataBuf = ByteBuffer.wrap(bytes, dataStart, dataSize).order(ByteOrder.LITTLE_ENDIAN)
                dataBuf.asShortBuffer().get(samples)

                val effectiveSampleRate = if (isDemon) {
                    // Pitch shift down for demon mode (deeper monster pitch)
                    (sampleRate * 0.68f).toInt()
                } else {
                    sampleRate
                }

                val channelConfig = if (channels >= 2) AudioFormat.CHANNEL_OUT_STEREO else AudioFormat.CHANNEL_OUT_MONO
                val byteCount = samples.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(effectiveSampleRate)
                            .setChannelMask(channelConfig)
                            .build()
                    )
                    .setBufferSizeInBytes(byteCount)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(samples, 0, samples.size)
                track.setVolume(vol)
                activeVoiceTrack = track
                track.play()

                val durationMs = ((samples.size.toDouble() / channels) / sampleRate * 1000.0).toLong()
                Thread.sleep((durationMs + 100L).coerceAtMost(4000L))

                if (activeVoiceTrack === track) {
                    track.stop()
                    track.release()
                    activeVoiceTrack = null
                }
            }
        }
    }

    fun playReversedUnpause() {
        if (!sfxEnabled || muted || sfxVolume <= 0f) return
        val samples = reversedPauseSamples
        if (samples == null || samples.isEmpty()) {
            playSfx(SfxType.PAUSE)
            return
        }
        val sampleRate = reversedPauseSampleRate
        val channelConfig = if (reversedPauseChannels >= 2) {
            AudioFormat.CHANNEL_OUT_STEREO
        } else {
            AudioFormat.CHANNEL_OUT_MONO
        }
        val vol = sfxVolume
        thread(isDaemon = true, name = "starfall-reverse-pause") {
            runCatching {
                val byteCount = samples.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(channelConfig)
                            .build()
                    )
                    .setBufferSizeInBytes(byteCount)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(samples, 0, samples.size)
                track.setVolume(vol)
                track.play()
                val durationMs = ((samples.size.toDouble() / reversedPauseChannels) / sampleRate * 1000.0).toLong()
                Thread.sleep((durationMs + 80L).coerceAtMost(1500L))
                track.stop()
                track.release()
            }.onFailure {
                playSfx(SfxType.PAUSE)
            }
        }
    }

    fun setGameplayMusicActive(active: Boolean) {
        shouldPlayMusic = active
        if (active) {
            stopGameEndMusic()
            if (musicEnabled && !muted) {
                startMusicInternal()
            }
        } else {
            pauseMusic()
        }
    }

    fun pauseMusic() {
        runCatching {
            if (musicPlayer?.isPlaying == true) {
                musicPlayer?.pause()
            }
        }
    }

    fun playGameEndMusic() {
        pauseMusic()
        shouldPlayMusic = false
        if (!musicEnabled || muted || musicVolume <= 0f) return
        runCatching {
            stopGameEndMusic()
            gameEndPlayer = MediaPlayer.create(context, R.raw.gameend)?.apply {
                isLooping = false
                setVolume(musicVolume, musicVolume)
                setOnCompletionListener { mp ->
                    runCatching { mp.release() }
                    if (gameEndPlayer === mp) gameEndPlayer = null
                }
                start()
            }
        }
    }

    fun stopGameEndMusic() {
        runCatching {
            gameEndPlayer?.stop()
            gameEndPlayer?.release()
        }
        gameEndPlayer = null
    }

    private fun startMusicInternal() {
        runCatching {
            if (musicPlayer == null) {
                musicPlayer = MediaPlayer.create(context, R.raw.starfall_theme)?.apply {
                    isLooping = true
                    setVolume(musicVolume, musicVolume)
                }
            } else {
                musicPlayer?.setVolume(musicVolume, musicVolume)
            }
            if (musicPlayer?.isPlaying != true) {
                musicPlayer?.start()
            }
        }
    }

    private fun prepareReversedPause() {
        thread(isDaemon = true, name = "starfall-wav-decode") {
            runCatching {
                val bytes = context.resources.openRawResource(R.raw.sfx_pause_wav).use { it.readBytes() }
                if (bytes.size < 44) return@runCatching
                val header = ByteBuffer.wrap(bytes, 0, bytes.size).order(ByteOrder.LITTLE_ENDIAN)
                val channels = header.getShort(22).toInt().coerceAtLeast(1)
                val sampleRate = header.getInt(24).coerceAtLeast(8000)
                val bitsPerSample = header.getShort(34).toInt()
                if (bitsPerSample != 16) return@runCatching

                var pos = 12
                var dataStart = -1
                var dataSize = 0
                while (pos + 8 <= bytes.size) {
                    val chunkId = String(bytes, pos, 4, Charsets.US_ASCII)
                    val chunkSize = header.getInt(pos + 4)
                    if (chunkId == "data") {
                        dataStart = pos + 8
                        dataSize = chunkSize.coerceAtMost(bytes.size - dataStart)
                        break
                    }
                    pos += 8 + chunkSize
                }
                if (dataStart < 0 || dataSize <= 0) return@runCatching

                val sampleCount = dataSize / 2
                val frameCount = sampleCount / channels
                val original = ShortArray(sampleCount)
                val dataBuf = ByteBuffer.wrap(bytes, dataStart, dataSize).order(ByteOrder.LITTLE_ENDIAN)
                dataBuf.asShortBuffer().get(original)

                val reversed = ShortArray(sampleCount)
                for (f in 0 until frameCount) {
                    val srcFrame = (frameCount - 1 - f) * channels
                    val dstFrame = f * channels
                    for (c in 0 until channels) {
                        reversed[dstFrame + c] = original[srcFrame + c]
                    }
                }
                reversedPauseChannels = channels
                reversedPauseSampleRate = sampleRate
                reversedPauseSamples = reversed
            }
        }
    }

    fun release() {
        runCatching { soundPool.release() }
        runCatching { musicPlayer?.release() }
        runCatching { gameEndPlayer?.release() }
        musicPlayer = null
        gameEndPlayer = null
    }
}
