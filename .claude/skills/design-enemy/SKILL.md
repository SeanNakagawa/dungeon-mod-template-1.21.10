---
name: design-enemy
description: Design a normal enemy or a miniboss for the dungeon mod, or change one's design - its look, silhouette, behavior and attacks. Use for new creatures, Ember room enemies, and lair minibosses. Design only, no code. Floor bosses belong to design-boss.
---
# Design an enemy or miniboss

The result is a design Sean has approved. Don't write game code.

## Read
1. `docs/04_ENEMIES.md`: the look rules, "Attacks: the rules", "AI types", and the enemy or miniboss table to avoid repeats.
2. `docs/08_CURRENT_TASKS.md` and "Design rules" and "Rejected or replaced" in `docs/09_RULES_AND_WORKFLOW.md`.
3. Only if it belongs to a certain room: that room in `docs/06_ROOMS.md`.

For an existing creature, its Kind in `Beasts.java` shows what it does today. Search for its name instead of reading the file.

## Before designing
- Give the status of everything the design builds on, using the status table in `CLAUDE.md`.
- The look rules in 04 are final, with their written exceptions. Don't add an exception without asking.
- A model existing somewhere doesn't mean it was picked. Picks are in 04 and in "Decisions worth remembering" in 08.

## Design
Offer about three versions with different silhouettes and different ways to fight. For each:
- **What it was,** and what nature did with it.
- **Silhouette:** how you recognize it from far away.
- **Role:** AI type, and which existing enemy is closest and how this one differs.
- **Attacks:** two to four for an enemy. Each has a windup you can read, the hit, the recovery, and how to dodge it. They come from its body.
- **Where:** rooms and first floor.
- **Miniboss only:** one attack that gives players a choice or lets a teammate help, and what the opening is.
- **Edge cases:** playing alone, a full party, tight rooms.

Then recommend one. Health and damage are guesses: take them from the nearest creature and say so.

Show the versions as pictures or a page Sean can open. A creature isn't approved from text alone.

## Finish
1. Sean picks. Polish the look, then the movement, until he approves.
2. Propose the exact change to `docs/04_ENEMIES.md` and `docs/08_CURRENT_TASKS.md`. Apply it only after he agrees.
3. List what is still TBD. Don't start building until he says so.
