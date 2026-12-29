package com.example.viewmodel

import android.app.Activity
import android.app.Application
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.MusicMode
import com.example.audio.SfxType
import com.example.audio.StarfallAudioEngine
import com.example.data.CloudSyncUiState
import com.example.data.PlayGamesCloudManager
import com.example.data.SaveCodec
import com.example.data.StarfallRepository
import com.example.game.BossEngine
import com.example.game.CutsceneBeat
import com.example.game.DialogueChain
import com.example.game.DialogueEngine
import com.example.game.DialogueEntry
import com.example.game.TetrisEngine
import com.example.model.AchievementDef
import com.example.model.ActivePiece
import com.example.model.BlockCreationOverride
import com.example.model.BlockCreationSlot
import com.example.model.BlockSfxPackOption
import com.example.model.BlockSkinOption
import com.example.model.BlockTextureOption
import com.example.model.BossId
import com.example.model.BossSessionState
import com.example.model.CharacterItemDef
import com.example.model.CharacterItemSlot
import com.example.model.ClearFxOption
import com.example.model.DialogueState
import com.example.model.EVIL_SHOP_REVEAL_COST
import com.example.model.GameMode
import com.example.model.GameSessionState
import com.example.model.GameplayMusicTrack
import com.example.model.GhostStyleOption
import com.example.model.HexColorUtils
import com.example.model.HighScoreEntry
import com.example.model.ParticleStyleOption
import com.example.model.PieceType
import com.example.model.PlayCategory
import com.example.model.PlayerModelConfig
import com.example.model.STARFALL_ACHIEVEMENTS
import com.example.model.STARFALL_STORY_LEVELS
import com.example.model.SaveData
import com.example.model.SecretLoreGates
import com.example.model.ShopkeeperAction
import com.example.model.ShopkeeperReaction
import com.example.model.StarfallCollectionDef
import com.example.model.StarfallThemeOption
import com.example.model.StoryLevelDef
import com.example.model.UiBorderOption
import com.example.model.UiButtonOption
import com.example.model.isItemOwnedForCreation
import kotlinx.coroutines.CompletableDeferred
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
import java.util.Locale

enum class CutsceneKind {
    RECONCILIATION,
    COMBINED_INTRO,
    CONVERGENCE_DEFEAT
}

data class ActiveCutsceneState(
    val kind: CutsceneKind,
    val beats: List<CutsceneBeat>,
    val stepIndex: Int = 0
)

class StarfallViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = StarfallRepository(application)
    val audio = StarfallAudioEngine(application)
    private val cloudManager = PlayGamesCloudManager(application)

    private val _saveState = MutableStateFlow(SaveData())
    val saveState: StateFlow<SaveData> = _saveState.asStateFlow()

    private val _customBlockBitmap = MutableStateFlow<ImageBitmap?>(null)
    val customBlockBitmap: StateFlow<ImageBitmap?> = _customBlockBitmap.asStateFlow()

    private val _creationImages = MutableStateFlow<Map<String, ImageBitmap>>(emptyMap())
    val creationImages: StateFlow<Map<String, ImageBitmap>> = _creationImages.asStateFlow()

    private val _gameState = MutableStateFlow(GameSessionState())
    val gameState: StateFlow<GameSessionState> = _gameState.asStateFlow()

    private val _dialogueState = MutableStateFlow(DialogueState())
    val dialogueState: StateFlow<DialogueState> = _dialogueState.asStateFlow()

    private val _evilDialogueState = MutableStateFlow(DialogueState())
    val evilDialogueState: StateFlow<DialogueState> = _evilDialogueState.asStateFlow()

    private val _combinedDialogueState = MutableStateFlow(DialogueState())
    val combinedDialogueState: StateFlow<DialogueState> = _combinedDialogueState.asStateFlow()

    private val _activeCutscene = MutableStateFlow<ActiveCutsceneState?>(null)
    val activeCutscene: StateFlow<ActiveCutsceneState?> = _activeCutscene.asStateFlow()

    val cloudSyncState: StateFlow<CloudSyncUiState> = cloudManager.uiState

    private val _statusMessage = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val statusMessage: SharedFlow<String> = _statusMessage.asSharedFlow()

    private val _achievementUnlocked = MutableSharedFlow<AchievementDef>(extraBufferCapacity = 16)
    val achievementUnlocked: SharedFlow<AchievementDef> = _achievementUnlocked.asSharedFlow()

    val previewingTrackId: StateFlow<String?> = audio.previewingTrackId

    private var gameLoopJob: Job? = null
    private var lockDelayJob: Job? = null
    private var bossTickJob: Job? = null
    private var badgeClearJob: Job? = null
    private var clearFlashJob: Job? = null
    private var dialogueJob: Job? = null
    private var evilDialogueJob: Job? = null
    private var combinedDialogueJob: Job? = null
    private var persistJob: Job? = null

    private var reactionCounter = 0
    private var evilReactionCounter = 0
    private var combinedReactionCounter = 0
    private var voiceStartedForCurrentDialogue = false
    private var evilVoiceStartedForCurrentDialogue = false

    private var activeCosmicChain: DialogueChain? = null
    private var activeEvilChain: DialogueChain? = null
    private var activeCombinedChain: DialogueChain? = null

    private val pieceBag = ArrayDeque<PieceType>()
    private var lastActionWasRotation = false
    private var lockResetCount = 0
    private var piecesLockedInRun = 0
    private var bossStrikeCount = 0
    private var isLockTimerActive = false
    private var lastRoute: String? = null
    private var combinedShopOpen = false
    private var cachedActivity: Activity? = null

    init {
        viewModelScope.launch {
            val loaded = repository.saveFlow.first()
            _saveState.value = loaded
            syncAudioSettings(loaded)
            loadCreationImages(loaded.creationOverrides)
        }
        viewModelScope.launch {
            audio.voiceAmplitude.collect { amp ->
                _dialogueState.update { it.copy(voiceAmplitude = amp) }
                if (combinedShopOpen) {
                    _combinedDialogueState.update { it.copy(voiceAmplitude = amp) }
                }
            }
        }
        viewModelScope.launch {
            audio.isVoicePlaying.collect { playing ->
                _dialogueState.update { it.copy(isSpeaking = playing) }
                if (combinedShopOpen) {
                    _combinedDialogueState.update { it.copy(isSpeaking = playing) }
                }
            }
        }
        viewModelScope.launch {
            audio.evilVoiceAmplitude.collect { amp ->
                _evilDialogueState.update { it.copy(voiceAmplitude = amp) }
                if (combinedShopOpen) {
                    _combinedDialogueState.update { it.copy(voiceAmplitude = amp) }
                }
            }
        }
        viewModelScope.launch {
            audio.isEvilVoicePlaying.collect { playing ->
                _evilDialogueState.update { it.copy(isSpeaking = playing) }
                if (combinedShopOpen) {
                    _combinedDialogueState.update { it.copy(isSpeaking = playing) }
                }
            }
        }
    }

    private fun loadCreationImages(overrides: Map<String, BlockCreationOverride>) {
        viewModelScope.launch(Dispatchers.IO) {
            val loaded = CustomImageStore.loadAll(getApplication(), overrides)
            _creationImages.value = loaded
            val legacyKey = BlockCreationOverride.buildKey(
                BlockCreationSlot.BLOCK_SKIN,
                BlockSkinOption.BlockOfCreation.id
            )
            _customBlockBitmap.value = loaded[legacyKey]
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

    private fun schedulePersist(snapshot: SaveData, debounceMs: Long = 0L) {
        persistJob?.cancel()
        persistJob = viewModelScope.launch {
            if (debounceMs > 0L) delay(debounceMs)
            repository.persist(snapshot)
        }
    }

    private fun updateAndPersist(
        markModified: Boolean = true,
        persistDebounceMs: Long = 0L,
        transform: (SaveData) -> SaveData
    ) {
        val prev = _saveState.value
        val raw = transform(prev)
        val updated = if (markModified) {
            raw.copy(
                lastModifiedMs = System.currentTimeMillis(),
                pendingCloudUpload = true
            )
        } else {
            raw
        }
        _saveState.value = updated
        val audioChanged = prev.music != updated.music ||
            prev.sfx != updated.sfx ||
            prev.muted != updated.muted ||
            prev.musicVolume != updated.musicVolume ||
            prev.sfxVolume != updated.sfxVolume ||
            prev.musicTrack != updated.musicTrack ||
            prev.blockSfxPack != updated.blockSfxPack ||
            prev.ownedMusicTracks != updated.ownedMusicTracks
        if (audioChanged) {
            syncAudioSettings(updated)
        }
        schedulePersist(updated, persistDebounceMs)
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
        var any = false
        for (key in keys) {
            val def = STARFALL_ACHIEVEMENTS.firstOrNull { it.key == key } ?: continue
            _achievementUnlocked.tryEmit(def)
            any = true
        }
        if (any) audio.playAchievementSfx()
    }

    private fun applyMutationResult(result: SaveMutationResult) {
        _saveState.value = result.nextSave.copy(
            lastModifiedMs = System.currentTimeMillis(),
            pendingCloudUpload = true
        )
        syncAudioSettings(_saveState.value)
        schedulePersist(_saveState.value)
        notifyUnlockedAchievements(result.newlyUnlockedAchievements)
        if (result.triggeredReconciliation) {
            _activeCutscene.value = ActiveCutsceneState(
                kind = CutsceneKind.RECONCILIATION,
                beats = DialogueEngine.reconciliationCutsceneBeats,
                stepIndex = 0
            )
            _statusMessage.tryEmit("Brothers Reconciled! Twin Star Emporium unlocked in Inventory!")
        }
    }

    fun playMenuSfx() {
        audio.playSfx(SfxType.MENU)
    }

    fun playGlitchEasterEggSfx() {
        audio.playSfx(SfxType.GLITCH_EASTER_EGG)
    }

    fun onLogoEasterEgg() {
        val (next, unlocked) = LoadoutAndShopReducer.grantGlitchedBundle(_saveState.value)
        val newlyUnlockedNow = unlocked.isNotEmpty()
        updateAndPersist { next }
        notifyUnlockedAchievements(unlocked)
        if (newlyUnlockedNow) {
            _statusMessage.tryEmit("Gl1tch3d bundle unlocked & equipped!")
        } else {
            _statusMessage.tryEmit("Gl1tch3d signal detected.")
        }
    }

    // =========================================================
    // MODE, STORY, BOSS RUSH & GAME LIFECYCLE
    // =========================================================

    private fun drawFromBag(): PieceType {
        if (pieceBag.isEmpty()) {
            pieceBag.addAll(TetrisEngine.nextBag())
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

    fun setPlayCategory(category: PlayCategory) {
        if (category == PlayCategory.BOSS_RUSH && !_saveState.value.bossRushUnlocked) {
            _statusMessage.tryEmit("Defeat The Convergence in Story Mode to unlock Boss Rush.")
            return
        }
        updateAndPersist { it.copy(playCategory = category.id) }
        audio.playSfx(SfxType.MENU)
    }

    fun resetStoryProgress() {
        updateAndPersist {
            it.copy(
                storyCurrentLevel = 1,
                storyHighestLevelCleared = 0,
                storyCharacterCreated = false,
                storyTutorialCompleted = false
            )
        }
        audio.playSfx(SfxType.MENU)
        _statusMessage.tryEmit("Story progress reset. Pilot creation and training required.")
    }

    fun completeStoryCharacterCreation(callsign: String, config: PlayerModelConfig) {
        val cleaned = callsign.trim().take(16)
        if (cleaned.isEmpty()) return
        val owned = _saveState.value.ownedCharacterItems
        val sanitized = config.copy(
            headId = config.headId.takeIf { it in owned } ?: "head_pilot",
            faceId = config.faceId.takeIf { it in owned } ?: "face_determined",
            hairId = config.hairId.takeIf { it in owned } ?: "hair_classic",
            outfitId = config.outfitId.takeIf { it in owned } ?: "outfit_cadet",
            accessoryId = config.accessoryId.takeIf { it in owned } ?: "acc_none",
            materialId = config.materialId.takeIf { it in owned } ?: "mat_matte",
            primaryColorHex = HexColorUtils.normalizeHex(config.primaryColorHex, "#8F68FF"),
            accentColorHex = HexColorUtils.normalizeHex(config.accentColorHex, "#FFE15B")
        )
        updateAndPersist {
            it.copy(
                pilotCallsign = cleaned,
                playerModel = sanitized,
                storyCharacterCreated = true
            )
        }
        audio.playSfx(SfxType.MENU)
        _statusMessage.tryEmit("Pilot $cleaned registered! Begin flight training.")
    }

    fun completeStoryTutorial() {
        updateAndPersist {
            it.copy(storyTutorialCompleted = true)
        }
        audio.playSfx(SfxType.LINE_CLEAR)
        _statusMessage.tryEmit("Flight training complete! Entering Chapter 1.")
    }

    private fun storyDefForLevel(level: Int): StoryLevelDef {
        val clamped = level.coerceIn(1, STARFALL_STORY_LEVELS.size)
        return STARFALL_STORY_LEVELS.first { it.level == clamped }
    }

    fun startGame(
        explicitMode: GameMode? = null,
        explicitCategory: PlayCategory? = null
    ) {
        gameLoopJob?.cancel()
        lockDelayJob?.cancel()
        bossTickJob?.cancel()
        badgeClearJob?.cancel()
        clearFlashJob?.cancel()
        audio.stopGameEndMusic()
        audio.playSfx(SfxType.MENU)

        val save = _saveState.value
        val mode = explicitMode ?: GameMode.fromId(save.gameMode)
        val requestedCategory = explicitCategory ?: PlayCategory.fromId(save.playCategory)
        val category = if (requestedCategory == PlayCategory.BOSS_RUSH && !save.bossRushUnlocked) {
            PlayCategory.FREE_PLAY
        } else {
            requestedCategory
        }

        if (save.gameMode != mode.id || save.playCategory != category.id) {
            updateAndPersist { it.copy(gameMode = mode.id, playCategory = category.id) }
        }

        pieceBag.clear()
        lastActionWasRotation = false
        lockResetCount = 0
        piecesLockedInRun = 0
        bossStrikeCount = 0
        isLockTimerActive = false

        val firstType = drawFromBag()
        val queue = fillNextQueue(emptyList())
        val firstPiece = ActivePiece(firstType)
        val nextPiece = ActivePiece(queue.first())

        val initialLevel: Int
        val chapterTitle: String
        val linesTarget: Int
        val bossState: BossSessionState

        when (category) {
            PlayCategory.FREE_PLAY -> {
                initialLevel = 1
                chapterTitle = ""
                linesTarget = 0
                bossState = BossSessionState()
                audio.setBossMusicContext(null, 1)
            }
            PlayCategory.STORY -> {
                val chapter = storyDefForLevel(save.storyCurrentLevel)
                initialLevel = chapter.level
                chapterTitle = chapter.chapterTitle
                linesTarget = chapter.linesToClear
                val boss = chapter.bossAfterLevel
                if (boss != null && chapter.level >= 15) {
                    bossState = BossEngine.createInitialState(boss)
                    audio.setBossMusicContext(boss, 1)
                } else {
                    bossState = BossSessionState()
                    audio.setBossMusicContext(null, 1)
                }
            }
            PlayCategory.BOSS_RUSH -> {
                val firstBoss = BossId.bossRushOrder.first()
                initialLevel = 10
                chapterTitle = "BOSS RUSH 1/${BossId.bossRushOrder.size}"
                linesTarget = 0
                bossState = BossEngine.createInitialState(
                    bossId = firstBoss,
                    playerHp = 100,
                    bossRushIndex = 0,
                    bossRushTotal = BossId.bossRushOrder.size,
                    bossRushElapsedMs = 0L
                )
                audio.setBossMusicContext(firstBoss, 1)
            }
        }

        _gameState.value = GameSessionState(
            board = GameSessionState.emptyBoard(),
            current = firstPiece,
            next = nextPiece,
            nextQueue = queue,
            holdPiece = null,
            holdUsedThisTurn = false,
            gameMode = mode,
            playCategory = category,
            score = 0,
            level = initialLevel,
            lines = 0,
            storyLinesInChapter = 0,
            storyLinesTarget = linesTarget,
            storyChapterTitle = chapterTitle,
            combo = 0,
            backToBack = false,
            lastActionBadge = null,
            quantumDustEarnedThisRun = 0,
            running = true,
            paused = false,
            gameOver = false,
            convergenceVictory = false,
            bossRushVictory = false,
            bossRushFinalRank = "",
            qualifiesForHighScore = false,
            scoreSubmitted = false,
            bossState = bossState
        )

        audio.setGameplayMusicActive(true)
        launchGameLoop()
        if (bossState.active) {
            launchBossTickLoop()
        }
    }

    fun exitToMenu() {
        gameLoopJob?.cancel()
        lockDelayJob?.cancel()
        bossTickJob?.cancel()
        badgeClearJob?.cancel()
        clearFlashJob?.cancel()
        isLockTimerActive = false
        audio.setBossMusicContext(null, 1)
        audio.stopGameEndMusic()
        audio.playSfx(SfxType.MENU)
        _gameState.update {
            it.copy(
                running = false,
                paused = false,
                gameOver = false,
                convergenceVictory = false,
                bossRushVictory = false
            )
        }
        audio.setMusicMode(MusicMode.MENU)
        maybeAutoSyncCloud()
    }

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
                if (combinedShopOpen && route == "inventory") {
                    audio.setMusicMode(MusicMode.COMBINED_SHOP)
                } else {
                    audio.setMusicMode(MusicMode.MENU)
                }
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
        if (persistJob?.isActive == true) {
            schedulePersist(_saveState.value)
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
        if (g.paused) resumeGame() else pauseGame(playSound = true)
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
        if (cur != null && TetrisEngine.collides(g.board, cur, 0, 1, g.bossState.hazardCells)) {
            scheduleLockDelay(g.gameMode, g.bossState.lockDelayHalved)
        }
    }

    private fun launchGameLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = viewModelScope.launch {
            while (true) {
                val g = _gameState.value
                if (!g.running || g.gameOver) break
                val intervalMs = TetrisEngine.dropIntervalMs(
                    level = g.level,
                    mode = g.gameMode,
                    gravityOverdrive = g.bossState.gravityOverdriveActive
                )
                delay(intervalMs)
                val latest = _gameState.value
                if (latest.running && !latest.paused && !latest.gameOver) {
                    applyGravityTick()
                }
            }
        }
    }

    private fun launchBossTickLoop() {
        bossTickJob?.cancel()
        bossTickJob = viewModelScope.launch {
            val tickMs = 100L
            while (true) {
                delay(tickMs)
                val g = _gameState.value
                if (!g.running || g.gameOver) break
                if (g.paused || !g.bossState.active) continue

                val res = BossEngine.tickTimer(
                    state = g.bossState,
                    deltaMs = tickMs,
                    board = g.board,
                    strikeCount = bossStrikeCount
                )
                val struck = res.nextBossState.attackCountdownMs > g.bossState.attackCountdownMs + 1000L
                if (struck) {
                    bossStrikeCount += 1
                    audio.playSfx(SfxType.EVIL_TAP)
                }
                if (res.playerDefeated) {
                    triggerGameOver(
                        finalBoard = res.nextBoard,
                        finalScore = g.score,
                        finalLevel = g.level,
                        finalLines = g.lines,
                        finalCombo = g.combo,
                        quantumEarned = g.quantumDustEarnedThisRun
                    )
                    break
                } else {
                    _gameState.update {
                        it.copy(
                            board = res.nextBoard,
                            bossState = res.nextBossState
                        )
                    }
                }
            }
        }
    }

    private fun scheduleLockDelay(mode: GameMode, halved: Boolean) {
        lockDelayJob?.cancel()
        isLockTimerActive = true
        val effectiveDelay = if (halved) (mode.lockDelayMs / 2L).coerceAtLeast(140L) else mode.lockDelayMs
        lockDelayJob = viewModelScope.launch {
            delay(effectiveDelay)
            val latest = _gameState.value
            val piece = latest.current
            if (latest.running && !latest.paused && !latest.gameOver && piece != null) {
                if (TetrisEngine.collides(latest.board, piece, 0, 1, latest.bossState.hazardCells)) {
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

    private fun onPieceManipulated(
        board: List<List<PieceType?>>,
        piece: ActivePiece,
        mode: GameMode,
        bossState: BossSessionState
    ) {
        val grounded = TetrisEngine.collides(board, piece, 0, 1, bossState.hazardCells)
        if (grounded) {
            if (!isLockTimerActive) {
                scheduleLockDelay(mode, bossState.lockDelayHalved)
            } else if (lockResetCount < mode.maxLockResets) {
                lockResetCount += 1
                scheduleLockDelay(mode, bossState.lockDelayHalved)
            }
        } else if (isLockTimerActive) {
            lockDelayJob?.cancel()
            isLockTimerActive = false
        }
    }

    // =========================================================
    // GAME CONTROLS (SRS VIA TetrisEngine)
    // =========================================================

    fun movePiece(dx: Int) {
        val g = _gameState.value
        if (!g.running || g.paused || g.gameOver) return
        val piece = g.current ?: return
        if (!TetrisEngine.collides(g.board, piece, dx, 0, g.bossState.hazardCells)) {
            val moved = piece.copy(x = piece.x + dx)
            lastActionWasRotation = false
            _gameState.update { it.copy(current = moved) }
            audio.playSfx(SfxType.MOVE)
            onPieceManipulated(g.board, moved, g.gameMode, g.bossState)
        }
    }

    fun rotatePiece(clockwise: Boolean = true) {
        val g = _gameState.value
        if (!g.running || g.paused || g.gameOver) return
        val piece = g.current ?: return
        val result = TetrisEngine.tryRotate(g.board, piece, clockwise, g.bossState.hazardCells) ?: return
        lastActionWasRotation = result.second
        _gameState.update { it.copy(current = result.first) }
        audio.playSfx(SfxType.ROTATE)
        onPieceManipulated(g.board, result.first, g.gameMode, g.bossState)
    }

    fun holdPiece() {
        val g = _gameState.value
        if (!g.running || g.paused || g.gameOver || g.holdUsedThisTurn) return
        if (g.bossState.holdLockedByBoss) {
            showActionBadge("HOLD SEALED!")
            return
        }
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
            if (TetrisEngine.collides(g.board, nextSpawn, 0, 0, g.bossState.hazardCells)) {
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
            if (TetrisEngine.collides(g.board, swapped, 0, 0, g.bossState.hazardCells)) {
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
        if (!g.running || g.paused || g.gameOver || !g.gameMode.allowSoftDrop) return
        val piece = g.current ?: return
        if (!TetrisEngine.collides(g.board, piece, 0, 1, g.bossState.hazardCells)) {
            val moved = piece.copy(y = piece.y + 1)
            lastActionWasRotation = false
            _gameState.update { it.copy(current = moved, score = it.score + 1) }
            if (TetrisEngine.collides(g.board, moved, 0, 1, g.bossState.hazardCells)) {
                if (!isLockTimerActive) scheduleLockDelay(g.gameMode, g.bossState.lockDelayHalved)
            } else if (isLockTimerActive) {
                lockDelayJob?.cancel()
                isLockTimerActive = false
            }
        } else if (!isLockTimerActive) {
            scheduleLockDelay(g.gameMode, g.bossState.lockDelayHalved)
        }
    }

    private fun applyGravityTick() {
        val g = _gameState.value
        if (!g.running || g.paused || g.gameOver) return
        val piece = g.current ?: return
        if (!TetrisEngine.collides(g.board, piece, 0, 1, g.bossState.hazardCells)) {
            val moved = piece.copy(y = piece.y + 1)
            lastActionWasRotation = false
            _gameState.update { it.copy(current = moved) }
            if (TetrisEngine.collides(g.board, moved, 0, 1, g.bossState.hazardCells)) {
                if (!isLockTimerActive) scheduleLockDelay(g.gameMode, g.bossState.lockDelayHalved)
            } else if (isLockTimerActive) {
                lockDelayJob?.cancel()
                isLockTimerActive = false
            }
        } else if (!isLockTimerActive) {
            scheduleLockDelay(g.gameMode, g.bossState.lockDelayHalved)
        }
    }

    fun hardDrop() {
        val g = _gameState.value
        if (!g.running || g.paused || g.gameOver) return
        val piece = g.current ?: return
        lockDelayJob?.cancel()
        isLockTimerActive = false
        val ghostY = TetrisEngine.computeGhostY(g.board, piece, g.bossState.hazardCells)
        val distance = (ghostY - piece.y).coerceAtLeast(0)
        val landed = piece.copy(y = ghostY)
        if (distance > 0) lastActionWasRotation = false
        audio.playSfx(SfxType.DROP)
        lockPiece(g, landed, addedScore = distance * 2)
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

        val outcome = TetrisEngine.lockAndEvaluate(
            board = state.board,
            piece = piece,
            level = state.level,
            combo = state.combo,
            backToBack = state.backToBack,
            lastActionWasRotation = lastActionWasRotation,
            mode = state.gameMode,
            hazardCells = state.bossState.hazardCells
        )
        lastActionWasRotation = false

        val cleared = outcome.linesCleared
        if (cleared > 0) audio.playSfx(SfxType.LINE_CLEAR)

        val extraQuantum = if (state.gameMode.earnsQuantumDust && piecesLockedInRun % 4 == 0) 1 else 0
        var totalStardustEarned = outcome.stardustEarned
        var totalQuantumEarned = outcome.quantumDustEarned + extraQuantum
        val newScore = state.score + addedScore + outcome.pointsAwarded
        val newLines = state.lines + cleared
        val newLevel = if (state.playCategory == PlayCategory.FREE_PLAY) {
            1 + (newLines / 10)
        } else {
            state.level
        }
        val newTotalQdRun = state.quantumDustEarnedThisRun + totalQuantumEarned

        var nextBossState = state.bossState.copy(hazardCells = outcome.remainingHazards)
        var nextStoryLines = state.storyLinesInChapter
        var nextStoryTarget = state.storyLinesTarget
        var nextStoryTitle = state.storyChapterTitle
        var nextBoard = outcome.nextBoard
        var bossDefeatedThisLock: BossId? = null
        var nextEffectiveLevel = newLevel

        val newlyUnlocked = mutableListOf<String>()

        if (state.bossState.active && (cleared > 0 || outcome.isTSpin)) {
            val prevPhase = state.bossState.phase
            nextBossState = BossEngine.applyDamageToBoss(nextBossState, outcome)
            val boss = nextBossState.bossId
            if (boss != null && nextBossState.phase != prevPhase) {
                audio.setBossMusicContext(boss, nextBossState.phase)
            }
            if (boss != null && nextBossState.bossHp <= 0) {
                bossDefeatedThisLock = boss
                totalStardustEarned += boss.stardustReward
                totalQuantumEarned += boss.quantumReward
                audio.playAchievementSfx()
            }
        } else if (state.playCategory == PlayCategory.STORY && !state.bossState.active) {
            nextStoryLines += cleared
            if (nextStoryLines >= nextStoryTarget && nextStoryTarget > 0) {
                val curChapter = storyDefForLevel(state.level)
                val bossForChapter = curChapter.bossAfterLevel
                if (bossForChapter != null) {
                    bossStrikeCount = 0
                    nextBossState = BossEngine.createInitialState(bossForChapter)
                    audio.setBossMusicContext(bossForChapter, 1)
                    showActionBadge("${bossForChapter.title} APPEARS!")
                    launchBossTickLoop()
                } else {
                    val nextLvl = (state.level + 1).coerceAtMost(STARFALL_STORY_LEVELS.size)
                    val nextChapter = storyDefForLevel(nextLvl)
                    nextEffectiveLevel = nextLvl
                    nextStoryLines = 0
                    nextStoryTarget = nextChapter.linesToClear
                    nextStoryTitle = nextChapter.chapterTitle
                    updateAndPersist { save ->
                        val ach = save.achievements.toMutableMap()
                        val newLevel = maxOf(save.storyCurrentLevel, nextLvl)
                        if (newLevel >= 5) unlockAchievementIfNeeded(ach, "storyChapter5", newlyUnlocked)
                        if (newLevel >= 10) unlockAchievementIfNeeded(ach, "storyChapter10", newlyUnlocked)
                        if (newLevel >= 15) unlockAchievementIfNeeded(ach, "storyChapter15", newlyUnlocked)
                        save.copy(
                            storyCurrentLevel = newLevel,
                            storyHighestLevelCleared = maxOf(save.storyHighestLevelCleared, state.level),
                            achievements = ach
                        )
                    }
                    showActionBadge("CHAPTER $nextLvl!")
                }
            }
        }

        // Handle boss defeat transitions
        if (bossDefeatedThisLock != null) {
            val defeated = bossDefeatedThisLock
            updateAndPersist { save ->
                val ach = save.achievements.toMutableMap()
                unlockAchievementIfNeeded(ach, "storyFirstBoss", newlyUnlocked)
                val defeatedList = (save.defeatedBossIds + defeated.id).distinct()
                if (defeated == BossId.CONVERGENCE && state.playCategory == PlayCategory.STORY) {
                    unlockAchievementIfNeeded(ach, "convergenceDefeated", newlyUnlocked)
                    unlockAchievementIfNeeded(ach, "storyChapter15", newlyUnlocked)
                }
                if (defeatedList.size >= 3) {
                    unlockAchievementIfNeeded(ach, "bossDefeatThree", newlyUnlocked)
                }
                if (state.bossState.playerHp >= state.bossState.playerMaxHp) {
                    unlockAchievementIfNeeded(ach, "flawlessBoss", newlyUnlocked)
                }
                save.copy(
                    stardust = save.stardust + totalStardustEarned,
                    quantumDust = save.quantumDust + totalQuantumEarned,
                    defeatedBossIds = defeatedList,
                    convergenceDefeated = save.convergenceDefeated || defeated == BossId.CONVERGENCE,
                    bossRushUnlocked = save.bossRushUnlocked || defeated == BossId.CONVERGENCE,
                    storyHighestLevelCleared = if (state.playCategory == PlayCategory.STORY) {
                        maxOf(save.storyHighestLevelCleared, state.level)
                    } else save.storyHighestLevelCleared,
                    achievements = ach
                )
            }

            if (state.playCategory == PlayCategory.BOSS_RUSH) {
                val nextIndex = state.bossState.bossRushIndex + 1
                if (nextIndex >= BossId.bossRushOrder.size) {
                    val elapsedMs = state.bossState.bossRushElapsedMs
                    val rank = computeBossRushRank(elapsedMs)
                    updateAndPersist { save ->
                        val ach = save.achievements.toMutableMap()
                        unlockAchievementIfNeeded(ach, "bossRushChampion", newlyUnlocked)
                        val betterTime = save.bossRushBestTimeMs == 0L || elapsedMs < save.bossRushBestTimeMs
                        save.copy(
                            bossRushBestTimeMs = if (betterTime) elapsedMs else save.bossRushBestTimeMs,
                            bossRushBestRank = if (betterTime || save.bossRushBestRank.isBlank()) rank else save.bossRushBestRank,
                            bossRushClears = save.bossRushClears + 1,
                            achievements = ach
                        )
                    }
                    notifyUnlockedAchievements(newlyUnlocked)
                    stopRunForVictory(
                        finalBoard = nextBoard,
                        finalScore = newScore,
                        finalLevel = nextEffectiveLevel,
                        finalLines = newLines,
                        finalCombo = outcome.nextCombo,
                        quantumEarned = newTotalQdRun + defeated.quantumReward,
                        convergenceVictory = false,
                        bossRushVictory = true,
                        bossRushFinalRank = rank
                    )
                    return
                } else {
                    val nextBoss = BossId.bossRushOrder[nextIndex]
                    bossStrikeCount = 0
                    nextBossState = BossEngine.createInitialState(
                        bossId = nextBoss,
                        playerHp = (state.bossState.playerHp + 25).coerceAtMost(100),
                        bossRushIndex = nextIndex,
                        bossRushTotal = BossId.bossRushOrder.size,
                        bossRushElapsedMs = state.bossState.bossRushElapsedMs
                    ).copy(bossDefeatedBanner = "${defeated.title} DEFEATED!")
                    nextStoryTitle = "BOSS RUSH ${nextIndex + 1}/${BossId.bossRushOrder.size}"
                    nextBoard = GameSessionState.emptyBoard()
                    audio.setBossMusicContext(nextBoss, 1)
                    showActionBadge("${nextBoss.title}!")
                }
            } else if (defeated == BossId.CONVERGENCE && state.playCategory == PlayCategory.STORY) {
                notifyUnlockedAchievements(newlyUnlocked)
                _activeCutscene.value = ActiveCutsceneState(
                    kind = CutsceneKind.CONVERGENCE_DEFEAT,
                    beats = DialogueEngine.convergenceDefeatBeats,
                    stepIndex = 0
                )
                stopRunForVictory(
                    finalBoard = nextBoard,
                    finalScore = newScore,
                    finalLevel = nextEffectiveLevel,
                    finalLines = newLines,
                    finalCombo = outcome.nextCombo,
                    quantumEarned = newTotalQdRun + defeated.quantumReward,
                    convergenceVictory = true,
                    bossRushVictory = false,
                    bossRushFinalRank = ""
                )
                return
            } else {
                // Regular story boss defeated -> advance chapter
                bossTickJob?.cancel()
                val nextLvl = (state.level + 1).coerceAtMost(STARFALL_STORY_LEVELS.size)
                val nextChapter = storyDefForLevel(nextLvl)
                nextEffectiveLevel = nextLvl
                nextStoryLines = 0
                nextStoryTarget = nextChapter.linesToClear
                nextStoryTitle = nextChapter.chapterTitle
                nextBossState = BossSessionState(bossDefeatedBanner = "${defeated.title} DEFEATED!")
                audio.setBossMusicContext(null, 1)
                updateAndPersist { save ->
                    save.copy(storyCurrentLevel = maxOf(save.storyCurrentLevel, nextLvl))
                }
                showActionBadge("CHAPTER $nextLvl!")
            }
        }

        // Standard achievements & currency persistence (if not already persisted by boss defeat branch)
        val isDifficultClear = cleared > 0 && (cleared == 4 || outcome.isTSpin)
        val addStardust = if (bossDefeatedThisLock == null) totalStardustEarned else 0
        val addQuantum = if (bossDefeatedThisLock == null) totalQuantumEarned else 0
        updateAndPersist { save ->
            val totalLines = save.totalLines + cleared
            val bestCombo = maxOf(save.bestCombo, outcome.nextCombo)
            val newQuantumDust = save.quantumDust + addQuantum
            val ach = save.achievements.toMutableMap()
            if (cleared == 4) unlockAchievementIfNeeded(ach, "tetris", newlyUnlocked)
            if (outcome.isTSpin) unlockAchievementIfNeeded(ach, "tSpin", newlyUnlocked)
            if (isDifficultClear && state.backToBack) unlockAchievementIfNeeded(ach, "backToBack", newlyUnlocked)
            if (totalLines >= 1) unlockAchievementIfNeeded(ach, "firstLine", newlyUnlocked)
            if (totalLines >= 100) unlockAchievementIfNeeded(ach, "lines100", newlyUnlocked)
            if (outcome.nextCombo >= 5) unlockAchievementIfNeeded(ach, "combo5", newlyUnlocked)
            if (outcome.nextCombo >= 10) unlockAchievementIfNeeded(ach, "combo10", newlyUnlocked)
            if (nextEffectiveLevel >= 10) unlockAchievementIfNeeded(ach, "level10", newlyUnlocked)
            if (newScore >= 10000) unlockAchievementIfNeeded(ach, "score10k", newlyUnlocked)
            if (newScore >= 50000) unlockAchievementIfNeeded(ach, "score50k", newlyUnlocked)
            if (state.gameMode == GameMode.VETERAN) unlockAchievementIfNeeded(ach, "veteranPlayer", newlyUnlocked)
            if (newQuantumDust >= 50) unlockAchievementIfNeeded(ach, "quantumCollector", newlyUnlocked)
            save.copy(
                totalLines = totalLines,
                bestCombo = bestCombo,
                stardust = save.stardust + addStardust,
                quantumDust = newQuantumDust,
                achievements = ach
            )
        }
        notifyUnlockedAchievements(newlyUnlocked)

        val queue = fillNextQueue(state.nextQueue)
        val nextType = queue.first()
        val upcomingQueue = fillNextQueue(queue.drop(1))
        val nextSpawn = ActivePiece(nextType)

        if (TetrisEngine.collides(nextBoard, nextSpawn, 0, 0, nextBossState.hazardCells)) {
            triggerGameOver(nextBoard, newScore, nextEffectiveLevel, newLines, outcome.nextCombo, newTotalQdRun)
        } else {
            _gameState.value = state.copy(
                board = nextBoard,
                current = nextSpawn,
                next = ActivePiece(upcomingQueue.first()),
                nextQueue = upcomingQueue,
                holdUsedThisTurn = false,
                score = newScore,
                level = nextEffectiveLevel,
                lines = newLines,
                storyLinesInChapter = nextStoryLines,
                storyLinesTarget = nextStoryTarget,
                storyChapterTitle = nextStoryTitle,
                combo = outcome.nextCombo,
                backToBack = outcome.nextBackToBack,
                quantumDustEarnedThisRun = newTotalQdRun,
                lastClearedRows = if (cleared > 0) outcome.clearedRowIndices else emptyList(),
                bossState = nextBossState
            )
            if (outcome.badgeText != null && bossDefeatedThisLock == null) {
                showActionBadge(outcome.badgeText)
            }
            if (cleared > 0) {
                clearFlashJob?.cancel()
                clearFlashJob = viewModelScope.launch {
                    delay(360L)
                    _gameState.update { it.copy(lastClearedRows = emptyList()) }
                }
            }
        }
    }

    private fun computeBossRushRank(elapsedMs: Long): String = when {
        elapsedMs <= 180_000L -> "S"
        elapsedMs <= 300_000L -> "A"
        elapsedMs <= 420_000L -> "B"
        else -> "C"
    }

    private fun stopRunForVictory(
        finalBoard: List<List<PieceType?>>,
        finalScore: Int,
        finalLevel: Int,
        finalLines: Int,
        finalCombo: Int,
        quantumEarned: Int,
        convergenceVictory: Boolean,
        bossRushVictory: Boolean,
        bossRushFinalRank: String
    ) {
        gameLoopJob?.cancel()
        lockDelayJob?.cancel()
        bossTickJob?.cancel()
        isLockTimerActive = false
        audio.setBossMusicContext(null, 1)
        audio.pauseMusic()

        val qualifies = qualifiesForHighScore(finalScore, _saveState.value.highscores)
        updateAndPersist { save ->
            save.copy(highScore = maxOf(save.highScore, finalScore))
        }
        _gameState.update {
            it.copy(
                board = finalBoard,
                current = null,
                next = null,
                nextQueue = emptyList(),
                holdPiece = null,
                score = finalScore,
                level = finalLevel,
                lines = finalLines,
                combo = finalCombo,
                quantumDustEarnedThisRun = quantumEarned,
                running = false,
                paused = false,
                gameOver = true,
                convergenceVictory = convergenceVictory,
                bossRushVictory = bossRushVictory,
                bossRushFinalRank = bossRushFinalRank,
                qualifiesForHighScore = qualifies,
                scoreSubmitted = false,
                bossState = it.bossState.copy(active = false)
            )
        }
        maybeAutoSyncCloud()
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
        bossTickJob?.cancel()
        isLockTimerActive = false
        audio.setBossMusicContext(null, 1)
        audio.playSfx(SfxType.GAME_OVER)
        audio.playGameEndMusic()

        val currentSave = _saveState.value
        val mode = _gameState.value.gameMode
        val cat = _gameState.value.playCategory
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
            playCategory = cat,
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
        maybeAutoSyncCloud()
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
    // COSMIC SHOP (STARDUST)
    // =========================================================

    private fun handleCosmicPurchaseResult(res: SaveMutationResult, displayName: String) {
        when (res.outcome) {
            PurchaseOutcome.EQUIPPED_ALREADY_OWNED -> {
                applyMutationResult(res)
                audio.playSfx(SfxType.MENU)
                val (entry, hist) = DialogueEngine.selectNonRepeating(
                    DialogueEngine.cosmicEquips,
                    _saveState.value.cosmicDialogueHistory
                )
                updateAndPersist(markModified = false) { it.copy(cosmicDialogueHistory = hist) }
                sayEntry(entry.copy(text = "* Equipped $displayName.\n\n\"${entry.text}\""), isEvil = false, isCombined = false)
            }
            PurchaseOutcome.PURCHASED -> {
                applyMutationResult(res)
                audio.playSfx(SfxType.LINE_CLEAR)
                val (entry, hist) = DialogueEngine.selectNonRepeating(
                    DialogueEngine.cosmicPurchases,
                    _saveState.value.cosmicDialogueHistory
                )
                updateAndPersist(markModified = false) { it.copy(cosmicDialogueHistory = hist) }
                sayEntry(entry.copy(text = "* Claimed $displayName.\n\n\"${entry.text}\""), isEvil = false, isCombined = false)
            }
            PurchaseOutcome.INSUFFICIENT_FUNDS -> {
                audio.playSfx(SfxType.MENU)
                val (entry, hist) = DialogueEngine.selectNonRepeating(
                    DialogueEngine.cosmicShort,
                    _saveState.value.cosmicDialogueHistory
                )
                updateAndPersist(markModified = false) { it.copy(cosmicDialogueHistory = hist) }
                sayEntry(entry, isEvil = false, isCombined = false)
            }
            PurchaseOutcome.INVALID -> Unit
        }
    }

    fun buyOrEquipTheme(option: StarfallThemeOption) {
        val res = LoadoutAndShopReducer.purchaseCosmicOrEquip(
            save = _saveState.value,
            id = option.id,
            cost = option.cost,
            ownedList = _saveState.value.ownedThemes,
            withEquipped = { it.copy(theme = option.id) },
            withPurchased = { s, owned, ach -> s.copy(ownedThemes = owned, theme = option.id, achievements = ach) }
        )
        handleCosmicPurchaseResult(res, option.displayName)
    }

    fun buyOrEquipBlockSkin(option: BlockSkinOption) {
        val res = LoadoutAndShopReducer.purchaseCosmicOrEquip(
            save = _saveState.value,
            id = option.id,
            cost = option.cost,
            ownedList = _saveState.value.ownedBlockSkins,
            withEquipped = { it.copy(blockSkin = option.id) },
            withPurchased = { s, owned, ach -> s.copy(ownedBlockSkins = owned, blockSkin = option.id, achievements = ach) }
        )
        handleCosmicPurchaseResult(res, option.displayName)
    }

    fun buyOrEquipBlockTexture(option: BlockTextureOption) {
        val res = LoadoutAndShopReducer.purchaseCosmicOrEquip(
            save = _saveState.value,
            id = option.id,
            cost = option.cost,
            ownedList = _saveState.value.ownedBlockTextures,
            withEquipped = { it.copy(blockTexture = option.id) },
            withPurchased = { s, owned, ach -> s.copy(ownedBlockTextures = owned, blockTexture = option.id, achievements = ach) }
        )
        handleCosmicPurchaseResult(res, option.displayName)
    }

    fun buyOrEquipParticleStyle(option: ParticleStyleOption) {
        val res = LoadoutAndShopReducer.purchaseCosmicOrEquip(
            save = _saveState.value,
            id = option.id,
            cost = option.cost,
            ownedList = _saveState.value.ownedParticleStyles,
            withEquipped = { it.copy(particleStyle = option.id) },
            withPurchased = { s, owned, ach -> s.copy(ownedParticleStyles = owned, particleStyle = option.id, achievements = ach) }
        )
        handleCosmicPurchaseResult(res, option.displayName)
    }

    fun buyOrEquipBorderStyle(option: UiBorderOption) {
        val res = LoadoutAndShopReducer.purchaseCosmicOrEquip(
            save = _saveState.value,
            id = option.id,
            cost = option.cost,
            ownedList = _saveState.value.ownedBorderStyles,
            withEquipped = { it.copy(borderStyle = option.id) },
            withPurchased = { s, owned, ach -> s.copy(ownedBorderStyles = owned, borderStyle = option.id, achievements = ach) }
        )
        handleCosmicPurchaseResult(res, option.displayName)
    }

    fun buyOrEquipButtonStyle(option: UiButtonOption) {
        val res = LoadoutAndShopReducer.purchaseCosmicOrEquip(
            save = _saveState.value,
            id = option.id,
            cost = option.cost,
            ownedList = _saveState.value.ownedButtonStyles,
            withEquipped = { it.copy(buttonStyle = option.id) },
            withPurchased = { s, owned, ach -> s.copy(ownedButtonStyles = owned, buttonStyle = option.id, achievements = ach) }
        )
        handleCosmicPurchaseResult(res, option.displayName)
    }

    fun buyOrEquipMusicTrack(track: GameplayMusicTrack) {
        if (track == GameplayMusicTrack.Auto) return
        val res = LoadoutAndShopReducer.purchaseCosmicOrEquip(
            save = _saveState.value,
            id = track.id,
            cost = track.cost,
            ownedList = _saveState.value.ownedMusicTracks,
            withEquipped = { it.copy(musicTrack = track.id) },
            withPurchased = { s, owned, ach -> s.copy(ownedMusicTracks = owned, musicTrack = track.id, achievements = ach) }
        )
        handleCosmicPurchaseResult(res, track.label)
    }

    fun buyOrEquipBlockSfxPack(option: BlockSfxPackOption) {
        val res = LoadoutAndShopReducer.purchaseCosmicOrEquip(
            save = _saveState.value,
            id = option.id,
            cost = option.cost,
            ownedList = _saveState.value.ownedBlockSfxPacks,
            withEquipped = { it.copy(blockSfxPack = option.id) },
            withPurchased = { s, owned, ach -> s.copy(ownedBlockSfxPacks = owned, blockSfxPack = option.id, achievements = ach) }
        )
        handleCosmicPurchaseResult(res, option.displayName)
        if (res.outcome != PurchaseOutcome.INSUFFICIENT_FUNDS) audio.previewBlockSfxPack(option.id)
    }

    fun buyOrEquipClearFx(option: ClearFxOption) {
        val res = LoadoutAndShopReducer.purchaseCosmicOrEquip(
            save = _saveState.value,
            id = option.id,
            cost = option.cost,
            ownedList = _saveState.value.ownedClearFx,
            withEquipped = { it.copy(clearFx = option.id) },
            withPurchased = { s, owned, ach -> s.copy(ownedClearFx = owned, clearFx = option.id, achievements = ach) }
        )
        handleCosmicPurchaseResult(res, option.displayName)
    }

    fun buyOrEquipGhostStyle(option: GhostStyleOption) {
        val res = LoadoutAndShopReducer.purchaseCosmicOrEquip(
            save = _saveState.value,
            id = option.id,
            cost = option.cost,
            ownedList = _saveState.value.ownedGhostStyles,
            withEquipped = { it.copy(ghostStyle = option.id) },
            withPurchased = { s, owned, ach -> s.copy(ownedGhostStyles = owned, ghostStyle = option.id, achievements = ach) }
        )
        handleCosmicPurchaseResult(res, option.displayName)
    }

    fun buyOrEquipCharacterItem(item: CharacterItemDef) {
        val res = LoadoutAndShopReducer.purchaseCosmicOrEquip(
            save = _saveState.value,
            id = item.id,
            cost = item.cost,
            ownedList = _saveState.value.ownedCharacterItems,
            withEquipped = { it.copy(playerModel = equipCharSlot(it.playerModel, item)) },
            withPurchased = { s, owned, ach ->
                s.copy(
                    ownedCharacterItems = owned,
                    playerModel = equipCharSlot(s.playerModel, item),
                    achievements = ach
                )
            }
        )
        handleCosmicPurchaseResult(res, item.displayName)
    }

    private fun equipCharSlot(cfg: PlayerModelConfig, item: CharacterItemDef): PlayerModelConfig = when (item.slot) {
        CharacterItemSlot.HEAD -> cfg.copy(headId = item.id)
        CharacterItemSlot.FACE -> cfg.copy(faceId = item.id)
        CharacterItemSlot.HAIR -> cfg.copy(hairId = item.id)
        CharacterItemSlot.OUTFIT -> cfg.copy(outfitId = item.id)
        CharacterItemSlot.ACCESSORY -> cfg.copy(accessoryId = item.id)
        CharacterItemSlot.MATERIAL -> cfg.copy(materialId = item.id)
    }

    fun previewShopMusic(trackId: String) = audio.previewShopMusic(trackId)
    fun stopMusicPreview() = audio.stopMusicPreview()
    fun previewBlockSfxPack(packId: String) = audio.previewBlockSfxPack(packId)

    // =========================================================
    // DARK VAULT (QUANTUM DUST)
    // =========================================================

    private fun handleEvilPurchaseResult(res: SaveMutationResult, displayName: String, isCreationRelic: Boolean = false) {
        when (res.outcome) {
            PurchaseOutcome.EQUIPPED_ALREADY_OWNED -> {
                applyMutationResult(res)
                audio.playSfx(SfxType.EVIL_TAP)
                val (entry, hist) = DialogueEngine.selectNonRepeating(
                    DialogueEngine.evilEquips,
                    _saveState.value.evilDialogueHistory
                )
                updateAndPersist(markModified = false) { it.copy(evilDialogueHistory = hist) }
                sayEntry(entry.copy(text = "* Equipped $displayName.\n\n\"${entry.text}\""), isEvil = true, isCombined = false)
            }
            PurchaseOutcome.PURCHASED -> {
                applyMutationResult(res)
                audio.playSfx(SfxType.EVIL_BUY)
                if (isCreationRelic) {
                    sayEntry(
                        DialogueEntry(
                            "ev_creation",
                            "* The ancient prism hums with boundless potential.\n\n\"The Block of Creation is yours. Open Inventory to shape any owned item.\"",
                            ShopkeeperReaction.PURCHASE,
                            ShopkeeperAction.HANDS_OVER_THEME,
                            SfxType.EVIL_RIDDLE_BUY
                        ),
                        isEvil = true,
                        isCombined = false
                    )
                } else {
                    val (entry, hist) = DialogueEngine.selectNonRepeating(
                        DialogueEngine.evilPurchases,
                        _saveState.value.evilDialogueHistory
                    )
                    updateAndPersist(markModified = false) { it.copy(evilDialogueHistory = hist) }
                    sayEntry(entry.copy(text = "* Sealed $displayName.\n\n\"${entry.text}\""), isEvil = true, isCombined = false)
                }
            }
            PurchaseOutcome.INSUFFICIENT_FUNDS -> {
                audio.playSfx(SfxType.EVIL_TAP)
                val (entry, hist) = DialogueEngine.selectNonRepeating(
                    DialogueEngine.evilShort,
                    _saveState.value.evilDialogueHistory
                )
                updateAndPersist(markModified = false) { it.copy(evilDialogueHistory = hist) }
                sayEntry(entry, isEvil = true, isCombined = false)
            }
            PurchaseOutcome.INVALID -> Unit
        }
    }

    fun unlockEvilShop() {
        val save = _saveState.value
        if (save.evilShopUnlocked) return
        if (save.stardust < EVIL_SHOP_REVEAL_COST) {
            audio.playSfx(SfxType.EVIL_TAP)
            sayEntry(
                DialogueEntry(
                    "ev_locked_short",
                    "* Glowing eyes narrow in the pitch-black void.\n\n\"Return with $EVIL_SHOP_REVEAL_COST Stardust to shatter the veil.\"",
                    ShopkeeperReaction.SHORT,
                    ShopkeeperAction.WATCHES,
                    SfxType.EVIL_RIDDLE_LOCKED_SHORT
                ),
                isEvil = true,
                isCombined = false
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
        sayEntry(
            DialogueEntry(
                "ev_reveal",
                "* The obsidian veil shatters around his cracked glasses.\n\n\"Welcome to the Dark Vault, pilot.\"",
                ShopkeeperReaction.PURCHASE,
                ShopkeeperAction.LOOKS_UP,
                SfxType.EVIL_RIDDLE_REVEAL
            ),
            isEvil = true,
            isCombined = false
        )
    }

    fun buyOrEquipEvilTheme(option: StarfallThemeOption) {
        if (!option.isEvilShop) return
        val res = LoadoutAndShopReducer.purchaseEvilOrEquip(
            save = _saveState.value,
            id = option.id,
            quantumCost = option.quantumCost,
            ownedList = _saveState.value.ownedThemes,
            withEquipped = { it.copy(theme = option.id) },
            withPurchased = { s, owned, ach -> s.copy(ownedThemes = owned, theme = option.id, achievements = ach) }
        )
        handleEvilPurchaseResult(res, option.displayName)
    }

    fun buyOrEquipEvilBlockSkin(option: BlockSkinOption) {
        if (!option.isEvilShop) return
        val res = LoadoutAndShopReducer.purchaseEvilOrEquip(
            save = _saveState.value,
            id = option.id,
            quantumCost = option.quantumCost,
            ownedList = _saveState.value.ownedBlockSkins,
            withEquipped = { it.copy(blockSkin = option.id) },
            withPurchased = { s, owned, ach -> s.copy(ownedBlockSkins = owned, blockSkin = option.id, achievements = ach) }
        )
        handleEvilPurchaseResult(res, option.displayName, isCreationRelic = option == BlockSkinOption.BlockOfCreation)
    }

    fun buyOrEquipEvilBlockTexture(option: BlockTextureOption) {
        if (!option.isEvilShop) return
        val res = LoadoutAndShopReducer.purchaseEvilOrEquip(
            save = _saveState.value,
            id = option.id,
            quantumCost = option.quantumCost,
            ownedList = _saveState.value.ownedBlockTextures,
            withEquipped = { it.copy(blockTexture = option.id) },
            withPurchased = { s, owned, ach -> s.copy(ownedBlockTextures = owned, blockTexture = option.id, achievements = ach) }
        )
        handleEvilPurchaseResult(res, option.displayName)
    }

    fun buyOrEquipEvilParticleStyle(option: ParticleStyleOption) {
        if (!option.isEvilShop) return
        val res = LoadoutAndShopReducer.purchaseEvilOrEquip(
            save = _saveState.value,
            id = option.id,
            quantumCost = option.quantumCost,
            ownedList = _saveState.value.ownedParticleStyles,
            withEquipped = { it.copy(particleStyle = option.id) },
            withPurchased = { s, owned, ach -> s.copy(ownedParticleStyles = owned, particleStyle = option.id, achievements = ach) }
        )
        handleEvilPurchaseResult(res, option.displayName)
    }

    fun buyOrEquipEvilBorderStyle(option: UiBorderOption) {
        if (!option.isEvilShop) return
        val res = LoadoutAndShopReducer.purchaseEvilOrEquip(
            save = _saveState.value,
            id = option.id,
            quantumCost = option.quantumCost,
            ownedList = _saveState.value.ownedBorderStyles,
            withEquipped = { it.copy(borderStyle = option.id) },
            withPurchased = { s, owned, ach -> s.copy(ownedBorderStyles = owned, borderStyle = option.id, achievements = ach) }
        )
        handleEvilPurchaseResult(res, option.displayName)
    }

    fun buyOrEquipEvilButtonStyle(option: UiButtonOption) {
        if (!option.isEvilShop) return
        val res = LoadoutAndShopReducer.purchaseEvilOrEquip(
            save = _saveState.value,
            id = option.id,
            quantumCost = option.quantumCost,
            ownedList = _saveState.value.ownedButtonStyles,
            withEquipped = { it.copy(buttonStyle = option.id) },
            withPurchased = { s, owned, ach -> s.copy(ownedButtonStyles = owned, buttonStyle = option.id, achievements = ach) }
        )
        handleEvilPurchaseResult(res, option.displayName)
    }

    fun buyOrEquipEvilMusicTrack(track: GameplayMusicTrack) {
        if (!track.isEvilShop) return
        val res = LoadoutAndShopReducer.purchaseEvilOrEquip(
            save = _saveState.value,
            id = track.id,
            quantumCost = track.quantumCost,
            ownedList = _saveState.value.ownedMusicTracks,
            withEquipped = { it.copy(musicTrack = track.id) },
            withPurchased = { s, owned, ach -> s.copy(ownedMusicTracks = owned, musicTrack = track.id, achievements = ach) }
        )
        handleEvilPurchaseResult(res, track.label)
    }

    fun buyOrEquipEvilBlockSfxPack(option: BlockSfxPackOption) {
        if (!option.isEvilShop) return
        val res = LoadoutAndShopReducer.purchaseEvilOrEquip(
            save = _saveState.value,
            id = option.id,
            quantumCost = option.quantumCost,
            ownedList = _saveState.value.ownedBlockSfxPacks,
            withEquipped = { it.copy(blockSfxPack = option.id) },
            withPurchased = { s, owned, ach -> s.copy(ownedBlockSfxPacks = owned, blockSfxPack = option.id, achievements = ach) }
        )
        handleEvilPurchaseResult(res, option.displayName)
        if (res.outcome != PurchaseOutcome.INSUFFICIENT_FUNDS) audio.previewBlockSfxPack(option.id)
    }

    fun buyOrEquipEvilClearFx(option: ClearFxOption) {
        if (!option.isEvilShop) return
        val res = LoadoutAndShopReducer.purchaseEvilOrEquip(
            save = _saveState.value,
            id = option.id,
            quantumCost = option.quantumCost,
            ownedList = _saveState.value.ownedClearFx,
            withEquipped = { it.copy(clearFx = option.id) },
            withPurchased = { s, owned, ach -> s.copy(ownedClearFx = owned, clearFx = option.id, achievements = ach) }
        )
        handleEvilPurchaseResult(res, option.displayName)
    }

    fun buyOrEquipEvilGhostStyle(option: GhostStyleOption) {
        if (!option.isEvilShop) return
        val res = LoadoutAndShopReducer.purchaseEvilOrEquip(
            save = _saveState.value,
            id = option.id,
            quantumCost = option.quantumCost,
            ownedList = _saveState.value.ownedGhostStyles,
            withEquipped = { it.copy(ghostStyle = option.id) },
            withPurchased = { s, owned, ach -> s.copy(ownedGhostStyles = owned, ghostStyle = option.id, achievements = ach) }
        )
        handleEvilPurchaseResult(res, option.displayName)
    }

    fun buyOrEquipEvilCharacterItem(item: CharacterItemDef) {
        if (!item.isEvilShop) return
        val res = LoadoutAndShopReducer.purchaseEvilOrEquip(
            save = _saveState.value,
            id = item.id,
            quantumCost = item.quantumCost,
            ownedList = _saveState.value.ownedCharacterItems,
            withEquipped = { it.copy(playerModel = equipCharSlot(it.playerModel, item)) },
            withPurchased = { s, owned, ach ->
                s.copy(
                    ownedCharacterItems = owned,
                    playerModel = equipCharSlot(s.playerModel, item),
                    achievements = ach
                )
            }
        )
        handleEvilPurchaseResult(res, item.displayName)
    }

    // =========================================================
    // TWIN STAR EMPORIUM (COMBINED SHOP AFTER RECONCILIATION)
    // =========================================================

    private fun handleCombinedPurchaseResult(res: SaveMutationResult, displayName: String) {
        when (res.outcome) {
            PurchaseOutcome.EQUIPPED_ALREADY_OWNED -> {
                applyMutationResult(res)
                audio.playSfx(SfxType.MENU)
                sayEntry(
                    DialogueEntry("cb_eq", "Both Twins: \"$displayName is active!\"", ShopkeeperReaction.EQUIP, ShopkeeperAction.SMILES),
                    isEvil = false,
                    isCombined = true
                )
            }
            PurchaseOutcome.PURCHASED -> {
                applyMutationResult(res)
                audio.playSfx(SfxType.LINE_CLEAR)
                sayEntry(
                    DialogueEntry("cb_buy", "Both Twins: \"Forged together—$displayName is yours!\"", ShopkeeperReaction.PURCHASE, ShopkeeperAction.HANDS_OVER_THEME, SfxType.VOICE_PLEASURE),
                    isEvil = false,
                    isCombined = true
                )
            }
            PurchaseOutcome.INSUFFICIENT_FUNDS -> {
                audio.playSfx(SfxType.EVIL_TAP)
                sayEntry(
                    DialogueEntry("cb_short", "Vault: \"Dual wares ask for both Stardust and Quantum Dust.\"", ShopkeeperReaction.SHORT, ShopkeeperAction.CHECKS_PRICE),
                    isEvil = false,
                    isCombined = true
                )
            }
            PurchaseOutcome.INVALID -> Unit
        }
    }

    fun buyOrEquipCombinedTheme(option: StarfallThemeOption) {
        val res = LoadoutAndShopReducer.purchaseCombinedOrEquip(
            _saveState.value, option.id, option.cost, option.quantumCost, _saveState.value.ownedThemes,
            withEquipped = { it.copy(theme = option.id) },
            withPurchased = { s, owned, ach -> s.copy(ownedThemes = owned, theme = option.id, achievements = ach) }
        )
        handleCombinedPurchaseResult(res, option.displayName)
    }

    fun buyOrEquipCombinedSkin(option: BlockSkinOption) {
        val res = LoadoutAndShopReducer.purchaseCombinedOrEquip(
            _saveState.value, option.id, option.cost, option.quantumCost, _saveState.value.ownedBlockSkins,
            withEquipped = { it.copy(blockSkin = option.id) },
            withPurchased = { s, owned, ach -> s.copy(ownedBlockSkins = owned, blockSkin = option.id, achievements = ach) }
        )
        handleCombinedPurchaseResult(res, option.displayName)
    }

    fun buyOrEquipCombinedTexture(option: BlockTextureOption) {
        val res = LoadoutAndShopReducer.purchaseCombinedOrEquip(
            _saveState.value, option.id, option.cost, option.quantumCost, _saveState.value.ownedBlockTextures,
            withEquipped = { it.copy(blockTexture = option.id) },
            withPurchased = { s, owned, ach -> s.copy(ownedBlockTextures = owned, blockTexture = option.id, achievements = ach) }
        )
        handleCombinedPurchaseResult(res, option.displayName)
    }

    fun buyOrEquipCombinedParticle(option: ParticleStyleOption) {
        val res = LoadoutAndShopReducer.purchaseCombinedOrEquip(
            _saveState.value, option.id, option.cost, option.quantumCost, _saveState.value.ownedParticleStyles,
            withEquipped = { it.copy(particleStyle = option.id) },
            withPurchased = { s, owned, ach -> s.copy(ownedParticleStyles = owned, particleStyle = option.id, achievements = ach) }
        )
        handleCombinedPurchaseResult(res, option.displayName)
    }

    fun buyOrEquipCombinedBorder(option: UiBorderOption) {
        val res = LoadoutAndShopReducer.purchaseCombinedOrEquip(
            _saveState.value, option.id, option.cost, option.quantumCost, _saveState.value.ownedBorderStyles,
            withEquipped = { it.copy(borderStyle = option.id) },
            withPurchased = { s, owned, ach -> s.copy(ownedBorderStyles = owned, borderStyle = option.id, achievements = ach) }
        )
        handleCombinedPurchaseResult(res, option.displayName)
    }

    fun buyOrEquipCombinedButton(option: UiButtonOption) {
        val res = LoadoutAndShopReducer.purchaseCombinedOrEquip(
            _saveState.value, option.id, option.cost, option.quantumCost, _saveState.value.ownedButtonStyles,
            withEquipped = { it.copy(buttonStyle = option.id) },
            withPurchased = { s, owned, ach -> s.copy(ownedButtonStyles = owned, buttonStyle = option.id, achievements = ach) }
        )
        handleCombinedPurchaseResult(res, option.displayName)
    }

    fun buyOrEquipCombinedClearFx(option: ClearFxOption) {
        val res = LoadoutAndShopReducer.purchaseCombinedOrEquip(
            _saveState.value, option.id, option.cost, option.quantumCost, _saveState.value.ownedClearFx,
            withEquipped = { it.copy(clearFx = option.id) },
            withPurchased = { s, owned, ach -> s.copy(ownedClearFx = owned, clearFx = option.id, achievements = ach) }
        )
        handleCombinedPurchaseResult(res, option.displayName)
    }

    fun buyOrEquipCombinedGhost(option: GhostStyleOption) {
        val res = LoadoutAndShopReducer.purchaseCombinedOrEquip(
            _saveState.value, option.id, option.cost, option.quantumCost, _saveState.value.ownedGhostStyles,
            withEquipped = { it.copy(ghostStyle = option.id) },
            withPurchased = { s, owned, ach -> s.copy(ownedGhostStyles = owned, ghostStyle = option.id, achievements = ach) }
        )
        handleCombinedPurchaseResult(res, option.displayName)
    }

    fun buyOrEquipCombinedCharacter(item: CharacterItemDef) {
        val res = LoadoutAndShopReducer.purchaseCombinedOrEquip(
            _saveState.value, item.id, item.cost, item.quantumCost, _saveState.value.ownedCharacterItems,
            withEquipped = { it.copy(playerModel = equipCharSlot(it.playerModel, item)) },
            withPurchased = { s, owned, ach ->
                s.copy(ownedCharacterItems = owned, playerModel = equipCharSlot(s.playerModel, item), achievements = ach)
            }
        )
        handleCombinedPurchaseResult(res, item.displayName)
    }

    fun onOpenCombinedShop() {
        combinedShopOpen = true
        audio.setMusicMode(MusicMode.COMBINED_SHOP)
        val save = _saveState.value
        if (save.brothersReconciled && !save.combinedShopIntroSeen) {
            updateAndPersist { it.copy(combinedShopIntroSeen = true) }
            _activeCutscene.value = ActiveCutsceneState(
                kind = CutsceneKind.COMBINED_INTRO,
                beats = DialogueEngine.combinedShopIntroBeats,
                stepIndex = 0
            )
        }
        val (entry, hist) = DialogueEngine.selectNonRepeating(
            DialogueEngine.combinedGreetings,
            save.combinedDialogueHistory
        )
        updateAndPersist(markModified = false) { it.copy(combinedDialogueHistory = hist) }
        sayEntry(entry, isEvil = false, isCombined = true)
    }

    fun onCloseCombinedShop() {
        combinedShopOpen = false
        combinedDialogueJob?.cancel()
        audio.stopShopkeeperVoice()
        _combinedDialogueState.value = DialogueState(visible = false)
        onScreenChanged(lastRoute)
    }

    // =========================================================
    // INVENTORY, COLLECTIONS, CREATION STUDIO & PLAYER MODEL
    // =========================================================

    fun equipOwnedTheme(option: StarfallThemeOption) {
        if (option.id !in _saveState.value.ownedThemes) return
        updateAndPersist { it.copy(theme = option.id, activeCollectionId = null) }
        audio.playSfx(if (option.isEvilShop) SfxType.EVIL_TAP else SfxType.MENU)
    }

    fun equipOwnedBlockSkin(option: BlockSkinOption) {
        if (option.id !in _saveState.value.ownedBlockSkins) return
        updateAndPersist { it.copy(blockSkin = option.id, activeCollectionId = null) }
        audio.playSfx(if (option.isEvilShop) SfxType.EVIL_TAP else SfxType.MENU)
    }

    fun equipOwnedBlockTexture(option: BlockTextureOption) {
        if (option.id !in _saveState.value.ownedBlockTextures) return
        updateAndPersist { it.copy(blockTexture = option.id, activeCollectionId = null) }
        audio.playSfx(if (option.isEvilShop) SfxType.EVIL_TAP else SfxType.MENU)
    }

    fun equipOwnedParticleStyle(option: ParticleStyleOption) {
        if (option.id !in _saveState.value.ownedParticleStyles) return
        updateAndPersist { it.copy(particleStyle = option.id, activeCollectionId = null) }
        audio.playSfx(if (option.isEvilShop) SfxType.EVIL_TAP else SfxType.MENU)
    }

    fun equipOwnedBorderStyle(option: UiBorderOption) {
        if (option.id !in _saveState.value.ownedBorderStyles) return
        updateAndPersist { it.copy(borderStyle = option.id, activeCollectionId = null) }
        audio.playSfx(if (option.isEvilShop) SfxType.EVIL_TAP else SfxType.MENU)
    }

    fun equipOwnedButtonStyle(option: UiButtonOption) {
        if (option.id !in _saveState.value.ownedButtonStyles) return
        updateAndPersist { it.copy(buttonStyle = option.id, activeCollectionId = null) }
        audio.playSfx(if (option.isEvilShop) SfxType.EVIL_TAP else SfxType.MENU)
    }

    fun equipOwnedMusicTrack(track: GameplayMusicTrack) {
        if (track != GameplayMusicTrack.Auto && track.id !in _saveState.value.ownedMusicTracks) return
        updateAndPersist { it.copy(musicTrack = track.id, activeCollectionId = null) }
        audio.playSfx(SfxType.MENU)
    }

    fun equipOwnedBlockSfxPack(option: BlockSfxPackOption) {
        if (option.id !in _saveState.value.ownedBlockSfxPacks) return
        updateAndPersist { it.copy(blockSfxPack = option.id, activeCollectionId = null) }
        audio.previewBlockSfxPack(option.id)
    }

    fun equipOwnedClearFx(option: ClearFxOption) {
        if (option.id !in _saveState.value.ownedClearFx) return
        updateAndPersist { it.copy(clearFx = option.id, activeCollectionId = null) }
        audio.playSfx(if (option.isEvilShop) SfxType.EVIL_TAP else SfxType.MENU)
    }

    fun equipOwnedGhostStyle(option: GhostStyleOption) {
        if (option.id !in _saveState.value.ownedGhostStyles) return
        updateAndPersist { it.copy(ghostStyle = option.id, activeCollectionId = null) }
        audio.playSfx(if (option.isEvilShop) SfxType.EVIL_TAP else SfxType.MENU)
    }

    fun equipOwnedCharacterItem(item: CharacterItemDef) {
        if (item.id !in _saveState.value.ownedCharacterItems) return
        updateAndPersist { it.copy(playerModel = equipCharSlot(it.playerModel, item), activeCollectionId = null) }
        audio.playSfx(if (item.isEvilShop) SfxType.EVIL_TAP else SfxType.MENU)
    }

    fun equipCollection(col: StarfallCollectionDef) {
        val res = LoadoutAndShopReducer.equipCollection(_saveState.value, col)
        if (res.outcome != PurchaseOutcome.INVALID) {
            applyMutationResult(res)
            audio.playSfx(SfxType.LINE_CLEAR)
            _statusMessage.tryEmit("Equipped ${col.title} collection!")
        }
    }

    fun unequipCollection() {
        updateAndPersist { LoadoutAndShopReducer.unequipCollection(it) }
        audio.playSfx(SfxType.MENU)
        _statusMessage.tryEmit("Restored previous loadout.")
    }

    fun applyCreationOverride(
        slot: BlockCreationSlot,
        itemId: String,
        hexColor: String?,
        useCustomImage: Boolean,
        imageScale: Float
    ) {
        val res = LoadoutAndShopReducer.applyCreationOverride(
            _saveState.value, slot, itemId, hexColor, useCustomImage, imageScale
        )
        if (res.outcome == PurchaseOutcome.INVALID) {
            _statusMessage.tryEmit("Only owned items can be customized.")
            return
        }
        applyMutationResult(res)
        _statusMessage.tryEmit("Creation saved for ${slot.displayName}!")
    }

    fun importCreationImage(slot: BlockCreationSlot, itemId: String, uri: Uri) {
        if (!_saveState.value.isItemOwnedForCreation(slot, itemId)) {
            _statusMessage.tryEmit("Purchase this item first before applying a custom image.")
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val bmp = CustomImageStore.saveImageFromUri(getApplication(), slot, itemId, uri)
                if (bmp != null) {
                    val key = BlockCreationOverride.buildKey(slot, itemId)
                    _creationImages.update { it + (key to bmp) }
                    if (slot == BlockCreationSlot.BLOCK_SKIN && itemId == BlockSkinOption.BlockOfCreation.id) {
                        _customBlockBitmap.value = bmp
                    }
                    val existing = _saveState.value.creationOverrides[key]
                    applyCreationOverride(
                        slot = slot,
                        itemId = itemId,
                        hexColor = existing?.customColorHex,
                        useCustomImage = true,
                        imageScale = existing?.imageScale ?: 1f
                    )
                    _statusMessage.tryEmit("Custom image applied!")
                } else {
                    _statusMessage.tryEmit("Could not decode image.")
                }
            }.onFailure {
                _statusMessage.tryEmit("Could not import image.")
            }
        }
    }

    fun setCustomBlockImage(uri: Uri) {
        importCreationImage(BlockCreationSlot.BLOCK_SKIN, BlockSkinOption.BlockOfCreation.id, uri)
    }

    fun restoreCreationDefault(slot: BlockCreationSlot, itemId: String) {
        updateAndPersist { LoadoutAndShopReducer.restoreCreationDefault(it, slot, itemId) }
        _statusMessage.tryEmit("Restored default appearance.")
    }

    fun updatePlayerModelColors(
        primaryHex: String? = null,
        accentHex: String? = null
    ) {
        updateAndPersist { save ->
            val cur = save.playerModel
            save.copy(
                playerModel = cur.copy(
                    primaryColorHex = primaryHex?.let { HexColorUtils.normalizeHex(it, cur.primaryColorHex) } ?: cur.primaryColorHex,
                    accentColorHex = accentHex?.let { HexColorUtils.normalizeHex(it, cur.accentColorHex) } ?: cur.accentColorHex
                )
            )
        }
    }

    fun resetPlayerModelSlot(slot: CharacterItemSlot) {
        updateAndPersist { LoadoutAndShopReducer.resetPlayerModelSlot(it, slot) }
        audio.playSfx(SfxType.MENU)
    }

    fun resetPlayerModelAll() {
        updateAndPersist { it.copy(playerModel = PlayerModelConfig()) }
        audio.playSfx(SfxType.MENU)
        _statusMessage.tryEmit("Character appearance reset.")
    }

    // =========================================================
    // DIALOGUE CHAINS & CUTSCENES
    // =========================================================

    fun tapShopkeeper() {
        val currentClicks = _saveState.value.shopkeeperClicks + 1
        val newlyUnlocked = mutableListOf<String>()
        updateAndPersist { save ->
            val ach = save.achievements.toMutableMap()
            if (currentClicks >= 25) unlockAchievementIfNeeded(ach, "shopPester", newlyUnlocked)
            save.copy(shopkeeperClicks = currentClicks, achievements = ach)
        }
        notifyUnlockedAchievements(newlyUnlocked)
        val pool = if (currentClicks >= 25) DialogueEngine.cosmicPeeved else DialogueEngine.cosmicGreetings
        val (entry, hist) = DialogueEngine.selectNonRepeating(pool, _saveState.value.cosmicDialogueHistory)
        updateAndPersist(markModified = false) { it.copy(cosmicDialogueHistory = hist) }
        sayEntry(entry, isEvil = false, isCombined = false)
    }

    fun tapEvilShopkeeper() {
        val save = _saveState.value
        val clicks = save.evilShopClicks + 1
        updateAndPersist { it.copy(evilShopClicks = clicks) }
        audio.playSfx(SfxType.EVIL_TAP)
        if (!save.evilShopUnlocked) {
            sayEntry(
                DialogueEntry(
                    "ev_locked_$clicks",
                    "* Two glowing coals stare out from endless night.\n\n\"Gather $EVIL_SHOP_REVEAL_COST Stardust to shatter my seal.\"",
                    ShopkeeperReaction.GREET,
                    ShopkeeperAction.WATCHES,
                    SfxType.EVIL_RIDDLE_LOCKED_1
                ),
                isEvil = true,
                isCombined = false
            )
            return
        }
        val pool = if (clicks >= 10 && clicks % 3 == 0) DialogueEngine.evilPeeved else DialogueEngine.evilGreetings
        val (entry, hist) = DialogueEngine.selectNonRepeating(pool, save.evilDialogueHistory)
        updateAndPersist(markModified = false) { it.copy(evilDialogueHistory = hist) }
        sayEntry(entry, isEvil = true, isCombined = false)
    }

    fun tapCombinedShopkeepers() {
        val (entry, hist) = DialogueEngine.selectNonRepeating(
            DialogueEngine.combinedGreetings,
            _saveState.value.combinedDialogueHistory
        )
        updateAndPersist(markModified = false) { it.copy(combinedDialogueHistory = hist) }
        sayEntry(entry, isEvil = false, isCombined = true)
    }

    fun startCosmicSecretDialogue() {
        if (!SecretLoreGates.canAccessCosmicSecretLore(_saveState.value)) return
        activeCosmicChain = DialogueEngine.cosmicSecretChain
        playChainStep(DialogueEngine.cosmicSecretChain, 0, isEvil = false, isCombined = false)
    }

    fun startVaultSecretDialogue() {
        if (!SecretLoreGates.canAccessVaultSecretLore(_saveState.value)) return
        activeEvilChain = DialogueEngine.vaultSecretChain
        playChainStep(DialogueEngine.vaultSecretChain, 0, isEvil = true, isCombined = false)
    }

    fun startCombinedSecretDialogue() {
        if (!SecretLoreGates.canAccessTwinSecretLore(_saveState.value)) return
        activeCombinedChain = DialogueEngine.twinSecretChain
        playChainStep(DialogueEngine.twinSecretChain, 0, isEvil = false, isCombined = true)
    }

    private fun playChainStep(chain: DialogueChain, step: Int, isEvil: Boolean, isCombined: Boolean) {
        val entry = chain.lines.getOrNull(step) ?: return
        sayEntry(
            entry = entry,
            isEvil = isEvil,
            isCombined = isCombined,
            chainId = chain.chainId,
            chainStepIndex = step,
            chainTotalSteps = chain.lines.size,
            speakerLabel = chain.speakerLabel
        )
    }

    private fun sayEntry(
        entry: DialogueEntry,
        isEvil: Boolean,
        isCombined: Boolean,
        chainId: String? = null,
        chainStepIndex: Int = 0,
        chainTotalSteps: Int = 0,
        speakerLabel: String? = null
    ) {
        val targetState = when {
            isCombined -> _combinedDialogueState
            isEvil -> _evilDialogueState
            else -> _dialogueState
        }
        val token = when {
            isCombined -> ++combinedReactionCounter
            isEvil -> ++evilReactionCounter
            else -> ++reactionCounter
        }

        if (isCombined) combinedDialogueJob?.cancel()
        else if (isEvil) evilDialogueJob?.cancel()
        else dialogueJob?.cancel()

        if (isEvil) audio.stopEvilVoice() else audio.stopShopkeeperVoice()
        if (isEvil) evilVoiceStartedForCurrentDialogue = false else voiceStartedForCurrentDialogue = false

        val text = entry.text
        targetState.value = DialogueState(
            visible = true,
            fullText = text,
            displayedText = "",
            typing = true,
            isSpeaking = false,
            voiceAmplitude = 0f,
            reactionToken = token,
            reactionType = entry.reaction,
            activeAction = entry.action,
            actionToken = token,
            activeChainId = chainId,
            chainStepIndex = chainStepIndex,
            chainTotalSteps = chainTotalSteps,
            speakerLabel = speakerLabel ?: if (isCombined) "CyndyrAeternum & DragosDomini" else if (isEvil) "DragosDomini" else "CyndyrAeternum"
        )

        val job = viewModelScope.launch {
            val sfx = entry.sfxType
            val voiceDone = CompletableDeferred<Unit>()
            if (sfx != null && sfx != SfxType.DIALOGUE) {
                val useEvilVoice = isEvil || sfx.name.startsWith("EVIL_RIDDLE_")
                if (useEvilVoice) {
                    evilVoiceStartedForCurrentDialogue = true
                    audio.playEvilVoice(sfx) { voiceDone.complete(Unit) }
                } else {
                    voiceStartedForCurrentDialogue = true
                    audio.playShopkeeperVoice(sfx) { voiceDone.complete(Unit) }
                }
            } else {
                voiceDone.complete(Unit)
            }
            val sb = StringBuilder(text.length)
            for (ch in text) {
                sb.append(ch)
                targetState.update { it.copy(displayedText = sb.toString()) }
                delay(12L)
            }
            targetState.update { it.copy(typing = false) }
            voiceDone.await()
        }

        when {
            isCombined -> combinedDialogueJob = job
            isEvil -> evilDialogueJob = job
            else -> dialogueJob = job
        }
    }

    fun onDialogueContinue() = continueDialogueInternal(isEvil = false, isCombined = false)
    fun onEvilDialogueContinue() = continueDialogueInternal(isEvil = true, isCombined = false)
    fun onCombinedDialogueContinue() = continueDialogueInternal(isEvil = false, isCombined = true)

    private fun continueDialogueInternal(isEvil: Boolean, isCombined: Boolean) {
        val state = when {
            isCombined -> _combinedDialogueState
            isEvil -> _evilDialogueState
            else -> _dialogueState
        }
        val job = when {
            isCombined -> combinedDialogueJob
            isEvil -> evilDialogueJob
            else -> dialogueJob
        }
        val d = state.value
        if (d.typing) {
            job?.cancel()
            state.update { it.copy(displayedText = d.fullText, typing = false) }
            return
        }
        val activeChain = when {
            isCombined -> activeCombinedChain
            isEvil -> activeEvilChain
            else -> activeCosmicChain
        }
        if (activeChain != null && d.activeChainId == activeChain.chainId) {
            val nextIdx = d.chainStepIndex + 1
            if (nextIdx < activeChain.lines.size) {
                playChainStep(activeChain, nextIdx, isEvil, isCombined)
                return
            } else {
                val newlyUnlocked = mutableListOf<String>()
                updateAndPersist { save ->
                    val ach = save.achievements.toMutableMap()
                    unlockAchievementIfNeeded(ach, activeChain.achievementKey, newlyUnlocked)
                    save.copy(achievements = ach)
                }
                notifyUnlockedAchievements(newlyUnlocked)
                when {
                    isCombined -> activeCombinedChain = null
                    isEvil -> activeEvilChain = null
                    else -> activeCosmicChain = null
                }
            }
        }
        if (isCombined) {
            combinedDialogueJob?.cancel()
            audio.stopShopkeeperVoice()
            _combinedDialogueState.value = DialogueState(visible = false)
        } else if (isEvil) {
            dismissEvilDialogue()
        } else {
            dismissDialogue()
        }
    }

    fun dismissDialogue() {
        dialogueJob?.cancel()
        audio.stopShopkeeperVoice()
        _dialogueState.value = DialogueState(visible = false)
    }

    fun dismissEvilDialogue() {
        evilDialogueJob?.cancel()
        audio.stopEvilVoice()
        _evilDialogueState.value = DialogueState(visible = false)
    }

    fun replayReconciliationCutscene() {
        _activeCutscene.value = ActiveCutsceneState(
            kind = CutsceneKind.RECONCILIATION,
            beats = DialogueEngine.reconciliationCutsceneBeats,
            stepIndex = 0
        )
    }

    fun advanceCutscene() {
        val cur = _activeCutscene.value ?: return
        if (cur.stepIndex + 1 < cur.beats.size) {
            _activeCutscene.value = cur.copy(stepIndex = cur.stepIndex + 1)
        } else {
            _activeCutscene.value = null
        }
    }

    fun skipOrDismissCutscene() {
        _activeCutscene.value = null
    }

    // =========================================================
    // GOOGLE PLAY GAMES CLOUD SYNC
    // =========================================================

    fun refreshCloudAuth(activity: Activity?) {
        cachedActivity = activity
        viewModelScope.launch {
            cloudManager.refreshAuthStatus(activity)
        }
    }

    fun signInPlayGames(activity: Activity?) {
        cachedActivity = activity
        viewModelScope.launch {
            val ok = cloudManager.interactiveSignIn(activity)
            if (ok && _saveState.value.cloudAutoSync) {
                syncCloudNow(activity)
            }
        }
    }

    fun syncCloudNow(activity: Activity? = cachedActivity) {
        viewModelScope.launch {
            val result = cloudManager.syncSnapshot(activity, _saveState.value)
            result.onSuccess { updatedSave ->
                if (updatedSave != null) {
                    _saveState.value = updatedSave
                    syncAudioSettings(updatedSave)
                    repository.persist(updatedSave)
                }
            }
        }
    }

    private fun maybeAutoSyncCloud() {
        val save = _saveState.value
        if (save.cloudAutoSync && cloudManager.uiState.value.isSignedIn && cachedActivity != null) {
            syncCloudNow(cachedActivity)
        }
    }

    fun resolveCloudConflict(activity: Activity? = cachedActivity, useCloud: Boolean) {
        viewModelScope.launch {
            val res = cloudManager.resolveConflict(activity, useCloud)
            res.onSuccess { finalSave ->
                if (finalSave != null) {
                    _saveState.value = finalSave
                    syncAudioSettings(finalSave)
                    repository.persist(finalSave)
                }
            }
        }
    }

    fun dismissCloudConflict() {
        cloudManager.dismissConflict()
    }

    fun setCloudAutoSync(enabled: Boolean) {
        updateAndPersist { it.copy(cloudAutoSync = enabled) }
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
        updateAndPersist(persistDebounceMs = 150L) { it.copy(musicVolume = volume.coerceIn(0, 100)) }
    }

    fun setSfxVolume(volume: Int) {
        updateAndPersist(persistDebounceMs = 150L) { it.copy(sfxVolume = volume.coerceIn(0, 100)) }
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
            loadCreationImages(imported.creationOverrides)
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
        bossTickJob?.cancel()
        badgeClearJob?.cancel()
        clearFlashJob?.cancel()
        dialogueJob?.cancel()
        evilDialogueJob?.cancel()
        combinedDialogueJob?.cancel()
        audio.release()
        super.onCleared()
    }
}
