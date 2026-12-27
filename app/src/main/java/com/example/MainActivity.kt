
package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.model.AchievementDef
import com.example.model.GameMode
import com.example.model.StarfallRoute
import com.example.model.StarfallThemeOption
import com.example.ui.components.AchievementToastBanner
import com.example.ui.components.StarfieldBackground
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.EvilShopScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HighScoresScreen
import com.example.ui.screens.InventoryScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.theme.StarfallTheme
import com.example.viewmodel.StarfallViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

class MainActivity : ComponentActivity() {
    private val viewModel: StarfallViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StarfallTheme {
                StarfallApp(viewModel = viewModel)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        viewModel.onAppPaused()
    }

    override fun onResume() {
        super.onResume()
        viewModel.onAppResumed()
    }
}

@Composable
private fun StarfallApp(viewModel: StarfallViewModel) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val saveData by viewModel.saveState.collectAsStateWithLifecycle()
    val gameState by viewModel.gameState.collectAsStateWithLifecycle()
    val dialogueState by viewModel.dialogueState.collectAsStateWithLifecycle()
    val evilDialogueState by viewModel.evilDialogueState.collectAsStateWithLifecycle()
    val previewingTrackId by viewModel.previewingTrackId.collectAsStateWithLifecycle()

    val themeOption = remember(saveData.theme) {
        StarfallThemeOption.fromId(saveData.theme)
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    LaunchedEffect(currentRoute) {
        viewModel.onScreenChanged(currentRoute)
    }

    val achievementQueue = remember {
        mutableStateListOf<AchievementDef>()
    }

    var activeAchievementToast by remember {
        mutableStateOf<AchievementDef?>(null)
    }

    LaunchedEffect(Unit) {
        viewModel.statusMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Collect newly unlocked achievements.
    LaunchedEffect(Unit) {
        viewModel.achievementUnlocked.collect { def ->
            achievementQueue.add(def)
        }
    }

    // Process achievements sequentially.
    // This effect is deliberately keyed only to Unit so queue changes
    // cannot cancel the active notification timer.
    LaunchedEffect(Unit) {
        while (true) {
            // Wait until an achievement is available.
            snapshotFlow {
                achievementQueue.isNotEmpty()
            }.first { it }

            // Display the next achievement.
            val next = achievementQueue.removeAt(0)
            activeAchievementToast = next

            // Keep the trophy popup visible for 1.5 seconds.
            delay(1500L)

            // Automatically dismiss it.
            activeAchievementToast = null

            // Allow the exit animation to finish before the next popup.
            delay(320L)
        }
    }

    // SAF Save Export (.sav)
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null) {
            runCatching {
                val content = viewModel.buildExportSaveText()
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(content.toByteArray(Charsets.UTF_8))
                }
                viewModel.notifyStatus("STARFALL.sav exported successfully.")
            }.onFailure { err ->
                viewModel.notifyStatus("Export failed: ${err.message ?: "Error"}")
            }
        }
    }

    // SAF Save Import (.sav)
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
                    stream.bufferedReader(Charsets.UTF_8).readText()
                }.orEmpty()
                viewModel.importSaveText(raw)
            }.onFailure { err ->
                viewModel.notifyStatus("Could not load save: ${err.message ?: "Error"}")
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        StarfieldBackground(
            themeOption = themeOption,
            photoSensitivity = saveData.photoSensitivity
        )

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState)
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = StarfallRoute.Menu.route,
                enterTransition = {
                    if (saveData.photoSensitivity) {
                        fadeIn(tween(200))
                    } else {
                        slideIntoContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Start,
                            animationSpec = tween(
                                280,
                                easing = FastOutSlowInEasing
                            )
                        ) + fadeIn(tween(280))
                    }
                },
                exitTransition = {
                    if (saveData.photoSensitivity) {
                        fadeOut(tween(180))
                    } else {
                        slideOutOfContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Start,
                            animationSpec = tween(
                                240,
                                easing = FastOutSlowInEasing
                            )
                        ) + fadeOut(tween(240))
                    }
                },
                popEnterTransition = {
                    if (saveData.photoSensitivity) {
                        fadeIn(tween(200))
                    } else {
                        slideIntoContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.End,
                            animationSpec = tween(
                                280,
                                easing = FastOutSlowInEasing
                            )
                        ) + fadeIn(tween(280))
                    }
                },
                popExitTransition = {
                    if (saveData.photoSensitivity) {
                        fadeOut(tween(180))
                    } else {
                        slideOutOfContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.End,
                            animationSpec = tween(
                                240,
                                easing = FastOutSlowInEasing
                            )
                        ) + fadeOut(tween(240))
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                composable(StarfallRoute.Menu.route) {
                    val selectedMode = remember(saveData.gameMode) {
                        GameMode.fromId(saveData.gameMode)
                    }

                    MainMenuScreen(
                        highScore = saveData.highscores.firstOrNull()?.score ?: 0,
                        stardust = saveData.stardust,
                        quantumDust = saveData.quantumDust,
                        selectedMode = selectedMode,
                        photoSensitivity = saveData.photoSensitivity,
                        onSelectMode = { viewModel.setGameMode(it) },
                        onPlayGlitchSfx = {
                            viewModel.playGlitchEasterEggSfx()
                        },
                        onLogoEasterEgg = {
                            viewModel.onLogoEasterEgg()
                        },
                        onPlay = {
                            viewModel.startGame()
                            navController.navigate(StarfallRoute.Game.route) {
                                launchSingleTop = true
                            }
                        },
                        onShop = {
                            viewModel.playMenuSfx()
                            viewModel.dismissDialogue()
                            navController.navigate(StarfallRoute.Shop.route) {
                                launchSingleTop = true
                            }
                        },
                        onInventory = {
                            viewModel.playMenuSfx()
                            navController.navigate(StarfallRoute.Inventory.route) {
                                launchSingleTop = true
                            }
                        },
                        onSettings = {
                            viewModel.playMenuSfx()
                            navController.navigate(StarfallRoute.Settings.route) {
                                launchSingleTop = true
                            }
                        },
                        onHighScores = {
                            viewModel.playMenuSfx()
                            navController.navigate(StarfallRoute.HighScores.route) {
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(StarfallRoute.Game.route) {
                    GameScreen(
                        gameState = gameState,
                        stardust = saveData.stardust,
                        quantumDust = saveData.quantumDust,
                        threeD = saveData.threeD,
                        photoSensitivity = saveData.photoSensitivity,
                        blockSkinId = saveData.blockSkin,
                        ghostStyleId = saveData.ghostStyle,
                        clearFxId = saveData.clearFx,
                        onMoveLeft = { viewModel.movePiece(-1) },
                        onMoveRight = { viewModel.movePiece(1) },
                        onSoftDrop = { viewModel.softDrop() },
                        onHardDrop = { viewModel.hardDrop() },
                        onRotate = { viewModel.rotatePiece(true) },
                        onRotateCcw = { viewModel.rotatePiece(false) },
                        onHold = { viewModel.holdPiece() },
                        onTogglePause = { viewModel.togglePause() },
                        onResume = { viewModel.resumeGame() },
                        onRestart = { viewModel.startGame() },
                        onExitToMenu = {
                            viewModel.exitToMenu()
                            navController.popBackStack(
                                StarfallRoute.Menu.route,
                                false
                            )
                        },
                        onSubmitScore = { viewModel.submitHighScore(it) }
                    )
                }

                composable(StarfallRoute.Shop.route) {
                    ShopScreen(
                        saveData = saveData,
                        dialogueState = dialogueState,
                        previewingTrackId = previewingTrackId,
                        onBack = {
                            viewModel.stopMusicPreview()
                            viewModel.dismissDialogue()
                            viewModel.playMenuSfx()
                            navController.popBackStack(
                                StarfallRoute.Menu.route,
                                false
                            )
                        },
                        onTapShopkeeper = {
                            viewModel.tapShopkeeper()
                        },
                        onBuyOrEquipTheme = {
                            viewModel.buyOrEquipTheme(it)
                        },
                        onBuyOrEquipBlockSkin = {
                            viewModel.buyOrEquipBlockSkin(it)
                        },
                        onBuyOrEquipMusicTrack = {
                            viewModel.buyOrEquipMusicTrack(it)
                        },
                        onBuyOrEquipBlockSfxPack = {
                            viewModel.buyOrEquipBlockSfxPack(it)
                        },
                        onBuyOrEquipClearFx = {
                            viewModel.buyOrEquipClearFx(it)
                        },
                        onBuyOrEquipGhostStyle = {
                            viewModel.buyOrEquipGhostStyle(it)
                        },
                        onPreviewMusic = {
                            viewModel.previewShopMusic(it)
                        },
                        onStopMusicPreview = {
                            viewModel.stopMusicPreview()
                        },
                        onPreviewSfxPack = {
                            viewModel.previewBlockSfxPack(it)
                        },
                        onDialogueContinue = {
                            viewModel.onDialogueContinue()
                        },
                        onOpenEvilShop = {
                            viewModel.stopMusicPreview()
                            viewModel.dismissDialogue()
                            viewModel.dismissEvilDialogue()
                            navController.navigate(StarfallRoute.EvilShop.route) {
                                launchSingleTop = true
                            }
                        },
                        onUnlockEvilShop = {
                            viewModel.unlockEvilShop()
                        }
                    )
                }

                composable(StarfallRoute.HighScores.route) {
                    HighScoresScreen(
                        highscores = saveData.highscores,
                        onBack = {
                            viewModel.playMenuSfx()
                            navController.popBackStack(
                                StarfallRoute.Menu.route,
                                false
                            )
                        },
                        onClearScores = {
                            viewModel.clearHighScores()
                        }
                    )
                }

                composable(StarfallRoute.Inventory.route) {
                    InventoryScreen(
                        saveData = saveData,
                        previewingTrackId = previewingTrackId,
                        onBack = {
                            viewModel.stopMusicPreview()
                            viewModel.playMenuSfx()
                            navController.popBackStack(
                                StarfallRoute.Menu.route,
                                false
                            )
                        },
                        onOpenShop = {
                            viewModel.stopMusicPreview()
                            viewModel.playMenuSfx()
                            viewModel.dismissDialogue()
                            navController.navigate(StarfallRoute.Shop.route) {
                                launchSingleTop = true
                            }
                        },
                        onEquipTheme = {
                            viewModel.equipOwnedTheme(it)
                        },
                        onEquipBlockSkin = {
                            viewModel.equipOwnedBlockSkin(it)
                        },
                        onEquipMusicTrack = {
                            viewModel.equipOwnedMusicTrack(it)
                        },
                        onEquipBlockSfxPack = {
                            viewModel.equipOwnedBlockSfxPack(it)
                        },
                        onEquipClearFx = {
                            viewModel.equipOwnedClearFx(it)
                        },
                        onEquipGhostStyle = {
                            viewModel.equipOwnedGhostStyle(it)
                        },
                        onPreviewMusic = {
                            viewModel.previewShopMusic(it)
                        },
                        onStopMusicPreview = {
                            viewModel.stopMusicPreview()
                        },
                        onPreviewSfxPack = {
                            viewModel.previewBlockSfxPack(it)
                        }
                    )
                }

                composable(StarfallRoute.EvilShop.route) {
                    EvilShopScreen(
                        saveData = saveData,
                        dialogueState = evilDialogueState,
                        previewingTrackId = previewingTrackId,
                        onBack = {
                            viewModel.stopMusicPreview()
                            viewModel.dismissEvilDialogue()
                            viewModel.playMenuSfx()
                            navController.popBackStack()
                        },
                        onTapEvilShopkeeper = {
                            viewModel.tapEvilShopkeeper()
                        },
                        onUnlockEvilShop = {
                            viewModel.unlockEvilShop()
                        },
                        onBuyOrEquipEvilTheme = {
                            viewModel.buyOrEquipEvilTheme(it)
                        },
                        onBuyOrEquipEvilBlockSkin = {
                            viewModel.buyOrEquipEvilBlockSkin(it)
                        },
                        onBuyOrEquipEvilMusicTrack = {
                            viewModel.buyOrEquipEvilMusicTrack(it)
                        },
                        onBuyOrEquipEvilBlockSfxPack = {
                            viewModel.buyOrEquipEvilBlockSfxPack(it)
                        },
                        onBuyOrEquipEvilClearFx = {
                            viewModel.buyOrEquipEvilClearFx(it)
                        },
                        onBuyOrEquipEvilGhostStyle = {
                            viewModel.buyOrEquipEvilGhostStyle(it)
                        },
                        onPreviewMusic = {
                            viewModel.previewShopMusic(it)
                        },
                        onStopMusicPreview = {
                            viewModel.stopMusicPreview()
                        },
                        onPreviewSfxPack = {
                            viewModel.previewBlockSfxPack(it)
                        },
                        onDialogueContinue = {
                            viewModel.onEvilDialogueContinue()
                        }
                    )
                }

                composable(StarfallRoute.Settings.route) {
                    SettingsScreen(
                        saveData = saveData,
                        onBack = {
                            viewModel.playMenuSfx()
                            navController.popBackStack(
                                StarfallRoute.Menu.route,
                                false
                            )
                        },
                        onMusicToggle = {
                            viewModel.setMusicEnabled(it)
                        },
                        onSfxToggle = {
                            viewModel.setSfxEnabled(it)
                        },
                        onMusicVolumeChange = {
                            viewModel.setMusicVolume(it)
                        },
                        onSfxVolumeChange = {
                            viewModel.setSfxVolume(it)
                        },
                        onMusicTrackChange = {
                            viewModel.setMusicTrack(it)
                        },
                        onToggleMute = {
                            viewModel.toggleMute()
                        },
                        onThreeDToggle = {
                            viewModel.setThreeDBlocks(it)
                        },
                        onPhotoSensitivityToggle = {
                            viewModel.setPhotoSensitivity(it)
                        },
                        onExportSave = {
                            exportLauncher.launch("STARFALL.sav")
                        },
                        onImportSave = {
                            importLauncher.launch(arrayOf("*/*"))
                        },
                        onOpenAchievements = {
                            viewModel.playMenuSfx()
                            navController.navigate(StarfallRoute.Achievements.route) {
                                launchSingleTop = true
                            }
                        },
                        onOpenEvilShop = {
                            viewModel.dismissEvilDialogue()
                            navController.navigate(StarfallRoute.EvilShop.route) {
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(StarfallRoute.Achievements.route) {
                    AchievementsScreen(
                        unlockedMap = saveData.achievements,
                        onBack = {
                            viewModel.playMenuSfx()
                            navController.popBackStack()
                        }
                    )
                }
            }
        }

        // Xbox / PlayStation-style floating trophy popup above all screens.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.TopCenter
        ) {
            AchievementToastBanner(
                achievement = activeAchievementToast,
                photoSensitivity = saveData.photoSensitivity,
                onDismiss = {
                    activeAchievementToast = null
                }
            )
        }
    }
}
