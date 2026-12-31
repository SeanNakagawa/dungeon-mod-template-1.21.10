# Current Tasks

State on 30 Dec 2026. Last release: 30 Dec, all tests passed. **Update this file whenever something is finished or decided.**

## Done
- Systems: classes, levels, trees, abilities menu, stats, rarities, equipment, sets, uniques, reforging, evolution, loot filter, run and permanent upgrades, reward pool, collections, scoring, results, TAB board, pings, combos, revive.
- Dungeon: layouts, events, modifiers, secrets, altars, traps, merchants, portal, exit.
- Weapons: all melee and ranged types with right clicks, Hook Swords, War Hammer, Guard Spear, 8 two-spell mage weapons.
- Monsters: 16 enemies (33 looks), 7 minibosses, Hollow Stag, Graven Reliquary, Hanged Seraph, Aurelia (the whole fight in the Gilded Hall, with her three servants; Sean played it on 29 Dec, it felt great, and his changes are in), Elias (floor 9, all five stages and scenes in three places; Sean played it on 30 Dec, it felt great, and his changes to the library opening are in), full floor 10 with story, training dummies.
- **Assassin**, the Berserker's first path: Velocity, 11 abilities, 5 ultimates, own sounds. Released 29 Dec. Sean played it and it feels great. Balance numbers and tree levels are still guesses.
- **Vanguard**, the Berserker's second path: Defiance, the stored charge and all 15 abilities. Sean played the first four on 29 Dec, and his changes are in. He hasn't played the other eleven yet. Numbers and tree levels are guesses.
- Throne room with 19 new blocks and their own creative tab.
- 44 decoration blocks for building rooms, five of them with moving vines (list in 06). Released 30 Dec, all tests passed. Sean hasn't seen them in the game yet.

## Next, waiting on Sean
1. **Play the new content** (floors 6, 8, 9 and 10, four new minibosses) and say what feels off. Easiest: `/dungeon unlock`, pick a floor, `/dungeon boss`.
2. **Two-player test** of revive, combos, story sync, Rootbound Prison, Aurelia's fight and Elias's fight.
3. Which design to explore next: real rooms, a boss for floor 1, 3, 5 or 7, Marksman abilities, or skill trees.

## Stand-ins to replace
| What | Now |
|---|---|
| Normal rooms | generated boxes; Sean builds real ones (sizes in 06) |
| Bosses 1, 3, 5, 7 | working fights with simple bodies |
| Elias's intro | a few camera shots down the library, until Sean designs the opening |
| Elias's drops | the Pale Magister's, until Sean decides |
| Ember room enemies | vanilla mobs |
| Marksman abilities | all but Deadman's Reel |
| Skill trees, all three | simple stat nodes |
| Mage starter kit and demo weapons | simple versions |
| Run upgrades | first set, mostly stats |
| Set armor art | recolored Berserker armor |
| Lore pages in archives | written for the old bosses, don't match the Wizard's story |

## Asked for, not in yet
- **Vanguard:** ultimates and upgrades (upgrades are only ideas so far).
- **Ravager**, the Berserker's third path: no design yet.
- Seraph: long entrance hallway that gets more and more overgrown, and its "Grasping Mass" attack.
- Throne room: the long entrance hallway is only the nave.
- Procession: breaking single lanterns. Pallbearer: breaking off limbs.
- Gatekeeper: a real one-sided shield (now it just takes less damage), and walking sideways (model c walks forward).
- Envy copies by distance, not by what actually hit it last.
- The Handcannon has no right click of its own.
- New bosses and minibosses have no unique weapons of their own.

## Known rough edges
- **Balance is guesswork**, above all Mage damage and mana, new boss health, all of Aurelia's and Elias's numbers, the 60 s Sins phase and the 50 s Reclaimed timer.
- Two invented film lines: "Now. Where were we." and "No, wait—". Keep or cut?
- README mistakes: says "nine bosses" (there are ten), says any other pair of ultimates gives Resonance (only two of the same do), calls the longbow's right click Hunter's Focus (it's Eagle's Focus), says K changes class (the Class Trainer does), says Lance Dash lasts 4 s (3.5 s), and calls the Brothers Hollow "the Twins".
- The War Hammer's tooltip in the game says only swings that hit build Momentum. Every swing does, hit or miss.

## TBD: don't fill these in, ask Sean
- The final loot management system (ideas below)
- Enemy and boss scaling up to 6 players
- Stat cap values (the code has caps, nobody confirmed them)
- How long a floor and a boss should take
- Plans for music, and for sound beyond the Assassin's and the Vanguard's (theirs are the mod's only own sound files so far)
- Which floors, bosses and classes have been played
- Whether the spear goes through the Knight's chest or stomach
- Aurelia: who the people in the life vessels were
- Elias: what he says after the bouquet (shown as "..." now)
- Elias: whether the Pale Magister is really gone for good, and what happens to his drops and lore page
- Elias: whether his manifestations can hurt him, what happens to downed players in his scenes, and whether Elizabeth is really there at the end
- Elias: a setting to turn Spatial Distortion down for people who get motion sick

## Loot management: ideas, nothing decided
Only one rule is fixed: **valuable items are never silently destroyed by default.** What counts as valuable is TBD.
| Idea | In the game today |
|---|---|
| Pickup filters by rarity and item category | Yes, also by class, stat, sets, uniques and special effects |
| Filtered items disappear after a while instead of following you | No timer. They're destroyed on reaching you, or when the run ends. Sean saw them follow him, cause not found yet |
| Optional automatic salvage of chosen unwanted items | No, one at a time at the Blacksmith |
| Protection for Legendary, Mythic, unique and favorited items | The first three are safe from the filter. Locked items can't be salvaged or moved by sorting |
| Better sorting | Basic sort buttons |
| Bulk salvage | No |

## Ideas mentioned, nothing decided
More weapon rarities with their own secondaries, more traps (arrows, gas, falling blocks, blades), more ultimate combos, rewards unlocked by leveling, boss-only magic, more dungeon themes after the catacombs.

**Assassin upgrade nodes:** Velocity stays full longer, start fights with some Velocity, teammates behind you run faster, weapon hits at full Velocity cut through to the enemy behind, a fifth Flashstep charge, Ricochet without the way back, a burst where you left with Rewind, Perforation leaves a mark that Aftershock sets off.
**More ways to unlock abilities** than the skill tree.

## Decisions worth remembering
- Up to 6 players, and comfortable with fewer.
- The friend is fine with the 44 spells being reusable. Sean may replace some or all of them later.
- The longbow's right click is called Eagle's Focus.
- Spells have no crits. Rend belongs to throwing weapons, not the tree. Class changes at an NPC. Orbs are Epic and up.
- Picks: Hay Squire dummy, Walking Belfry Dreadringer, Stag b/c/d, blonde Aurelia with the simple Minecraft face, "Veiled" Seraph, Headsman c, Procession a, Pallbearer a and c, Gatekeeper a and c, darker Wizard, mixed Reclaimed, Gilded Hall without windows, Chrysalis life vessels, the Dial shield, and Porcelain Handmaid, Vanity Moth and Kept One as Aurelia's servants, Elias's Fallen Scholar robes, and faces drawn smoothly without a nose for human characters.
