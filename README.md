# Dungeon Mod

Classes, a town, and co-op dungeon runs for Minecraft Java 26.3 (Fabric). Early days: one class, one dungeon.

## Play it

**From the source (Windows):** install JDK 25 (Temurin) with "Set JAVA_HOME" ticked, download this branch as a ZIP, extract it, and double-click `run.bat`. It gets the newest version before every launch. The first launch takes a while.

**In your own Minecraft:** you need [Fabric Loader](https://fabricmc.net/use/installer/) 0.20.1 or newer for 26.3. Put these in your mods folder:

1. [dungeon-mod.jar](https://github.com/SeanNakagawa/dungeon-mod-template-1.21.10/releases/latest/download/dungeon-mod.jar)
2. Fabric API for 26.3
3. Player Animation Library for 26.3 (1.3.1 or newer)

Make a new Survival world. You start in town with the berserker kit. Everyone in town presses Y, and the run begins.

## Controls

All under Dungeon Classes in the controls menu. They only take over while you hold a class weapon.

| Button | Berserker |
| --- | --- |
| Left click: primary | Right, left, then a spinning slam. Hold to keep swinging |
| Right click: secondary | Shoulder Charge. Nothing can hurt you during it. 4 seconds |
| G: ability 1 | Red Cyclone. 40 mana, 8 seconds |
| Z: ability 2 | Blood Rage. Costs 20% health, 16 seconds |
| Q: ultimate | Worldbreaker. Charges as you deal damage |
| Left Control: extra | Nothing yet |
| Y: ready up | Takes you to town if you're somewhere else |

Commands: `/dungeon town`, `/dungeon ready`, `/dungeon kit`, `/dungeon leave`.

## Where things are

- `Hero.java`: mana, cooldowns and the berserker's moves, with the numbers to tune at the top.
- `Dungeon.java`: ready up, rooms, the boss, loot, and going down.
- `Places.java`: builds the town and arena. Raise a VERSION to rebuild it in old worlds.
- `client/CombatAnimation.java`: how the player moves. `client/Hud.java`: the bars.
- `src/gametest`: plays a whole run by itself on every push.
