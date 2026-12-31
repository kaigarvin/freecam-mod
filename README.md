# Popcord's Freecam

A smooth free camera for Minecraft Java Edition. Your character stays where it is while you look around.

| | |
| --- | --- |
| Minecraft | 26.3 |
| Mod loader | Fabric Loader 0.19.5 or newer |
| Required | Fabric API 0.170.0 or newer, for 26.3 |
| Optional | Mod Menu 21 or newer, for the settings screen |
| Side | Client only. Servers do not need it. |

## Install

1. Install Fabric Loader for Minecraft 26.3.
2. Put these in your `mods` folder: `popcords-freecam-1.0.0+26.3.jar`, Fabric API, and Mod Menu.
3. Start the game with the Fabric profile, join a world and press **F8**.

Do not use the file ending in `-sources.jar`. It only contains the source code.

## Controls

| Key | Action |
| --- | --- |
| F8 | Turn freecam on or off |
| W A S D | Move the camera |
| Space | Up |
| Left Shift | Down |
| Left Control (hold) | Speed boost |
| Mouse | Look around |
| Scroll wheel | Change camera speed |

Change any key in **Options > Controls > Key Binds**, under *Popcord's Freecam*. The camera keys are separate
from your walking keys, so sharing W A S D is not a conflict.

## Settings

Open **Mods > Popcord's Freecam > Configure**. Changes save when you leave the screen, to
`config/popcord_freecam.json`. The keys are saved in Minecraft's own `options.txt`.

| Setting | Default | Range |
| --- | --- | --- |
| Toggle Key | F8 | Any key or side mouse button. Turns red if something else uses it. |
| Camera Speed | 10 blocks/s | 1 to 100 |
| Vertical Speed | 8 blocks/s | 1 to 100 |
| Speed Boost | 3x | Off, or 2x to 10x |
| Smooth Movement | On | |
| Acceleration | 6 | 1 to 10 |
| Deceleration | 6 | 1 to 10 |
| Show Player | On | |
| Scroll Changes Speed | On | |
| Exit on Damage | On | |

## Good to know

- Your character is still in the world. It can be hurt, pushed by water or mobs, and will fall if it was in the air.
- Attacking, mining, using, picking, dropping and swapping items are blocked in freecam. Number keys still change
  the hotbar slot, and you can still open your inventory.
- If a movement key is held when you leave freecam, your character waits until you let go before it can walk.
- Freecam turns itself off when you die, respawn, change dimension, disconnect or start spectating something.
- You only see chunks the server has already sent for your character's position.

## Privacy and multiplayer

- The mod registers no network channels, sends no packets of its own and does not change any of Minecraft's packets.
- While it is on, the server sees a player who has let go of the movement keys and is standing still.
- This does not make the mod undetectable, and it does not try to get around anti-cheat. Many servers ban freecam,
  so check the rules first.

## Build it yourself

You need JDK 25 and an internet connection.

- Windows: `gradlew.bat build`
- macOS or Linux: `./gradlew build`

The mod appears in `build/libs/`. Gradle downloads itself, Minecraft and Fabric the first time.

`runClient` starts a test copy of the game with the mod. `runClientGameTest` starts the game and checks freecam
automatically: the F8 toggle, all six directions, that the player does not move, the settings screen, and saving.

Without a JDK, upload the project to a GitHub repository. The included workflow builds it and attaches the mod to
the run under **Actions**.

## Code layout

| Package | Purpose |
| --- | --- |
| `camera` | Camera movement, turning freecam on and off, safety checks |
| `input` | Key bindings, scroll wheel, holding the player still |
| `config` | Saved settings and the settings screen |
| `integration` | Mod Menu |
| `mixin` | The small hooks into Minecraft |

Licensed under MIT.
