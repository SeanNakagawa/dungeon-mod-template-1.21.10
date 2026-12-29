# Classes

Three classes, each with its own level (max 50), points and tree. Everything here is in `HeroClass`, `SkillTree`, `Abilities`, `Magic`. Max two abilities (G, Z) and one ultimate (Q) equipped, chosen in the J menu.

**Status:** Berserker is finished. Mage has its spells but not its balance. Marksman has finished weapons, but its abilities are placeholders. **All three skill trees are placeholders.**

## Berserker (melee; hits harder the more it's hurt)
Start: +30 health, +15 Strength, +60 Bloodlust. Per level: +4 health, +2 Strength.
| Ability | Slot | Cost / cooldown | What |
|---|---|---|---|
| Red Cyclone | G | 40 mana / 8 s | Spin, drag enemies in, blast them out |
| Blood Rage | Z | 20% health / 16 s | 8 s: +40 Strength, +35% attack speed, +20% speed, 6% lifesteal |
| Worldbreaker | Q | ult | Front flip into the ground, three shockwaves |
| Axe Throw (lv 4), War Cry (lv 6), Endless Rage (ult, lv 12) | tree | | Placeholders |

Tree: Might, Thick Skin, Blood Hunger, Wide Arcs, Keen Edge, Frenzy, Leech, Iron Will, Second Wind, plus the abilities above.

## Mage (spells, eleven schools)
Start: −10 health, +60 mana, +3 mana a second, +20 Arcana. Per level: +2 health, +3 mana, +2 Arcana.
Starting kit (placeholders): Frost Field (G), Arcane Shield (Z), Starfall (Q).
Tree placeholders: Chain Spark (4), Blink (6), Empower (5, picks a teammate), Doom (7, picks an enemy), Crimson Ray (ult, 12), and stats Focus, Deep Well, Flow, Wards, Quick Hands, Blood Pact.

**Spell branches** hang from the **Spellcraft** node (level 2). Number = level needed. Looks come from a friend's spell pack ("44 spells"), rules and numbers were made up here and aren't balanced. Sean may replace some or all of these spells later. They stay as they are for now.
| School | Abilities | Ultimates |
|---|---|---|
| Fire | Flame Dance 2 (flames circle and dive), Salamander 5 (fire hare laps the enemies) | Firebird 10 |
| Water | Koi Pond 3 (heals teammates, fish hit enemies), Frostbloom 5 (ice flower shuts and bursts) | High Tide 10, White Silence 14 (freezes 3 s, then shatters) |
| Nature | Swarm Song 2, Ember Dandelion 4 (hurts, then healing flowers), Toadstool Hop 5 (launch yourself) | Heartwood 11 (tree that shoots and heals) |
| Dark | Puppet Strings 4 (lift and drop), Nightstep 6 (step behind them, leave a decoy) | The Long Night 11 |
| Arcane | Runewheel 3, Ward 5 (stops enemy shots, lets yours through) | The Grand Seal 12 (hardest single hit, slow) |
| Storm | Thunderhead 4 | Eye of the Storm 12 |
| Gravity | Fall Up 5 | Worldpull 13 |
| Time | Echoes 6 (copies of you keep shooting) | Twelve Strikes 13 (stored damage lands at the end) |
| Cosmic | Constellation 5 | Pocket Galaxy 13 |
| Void | Missing Pieces 6 | Broken Sky 14 |
| Blood | Heartbeat 5 | Red Harvest 14 (saves up life, then wings) |

Abilities cost 15 to 35 mana with 6 to 14 s cooldowns. The other 15 spells are the clicks of the eight mage weapons, see 02.

Rules: magic never crits, and bosses keep moving through freezes and stops but take the damage.

## Marksman (range, headshots, projectiles)
Start: +20 Deadeye, +25 Longshot, +10 crit chance. Per level: +3 health, +2 Deadeye.
| Ability | Slot | Status |
|---|---|---|
| Multishot, five arrows | G | placeholder |
| Mark Target, takes 25% more from everyone | Z | placeholder |
| Arrow Storm | Q | placeholder |
| **Deadman's Reel** (lv 4): harpoon pulls everyone hit into a handcannon blast | G | real |
| Backstep (lv 5), Dead Calm (ult, lv 12) | | placeholders |

Tree stats: Steady Aim, Far Sight, Weak Points, Light Feet, Scavenger, Quick Draw. Rend was removed from the tree, since it's now the throwing weapons' right click.

Foundations every new Marksman weapon should reuse: shared charge system and bar, instant-hit firing, headshots with enhanced crits, aiming modes (zoom, scope, sights), projectiles that stay in things.

## For new abilities
- Fit the class's fantasy, be readable to teammates, and have a visible windup or shape.
- Abilities that pick a target use the Overwatch-style lock-on: red for enemies, blue for allies, with key prompts.
- Every spell and ability explains itself in the J menu, in short plain lines.
