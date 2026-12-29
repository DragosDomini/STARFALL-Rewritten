package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.SoundPool
import com.example.R
import com.example.model.BlockSfxPackOption
import com.example.model.BossId
import com.example.model.GameplayMusicTrack
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.ThreadFactory
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

enum class MusicMode {
    NONE,
    MENU,
    SHOP,
    EVIL_SHOP,
    COMBINED_SHOP,
    GAMEPLAY
}

enum class SfxType(val resId: Int) {
    MOVE(R.raw.sfx_move),
    ROTATE(R.raw.sfx_rotate),
    DROP(R.raw.sfx_drop),
    LINE_CLEAR(R.raw.sfx_line_clear),
    MENU(R.raw.sfx_menu),
    PAUSE(R.raw.sfx_pause),
    GAME_OVER(R.raw.sfx_game_over),
    DIALOGUE(R.raw.sfx_dialogue),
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
    EVIL_RIDDLE_LOCKED_1(R.raw.sfx_evil_riddle_locked_1),
    EVIL_RIDDLE_LOCKED_2(R.raw.sfx_evil_riddle_locked_2),
    EVIL_RIDDLE_LOCKED_3(R.raw.sfx_evil_riddle_locked_3),
    EVIL_RIDDLE_LOCKED_SHORT(R.raw.sfx_evil_riddle_locked_short),
    EVIL_RIDDLE_REVEAL(R.raw.sfx_evil_riddle_reveal),
    EVIL_RIDDLE_GREET_1(R.raw.sfx_evil_riddle_greet_1),
    EVIL_RIDDLE_GREET_2(R.raw.sfx_evil_riddle_greet_2),
    EVIL_RIDDLE_GREET_3(R.raw.sfx_evil_riddle_greet_3),
    EVIL_RIDDLE_GREET_4(R.raw.sfx_evil_riddle_greet_4),
    EVIL_RIDDLE_PEEVED_1(R.raw.sfx_evil_riddle_peeved_1),
    EVIL_RIDDLE_PEEVED_2(R.raw.sfx_evil_riddle_peeved_2),
    EVIL_RIDDLE_BROKE_1(R.raw.sfx_evil_riddle_broke_1),
    EVIL_RIDDLE_BROKE_2(R.raw.sfx_evil_riddle_broke_2),
    EVIL_RIDDLE_BUY(R.raw.sfx_evil_riddle_buy),
    EVIL_RIDDLE_EQUIP(R.raw.sfx_evil_riddle_equip),
    CRYSTAL_MOVE(R.raw.sfx_crystal_move),
    CRYSTAL_ROTATE(R.raw.sfx_crystal_rotate),
    CRYSTAL_DROP(R.raw.sfx_crystal_drop),
    CRYSTAL_CLEAR(R.raw.sfx_crystal_clear),
    RETRO_MOVE(R.raw.sfx_retro_move),
    RETRO_ROTATE(R.raw.sfx_retro_rotate),
    RETRO_DROP(R.raw.sfx_retro_drop),
    RETRO_CLEAR(R.raw.sfx_retro_clear),
    PLUCK_MOVE(R.raw.sfx_pluck_move),
    PLUCK_ROTATE(R.raw.sfx_pluck_rotate),
    PLUCK_DROP(R.raw.sfx_pluck_drop),
    PLUCK_CLEAR(R.raw.sfx_pluck_clear),
    SYNTH_MOVE(R.raw.sfx_synth_move),
    SYNTH_ROTATE(R.raw.sfx_synth_rotate),
    SYNTH_DROP(R.raw.sfx_synth_drop),
    SYNTH_CLEAR(R.raw.sfx_synth_clear),
    POCKET_MOVE(R.raw.sfx_pocket_move),
    POCKET_ROTATE(R.raw.sfx_pocket_rotate),
    POCKET_DROP(R.raw.sfx_pocket_drop),
    POCKET_CLEAR(R.raw.sfx_pocket_clear),
    EVIL_TAP(R.raw.sfx_evil_tap),
    EVIL_BUY(R.raw.sfx_evil_buy),
    VOID_MOVE(R.raw.sfx_void_move),
    VOID_ROTATE(R.raw.sfx_void_rotate),
    VOID_DROP(R.raw.sfx_void_drop),
    VOID_CLEAR(R.raw.sfx_void_clear),
    QUANTUM_MOVE(R.raw.sfx_quantum_move),
    QUANTUM_ROTATE(R.raw.sfx_quantum_rotate),
    QUANTUM_DROP(R.raw.sfx_quantum_drop),
    QUANTUM_CLEAR(R.raw.sfx_quantum_clear),
    LASER_MOVE(R.raw.sfx_laser_move),
    LASER_ROTATE(R.raw.sfx_laser_rotate),
    LASER_DROP(R.raw.sfx_laser_drop),
    LASER_CLEAR(R.raw.sfx_laser_clear),
    HARP_MOVE(R.raw.sfx_harp_move),
    HARP_ROTATE(R.raw.sfx_harp_rotate),
    HARP_DROP(R.raw.sfx_harp_drop),
    HARP_CLEAR(R.raw.sfx_harp_clear),
    ABYSS_MOVE(R.raw.sfx_abyss_move),
    ABYSS_ROTATE(R.raw.sfx_abyss_rotate),
    ABYSS_DROP(R.raw.sfx_abyss_drop),
    ABYSS_CLEAR(R.raw.sfx_abyss_clear),
    GLITCH_MOVE(R.raw.sfx_glitch_move),
    GLITCH_ROTATE(R.raw.sfx_glitch_rotate),
    GLITCH_DROP(R.raw.sfx_glitch_drop),
    GLITCH_CLEAR(R.raw.sfx_glitch_clear),
    GLITCH_EASTER_EGG(R.raw.sfx_glitch_easter_egg),
    VAULT_REVEAL(R.raw.sfx_vault_reveal),
    ACHIEVEMENT_UNLOCK(R.raw.sfx_achievement)
}

class StarfallAudioEngine(private val context: Context) {
    private val soundPool: SoundPool
    private val soundIds = java.util.concurrent.ConcurrentHashMap<SfxType, Int>()
    @Volatile
    private var released = false
    private var musicPlayer: MediaPlayer? = null
    private var gameEndPlayer: MediaPlayer? = null
    private var currentMusicResId: Int? = null
    private var currentMusicMode: MusicMode = MusicMode.NONE
    private var selectedGameplayTrack: GameplayMusicTrack = GameplayMusicTrack.Auto
    private var selectedBlockSfxPack: BlockSfxPackOption = BlockSfxPackOption.Classic
    private var activeBossId: BossId? = null
    private var activeBossPhase: Int = 1
    private var ownedGameplayTracks: List<GameplayMusicTrack> = listOf(GameplayMusicTrack.Classic)
    private var gameplayAutoIndex: Int = 0
    private val _previewingTrackId = MutableStateFlow<String?>(null)
    val previewingTrackId: StateFlow<String?> = _previewingTrackId
    private val musicTransitionGen = AtomicInteger(0)
    private val sfxPreviewGen = AtomicInteger(0)
    private val musicLock = Any()

    private val musicExecutor: ExecutorService = Executors.newSingleThreadExecutor(
        ThreadFactory { r -> Thread(r, "starfall-music").apply { isDaemon = true } }
    )
    private val duckExecutor: ExecutorService = Executors.newSingleThreadExecutor(
        ThreadFactory { r -> Thread(r, "starfall-duck").apply { isDaemon = true } }
    )
    private val sfxExecutor: ExecutorService = Executors.newFixedThreadPool(
        2,
        ThreadFactory { r -> Thread(r, "starfall-audio-worker").apply { isDaemon = true } }
    )

    private var reversedPauseSamples: ShortArray? = null
    private var reversedPauseSampleRate: Int = 44100
    private var reversedPauseChannels: Int = 1

    private var musicEnabled = true
    private var sfxEnabled = true
    private var muted = false
    private var musicVolume = 0.45f
    private var sfxVolume = 0.32f
    @Volatile
    private var musicDuckFactor = 1f
    @Volatile
    private var lastAppliedMusicVol = -1f
    private val duckGen = AtomicInteger(0)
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

        preloadSoundPoolAsync()
        prepareReversedPause()
    }

    private fun preloadSoundPoolAsync() {
        val prioritySfx = listOf(
            SfxType.MENU,
            SfxType.PAUSE,
            SfxType.DIALOGUE,
            SfxType.MOVE,
            SfxType.ROTATE,
            SfxType.DROP,
            SfxType.LINE_CLEAR,
            SfxType.GAME_OVER,
            SfxType.ACHIEVEMENT_UNLOCK,
            SfxType.EVIL_TAP,
            SfxType.EVIL_BUY,
            SfxType.VAULT_REVEAL,
            SfxType.GLITCH_EASTER_EGG
        )
        val prioritySet = prioritySfx.toSet()
        runCatching {
            sfxExecutor.execute {
                for (sfx in prioritySfx) {
                    if (released) return@execute
                    runCatching { soundIds[sfx] = soundPool.load(context, sfx.resId, 1) }
                }
                // Skip large voice WAVs in SoundPool — they are decoded and played via AudioTrack
                // to avoid exhausting AudioFlinger shared memory and Binder IPC buffers at startup.
                for (sfx in SfxType.entries) {
                    if (released) return@execute
                    if (sfx !in prioritySet && !sfx.name.startsWith("VOICE_") && !sfx.name.startsWith("EVIL_RIDDLE_")) {
                        runCatching { soundIds[sfx] = soundPool.load(context, sfx.resId, 1) }
                    }
                }
            }
        }
    }

    fun updateSettings(
        musicEnabled: Boolean,
        sfxEnabled: Boolean,
        muted: Boolean,
        musicVolumePercent: Int,
        sfxVolumePercent: Int
    ) {
        val newMusicVol = (musicVolumePercent / 100f).coerceIn(0f, 1f)
        val newSfxVol = (sfxVolumePercent / 100f).coerceIn(0f, 1f)
        val changed = this.musicEnabled != musicEnabled ||
            this.sfxEnabled != sfxEnabled ||
            this.muted != muted ||
            kotlin.math.abs(this.musicVolume - newMusicVol) > 0.001f ||
            kotlin.math.abs(this.sfxVolume - newSfxVol) > 0.001f
        if (!changed) return

        val wasPlayable = this.musicEnabled && !this.muted
        this.musicEnabled = musicEnabled
        this.sfxEnabled = sfxEnabled
        this.muted = muted
        this.musicVolume = newMusicVol
        this.sfxVolume = newSfxVol

        synchronized(musicLock) {
            val effectiveMusicVol = (musicVolume * musicDuckFactor).coerceIn(0f, 1f)
            if (musicPlayer != null && kotlin.math.abs(effectiveMusicVol - lastAppliedMusicVol) > 0.005f) {
                runCatching {
                    musicPlayer?.setVolume(effectiveMusicVol, effectiveMusicVol)
                    lastAppliedMusicVol = effectiveMusicVol
                }
            }
            runCatching { gameEndPlayer?.setVolume(musicVolume, musicVolume) }
        }

        if (!musicEnabled || muted) {
            pauseMusic()
        } else if (!wasPlayable && shouldPlayMusic && currentMusicMode != MusicMode.NONE) {
            startMusicInternal(forceResId = null)
        }
    }

    fun playSfx(type: SfxType) {
        if (!sfxEnabled || muted || sfxVolume <= 0f) return
        val resolved = resolveBlockPackSfx(type, selectedBlockSfxPack)
        val id = soundIds[resolved] ?: return
        soundPool.play(id, sfxVolume, sfxVolume, 1, 0, 1f)
    }

    fun playAchievementSfx() {
        if (!sfxEnabled || muted || sfxVolume <= 0f) return
        val id = soundIds[SfxType.ACHIEVEMENT_UNLOCK] ?: return
        val vol = (sfxVolume * 1.35f).coerceIn(0.25f, 1f)
        soundPool.play(id, vol, vol, 2, 0, 1f)
    }

    private fun resolveBlockPackSfx(type: SfxType, pack: BlockSfxPackOption): SfxType {
        return when (type) {
            SfxType.MOVE -> when (pack) {
                BlockSfxPackOption.Classic -> SfxType.MOVE
                BlockSfxPackOption.Crystal -> SfxType.CRYSTAL_MOVE
                BlockSfxPackOption.Retro8Bit -> SfxType.RETRO_MOVE
                BlockSfxPackOption.SoftPluck -> SfxType.PLUCK_MOVE
                BlockSfxPackOption.ArcadeLaser -> SfxType.LASER_MOVE
                BlockSfxPackOption.CosmicSynth -> SfxType.SYNTH_MOVE
                BlockSfxPackOption.Pocket89 -> SfxType.POCKET_MOVE
                BlockSfxPackOption.CelestialHarp -> SfxType.HARP_MOVE
                BlockSfxPackOption.VoidCrack -> SfxType.VOID_MOVE
                BlockSfxPackOption.QuantumPulse -> SfxType.QUANTUM_MOVE
                BlockSfxPackOption.AbyssalChoir -> SfxType.ABYSS_MOVE
                BlockSfxPackOption.Glitched -> SfxType.GLITCH_MOVE
            }
            SfxType.ROTATE -> when (pack) {
                BlockSfxPackOption.Classic -> SfxType.ROTATE
                BlockSfxPackOption.Crystal -> SfxType.CRYSTAL_ROTATE
                BlockSfxPackOption.Retro8Bit -> SfxType.RETRO_ROTATE
                BlockSfxPackOption.SoftPluck -> SfxType.PLUCK_ROTATE
                BlockSfxPackOption.ArcadeLaser -> SfxType.LASER_ROTATE
                BlockSfxPackOption.CosmicSynth -> SfxType.SYNTH_ROTATE
                BlockSfxPackOption.Pocket89 -> SfxType.POCKET_ROTATE
                BlockSfxPackOption.CelestialHarp -> SfxType.HARP_ROTATE
                BlockSfxPackOption.VoidCrack -> SfxType.VOID_ROTATE
                BlockSfxPackOption.QuantumPulse -> SfxType.QUANTUM_ROTATE
                BlockSfxPackOption.AbyssalChoir -> SfxType.ABYSS_ROTATE
                BlockSfxPackOption.Glitched -> SfxType.GLITCH_ROTATE
            }
            SfxType.DROP -> when (pack) {
                BlockSfxPackOption.Classic -> SfxType.DROP
                BlockSfxPackOption.Crystal -> SfxType.CRYSTAL_DROP
                BlockSfxPackOption.Retro8Bit -> SfxType.RETRO_DROP
                BlockSfxPackOption.SoftPluck -> SfxType.PLUCK_DROP
                BlockSfxPackOption.ArcadeLaser -> SfxType.LASER_DROP
                BlockSfxPackOption.CosmicSynth -> SfxType.SYNTH_DROP
                BlockSfxPackOption.Pocket89 -> SfxType.POCKET_DROP
                BlockSfxPackOption.CelestialHarp -> SfxType.HARP_DROP
                BlockSfxPackOption.VoidCrack -> SfxType.VOID_DROP
                BlockSfxPackOption.QuantumPulse -> SfxType.QUANTUM_DROP
                BlockSfxPackOption.AbyssalChoir -> SfxType.ABYSS_DROP
                BlockSfxPackOption.Glitched -> SfxType.GLITCH_DROP
            }
            SfxType.LINE_CLEAR -> when (pack) {
                BlockSfxPackOption.Classic -> SfxType.LINE_CLEAR
                BlockSfxPackOption.Crystal -> SfxType.CRYSTAL_CLEAR
                BlockSfxPackOption.Retro8Bit -> SfxType.RETRO_CLEAR
                BlockSfxPackOption.SoftPluck -> SfxType.PLUCK_CLEAR
                BlockSfxPackOption.ArcadeLaser -> SfxType.LASER_CLEAR
                BlockSfxPackOption.CosmicSynth -> SfxType.SYNTH_CLEAR
                BlockSfxPackOption.Pocket89 -> SfxType.POCKET_CLEAR
                BlockSfxPackOption.CelestialHarp -> SfxType.HARP_CLEAR
                BlockSfxPackOption.VoidCrack -> SfxType.VOID_CLEAR
                BlockSfxPackOption.QuantumPulse -> SfxType.QUANTUM_CLEAR
                BlockSfxPackOption.AbyssalChoir -> SfxType.ABYSS_CLEAR
                BlockSfxPackOption.Glitched -> SfxType.GLITCH_CLEAR
            }
            else -> type
        }
    }

    fun setBlockSfxPack(packId: String) {
        selectedBlockSfxPack = BlockSfxPackOption.fromId(packId)
    }

    fun previewBlockSfxPack(packId: String) {
        val pack = BlockSfxPackOption.fromId(packId)
        if (!sfxEnabled || muted || sfxVolume <= 0f) return
        val gen = sfxPreviewGen.incrementAndGet()
        val sequence = listOf(
            SfxType.MOVE to 110L,
            SfxType.ROTATE to 130L,
            SfxType.DROP to 170L,
            SfxType.LINE_CLEAR to 0L
        )
        runCatching {
            sfxExecutor.execute {
                for ((baseType, pauseMs) in sequence) {
                    if (sfxPreviewGen.get() != gen) return@execute
                    val sfx = resolveBlockPackSfx(baseType, pack)
                    val id = soundIds[sfx]
                    if (id != null) {
                        soundPool.play(id, sfxVolume, sfxVolume, 1, 0, 1f)
                    }
                    if (pauseMs > 0L) {
                        runCatching { Thread.sleep(pauseMs) }
                    }
                }
            }
        }
    }

    private data class DecodedVoice(
        val samples: ShortArray,
        val sampleRate: Int,
        val channels: Int,
        val envelope: FloatArray,
        val windowFrames: Int
    )

    private val voiceCache = java.util.concurrent.ConcurrentHashMap<String, DecodedVoice>()
    private val voiceGeneration = java.util.concurrent.atomic.AtomicInteger(0)
    private val activeVoiceTrack = AtomicReference<AudioTrack?>(null)

    private val _voiceAmplitude = kotlinx.coroutines.flow.MutableStateFlow(0f)
    val voiceAmplitude: kotlinx.coroutines.flow.StateFlow<Float> = _voiceAmplitude

    private val _isVoicePlaying = kotlinx.coroutines.flow.MutableStateFlow(false)
    val isVoicePlaying: kotlinx.coroutines.flow.StateFlow<Boolean> = _isVoicePlaying

    private val _evilVoiceAmplitude = kotlinx.coroutines.flow.MutableStateFlow(0f)
    val evilVoiceAmplitude: kotlinx.coroutines.flow.StateFlow<Float> = _evilVoiceAmplitude

    private val _isEvilVoicePlaying = kotlinx.coroutines.flow.MutableStateFlow(false)
    val isEvilVoicePlaying: kotlinx.coroutines.flow.StateFlow<Boolean> = _isEvilVoicePlaying

    fun stopShopkeeperVoice() {
        voiceGeneration.incrementAndGet()
        val prev = activeVoiceTrack.getAndSet(null)
        if (prev != null) {
            runCatching { prev.pause() }
            runCatching { prev.flush() }
            runCatching { prev.stop() }
            runCatching { prev.release() }
        }
        val wasPlaying = _isVoicePlaying.value || _isEvilVoicePlaying.value
        _voiceAmplitude.value = 0f
        _isVoicePlaying.value = false
        _evilVoiceAmplitude.value = 0f
        _isEvilVoicePlaying.value = false
        if (wasPlaying || musicDuckFactor < 0.99f) {
            setMusicDucked(false)
        }
    }

    fun stopEvilVoice() {
        stopShopkeeperVoice()
    }

    private fun setMusicDucked(ducked: Boolean, duckLevel: Float = 0.16f) {
        val targetDuck = if (ducked) duckLevel.coerceIn(0.05f, 1f) else 1f
        val startDuck = musicDuckFactor
        if (kotlin.math.abs(targetDuck - startDuck) < 0.01f) return
        val gen = duckGen.incrementAndGet()
        runCatching {
            duckExecutor.execute {
                val steps = if (ducked) 4 else 6
                val sleepMs = if (ducked) 20L else 28L
                for (i in 1..steps) {
                    if (duckGen.get() != gen) return@execute
                    val t = i.toFloat() / steps
                    val factor = startDuck + (targetDuck - startDuck) * t
                    musicDuckFactor = factor
                    synchronized(musicLock) {
                        val mp = musicPlayer ?: return@synchronized
                        val eff = (musicVolume * factor).coerceIn(0f, 1f)
                        if (kotlin.math.abs(eff - lastAppliedMusicVol) > 0.005f) {
                            runCatching {
                                mp.setVolume(eff, eff)
                                lastAppliedMusicVol = eff
                            }
                        }
                    }
                    runCatching { Thread.sleep(sleepMs) }
                }
            }
        }
    }

    private fun decodeVoiceWav(type: SfxType, isEvil: Boolean): DecodedVoice? {
        val cacheKey = "${type.name}_$isEvil"
        voiceCache[cacheKey]?.let { return it }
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

            // Cut out background noise and enhance DragosDomini's voice presence
            processVoiceSamples(samples, channels, sampleRate, isEvil)

            val windowFrames = (sampleRate * 0.012).toInt().coerceAtLeast(1) // 12ms RMS windows for ultra-precise lipsync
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
            val gateFloor = if (isEvil) 0.07f else 0.11f
            val gateRange = 1f - gateFloor
            val envelope = FloatArray(numWindows) { i ->
                val norm = (rawRms[i] / peakRms).coerceIn(0f, 1f)
                if (norm < gateFloor) {
                    0f
                } else {
                    val gated = ((norm - gateFloor) / gateRange).coerceIn(0f, 1f)
                    val shaped = kotlin.math.sqrt(gated).coerceIn(0f, 1f)
                    if (isEvil) (shaped * 1.15f).coerceIn(0f, 1f) else shaped
                }
            }

            DecodedVoice(
                samples = samples,
                sampleRate = sampleRate,
                channels = channels,
                envelope = envelope,
                windowFrames = windowFrames
            ).also { voiceCache[cacheKey] = it }
        }.getOrNull()
    }

    private fun processVoiceSamples(
        samples: ShortArray,
        channels: Int,
        sampleRate: Int,
        isEvil: Boolean
    ) {
        val totalFrames = samples.size / channels
        val windowSize = (sampleRate / 50).coerceAtLeast(1) // 20ms window
        val gateThreshold = if (isEvil) 160.0 else 400.0
        for (f in 0 until totalFrames) {
            val wStart = maxOf(0, f - windowSize / 2)
            val wEnd = minOf(totalFrames, f + windowSize / 2)
            var sumSq = 0.0
            var count = 0
            for (i in wStart until wEnd) {
                val s = samples[i * channels].toDouble()
                sumSq += s * s
                count++
            }
            val rms = if (count > 0) kotlin.math.sqrt(sumSq / count) else 0.0
            if (rms < gateThreshold) {
                for (c in 0 until channels) {
                    samples[f * channels + c] = 0
                }
            }
        }

        if (!isEvil || samples.isEmpty()) return

        // Peak-normalize DragosDomini so his voice punches through the Dark Vault music
        var maxAbs = 1
        for (s in samples) {
            val absVal = kotlin.math.abs(s.toInt())
            if (absVal > maxAbs) maxAbs = absVal
        }
        val normGain = (28500f / maxAbs.toFloat()).coerceIn(1.0f, 3.2f)

        // Apply warm low-pass weight, subtle shadow slapback echo, and soft-clip saturation
        val dry = FloatArray(samples.size) { samples[it].toFloat() * normGain }
        val delayFrames = (sampleRate * 0.052f).toInt().coerceAtLeast(1)
        val delaySamples = delayFrames * channels
        val lpPrev = FloatArray(channels)

        for (f in 0 until totalFrames) {
            for (c in 0 until channels) {
                val idx = f * channels + c
                val x = dry[idx]
                // Gentle low-pass shelf blend for darker chest resonance
                lpPrev[c] += 0.36f * (x - lpPrev[c])
                val weighted = x * 0.72f + lpPrev[c] * 0.28f
                val echo = if (idx >= delaySamples) dry[idx - delaySamples] * 0.24f else 0f
                val scaled = ((weighted + echo) / 32768f) * 1.18f
                val saturated = kotlin.math.tanh(scaled.toDouble()).toFloat() * 32767f
                samples[idx] = saturated.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
        }
    }

    fun playShopkeeperVoice(type: SfxType, onFinished: (() -> Unit)? = null) {
        playVoiceInternal(
            type = type,
            isEvil = false,
            ampFlow = _voiceAmplitude,
            playingFlow = _isVoicePlaying,
            onFinished = onFinished
        )
    }

    fun playEvilVoice(type: SfxType, onFinished: (() -> Unit)? = null) {
        playVoiceInternal(
            type = type,
            isEvil = true,
            ampFlow = _evilVoiceAmplitude,
            playingFlow = _isEvilVoicePlaying,
            onFinished = onFinished
        )
    }

    private fun playVoiceInternal(
        type: SfxType,
        isEvil: Boolean,
        ampFlow: kotlinx.coroutines.flow.MutableStateFlow<Float>,
        playingFlow: kotlinx.coroutines.flow.MutableStateFlow<Boolean>,
        onFinished: (() -> Unit)?
    ) {
        stopShopkeeperVoice()
        if (!sfxEnabled || muted || sfxVolume <= 0f) {
            onFinished?.invoke()
            return
        }

        val myGen = voiceGeneration.get()
        // Duck music while speaking; DragosDomini ducks music deeper and plays louder so he stands out clearly
        setMusicDucked(ducked = true, duckLevel = if (isEvil) 0.08f else 0.18f)
        val vol = if (isEvil) {
            (sfxVolume * 2.15f).coerceIn(0.70f, 1f)
        } else {
            (sfxVolume * 1.75f).coerceIn(0.40f, 1f)
        }

        runCatching {
            sfxExecutor.execute {
                var track: AudioTrack? = null
                var registered = false
                try {
                    val voice = decodeVoiceWav(type, isEvil) ?: return@execute
                    if (voiceGeneration.get() != myGen) return@execute

                    val totalFrames = voice.samples.size / voice.channels
                    // Drop DragosDomini's pitch by ~1.5 semitones for a noticeably deeper shadow voice
                    val effectiveSampleRate = if (isEvil) {
                        (voice.sampleRate * 0.91f).toInt().coerceAtLeast(8000)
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
                    if (written <= 0 || voiceGeneration.get() != myGen) return@execute

                    track.setVolume(vol)
                    activeVoiceTrack.set(track)
                    registered = true
                    if (voiceGeneration.get() != myGen) return@execute
                    playingFlow.value = true
                    ampFlow.value = 0f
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
                        ampFlow.value = voice.envelope[envIdx]

                        Thread.sleep(24L)
                    }
                } catch (_: Throwable) {
                    // Keep playback safe across device audio quirks
                } finally {
                    if (track != null) {
                        if (!registered || activeVoiceTrack.compareAndSet(track, null)) {
                            runCatching { track.stop() }
                            runCatching { track.release() }
                        }
                    }
                    if (voiceGeneration.get() == myGen) {
                        ampFlow.value = 0f
                        playingFlow.value = false
                        setMusicDucked(false)
                        onFinished?.invoke()
                    }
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
        runCatching {
            sfxExecutor.execute {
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
    }

    fun setOwnedMusicTracks(trackIds: List<String>) {
        val resolved = trackIds
            .mapNotNull { id -> GameplayMusicTrack.entries.firstOrNull { it.id == id && it != GameplayMusicTrack.Auto } }
            .distinct()
        ownedGameplayTracks = resolved.ifEmpty { listOf(GameplayMusicTrack.Classic) }
    }

    fun setGameplayTrack(trackId: String) {
        val nextTrack = GameplayMusicTrack.fromId(trackId)
        val changed = nextTrack != selectedGameplayTrack
        selectedGameplayTrack = nextTrack
        if (changed && _previewingTrackId.value == null && currentMusicMode == MusicMode.GAMEPLAY && shouldPlayMusic && musicEnabled && !muted) {
            val targetRes = resolveMusicResId(MusicMode.GAMEPLAY)
            startMusicInternal(forceResId = targetRes)
        }
    }

    fun previewShopMusic(trackId: String) {
        val track = GameplayMusicTrack.fromId(trackId)
        if (track == GameplayMusicTrack.Auto) return
        if (_previewingTrackId.value == track.id) {
            stopMusicPreview()
            return
        }
        _previewingTrackId.value = track.id
        if (!musicEnabled || muted) return
        shouldPlayMusic = true
        stopGameEndMusic()
        startMusicInternal(forceResId = trackResId(track))
    }

    fun setBossMusicContext(bossId: BossId?, phase: Int = 1) {
        val changed = bossId != activeBossId || phase != activeBossPhase
        activeBossId = bossId
        activeBossPhase = phase
        if (changed && _previewingTrackId.value == null && currentMusicMode == MusicMode.GAMEPLAY && shouldPlayMusic && musicEnabled && !muted) {
            startMusicInternal(forceResId = resolveMusicResId(MusicMode.GAMEPLAY))
        }
    }

    fun stopMusicPreview() {
        val wasPreviewing = _previewingTrackId.value != null
        _previewingTrackId.value = null
        if (wasPreviewing && musicEnabled && !muted && shouldPlayMusic) {
            when (currentMusicMode) {
                MusicMode.SHOP -> startMusicInternal(forceResId = R.raw.music_shop)
                MusicMode.EVIL_SHOP -> startMusicInternal(forceResId = R.raw.music_evil_shop)
                MusicMode.COMBINED_SHOP -> startMusicInternal(forceResId = R.raw.music_gameplay_zenith)
                else -> Unit
            }
        }
    }

    fun setMusicMode(mode: MusicMode) {
        val modeChanged = mode != currentMusicMode
        currentMusicMode = mode
        if (mode != MusicMode.SHOP && mode != MusicMode.EVIL_SHOP && mode != MusicMode.COMBINED_SHOP) {
            _previewingTrackId.value = null
        }

        if (mode == MusicMode.NONE) {
            shouldPlayMusic = false
            pauseMusic()
            return
        }

        shouldPlayMusic = true
        stopGameEndMusic()

        if (!musicEnabled || muted) {
            pauseMusic()
            return
        }

        val targetRes = if ((mode == MusicMode.SHOP || mode == MusicMode.EVIL_SHOP || mode == MusicMode.COMBINED_SHOP) && _previewingTrackId.value != null) {
            trackResId(GameplayMusicTrack.fromId(_previewingTrackId.value!!))
        } else {
            resolveMusicResId(mode)
        }
        if (modeChanged || currentMusicResId != targetRes) {
            startMusicInternal(forceResId = targetRes)
        } else {
            startMusicInternal(forceResId = null)
        }
    }

    fun setGameplayMusicActive(active: Boolean) {
        if (active) {
            setMusicMode(MusicMode.GAMEPLAY)
        } else {
            shouldPlayMusic = false
            pauseMusic()
        }
    }

    private fun trackResId(track: GameplayMusicTrack): Int = when (track) {
        GameplayMusicTrack.Auto -> trackResId(ownedGameplayTracks[gameplayAutoIndex % ownedGameplayTracks.size])
        GameplayMusicTrack.Classic -> R.raw.starfall_theme
        GameplayMusicTrack.NeonOrbit -> R.raw.music_gameplay_drift
        GameplayMusicTrack.GlassHorizon -> R.raw.music_gameplay_zenith
        GameplayMusicTrack.SolarisWaltz -> R.raw.music_gameplay_solaris
        GameplayMusicTrack.MidnightArcade -> R.raw.music_gameplay_midnight
        GameplayMusicTrack.AstralLoFi -> R.raw.music_gameplay_lofi
        GameplayMusicTrack.Hyperdrive808 -> R.raw.music_gameplay_hyperdrive
        GameplayMusicTrack.FolkTypeA -> R.raw.music_gameplay_type_a
        GameplayMusicTrack.TetrisAlphaRemix -> R.raw.music_gameplay_tetris_alpha
        GameplayMusicTrack.VoidProtocol -> R.raw.music_evil_void_protocol
        GameplayMusicTrack.CrimsonPulse -> R.raw.music_evil_crimson_pulse
        GameplayMusicTrack.ObsidianFugue -> R.raw.music_evil_obsidian_fugue
        GameplayMusicTrack.Tetris99 -> R.raw.music_evil_tetris_99
        GameplayMusicTrack.Glitched -> R.raw.music_gameplay_glitched
    }

    private fun resolveBossMusicResId(boss: BossId, phase: Int): Int = when (boss) {
        BossId.DEVOURER -> R.raw.music_evil_obsidian_fugue
        BossId.ARCHITECT -> R.raw.music_evil_void_protocol
        BossId.WARDEN -> R.raw.music_evil_crimson_pulse
        BossId.CORRUPTOR -> R.raw.music_gameplay_glitched
        BossId.TIMEKEEPER -> R.raw.music_gameplay_hyperdrive
        BossId.CONVERGENCE -> when {
            phase >= 4 -> R.raw.music_evil_tetris_99
            phase == 3 -> R.raw.music_evil_crimson_pulse
            phase == 2 -> R.raw.music_evil_void_protocol
            else -> R.raw.music_evil_obsidian_fugue
        }
    }

    private fun resolveMusicResId(mode: MusicMode): Int = when (mode) {
        MusicMode.MENU -> R.raw.music_menu
        MusicMode.SHOP -> R.raw.music_shop
        MusicMode.EVIL_SHOP -> R.raw.music_evil_shop
        MusicMode.COMBINED_SHOP -> R.raw.music_gameplay_zenith
        MusicMode.GAMEPLAY -> activeBossId?.let { resolveBossMusicResId(it, activeBossPhase) }
            ?: trackResId(selectedGameplayTrack)
        MusicMode.NONE -> R.raw.music_menu
    }

    fun pauseMusic() {
        musicTransitionGen.incrementAndGet()
        synchronized(musicLock) {
            runCatching {
                if (musicPlayer?.isPlaying == true) {
                    musicPlayer?.pause()
                }
            }
        }
    }

    fun playGameEndMusic() {
        pauseMusic()
        shouldPlayMusic = false
        currentMusicMode = MusicMode.NONE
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

    private fun startMusicInternal(forceResId: Int?) {
        val targetRes = forceResId ?: currentMusicResId ?: resolveMusicResId(currentMusicMode)
        val gen = musicTransitionGen.incrementAndGet()

        synchronized(musicLock) {
            val existing = musicPlayer
            if (existing != null && currentMusicResId == targetRes) {
                runCatching {
                    val eff = (musicVolume * musicDuckFactor).coerceIn(0f, 1f)
                    if (kotlin.math.abs(eff - lastAppliedMusicVol) > 0.005f) {
                        existing.setVolume(eff, eff)
                        lastAppliedMusicVol = eff
                    }
                    if (!existing.isPlaying) {
                        existing.start()
                    }
                }
                return
            }
        }

        // Smooth quick cross-switch on a serialized background executor so UI stays locked at 60/120fps
        runCatching {
            musicExecutor.execute {
                val targetVol = (musicVolume * musicDuckFactor).coerceIn(0f, 1f)
                val oldPlayer = synchronized(musicLock) { musicPlayer }

                // Brief fade out of previous track (120ms)
                if (oldPlayer != null) {
                    runCatching {
                        if (oldPlayer.isPlaying) {
                            val steps = 6
                            for (i in steps - 1 downTo 0) {
                                if (musicTransitionGen.get() != gen) return@execute
                            val f = (i.toFloat() / steps) * targetVol
                            oldPlayer.setVolume(f, f)
                            Thread.sleep(20L)
                        }
                    }
                }
                synchronized(musicLock) {
                    if (musicPlayer === oldPlayer) {
                        runCatching { oldPlayer.stop() }
                        runCatching { oldPlayer.release() }
                        musicPlayer = null
                        currentMusicResId = null
                    }
                }
            }

            if (musicTransitionGen.get() != gen || !shouldPlayMusic || !musicEnabled || muted) return@execute

            val autoAdvance = currentMusicMode == MusicMode.GAMEPLAY &&
                selectedGameplayTrack == GameplayMusicTrack.Auto &&
                ownedGameplayTracks.size > 1 &&
                _previewingTrackId.value == null
            val newPlayer = runCatching {
                MediaPlayer.create(context, targetRes)?.apply {
                    isLooping = !autoAdvance
                    setVolume(0f, 0f)
                    if (autoAdvance) {
                        setOnCompletionListener { mp ->
                            val stillActive = synchronized(musicLock) { musicPlayer === mp }
                            if (stillActive && shouldPlayMusic && musicEnabled && !muted && currentMusicMode == MusicMode.GAMEPLAY) {
                                gameplayAutoIndex = (gameplayAutoIndex + 1) % ownedGameplayTracks.size
                                startMusicInternal(forceResId = trackResId(ownedGameplayTracks[gameplayAutoIndex]))
                            }
                        }
                    }
                    start()
                }
            }.getOrNull() ?: return@execute

            synchronized(musicLock) {
                if (musicTransitionGen.get() != gen) {
                    runCatching { newPlayer.stop() }
                    runCatching { newPlayer.release() }
                    return@execute
                }
                musicPlayer = newPlayer
                currentMusicResId = targetRes
                lastAppliedMusicVol = 0f
            }

            // Brief smooth fade in (180ms)
            val inSteps = 6
            for (i in 1..inSteps) {
                if (musicTransitionGen.get() != gen) return@execute
                val v = ((i.toFloat() / inSteps) * musicVolume * musicDuckFactor).coerceIn(0f, 1f)
                synchronized(musicLock) {
                    runCatching {
                        if (musicPlayer === newPlayer && kotlin.math.abs(v - lastAppliedMusicVol) > 0.005f) {
                            newPlayer.setVolume(v, v)
                            lastAppliedMusicVol = v
                        }
                    }
                }
                Thread.sleep(24L)
            }
            }
        }
    }

    private fun prepareReversedPause() {
        runCatching {
            sfxExecutor.execute {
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
    }

    fun release() {
        released = true
        musicTransitionGen.incrementAndGet()
        duckGen.incrementAndGet()
        stopShopkeeperVoice()
        runCatching { musicExecutor.shutdownNow() }
        runCatching { duckExecutor.shutdownNow() }
        runCatching { sfxExecutor.shutdownNow() }
        runCatching { soundPool.release() }
        synchronized(musicLock) {
            runCatching { musicPlayer?.release() }
            musicPlayer = null
            currentMusicResId = null
            lastAppliedMusicVol = -1f
        }
        runCatching { gameEndPlayer?.release() }
        gameEndPlayer = null
    }
}
