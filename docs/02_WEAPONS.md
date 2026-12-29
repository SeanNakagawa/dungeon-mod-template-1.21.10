# Weapons and Gear

Numbers for right clicks and special mechanics are in `Config.java` under `weapons` (melee) and `marksman` (ranged), and can be changed without code. Base numbers are in `WeaponType.java`. Ticks: 20 = 1 s.

## Rules
- A type's left and right click are the **default for every future weapon of that type**, unless said otherwise. Higher rarities may get a different secondary or primary and still belong to the type.
- The **main hand** decides the right click. Cooldowns are per type, so a second sword doesn't dodge one.
- Tooltips: short description of the primary (above all if it has a mechanic) and the secondary. Say "One-Handed Weapon", not how to combine it. A small class icon (sword, arrow, magic) instead of "Best for". Uniques say "Unique Weapon".
- Swapping weapons drops a charge and never resets a cooldown.
- Meters (Momentum, charge, Guard Integrity, Hook meter) sit right under the crosshair. Bow charge look: silver bar.

## Melee
| Type | Attack / ticks / reach | Left click | Right click |
|---|---|---|---|
| Shortsword (1H) | 30 / 7 / 3.3 | 5-step combo. Hits build **Momentum**: 10 stacks of 2% attack speed, fades after 3 s without a hit (misses don't cost any) | **Blade Flurry**, 8 s: 8 strikes with two swords, 4 with one. Every two hits add a stack |
| Dagger (1H) | 17 / 4 / 2.7 | 4 quick strikes. +40% crit chance from behind | **Phantom Rush**, 7 s: dash through enemies, they bleed. Press again within 1 s to return. The cooldown only starts after that. 15% attack speed meanwhile |
| Axe (1H) | 35 / 8 / 3.4 | Right, left, spinning slam | **Hook and Haul**, 6 s (3 s on a miss): pulls an enemy to you off balance, one per axe. Left click within 1.2 s is the slam. Bosses and minibosses pull you to them. **The right click of every future axe too, unless Sean says otherwise** |
| Longsword (2H) | 62 / 13 / 4.6 | Wide cleaves | **Defensive Stance**: hold to block 85% from the front, costs **Guard Integrity** (25% to raise, breaks at 0). Left click while blocking = Guard Counter (45%) |
| War Hammer (2H) | 95 / 21 / 4 | **Crushing Momentum**: each swing adds a stage (1 to 4), hit or miss. Faster each stage, 3 and 4 hit harder, 4 knocks down. Back to dragging after 1.5 s | **Earthshatter**, 4 s: spends all stages, bigger with more |
| Guard Spear (2H) | 58 / 10 / 5.2 | Precise thrust, whoever is behind takes half | **Lance Dash**, 6 s: hold up to 3.5 s, steer A/D, carry up to 5 at stomach height, 20% less damage taken. Let go = throw off, bleeding. Left click with 1 to 3 = Impaling Reversal, 4 or 5 = Spear Vault. Walls and bosses stop it |
| Flail (2H) | 48 / 14 / 10 | **Chain Strike**: 10 blocks, stops at the first enemy, reels back | **Chain Cyclone**, 6 s: hold to spin up, let go to sweep |
| Hook Swords (Legendary unique, always two) | 27 / 6 / 3 | **Weaver**: 7 cuts, the last an X that bleeds. +5% meter per enemy hit | **Hook Arts**, paid with the meter, below |

**Hook Arts** (hold RMB, then): let go = Passing Guard, a parry that returns shots (65%) · LMB = Orbit, linked swords spin up to 4 s (75%) · G = Slingshot, grapple to a wall up to 18 blocks and launch (90%) · Z = Shoulder Throw, one enemy within 5 blocks, not bosses (95%). The meter holds 5 s, then drains 20% a second.

## Ranged
| Type | Attack / ticks / range | Left click | Right click |
|---|---|---|---|
| Longbow | 85 / 10 / 90 | Draw (0.5 s full) and release | **Eagle's Focus**, 10 s: 5 s of zoom, heads marked, +15% headshots |
| Shortbow | 26 / 7 / 42 | Quick arrows | **Volley**, 5 s: 9 arrows, each finds a target |
| Crossbow | 95 / 13 / 60 | Wind up 0.65 s, goes through 2, some armor | **Piercing Bolt**, 8 s: goes through 6 and most armor |
| Repeating Crossbow | 34 / 8 / 38 | Hold for a stream | **Overload**, 14 s: 4 s of faster fire, then a rest |
| Hand Crossbows | 23 / 6 / 30 | Left and right in turn | **Bolt Fan**, 6 s: hold with arms crossed, fling 9 bolts. Tightest at 1.5 s, fires itself at 3 s |
| Heavy Ballista | 260 / 24 / 80 | Wind up 1.2 s, one huge bolt, kicks you back | **Anchor Shot**, 12 s: carries off up to 3, knocks others aside, blows up when full, at walls and bosses, or after 5 s |
| Flintlock Rifle | 92 / 16 / 100 | Hits at once | **Scope** 3.2× |
| Flintlock Pistol | 44 / 9 / 34 | Hits at once | **Iron sights** 1.5×, centered |
| Handcannon | 70 / 16 / 30 | Blast. Landing one near your feet throws you up for a little health, never hurts teammates | none yet |
| Knife / Tomahawk / Javelin | 26/6/26 · 40/9/22 · 62/13/34 | Stay stuck in enemies and walls | **Rend**, 8 s: throw 15% faster for 5 s, then everything rips out and hits again. RMB = early |
| Chakram | 52 / 9 / 50 | Bounces up to 7 times | **Recall**, after 0.3 s at the earliest |
| Cinder Bellows (Epic unique) | 15 / 4 / 14 | Cone of fire | **Backdraft**, 7.5 s: one wide burst |
| Rivet Mortar (Epic unique) | 125 / 28 / 40 | Bouncing round grenade. Never crits, no zoom | **Cluster Payload**, 9 s: splits into 6 |

Hand Crossbows, bows and guns slow you while charging. Orbs also work with an empty main hand.

## Magic
Types: Staff 58/17/32, Wand 26/6/28, Tome 120/30/20, Catalyst, Orb (off hand, Epic and up only).

**Weapons with two spells** (from the friend's spell pack):
| Weapon | School | Left | Right |
|---|---|---|---|
| Kindlewick Wand | Fire | Cinder Flick | Bubblecatch |
| Sproutspindle Staff | Nature | Whirlseed | Rootsnare |
| Duskhook Staff | Dark | Dusk Crescent | Candle Thief |
| Scrivener's Wand | Arcane | Glyphdart | Loose Pages |
| Tanglespark Wand | Storm | Static Lash | Stray Spark |
| Moonweight Tome | Gravity | Pocket Moon | Second Hand |
| Skipstone Staff | Cosmic | Comet Skip | Second Hand |
| Nullneedle Wand | Void | Rip | Siphon |

Rarer = bigger spell effects, and many do more.

**One simple demo weapon per school** (placeholders in `Casts.java`): Emberwake, Tidecaller, Thornroot, Soul Lantern, Runeweaver, Stormcaller, and the strange five from bosses and secrets: Singularity (gravity), Borrowed Hourglass (time), Starfall Codex (cosmic), Riftblade (void), Crimson Chalice (blood).

**Orbs** (use = Left Ctrl): Mending (heals; Mending Burst), Warding (blocks shots; Ward Dome), Stinging (attacks; Sting Swarm), Rings (Ring Storm).

## Uniques and who drops them
| Unique | Effect | From |
|---|---|---|
| Unburied Greatsword (Epic) | Below half health swings send a blade of force | Unburied 12%, Throne Knight 15% |
| Widow's Chain (Epic flail) | 20% to chain an enemy to the floor for 2 s | Widow 12%, Seraph 8%, Reliquary 5%, Gatekeeper 5% |
| Razor Whip (Mythic flail) | Cuts everyone in a 10-block circle ahead | Widow 3% |
| Hook Swords (Legendary) | see above | Brothers 10%, Unburied 3% |
| Gatebreaker (Rare hammer) | Stuns enemies above 90% health | Headsman 6%, Dreadringer 6% |
| Warden's Oath (necklace) | 6 Defense per enemy within 6 blocks, up to 36 | Stag 6%, secrets, elites rarely |
| Heartwood Locket (necklace) | Standing still 2 s grows a shield | Old Root 12%, Seraph 8%, Stag 6%, Pallbearer and Choir 5%, secrets |
| Twin Band (ring) | Near a teammate +10% damage, alone 25 Defense | Brothers 12%, Reliquary 6% |
| Magister's Eye (headwear, Legendary) | Ultimate resets all other abilities | Magister 12%, Knight 15%, Aurelia 6% |
| Broken Crest (bracelet) | Attackers are weakened | Marrowbloom 6%, secrets, elites rarely |
| Cinder Bellows | see above | Old Root 6%, Lantern Procession 5%, Stag 4%, secrets |
| Rivet Mortar | see above | Reliquary 8%, Widow 6%, secrets |
| Singularity / Hourglass / Codex / Riftblade / Chalice | strange schools | Knight, Magister, Aurelia, Brothers, Seraph, Widow, Old Root, Unburied; Chalice in secrets |

New bosses still share these. **None of the new bosses or minibosses has a unique of its own yet.**

## Armor sets (2 / 3 / 4 pieces)
Bloodsworn (Berserker): Strength / – / kills give attack speed. Gravekeeper: Defense / +20% to undead / undead kills heal. Infernal Regalia: Fire / longer burns / burning enemies erupt. Verdant Vestments: Nature and Mending / – / heals linger. Astral Architect: Arcane / cheaper spells / every 3rd spell adds a bolt. All but Bloodsworn use recolored placeholder art.

## Reforges
Weapons: Swift, Keen, Brutal. Melee: Mighty, Sweeping. Ranged: Steady, Scattering, Piercing. Magic: Arcane, Flowing. Worn: Sturdy, Vital, Fleet. Any: Lucky.

## Weapon evolution (needs → two paths, chosen at the Blacksmith)
- Training Bow (500 hits, 50 kills, 100 crits) → Splinterbow (crits split) or Watcher's Bow (far hits build a shield)
- Berserker Axe (80 kills, 40,000 damage) → Gorefeast (every hit bleeds) or Bulwark (hits give Defense)
- Training Staff (400 hits, 60 kills) → Wellspring Staff (every 4th cast free) or Shatterglass Staff (1 in 5 hits bursts)
- Unburied Greatsword (5 bosses, 3 runs) → Kingsfall (stronger on the weak) or Oathkeeper (Bulwark)
