# Dungeon Mod

Classes, a town, and co-op dungeon runs for Minecraft Java 26.3 (Fabric). Early days: a finished berserker, a mage with 44 spells, twelve ranged weapons with their own right clicks, placeholder balance everywhere, and ten floors of randomly generated catacombs with nine bosses.

## Play it

**From the source (Windows):** install JDK 25 (Temurin) with "Set JAVA_HOME" ticked, download this branch as a ZIP, extract it, and double-click `run.bat`. It gets the newest version before every launch. The first launch takes a while.

**In your own Minecraft:** you need [Fabric Loader](https://fabricmc.net/use/installer/) 0.20.1 or newer for 26.3. Put these in your mods folder:

1. [dungeon-mod.jar](https://github.com/SeanNakagawa/dungeon-mod-template-1.21.10/releases/latest/download/dungeon-mod.jar)
2. Fabric API for 26.3
3. Player Animation Library for 26.3 (1.3.1 or newer)

Make a new Survival world. You start in town with the berserker kit. Press Y to pick a floor and ready up. When everyone in town is ready, the run begins.

## Controls

All under Dungeon Classes in the controls menu. They only take over while you hold a class weapon.

| Button | Berserker |
| --- | --- |
| Left click: primary | Whatever your weapon does. With axes: right, left, then a spinning slam. Hold to keep swinging |
| Right click: secondary | Your main hand's own move, see Weapons with their own right click |
| G: ability 1 | Red Cyclone, 8 seconds, until you choose another |
| Z: ability 2 | Blood Rage. Costs 20% health, 16 seconds. You can choose another |
| Q: ultimate | Worldbreaker, until you choose another. Charges as you deal damage |
| Left Control: extra | Your orb's ability, while one floats around you |
| Y: ready up | Takes you to town if you're somewhere else. In a dungeon, opens an upgrade you haven't picked yet |
| K: skill tree | Spend points, swap abilities, change class |
| J: abilities | Choose what's on right click, G, Z and Q. Every spell explains itself here |
| U: character | Permanent upgrades, reward pool, boss collections, and what this run gave you |
| Middle mouse: ping | Marks a spot, enemy, chest or door for your party |
| Tab: party board | Health, kills, damage, healing and ultimates, in the dungeon |
| Alt + click in the inventory | Locks an item so it can't be salvaged or moved by sorting |

Commands: `/dungeon town`, `/dungeon ready`, `/dungeon kit`, `/dungeon leave`. With cheats on, for testing: `/dungeon xp <amount>`, `/dungeon coins <amount>`, `/dungeon essence <amount>`, `/dungeon unlock` (all floors), `/dungeon loot` (a random item), `/dungeon reward` (pick 1 of 3), `/dungeon foe <type> [modifier]` (one enemy to try things on), `/dungeon cutscene intro_throne_knight`. `/dungeon upgrades` (unlock every permanent upgrade), `/dungeon ultimate` (fill it, and reset cooldowns), `/dungeon boss` (skip to this floor's boss), `/dungeon try <thing>` (put an event, a room modifier, an altar, peddler, trap or secret in the room you're in), `/dungeon reload` (read the balance file again).

Every item is in the Dungeon Mod tab of the creative menu, and the 19 building blocks of the throne room have a tab of their own, Dungeon Blocks. Banners go under each other: the first is the top, the last the tip.

Three training dummies stand by the dungeon gate. Everything works on them and shows its damage, and they never lose health or move. In creative, one punch with an empty hand breaks one. You can place more with the Training Dummy item.

Don't run it together with the tricking mod yet. They use some of the same keys.

## Classes, stats and skills

- Berserker is the finished one. The Mage has its spells but not its balance. The Marksman's abilities are still placeholders, its weapons aren't. Each class has its own level, points and tree.
- For now, no ability or spell of any class costs mana. They only have to recharge.
- Any class can use any weapon. The wrong one does 60% damage. Off-class Arcana, Mending, Multishot, Deadeye and Longshot count for half.
- The inventory shows five stats where the crafting grid was. "All stats" opens the rest. Click a stat's square to choose your five.
- Stats come from your class, skills, weapon, armor, equipment, upgrades found in the dungeon, and temporary buffs. They're all listed in `Stat.java`, and every damage number is worked out in `Formulas.java`.

### The Assassin

A path in the Berserker's skill tree, all about speed. You're not hidden, you're just hard to catch. While you're on it, you can't take another path until you reset your skills, which is free in town. All abilities work with any weapon.

**Velocity** is a passive you learn early. Running fills the bar next to your abilities by 10% a second, and a movement ability adds 25%, at most once every 3 seconds. The fuller it is, the faster you run, up to 40% on top of the Move Speed cap. From 80%, everything below goes off in a stronger version. It holds for 1.5 seconds after you stop and then drains. Weapon hits stop the drain, getting hit costs 10%. A click in the skill tree switches it off.

| Ability | What it does |
| --- | --- |
| Flashstep | A 7 block dash around enemies. Up to 4 charges, 3 seconds each |
| Ricochet | Bounce off one enemy to the next, then back |
| Dead Stop | Race at an enemy, stop in front of it, and let the air throw it back |
| Updraft | Straight up, above the fight |
| Rewind | Leave a copy behind. Press again, or wait 6 seconds, to be back there with the same health |
| Velocity Vault | Run to store speed, then jump up to 16 blocks |
| Sonic Break | Straight through a line of enemies |
| Perforation | One enemy, from every side |
| Crosscut | Zigzag up a lane |
| Aftershock | Rush past them, and a moment later the air behind you snaps shut |
| Windbreak | Out and back. Pushes what's ahead, pulls in what's beside you |

Ultimates: Eyewall (run a storm around everyone), Chain Reaction (21 or 32 cuts shared between everyone close), Negative Zone (drag them to where you stood, then a blast), Thousandfold Assault (one enemy, hundreds of you, one last strike), and Terminal Incision (up to three cuts through the room, left click for each, right click before the first calls it off).

The levels and all numbers are a first guess.

### The Vanguard

Another path in the Berserker's tree, all about force: stand in the middle of them, take their hits and give them back. It has no ultimates of its own yet. All abilities work with any weapon.

**Defiance** is its passive. Every awake enemy within 6 blocks that you can see fills one of six notches (a miniboss three, a boss four), and each notch is 3.5% more melee damage and 2.5% less damage taken. It holds for 2 seconds after they're gone.

| Ability | What it does |
| --- | --- |
| Groundbreaker | A 9 block leap the way you're moving, over gaps and low walls, and both fists into the ground. Standing still it's a stomp that hits farther and stops small enemies' attacks |
| Bulldoze | 2 seconds straight through them, A and D steer. Ends in a blow all around you that's stronger for each one you ran into |
| Power Absorption | Arms up for up to 5 seconds: stops 55% from the front, and what it stops charges your next weapon hit. Press again to lower them |
| Iron Bastion | On one knee for up to 4 seconds, 70% less damage from everywhere. Everything you took goes back out in one blast. Press again to let go early |
| Landfall | A long leap where you look, higher the higher you look. Everyone you land in front of is thrown back and charges your next hit |
| Skybreaker | Straight up, up to 3 seconds in the air to pick a spot, and down on it with a click |
| Seismic Rupture | A crack in the floor that throws enemies to both sides, with a real stone wall at its end for 6 seconds. It stops you and your shots too |
| Calibrated Severance | Press right before a hit lands: you take nothing and they take twice as much. Then press again for the next one, up to five times |
| Defiant Counter | Walk at them behind your weapon. Whoever hits it is kicked away. Press again to stop |
| Razor Ward | Hold your ground and cut whoever stands in front with blades of air. Press again to stop |
| Unbreakable | A plate of energy for each enemy near you. Less damage and hard to push, while you do whatever else you like |
| Guardian's Wall | A wall that stops what comes from the other side. Your team walks and shoots right through |
| Challenge | Everyone within 8 blocks has to come and fight you |
| Rally | Teammates near you take less damage, and you hit harder for each of them |
| Intercept | Your shield around a teammate. If enemies break it, it bursts and charges your next hit |

The energy on your arms shows how much is stored. A full charge adds 2.5 times a normal hit, 2 blocks of reach and a throw, and lasts 6 seconds.

Everything that makes hits on you smaller adds up, to 75% at most, or 85% while a block is up.

The levels and all numbers are a first guess.

## Weapons and gear

| Group | Types |
| --- | --- |
| One-handed melee, two at once if you like | Shortsword, dagger, axe |
| Two-handed melee | Longsword, hammer, spear, flail (10 blocks) |
| Magic | Staff, wand, tome, and orbs for the off hand beside any weapon |
| Bows | Shortbow, longbow, crossbow, repeating crossbow, hand crossbows, heavy ballista |
| Guns | Flintlock pistol, flintlock rifle, handcannon, Cinder Bellows, Rivet Mortar |
| Thrown | Knife, tomahawk and javelin stay in what they hit until you rip them out. The chakram bounces and comes back |

- Damage starts from the weapon's Attack, then Strength (melee), Deadeye (ranged) or Arcana (magic), then crits. Multi-Hit, Multishot and Pierce are chances for more hits, more shots, and going through enemies.
- Rarities: Common, Uncommon, Rare, Epic, Legendary, Mythic. Every drop rolls its own numbers, up to 6% either way, and the worst of one rarity still beats the best Attack of the one below.
- Eight equipment slots sit left of your inventory: headwear, necklace, gauntlets, bracelet, two rings, belt, lantern. Hover over armor or equipment to compare it with what you're wearing.
- The Blacksmith by the stone house salvages gear for Essence, or Aether for magic items. The smithing table inside reforges with it. Reforging takes the place of enchanting.

- Five armor sets give bonuses at 2, 3 and 4 pieces. The tooltip shows how many you wear.
- Uniques come from particular bosses and minibosses. Their pools are in `Drops.java`.
- Four weapons can evolve. They count what they've done, and the Blacksmith's Evolve tab offers two paths once they're ready: training bow, berserker axe, training staff and the Unburied's greatsword.
- The Filter button by the inventory darkens what you're not looking for, points out upgrades, and sorts the backpack. Dungeon loot that doesn't fit is destroyed when you walk over it, unless you turn off "Destroy the rest". Legendaries, Mythics and uniques are never destroyed. "Reset filter" puts everything back.
- Loot on the floor belongs to one player, and only they can see it. Legendaries and Mythics are there for everyone to see.

### Weapons with their own right click

The main hand decides which one you have. Each type has one cooldown, so a second sword of the same type doesn't get around it. Every number is under `weapons` in the balance file, and it all happens in `Arms.java`.

| Weapon | Left click | Right click |
| --- | --- | --- |
| Shortsword | Slash, off hand, thrust, off hand, then both blades cross. Hits build **Momentum**, up to 10 stacks of 2% attack speed. It only fades after 3 seconds without hitting anyone | **Blade Flurry**: 8 strikes, 4 with one sword. Every two that land add a stack |
| Dagger | Four quick strikes an attack. Much more likely to crit from behind. 10% slower with a different weapon in the other hand | **Phantom Rush**: a dash that makes whoever you pass bleed. Press again within a second to go back to the exact spot, and only then the 7 second cooldown begins. 15% attack speed until you do, or can't anymore |
| Axe | Right, left, then a spinning slam | **Hook and Haul**: hook the nearest enemy up to 5 blocks ahead and pull it to your feet. It can't act for a moment and takes more damage. Each axe takes one, so two axes can pull two. Left click right after goes straight to the slam. Bosses and minibosses are too heavy, so they pull you in instead |
| Flail | **Chain Strike**: out to 10 blocks, stops at the first enemy and knocks it onward, then reels back in. Pierce makes it go through more | **Chain Cyclone**: hold to spin it up, let go for a sweep. More charge is wider, further and harder |
| Longsword | Wide, slow cleaves | **Defensive Stance**: hold to block the front. It uses **Guard Integrity** instead of a cooldown: 25% to raise it, broken at 0. Left click while blocking is a **Guard Counter** for 45% |
| War Hammer | **Crushing Momentum**: swings side to side, and every swing builds a stage, hit or miss. Each is faster, 3 and 4 hit harder, and 4 knocks enemies down. The first swing stops in front of you, and after 1.5 seconds without another it goes back to dragging behind you | **Earthshatter**: uses all your Momentum. The more you had, the wider and harder |
| Guard Spear | One precise thrust, 5 blocks. Whoever stands right behind takes half | **Lance Dash**: hold to charge for up to 4 seconds, steer with A and D, and carry up to five enemies. Let go to throw them off bleeding. Left click with 1 to 3 caught is the **Impaling Reversal**, with 4 or 5 the **Spear Vault**. Walls and bosses stop you |
| Hook Swords | **Weaver**: seven quick cuts, the last one an X that bleeds. Every enemy hit fills the meter by 5% | **Hook Arts**, paid with the meter, see below |

### Ranged weapons

Left click shoots, right click does this. The numbers are under `marksman` in the balance file, and it all happens in `Shots.java`.

| Weapon | Left click | Right click |
| --- | --- | --- |
| Longbow | Hold to draw, let go to shoot. More charge is faster and harder | **Hunter's Focus**: 5 seconds of zoom that marks heads and adds headshot damage |
| Shortbow | Quick arrows | **Fan Volley**: 9 arrows at once |
| Crossbow | Hold to wind it up. Goes through 2 enemies and some armor | **Piercing Bolt**: loads a bolt that goes through 6 and most armor |
| Repeating Crossbow | Hold for a steady stream | **Overload**: 4 seconds of faster fire, then a short rest |
| Hand Crossbows | Left and right take turns | **Bolt Fan**: hold up to 3 seconds with the crossbows crossed, let go to fling 9 bolts. The longer, the tighter, up to 1.5 seconds |
| Heavy Ballista | Hold for a long time, then one huge bolt that kicks you back | **Anchor Shot**: a huge bolt that carries off up to 3 enemies and knocks everyone else aside. It blows up when it's full, on walls and bosses, or after 5 seconds |
| Flintlock Rifle | Hits at once | **Scope**: 3.2 times zoom |
| Flintlock Pistol | Hits at once | **Iron sights**: 1.5 times zoom and a steady hand |
| Throwing Knife, Tomahawk, Javelin | Stay in enemies and walls | **Rend**: for 5 seconds you throw 15% faster, and everything you throw is ripped out at the end and hits a second time. Right click again to do it early |
| Chakram | Bounces up to 7 times | **Recall**: brings it back early, 0.3 seconds after the throw at the soonest |
| Cinder Bellows (Epic) | A cone of fire | **Backdraft**: one wide burst that throws them back |
| Rivet Mortar (Epic) | A grenade that bounces and blows up. Never crits | **Cluster Payload**: splits into 6 |

- A shot in the head always crits. Your Crit Chance then becomes the chance for an **enhanced crit**, which adds twice as much.
- Drawing a bow slows you down. Swapping weapons drops the charge, and doesn't reset any cooldown.
- `chargeBar` picks how the charge looks: 0 a thin line, 1 notches, 2 silver.

### Hook Swords

Legendary. The Twins drop them, and the Unburied does rarely. You always hold two, and whatever is in your off hand waits until you put them away.

Hold right click, then:

| Then | What it does | Meter |
| --- | --- | --- |
| Let go | **Passing Guard**: a parry straight ahead that sends shots back twice as hard, then cover on your left, then on your right. Bosses still get half through | 65% |
| Left click | **Orbit**: links the swords and spins them. Keep holding for up to 4 seconds, every turn hits harder | 75% |
| Ability 1 (G) | **Slingshot**: hooks a wall up to 18 blocks away and pulls you in. Let go to launch where you look | 90% |
| Ability 2 (Z) | **Shoulder Throw**: grabs one enemy within 5 blocks and slams it behind you. Not bosses | 95% |

The meter holds for 5 seconds after your last hit and then drains 20% a second. The second button fires at once, one hold is one move, and opening a menu calls it off without a guard.

Momentum, charge and Guard Integrity show right under the crosshair. In first person the camera steps back while you block, charge with the spear, or do anything else with your whole body. The "Block" button by the inventory turns that off.

The Razor Whip is a Mythic flail that cuts everyone in a 10 block circle in front of you. The Chained Widow drops it, rarely.

A handcannon shot that lands close to you throws you into the air for a little health. Teammates never feel it.

### Magic

Eleven schools: Fire, Water, Nature, Dark, Arcane, Storm, Gravity, Time, Cosmic, Void and Blood. A school's stat only helps that school. Some of them react, like Storm on someone soaked by Water (`Reactions.java`). Each school also has one older demo weapon, in `Casts.java`.

The Mage's 44 spells come from a friend's spell pack. The looks were converted from it, and the rules and numbers were made up here and aren't balanced.

- 29 of them are abilities and ultimates in the Mage's skill tree, one branch per school. Put them on your buttons with J.
- The other 15 are the left and right clicks of eight Mage weapons:

| Weapon | Left click | Right click |
| --- | --- | --- |
| Kindlewick Wand | Cinder Flick | Bubblecatch |
| Sproutspindle Staff | Whirlseed | Rootsnare |
| Duskhook Staff | Dusk Crescent | Candle Thief |
| Scrivener's Wand | Glyphdart | Loose Pages |
| Tanglespark Wand | Static Lash | Stray Spark |
| Moonweight Tome | Pocket Moon | Second Hand |
| Skipstone Staff | Comet Skip | Second Hand |
| Nullneedle Wand | Rip | Siphon |

A rarer weapon makes every spell bigger to look at, and many of them do more.

### Permanent upgrades

The Upgrade Merchant in town sells most of them, a peddler in the dungeon sells others, and bosses give a few. You own each one once and equip six, up to nine later (level 10 with any class, floor 5, floor 9). They add up instead of multiplying, and all the "more damage when" effects together stop at 60%. Upgrades you pick during a run are separate and gone afterward. In the Reward Pool tab you choose which 15 of those can come up.

## The dungeon

Every run is a new layout. You start in a safe room. Shapes on the ground are red when they hurt you, blue when a player made them, blue-green when they heal, and gold where you should stand. Clearing a room opens its other doors, and every room behind them already has its mobs. Clear enough rooms (about 60%) and the boss door opens. When everyone stands in the portal, the party goes to the arena. Beating the boss unlocks the next floor, which is bigger and tougher.

Mobs and bosses drop coins, gems, gold bars and crowns. Walk near them and they're added to your coins. Any enemy can drop gear, elites and minibosses more often. Right click chests to open them. Crates break after three hits.

Upgrades that last until the run ends:

- Now and then a mob drops a health, armor or mana shard. Whoever grabs it, everyone gets it.
- Every second cleared room, and every miniboss lair, gives everyone a pick of 1 from 3.
- Shrine rooms do the same with your own class's upgrades.
- Everyone gets the same three. In a shrine, that's everyone of the same class.

| Floor | Grid | New rooms |
| --- | --- | --- |
| 1 | 3x4 | Crypt, Bones, Nest, Treasure, Shrine, Lair (a miniboss) |
| 2 | 4x4 | Barracks |
| 3 | 4x5 | Ember |
| 4 | 5x5 | |
| 5 to 10 | 5x6 | |

**Going down.** With a teammate still up, you crawl for 30 seconds. A teammate can hold left click on you for 4.5 seconds to get you up. After that you're out and watch the rest of the run. Alone, the run just ends.

### What a room can have

- **Events**: Survival, Protect the Heartstone, Destroy the Portals, Race the Clock, Elite Encounter, Old Rivals, Sealed Treasure, Trial of the Shrine. Losing one never blocks the way, you just miss its prize.
- **Modifiers**: Blood Moon, Arcane Instability, Reinforcements, Cursed Ground, Frenzy, Empowered Enemies, Fragile Reality, Mana Drought, Predator's Domain, Treasure Curse. Deeper floors have more, and from floor 6 a room can have two.
- **Secrets** behind cracked walls, hidden buttons and the like.
- **Traps**: spikes and flame vents. They click before they go off.
- **A Runic Altar**: two cards, each with something good and something bad for the whole party until the run ends. One person at a time, one card per altar.
- **A Wandering Peddler.**

### Who lives there

Everything in Crypt, Bones, Nest and Barracks rooms is from the Overgrown Catacombs, 16 kinds in 33 looks. Ember rooms still have Minecraft's own mobs. `/dungeon foe <name>` calls any of them.

- **Everywhere**: Mossbound Skeleton, Briarhound, Gravebloom, Rotgrub, Sporeling, Briarbound, Relicbearer, Gravehook, Grave Archer, Ossuary Guard, Thorncrawler, Cryptweaver.
- **From floor 2**: Gnarlerot, and the Candle Mourner, who calls back whoever died last unless you hurt her while she does. **From floor 3**: Pallwalker and Vigil Statue, which only moves while nobody looks at it.
- **Minibosses**: Marrowbloom, the Dreadringer, the Mycelial Choir, the Headsman (once its axe is stuck, hit it), the Lantern Procession (its fire keeps burning you), the Pallbearer (hit it while the lid is open), and the Gatekeeper (jump the first chain, crouch under the second).

What they do is in `Beasts.java`. The bosses are in `BeastFights.java`, `Seraph.java` and `Finale.java`. Their models are in `sculpts`, and every move of theirs in `beasts`, recorded from the design pages.

### Bosses

| Floor | Boss | The trick |
| --- | --- | --- |
| 1 | The Unburied | Dodge his combo, then hit him while he's winded. A stand-in |
| 2 | The Hollow Stag | Make it charge into a wall. While it's stunned it takes more damage. When it throws back its head, run |
| 3 | Old Root | Survive until its heart opens. A stand-in |
| 4 | The Graven Reliquary | A tomb on legs. Jump over the rings, stay away from its doors when they open, and hit it after a crash |
| 5 | The Chained Widow | Right click the stones under the gold lights until enough are lit at once, then hit her while she's chained. A stand-in |
| 6 | The Hanged Seraph | Nothing hurts the stone. Wait for the vines between two pieces to stretch and turn red, and cut those. Six times, piece by piece |
| 7 | The Brothers Hollow | Bring both down close together. A stand-in |
| 8 | Aurelia, the Eternal Bloom | She gets older the more you hurt her, and her magic gets worse and bigger |
| 9 | Elias, the Unspoken Valentine | He's working and won't look up. Break his library until he does. Once nothing seems to hurt him, just survive |
| 10 | The Throne Knight, and then the Grand Wizard | Below |

**Floor 10** has a room of its own. The Knight stays on his throne and sends the Seven Sins: nothing kills them, so survive for a minute. When he gets up, jump over his first swing. Beat him, and the story takes over until the Wizard's fight begins. The first time everyone sees all of it, after that a vote skips it. Below 30% health the Wizard starts Reclamation: tear the Reclaimed apart within 50 seconds, or nobody walks out.

Beating the same boss 1, 5, 10, 25 and 50 times gives rewards to claim under U.

### Ranks

A run is scored on completion, speed, exploration, combat and survival, and teamwork with more than one player. Clearing it gives S, A, B or C. D and F are only for runs you lose. The rank multiplies XP, Essence and Aether. After the boss you have two minutes, and the ring under the arch takes you home sooner. A run ends by itself after 45 minutes.

### Together

When two people have their ultimates ready and look at each other up close, one can press Q to combine them. Worldbreaker and Starfall make Cataclysm, Arrow Storm and Starfall make Burning Rain, Endless Rage and Dead Calm make Red Hunt, and any other pair gets Resonance. They're in `Combos.java`.

### Enemies

Enemies have levels: 1 to 4 on floor 1, and 5 more each floor. Levels raise health, damage and Defense. How they fight comes from their type:

| Type | What it does |
| --- | --- |
| Bruiser | Walks at whoever hurts it most, protects the ones behind it, hits slowly and hard |
| Assassin | Circles to your back, goes for the weak and the lone, hops away after a stab |
| Ranger | Keeps its distance and aims along a red line before it shoots |
| Healer | Hides behind the others, heals the weakest and shields the rest |
| Caster | Drops circles where you stand, and bolts that weaken you |
| Skirmisher | Weak, fast, and comes from every side |

They take turns attacking, some sidestep shots they see coming, and elites have up to three modifiers. Deeper floors react faster, dodge more, attack more at once and know more moves.

### Building rooms

The rooms are stand-ins until there are real builds. To fit, a build needs these sizes:

- The grid is 24x24 blocks per cell, with the outer ring as wall. Inside, a one-cell room is 22x22, a two-cell room is 46x22 and a four-cell room is 46x46. An L is a four-cell room with one corner missing.
- 9 blocks of air from floor to ceiling.
- Doorways are 4 wide and 5 tall, in the middle of a cell's side. Any side can get one, so keep the middle of every side clear.

## Balance without code

The game writes every number to `config/dungeon-mod-defaults.json`. To change some, make `config/dungeon-mod-balance.json` with only those in the same shape, then `/dungeon reload`:

```json
{ "events": { "chance": 0.5 }, "run": { "minutes": 60 }, "upgrades": { "slots": 8 } }
```

The groups are run, events, roomModifiers, secrets, altars, traps, merchants, upgrades, rewards, scoring, weapons, marksman, pings, combos, collections and evolution. What each number means is in `Config.java`.

## Adding things

**A weapon.** One line in `ModItems.java` with its type, Attack and stats, plus a picture. A new type is a line in `WeaponType.java` and a case in `Arsenal.java`.

**An orb.** A line in `OrbKind.java`, what it does by itself in `Orbs.java`, and an ability for its Extra button.

**A special effect on an item.** A line in `Trait.java`, then `Gear.has(player, Trait.YOURS)` wherever it should matter.

**A reforge.** One line in `Reforge.java`.

**An enemy type.** Copy one in `Archetype.java`: its body, where it likes to stand, who it goes after, and its attacks. Then use it in a room's list in `Dungeon.java` (`roster`). Elite modifiers are in `Modifier.java`, and where enemies walk is in `Footwork.java`.

**A boss or a mob with attacks.** Give any mob a brain and hand it attacks. Later phases start at a share of its health, and it can't be hurt while it changes.

```java
Brain.give(mob)
	.phase(1.0, Attacks.slam(24, 5, 40), Attacks.charge(22, 3, 14, 35))
	.phase(0.5, Attacks.shockwave(22, 3, 3.5, 35), Attacks.volley(18, 12, 360, 3, 20, 0xB06CFF));
```

Ready-made: `slam`, `charge`, `shockwave`, `swipe`, `barrage`, `volley`, `summon`, and smaller ones for regular enemies: `strike`, `stab`, `lunge`, `snipe`, `burst`, `hex`, `mend`, `shelter`. The first number is mostly the warning time in ticks (20 is a second). Ground warnings come from the same shape as the hit, so what you see is what hurts. For a new attack, use `new Attack(...)` and copy one from `Attacks.java`.

**A cutscene.** One line per shot in `Cutscene.java`: how long, where the camera starts and looks, where it ends and looks. Play it with `Cutscenes.play`. The ones on floor 10 were filmed on the design page: cameras and lines are in `data/dungeon-mod/films.json`, and `Finale.java` says who's in them.

**Someone who only stands there.** `Actor.place` puts any model anywhere and has it do any of its moves. Nothing can hit it. `Grow.java` has roots, vines, thorns, flowers and cages.

**A spell or ability.** Add it in `Abilities.java`. `Spell.java` and `Bolt.java` have the building blocks: beams, zones, chains, fans, rings and projectiles. `Status.java` has burn, bleed, chill, freeze, stun, weak and exposed.

**A room event.** Extend `RoomEvent`, and add a line to its `KINDS`. The ones there are in `RoomEvents.java`.

**A room modifier.** A value in `RoomModifier.java`, and what it does where the others are.

**A whole boss fight.** Extend `BossFight`, build the bodies in `start`, and add a line to `Bosses.java`. An `intro_<id>` cutscene plays by itself.

**An altar card, a permanent upgrade, a set, an evolution, a unique.** One entry in `Sacrifice.java`, `Upgrade.java`, `GearSet.java`, `Evolution.java` or `Drops.java`. Effects with conditions are in `Perks.java`, and all of these share them.

**A magic weapon.** An item in `ModItems.java` with a school, and its spell in `Casts.java`.

**Something with its own model.** `client/Sculpt.java` draws them: boxes on bones, each side with its own painted pixels. The model is in `assets/dungeon-mod/sculpts`, and its picture in `textures/entity`. `Dummy.java` and `client/DummyRenderer.java` show how one is used.

**A spell.** Its rules, numbers and description are together in `Magic.java`. How it looks is in `spells/`, which is generated, so change it there only for small things.

**A right click for a weapon.** An `Ability` at the top of `Abilities.java`, its type in `secondary` there, and what it does in `Arms.java`.

**A trap.** A kind in `TrapBlock.java` and a block. It works in rooms you build yourself.

**A skill.** One line in `SkillTree.java`. The screen draws itself from it.

**An upgrade.** One line in `Boon.java`.

## Where things are

- `Hero.java`: one player's class, stats, mana, cooldowns and the berserker's moves.
- `Stat.java`, `Formulas.java`, `Combat.java`: the stats, the math, and hits.
- `Assassin.java`, `Assaults.java`: Velocity, finding a way without passing through walls, and the Assassin's abilities. `client/Gusts.java` draws the wind and afterimages, `client/Calm.java` holds the camera still during the fast ones, and `Sounds.java` has the mod's own sounds, made by `tools/make_sounds.py`.
- `Vanguard.java`: Defiance, the stored charge, and the Vanguard's first abilities. `Upheaval.java` has the big moves, `Bulwark.java` the counters and what they do for a team, and `Walls.java` both walls. `client/Energy.java` draws the energy on their arms, `client/Force.java` the dust, sparks and stone, and `client/Barriers.java` walls and plates.
- `Gear.java`, `ModItems.java`, `Loot.java`: the items, what they give, and how drops are rolled.
- `Arms.java`: the shortsword, dagger, flail and longsword, and their right clicks.
- `Axe.java`: the axe's right click.
- `Hammer.java`, `Spear.java`, `Hooks.java`: the three 3D weapons. `Grip.java` keeps track of enemies they're holding.
- `Shots.java`, `Heads.java`, `Disc.java`: every ranged weapon, where heads are, and the chakram. `client/Aimed.java` holds them and `client/Sights.java` is zoom, scope and hit marks.
- `Magic.java`, `client/SpellView.java`: the Mage's spells, and drawing them.
- `client/WeaponMotion.java`: poses the player and the weapon together from the recordings in `assets/dungeon-mod/poses`. `client/Ride.java` moves you during a charge, the grapple and the throw.
- `Arsenal.java`, `Thrown.java`, `Orbs.java`, `Bolt.java`: what weapons do, and everything that flies.
- `Foe.java`, `Squad.java`: how enemies think and work together.
- `Equipment.java`, `Smith.java`, `Crates.java`, `Downed.java`: equipment slots, the blacksmith, chests and crates, and going down.
- `Progress.java`: what's saved. `Riches.java`: what coins look like.
- `Dungeon.java`: ready up, clearing rooms, which mobs live where, the portal, the boss, and loot.
- `Encounter.java`, `Run.java`, `Score.java`, `Tally.java`: what goes on in one room, one run, the rank, and everyone's numbers.
- `Secrets.java`, `Altar.java`, `Merchant.java`, `Npc.java`: things to find, and people who sell.
- `Aim.java`, `Pings.java`, `Combos.java`: picking a target, pings, and combined ultimates.
- `Layout.java`: plans a dungeon: sizes per floor, room shapes, doors, and what each room is.
- `Rooms.java`: turns the plan into blocks, and builds the arena. `Hall.java` builds the throne room, and `HallBlocks.java` has its blocks. `Places.java` builds the town.
- `client/`: the screens, bars, damage numbers, ground warnings, camera and animations.
- `LootRules.java`, `FloorItem.java`: the loot filter, and who can see what's on the floor.
- `src/gametest`: plays the mod by itself on every push. `PlaythroughTest` does whole runs, and `SystemsTest` tries every weapon, enemy type and modifier, and a run with a second player. `MarksmanTest` and `SpellTest` try every ranged weapon and every spell, and `DummyTest` hits the training dummies. `ExpansionTest` goes through schools, upgrades, events, modifiers, altars, secrets, every boss and combined ultimates.
