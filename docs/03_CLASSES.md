# Classes

Three classes, each with its own level (max 50), points and tree. Everything here is in `HeroClass`, `SkillTree`, `Abilities`, `Magic`. Max two abilities (G, Z) and one ultimate (Q) equipped, chosen in the J menu.

**Status:** Berserker is finished. Mage has its spells but not its balance. Marksman has finished weapons, but its abilities are placeholders. **All three skill trees are placeholders,** except the Assassin and Vanguard paths in the Berserker's. No ability costs mana for now (see 01), so the mana numbers here only count once it's back.

## Berserker (melee; hits harder the more it's hurt)
Start: +30 health, +15 Strength, +60 Bloodlust. Per level: +4 health, +2 Strength.
| Ability | Slot | Cost / cooldown | What |
|---|---|---|---|
| Red Cyclone | G | 40 mana / 8 s | Spin, drag enemies in, blast them out |
| Blood Rage | Z | 20% health / 16 s | 8 s: +40 Strength, +35% attack speed, +20% speed, 6% lifesteal |
| Worldbreaker | Q | ult | Front flip into the ground, three shockwaves |
| Axe Throw (lv 4), Endless Rage (ult, lv 12) | tree | | Placeholders |

Tree: Might, Thick Skin, Blood Hunger, Wide Arcs, Keen Edge, Frenzy, Leech, Iron Will, Second Wind, plus the abilities above.

### Assassin (a path in the Berserker's tree)
A speedster, not a hidden killer: hard to catch, hits from every side, gets out again. Works with any weapon. Sean's design. He played it on 29 Dec and it feels great. Balance numbers and tree levels are still guesses.

**Paths:** the Berserker gets three that lock each other out: Assassin, Vanguard and Ravager. The Assassin and the Vanguard (without ultimates and upgrades) are in the game. A path is a branch of the tree, not a new class: you keep Red Cyclone, Blood Rage and Worldbreaker. To change path, reset the tree, free in town.

**Velocity** (level 5) is its passive, see 01. From 80% every ability below uses its full version.

| Ability | Slot, level | Rest | What | Full Velocity |
|---|---|---|---|---|
| Flashstep | G, 4 | 3 s a charge, holds 4 | 7 block dash around enemies, through them only when there's no gap. No damage, you can be hit | Nudges aside everyone you pass |
| Ricochet | Z, 4 | 8 s | Off one enemy to the next, then back. One hit each, both if it's alone | One more enemy |
| Dead Stop | Z, 4 | 7 s | Race at an enemy and stop, the air throws it back | Everyone in front is thrown as far |
| Updraft | G, 8 | 6 s | About 6 blocks straight up. No damage | For half a second, flick aside from whatever would hit you |
| Sonic Break | Z, 8 | 6.5 s | Straight through everyone in a 9 block line | 13 blocks, harder |
| Crosscut | G, 8 | 10 s | Zigzag up a 15 block lane, four passes | Six passes |
| Rewind | G, 9 | 14 s, once you're back | Leaves a copy. Press again, or wait 6 s, to be back there with exactly the health you had | None |
| Perforation | Z, 9 | 12 s | One enemy from every side, six hits. Nothing can hurt you | Nine hits |
| Aftershock | G, 9 | 9 s | 8 block rush, 0.8 s later the air behind you snaps shut | 12 blocks, harder |
| Velocity Vault | Z, 12 | 12 s | Run up to 5 s to store its own charge, then jump 5 to 16 blocks and burst where you land | Also bursts where you jump |
| Windbreak | Z, 12 | 12 s | 10 blocks out and back. Pushes who's ahead, pulls in who's beside you | Stronger wind |

| Ultimate | Level | What | Full Velocity |
|---|---|---|---|
| Eyewall | 10 | Run a storm around everyone for 3 s, 5 blocks around you | 7 blocks, harder |
| Chain Reaction | 10 | 21 cuts, shared between up to 7 enemies | 32 cuts, up to 8 |
| Negative Zone | 10 | 1.2 s of charging (you can be hit), then everyone is dragged to where you pressed Q and it bursts | Bigger blast |
| Thousandfold Assault | 12 | One enemy, 3 s, nothing can hurt you. The last strike hits everyone in the circle | More of you, harder end |
| Terminal Incision | 14 | Up to three aimed cuts through the room, left click for each. 4 s to wait each time, and you can be hit. Right click before the first calls it off for 25% charge | Longer and wider |

### Vanguard (a path in the Berserker's tree)
A frontline bruiser: gets in, takes hits and turns them into its own. Not a passive tank. Works with any melee weapon. Sean's design. Played by Sean on 29 Dec: feels good, with changes to Groundbreaker, Bulldoze and Power Absorption that are in the table. Everything from Landfall down was added after that and he hasn't played it yet. Numbers and tree levels are guesses.

**Defiance** (level 5) is its passive and the **stored charge** its reward for blocking, see 01. Weapon combos and cutting attacks are kept for Ravager.

| Ability | Slot, level | Rest | What |
|---|---|---|---|
| Groundbreaker | G, 4 | 6 s | 9 block leap the way you move, over gaps and low walls, hits 3.5 blocks around the landing. Standing still: a stomp, 4.5 blocks around, that stops small enemies' attacks |
| Bulldoze | G, 4 | 12 s | 2 s run of about 18 blocks, A and D steer, 30% less damage taken. Ends in a hit 5 blocks all around, harder for each enemy run into |
| Power Absorption | Z, 4 | 10 s, once the arms are down | Arms up for up to 5 s: stops 55% from the front and stores it. Stopping 40% of your health is a full charge |
| Iron Bastion | Z, 10 | 18 s, once it's over | Kneel for up to 4 s: 70% less damage from every side, heals 3% a second while enemies are close. Then one blast, 4 to 7 blocks and 0.8 to 4 times a normal hit, by how much you took |
| Landfall | G, 8 | 9 s | Leap where you look, 10 blocks, or 6 far and 5 high looking up. Hits 4.5 blocks in front, 1.8 times. Each enemy hit stores 10%, a miniboss 20%, a boss 30% |
| Calibrated Severance | Z, 8 | 10 s, less 1 s for each success | Press right before a hit (0.35 s): you take nothing, they take twice as much, 3% of its health at most for a boss. Shots fly back. Up to five in a row. A miss locks attacks for 0.6 s |
| Challenge | G, 8 | 16 s | Everyone within 8 blocks has to come and fight you for 4 s, a miniboss 2.5 s. A boss aims its next attack at you |
| Razor Ward | Z, 9 | 14 s, once it's over | Up to 4 s nearly standing still: stops 45% from the front, blades of air at up to three enemies within 5 blocks, twice a second |
| Defiant Counter | Z, 9 | 14 s, once it's over | Up to 4 s at half speed: stops 60% from the front, and whoever hits you up close is kicked 4 blocks away |
| Guardian's Wall | Z, 9 | 18 s, once it's gone | 8 s wall of force, 5 wide and 3 high, with as much health as you. Stops shots and swings from its far side. Your team walks and shoots through, enemies walk through slowly |
| Seismic Rupture | G, 10 | 18 s | Crack 6 long and 3 wide, 1.6 times. A stone wall 7 wide and 3 high at its end for 6 s that stops everyone and every shot, yours too. Three hits break it, or one big one. Bosses walk through. Never in a doorway |
| Intercept | G, 10 | 16 s, once it's gone | A shield on a teammate within 20 blocks: a quarter of your health for 5 s. If enemies break it, it hits 4 blocks around them and stores 60% for you |
| Skybreaker | G, 12 | 16 s from landing | 5.5 blocks up, hang for up to 3 s, then down on the circle, up to 14 blocks away. 2.4 times in the middle, 60% of that at the edge of 4 blocks. Shots reach you up there, nothing does on the way down |
| Unbreakable | Z, 12 | 20 s, once it's over | 12% less damage and 3% more for each enemy close, up to 30%, and hard to push. 5 to 8 s. You can do everything else with it |
| Rally | G, 12 | 20 s | Teammates within 10 blocks take 20% less damage for 5 s, you hit 5% harder for each, up to 25%. Needs a teammate. Replaces War Cry |

Rules: one block at a time. If it's interrupted nothing goes off. Only Skybreaker's way down makes you untouchable.
Look: dust and sparks on almost every ability attack, stone only when nearly fully charged (Seismic Rupture always). The arms are energy, never worn armor. Unbreakable and Intercept are orange plates, Guardian's Wall is blue force with an orange edge.
Not in yet: see 08.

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
