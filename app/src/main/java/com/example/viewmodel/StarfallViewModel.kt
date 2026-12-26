package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.MusicMode
import com.example.audio.SfxType
import com.example.audio.StarfallAudioEngine
import com.example.data.SaveCodec
import com.example.data.StarfallRepository
import com.example.model.ActivePiece
import com.example.model.BOARD_HEIGHT
import com.example.model.BOARD_WIDTH
import com.example.model.DialogueState
import com.example.model.ShopkeeperReaction
import com.example.model.GameSessionState
import com.example.model.HighScoreEntry
import com.example.model.PieceType
import com.example.model.SaveData
import com.example.model.StarfallThemeOption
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

class StarfallViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = StarfallRepository(application)
    val audio = StarfallAudioEngine(application)

    private val _saveState = MutableStateFlow(SaveData())
    val saveState: StateFlow<SaveData> = _saveState.asStateFlow()

    private val _gameState = MutableStateFlow(GameSessionState())
    val gameState: StateFlow<GameSessionState> = _gameState.asStateFlow()

    private val _dialogueState = MutableStateFlow(DialogueState())
    val dialogueState: StateFlow<DialogueState> = _dialogueState.asStateFlow()

    private val _blurpleFlashToken = MutableStateFlow(0)
    val blurpleFlashToken: StateFlow<Int> = _blurpleFlashToken.asStateFlow()

    private val _statusMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val statusMessage: SharedFlow<String> = _statusMessage.asSharedFlow()

    private var gameLoopJob: Job? = null
    private var dialogueJob: Job? = null
    private var clearFlashJob: Job? = null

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
    }

    private fun syncAudioSettings(save: SaveData) {
        audio.setGameplayTrack(save.musicTrack)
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

    fun playMenuSfx() {
        audio.playSfx(SfxType.MENU)
    }

    // =========================================================
    // GAME LIFECYCLE
    // =========================================================

    fun startGame() {
        gameLoopJob?.cancel()
        audio.stopGameEndMusic()
        audio.playSfx(SfxType.MENU)

        val firstPiece = ActivePiece(PieceType.random())
        val nextPiece = ActivePiece(PieceType.random())
        val emptyBoard = GameSessionState.emptyBoard()

        _gameState.value = GameSessionState(
            board = emptyBoard,
            current = firstPiece,
            next = nextPiece,
            score = 0,
            level = 1,
            lines = 0,
            combo = 0,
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
        val save = _saveState.value
        val isDemonShop = save.demonModeUnlocked && save.demonMode
        when (route) {
            "shop" -> audio.setMusicMode(MusicMode.SHOP, isDemonShop = isDemonShop)
            "game" -> {
                val g = _gameState.value
                if (g.running && !g.paused && !g.gameOver) {
                    audio.setMusicMode(MusicMode.GAMEPLAY)
                } else {
                    audio.pauseMusic()
                }
            }
            "menu", "settings", "highscores", "achievements" -> {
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
    }

    private fun launchGameLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = viewModelScope.launch {
            while (true) {
                val g = _gameState.value
                if (!g.running || g.gameOver) break
                val intervalMs = (800L - (g.level - 1) * 65L).coerceAtLeast(90L)
                delay(intervalMs)
                val latest = _gameState.value
                if (latest.running && !latest.paused && !latest.gameOver) {
                    softDropInternal(fromGravity = true)
                }
            }
        }
    }

    // =========================================================
    // GAME CONTROLS
    // =========================================================

    private val kickOffsets = intArrayOf(0, -1, 1, -2, 2)

    fun movePiece(dx: Int) {
        val g = _gameState.value
        if (!g.running || g.paused || g.gameOver) return
        val piece = g.current ?: return
        if (!collides(g.board, piece, dx, 0, piece.matrix)) {
            _gameState.update { it.copy(current = piece.copy(x = piece.x + dx)) }
            audio.playSfx(SfxType.MOVE)
        }
    }

    fun rotatePiece() {
        val g = _gameState.value
        if (!g.running || g.paused || g.gameOver) return
        val piece = g.current ?: return
        val rotated = piece.rotatedClockwise()
        val rotatedMatrix = rotated.matrix
        for (dx in kickOffsets) {
            if (!collides(g.board, piece, dx, 0, rotatedMatrix)) {
                _gameState.update {
                    it.copy(current = rotated.copy(x = piece.x + dx))
                }
                audio.playSfx(SfxType.ROTATE)
                break
            }
        }
    }

    fun softDrop() {
        softDropInternal(fromGravity = false)
    }

    private fun softDropInternal(fromGravity: Boolean) {
        val g = _gameState.value
        if (!g.running || g.paused || g.gameOver) return
        val piece = g.current ?: return
        if (!collides(g.board, piece, 0, 1, piece.matrix)) {
            _gameState.update {
                it.copy(
                    current = piece.copy(y = piece.y + 1),
                    score = if (fromGravity) it.score else it.score + 1
                )
            }
        } else {
            lockPiece(g, piece, addedScore = 0)
        }
    }

    fun hardDrop() {
        val g = _gameState.value
        if (!g.running || g.paused || g.gameOver) return
        val piece = g.current ?: return
        var distance = 0
        while (!collides(g.board, piece, 0, distance + 1, piece.matrix)) {
            distance++
        }
        val landed = piece.copy(y = piece.y + distance)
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

    private fun lockPiece(state: GameSessionState, piece: ActivePiece, addedScore: Int) {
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

        var newScore = state.score + addedScore
        var newLines = state.lines
        var newCombo = state.combo
        var earnedDust = 0

        if (cleared > 0) {
            newLines += cleared
            newCombo += 1
            val linePoints = when (cleared) {
                1 -> 100
                2 -> 300
                3 -> 500
                else -> 800
            }
            newScore += linePoints * state.level
            earnedDust = cleared * 10 + if (cleared == 4) 25 else 0
            audio.playSfx(SfxType.LINE_CLEAR)
        } else {
            newCombo = 0
        }

        val newLevel = 1 + (newLines / 10)

        updateAndPersist { save ->
            val totalLines = save.totalLines + cleared
            val bestCombo = maxOf(save.bestCombo, newCombo)
            val newAchievements = save.achievements.toMutableMap()
            if (cleared == 4) newAchievements["tetris"] = true
            if (totalLines >= 1) newAchievements["firstLine"] = true
            if (newCombo >= 5) newAchievements["combo5"] = true
            if (newLevel >= 10) newAchievements["level10"] = true
            if (newScore >= 10000) newAchievements["score10k"] = true
            save.copy(
                totalLines = totalLines,
                bestCombo = bestCombo,
                stardust = save.stardust + earnedDust,
                achievements = newAchievements
            )
        }

        val nextSpawn = (state.next ?: ActivePiece(PieceType.random())).copy(x = 3, y = 0)
        val upcoming = ActivePiece(PieceType.random())

        if (collides(newBoard, nextSpawn, 0, 0, nextSpawn.matrix)) {
            triggerGameOver(newBoard, newScore, newLevel, newLines, newCombo)
        } else {
            _gameState.value = state.copy(
                board = newBoard,
                current = nextSpawn,
                next = upcoming,
                score = newScore,
                level = newLevel,
                lines = newLines,
                combo = newCombo,
                lastClearedRows = if (cleared > 0) fullRows else emptyList()
            )
            if (cleared > 0) {
                clearFlashJob?.cancel()
                clearFlashJob = viewModelScope.launch {
                    delay(180)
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
        finalCombo: Int
    ) {
        gameLoopJob?.cancel()
        audio.playSfx(SfxType.GAME_OVER)
        audio.playGameEndMusic()

        val currentSave = _saveState.value
        val qualifies = qualifiesForHighScore(finalScore, currentSave.highscores)

        updateAndPersist { save ->
            save.copy(highScore = maxOf(save.highScore, finalScore))
        }

        _gameState.value = GameSessionState(
            board = finalBoard,
            current = null,
            next = null,
            score = finalScore,
            level = finalLevel,
            lines = finalLines,
            combo = finalCombo,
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
        val alreadyUnlocked = _saveState.value.demonModeUnlocked

        updateAndPersist { save ->
            save.copy(shopkeeperClicks = currentClicks)
        }

        if (currentClicks == 66 && !alreadyUnlocked) {
            triggerDemonModeUnlock()
            return
        }

        val isDemon = _saveState.value.demonModeUnlocked && _saveState.value.demonMode
        val pool = when {
            isDemon -> listOf(
                "* The shopkeeper's eyes burn with crimson fire.\n\n\"...you did this.\"",
                "* A terrifying low vibration echoes through the counter.\n\n\"Fine. Let us see how well you do now.\"",
                "* Demonic shadows coil around the shopkeeper.\n\n\"I am still here.\"",
                "* An ominous guttural growl.\n\n\"...again?\"",
                "* The shopkeeper's visage shifts into darkness.\n\n\"You could actually buy something.\""
            )
            currentClicks >= 25 -> peevedDialogue
            else -> normalDialogue
        }
        val reaction = when {
            isDemon -> ShopkeeperReaction.DEMON_SURGE
            currentClicks >= 25 -> ShopkeeperReaction.PEEVED
            else -> ShopkeeperReaction.GREET
        }
        say(pool.random(), reaction)
    }

    private fun triggerDemonModeUnlock() {
        updateAndPersist { save ->
            val achievements = save.achievements.toMutableMap()
            achievements["demon"] = true
            save.copy(
                demonModeUnlocked = true,
                demonMode = true,
                achievements = achievements
            )
        }

        if (!_saveState.value.photoSensitivity) {
            _blurpleFlashToken.update { it + 1 }
        }

        audio.playSfx(SfxType.DEMON_LAUGH)
        if (lastRoute == "shop") {
            audio.setMusicMode(MusicMode.SHOP, isDemonShop = true)
        }
        say(
            "* The shopkeeper stares at you.\n\n" +
                "\"...you did this.\"\n\n" +
                "* The shopkeeper looks directly at the screen.\n\n" +
                "\"Fine. Let us see how well you do now.\"",
            ShopkeeperReaction.DEMON_SURGE
        )
    }

    fun toggleDemonMode() {
        if (!_saveState.value.demonModeUnlocked) return
        val nextDemon = !_saveState.value.demonMode
        updateAndPersist { it.copy(demonMode = nextDemon) }
        if (lastRoute == "shop") {
            audio.setMusicMode(MusicMode.SHOP, isDemonShop = nextDemon)
        }
        audio.playSfx(SfxType.MENU)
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

        updateAndPersist {
            it.copy(
                stardust = it.stardust - option.cost,
                ownedThemes = (it.ownedThemes + option.id).distinct(),
                theme = option.id
            )
        }
        audio.playSfx(SfxType.LINE_CLEAR)
        say("* The shopkeeper hands over the ${option.id} theme.\n\n\"Pleasure doing business.\"", ShopkeeperReaction.PURCHASE)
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
            text.contains("you did this") -> SfxType.VOICE_YOU_DID_THIS
            text.contains("Fine. Let us see") -> SfxType.VOICE_LETS_SEE
            else -> null
        }
    }

    @Volatile
    private var voiceStartedForCurrentDialogue = false
    private var reactionCounter = 0

    private fun say(text: String, reaction: ShopkeeperReaction = ShopkeeperReaction.GREET) {
        dialogueJob?.cancel()
        // Immediately cut off any currently playing voice line on every click
        audio.stopShopkeeperVoice()
        voiceStartedForCurrentDialogue = false
        reactionCounter += 1

        val isDemon = _saveState.value.demonModeUnlocked && _saveState.value.demonMode
        val segments = parseDialogueSegments(text)

        _dialogueState.value = DialogueState(
            visible = true,
            fullText = text,
            displayedText = "",
            typing = true,
            isSpeaking = false,
            voiceAmplitude = 0f,
            reactionToken = reactionCounter,
            reactionType = reaction
        )

        dialogueJob = viewModelScope.launch {
            val sb = StringBuilder(text.length)
            for (seg in segments) {
                if (seg.isSpoken) {
                    val sfx = getVoiceLineForText(seg.text)
                    val done = kotlinx.coroutines.CompletableDeferred<Unit>()
                    if (sfx != null) {
                        voiceStartedForCurrentDialogue = true
                        audio.playShopkeeperVoice(sfx, isDemon) {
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

                    // If there are more segments after this quote (e.g. demon unlock 2-part line),
                    // wait for the current voice clip to finish before moving to the next narration
                    if (seg !== segments.last()) {
                        done.await()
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
                val isDemon = _saveState.value.demonModeUnlocked && _saveState.value.demonMode
                val sfx = getVoiceLineForText(d.fullText)
                if (sfx != null) {
                    voiceStartedForCurrentDialogue = true
                    audio.playShopkeeperVoice(sfx, isDemon)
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
        dialogueJob?.cancel()
        audio.release()
        super.onCleared()
    }
}
