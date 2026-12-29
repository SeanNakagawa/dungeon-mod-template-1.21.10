# Dungeon Mod

Co-op roguelike dungeon RPG for Minecraft Java 26.3 (Fabric, Java 25, Mojang names). `master` is an old template: never use or change it. The code is on `work` (changes go here first) and `dungeon-26.3` (release).

## Documents
Open only the ones the task needs, and only the section that matters.

| File in `docs/` | For |
|---|---|
| 00_MASTER_OVERVIEW | What the game is, its state, vocabulary |
| 01_GAME_DESIGN | Runs, stats, damage, loot, upgrades, scoring |
| 02_WEAPONS | Every weapon, uniques, sets, reforges, evolution |
| 03_CLASSES | Classes, abilities, trees, spells |
| 04_ENEMIES | Creature look and attack rules, enemies, minibosses, Seven Sins |
| 05_BOSSES | Boss rules, all ten floors, the story |
| 06_ROOMS | Room sizes, events, modifiers, secrets, boss places |
| 07_TECHNICAL_ARCHITECTURE | Where code is, how to add things, tests |
| 08_CURRENT_TASKS | What's done, stand-ins, missing, TBD, undecided ideas |
| 09_RULES_AND_WORKFLOW | Design rules, rejected ideas, GitHub flow |

For numbers, the code wins over the documents. For design rules, ask Sean. If sources conflict, say so.

## Status of a design
| Word | Means | Where it says so |
|---|---|---|
| Final | Designed and approved. Don't change it without asking | Described in 02 to 06, and in none of the lists below |
| Stand-in | Works, but Sean will design the real one. Never call it finished | "Stand-ins to replace" in 08, "placeholder" or "stand-in" in 01 to 06 |
| Not in yet | Asked for, not built | "Asked for, not in yet" in 08 |
| Idea | Nothing decided | "Ideas" and "Loot management" in 08 |
| TBD | Sean hasn't answered. Never fill it in | "TBD" in 08 |
| Rejected | Don't bring it back | "Rejected or replaced" in 09 |

If the lists don't settle it, ask. A design being final doesn't make its numbers final: balance is still guesswork.

## Always
- Designs come before code. Nothing with a look or a new mechanic is built before Sean approves the design.
- Changes to `docs/` need Sean's approval. Propose them, 08 nearly always.
- Check the code before saying something is in the game.
- This repo is public. Nothing private goes in it.
