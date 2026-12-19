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
            .setMaxStreams(16)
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

    private data class DecodedVoice(
        val samples: ShortArray,
        val sampleRate: Int,
        val channels: Int,
        val envelope: FloatArray,
        val windowFrames: Int
    )

    private val voiceCache = java.util.concurrent.ConcurrentHashMap<SfxType, DecodedVoice>()
    private val voiceGeneration = java.util.concurrent.atomic.AtomicInteger(0)
    @Volatile
    private var activeVoiceTrack: AudioTrack? = null

    private val _voiceAmplitude = kotlinx.coroutines.flow.MutableStateFlow(0f)
    val voiceAmplitude: kotlinx.coroutines.flow.StateFlow<Float> = _voiceAmplitude

    private val _isVoicePlaying = kotlinx.coroutines.flow.MutableStateFlow(false)
    val isVoicePlaying: kotlinx.coroutines.flow.StateFlow<Boolean> = _isVoicePlaying

    fun stopShopkeeperVoice() {
        voiceGeneration.incrementAndGet()
        val prev = activeVoiceTrack
        activeVoiceTrack = null
        if (prev != null) {
            runCatching { prev.pause() }
            runCatching { prev.flush() }
            runCatching { prev.stop() }
            runCatching { prev.release() }
        }
        _voiceAmplitude.value = 0f
        _isVoicePlaying.value = false
    }

    private fun decodeVoiceWav(type: SfxType): DecodedVoice? {
        voiceCache[type]?.let { return it }
        return runCatching {
            val bytes = context.resources.openRawResource(type.resId).use { it.readBytes() }
            if (bytes.size < 44) return null
            val header = ByteBuffer.wrap(bytes, 0, bytes.size).order(ByteOrder.LITTLE_ENDIAN)
            val channels = header.getShort(22).toInt().coerceAtLeast(1)
            val sampleRate = header.getInt(24).coerceAtLeast(8000)
            val bitsPerSample = header.getShort(34).toInt()
            if (bitsPerSample != 16) return null

            var pos = 12
            var dataStart = -1
            var dataSize = 0
            while (pos + 8 <= bytes.size) {
                val chunkId = String(bytes, pos, 4, Charsets.US_ASCII)
                val chunkSize = header.getInt(pos + 4)
                if (chunkSize < 0) break
                if (chunkId == "data") {
                    dataStart = pos + 8
                    dataSize = chunkSize.coerceAtMost(bytes.size - dataStart)
                    break
                }
                pos += 8 + chunkSize
            }
            if (dataStart < 0 || dataSize <= 0) return null

            val sampleCount = dataSize / 2
            val samples = ShortArray(sampleCount)
            ByteBuffer.wrap(bytes, dataStart, dataSize).order(ByteOrder.LITTLE_ENDIAN)
                .asShortBuffer()
                .get(samples)

            val totalFrames = sampleCount / channels
            val windowFrames = (sampleRate * 0.020).toInt().coerceAtLeast(1) // 20ms RMS windows
            val numWindows = ((totalFrames + windowFrames - 1) / windowFrames).coerceAtLeast(1)
            val rawRms = FloatArray(numWindows)
            var peakRms = 1f

            for (w in 0 until numWindows) {
                val startFrame = w * windowFrames
                val endFrame = minOf(totalFrames, startFrame + windowFrames)
                var sumSq = 0.0
                var count = 0
                var f = startFrame
                while (f < endFrame) {
                    val s = samples[f * channels].toDouble()
                    sumSq += s * s
                    count++
                    f++
                }
                val rms = if (count > 0) kotlin.math.sqrt(sumSq / count).toFloat() else 0f
                rawRms[w] = rms
                if (rms > peakRms) peakRms = rms
            }

            // Normalize with a noise gate so silent gaps cleanly close the mouth
            val envelope = FloatArray(numWindows) { i ->
                val norm = (rawRms[i] / peakRms).coerceIn(0f, 1f)
                if (norm < 0.11f) {
                    0f
                } else {
                    val gated = ((norm - 0.11f) / 0.89f).coerceIn(0f, 1f)
                    kotlin.math.sqrt(gated).coerceIn(0f, 1f)
                }
            }

            DecodedVoice(
                samples = samples,
                sampleRate = sampleRate,
                channels = channels,
                envelope = envelope,
                windowFrames = windowFrames
            ).also { voiceCache[type] = it }
        }.getOrNull()
    }

    fun playShopkeeperVoice(type: SfxType, isDemon: Boolean, onFinished: (() -> Unit)? = null) {
        stopShopkeeperVoice()
        if (!sfxEnabled || muted || sfxVolume <= 0f) {
            onFinished?.invoke()
            return
        }

        val myGen = voiceGeneration.get()
        val vol = sfxVolume.coerceIn(0.05f, 1f)

        thread(isDaemon = true, name = "starfall-shopkeeper-voice") {
            var track: AudioTrack? = null
            try {
                val voice = decodeVoiceWav(type) ?: return@thread
                if (voiceGeneration.get() != myGen) return@thread

                val totalFrames = voice.samples.size / voice.channels
                val effectiveSampleRate = if (isDemon) {
                    (voice.sampleRate * 0.62f).toInt().coerceAtLeast(8000)
                } else {
                    voice.sampleRate
                }
                val channelConfig = if (voice.channels >= 2) {
                    AudioFormat.CHANNEL_OUT_STEREO
                } else {
                    AudioFormat.CHANNEL_OUT_MONO
                }
                val byteCount = voice.samples.size * 2

                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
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

                val written = track.write(voice.samples, 0, voice.samples.size)
                if (written <= 0 || voiceGeneration.get() != myGen) return@thread

                track.setVolume(vol)
                activeVoiceTrack = track
                _isVoicePlaying.value = true
                _voiceAmplitude.value = 0f
                val startMs = System.currentTimeMillis()
                val totalDurationMs = (totalFrames.toDouble() / effectiveSampleRate * 1000.0).toLong()
                track.play()

                while (voiceGeneration.get() == myGen) {
                    val elapsedMs = System.currentTimeMillis() - startMs
                    val headFrames = runCatching { track.playbackHeadPosition.coerceAtLeast(0) }.getOrDefault(0)
                    val fallbackFrames = (elapsedMs / 1000.0 * effectiveSampleRate).toLong()
                    // Prefer real AudioTrack playback head; fall back smoothly if virtual sink reports 0
                    val currentFrame = if (headFrames > 0) headFrames.toLong() else fallbackFrames

                    if (currentFrame >= totalFrames || elapsedMs >= totalDurationMs + 500L) {
                        break
                    }

                    val envIdx = (currentFrame / voice.windowFrames).toInt()
                        .coerceIn(0, voice.envelope.lastIndex)
                    _voiceAmplitude.value = voice.envelope[envIdx]

                    Thread.sleep(20L)
                }
            } catch (_: Throwable) {
                // Keep playback safe across device audio quirks
            } finally {
                if (track != null) {
                    runCatching { track.stop() }
                    runCatching { track.release() }
                    if (activeVoiceTrack === track) {
                        activeVoiceTrack = null
                    }
                }
                if (voiceGeneration.get() == myGen) {
                    _voiceAmplitude.value = 0f
                    _isVoicePlaying.value = false
                    onFinished?.invoke()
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
        stopShopkeeperVoice()
        runCatching { soundPool.release() }
        runCatching { musicPlayer?.release() }
        runCatching { gameEndPlayer?.release() }
        musicPlayer = null
        gameEndPlayer = null
    }
}
