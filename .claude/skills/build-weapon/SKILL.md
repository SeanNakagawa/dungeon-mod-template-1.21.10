---
name: build-weapon
description: Put an approved weapon design into the dungeon mod's code, with a test - a new weapon, a new type, a right click or a unique effect. Use only when Sean has approved the design and said to build it. If there is no approved design yet, use design-weapon first.
---
# Build an approved weapon

## Check first
- Find the approved design: Sean's own words, or a final entry in `docs/02_WEAPONS.md`. An idea, a TBD or a stand-in isn't one. If there's none, stop and offer `design-weapon`.
- If the design leaves something open that changes how it plays, ask. If it's only a number, pick one from a similar weapon, put it in `Config`, and tell Sean.
- Work on `work`, up to date with GitHub.

## Read
1. The weapon's own row in `docs/02_WEAPONS.md`, and "Rules" there.
2. `docs/07_TECHNICAL_ARCHITECTURE.md`: "Principles", "Adding things", "Testing", "Known traps".
3. The closest existing weapon's code, start to finish. Find it by name, don't read whole packages.

| Part | Where |
|---|---|
| Item and picture | `ModItems`, `src/main/resources/assets/dungeon-mod` |
| New type, left click text | `WeaponType` |
| Left click | `Arsenal`, or `Arms`, `Hammer`, `Spear`, `Hooks`, `Shots` |
| Right click | `Ability` at the top of `Abilities`, its type in `secondary`, code in `Arms` or `Shots` |
| Numbers | `Config`, under `weapons` or `marksman` |
| Pose and swing | `client/WeaponMotion`, `client/Swings`, `poses/` |
| Drops of a unique | `Drops`, `Collections` |

## Build
- Extend what's there. No second system for something that already exists.
- Damage only through `Combat.hit`, stats only through `StatBlock`. The server decides.
- What's shown and what hits use the same `Area`.
- Handle swapping weapons, dying, walls, bosses, and one weapon or two.
- Look up real 26.3 signatures. Don't guess names.
- Write both tooltips in short, plain words.

## Test
- Add a step to the test that covers its group: `ArmsTest` or `WeaponsTest` for melee, `MarksmanTest` for ranged, `SpellTest` for magic. Check the effect, not only that nothing crashes, and take a screenshot.
- Commit to `work` with `[only ThatTest]` in the message, so GitHub runs just that. Read the log for `PROBLEM` and look at the screenshots.
- If a test fails, fix the cause. Never weaken or skip the test.

## Finish
- Tell Sean what's in, how to try it, which numbers are guesses, and anything from the design that isn't in.
- Propose updates to 02 and 08, and to `README.md` if controls or content changed.
- Releasing to `dungeon-26.3` is a separate step: "GitHub" in `docs/09_RULES_AND_WORKFLOW.md`.
