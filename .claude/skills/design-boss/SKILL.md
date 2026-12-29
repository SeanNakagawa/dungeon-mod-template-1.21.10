---
name: design-boss
description: Design a floor boss for the dungeon mod, or change one's design - its main mechanic, phases, attacks, arena, story and look. Use for replacing the stand-in bosses on floors 1, 3, 5, 7 and 9, and for changes to the real ones. Design only, no code. Minibosses belong to design-enemy.
---
# Design a boss

The result is a design Sean has approved. Don't write game code.

## Read
1. `docs/05_BOSSES.md`: "Rules for every boss", "Floors", and that floor's own section. Read "The story" if the boss touches it. Read another boss's section only to check for overlap.
2. "Look: the rules" in `docs/04_ENEMIES.md`, and "Boss places" in `docs/06_ROOMS.md`.
3. `docs/08_CURRENT_TASKS.md` and "Design rules" and "Rejected or replaced" in `docs/09_RULES_AND_WORKFLOW.md`.

## Before designing
- Give the status of everything the design builds on, using the status table in `CLAUDE.md`.
- For a stand-in, ask whether its name and idea stay or the floor starts fresh. Don't assume either.
- Party scaling and how long a boss should take are TBD while 08 says so. Design around them, don't set them.
- The story in 05 is final. A new boss has to fit it.

## Design
Start with the question the boss asks the player, in one sentence. If another boss already asks it, find a different one. Offer about three concepts that differ in that question, not just in looks. For each:
- **Who it is** and why it's on this floor.
- **Main mechanic,** and how the player learns it without text.
- **Phases:** what each one adds or changes, not just more damage.
- **Attacks:** windup, hit, recovery, and how to dodge. They come from its body and story.
- **Arena:** what it uses from the room.
- **Alone and in a party:** the mechanic has to work for one player.
- **Intro and death.**

Then recommend one. Health, damage and phase shares are guesses, and say so.

Show the look as about three really different versions on pictures or a page Sean can open.

## Finish
1. Sean picks a concept, then a look. Polish, animate, and get his approval on each.
2. Propose the exact change to `docs/05_BOSSES.md` and `docs/08_CURRENT_TASKS.md`. Apply it only after he agrees.
3. List what is still TBD, and unique drops if it has none. Don't start building until he says so.
