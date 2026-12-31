# Rooms and Dungeon Generation

Code: `Layout` (the plan), `Rooms` (plan to blocks, arena), `Encounter` (what goes on in one room), `RoomEvent(s)`, `RoomModifier`, `Secret(s)`, `Altar`/`Sacrifice`, `TrapBlock`, `Hall`/`HallBlocks` (throne room), `Places` (town).

**All normal rooms are stand-ins until Sean builds real ones.**

## Layout
Grid of 24x24-block cells. Rooms are 1, 2 or 4 cells or an L. Floors: 1 = 3x4 cells, 2 = 4x4, 3 = 4x5, 4 = 5x5, 5 to 10 = 5x6.
| Room | From floor | What |
|---|---|---|
| Start | 1 | Safe |
| Crypt, Bones, Nest | 1 | Fights, own enemies and look |
| Barracks | 2 | Fight |
| Ember | 3 | Fight, vanilla mobs for now |
| Treasure | 1 | Chests, sometimes the Sealed Treasure event |
| Shrine | 1 | Class upgrade, sometimes the Trial event |
| Lair | 1 | Miniboss |
| Boss | 1 | Portal to the arena |

Clearing a room opens its doors, and rooms behind them already have their enemies in place. About 60% of fights open the boss door. Standing at a door tells you what's ahead (modifier, event, miniboss).

## Sizes for building rooms by hand
- Cell 24x24 with the outer ring as wall. Inside: 1 cell = 22x22, 2 cells = 46x22, 4 cells = 46x46. An L is a 4-cell room without one corner.
- 9 blocks of air from floor to ceiling.
- Doorways 4 wide, 5 tall, in the middle of a cell's side. Any side can get one, so **keep the middle of every side clear**.
- Trap blocks (Spike Trap, Flame Vent) can be built right into the floor.

## Look: Overgrown Catacombs
Ancient stone ruins slowly taken back by nature: crumbling walls, roots, moss, broken statues, burial chambers, crypts, old seals, some water. Different shapes and themes so it doesn't feel like one stone hallway. No arrangement that looks like a face by accident. The whole dungeon should feel somewhat underground, even a pristine room: no windows.

## Events (chance grows with the floor, at most 3 in fight rooms, never the same one twice in a run)
Survival (3 waves) · Protect the Heartstone (floor 2+, 45 s) · Destroy the Portals (2+) · Race the Clock (50 s) · Elite Encounter (3+) · Old Rivals (4+, very rare, two minibosses) · Sealed Treasure (optional) · Trial of the Shrine (optional, stay in the circle 30 s for two upgrades). **Losing an event never blocks the way**, you only miss its prize.

## Room modifiers (18% + 2.5% a floor, two possible from floor 6)
Blood Moon, Arcane Instability, Reinforcements, Cursed Ground (don't stand still), Frenzy (3+), Empowered Enemies (3+), Fragile Reality (4+, floor gives way), Mana Drought, Predator's Domain (4+), Treasure Curse. Name, icon and text show before you go in. No impossible combinations.

## Secrets (80% for one, 35% for a second)
Found by: a cracked wall (4 hits), a small button elsewhere on that wall, lighting three candles, turning an odd skull. Visual clues, never obvious markers.
Inside: Forgotten Vault, Aether Vein, Hidden Shrine, Sealed Champion, The Hermit, Relic Chamber (a unique), Buried Archive (a page of lore; texts are placeholders written for the old stand-in bosses).

## Runic Altar (50% a run)
Two tarot-like cards, each good and bad for the whole party until the run ends. One person at a time, one card per altar, declining is free, confirm step before it slams down.
Blood Offering (better boss loot / boss +35% health) · Soul Contract (+20% damage / −20% health) · Cursed Fortune (+60 Luck / more elites) · Time's Price (damage and attack speed / half the time) · Arcane Sacrifice (+30% ability damage / less mana) · Guardian's Burden (+40 Defense / enemies +25% health) · Blood Pact (5% lifesteal / −40% other healing) · The Collector (+75% Essence and Aether / enemies +4 levels).

## Traps and extras
Spikes 15% and flame vents 6% of max health, with a click before they go off. A Wandering Peddler appears in 45% of runs.

## Boss places
- **Arena**: round, 25 blocks from the middle to the wall, used by floors 1 to 7.
- **Throne room** (floor 10): 51 wide, about 70 long, vault about 22 high. Long nave with aisles and pillars, five half steps up to the throne. Built from Minecraft blocks with a royal theme, less overgrown than the rest. One pillar near the throne gets cut during the fight. Size goal: "not super crowded… a tough fight where the players are in a pinch".
- **Gilded Hall** (floor 8, `Ballroom.java`): about 48 wide, 60 long, 18 high. A pristine ballroom with pale walls, gold trim and polished floor, lit only by candles, under a vault of old catacomb stone with roots in the joints. Blind arches instead of windows. Platform 4 up with a wide staircase, the great mirror behind it, four covered mirrors on the side walls, eight pillars, a gallery over the entrance, portraits of her. The ring in the floor is the edge of Desperate Rejuvenation. One group of candles goes out with every vessel.
- **Elias's three places** (floor 9, `Library.java`), built from vanilla blocks as far as possible, with custom furniture, trees and floating things:
  - **The library**: about 60 wide and 70 long. Shelves to the ceiling, walkways, his desk at the far end and Elizabeth's portrait over it, always clean. 56 things in it can be broken.
  - **The schoolyard**: 62 across, one big tree. Alive with grass, a path and flowers, dead with pale moss and gravel. The only open sky in the dungeon, because it's a memory.
  - **The void**: a round platform of about 28 blocks, the dead tree, two benches, and nothing else. Whoever falls is put back.
- **Dungeon Blocks** creative tab: 19 blocks made for it (pillar with band, base and capital; vault stone, stairs, slab; rib and stairs; hall slate, stairs, slab; royal inlay, relief, trim, carpet, carpet edge, banner, brazier and more). New blocks for new places are welcome and go in this tab. Banners stack: first the top, last the tip.
- **Decoration blocks**, same tab: 44 blocks for filling rooms, picked by Sean on 30 Dec 2026. Bones (7), plants (5), graves (5), deadwood (11), broken stone (11) and moving vines (5). Style: stone and logs use vanilla textures; bones and vines are voxel models like the Hollow Stag's, more detailed than vanilla but never smooth. They face the player when placed, and most are not full blocks. The two sarcophagi and the Knight's Tomb are two blocks long. Bound Pillars stack, and only the lowest has a foot. Their models are made by `export.js`, kept with the project files, so change them there.
- **Moving vines** sway aimlessly, or tighten around a skull, bones or pillar and let go. They never leave their block and do nothing to players.
