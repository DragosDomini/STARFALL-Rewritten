# STARFALL (Android)

A cosmic falling-tetrimino game rewritten as a native Android application using **Kotlin** and **Jetpack Compose** with **Material 3**.

## Features Ported from the Original Web App

- **Gameplay (`10 × 20` grid):** All seven tetrimino shapes (`I`, `O`, `T`, `S`, `Z`, `J`, `L`), clockwise rotation with wall kicks, left/right movement, soft drop, hard drop, line clearing, combo tracking, level progression, increasing drop speed, and top-out game over detection.
- **Cosmic Visuals & Themes:** Animated 90-star drifting starfield, cosmic glowing cells with starlight specks, optional **3D Blocks** bevels, and **Photo Sensitivity Mode** (disables flashing, shaking, jitter, and animated caution stripes).
- **Stardust & Cosmic Shop:** Earn Stardust by clearing lines (with Tetris bonuses) and spend it on 5 unlockable themes (**Classic**, **Nebula**, **Supernova**, **Void**, **Starlight**).
- **The Nekodragon Shopkeeper:** Tap the shopkeeper for typewriter dialogue, watch his mood shift after 25 taps, and unlock the hidden **Demon Mode** toggle and achievement after 66 taps.
- **Audio:** Original bundled gameplay music, game-end music, and sound effects (move, rotate, drop, line clear, menu, pause, game over, dialogue) plus PCM-reversed unpause sound playback. Independent Music/SFX toggles, volume sliders, and Mute button.
- **High Scores & Achievements:** Top 10 local leaderboard with name entry (up to 8 uppercase alphanumeric characters) and 6 unlockable achievements persisted with DataStore Preferences.
- **Portable Save Files:** Export and import `STARFALL_SAVE_V2:` `.sav` files via Android's Storage Access Framework, compatible with the original web version's save format.

## Controls

- **Touch Controls:** On-screen `LEFT`, `DROP`, `RIGHT`, `SLOW`, and `ROTATE` buttons.
- **Hardware Keyboard:** `←`/`A`, `→`/`D`, `↓`/`S`, `↑`/`E` (rotate), `Space`/`R` (hard drop), and `Esc` (pause).

## Attribution

Original concept, artwork, music, sound effects, and copy © CyndyrAeternum (`DragosDomini/STARFALL`).
