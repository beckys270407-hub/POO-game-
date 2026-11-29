# Enchanted Slippers: Royal Dance Arcade

A lightweight, original 2D rhythm arcade game built with **pure Java SE**
(`javax.swing`, `java.awt`, `java.io`, `java.util`). No external libraries, no
build tools, no JavaScript — just `.java` files and `javac`.

## 1. Game Description

Directional arrows scroll down four lanes toward a glowing **Star Ring**. Tap
the matching **Arrow Key** (or **W/A/S/D**) as a note crosses the ring to earn
**PERFECT** or **GOOD** judgments and build a score multiplier combo. A simple
geometric royal dancer strikes a matching ballet pose (leap, spin or curtsy)
on every successful hit.

Stages are also three **gem-themed levels/modes** that cycle: **Ruby Rose
Palace** (light ruby), **Sapphire Ballroom** (light sapphire) and **Emerald
Garden** (light emerald). The backdrop, columns, floor, dancer's dress and HUD
all change colour per level, and the stage-clear screen tells you which room is
next. The chosen slippers still grant their own ability independently.

Each stage adds more notes and speeds them up. Missing a note drains the
**Royal Grace Meter**; when it reaches zero the run ends and you are prompted
for three initials, which are saved to a binary leaderboard.

Before dancing you choose one of three pairs of **Enchanted Slippers**, each a
polymorphic subclass with its own passive ability:

| Slippers | Ability |
| --- | --- |
| **Ruby Leap Slippers** | *Graceful Recovery* — forgives 1 missed beat per stage (no grace loss, combo preserved). |
| **Sapphire Spin Slippers** | *Royal Crescendo* — doubles points earned during 5+ note streaks. |
| **Emerald Wind Slippers** | *Breezy Timing* — widens the PERFECT timing window for easier hits. |

The theme and artwork are original, hand-coded vector shapes, so the project
is free of third-party or copyrighted assets.

## 2. How to Play

1. Click **Play** on the main menu.
2. Pick a pair of slippers on the selection screen.
3. Watch the arrows fall toward the Star Ring.
4. Press the matching **Arrow Key** or **W/A/S/D** at the right moment:
   - **PERFECT** = 100 points
   - **GOOD** = 50 points
   - Each consecutive hit increases the combo; the multiplier grows with it
     (and Sapphire doubles it from 5 combo onward).
5. A missed note (arrow passes the ring unhit) costs **20 Grace** and resets
   the combo, unless a Ruby forgiveness is available.
6. Survive as many stages as you can. On Game Over, enter **three initials**
   to join the top-10 leaderboard.

Use **SPACE** on the stage-clear screen to jump straight into the next stage
(it also advances automatically after a few seconds).

The music loops throughout. Click **Music: ON / OFF** on the menu, or press
**M** at any time, to mute it. PERFECT / GOOD / MISS each play a short blip.

## 3. Architecture & OOP Design

MVC is enforced by the folder layout: the model never imports Swing, the view
never changes game rules, and the controller is the only bridge.

```
EnchantedSlippers/
├── assets/music/
│   └── README.md              Instructions for adding your own WAV loop
├── src/
│   ├── main/App.java          Entry point; Swing startup on EventQueue.invokeLater
│   ├── audio/
│   │   └── SoundManager.java  WAV playback + synthesised fallback loop and blips
│   ├── model/                 Pure game state and rules (no UI code)
│   │   ├── Direction.java     Enum: key mappings + colours for UP/DOWN/LEFT/RIGHT
│   │   ├── DanceNote.java     Direction, position, speed and hit flag of one note
│   │   ├── EnchantedSlipper.java  Abstract base with identity + gameplay hooks
│   │   ├── RubySlipper.java   Overrides getForgivenessCount()
│   │   ├── SapphireSlipper.java  Overrides getComboMultiplier(int)
│   │   ├── EmeraldSlipper.java  Overrides getPerfectWindowBonus()
│   │   ├── GameState.java     Enum of screen/phase states
│   │   ├── GameSession.java   Score, combo, stage, grace, notes, dancer pose, rules
│   │   ├── ScoreEntry.java    Serializable + Comparable leaderboard row
│   │   └── StageTheme.java    Three light gem palettes for the themed levels
│   ├── persistence/
│   │   └── BinaryScoreManager.java  Object streams -> data/highscores.dat (top 10)
│   ├── view/
│   │   ├── MainFrame.java     JFrame + CardLayout screen switching
│   │   ├── MenuPanel.java     Title / Play / High Scores / How to Play / Music
│   │   ├── SlipperSelectPanel.java  Choose Ruby, Sapphire or Emerald
│   │   ├── GamePanel.java     Custom Graphics2D canvas + HUD
│   │   └── HighScorePanel.java  JTable of saved scores
│   └── controller/
│       └── GameController.java  60 FPS Timer loop, input, progression, audio, saving
├── README.md
└── .gitignore
```

**Inheritance & polymorphism.** `EnchantedSlipper` is an abstract base holding
the shared name/colour/description and three default hook implementations.
`RubySlipper`, `SapphireSlipper` and `EmeraldSlipper` extend it and override
only the hook for their ability. `GameSession` stores the base type and calls
`slipper.getPerfectWindowBonus()`, `getForgivenessCount()` and
`getComboMultiplier(combo)` without ever checking the concrete class — a clean
open/closed design. Enums (`Direction`, `GameState`, nested `Judgment` and
`DancerPose`) replace magic values, and `Direction.fromKey(...)` centralises
key mapping.

**Binary persistence.** `ScoreEntry` implements `Serializable` and
`Comparable<ScoreEntry>` (descending by score). `BinaryScoreManager` writes the
top 10 entries to `data/highscores.dat` with `ObjectOutputStream` and reloads
them with `ObjectInputStream`. Missing, empty or corrupted files are handled
safely, so the game works perfectly on first launch.

## 4. How to Compile & Run

Requirements: a Java **JDK 8 or newer** (`javac` and `java` on your PATH).

The simplest cross-platform command uses `-sourcepath` so `javac` compiles all
referenced classes automatically.

### Windows (PowerShell)

```powershell
mkdir bin
javac -d bin -sourcepath src src/main/App.java
java -cp bin main.App
```

### Windows (Command Prompt)

```bat
mkdir bin
javac -d bin -sourcepath src src/main/App.java
java -cp bin main.App
```

### macOS / Linux (bash)

```bash
mkdir -p bin
javac -d bin -sourcepath src src/main/App.java
java -cp bin main.App
```

If you prefer to list every source file explicitly:

```bash
# macOS / Linux
javac -d bin $(find src -name "*.java")
```

```powershell
# Windows PowerShell
javac -d bin (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object FullName)
```

The leaderboard file is created on demand at `data/highscores.dat` relative to
the directory from which you run `java`.

## 5. Adding Your Own Music

Put a loop named **`background.wav`** in `assets/music/` (or add it to the
classpath at `/assets/music/background.wav`). `SoundManager` detects it and
loops it automatically — no code changes. The same folder contains a
`README.md` with the details.

Standard Java SE plays **WAV / AU / AIFF** via `javax.sound.sampled`, but not
MP3 (that would need a third-party decoder, which this project avoids). Convert
your track to WAV first, and pick a short, loop-friendly section.

If no file is present, `SoundManager` synthesises an original C-major 8-bit
arpeggio in memory, so the game always has a soundtrack and stays
copyright-safe. If the machine has no audio line, all audio calls fail
silently and the game still plays.

**Using a game/movie soundtrack for a class demo?** Keep it local. Audio files
in `assets/music/` are gitignored, so you can drop a short loop in for your
presentation without publishing copyrighted audio to GitHub; the submitted
repo still runs with the built-in loop. For a track you *want* to publish, use
royalty-free / Creative Commons music and credit it here. See
`assets/music/README.md` for details and an ffmpeg extraction example.
