# Dungeon Mod

Classes, a town, and co-op dungeon runs for Minecraft Java 26.3 (Fabric). Early days: one class, and five floors of randomly generated dungeon.

## Play it

**From the source (Windows):** install JDK 25 (Temurin) with "Set JAVA_HOME" ticked, download this branch as a ZIP, extract it, and double-click `run.bat`. It gets the newest version before every launch. The first launch takes a while.

**In your own Minecraft:** you need [Fabric Loader](https://fabricmc.net/use/installer/) 0.20.1 or newer for 26.3. Put these in your mods folder:

1. [dungeon-mod.jar](https://github.com/SeanNakagawa/dungeon-mod-template-1.21.10/releases/latest/download/dungeon-mod.jar)
2. Fabric API for 26.3
3. Player Animation Library for 26.3 (1.3.1 or newer)

Make a new Survival world. You start in town with the berserker kit. Press Y to pick a floor and ready up. When everyone in town is ready, the run begins.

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

## The dungeon

Every run is a new layout. You start in a safe room. Walking into a room wakes up its mobs, and clearing it opens its other doors. Clear enough rooms (about 60%) and the boss door opens. Beating the boss unlocks the next floor, which is bigger and tougher.

| Floor | Grid | Rooms, about | New rooms |
| --- | --- | --- | --- |
| 1 | 3x4 | 8 | Crypt, Bones, Nest, Treasure |
| 2 | 4x4 | 11 | Barracks |
| 3 | 4x5 | 13 | Ember |
| 4 | 5x5 | 17 | |
| 5 | 5x6 | 20 | |

### Building rooms

The rooms are stand-ins until there are real builds. To fit, a build needs these sizes:

- The grid is 24x24 blocks per cell, with the outer ring as wall. Inside, a one-cell room is 22x22, a two-cell room is 46x22 and a four-cell room is 46x46. An L is a four-cell room with one corner missing.
- 9 blocks of air from floor to ceiling.
- Doorways are 4 wide and 5 tall, in the middle of a cell's side. Any side can get one, so keep the middle of every side clear.

## Where things are

- `Hero.java`: mana, cooldowns and the berserker's moves, with the numbers to tune at the top.
- `Dungeon.java`: ready up, waking and clearing rooms, which mobs live where, the boss, loot, and going down.
- `Layout.java`: plans a dungeon: sizes per floor, room shapes, doors, and what each room is.
- `Rooms.java`: turns the plan into blocks. `Places.java` builds the town.
- `client/StatsPanel.java`: the stats beside your inventory.
- `client/CombatAnimation.java`: how the player moves. `client/Hud.java`: the bars.
- `src/gametest`: plays a whole run by itself on every push.
