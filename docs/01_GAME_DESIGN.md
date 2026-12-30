# Game Design

## Pillars
1. **Fast and flashy.** Hypixel Dungeons pace, Overwatch-like abilities, big readable effects.
2. **Still Minecraft.** Blocky player model, pixel textures, Minecraft-looking monsters and rooms.
3. **Dodge what you can see.** Every strong attack has a warning. Ground shapes come from the same area that hurts. Red = hurts you, blue = made by a player, blue-green = heals, gold = stand here.
4. **Builds, not multipliers.** Bonuses add up, they don't multiply each other. New upgrades should change how you play. More unlocked = more choices, not more power.
5. **Co-op without needing it.** Any party of classes works. Loot is per player. Everything also works alone. **Target: up to 6 players, and comfortable with fewer.**
6. **Bosses are mechanics,** not health bars.

## A run
Town → everyone presses Y (ready) → 3 s countdown while the dungeon builds → safe start room → clear rooms, doors open → about 60% of fights done opens the boss door → everyone stands in the portal → intro film → boss → 2 minutes to loot and read results (the ring under the arch goes home sooner).

- Beating a floor's boss unlocks the next floor. The party picks the floor.
- A run ends after 45 minutes ("the dungeon is falling apart").
- **Going down:** you crawl for 30 s. A teammate holds left click for 4.5 s to revive. After that you spectate. Alone, going down ends the run.
- Falling off the map costs 15% health instead of the run.
- Party scaling: +40% enemy health per extra player. That's the current number, not a decision. Enemy and boss scaling up to 6 players is TBD, and the code has no party limit yet.

## Controls (rebindable, only active with a class weapon in hand)
LMB primary · RMB secondary (the main hand weapon's own move) · **G** ability 1 · **Z** ability 2 · **Q** ultimate (charges with damage) · **Left Ctrl** extra (the orb's ability) · **Y** ready / open an upgrade pick · **K** skill tree · **J** choose abilities · **U** character (permanent upgrades, reward pool, collections, run upgrades) · **MMB** ping · **Tab** party board · **Alt+click** lock an item.
Class is changed at an NPC in town, not in the K menu.

## Stats and damage (`Stat`, `Formulas`)
- Melee = weapon Attack × (1 + Damage%) × (1 + Strength%) × (1 + Bloodlust% × missing health). Ranged uses Deadeye, plus Longshot from 6 to 24 blocks. Magic uses Arcana plus the school's own Arcana. **Magic never crits.**
- Crit: base 10% chance, +50% damage. Headshots always crit, and Crit Chance then becomes the chance of an **enhanced crit** (adds twice as much).
- Defense: damage × 100 / (100 + Defense).
- **Damage reductions add up**, they never multiply (Sean's rule). Together they stop at 75%, or 85% while a Vanguard block is up. Defense counts separately, before them.
- Multi-Hit, Multishot and Pierce are chances for extra hits, extra shots and going through (over 100% starts the next one).
- Any class can use any weapon: the wrong class does ×0.6, and off-class Arcana, Mending, Multishot, Deadeye and Longshot count half.
- All "more damage when…" effects together are capped at 60%.
- Max class level 50. XP to next level: 60 + 40 × level. Each class levels separately.
- Luck 100 doubles the odds of Rare and better.
- **Stat caps in the code today** (current values, not confirmed as design): Crit Chance 75%, Crit Damage 400%, Attack Speed 100%, Cooldown Reduction 50%, Lifesteal 25%, Damage Reduction 75%, Move Speed 60%, Mana Efficiency 50%, Multi-Hit 100%, Multishot 299%. Every other stat has one too, see `Stat`.

**Enemy level** = 1 + 5 × (floor − 1) + 0 to 3. Each level: +7% health, +5% damage, +1.5 Defense. Deeper floors also react faster, dodge more, attack more at once and know more moves.

**Mana is switched off for now:** no ability or spell of any class costs mana, they only have to recharge (`abilitiesCostMana` in `Config`). The Mana stat stays in the game. The Blood Pact weapon effect has nothing to do until mana is back.

**Velocity** (Assassin only, see 03) is a bar next to the abilities, 0 to 100%.
- Fills by 10% a second while you run. A movement ability adds 25%, at most once every 3 s.
- Holds for 1.5 s after you stop, then all of it drains in about 3 s. Weapon hits pause the drain, getting hit costs 10%.
- The fuller, the faster: up to 40% extra speed, **on top of** the 60% Move Speed cap.
- From 80%, Assassin abilities use their full version, until it falls below 65%.
- A click in the skill tree switches it off.

**Defiance** (Vanguard only) is the bar in Velocity's place, with six steps.
- Each enemy within 6 blocks fills one step, a miniboss three, a boss four.
- Each step: +3.5% melee damage and 2.5% less damage taken. Full: 21% and 15%.
- Once they're gone it holds for 2 s, then loses a step a second.

**Stored charge** (Vanguard): what Power Absorption stops charges the next weapon hit. Landfall and a broken Intercept add to it too. A full charge adds 2.5 times a normal hit, reaches 2 blocks farther and throws enemies about 5 blocks. It lasts 6 s, and a miss doesn't use it up. The arms show it as orange energy: a glow on the hands, then gauntlets and shoulder pads, almost solid when full.

## Statuses
Burn, Bleed, Chill, Freeze, Stun, Weak, Exposed, Poison, Slow, Root, Soaked, Cursed. Burn, Bleed, Chill and Poison stack to 5. Icons show on the HUD and over targets.

## Items
| Rarity | Drop weight | Power |
|---|---|---|
| Common (gray) | 34 | 1 |
| Uncommon (lime) | 30 | 1.15 |
| Rare (blue) | 21 | 1.35 |
| Epic | 10 | 1.6 |
| Legendary | 4 | 2 |
| Mythic | 1 | 2.5 |

- Each drop rolls ±6%, and the worst of one rarity still beats the best Attack of the one below. Gear never breaks.
- **8 equipment slots** beside armor: headwear, necklace, gauntlets, bracelet, 2 rings, belt, lantern. Any class. Hovering compares with what you wear.
- **Blacksmith:** salvage for Essence (Aether for magic items), spend it on reforging. Replaces enchanting.
- **Loot filter (how it works today):** darkens, sorts and shows upgrades. Nothing is destroyed until a filter is set. Then "Destroy the rest" is already on, unless you turn it off: loot that doesn't match flies to you and is destroyed when it reaches you, and what you never reached is destroyed when the run ends. Legendary, Mythic and uniques never are. **This isn't the final design:** Sean doesn't want valuable items silently destroyed by default. Ideas are in 08.
- Floor loot is visible only to its owner, except Legendary and Mythic, which everyone sees.
- Coins come from gems, gold and crowns that enemies drop, picked up by walking near.

Drop chances: normal enemy 2.5%, elite 18%, minibosses always. A cleared-out normal room has a 22% chance of a chest and 60% of crates. Treasure rooms and lairs always have a chest.

## Three kinds of upgrades (keep them separate)
**1. Run upgrades (`Boon`)** last until the run ends. Pick 1 of 3 after every 2nd fight, every lair and good event results. Shrines give your own class's. Everyone gets the same three. You choose which 15 (at least 6) can appear in the Reward Pool tab. Mobs also drop small health, armor and mana shards (3%) that everyone gets.
- All classes: Vigor, Plating, Fresh Legs, Spare Mana, Sharp Eye, Tempo, Clear Mind, Fortune, Glass Edge, Guardian Angel, Burning Soul, Inferno, Kindling, Rime, Shatter, Static.
- Berserker: Heavy Hands, Wide Swings, Red Mist, Vampire, Barbed Edge, Open Wounds, Red Harvest.
- Mage: Bright Spark, Overflow, Crimson Rite, Archmage, Echoing Mind, Thrifty.
- Marksman: True Aim, Long View, Hair Trigger, Bullseye, Splinters, First Blood.
- Synergy groups: Burn, Chill, Bleed. **These are placeholders.**

**2. Permanent upgrades (`Upgrade`)** are bought once (250 to 16,000 coins by rarity), can't be owned twice, and must be equipped. 6 slots, up to 9 (level 10 with any class, floor 5, floor 9). Loadout changes only in town.
- Town merchant: Padded, Light Step, Deep Breath, Sharp, Giantslayer, Finisher, Rush, Last Stand, Soul Sip, Quick Wits, Kind Hands, Steady Stance, Thick Blood, Clear Channel, Opening Move, and one "Study" per main school plus Lingering Flames, Stoke, Cold Snap, Deep Roots, Grave Debt, Far Arc.
- Dungeon peddler only: Thunderstep, Event Horizon, Second Skin, Treasure Nose, Glass Heart, Stone Heart, Borrowed Time, Phoenix (Mythic).
- Boss collections: Unburied Will, Old Growth, Unchained, Two as One, The Last Lesson.

**3. Skill tree** points, one per class level. See 03.

## Magic schools
Main six: **Fire, Water (and ice), Nature, Dark, Arcane, Storm.** Special: **Gravity, Time, Cosmic, Void, Blood.** The special ones come from bosses and secrets, and ordinary school bonuses don't help them (Blood has its own stat). Nobody is locked out of a school, but investing in one pays off most. Generalists must stay viable.

Reactions (each uses up the status): Storm on Soaked chains and stuns · Fire on Rooted or Poisoned bursts into flames · Water on Poisoned spreads the poison · Dark on Poisoned spreads a curse · Nature on Soaked roots.

## Score and ranks
Completion 25, speed 15, exploration 20, combat 15, survival 15, teamwork 10 (only with 2+). S 90, A 76, B 60, otherwise C. **A cleared run is never below C, and D/F only exist for lost runs.** Rank multiplies XP, Essence and Aether: S ×2, A ×1.6, B ×1.3, C ×1, D ×0.35, F ×0.15.

## Boss collections
1, 5, 10, 25 and 50 kills of a boss give rewards claimed under U: coins, essence, an upgrade, a title and finally its unique item.

## Ultimate combos
Two players with full ultimates within 24 blocks: look at the teammate, and both press Q within 4 s. Worldbreaker + Starfall = **Cataclysm**. Arrow Storm + Starfall = **Burning Rain**. Endless Rage + Dead Calm = **Red Hunt**. The same ultimate twice = **Resonance**. A failed try costs nothing.

## Town
Ready-up gate, Blacksmith, Upgrade Merchant, Class Trainer (change class), Keeper of Paths (reward pool), three training dummies (the winner of the designs is the Hay Squire; they show damage and never die).
