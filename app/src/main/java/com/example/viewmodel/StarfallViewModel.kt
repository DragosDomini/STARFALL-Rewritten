package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.MusicMode
import com.example.audio.SfxType
import com.example.audio.StarfallAudioEngine
import com.example.data.SaveCodec
import com.example.data.StarfallRepository
import com.example.model.AchievementDef
import com.example.model.ActivePiece
import com.example.model.BOARD_HEIGHT
import com.example.model.BOARD_WIDTH
import com.example.model.BlockSfxPackOption
import com.example.model.BlockSkinOption
import com.example.model.ClearFxOption
import com.example.model.DialogueState
import com.example.model.EVIL_SHOP_REVEAL_COST
import com.example.model.GameMode
import com.example.model.GameplayMusicTrack
import com.example.model.GhostStyleOption
import com.example.model.ShopkeeperAction
import com.example.model.ShopkeeperReaction
import com.example.model.GameSessionState
import com.example.model.HighScoreEntry
import com.example.model.PieceType
import com.example.model.STARFALL_ACHIEVEMENTS
import com.example.model.SaveData
import com.example.model.StarfallThemeOption
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.math.sin
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

class StarfallViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = StarfallRepository(application)
    val audio = StarfallAudioEngine(application)

    private val _saveState = MutableStateFlow(SaveData())
    val saveState: StateFlow<SaveData> = _saveState.asStateFlow()

    private val _customBlockBitmap = MutableStateFlow<ImageBitmap?>(null)
    val customBlockBitmap: StateFlow<ImageBitmap?> = _customBlockBitmap.asStateFlow()

    private val _gameState = MutableStateFlow(GameSessionState())
    val gameState: StateFlow<GameSessionState> = _gameState.asStateFlow()

    private val _dialogueState = MutableStateFlow(DialogueState())
    val dialogueState: StateFlow<DialogueState> = _dialogueState.asStateFlow()

    private val _statusMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val statusMessage: SharedFlow<String> = _statusMessage.asSharedFlow()

    private val _achievementUnlocked = MutableSharedFlow<AchievementDef>(extraBufferCapacity = 12)
    val achievementUnlocked: SharedFlow<AchievementDef> = _achievementUnlocked.asSharedFlow()

    val previewingTrackId: StateFlow<String?> = audio.previewingTrackId

    private val _evilDialogueState = MutableStateFlow(DialogueState())
    val evilDialogueState: StateFlow<DialogueState> = _evilDialogueState.asStateFlow()

    private var gameLoopJob: Job? = null
    private var lockDelayJob: Job? = null
    private var badgeClearJob: Job? = null
    private var dialogueJob: Job? = null
    private var evilDialogueJob: Job? = null
    private var clearFlashJob: Job? = null
    private var reactionCounter = 0
    private var evilReactionCounter = 0
    private var voiceStartedForCurrentDialogue = false
    private var evilVoiceStartedForCurrentDialogue = false

    // Official Tetris Guideline 7-bag randomizer & placement tracking
    private val pieceBag = ArrayDeque<PieceType>()
    private var lastActionWasRotation = false
    private var lockResetCount = 0
    private var piecesLockedInRun = 0
    private var isLockTimerActive = false

    private val evilLockedRiddles = listOf(
        "* Two glowing coals stare out from endless night.\n\n\"Two glowing coals stare out from endless night; feed me four sixes to shatter second sight.\"",
        "* A cold whisper drifts out of the pitch-black void.\n\n\"Three sixes wait behind a fourth six's gate; pay what darkness asks and seal your fate.\"",
        "* The unseen watcher blinks without a sound.\n\n\"What sleeps unseen behind a pitch black wall? Four sixes of starlight summon my true hall.\""
    )
    private val evilGreetDialogue = listOf(
        "* The rift hums behind his cracked glasses.\n\n\"One road crawls slow while mercy holds your hand; the faster path drips ember from the sand. Which road feeds me?\"",
        "* He taps a claw against an obsidian shard.\n\n\"Surrender soft brakes, let gravity run wild; only in storm is cold blue ash compiled.\"",
        "* His crimson eyes narrow with a sly grin.\n\n\"I bear his horns, his cloak, his shattered frame, yet trade in storms and whisper in the flame. Who stands before you?\"",
        "* Violet dust swirls beneath a fallen crown.\n\n\"Spin a purple cross inside three stubborn walls; fortune answers where the twisted shadow falls.\""
    )
    private val evilAnnoyedDialogue = listOf(
        "* Static crackles through his horns.\n\n\"Poke the ember twice and ask why fingers burn; tempt the falling sky and watch how fast stones turn.\"",
        "* His smirk fades into a razor glare.\n\n\"Noise without tribute, knocking with bare hands; even cracked-glass twins lose patience where he stands.\""
    )
    private val evilBrokeDialogue = listOf(
        "* He chuckles coldly behind cracked lenses.\n\n\"Common starlight glitters bright yet buys no shadow gear; brave the swift path where no slow drop dares appear.\"",
        "* Crimson runes flare across his waistcoat.\n\n\"Empty hollow palms can bargain all night long; earn cold blue ash where gravity strikes strong.\""
    )

    private val normalDialogue = listOf(
        "* The shopkeeper looks up from the counter.\n\n\"Welcome.\"",
        "* The shopkeeper smiles.\n\n\"Take your time.\"",
        "* The shopkeeper straightens a few things on the stand.\n\n\"See anything you like?\""
    )

    private val peevedDialogue = listOf(
        "* The shopkeeper watches you for a moment.\n\n\"...again?\"",
        "* The shopkeeper slowly looks up.\n\n\"I am still here.\"",
        "* The shopkeeper sighs.\n\n\"You could actually buy something.\""
    )

    private val poorDialogue = listOf(
        "* The shopkeeper looks at your Stardust.\n\n\"Sorry, I don't give credit. Come back when you are a little mmmmm richer.\"",
        "* The shopkeeper checks the price, then looks back at you.\n\n\"You are a little short.\"",
        "* The shopkeeper folds their arms.\n\n\"Come back when you have enough Stardust.\""
    )

    init {
        viewModelScope.launch {
            val loaded = repository.saveFlow.first()
            _saveState.value = loaded
            syncAudioSettings(loaded)
        }
        viewModelScope.launch(Dispatchers.IO) {
            val context = getApplication<Application>()
            val file = File(context.filesDir, "custom_block.png")
            if (file.exists()) {
                runCatching {
                    val bmp = BitmapFactory.decodeFile(file.absolutePath)
                    if (bmp != null) {
                        _customBlockBitmap.value = bmp.asImageBitmap()
                    }
                }
            }
        }
        viewModelScope.launch {
            audio.voiceAmplitude.collect { amp ->
                _dialogueState.update { it.copy(voiceAmplitude = amp) }
            }
        }
        viewModelScope.launch {
            audio.isVoicePlaying.collect { playing ->
                _dialogueState.update { it.copy(isSpeaking = playing) }
            }
        }
        viewModelScope.launch {
            audio.evilVoiceAmplitude.collect { amp ->
                _evilDialogueState.update { it.copy(voiceAmplitude = amp) }
            }
        }
        viewModelScope.launch {
            audio.isEvilVoicePlaying.collect { playing ->
                _evilDialogueState.update { it.copy(isSpeaking = playing) }
            }
        }
    }

    private fun syncAudioSettings(save: SaveData) {
        audio.setOwnedMusicTracks(save.ownedMusicTracks)
        audio.setGameplayTrack(save.musicTrack)
        audio.setBlockSfxPack(save.blockSfxPack)
        audio.updateSettings(
            musicEnabled = save.music,
            sfxEnabled = save.sfx,
            muted = save.muted,
            musicVolumePercent = save.musicVolume,
            sfxVolumePercent = save.sfxVolume
        )
    }

    private fun updateAndPersist(transform: (SaveData) -> SaveData) {
        val updated = transform(_saveState.value)
        _saveState.value = updated
        syncAudioSettings(updated)
        viewModelScope.launch {
            repository.persist(updated)
        }
    }

    private fun unlockAchievementIfNeeded(
        map: MutableMap<String, Boolean>,
        key: String,
        newlyUnlocked: MutableList<String>
    ) {
        if (map[key] != true) {
            map[key] = true
            newlyUnlocked.add(key)
        }
    }

    private fun notifyUnlockedAchievements(keys: List<String>) {
        if (keys.isEmpty()) return
        var anyEmitted = false
        for (key in keys) {
            val def = STARFALL_ACHIEVEMENTS.firstOrNull { it.key == key } ?: continue
            _achievementUnlocked.tryEmit(def)
            anyEmitted = true
        }
        if (anyEmitted) {
            audio.playAchievementSfx()
        }
    }

    fun playMenuSfx() {
        audio.playSfx(SfxType.MENU)
    }

    fun playGlitchEasterEggSfx() {
        audio.playSfx(SfxType.GLITCH_EASTER_EGG)
    }

    fun onLogoEasterEgg() {
        val newlyUnlocked = mutableListOf<String>()
        var firstGlitchUnlock = false
        updateAndPersist { save ->
            val newAchievements = save.achievements.toMutableMap()
            unlockAchievementIfNeeded(newAchievements, "tetriminoSeven", newlyUnlocked)

            val themeId = StarfallThemeOption.Glitched.id
            val skinId = BlockSkinOption.Glitched.id
            val fxId = ClearFxOption.Glitched.id
            val sfxId = BlockSfxPackOption.Glitched.id
            val trackId = GameplayMusicTrack.Glitched.id

            val wasAllOwned = themeId in save.ownedThemes &&
                skinId in save.ownedBlockSkins &&
                fxId in save.ownedClearFx &&
                sfxId in save.ownedBlockSfxPacks &&
                trackId in save.ownedMusicTracks
            firstGlitchUnlock = !wasAllOwned

            val updatedThemes = (save.ownedThemes + themeId).distinct()
            val updatedSkins = (save.ownedBlockSkins + skinId).distinct()
            val updatedFx = (save.ownedClearFx + fxId).distinct()
            val updatedSfx = (save.ownedBlockSfxPacks + sfxId).distinct()
            val updatedTracks = (save.ownedMusicTracks + trackId).distinct()

            if (firstGlitchUnlock) {
                save.copy(
                    ownedThemes = updatedThemes,
                    ownedBlockSkins = updatedSkins,
                    ownedClearFx = updatedFx,
                    ownedBlockSfxPacks = updatedSfx,
                    ownedMusicTracks = updatedTracks,
                    theme = themeId,
                    blockSkin = skinId,
                    clearFx = fxId,
                    blockSfxPack = sfxId,
                    musicTrack = trackId,
                    achievements = newAchievements
                )
            } else {
                save.copy(
                    ownedThemes = updatedThemes,
                    ownedBlockSkins = updatedSkins,
                    ownedClearFx = updatedFx,
                    ownedBlockSfxPacks = updatedSfx,
                    ownedMusicTracks = updatedTracks,
                    achievements = newAchievements
                )
            }
        }
        notifyUnlockedAchievements(newlyUnlocked)
        if (firstGlitchUnlock) {
            _statusMessage.tryEmit("Gl1tch3d bundle unlocked & equipped!")
        }
    }

    // =========================================================
    // GAME LIFECYCLE
    // =========================================================

    private fun drawFromBag(): PieceType {
        if (pieceBag.isEmpty()) {
            val shuffled = PieceType.entries.toMutableList()
            shuffled.shuffle()
            pieceBag.addAll(shuffled)
        }
        return pieceBag.removeFirst()
    }

    private fun fillNextQueue(existing: List<PieceType>): List<PieceType> {
        val q = existing.toMutableList()
        while (q.size < 3) {
            q.add(drawFromBag())
        }
        return q
    }

    fun setGameMode(mode: GameMode) {
        updateAndPersist { it.copy(gameMode = mode.id) }
        audio.playSfx(SfxType.MENU)
    }

    fun startGame(explicitMode: GameMode? = null) {
        gameLoopJob?.cancel()
        lockDelayJob?.cancel()
        badgeClearJob?.cancel()
        audio.stopGameEndMusic()
        audio.playSfx(SfxType.MENU)

        val mode = explicitMode ?: GameMode.fromId(_saveState.value.gameMode)
        if (explicitMode != null && _saveState.value.gameMode != mode.id) {
            updateAndPersist { it.copy(gameMode = mode.id) }
        }

        pieceBag.clear()
        lastActionWasRotation = false
        lockResetCount = 0
        piecesLockedInRun = 0
        isLockTimerActive = false

        val firstType = drawFromBag()
        val queue = fillNextQueue(emptyList())
        val firstPiece = ActivePiece(firstType)
        val nextPiece = ActivePiece(queue.first())
        val emptyBoard = GameSessionState.emptyBoard()

        _gameState.value = GameSessionState(
            board = emptyBoard,
            current = firstPiece,
            next = nextPiece,
            nextQueue = queue,
            holdPiece = null,
            holdUsedThisTurn = false,
            gameMode = mode,
            score = 0,
            level = 1,
            lines = 0,
            combo = 0,
            backToBack = false,
            lastActionBadge = null,
            quantumDustEarnedThisRun = 0,
            running = true,
            paused = false,
            gameOver = false,
            qualifiesForHighScore = false,
            scoreSubmitted = false
        )

        audio.setGameplayMusicActive(true)
        launchGameLoop()
    }

    fun exitToMenu() {
        gameLoopJob?.cancel()
        lockDelayJob?.cancel()
        badgeClearJob?.cancel()
        isLockTimerActive = false
        audio.stopGameEndMusic()
        audio.playSfx(SfxType.MENU)
        _gameState.update {
            it.copy(running = false, paused = false, gameOver = false)
        }
        audio.setMusicMode(MusicMode.MENU)
    }

    private var lastRoute: String? = null

    fun onScreenChanged(route: String?) {
        lastRoute = route
        when (route) {
            "shop" -> audio.setMusicMode(MusicMode.SHOP)
            "evil_shop" -> audio.setMusicMode(MusicMode.EVIL_SHOP)
            "game" -> {
                val g = _gameState.value
                if (g.running && !g.paused && !g.gameOver) {
                    audio.setMusicMode(MusicMode.GAMEPLAY)
                } else {
                    audio.pauseMusic()
                }
            }
            "menu", "settings", "highscores", "achievements", "inventory" -> {
                audio.setMusicMode(MusicMode.MENU)
            }
            else -> Unit
        }
    }

    fun onAppPaused() {
        val g = _gameState.value
        if (g.running && !g.paused && !g.gameOver) {
            pauseGame(playSound = false)
        } else {
            audio.pauseMusic()
        }
    }

    fun onAppResumed() {
        val route = lastRoute ?: return
        if (route != "game") {
            onScreenChanged(route)
        }
    }

    fun togglePause() {
        val g = _gameState.value
        if (!g.running || g.gameOver) return
        if (g.paused) {
            resumeGame()
        } else {
            pauseGame(playSound = true)
        }
    }

    private fun pauseGame(playSound: Boolean) {
        lockDelayJob?.cancel()
        isLockTimerActive = false
        _gameState.update { it.copy(paused = true) }
        audio.pauseMusic()
        if (playSound) audio.playSfx(SfxType.PAUSE)
    }

    fun resumeGame() {
        val g = _gameState.value
        if (!g.running || !g.paused || g.gameOver) return
        _gameState.update { it.copy(paused = false) }
        audio.setGameplayMusicActive(true)
        audio.playReversedUnpause()
        val cur = g.current
        if (cur != null && collides(g.board, cur, 0, 1, cur.matrix)) {
            scheduleLockDelay(g.gameMode)
        }
    }

    /**
     * Official Tetris Guideline marathon gravity formula scaled per mode.
     * Casual: 1.0x | Veteran: 0.42x (fast, no soft drop, earns Quantum Dust)
     */
    private fun gravityIntervalMs(level: Int, mode: GameMode): Long {
        val lvl = level.coerceIn(1, 20)
        val seconds = (0.8 - (lvl - 1) * 0.007).pow((lvl - 1).toDouble()).coerceAtLeast(0.05)
        val baseMs = (seconds * 1000.0).roundToLong()
        val scaled = (baseMs * mode.gravityMultiplier).roundToLong()
        val minMs = when (mode) {
            GameMode.CASUAL -> 65L
            GameMode.VETERAN -> 38L
        }
        return scaled.coerceAtLeast(minMs)
    }

    private fun launchGameLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = viewModelScope.launch {
            while (true) {
                val g = _gameState.value
                if (!g.running || g.gameOver) break
                val intervalMs = gravityIntervalMs(g.level, g.gameMode)
                delay(intervalMs)
                val latest = _gameState.value
                if (latest.running && !latest.paused && !latest.gameOver) {
                    applyGravityTick()
                }
            }
        }
    }

    private fun scheduleLockDelay(mode: GameMode) {
        lockDelayJob?.cancel()
        isLockTimerActive = true
        lockDelayJob = viewModelScope.launch {
            delay(mode.lockDelayMs)
            val latest = _gameState.value
            val piece = latest.current
            if (latest.running && !latest.paused && !latest.gameOver && piece != null) {
                if (collides(latest.board, piece, 0, 1, piece.matrix)) {
                    isLockTimerActive = false
                    lockPiece(latest, piece, addedScore = 0)
                } else {
                    isLockTimerActive = false
                }
            } else {
                isLockTimerActive = false
            }
        }
    }

    private fun onPieceManipulated(board: List<List<PieceType?>>, piece: ActivePiece, mode: GameMode) {
        val grounded = collides(board, piece, 0, 1, piece.matrix)
        if (grounded) {
            if (!isLockTimerActive) {
                scheduleLockDelay(mode)
            } else if (lockResetCount < mode.maxLockResets) {
                lockResetCount += 1
                scheduleLockDelay(mode)
            }
        } else if (isLockTimerActive) {
            lockDelayJob?.cancel()
            isLockTimerActive = false
        }
    }

    // =========================================================
    // GAME CONTROLS (OFFICIAL SRS TETRIS GUIDELINE)
    // =========================================================

    fun movePiece(dx: Int) {
        val g = _gameState.value
        if (!g.running || g.paused || g.gameOver) return
        val piece = g.current ?: return
        if (!collides(g.board, piece, dx, 0, piece.matrix)) {
            val moved = piece.copy(x = piece.x + dx)
            lastActionWasRotation = false
            _gameState.update { it.copy(current = moved) }
            audio.playSfx(SfxType.MOVE)
            onPieceManipulated(g.board, moved, g.gameMode)
        }
    }

    fun rotatePiece(clockwise: Boolean = true) {
        val g = _gameState.value
        if (!g.running || g.paused || g.gameOver) return
        val piece = g.current ?: return
        val rotated = piece.rotated(clockwise)
        val kicks = PieceType.srsKicks(piece.type, piece.rotationIndex, rotated.rotationIndex)
        for ((dx, dy) in kicks) {
            if (!collides(g.board, piece, dx, dy, rotated.matrix)) {
                val landed = rotated.copy(x = piece.x + dx, y = piece.y + dy)
                lastActionWasRotation = true
                _gameState.update { it.copy(current = landed) }
                audio.playSfx(SfxType.ROTATE)
                onPieceManipulated(g.board, landed, g.gameMode)
                break
            }
        }
    }

    fun holdPiece() {
        val g = _gameState.value
        if (!g.running || g.paused || g.gameOver || g.holdUsedThisTurn) return
        val current = g.current ?: return
        lockDelayJob?.cancel()
        isLockTimerActive = false
        lastActionWasRotation = false
        lockResetCount = 0

        val existingHold = g.holdPiece
        if (existingHold == null) {
            val queue = fillNextQueue(g.nextQueue)
            val spawnType = queue.first()
            val remaining = fillNextQueue(queue.drop(1))
            val nextSpawn = ActivePiece(spawnType)
            if (collides(g.board, nextSpawn, 0, 0, nextSpawn.matrix)) {
                triggerGameOver(g.board, g.score, g.level, g.lines, g.combo, g.quantumDustEarnedThisRun)
                return
            }
            _gameState.update {
                it.copy(
                    current = nextSpawn,
                    nextQueue = remaining,
                    next = ActivePiece(remaining.first()),
                    holdPiece = current.type,
                    holdUsedThisTurn = true
                )
            }
        } else {
            val swapped = ActivePiece(existingHold)
            if (collides(g.board, swapped, 0, 0, swapped.matrix)) {
                triggerGameOver(g.board, g.score, g.level, g.lines, g.combo, g.quantumDustEarnedThisRun)
                return
            }
            _gameState.update {
                it.copy(
                    current = swapped,
                    holdPiece = current.type,
                    holdUsedThisTurn = true
                )
            }
        }
        audio.playSfx(SfxType.MOVE)
    }

    fun softDrop() {
        val g = _gameState.value
        if (!g.running || g.paused || g.gameOver) return
        // Veteran mode disables SLOW (soft drop)
        if (!g.gameMode.allowSoftDrop) return
        val piece = g.current ?: return
        if (!collides(g.board, piece, 0, 1, piece.matrix)) {
            val moved = piece.copy(y = piece.y + 1)
            lastActionWasRotation = false
            _gameState.update {
                it.copy(
                    current = moved,
                    score = it.score + 1
                )
            }
            if (collides(g.board, moved, 0, 1, moved.matrix)) {
                if (!isLockTimerActive) scheduleLockDelay(g.gameMode)
            } else if (isLockTimerActive) {
                lockDelayJob?.cancel()
                isLockTimerActive = false
            }
        } else if (!isLockTimerActive) {
            scheduleLockDelay(g.gameMode)
        }
    }

    private fun applyGravityTick() {
        val g = _gameState.value
        if (!g.running || g.paused || g.gameOver) return
        val piece = g.current ?: return
        if (!collides(g.board, piece, 0, 1, piece.matrix)) {
            val moved = piece.copy(y = piece.y + 1)
            lastActionWasRotation = false
            _gameState.update { it.copy(current = moved) }
            if (collides(g.board, moved, 0, 1, moved.matrix)) {
                if (!isLockTimerActive) scheduleLockDelay(g.gameMode)
            } else if (isLockTimerActive) {
                lockDelayJob?.cancel()
                isLockTimerActive = false
            }
        } else if (!isLockTimerActive) {
            scheduleLockDelay(g.gameMode)
        }
    }

    fun hardDrop() {
        val g = _gameState.value
        if (!g.running || g.paused || g.gameOver) return
        val piece = g.current ?: return
        lockDelayJob?.cancel()
        isLockTimerActive = false
        var distance = 0
        while (!collides(g.board, piece, 0, distance + 1, piece.matrix)) {
            distance++
        }
        val landed = piece.copy(y = piece.y + distance)
        if (distance > 0) {
            lastActionWasRotation = false
        }
        audio.playSfx(SfxType.DROP)
        lockPiece(g, landed, addedScore = distance * 2)
    }

    private fun collides(
        board: List<List<PieceType?>>,
        piece: ActivePiece,
        dx: Int,
        dy: Int,
        matrix: List<List<Int>>
    ): Boolean {
        val rows = matrix.size
        for (y in 0 until rows) {
            val row = matrix[y]
            val cols = row.size
            val ny = piece.y + y + dy
            for (x in 0 until cols) {
                if (row[x] == 0) continue
                val nx = piece.x + x + dx
                if (nx < 0 || nx >= BOARD_WIDTH || ny >= BOARD_HEIGHT) {
                    return true
                }
                if (ny >= 0 && board[ny][nx] != null) {
                    return true
                }
            }
        }
        return false
    }

    /**
     * Exact official 3-corner T-Spin check around the T-piece center cell (x+1, y+1).
     */
    private fun isTSpin(board: List<List<PieceType?>>, piece: ActivePiece): Boolean {
        if (piece.type != PieceType.T || !lastActionWasRotation) return false
        val cx = piece.x + 1
        val cy = piece.y + 1
        val corners = arrayOf(
            (cx - 1) to (cy - 1),
            (cx + 1) to (cy - 1),
            (cx - 1) to (cy + 1),
            (cx + 1) to (cy + 1)
        )
        var occupied = 0
        for ((x, y) in corners) {
            if (x < 0 || x >= BOARD_WIDTH || y >= BOARD_HEIGHT) {
                occupied++
            } else if (y >= 0 && board[y][x] != null) {
                occupied++
            }
        }
        return occupied >= 3
    }

    private fun showActionBadge(label: String) {
        badgeClearJob?.cancel()
        _gameState.update { it.copy(lastActionBadge = label) }
        badgeClearJob = viewModelScope.launch {
            delay(1350L)
            _gameState.update { it.copy(lastActionBadge = null) }
        }
    }

    private fun lockPiece(state: GameSessionState, piece: ActivePiece, addedScore: Int) {
        lockDelayJob?.cancel()
        isLockTimerActive = false
        lockResetCount = 0
        piecesLockedInRun += 1

        val wasTSpin = isTSpin(state.board, piece)
        lastActionWasRotation = false

        val mutableBoard = ArrayList<MutableList<PieceType?>>(BOARD_HEIGHT)
        for (y in 0 until BOARD_HEIGHT) {
            mutableBoard.add(ArrayList(state.board[y]))
        }

        val pMatrix = piece.matrix
        val pRows = pMatrix.size
        for (y in 0 until pRows) {
            val pRow = pMatrix[y]
            val pCols = pRow.size
            for (x in 0 until pCols) {
                if (pRow[x] != 0) {
                    val by = piece.y + y
                    val bx = piece.x + x
                    if (by in 0 until BOARD_HEIGHT && bx in 0 until BOARD_WIDTH) {
                        mutableBoard[by][bx] = piece.type
                    }
                }
            }
        }

        val fullRows = ArrayList<Int>(4)
        for (y in 0 until BOARD_HEIGHT) {
            val row = mutableBoard[y]
            var isFull = true
            for (x in 0 until BOARD_WIDTH) {
                if (row[x] == null) {
                    isFull = false
                    break
                }
            }
            if (isFull) {
                fullRows.add(y)
            }
        }

        val cleared = fullRows.size
        val newBoard = ArrayList<List<PieceType?>>(BOARD_HEIGHT)
        for (i in 0 until cleared) {
            newBoard.add(List(BOARD_WIDTH) { null })
        }
        for (y in 0 until BOARD_HEIGHT) {
            if (y !in fullRows) {
                newBoard.add(mutableBoard[y])
            }
        }

        val mode = state.gameMode
        var newScore = state.score + addedScore
        var newLines = state.lines
        var newCombo = state.combo
        var newBackToBack = state.backToBack
        var baseDust = 2 // Reward placing every tetrimino block
        var earnedQuantumDust = 0
        var badge: String? = null

        if (cleared > 0) {
            newLines += cleared
            newCombo += 1
            val isDifficult = cleared == 4 || wasTSpin
            var linePoints = when {
                wasTSpin && cleared == 1 -> 800
                wasTSpin && cleared == 2 -> 1200
                wasTSpin && cleared == 3 -> 1600
                cleared == 1 -> 100
                cleared == 2 -> 300
                cleared == 3 -> 500
                else -> 800
            }
            if (isDifficult && state.backToBack) {
                linePoints = (linePoints * 1.5f).roundToInt()
            }
            val comboBonus = if (newCombo >= 2) 50 * (newCombo - 1) * state.level else 0
            newScore += linePoints * state.level + comboBonus

            baseDust += cleared * 10 + (if (cleared == 4) 25 else 0) + (if (wasTSpin) 18 else 0)
            if (mode.earnsQuantumDust) {
                earnedQuantumDust += when (cleared) {
                    1 -> 2
                    2 -> 5
                    3 -> 9
                    else -> 18
                }
                if (wasTSpin) earnedQuantumDust += 6
                if (newCombo >= 2) earnedQuantumDust += (newCombo - 1).coerceAtMost(5)
            }
            badge = when {
                wasTSpin && state.backToBack -> "B2B T-SPIN!"
                wasTSpin -> "T-SPIN!"
                cleared == 4 && state.backToBack -> "B2B TETRIS!"
                cleared == 4 -> "TETRIS!"
                newCombo >= 2 -> "COMBO x$newCombo"
                else -> null
            }
            newBackToBack = isDifficult
            audio.playSfx(SfxType.LINE_CLEAR)
        } else {
            newCombo = 0
            if (wasTSpin) {
                newScore += 400 * state.level
                baseDust += 8
                if (mode.earnsQuantumDust) earnedQuantumDust += 3
                badge = "T-SPIN!"
            }
        }

        // In Veteran mode, also reward 1 Quantum Dust for every 4 blocks placed
        if (mode.earnsQuantumDust && piecesLockedInRun % 4 == 0) {
            earnedQuantumDust += 1
        }

        val earnedDust = (baseDust * mode.stardustMultiplier).roundToInt()
        val newTotalQdRun = state.quantumDustEarnedThisRun + earnedQuantumDust
        val newLevel = 1 + (newLines / 10)

        val newlyUnlocked = mutableListOf<String>()
        val isDifficultClear = cleared > 0 && (cleared == 4 || wasTSpin)
        updateAndPersist { save ->
            val totalLines = save.totalLines + cleared
            val bestCombo = maxOf(save.bestCombo, newCombo)
            val newQuantumDust = save.quantumDust + earnedQuantumDust
            val newAchievements = save.achievements.toMutableMap()
            if (cleared == 4) unlockAchievementIfNeeded(newAchievements, "tetris", newlyUnlocked)
            if (wasTSpin) unlockAchievementIfNeeded(newAchievements, "tSpin", newlyUnlocked)
            if (isDifficultClear && state.backToBack) {
                unlockAchievementIfNeeded(newAchievements, "backToBack", newlyUnlocked)
            }
            if (totalLines >= 1) unlockAchievementIfNeeded(newAchievements, "firstLine", newlyUnlocked)
            if (totalLines >= 100) unlockAchievementIfNeeded(newAchievements, "lines100", newlyUnlocked)
            if (newCombo >= 5) unlockAchievementIfNeeded(newAchievements, "combo5", newlyUnlocked)
            if (newCombo >= 10) unlockAchievementIfNeeded(newAchievements, "combo10", newlyUnlocked)
            if (newLevel >= 10) unlockAchievementIfNeeded(newAchievements, "level10", newlyUnlocked)
            if (newScore >= 10000) unlockAchievementIfNeeded(newAchievements, "score10k", newlyUnlocked)
            if (newScore >= 50000) unlockAchievementIfNeeded(newAchievements, "score50k", newlyUnlocked)
            if (mode == GameMode.VETERAN) {
                unlockAchievementIfNeeded(newAchievements, "veteranPlayer", newlyUnlocked)
            }
            if (newQuantumDust >= 50) {
                unlockAchievementIfNeeded(newAchievements, "quantumCollector", newlyUnlocked)
            }
            save.copy(
                totalLines = totalLines,
                bestCombo = bestCombo,
                stardust = save.stardust + earnedDust,
                quantumDust = newQuantumDust,
                achievements = newAchievements
            )
        }
        notifyUnlockedAchievements(newlyUnlocked)

        val queue = fillNextQueue(state.nextQueue)
        val nextType = queue.first()
        val upcomingQueue = fillNextQueue(queue.drop(1))
        val nextSpawn = ActivePiece(nextType)

        if (collides(newBoard, nextSpawn, 0, 0, nextSpawn.matrix)) {
            triggerGameOver(newBoard, newScore, newLevel, newLines, newCombo, newTotalQdRun)
        } else {
            _gameState.value = state.copy(
                board = newBoard,
                current = nextSpawn,
                next = ActivePiece(upcomingQueue.first()),
                nextQueue = upcomingQueue,
                holdUsedThisTurn = false,
                score = newScore,
                level = newLevel,
                lines = newLines,
                combo = newCombo,
                backToBack = newBackToBack,
                quantumDustEarnedThisRun = newTotalQdRun,
                lastClearedRows = if (cleared > 0) fullRows else emptyList()
            )
            if (badge != null) showActionBadge(badge)
            if (cleared > 0) {
                clearFlashJob?.cancel()
                clearFlashJob = viewModelScope.launch {
                    delay(360)
                    _gameState.update { it.copy(lastClearedRows = emptyList()) }
                }
            }
        }
    }

    private fun qualifiesForHighScore(score: Int, highscores: List<HighScoreEntry>): Boolean {
        if (score <= 0 && highscores.isNotEmpty() && highscores.size >= 10) return false
        return highscores.size < 10 || score > (highscores.minOfOrNull { it.score } ?: 0)
    }

    private fun triggerGameOver(
        finalBoard: List<List<PieceType?>>,
        finalScore: Int,
        finalLevel: Int,
        finalLines: Int,
        finalCombo: Int,
        quantumEarned: Int
    ) {
        gameLoopJob?.cancel()
        lockDelayJob?.cancel()
        isLockTimerActive = false
        audio.playSfx(SfxType.GAME_OVER)
        audio.playGameEndMusic()

        val currentSave = _saveState.value
        val mode = _gameState.value.gameMode
        val qualifies = qualifiesForHighScore(finalScore, currentSave.highscores)

        updateAndPersist { save ->
            save.copy(highScore = maxOf(save.highScore, finalScore))
        }

        _gameState.value = GameSessionState(
            board = finalBoard,
            current = null,
            next = null,
            nextQueue = emptyList(),
            holdPiece = null,
            gameMode = mode,
            score = finalScore,
            level = finalLevel,
            lines = finalLines,
            combo = finalCombo,
            quantumDustEarnedThisRun = quantumEarned,
            running = false,
            paused = false,
            gameOver = true,
            qualifiesForHighScore = qualifies,
            scoreSubmitted = false
        )
    }

    fun submitHighScore(rawName: String) {
        val g = _gameState.value
        if (!g.gameOver || !g.qualifiesForHighScore || g.scoreSubmitted) return

        val sanitized = rawName
            .uppercase(Locale.US)
            .replace(Regex("[^A-Z0-9 ]"), "")
            .trim()
            .take(8)
            .ifEmpty { "PLAYER" }

        updateAndPersist { save ->
            val list = (save.highscores + HighScoreEntry(sanitized, g.score))
                .sortedByDescending { it.score }
                .take(10)
            save.copy(highscores = list)
        }

        _gameState.update { it.copy(scoreSubmitted = true, qualifiesForHighScore = false) }
        audio.playSfx(SfxType.MENU)
    }

    fun clearHighScores() {
        updateAndPersist { it.copy(highscores = emptyList()) }
        audio.playSfx(SfxType.MENU)
    }

    // =========================================================
    // SHOP & SHOPKEEPER
    // =========================================================

    fun tapShopkeeper() {
        val currentClicks = _saveState.value.shopkeeperClicks + 1
        val newlyUnlocked = mutableListOf<String>()

        updateAndPersist { save ->
            val newAchievements = save.achievements.toMutableMap()
            if (currentClicks >= 25) {
                unlockAchievementIfNeeded(newAchievements, "shopPester", newlyUnlocked)
            }
            save.copy(shopkeeperClicks = currentClicks, achievements = newAchievements)
        }
        notifyUnlockedAchievements(newlyUnlocked)

        val pool = if (currentClicks >= 25) peevedDialogue else normalDialogue
        val reaction = if (currentClicks >= 25) ShopkeeperReaction.PEEVED else ShopkeeperReaction.GREET
        say(pool.random(), reaction)
    }

    private fun applyCosmicShopAchievements(
        save: SaveData,
        ownedThemes: List<String> = save.ownedThemes,
        ownedBlockSkins: List<String> = save.ownedBlockSkins,
        newlyUnlocked: MutableList<String>
    ): Map<String, Boolean> {
        val map = save.achievements.toMutableMap()
        unlockAchievementIfNeeded(map, "firstPurchase", newlyUnlocked)
        if (ownedBlockSkins.size + ownedThemes.size >= 5) {
            unlockAchievementIfNeeded(map, "collector5", newlyUnlocked)
        }
        return map
    }

    fun buyOrEquipTheme(option: StarfallThemeOption) {
        val save = _saveState.value
        if (option.id in save.ownedThemes) {
            updateAndPersist { it.copy(theme = option.id) }
            audio.playSfx(SfxType.MENU)
            say("* The shopkeeper gestures toward the theme.\n\n\"Already yours.\"", ShopkeeperReaction.EQUIP)
            return
        }

        if (save.stardust < option.cost) {
            audio.playSfx(SfxType.MENU)
            say(poorDialogue.random(), ShopkeeperReaction.SHORT)
            return
        }

        val newlyUnlocked = mutableListOf<String>()
        updateAndPersist {
            val themes = (it.ownedThemes + option.id).distinct()
            it.copy(
                stardust = it.stardust - option.cost,
                ownedThemes = themes,
                theme = option.id,
                achievements = applyCosmicShopAchievements(it, ownedThemes = themes, newlyUnlocked = newlyUnlocked)
            )
        }
        notifyUnlockedAchievements(newlyUnlocked)
        audio.playSfx(SfxType.LINE_CLEAR)
        say("* The shopkeeper hands over the ${option.id} theme.\n\n\"Pleasure doing business.\"", ShopkeeperReaction.PURCHASE)
    }

    fun buyOrEquipBlockSkin(option: BlockSkinOption) {
        val save = _saveState.value
        if (option.id in save.ownedBlockSkins) {
            updateAndPersist { it.copy(blockSkin = option.id) }
            audio.playSfx(SfxType.MENU)
            say("* The shopkeeper gestures toward the ${option.displayName} blocks.\n\n\"Already yours.\"", ShopkeeperReaction.EQUIP)
            return
        }
        if (save.stardust < option.cost) {
            audio.playSfx(SfxType.MENU)
            say(poorDialogue.random(), ShopkeeperReaction.SHORT)
            return
        }
        val newlyUnlocked = mutableListOf<String>()
        updateAndPersist {
            val skins = (it.ownedBlockSkins + option.id).distinct()
            it.copy(
                stardust = it.stardust - option.cost,
                ownedBlockSkins = skins,
                blockSkin = option.id,
                achievements = applyCosmicShopAchievements(it, ownedBlockSkins = skins, newlyUnlocked = newlyUnlocked)
            )
        }
        notifyUnlockedAchievements(newlyUnlocked)
        audio.playSfx(SfxType.LINE_CLEAR)
        say("* The shopkeeper hands over the ${option.displayName} skin.\n\n\"Pleasure doing business.\"", ShopkeeperReaction.PURCHASE)
    }

    fun buyOrEquipMusicTrack(track: GameplayMusicTrack) {
        if (track == GameplayMusicTrack.Auto) return
        val save = _saveState.value
        if (track.id in save.ownedMusicTracks) {
            updateAndPersist { it.copy(musicTrack = track.id) }
            audio.playSfx(SfxType.MENU)
            say("* The shopkeeper gestures toward the ${track.label} record.\n\n\"Already yours.\"", ShopkeeperReaction.EQUIP)
            return
        }
        if (save.stardust < track.cost) {
            audio.playSfx(SfxType.MENU)
            say(poorDialogue.random(), ShopkeeperReaction.SHORT)
            return
        }
        val newlyUnlocked = mutableListOf<String>()
        updateAndPersist {
            it.copy(
                stardust = it.stardust - track.cost,
                ownedMusicTracks = (it.ownedMusicTracks + track.id).distinct(),
                musicTrack = track.id,
                achievements = applyCosmicShopAchievements(it, newlyUnlocked = newlyUnlocked)
            )
        }
        notifyUnlockedAchievements(newlyUnlocked)
        audio.playSfx(SfxType.LINE_CLEAR)
        say("* The shopkeeper hands over ${track.label}.\n\n\"Pleasure doing business.\"", ShopkeeperReaction.PURCHASE)
    }

    fun buyOrEquipBlockSfxPack(option: BlockSfxPackOption) {
        val save = _saveState.value
        if (option.id in save.ownedBlockSfxPacks) {
            updateAndPersist { it.copy(blockSfxPack = option.id) }
            audio.previewBlockSfxPack(option.id)
            say("* The shopkeeper gestures toward the ${option.displayName} sound kit.\n\n\"Already yours.\"", ShopkeeperReaction.EQUIP)
            return
        }
        if (save.stardust < option.cost) {
            audio.playSfx(SfxType.MENU)
            say(poorDialogue.random(), ShopkeeperReaction.SHORT)
            return
        }
        val newlyUnlocked = mutableListOf<String>()
        updateAndPersist {
            it.copy(
                stardust = it.stardust - option.cost,
                ownedBlockSfxPacks = (it.ownedBlockSfxPacks + option.id).distinct(),
                blockSfxPack = option.id,
                achievements = applyCosmicShopAchievements(it, newlyUnlocked = newlyUnlocked)
            )
        }
        notifyUnlockedAchievements(newlyUnlocked)
        audio.previewBlockSfxPack(option.id)
        say("* The shopkeeper hands over the ${option.displayName} sound kit.\n\n\"Pleasure doing business.\"", ShopkeeperReaction.PURCHASE)
    }

    fun buyOrEquipClearFx(option: ClearFxOption) {
        val save = _saveState.value
        if (option.id in save.ownedClearFx) {
            updateAndPersist { it.copy(clearFx = option.id) }
            audio.playSfx(SfxType.MENU)
            say("* The shopkeeper gestures toward the ${option.displayName} effect.\n\n\"Already yours.\"", ShopkeeperReaction.EQUIP)
            return
        }
        if (save.stardust < option.cost) {
            audio.playSfx(SfxType.MENU)
            say(poorDialogue.random(), ShopkeeperReaction.SHORT)
            return
        }
        val newlyUnlocked = mutableListOf<String>()
        updateAndPersist {
            it.copy(
                stardust = it.stardust - option.cost,
                ownedClearFx = (it.ownedClearFx + option.id).distinct(),
                clearFx = option.id,
                achievements = applyCosmicShopAchievements(it, newlyUnlocked = newlyUnlocked)
            )
        }
        notifyUnlockedAchievements(newlyUnlocked)
        audio.playSfx(SfxType.LINE_CLEAR)
        say("* The shopkeeper hands over the ${option.displayName} effect.\n\n\"Pleasure doing business.\"", ShopkeeperReaction.PURCHASE)
    }

    fun buyOrEquipGhostStyle(option: GhostStyleOption) {
        val save = _saveState.value
        if (option.id in save.ownedGhostStyles) {
            updateAndPersist { it.copy(ghostStyle = option.id) }
            audio.playSfx(SfxType.MENU)
            say("* The shopkeeper gestures toward the ${option.displayName} guide.\n\n\"Already yours.\"", ShopkeeperReaction.EQUIP)
            return
        }
        if (save.stardust < option.cost) {
            audio.playSfx(SfxType.MENU)
            say(poorDialogue.random(), ShopkeeperReaction.SHORT)
            return
        }
        val newlyUnlocked = mutableListOf<String>()
        updateAndPersist {
            it.copy(
                stardust = it.stardust - option.cost,
                ownedGhostStyles = (it.ownedGhostStyles + option.id).distinct(),
                ghostStyle = option.id,
                achievements = applyCosmicShopAchievements(it, newlyUnlocked = newlyUnlocked)
            )
        }
        notifyUnlockedAchievements(newlyUnlocked)
        audio.playSfx(SfxType.LINE_CLEAR)
        say("* The shopkeeper hands over the ${option.displayName} guide.\n\n\"Pleasure doing business.\"", ShopkeeperReaction.PURCHASE)
    }

    fun previewShopMusic(trackId: String) {
        audio.previewShopMusic(trackId)
    }

    fun stopMusicPreview() {
        audio.stopMusicPreview()
    }

    fun previewBlockSfxPack(packId: String) {
        audio.previewBlockSfxPack(packId)
    }

    // =========================================================
    // INVENTORY (EQUIP OWNED COSMIC & DARK VAULT ITEMS)
    // =========================================================

    fun equipOwnedTheme(option: StarfallThemeOption) {
        val save = _saveState.value
        if (option.id !in save.ownedThemes) return
        updateAndPersist { it.copy(theme = option.id) }
        audio.playSfx(if (option.isEvilShop) SfxType.EVIL_TAP else SfxType.MENU)
    }

    fun equipOwnedBlockSkin(option: BlockSkinOption) {
        val save = _saveState.value
        if (option.id !in save.ownedBlockSkins) return
        updateAndPersist { it.copy(blockSkin = option.id) }
        audio.playSfx(if (option.isEvilShop) SfxType.EVIL_TAP else SfxType.MENU)
    }

    fun equipOwnedMusicTrack(track: GameplayMusicTrack) {
        val save = _saveState.value
        if (track != GameplayMusicTrack.Auto && track.id !in save.ownedMusicTracks) return
        updateAndPersist { it.copy(musicTrack = track.id) }
        audio.playSfx(SfxType.MENU)
    }

    fun equipOwnedBlockSfxPack(option: BlockSfxPackOption) {
        val save = _saveState.value
        if (option.id !in save.ownedBlockSfxPacks) return
        updateAndPersist { it.copy(blockSfxPack = option.id) }
        audio.previewBlockSfxPack(option.id)
    }

    fun equipOwnedClearFx(option: ClearFxOption) {
        val save = _saveState.value
        if (option.id !in save.ownedClearFx) return
        updateAndPersist { it.copy(clearFx = option.id) }
        audio.playSfx(if (option.isEvilShop) SfxType.EVIL_TAP else SfxType.MENU)
    }

    fun equipOwnedGhostStyle(option: GhostStyleOption) {
        val save = _saveState.value
        if (option.id !in save.ownedGhostStyles) return
        updateAndPersist { it.copy(ghostStyle = option.id) }
        audio.playSfx(if (option.isEvilShop) SfxType.EVIL_TAP else SfxType.MENU)
    }

    // =========================================================
    // EVIL SHOPKEEPER (QUANTUM DUST ONLY)
    // =========================================================

    private fun applyEvilShopAchievements(
        save: SaveData,
        ownedThemes: List<String> = save.ownedThemes,
        ownedBlockSkins: List<String> = save.ownedBlockSkins,
        newlyUnlocked: MutableList<String>
    ): Map<String, Boolean> {
        val map = save.achievements.toMutableMap()
        unlockAchievementIfNeeded(map, "firstPurchase", newlyUnlocked)
        unlockAchievementIfNeeded(map, "evilCustomer", newlyUnlocked)
        if (ownedBlockSkins.size + ownedThemes.size >= 5) {
            unlockAchievementIfNeeded(map, "collector5", newlyUnlocked)
        }
        return map
    }

    fun unlockEvilShop() {
        val save = _saveState.value
        if (save.evilShopUnlocked) return
        if (save.stardust < EVIL_SHOP_REVEAL_COST) {
            audio.playSfx(SfxType.EVIL_TAP)
            sayEvil(
                "* Glowing eyes narrow in the pitch-black void.\n\n\"The scale tips light and keeps the curtain drawn; return when all six thousand sixes dawn.\"",
                ShopkeeperReaction.SHORT
            )
            return
        }
        val newlyUnlocked = mutableListOf<String>()
        updateAndPersist {
            val map = it.achievements.toMutableMap()
            unlockAchievementIfNeeded(map, "darkVaultUnlock", newlyUnlocked)
            it.copy(
                stardust = it.stardust - EVIL_SHOP_REVEAL_COST,
                evilShopUnlocked = true,
                achievements = map
            )
        }
        notifyUnlockedAchievements(newlyUnlocked)
        audio.playSfx(SfxType.VAULT_REVEAL)
        _statusMessage.tryEmit("The Dark Vault has been revealed!")
        sayEvil(
            "* The obsidian veil shatters around his cracked glasses.\n\n\"Four sixes fell and cracked the midnight glass; what hides beneath the shattered veil at last?\"",
            ShopkeeperReaction.PURCHASE
        )
    }

    fun tapEvilShopkeeper() {
        val save = _saveState.value
        val clicks = save.evilShopClicks + 1
        updateAndPersist { it.copy(evilShopClicks = clicks) }
        audio.playSfx(SfxType.EVIL_TAP)
        if (!save.evilShopUnlocked) {
            sayEvil(evilLockedRiddles.random(), ShopkeeperReaction.GREET)
            return
        }
        val pool = if (clicks >= 10 && clicks % 3 == 0) evilAnnoyedDialogue else evilGreetDialogue
        sayEvil(pool.random(), if (clicks >= 10 && clicks % 3 == 0) ShopkeeperReaction.PEEVED else ShopkeeperReaction.GREET)
    }

    fun buyOrEquipEvilTheme(option: StarfallThemeOption) {
        if (!option.isEvilShop || !_saveState.value.evilShopUnlocked) return
        val save = _saveState.value
        if (option.id in save.ownedThemes) {
            updateAndPersist { it.copy(theme = option.id) }
            audio.playSfx(SfxType.EVIL_TAP)
            sayEvil(
                "* The dark twin gestures at the crimson rift.\n\n\"Already woven into your shadowed coat; let every falling piece sing out its darker note.\"",
                ShopkeeperReaction.EQUIP
            )
            return
        }
        if (save.quantumDust < option.quantumCost) {
            audio.playSfx(SfxType.EVIL_TAP)
            sayEvil(evilBrokeDialogue.random(), ShopkeeperReaction.SHORT)
            return
        }
        val newlyUnlocked = mutableListOf<String>()
        updateAndPersist {
            val themes = (it.ownedThemes + option.id).distinct()
            it.copy(
                quantumDust = it.quantumDust - option.quantumCost,
                ownedThemes = themes,
                theme = option.id,
                achievements = applyEvilShopAchievements(it, ownedThemes = themes, newlyUnlocked = newlyUnlocked)
            )
        }
        notifyUnlockedAchievements(newlyUnlocked)
        audio.playSfx(SfxType.EVIL_BUY)
        sayEvil(
            "* Shadows swirl around the ${option.displayName} skies.\n\n\"Cold blue ash changes hands beneath the crimson sky; bind this rift to every brick you drop from high.\"",
            ShopkeeperReaction.PURCHASE
        )
    }

    fun buyOrEquipEvilBlockSkin(option: BlockSkinOption) {
        if (!option.isEvilShop || !_saveState.value.evilShopUnlocked) return
        val save = _saveState.value
        if (option.id in save.ownedBlockSkins) {
            updateAndPersist { it.copy(blockSkin = option.id) }
            audio.playSfx(SfxType.EVIL_TAP)
            sayEvil(
                "* His grin widens over the forged cubes.\n\n\"Already woven into your shadowed coat; let every falling piece sing out its darker note.\"",
                ShopkeeperReaction.EQUIP
            )
            return
        }
        if (save.quantumDust < option.quantumCost) {
            audio.playSfx(SfxType.EVIL_TAP)
            sayEvil(evilBrokeDialogue.random(), ShopkeeperReaction.SHORT)
            return
        }
        val newlyUnlocked = mutableListOf<String>()
        updateAndPersist {
            val skins = (it.ownedBlockSkins + option.id).distinct()
            it.copy(
                quantumDust = it.quantumDust - option.quantumCost,
                ownedBlockSkins = skins,
                blockSkin = option.id,
                achievements = applyEvilShopAchievements(it, ownedBlockSkins = skins, newlyUnlocked = newlyUnlocked)
            )
        }
        notifyUnlockedAchievements(newlyUnlocked)
        audio.playSfx(SfxType.EVIL_BUY)
        if (option == BlockSkinOption.BlockOfCreation) {
            sayEvil(
                "* The ancient prism hums with boundless potential.\n\n\"The Block of Creation is yours. Visit Inventory under More to imprint your vision upon the stones.\"",
                ShopkeeperReaction.PURCHASE
            )
        } else {
            sayEvil(
                "* Obsidian sparks crackle over your ${option.displayName} stones.\n\n\"Cold blue ash changes hands beneath the crimson sky; bind this rift to every brick you drop from high.\"",
                ShopkeeperReaction.PURCHASE
            )
        }
    }

    fun setCustomBlockImage(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val context = getApplication<Application>()
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val original = BitmapFactory.decodeStream(stream)
                    if (original != null) {
                        val targetSize = 256
                        val scaled = Bitmap.createScaledBitmap(original, targetSize, targetSize, true)
                        val file = File(context.filesDir, "custom_block.png")
                        FileOutputStream(file).use { out ->
                            scaled.compress(Bitmap.CompressFormat.PNG, 95, out)
                        }
                        if (scaled !== original) {
                            original.recycle()
                        }
                        _customBlockBitmap.value = scaled.asImageBitmap()
                        updateAndPersist { it.copy(hasCustomBlockImage = true) }
                        notifyStatus("Block of Creation image updated!")
                    }
                }
            }.onFailure {
                notifyStatus("Could not load selected image.")
            }
        }
    }

    fun buyOrEquipEvilMusicTrack(track: GameplayMusicTrack) {
        if (!track.isEvilShop || !_saveState.value.evilShopUnlocked) return
        val save = _saveState.value
        if (track.id in save.ownedMusicTracks) {
            updateAndPersist { it.copy(musicTrack = track.id) }
            audio.playSfx(SfxType.EVIL_TAP)
            sayEvil(
                "* Dark strings answer beneath the counter.\n\n\"Already woven into your shadowed coat; let every falling piece sing out its darker note.\"",
                ShopkeeperReaction.EQUIP
            )
            return
        }
        if (save.quantumDust < track.quantumCost) {
            audio.playSfx(SfxType.EVIL_TAP)
            sayEvil(evilBrokeDialogue.random(), ShopkeeperReaction.SHORT)
            return
        }
        val newlyUnlocked = mutableListOf<String>()
        updateAndPersist {
            it.copy(
                quantumDust = it.quantumDust - track.quantumCost,
                ownedMusicTracks = (it.ownedMusicTracks + track.id).distinct(),
                musicTrack = track.id,
                achievements = applyEvilShopAchievements(it, newlyUnlocked = newlyUnlocked)
            )
        }
        notifyUnlockedAchievements(newlyUnlocked)
        audio.playSfx(SfxType.EVIL_BUY)
        sayEvil(
            "* Vinyl thunder ignites across the vault for ${track.label}.\n\n\"Cold blue ash changes hands beneath the crimson sky; bind this rift to every brick you drop from high.\"",
            ShopkeeperReaction.PURCHASE
        )
    }

    fun buyOrEquipEvilBlockSfxPack(option: BlockSfxPackOption) {
        if (!option.isEvilShop || !_saveState.value.evilShopUnlocked) return
        val save = _saveState.value
        if (option.id in save.ownedBlockSfxPacks) {
            updateAndPersist { it.copy(blockSfxPack = option.id) }
            audio.previewBlockSfxPack(option.id)
            sayEvil(
                "* The ${option.displayName} chimes answer cleanly.\n\n\"Already woven into your shadowed coat; let every falling piece sing out its darker note.\"",
                ShopkeeperReaction.EQUIP
            )
            return
        }
        if (save.quantumDust < option.quantumCost) {
            audio.playSfx(SfxType.EVIL_TAP)
            sayEvil(evilBrokeDialogue.random(), ShopkeeperReaction.SHORT)
            return
        }
        val newlyUnlocked = mutableListOf<String>()
        updateAndPersist {
            it.copy(
                quantumDust = it.quantumDust - option.quantumCost,
                ownedBlockSfxPacks = (it.ownedBlockSfxPacks + option.id).distinct(),
                blockSfxPack = option.id,
                achievements = applyEvilShopAchievements(it, newlyUnlocked = newlyUnlocked)
            )
        }
        notifyUnlockedAchievements(newlyUnlocked)
        audio.previewBlockSfxPack(option.id)
        sayEvil(
            "* Razor harmonics awaken across ${option.displayName}.\n\n\"Cold blue ash changes hands beneath the crimson sky; bind this rift to every brick you drop from high.\"",
            ShopkeeperReaction.PURCHASE
        )
    }

    fun buyOrEquipEvilClearFx(option: ClearFxOption) {
        if (!option.isEvilShop || !_saveState.value.evilShopUnlocked) return
        val save = _saveState.value
        if (option.id in save.ownedClearFx) {
            updateAndPersist { it.copy(clearFx = option.id) }
            audio.playSfx(SfxType.EVIL_TAP)
            sayEvil(
                "* He inclines his horned brow at ${option.displayName}.\n\n\"Already woven into your shadowed coat; let every falling piece sing out its darker note.\"",
                ShopkeeperReaction.EQUIP
            )
            return
        }
        if (save.quantumDust < option.quantumCost) {
            audio.playSfx(SfxType.EVIL_TAP)
            sayEvil(evilBrokeDialogue.random(), ShopkeeperReaction.SHORT)
            return
        }
        val newlyUnlocked = mutableListOf<String>()
        updateAndPersist {
            it.copy(
                quantumDust = it.quantumDust - option.quantumCost,
                ownedClearFx = (it.ownedClearFx + option.id).distinct(),
                clearFx = option.id,
                achievements = applyEvilShopAchievements(it, newlyUnlocked = newlyUnlocked)
            )
        }
        notifyUnlockedAchievements(newlyUnlocked)
        audio.playSfx(SfxType.EVIL_BUY)
        sayEvil(
            "* A rift snaps open around ${option.displayName}.\n\n\"Cold blue ash changes hands beneath the crimson sky; bind this rift to every brick you drop from high.\"",
            ShopkeeperReaction.PURCHASE
        )
    }

    fun buyOrEquipEvilGhostStyle(option: GhostStyleOption) {
        if (!option.isEvilShop || !_saveState.value.evilShopUnlocked) return
        val save = _saveState.value
        if (option.id in save.ownedGhostStyles) {
            updateAndPersist { it.copy(ghostStyle = option.id) }
            audio.playSfx(SfxType.EVIL_TAP)
            sayEvil(
                "* Phantom echoes ripple through ${option.displayName}.\n\n\"Already woven into your shadowed coat; let every falling piece sing out its darker note.\"",
                ShopkeeperReaction.EQUIP
            )
            return
        }
        if (save.quantumDust < option.quantumCost) {
            audio.playSfx(SfxType.EVIL_TAP)
            sayEvil(evilBrokeDialogue.random(), ShopkeeperReaction.SHORT)
            return
        }
        val newlyUnlocked = mutableListOf<String>()
        updateAndPersist {
            it.copy(
                quantumDust = it.quantumDust - option.quantumCost,
                ownedGhostStyles = (it.ownedGhostStyles + option.id).distinct(),
                ghostStyle = option.id,
                achievements = applyEvilShopAchievements(it, newlyUnlocked = newlyUnlocked)
            )
        }
        notifyUnlockedAchievements(newlyUnlocked)
        audio.playSfx(SfxType.EVIL_BUY)
        sayEvil(
            "* The hologram splits into ${option.displayName} shadows.\n\n\"Cold blue ash changes hands beneath the crimson sky; bind this rift to every brick you drop from high.\"",
            ShopkeeperReaction.PURCHASE
        )
    }

    private fun sayEvil(text: String, reaction: ShopkeeperReaction) {
        evilDialogueJob?.cancel()
        audio.stopEvilVoice()
        evilVoiceStartedForCurrentDialogue = false
        evilReactionCounter += 1
        val segments = parseDialogueSegments(text)
        _evilDialogueState.value = DialogueState(
            visible = true,
            fullText = text,
            displayedText = "",
            typing = true,
            isSpeaking = false,
            voiceAmplitude = 0f,
            reactionToken = evilReactionCounter,
            reactionType = reaction
        )
        evilDialogueJob = viewModelScope.launch {
            val sb = StringBuilder(text.length)
            for (seg in segments) {
                if (seg.isSpoken) {
                    val sfx = getEvilVoiceLineForText(seg.text)
                    val done = kotlinx.coroutines.CompletableDeferred<Unit>()
                    if (sfx != null) {
                        evilVoiceStartedForCurrentDialogue = true
                        audio.playEvilVoice(sfx) {
                            done.complete(Unit)
                        }
                    } else {
                        done.complete(Unit)
                    }
                    for (ch in seg.text) {
                        sb.append(ch)
                        _evilDialogueState.update { it.copy(displayedText = sb.toString()) }
                        delay(14L)
                    }
                    done.await()
                    if (seg !== segments.last()) {
                        delay(160L)
                    }
                } else {
                    for (ch in seg.text) {
                        sb.append(ch)
                        _evilDialogueState.update { it.copy(displayedText = sb.toString()) }
                        delay(11L)
                    }
                }
            }
            _evilDialogueState.update { it.copy(typing = false) }
        }
    }

    fun onEvilDialogueContinue() {
        val d = _evilDialogueState.value
        if (d.typing) {
            val shouldStartVoice = !evilVoiceStartedForCurrentDialogue
            evilDialogueJob?.cancel()
            _evilDialogueState.update { it.copy(displayedText = d.fullText, typing = false) }
            if (shouldStartVoice) {
                val sfx = getEvilVoiceLineForText(d.fullText)
                if (sfx != null) {
                    evilVoiceStartedForCurrentDialogue = true
                    audio.playEvilVoice(sfx)
                }
            }
        } else {
            dismissEvilDialogue()
        }
    }

    fun dismissEvilDialogue() {
        evilDialogueJob?.cancel()
        audio.stopEvilVoice()
        _evilDialogueState.value = DialogueState(visible = false, isSpeaking = false, voiceAmplitude = 0f)
    }

    private data class DialogueSegment(
        val text: String,
        val isSpoken: Boolean
    )

    private fun parseDialogueSegments(text: String): List<DialogueSegment> {
        val segments = mutableListOf<DialogueSegment>()
        var idx = 0
        while (idx < text.length) {
            val openQuote = text.indexOf('"', idx)
            if (openQuote == -1) {
                segments.add(DialogueSegment(text.substring(idx), isSpoken = false))
                break
            }
            if (openQuote > idx) {
                segments.add(DialogueSegment(text.substring(idx, openQuote), isSpoken = false))
            }
            val closeQuote = text.indexOf('"', openQuote + 1)
            if (closeQuote == -1) {
                segments.add(DialogueSegment(text.substring(openQuote), isSpoken = true))
                break
            }
            segments.add(DialogueSegment(text.substring(openQuote, closeQuote + 1), isSpoken = true))
            idx = closeQuote + 1
        }
        return segments
    }

    private fun getVoiceLineForText(text: String): SfxType? {
        return when {
            text.contains("Welcome.") -> SfxType.VOICE_WELCOME
            text.contains("Take your time.") -> SfxType.VOICE_TAKE_YOUR_TIME
            text.contains("See anything you like?") -> SfxType.VOICE_SEE_ANYTHING
            text.contains("Pleasure doing business.") -> SfxType.VOICE_PLEASURE
            text.contains("Already yours.") -> SfxType.VOICE_ALREADY_YOURS
            text.contains("...again?") -> SfxType.VOICE_AGAIN
            text.contains("I am still here.") -> SfxType.VOICE_STILL_HERE
            text.contains("You could actually buy something.") -> SfxType.VOICE_ACTUALLY_BUY
            text.contains("mmmmm richer") || text.contains("don't give credit") -> SfxType.VOICE_MMMM_RICHER
            text.contains("little short") -> SfxType.VOICE_LITTLE_SHORT
            text.contains("enough Stardust") -> SfxType.VOICE_NOT_ENOUGH
            else -> null
        }
    }

    private fun getEvilVoiceLineForText(text: String): SfxType? {
        return when {
            text.contains("Two glowing coals") -> SfxType.EVIL_RIDDLE_LOCKED_1
            text.contains("Three sixes wait") -> SfxType.EVIL_RIDDLE_LOCKED_2
            text.contains("What sleeps unseen") -> SfxType.EVIL_RIDDLE_LOCKED_3
            text.contains("scale tips light") -> SfxType.EVIL_RIDDLE_LOCKED_SHORT
            text.contains("Four sixes fell") -> SfxType.EVIL_RIDDLE_REVEAL
            text.contains("One road crawls slow") -> SfxType.EVIL_RIDDLE_GREET_1
            text.contains("Surrender soft brakes") -> SfxType.EVIL_RIDDLE_GREET_2
            text.contains("I bear his horns") -> SfxType.EVIL_RIDDLE_GREET_3
            text.contains("Spin a purple cross") -> SfxType.EVIL_RIDDLE_GREET_4
            text.contains("Poke the ember twice") -> SfxType.EVIL_RIDDLE_PEEVED_1
            text.contains("Noise without tribute") -> SfxType.EVIL_RIDDLE_PEEVED_2
            text.contains("Common starlight glitters") -> SfxType.EVIL_RIDDLE_BROKE_1
            text.contains("Empty hollow palms") -> SfxType.EVIL_RIDDLE_BROKE_2
            text.contains("Cold blue ash changes hands") -> SfxType.EVIL_RIDDLE_BUY
            text.contains("Already woven into") -> SfxType.EVIL_RIDDLE_EQUIP
            else -> null
        }
    }

    private fun detectShopkeeperAction(text: String): ShopkeeperAction {
        val lower = text.lowercase(Locale.US)
        return when {
            lower.contains("looks up from the counter") -> ShopkeeperAction.LOOKS_UP
            lower.contains("slowly looks up") -> ShopkeeperAction.SLOWLY_LOOKS_UP
            lower.contains("smiles") -> ShopkeeperAction.SMILES
            lower.contains("straightens") -> ShopkeeperAction.STRAIGHTENS_STAND
            lower.contains("watches you") -> ShopkeeperAction.WATCHES
            lower.contains("sighs") -> ShopkeeperAction.SIGHS
            lower.contains("looks at your stardust") -> ShopkeeperAction.LOOKS_AT_STARDUST
            lower.contains("checks the price") -> ShopkeeperAction.CHECKS_PRICE
            lower.contains("folds their arms") -> ShopkeeperAction.FOLDS_ARMS
            lower.contains("gestures toward") -> ShopkeeperAction.GESTURES_THEME
            lower.contains("hands over") -> ShopkeeperAction.HANDS_OVER_THEME
            else -> ShopkeeperAction.NONE
        }
    }

    private fun say(text: String, reaction: ShopkeeperReaction = ShopkeeperReaction.GREET) {
        dialogueJob?.cancel()
        // Immediately cut off any currently playing voice line on every click
        audio.stopShopkeeperVoice()
        voiceStartedForCurrentDialogue = false
        reactionCounter += 1

        val action = detectShopkeeperAction(text)
        val segments = parseDialogueSegments(text)

        _dialogueState.value = DialogueState(
            visible = true,
            fullText = text,
            displayedText = "",
            typing = true,
            isSpeaking = false,
            voiceAmplitude = 0f,
            reactionToken = reactionCounter,
            reactionType = reaction,
            activeAction = action,
            actionToken = reactionCounter
        )

        dialogueJob = viewModelScope.launch {
            val sb = StringBuilder(text.length)
            for (seg in segments) {
                if (seg.isSpoken) {
                    val sfx = getVoiceLineForText(seg.text)
                    val done = kotlinx.coroutines.CompletableDeferred<Unit>()
                    if (sfx != null) {
                        voiceStartedForCurrentDialogue = true
                        audio.playShopkeeperVoice(sfx) {
                            done.complete(Unit)
                        }
                    } else {
                        done.complete(Unit)
                    }

                    // Type the quoted spoken line while the voice plays
                    for (ch in seg.text) {
                        sb.append(ch)
                        _dialogueState.update { it.copy(displayedText = sb.toString()) }
                        delay(13L)
                    }

                    done.await()
                    if (seg !== segments.last()) {
                        delay(160L)
                    }
                } else {
                    // Narration (* lines): strictly silent, mouth closed, no voice audio
                    for (ch in seg.text) {
                        sb.append(ch)
                        _dialogueState.update { it.copy(displayedText = sb.toString()) }
                        delay(11L)
                    }
                }
            }
            _dialogueState.update { it.copy(typing = false) }
        }
    }

    fun onDialogueContinue() {
        val d = _dialogueState.value
        if (d.typing) {
            // Fast-finish typing on tap; if narration was skipped before speech began, start the voice now
            val shouldStartVoice = !voiceStartedForCurrentDialogue
            dialogueJob?.cancel()
            _dialogueState.update { it.copy(displayedText = d.fullText, typing = false) }
            if (shouldStartVoice) {
                val sfx = getVoiceLineForText(d.fullText)
                if (sfx != null) {
                    voiceStartedForCurrentDialogue = true
                    audio.playShopkeeperVoice(sfx)
                }
            }
        } else {
            dialogueJob?.cancel()
            audio.stopShopkeeperVoice()
            _dialogueState.value = DialogueState(visible = false, isSpeaking = false, voiceAmplitude = 0f)
        }
    }

    fun dismissDialogue() {
        dialogueJob?.cancel()
        audio.stopShopkeeperVoice()
        _dialogueState.value = DialogueState(visible = false, isSpeaking = false, voiceAmplitude = 0f)
    }

    // =========================================================
    // SETTINGS & SAVE EXPORT/IMPORT
    // =========================================================

    fun setMusicEnabled(enabled: Boolean) {
        updateAndPersist { it.copy(music = enabled) }
    }

    fun setSfxEnabled(enabled: Boolean) {
        updateAndPersist { it.copy(sfx = enabled) }
    }

    fun setMusicVolume(volume: Int) {
        updateAndPersist { it.copy(musicVolume = volume.coerceIn(0, 100)) }
    }

    fun setSfxVolume(volume: Int) {
        updateAndPersist { it.copy(sfxVolume = volume.coerceIn(0, 100)) }
    }

    fun setMusicTrack(trackId: String) {
        val save = _saveState.value
        if (trackId != GameplayMusicTrack.Auto.id && trackId !in save.ownedMusicTracks) {
            _statusMessage.tryEmit("Unlock this track in the Cosmic Shop!")
            return
        }
        updateAndPersist { it.copy(musicTrack = trackId) }
        audio.playSfx(SfxType.MENU)
    }

    fun toggleMute() {
        updateAndPersist { it.copy(muted = !it.muted) }
    }

    fun setThreeDBlocks(enabled: Boolean) {
        updateAndPersist { it.copy(threeD = enabled) }
    }

    fun setPhotoSensitivity(enabled: Boolean) {
        updateAndPersist { it.copy(photoSensitivity = enabled) }
    }

    fun buildExportSaveText(): String = SaveCodec.encodeSave(_saveState.value)

    fun importSaveText(raw: String) {
        val result = SaveCodec.decodeSave(raw, _saveState.value)
        result.onSuccess { imported ->
            updateAndPersist { imported }
            audio.playSfx(SfxType.LINE_CLEAR)
            _statusMessage.tryEmit("STARFALL save loaded successfully.")
        }.onFailure { err ->
            _statusMessage.tryEmit("Could not load save: ${err.message ?: "Invalid file."}")
        }
    }

    fun notifyStatus(message: String) {
        _statusMessage.tryEmit(message)
    }

    override fun onCleared() {
        gameLoopJob?.cancel()
        lockDelayJob?.cancel()
        badgeClearJob?.cancel()
        dialogueJob?.cancel()
        evilDialogueJob?.cancel()
        audio.release()
        super.onCleared()
    }
}
