# Colored Hitboxes

A Forge 1.8.9 client mod that draws a wireframe hitbox around other players,
colored to match their dyed leather chestplate (the way team color is shown
in games like Hypixel Bedwars). Players without a dyed leather chestplate
get a plain white box. Hitboxes respect depth like vanilla's F3+B debug
boxes (occluded by blocks) and automatically skip NPCs such as shopkeepers.

## Features

- Sets Hitbox Color to the color of the team in bedwars
- Falls back to white if the chestplate isn't leather or isn't dyed.
- Renders in the vanilla F3+B hitbox style 
- Basic Antibot for NPC's.
- Toggle on/off in-game at any time.

## Usage

Run the following in chat or console to toggle hitboxes on/off:

```
/hitboxes
```

## Building

This project uses ForgeGradle. From the project root:

```
./gradlew build
```

The output jar is written to `build/libs/coloredhitboxes-1.0.jar`. Drop it
into your `mods` folder for Forge 1.8.9.

## Requirements

- Minecraft 1.8.9
- Minecraft Forge 1.8.9 (or compatible)
