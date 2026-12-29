# Dungeon Mod: Master Overview

Read this first. It says what the game is, what state it's in, and which document to open for what. Written 28 Dec 2026 from the code on branch `dungeon-26.3` (commit `8f5d8f2`). If a document and the code disagree about a number, the code is right. If they disagree about a design rule, ask Sean.

## The game in one paragraph
A co-op roguelike dungeon RPG inside Minecraft Java 26.3 (Fabric). Inspired by Hypixel Dungeons, Overwatch (controls, ultimates, menus) and roguelikes. Players meet in a town, ready up, and go through one of 10 floors: a random grid of rooms, then a portal to a boss arena. Fights are fast, flashy and ability-based. Gear, levels, skill trees and permanent upgrades last. Run upgrades don't. Target: up to 6 players, and comfortable with fewer. First dungeon theme: **Overgrown Catacombs**.

## Facts
| | |
|---|---|
| Repo | github.com/SeanNakagawa/dungeon-mod-template-1.21.10 (public; the name is old, the mod is for 26.3) |
| Branches | `dungeon-26.3` = release, `work` = where changes go first, `master` = Sean's old code, **never touch** |
| Download | Release `latest`, `dungeon-mod.jar`, rebuilt by every green run on `dungeon-26.3` |
| Needs | JDK 25, Fabric Loader 0.20.1+, Fabric API 0.170.0+26.3, Player Animation Library 1.3.1+ |
| Code | Java, package `net.sean.dungeonmod`, about 36,900 lines |
| Play from source | `run.bat` (updates itself, then starts the game) |

## Which document
| File | Open it for |
|---|---|
| 01_GAME_DESIGN | How a run works, progression, stats, loot, upgrades, scoring |
| 02_WEAPONS | Every weapon, its two attacks, uniques, sets, reforges, evolution |
| 03_CLASSES | Berserker, Mage, Marksman: stats, abilities, skill trees, spells |
| 04_ENEMIES | Look and behavior rules, 16 normal enemies, 7 minibosses, Seven Sins |
| 05_BOSSES | All 10 floors, the story, the floor 10 finale step by step |
| 06_ROOMS | Layout, sizes for building rooms, events, modifiers, secrets, traps, throne room blocks |
| 07_TECHNICAL_ARCHITECTURE | Where code is, how systems fit, how to add things, tests, art pipeline |
| 08_CURRENT_TASKS | What's done, what's a stand-in, what's missing, what's next |
| 09_RULES_AND_WORKFLOW | Design rules, rejected ideas, GitHub flow |

`README.md` in the repo is the player-facing guide (controls, commands, balance file) and is kept up to date with every release.

## State in short
**Real and finished:** Berserker combat, all melee and ranged weapon types with their own right clicks (except Axe and Handcannon, which have none yet), 44 mage spells (looks and rules; Sean may replace some or all later), enemy AI, 16 enemies, 7 minibosses, bosses of floors 2, 4, 6, 8 and 10 with cutscenes, throne room, town, loot, menus, scoring, co-op revive and pings.

**Works but is a stand-in:** normal rooms (waiting for real builds), bosses of floors 1, 3, 5, 7 and 9, Marksman abilities, skill trees, run upgrades, most Mage numbers, Ember room enemies (vanilla mobs), set armor art.

**Not balanced at all:** damage and health everywhere, above all Mage and the new bosses. Real two-player testing hasn't been reported yet.

## Vocabulary
- **Run**: one trip into a floor. **Cell**: 24x24 blocks of the room grid. **Lair**: a miniboss's room.
- **Run upgrade** (code: `Boon`): pick 1 of 3, gone after the run. **Permanent upgrade** (`Upgrade`): bought once, equipped in slots.
- **Stand-in**: works, but Sean will design the real one.
- **Tick**: 1/20 second. **Shown health** is 5 times Minecraft's own health number.
