# Dungeon Mod

Classes, a town, and co-op dungeon runs for Minecraft Java 26.3 (Fabric). Early days: a finished berserker, placeholder mage and marksman kits, and five floors of randomly generated dungeon.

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
| Y: ready up | Takes you to town if you're somewhere else. In a dungeon, opens an upgrade you haven't picked yet |
| K: skill tree | Spend points, swap abilities, change class |

Commands: `/dungeon town`, `/dungeon ready`, `/dungeon kit`, `/dungeon leave`. With cheats on, for testing: `/dungeon xp <amount>`, `/dungeon coins <amount>`, `/dungeon unlock` (all floors), `/dungeon reward` (pick 1 of 3), `/dungeon cutscene boss_intro`.

Don't run it together with the tricking mod yet. They use some of the same keys.

## Classes, stats and skills

- Berserker is the real one. Mage and Marksman are placeholder kits, there to prove magic and bows work. Each class has its own level, points and tree.
- Any class can use any weapon. The wrong one does 60% damage. Off-class Arcana, Mending, Deadeye and Longshot count for half.
- The inventory shows five stats where the crafting grid was. "All stats" opens the rest. Click a stat's square to choose your five.
- Stats come from your class, skills, weapon, armor, upgrades found in the dungeon, and temporary buffs. They're all listed in `Stat.java`, and every damage number is worked out in `Formulas.java`.

## The dungeon

Every run is a new layout. You start in a safe room. Clearing a room opens its other doors, and every room behind them already has its mobs. Clear enough rooms (about 60%) and the boss door opens. When everyone stands in the portal, the party goes to the arena. Beating the boss unlocks the next floor, which is bigger and tougher.

Mobs and bosses drop coins, gems, gold bars and crowns. Walk near them and they're added to your coins. Upgrades that last until the run ends:

- Now and then a mob drops a health, armor or mana shard. Whoever grabs it, everyone gets it.
- Every second cleared room gives everyone a pick of 1 from 3.
- Shrine rooms do the same with your own class's upgrades.

| Floor | Grid | Rooms, about | New rooms |
| --- | --- | --- | --- |
| 1 | 3x4 | 8 | Crypt, Bones, Nest, Treasure, Shrine |
| 2 | 4x4 | 11 | Barracks |
| 3 | 4x5 | 13 | Ember |
| 4 | 5x5 | 17 | |
| 5 | 5x6 | 20 | |

### Building rooms

The rooms are stand-ins until there are real builds. To fit, a build needs these sizes:

- The grid is 24x24 blocks per cell, with the outer ring as wall. Inside, a one-cell room is 22x22, a two-cell room is 46x22 and a four-cell room is 46x46. An L is a four-cell room with one corner missing.
- 9 blocks of air from floor to ceiling.
- Doorways are 4 wide and 5 tall, in the middle of a cell's side. Any side can get one, so keep the middle of every side clear.

## Adding things

**A boss or a mob with attacks.** Give any mob a brain and hand it attacks. Later phases start at a share of its health, and it can't be hurt while it changes.

```java
Brain.give(mob)
	.phase(1.0, Attacks.slam(24, 5, 40), Attacks.charge(22, 3, 14, 35))
	.phase(0.5, Attacks.shockwave(22, 3, 3.5, 35), Attacks.volley(18, 12, 360, 3, 20, 0xB06CFF));
```

Ready-made: `slam`, `charge`, `shockwave`, `swipe`, `barrage`, `volley`, `summon`. The first number is mostly the warning time in ticks (20 is a second). Ground warnings come from the same shape as the hit, so what you see is what hurts. For a new attack, use `new Attack(...)` and copy one from `Attacks.java`.

**A cutscene.** One line per shot in `Cutscene.java`: how long, where the camera starts and looks, where it ends and looks. Play it with `Cutscenes.play`.

**A spell or ability.** Add it in `Abilities.java`. `Spell.java` and `Bolt.java` have the building blocks: beams, zones, chains, fans, rings and projectiles. `Status.java` has burn, bleed, chill, freeze, stun, weak and exposed.

**A skill.** One line in `SkillTree.java`. The screen draws itself from it.

**An upgrade.** One line in `Boon.java`.

## Where things are

- `Hero.java`: one player's class, stats, mana, cooldowns and the berserker's moves.
- `Stat.java`, `Formulas.java`, `Combat.java`: the stats, the math, and hits.
- `Gear.java`, `ModItems.java`: the items and what they give.
- `Progress.java`: what's saved. `Riches.java`: what coins look like.
- `Dungeon.java`: ready up, clearing rooms, which mobs live where, the portal, the boss, and loot.
- `Layout.java`: plans a dungeon: sizes per floor, room shapes, doors, and what each room is.
- `Rooms.java`: turns the plan into blocks, and builds the arena. `Places.java` builds the town.
- `client/`: the screens, bars, damage numbers, ground warnings, camera and animations.
- `src/gametest`: plays all five floors by itself on every push.
