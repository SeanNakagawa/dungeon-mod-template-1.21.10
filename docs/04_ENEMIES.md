# Enemies and Minibosses

Code: `Beasts.java` (who they are and every attack), `Archetype`/`Footwork`/`Foe`/`Squad` (how they think), `Modifier` (elites). Models in `assets/dungeon-mod/sculpts`, recorded moves in `beasts`. Bosses are in 05.

## Look: the rules for everything that lives here
**Why they exist:** the Grand Wizard's spell woke up what was already in the catacombs: roots, fungi, bones, armor, stone. **Nature repurposes, it doesn't restore.**
- Roots and vines are the muscles. Bones, armor, weapons and stone are only building material, often in the wrong place: a sideways ribcage, a helmet in a torso, a blade grown into an arm.
- They look **grown and tangled**, never assembled. Not "a skeleton with vines on it". Each one needs its own silhouette, readable from far away.
- **Nature monsters have no eyes and no face.** Dead remains stay dead: no light in eye sockets. Only the plants are alive.
- No accidental faces in architecture (doors, windows, blocks that read as eyes). No floating parts without a visible connection.
- An object that defines a creature is part of its body, not a prop it carries.
- Colors: weathered gray stone, dirty bone, dark deadwood, muted green, moss, small fungus accents. Little glow. Movement looks physical, not magical.
- Detailed style, mostly smooth textures. Rough only for hay, straw and old bone.
- Exception: the original Mycelial Choir heads have faces, because they were alive when the spell was cast. Newer growths don't.

## Attacks: the rules
- Attacks come from the body. Two creatures shouldn't share the same slam, sweep and charge.
- Each attack: windup you can read, hit at the exact frame it shows, recovery. Big misses leave an opening.
- Parts of a creature move at different times, not in sync.
- Minibosses need at least one attack that gives players a choice or lets a teammate help.

## AI types
| Type | Behavior |
|---|---|
| Bruiser | Walks at whoever hurts it most, protects the back, slow and hard |
| Assassin | Circles behind, goes for the weak and lone, hops away |
| Ranger | Keeps distance, aims along a red line |
| Healer | Hides behind others, heals and shields |
| Caster | Circles under you, weakening bolts |
| Skirmisher | Weak, fast, from all sides |

They take turns attacking. **Elites** get up to 3 modifiers: Agile, Armored, Vampiric, Empowering, Explosive, Frenzied, Regenerating, Cursed, Guardian, Reflective.

## The 16 normal enemies
HP is a multiplier of the base enemy. Letters are the models in use, picked at random.
| Enemy | Type, HP | What it is | Attacks |
|---|---|---|---|
| Mossbound Skeleton (b, c) | Bruiser 1.1 | Bones moved by moss and roots | claw, root whip (slows) |
| Briarhound (a, b, c) | Assassin 0.75 | Low hunter of roots and deadwood | double maul, pounce (pins), rattle (rallies others) |
| Gravebloom (a, b, c) | Caster 1.3 | Hooked carnivorous flower | snap, seeds, sinks and comes up elsewhere |
| Rotgrub (a, b) | Bruiser 1.4 | Pale burrowing grub | thrash, poison spew, dives and erupts under you |
| Sporeling (a, b, c) | Skirmisher 0.35 | Small cluster of mushrooms | bump, spore puff |
| Briarbound (a, b, c) | Bruiser 1.6 | Plant built around armor and bones | 3-hit flurry, throws scrap in a line |
| Relicbearer (a, b, c) | Bruiser 2.4 | A tomb door or monument that drags itself | drops its stone, shove, brace (less damage taken) |
| Gravehook (a, b, c) | Assassin 1.2 | Crawler with a hook on a long root | wide reap (bleeds), hook that pulls you in |
| Grave Archer (a, b, c) | Ranger 0.8 | A bow with a body grown around it | aimed shot, arrow rain, close snap |
| Ossuary Guard (b, c) | Bruiser 1.7 | Shielded guard of bones and armor | 3 slashes, bash, block, throws its shield |
| Thorncrawler | Skirmisher 0.7 | Thorny crawler | rake, lunge (bleeds), digs in once when nearly dead |
| Cryptweaver | Assassin 1 | Spider of the crypt | poison bite, web snare (roots), drops from the ceiling |
| Pallwalker (floor 3+) | Bruiser 2.3 | Tall walking coffin | club, shuts you inside, closes up below 60% |
| Candle Mourner (floor 2+) | Healer 0.9 | Hooded mourner with a lantern head and staff | wail, brings back the last one to die unless hurt enough, snuffs the light and appears behind you |
| Vigil Statue (floor 3+) | Assassin 1.5 | Statue that only moves while nobody looks | cleave, rush, cracked frenzy below half |
| Gnarlerot (floor 2+) | Bruiser 3 | Big gnarled root brute | launching slam, wide sweep, roots under you |

**Where:** Crypt = Mossbound, Sporeling, Gravebloom, Rotgrub, Briarhound and others. Bones = Mossbound, Guard, Archer, Briarbound, Mourner, Vigil. Nest = Thorncrawler, Briarhound, Sporeling, Cryptweaver, Rotgrub. Barracks = Guard, Relicbearer, Gravehook, Archer, Briarbound, Vigil. **Ember rooms still use vanilla mobs.** Lists: `roster` in `Dungeon.java`.

## Minibosses (7)
One in every Lair, sometimes a stray one (6%, floor 2+), two at once in the rare "Old Rivals" event. 6.6× a normal enemy's health, up to 2 modifiers, own health bar.

| Miniboss | Identity | Attacks and trick |
|---|---|---|
| **Marrowbloom** | Mass of bone and bloom | slam, briar swing, graves under you, spores, calls 3 Mossbound |
| **Dreadringer** | The "Walking Belfry": a bell tower on the move | bell toll, chain swing, slam, squish, chime rings, one last toll below 34%: get behind something |
| **Mycelial Choir** | 5 to 8 mushrooms stuck in one body, fighting each other | cacophony (rings that push you away), spore bursts, tether that drags, bloom, grows Sporelings. Doesn't walk |
| **Headsman** (c) | The only humanoid: execution block for a head, axe grown into an arm | sentence, cleave, dragged axe, prop, head-block drop. **If the sentence misses, the axe sticks: hit it** |
| **Lantern Procession** (a) | Lanterns tied together by hands, bone and vine | swing (5 waves), grabbing hand, loose lantern that bursts, crawling light pools, below 70% the only safe place is the light, light beam, hunts in the dark. All its fire keeps burning you. Lanterns go out when it dies |
| **Pallbearer** (a, c) | Headless body under a stone sarcophagus | haul, slam, roll, root grab, opens the lid. **Exposed while the lid is open, after a roll, or when it hits a wall.** Breaks open when it dies |
| **Gatekeeper** (a, c) | Body made of an old iron gate | shuts you in the gate (hit the lock), bars across the room or in a ring, chain low (jump) then high (stay down), block, slam, throws you |

Missing on purpose for now: breaking off single lanterns or limbs, a real one-sided shield for the Gatekeeper. See 08.

## The Seven Sins (floor 10 only, size 0.82)
Can't be killed. When knocked down they get up after 5.4 s, and only 2 to 4 attack at once.
Pride (imposing, pushes and flattens) · Wrath (fast, charges, bleeds) · Greed (pulls you and things in) · Envy (copies how you fight, close or far) · Sloth (very slow, big slowing clouds) · Gluttony (eats the fallen and grows) · Lust (look at it and your feet walk by themselves, so look away).
They're creatures grown from roots, bone, stone and armor, not people with a theme.
