---
name: design-weapon
description: Design a weapon or change a weapon's design for the dungeon mod - its identity, left click, right click, unique effect or look. Use for new weapon types, new uniques, or a missing or replaced right click. Design only, no code. To put an approved design in the game use build-weapon; to judge numbers use review-balance.
---
# Design a weapon

The result is a design Sean has approved. Don't write game code.

## Read
1. `docs/02_WEAPONS.md`: "Rules", and the table for the weapon's group (Melee, Ranged or Magic). For a unique, also "Uniques and who drops them".
2. `docs/08_CURRENT_TASKS.md` and "Design rules" and "Rejected or replaced" in `docs/09_RULES_AND_WORKFLOW.md`.
3. Only if it matters: that class in `docs/03_CLASSES.md`, or "Stats and damage" in `docs/01_GAME_DESIGN.md`.

If the weapon already exists, also read what it does today: its line and `primary()` text in `WeaponType.java`, and its case in `Arsenal.java`.

## Before designing
- Give the status of everything the design builds on, using the status table in `CLAUDE.md`.
- A type's left and right click are the default for every future weapon of that type. Changing a final one is a redesign: ask first.
- If the request touches something TBD, ask. If it touches a rejected idea, say so.

## Design
Offer about three versions that play differently, not one version with three sets of numbers. For each:
- **Identity:** one sentence on what it feels like, and the nearest existing weapon and how this one differs.
- **Input:** left click, right click, and what holding, letting go or pressing again does.
- **Meter or cooldown,** if it has one.
- **Choice:** when a good player uses it and when they hold it back.
- **Readable:** what the player, teammates and enemies see and hear.
- **Edge cases:** bosses that can't be carried or stunned, walls, one weapon or two, playing alone.

Then recommend one. Numbers are starting points: take them from similar weapons and mark them as guesses.

If the look is part of the job, show the versions as pictures or a page Sean can open, with different shapes, not recolors.

## Finish
1. Sean picks. Polish the pick until he approves it.
2. Propose the exact change to `docs/02_WEAPONS.md` and `docs/08_CURRENT_TASKS.md`. Apply it only after he agrees.
3. List what is still TBD. Building it is `build-weapon`, once he says so.
