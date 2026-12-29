# STARFALL Development Log

## Phase 01 — Complete Repository Audit (Read-Only)

- **Repository:** `https://github.com/DragosDomini/STARFALL-Rewritten` (`main`)
- **Workspace Git State:** No `.git` directory is present in this build container (`fatal: not a git repository`), so commit history diffs between `ca291e8462b7916a49a44e13b82b6029ddb9e284` (last known-good) and `44279f1455769b909c39b1b4ff28a2097f48c131` (known failing) could not be queried locally. All findings below come directly from static inspection of files on disk and running `./gradlew`/build verification (`compile_applet`).

### 1. Project Architecture Summary
- **Build & Tooling:** Single-module Android Gradle Kotlin DSL (`AGP 9.1.1`, `org.jetbrains.kotlin.plugin.compose 2.4.21`, `compileSdk = 36`, `targetSdk = 36`, `minSdk = 24`, Java 17). No `gradle/libs.versions.toml`; versions are declared inline in `app/build.gradle.kts`.
- **Identifiers & Signing:** `namespace = "com.example"`, `applicationId = "com.aistudio.starfall.kqxwrm"`. Both `debug` and `release` use `signingConfigs.debugConfig` pointing to `${rootDir}/debug.keystore` (`debug.keystore.base64` included for GitHub Actions).
- **CI/CD:** `.github/workflows/build_apk.yml` builds `assembleDebug` on push/PR/dispatch; `.github/workflows/release_starfall.yml` downloads the `main` artifact, renames to `STARFALL.apk`, verifies ZIP integrity, and publishes a release.
- **Navigation & State:** `MainActivity.kt` hosts a `NavHost` over 11 `StarfallRoute` destinations (`Menu`, `Game`, `Shop`, `EvilShop`, `Inventory`, `Settings`, `HighScores`, `Achievements`, `LoreBook`, `CharacterCreator`, `StoryTutorial`) backed by `StarfallViewModel` (2,388 lines) using `StateFlow` / `SharedFlow`.
- **Core Modules (`app/src/main/java/com/example/`):**
  - `model/`: `StarfallModels.kt`, `CatalogModels.kt`, `CatalogCompletion.kt`, `CustomizationModels.kt`, `LoreModels.kt`, `StoryAndBossModels.kt`
  - `game/`: `TetrisEngine.kt`, `BossEngine.kt`, `DialogueEngine.kt`
  - `data/`: `StarfallRepository.kt` (DataStore), `SaveCodec.kt` (`V2`/`V3` + `.sav`), `CloudModelsAndManager.kt` (`PlayGamesCloudManager`)
  - `audio/`: `StarfallAudioEngine.kt`
  - `viewmodel/`: `StarfallViewModel.kt`, `LoadoutAndShopReducer.kt`, `CustomImageStore.kt`
  - `ui/`: `screens/` (11 screens), `components/` (13 UI/canvas components including `CosmicBoard.kt`, `PauseMenuPanel.kt`, `CreationStudioDialog.kt`), `theme/` (`Color.kt`, `Theme.kt`, `Type.kt`)

### 2. Compilation Failure Diagnosis
Running `compile_applet` (`:app:compileDebugKotlin`) fails with:
- `app/src/main/java/com/example/ui/components/CreationStudioDialog.kt:243:57`: `Unresolved reference 'QuantumCyan'.`
- `app/src/main/java/com/example/ui/components/CreationStudioDialog.kt:248:65`: `Unresolved reference 'QuantumCyan'.`
- **Root Cause:** `QuantumCyan` is declared as a top-level property inside `app/src/main/java/com/example/ui/screens/EvilShopScreen.kt` (package `com.example.ui.screens`), not in `ui/theme/Color.kt`. `CreationStudioDialog.kt` lives in `com.example.ui.components`, imports `PieceCyan` from `com.example.ui.theme.PieceCyan`, and lacks any `QuantumCyan` symbol.
- **Secondary Hygiene Issue:** `app/src/main/java/com/example/viewmodel/StarfallViewModel.kt` lines 57–58 contain a duplicate `import com.example.model.isItemOwnedForCreation`.

### 3. Missing Implementation Inventory
- The 10 modules historically missing after commit `44279f14...` (`CustomizationModels.kt`, `StoryAndBossModels.kt`, `CatalogCompletion.kt`, `CloudModelsAndManager.kt`, `TetrisEngine.kt`, `BossEngine.kt`, `CustomImageStore.kt`, `LoadoutAndShopReducer.kt`, `CreationStudioDialog.kt`, `CosmicBoardEffects.kt`) are **already present on disk** in this workspace.
- **Remaining Gaps / Verification Needs:**
  1. `CreationStudioDialog.kt` fails compilation on `QuantumCyan` (lines 243, 248).
  2. `app/src/main/res/values/strings.xml` sets `game_services_project_id` to `"0000000000"` placeholder (Play Games auth/cloud sync cleanly reports unconfigured until a real ID is set).
  3. Because `.git` is unavailable locally, behavioral parity between the workspace implementations of the 10 reconstructed files (especially `CosmicBoardEffects.kt`, `CreationStudioDialog.kt`, `BossEngine.kt`, `TetrisEngine.kt`) and commit `ca291e84...` needs targeted verification in Phase 02 once compilation succeeds.

### 4. Existing Systems Already Implemented in Codebase
- `MainMenuScreen.kt` & `MainActivity.kt` routing, edge-to-edge layout, `PlayCategory` (`FREE_PLAY`, `STORY`, `BOSS_RUSH`), `GameMode` (`CASUAL`, `VETERAN`), and 7-tap Gl1tch3d logo easter egg.
- Story onboarding flow: `!storyCharacterCreated` -> `StoryCharacterCreatorScreen.kt` -> `!storyTutorialCompleted` -> `StoryTutorialScreen.kt` -> `GameScreen.kt` (Chapter 1–15 + 6 bosses).
- Core gameplay & pause menu: `TetrisEngine` (7-bag, SRS wall kicks, T-Spins, Back-to-Back, combos, hazards), `BossEngine` (6 bosses, 4-phase Convergence), `GameScreen` (swipe/flick + dual-thumb pad + keyboard controls), and `PauseMenuPanel` (left-rail tabs: `Audio`, `Music`, `Achievements` separated from full `SettingsScreen`).
- Economy, shops & inventory: `ShopScreen` (Cosmic Shop), `EvilShopScreen` (Dark Vault behind 6,666 Stardust gate), owned-item exclusion in both shops with owned equip & collections in `InventoryScreen`, Twin Star Emporium (`CollectionsAndCombinedShop.kt`), `DialogueEngine`, and `LoreBookScreen`.
- Audio & theme assets: `StarfallAudioEngine` wires all 102 `res/raw` files and Compose UI wires all 14 `res/drawable` assets.

### 5. Save-Data and Migration Risks
- `SaveCodec.migrateJsonToSaveData` migrates V2 saves to `CURRENT_SAVE_VERSION = 3`, strips legacy `"demon"` achievement key, and auto-creates a `BlockCreationOverride` for `BlockOfCreation` if `hasCustomBlockImage` was true.
- **Risks:**
  1. `DataStore` (`StarfallRepository`) only persists when ViewModel calls `persist()`; custom images in `CustomImageStore` are stored as local PNGs in `context.filesDir` and do **not** travel inside `.sav` exports or Play Games cloud snapshots (`hasCustomBlockImage`/`creationOverrides` metadata flags travel, but bitmap files stay device-local).
  2. Cloud conflict resolution in `PlayGamesCloudManager.syncSnapshot` requires `lastModifiedMs > 0L` on both sides to surface a conflict prompt; otherwise newer `cloudTs` overwrites or local uploads.
  3. Changing `STARFALL_CHARACTER_ITEMS` IDs or removing starter IDs in future updates would silently fall back `PlayerModelConfig` fields to defaults during `parseOwnedList` validation.

### 6. Asset Cleanup Candidates
- `app/src/main/res/raw/` (102 files): **0 unreferenced** (`UNUSED_RAW = []`). Note: both `sfx_pause.wav` and `sfx_pause_wav.wav` exist and both are referenced (`SfxType.PAUSE` vs `StarfallAudioEngine.kt:1017`).
- `app/src/main/res/drawable/` (14 files): **0 unreferenced** (`UNUSED_DRAWABLE = []`).
- Root `assets/`: Only `assets/Images/logo.png` (referenced by `README.md`) and `assets/Developmental Assets/Audio.gitkeep` (placeholder marker). **No cleanup deletions recommended** unless `.gitkeep` is removed later.

### 7. Test Coverage Assessment
- **Existing Tests (`app/src/test/java/com/example/`):**
  1. `SaveCodecAndSyncTest.kt` (Robolectric SDK 35): V2->V3 migration, V3 `.sav` and cloud byte round-trips, placeholder `PlayGamesCloudManager` behavior, `CustomImageStore` filenames.
  2. `GameplayAndBossTest.kt` (JUnit): SRS wall kick, hazard-assisted line clear, Veteran Quantum Dust, all 6 bosses, Convergence 4-phase thresholds, all 5 boss strike mechanics.
  3. `CatalogCollectionsAndDialogueTest.kt` (JUnit): dual-shop completion & reconciliation, Collection equip/unequip snapshot restoration, Block of Creation overrides & Glitched bundle, non-repeating dialogue history, Lore Book spoiler gates.
- **Gaps & Current Status:** Zero UI (`ComposeTestRule`) or `StarfallViewModel` / `StarfallRepository` integration tests exist. Currently tests **cannot compile/run** because `:app:compileDebugKotlin` fails on `CreationStudioDialog.kt`.

### 8. Recommended Repair Order (for Phase 02+)
1. Fix the compile blocker in `CreationStudioDialog.kt` (resolve `QuantumCyan` via `PieceCyan` or shared color constant in `ui/theme/Color.kt`) and remove duplicate `isItemOwnedForCreation` import in `StarfallViewModel.kt`.
2. Run `:app:compileDebugKotlin`, `assembleDebug`, and `./gradlew :app:testDebugUnitTest` to establish a verified green baseline.
3. Audit/smoke-verify runtime interactions in `CreationStudioDialog`, `CosmicBoardEffects`, `PauseMenuPanel`, Story onboarding (`CharacterCreator` -> `StoryTutorial`), and Shop/Inventory filtering against `StarfallViewModel`.

### 9. Files Required for Phase 02
- `app/src/main/java/com/example/ui/components/CreationStudioDialog.kt` (primary compile fix)
- `app/src/main/java/com/example/ui/theme/Color.kt` and/or `app/src/main/java/com/example/ui/screens/EvilShopScreen.kt` (if centralizing `QuantumCyan` / `QuantumCrimson` into `ui/theme/Color.kt`, or switching to `PieceCyan`)
- `app/src/main/java/com/example/viewmodel/StarfallViewModel.kt` (remove duplicate import; verify studio/game/story hooks)
- `app/src/test/java/com/example/SaveCodecAndSyncTest.kt`, `GameplayAndBossTest.kt`, `CatalogCollectionsAndDialogueTest.kt` (re-verify green test suite)

---

## Fix-It / Compilation & Runtime Stability Repair

- **Work Completed:**
  - Fixed the compilation error in `CreationStudioDialog.kt` by importing `QuantumCyan` from `com.example.ui.screens`.
  - Removed the duplicate `isItemOwnedForCreation` import in `StarfallViewModel.kt`.
  - Coalesced/debounced rapid volume-slider DataStore writes (`persistDebounceMs = 150L`) in `StarfallViewModel.kt` and added an immediate flush check in `onAppPaused()` so slider drags do not flood disk/IPC writes.
  - Moved the 54 `SoundPool.load(...)` calls out of `StarfallAudioEngine.init` on the main thread onto `sfxExecutor` backed by `ConcurrentHashMap` and a `released` guard, preventing a startup burst of synchronous `AudioFlinger`/Binder transactions on the UI thread.
- **Files Modified:**
  - `app/src/main/java/com/example/ui/components/CreationStudioDialog.kt`
  - `app/src/main/java/com/example/viewmodel/StarfallViewModel.kt`
  - `app/src/main/java/com/example/audio/StarfallAudioEngine.kt`
- **Verification & Actual Results:**
  - `compile_applet`: **PASSED** (`Build succeeded - the applet is compiled`).
  - `./gradlew :app:testDebugUnitTest`: **PASSED** (`BUILD SUCCESSFUL`, 11/11 tests passing across `CatalogCollectionsAndDialogueTest` [5], `GameplayAndBossTest` [3], and `SaveCodecAndSyncTest` [3]).
- **Note on Emulator Logcat Error (`IPCThreadState: error: -28 (No space left on device)`):**
  - Moving `SoundPool` loading off the main thread and debouncing DataStore writes removes app-side startup/UI IPC bursts; however, `error: -28` (`ENOSPC`) with 424-byte transactions every ~5 seconds on `BR_FAILED_REPLY` can also occur if the streaming emulator's virtual storage or system Binder buffer was previously exhausted and needs a clean redeploy/restart of the newly built APK.

---

## Phase 02 — Compilation Repair: Core Foundations

- **Git Comparison Limitation:** `.git` is unavailable in this workspace container (`fatal: not a git repository`), so commit `ca291e8462b7916a49a44e13b82b6029ddb9e284` vs `44279f1455769b909c39b1b4ff28a2097f48c131` could not be diffed directly via Git. All domain types were audited against on-disk declarations and actual call sites.
- **Work Completed:**
  - Verified all requested Phase 02 core declarations exist with compatible signatures and zero duplicate definitions:
    - `PlayCategory`, `BossId`, `BossSessionState`, `StoryLevelDef` (`app/src/main/java/com/example/model/StoryAndBossModels.kt`)
    - `BlockCreationSlot`, `BlockCreationOverride`, `PlayerModelConfig`, `LoadoutSnapshot`, `HexColorUtils`, `SaveData.isItemOwnedForCreation` (`app/src/main/java/com/example/model/CustomizationModels.kt`)
    - `CatalogCompletion` (`app/src/main/java/com/example/model/CatalogCompletion.kt`)
    - `PurchaseOutcome` (`app/src/main/java/com/example/viewmodel/LoadoutAndShopReducer.kt`, imported consistently across `StarfallViewModel` and tests)
    - `StarfallModels.kt` (`GameMode`, `PieceType`, `ActivePiece`, `HighScoreEntry`, `AchievementDef`, `STARFALL_ACHIEVEMENTS`, `SaveData`, `GameSessionState`, `ShopkeeperReaction`, `ShopkeeperAction`, `DialogueState`, `StarfallRoute`) and `CatalogModels.kt` / `LoreModels.kt`.
  - Audited call sites across `SaveCodec.kt`, `LoadoutAndShopReducer.kt`, `BossEngine.kt`, `StarfallViewModel.kt`, `PlayerModelCanvas.kt`, `CosmicBoardEffects.kt`, `InventoryScreen.kt`, and `StoryCharacterCreatorScreen.kt` (all 34 `STARFALL_CHARACTER_ITEMS` IDs match `PlayerModelCanvas.kt` branches).
  - Hardened `SaveCodec.migrateJsonToSaveData` so `preCollectionSnapshot.musicTrack` validates against `GameplayMusicTrack.validIds` and `ownedMusicTracks` (defaulting to `Auto` when invalid/unowned), matching top-level `SaveData.musicTrack`.
  - Fixed `SaveCodecAndSyncTest.kt` to round-trip a valid owned head gear ID (`head_crown`) instead of nonexistent `head_helm` and added snapshot `musicTrack` validation tests.
  - Created `CoreModelsAndContractsTest.kt` covering all Phase 02 core models and contracts (7 pure JVM unit tests).
- **Files Modified / Created:**
  - `app/src/main/java/com/example/data/SaveCodec.kt` (modified)
  - `app/src/test/java/com/example/SaveCodecAndSyncTest.kt` (modified)
  - `app/src/test/java/com/example/CoreModelsAndContractsTest.kt` (created)
  - `STARFALL_DEVELOPMENT_LOG.md` (updated)
- **Verification & Actual Results:**
  - `./gradlew :app:testDebugUnitTest`: **PASSED** (`BUILD SUCCESSFUL`, 19/19 tests passing: `CoreModelsAndContractsTest` [7], `CatalogCollectionsAndDialogueTest` [5], `GameplayAndBossTest` [3], `SaveCodecAndSyncTest` [4]).
