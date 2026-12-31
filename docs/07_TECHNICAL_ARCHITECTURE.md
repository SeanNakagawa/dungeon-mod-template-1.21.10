# Technical Architecture

Java 25, Fabric, Minecraft 26.3, **Mojang names**. Main package `net.sean.dungeonmod` (plus `client/`, `mixin/`, `spells/`). Resources under `src/main/resources/{assets,data}/dungeon-mod`. Tests in `src/gametest`. Mod id `dungeon-mod`. Libraries: Fabric API, Player Animation Library. Don't add others without asking.

## Principles
- **The server decides everything** that matters. Clients draw, and tell the server which button was pressed.
- **One path for damage:** build a `Hit`, call `Combat.hit`. Numbers come from `Formulas`. Don't change health anywhere else.
- **One path for stats:** everything gives a `StatBlock`, and `Hero.stats()` adds it all up. Never set player attributes directly.
- **What you see is what hits:** warnings and hits use the same `Area`. Attack timings come from the recorded move.
- Content is mostly **one line in a list**. Copy the nearest example before inventing a system.
- Tunable numbers go in `Config` (JSON), not in the middle of the code.
- Short comments that say why, in plain words. Short names.

## Where things are
**Player:** `Hero` (one player's class, stats, mana, cooldowns, timers), `HeroClass`, `Slot`, `SkillTree`, `Ability`, `Abilities`, `Progress` (saved data), `Equipment`, `Downed`, `Tally` (their numbers this run).
**Numbers:** `Stat`, `StatBlock`, `Formulas`, `Combat`, `Hit`, `Status`, `Config`.
**Items:** `ModItems` (every item), `Gear` (item data), `WeaponType`, `Rarity`, `Loot`, `Drops`, `Trait`, `GearSet`, `Reforge`, `Evolution`, `Smith`, `LootRules`, `FloorItem`, `Riches`, `Crates`.
**Weapons in action:** `Arsenal` (primaries), `Arms` (shortsword, dagger, flail, longsword), `Hammer`, `Spear`, `Hooks`, `Grip` (who is being held), `Shots`/`Thrown`/`Disc`/`Heads`/`Harpoon` (ranged), `Orbs`, `Bolt` (anything that flies).
**Assassin:** `Assassin` (Velocity, the paths dashes follow, Flashstep, Ricochet, Dead Stop, Eyewall), `Assaults` (its other abilities and ultimates), `client/Gusts` (draws all of it), `client/Calm` (keeps the camera still while you dash around). Its numbers are in `Config.assassin`.
**Vanguard:** `Vanguard` (Defiance, the stored charge, the first four abilities), `Upheaval` (Landfall, Skybreaker, Seismic Rupture), `Bulwark` (all other blocks and team abilities), `Walls` (both walls; the stone one is real barrier blocks, removed before the world saves), `client/Energy` (the energy on the arms), `client/Force` (dust, sparks and stone), `client/Barriers` (walls, plates, blades). Its numbers are in `Config.vanguard`.
**Sound:** `Sounds` (the mod's own), made by `tools/make_sounds.py`.
**Magic:** `School`, `Magic` (44 spells: rules and numbers), `Casts` (demo weapons), `Reactions`, `Spell` (beams, zones, chains, rings), `spells/` (looks, **generated from the friend's pack**; edit only small things) and `client/SpellView`.
**Upgrades:** `Boon` (run), `Upgrade` (permanent), `Perk`/`Perks` (effects with conditions, shared by upgrades, sets, uniques and evolutions), `Collections`.
**Run:** `Dungeon` (town, ready, rooms, rosters, portal, boss, loot), `Layout`, `Rooms`, `Encounter`, `RoomEvent(s)`, `RoomModifier`, `Secret(s)`, `Altar`, `Sacrifice`, `Merchant`, `Npc`, `TrapBlock`, `Run`, `Score`, `Places` (town), `Hall`, `HallBlocks`, `Decor` (decoration blocks), `client/Tendrils` (draws the moving vines).
**Enemies:** `Foe` (one enemy), `Archetype`, `Footwork`, `Squad`, `Modifier`, `Brain` (runs attacks and phases), `Attack`, `Attacks` (ready-made), `Beast` (the one entity for all custom monsters), `Beasts` (each kind and its attacks), `Ways` (where a move carries the body), `Grow` (roots, vines, spikes, cages, bars).
**Bosses and films:** `BossFight`, `Bosses`, `BossFights`, `BeastFights`, `Aurelia` (her fight), `Ballroom` (her room), `Elias` (his fight in order, his scenes, what breaks), `Unrest` (what the library does by itself while he works), `EliasMagic` (his attacks until the void), `EliasVoid` (his last ones), `Library` (his three places, from baked grids in `data/dungeon-mod/places/`), `Rite` (one piece of his magic, sent to everyone), `Seraph`, `Finale`, `Cutscene(s)`, `Actor` (models that only act).
**Co-op:** `Aim` (lock-on), `Pings`, `Combos`.
**Net:** `Net` (every message), `Net.Field` (status numbers for the HUD).
**Client:** `Hud`, `Meters`, `Marks` (ground shapes), `Popups` (damage numbers), `Overlay`, screens (`*Screen`, shared look in `Ui`, `PageScreen`), `BeastRenderer`, `ActorRenderer`, `Growths`, `Rites` (draws every `Rite`, his darkness and the sky of his places), `Sculpt` (draws box models, smooth faces, and bodies that fall apart), `WeaponMotion`/`Poses`/`Swings`/`WeaponHands` (first and third person), `Aimed`/`Sights` (bows, scope), `Ride` (moves you during a charge or grapple), `CutscenePlayer`, `CombatAnimation`.

## How monsters work
- `Beast` syncs three things: look (which model), move (which recorded clip), stance (idle or special). The move "hidden" isn't drawn.
- A **Kind** in `Beasts` has id, name, archetype, looks, and `.body(width, height, size, pace)`, `.dies(seconds)`, `.made(particles and sounds)`.
- Attack: `move("clip", hitSecond, endSecond)` inside a shape: `cone`, `circle`, `lane`, `ring`, `leap`, `run`, `shot`, `under`, `again` (second hit), `guards`, `travels` (body follows the clip). Then `.range()`, `.every(ticks)`, `.weight()`, `.when()`, `.onWarn/onStrike/onActive()`.
- `Brain`: warning → strike → active → rest. `.phase(share, attacks…)`, `.only()`, `.pause()`, `.halt()` (stand still), `.seal()` (can't be hurt), `.onPhase()`.
- Models face −z. 16 model pixels = 1 block. Attack damage is written for level 1.

## Animations and films
- Monster clips: `assets/dungeon-mod/beasts/*.bin`, recorded from the design pages. Models: `sculpts/*.json` + `textures/entity/*.png`. Player and weapon poses: `poses/`.
- Films: `data/dungeon-mod/films.json`. Every 2 ticks [camera x,y,z, look x,y,z, shake, zoom] plus lines [start, length, text]. `id:from:to` plays a part. `Finale` says who is in them. Simple ones: `new Cutscene(id).shot(...).title(...).fade(...)`. `Cutscene.free(id, seconds, lines...)` is a scene where everyone keeps their own camera and only can't fight.
- `Actor.place(level, look, position, yaw, clip)` puts a model anywhere. Clips starting with `story_` are in the throne room's own space, so the actor stands in the room's middle.

## Adding things
| Thing | Where |
|---|---|
| Weapon | line in `ModItems` + picture. New type: `WeaponType` + case in `Arsenal` |
| Right click | `Ability` at the top of `Abilities`, its type in `secondary`, code in `Arms` or `Shots` |
| Ability or spell | `Abilities`, or `Magic` for mage spells. Then a node in `SkillTree` |
| Run upgrade, permanent upgrade, altar card, set, evolution, reforge | one entry in `Boon`, `Upgrade`, `Sacrifice`, `GearSet`, `Evolution`, `Reforge`. Conditions in `Perks` |
| Unique | item in `ModItems` with `unique(...)`, source in `Drops`, prize in `Collections` |
| Enemy | Kind in `Beasts`, then `roster` in `Dungeon` |
| Miniboss | Kind in `Beasts`, then `MINIBOSSES` in `Dungeon`, drop in `Drops` by its label |
| Boss | extend `BossFight` (or `BeastFights.Fight`), line in `Bosses`, drops and collection by id, film `intro_<id>` |
| Room event / modifier | extend `RoomEvent` + `KINDS` / value in `RoomModifier` |
| Block for rooms | `HallBlocks` pattern, goes in the Dungeon Blocks tab |

## Balance without code
The game writes all numbers to `config/dungeon-mod-defaults.json`. Put only the changed ones in `config/dungeon-mod-balance.json`, then `/dungeon reload`.

## Testing
Test commands (cheats on): `/dungeon xp|coins|essence <n>`, `unlock`, `upgrades`, `loot`, `reward`, `ultimate`, `boss`, `foe <name> [modifier]`, `try <event|modifier|altar|peddler|trap|secret>`, `cutscene <id>`, `reload`.

**GitHub Actions** builds every push to `work` or `dungeon-26.3`, plays the real game by itself, and prints small screenshots into the log (`SHOT name` / `IMG base64`). A line with `PROBLEM` in the log means something is wrong. All tests take about 80 minutes (the limit is 90), so on `work` put `[only FinaleTest BeastTest]` in the commit message to run just those.
Tests: ArmsTest, AssassinTest, AssaultsTest, AureliaTest, BeastTest, BulwarkTest, DecorTest, DummyTest, EliasTest, ExpansionTest, FinaleTest, MarksmanTest, PlaythroughTest, SpellTest, SystemsTest, VanguardTest, WeaponsTest. New content gets a test with screenshots.

A cloud workspace usually can't download Minecraft itself, so it can't compile there: check syntax locally, then let GitHub build.
`gh` works only through REST there (`gh api …`); `gh release view` fails.

## Known traps
- GitHub opens on `master`, the old template. Switch to `work` or `dungeon-26.3` before reading or changing code.
- `run.bat` doesn't update a copy made with git. Use `git pull` there.
- 26.3 names differ from older versions. Look up real signatures, don't guess.
- State that lives in static fields must be reset when another world starts (`Dungeon.reset`, `Dungeon.firstFloor`).
- Clips whose feet move the body need `travels` + `ways.json`, otherwise they slide.
- Too many particles at once (the final wave) hurts frame rate.
- Don't run it with the tricking mod: they share keys.

## Art tools (not in the repo)
Models are sculpted by Python scripts, animated on three.js pages (the design artifacts), and recorded into game files by `bake.py`/`bake2.py`. They're in **dungeon-art-tools.zip**, which Sean has (with his original design briefs in `design-notes`). Attach it when a new animated monster is needed; without it, start a new pipeline that writes the same file formats, or let Sean model in Blockbench. Elias's pipeline is a newer one, in the project files under `elias/build/bake` (`loose.js` there makes the loose books, pages and chairs). Models with `"wound": 1` have their corners the way the game's light wants them. Older ones don't, so their tops are a bit dark.
