<p align="center">
  <img src="assets/Images/logo.png" alt="STARFALL" width="460" />
</p>

Hey! I made **STARFALL** because I genuinely love Tetris and wanted to build my own cosmic spin on it for Android. It started as a personal passion project—built with a bit of help from AI tools along the way—just to create something fun, fast-paced, and fully customizable that I could actually play on my phone.

## What's in the Game

You get a standard 10x20 board packed with all seven classic pieces (`I`, `O`, `T`, `S`, `Z`, `J`, `L`), SRS wall kicks, spins in both directions, a Hold box, Next queue, T-Spins, combos, and speed that ramps up the longer you survive.

### Game Categories & Modes
Choose **Casual** (Soft Drop enabled, Stardust rewards) or **Veteran** (Soft Drop locked out, extra Stardust + Quantum Dust rewards) across three play categories:
- **Free Play:** Endless high-score runs with full cosmetic loadouts.
- **Story Mode (15 Chapters & 6 Boss Battles):** Progress from Chapter 1 through Chapter 15, confronting six unique bosses (**The Devourer**, **The Architect**, **Gravity Warden**, **The Corruptor**, **The Timekeeper**, and the multi-phase **The Convergence**) with dedicated Boss HUDs, environmental hazards, and animated cutscenes.
- **Boss Rush:** Unlocked by defeating *The Convergence* in Story Mode — fight every boss back-to-back for rank & best-time records.

### Shops, Relics, Collections & Character Customization
- **Cosmic Shop (Stardust) & Secret Dark Vault (Quantum Dust):** Seven full categories (**Skins & Textures & Particles**, **Ghost Piece**, **Clear Effects**, **Music**, **Themes & Borders & Buttons**, **Sound Effects**, and **Character**). Completing both shops reconciles the twin shopkeepers and unlocks the **Twin Star Emporium** inside your Inventory.
- **Block of Creation:** A Dark Vault relic that lets you customize colors and upload custom artwork (via Android's zero-permission Photo Picker) onto owned block skins and textures from your Inventory.
- **Collections & Player Model Customizer:** Equip complete themed Collections (with instant previous-loadout restore) and customize your Cosmic Pilot avatar's head, face, hair, outfit, accessory, material, and dual hex colors.
- **Lore Book (Chronicles of Duality):** Discover the deep mythology of the twin brothers: Cyndyr (CyndyrAeternum), wielder of the radiant light of creation, and Dragos (DragosDomini), commander of the destructive world-swallowing shadows. Features progressive spoiler protection so late-game memories remain sealed until unlocked.
- **Settings & Cloud Sync:** Adjust music/SFX volumes, mute, 3D blocks, photo-sensitivity safety mode (also accessible directly from the in-game Pause menu), `.sav` import/export, achievements, and **Google Play Games Saved Games** cloud sync with automatic or manual conflict resolution.

## Play Games Cloud Save Configuration
Google Play Games Saved Games (`play-services-games-v2`) is integrated via `PlayGamesCloudManager`. Before publishing to Google Play Console:
1. Link your Android package name and signing certificate SHA-1 under **Play Console → Play Games Services → Setup and management → Configuration**.
2. Replace the placeholder `0000000000` value of `game_services_project_id` in `app/src/main/res/values/strings.xml` with your real Google Play Games Project ID.

## Controls

- **Touch Pad:** Left thumb handles **Left**, **Right**, and **Slow** (hold down to slide), while your right thumb handles rotation, hold, and dropping.
- **Gestures:** Tap the grid to rotate, swipe around to guide pieces, or flick down to hard drop.
- **Keyboard:** Standard arrow keys, A/D/S for movement, E/X/Z/Q for spins, Shift/C for hold, Space/R for hard drop, and Esc to pause.

## Credits & Shoutouts

- **Shopkeeper Character & Voice:** Character design, visual look, and voice acting all created, owned, and performed by me!
- **Logo, Art Illustrations & Original Music:** **CyndyrAeternum** — for the STARFALL visual identity, character art illustrations, custom SFX, and cosmic tracks.
- **Classic Tetris® Logo:** Originally designed by **Roger Dean** (1997) for The Tetris Company.
- **Music & Remixes:**
  - *Tetris Theme (Alpha Remix)* by **The Real Alpha (MAARK)**
  - *Korobeiniki* (1861) traditional folk song with lyrics by **Nikolai Nekrasov**, featuring the classic 1989 arrangement by **Hirokazu Tanaka**
  - *Tetris 99* main theme by **Teruo Taniguchi** (Arika / Nintendo)

## Legal & Disclaimers

STARFALL is an unofficial, non-commercial fan project made purely out of my love for puzzle games (with AI assistance from Google AI Studio / Gemini). It’s not affiliated with, endorsed by, or connected to The Tetris Company, Nintendo, or Arika in any official capacity.

*Tetris* was originally created by **Alexey Pajitnov**, and all related trademarks, logos, and official properties belong to **Tetris Holding, LLC** and **The Tetris Company, Inc.** All music, artwork, and remixes belong to their respective creators. 

If you own rights to anything featured here and would like it changed or removed, just let me know and I'll take care of it right away!
