---
name: review-balance
description: Compare the dungeon mod's numbers and suggest changes - weapon damage, cooldowns, mana, enemy and boss health, upgrades, drops, scaling. Use when something feels too strong, too weak, too slow or too long, or to compare weapons, classes or floors. Suggests only, changes nothing.
---
# Review balance

The result is a comparison and suggestions. Don't change code, config or documents.

## Read
1. "Stats and damage" in `docs/01_GAME_DESIGN.md`.
2. The one table that covers what's being reviewed: 02 weapons, 03 classes and spells, 04 enemies, 05 bosses.
3. "TBD" and "Known rough edges" in `docs/08_CURRENT_TASKS.md`.
4. The real numbers. The code wins over the documents:

| Numbers | Where |
|---|---|
| Base attack, speed, reach | `WeaponType` |
| Right clicks, events, meters | `Config` |
| Damage math, level growth | `Formulas`, `Combat`, `Stat` |
| Spells | `Magic` |
| Enemies, bosses | `Beasts`, `Foe`, `BossFight` and that boss's own file |

## Compare
- Say what you compare: same rarity, same level, same class, no upgrades. Change one thing at a time.
- Show the calculation. For weapons: damage per second on one target, on a group, and with the right click on cooldown. Include windup, reload, and how hard it is to land.
- For survival: how many hits a player or enemy takes.
- Keep apart what's calculated, what Sean reported from playing, and what's a guess. Numbers can't show how something feels.
- A weapon that does less damage may be fine if it's safer, reaches further or helps the party.

## Don't assume
- There's no target for how long a floor or boss should take, party scaling is undecided and stat caps aren't confirmed, for as long as 08 lists them as TBD. Compare with other content instead of inventing a target. If the answer depends on one, ask.
- Bonuses add and conditional damage stops at 60%. Suggestions stay within the rules in 09.
- Prefer changing one number over adding a mechanic. If the identity is the problem, it's a design question.

## Finish
A short table: what, now, suggested, why, how sure. Largest problem first, and leave out what's fine.
- Say which suggestions Sean can try himself: anything in `Config` goes in `config/dungeon-mod-balance.json`, then `/dungeon reload`. Give him that text, ready to paste.
- Say which ones need a code change, such as base attack in `WeaponType`.
- Ask what to test in play, one or two things at most.
