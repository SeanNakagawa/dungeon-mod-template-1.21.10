# Aurelia, the Eternal Bloom: Encounter Expansion

**Status: OLD, replaced. An earlier proposal that was never built. The approved design, which is in the game, is under Floor 8 in `05_BOSSES.md` and Gilded Hall in `06_ROOMS.md`.** Floor 8. Written 29 Dec 2026 against `dungeon-26.3` (`8f5d8f2`).

Based on Sean's expansion brief, the original brief (`design-notes/09_aurelia.txt`), docs 04, 05, 06, 09 and the fight as it is in `BeastFights.Aurelia`. Damage numbers are written for level 1, like in the code. All new numbers are starting points for playtesting.

---

## 1. The fight in short

**The question this boss asks: what is keeping her young, and what happens when she has to look?**

| | Stage | Her look | Can she be hurt? | What players do | Target time |
|---|---|---|---|---|---|
| 1 | **The Eternal Youth** | Young | No | Find and destroy the life vessels | 90 to 150 s |
| 2 | **The End of Perfection** | Young | No | Breathe. She comes down the stairs | 12 s |
| 3 | **The Duel** | Young, then aging | Yes, 100% to 33% | Fight her | 120 to 180 s |
| 4 | **The Mirrors** | Ancient | No | Pull the cloth off four mirrors, then the great one | 70 to 110 s |
| 5 | **The Shattered Reflection** | Ancient | No | Watch, then dodge the mirror | 16 s + 4 s |
| 6 | **The Last Confrontation** | Ancient | Yes, 33% to 0 | Finish it | 50 to 80 s |

About 6 to 9 minutes. Her health stays what it is today. The extra length comes from objectives.

**Two objectives, one idea.** The room has four streams running *to* her platform in stage 1, and four gold cords running *to* the great mirror in stage 4. Players learn "cut the four things, then the center opens" the first time, and recognize it the second time. That keeps the boss inside the "one clear mechanic" rule from 05.

**Her two magics have their own colors, so the screen stays readable:**

| Color | Means |
|---|---|
| Violet and magenta | Her own magic (as now) |
| Warm gold with a sickly green edge | Stolen life. Only in streams, vessels and Life Drain |
| Dull silver | Mirrors and glass |
| Red on the floor | Hurts you. Always, whatever it belongs to |

The stolen life must stay yellowish. Clean green (`0x7BE07A`) belongs to the Grand Wizard.

---

## 2. The room: Aurelia's Ballroom

Floor 8 gets its own room, the way floor 10 has the throne room. It replaces the round arena for this floor only.

### Plan
Measured from the middle. x is to the side, z runs toward her platform.

| Part | Where | Notes |
|---|---|---|
| Whole room | 47 wide, 58 long, ceiling about 17 | A little smaller than the throne room (51 x 70) |
| Dance floor | 32 wide, open | Polished pale stone with a dark inlaid rose pattern. Nothing stands on it |
| Pillars | x ±16, z -20, -10, 0, 10 | Eight. **They stop her bolts**, so they're real cover |
| Side aisles | 6 wide, behind the pillars | Portraits, furniture against the walls, the four mirrors |
| Four mirrors | On the side walls (x ±22), z -15 and 5 | Between pillars, so there's room to pull |
| Four vessel places | x ±10, z -9 and 8 | Over the dance floor, reachable from all sides |
| Platform | z 20 to 29, 3 blocks high | Six half steps, 15 wide in front, plus a narrow flight on each side. **Always three ways up** |
| Great mirror | Back of the platform | About 5 wide and 7 tall, in a huge gold frame |
| Players arrive | z -24 | They see the platform straight ahead |

### What tells the story
- **Portraits** go from the entrance to the platform: a child, a girl, a young woman. Then the same young woman again and again, in dresses from older and newer times. The last frame before the platform has been slashed. It showed her first gray hair.
- **Mirrors** are all covered in heavy wine-red velvet with a gold hem, tied with cords. She hasn't looked in years.
- **Windows** are tall and full of warm afternoon light, deep under the ground. The light is false, and it's paid for by the vessels.
- **Furniture** is kept perfect: chairs in rows, a set table, a clock with no hands.
- **Nature is held back, not absent.** A few roots behind the window glass, clipped rose briars along the skirting, moss only at the entrance. No overgrown walls. She prunes.

### The room ages with her
| Moment | What changes |
|---|---|
| Last vessel dies | The false daylight goes out. Cold blue light and candles remain |
| She turns 66% | Portrait paint cracks. Some chandelier candles die |
| She turns 33% | The faces in the portraits have faded. Petals lie on the floor |
| Shield detonation | The windows blow out, roots hang in, glass covers the floor |

Light level for *playing* stays the same throughout. Only the color changes.

**Avoid:** mirrors, windows and chandeliers lined up so they read as a face, and uncovered mirrors with a figure or eyes in the glass.

---

## 3. Stage 1: The Eternal Youth

She stands on the platform, composed, hands folded. She doesn't walk, dodge or flinch.

### The shield
It isn't there until something reaches her. Then it's there at once, always the same, always perfect: a round lattice of thin violet runes with a rose in the middle and one ring for every living vessel.

| What hits it | What happens |
|---|---|
| Projectiles and spell bolts | Glance off at an angle, harmless. They never fly back at players |
| Melee | A clear chime, no damage. The attacker is pushed back about 4 blocks |
| Beams, areas, burns | Stop at the shield. No status sticks to her |

- The push happens at most once every 0.8 s per player, so fast weapons don't get juggled. It never pushes anyone into a marked area's center: it always goes away from her, toward the stairs.
- It fades after 0.6 s. She doesn't look at it. **She never reacts to being attacked, and that is the insult.**
- Each vessel destroyed puts out one ring. The rest stays flawless. This is the progress display on her body.

### The life vessels
The people are her guests: they were invited here and never left. (The 50-kill title is already "Last Suitor", so this fits what's there.) They're dead, and stay dead: no movement of their own, no light in the eyes.

**Look:** a withered, gray, aged body in the remains of fine evening clothes, hung by roots around the arms and chest, partly closed into a shell of bark and dried petals. Four different bodies and poses. They hang from long roots at different heights.

**Count:** 3 for one or two players, 4 for three or more. With 3, the fourth root still hangs there with an empty, used-up shell and no stream.

**Two layers**
| | Shell | Body |
|---|---|---|
| Health, compared to hers | 4% | 6% |
| Look | Closed, a glow through the cracks | Shell hangs open, the glowing chest is exposed |
| Height | Lowest part 1.5 blocks over the floor or less | Roots slacken, it drops to chest height |

- **Every vessel can be reached with a sword at all times.** The different heights come from the length of the body and the roots. This matters: Berserkers have no way to hit something under the ceiling.
- Damage stays. Shells don't grow back.
- Vessel health uses the usual party scaling (+40% per extra player).
- The vessels fill ultimates and mana like any enemy. Otherwise this stage would starve everyone.

**The stream:** from the chest, up over everyone's heads (5 blocks or higher), to the platform. A thick pulse travels along it every second, like a heartbeat. It's never on the floor and never hurts anyone.

| What happens | What you see |
|---|---|
| Vessel hit | Its stream flickers, the pulse stumbles |
| Shell breaks | Stream gets thin and uneven |
| Vessel destroyed | Stream snaps in the middle. The end whips back to the platform, one shield ring goes out |
| Right after | The other streams glow brighter for 3 s. She casts a little faster until the end of the stage |

### How players find out
1. First hit on the shield: "Nothing touches her".
2. Second hit, or 10 s: all streams pulse strongly once, with a heartbeat sound from the *bodies*.
3. After 25 s without damage on a vessel: the hint line says "Her youth comes from the bodies. Cut them down".

The boss bar shows the vessels instead of her health in this stage: one bar, marks between vessels, a lock on it.

### What she does meanwhile
All from the platform. Pause between attacks: 34 ticks with all vessels, 24 with the last one.

| Attack | In this stage |
|---|---|
| **Hexbolt** (existing) | Young version. Prefers whoever is hitting a vessel. Pillars block it. Range up to 45, since the far vessels are out of reach today |
| **Withering Curse** (existing) | This is the circle under you that erupts. Only on up to half the party (at least one), not on everyone |
| **Servants** (existing) | 2 Briarhounds and 1 Gravebloom, going for whoever hits a vessel. At most 3 alive, +1 for every two extra players |
| **Still Life** (new) | Punishes standing still, see section 9 |
| **Briar Screen** (new) | Roses close off part of a vessel, from the second vessel on |

Vanishing Act, Life Drain and Desperate Rejuvenation wait for later. She has no reason to use them yet.

---

## 4. Stage 2: The End of Perfection

Short film, about 12 s, skippable by vote. All servants wither and all marks disappear first, so nobody is hit during it or right after.

| Seconds | What happens |
|---|---|
| 0 to 2 | The last stream snaps. Its end whips into the platform |
| 2 to 3.5 | The shield appears on its own, for the first time without being hit. It flickers, and goes out ring by ring |
| 3.5 to 5 | The daylight in the windows dies. **Silence** |
| 5 to 7 | Close on her. She looks at her own hand, still smooth. Then down at the players |
| 7 to 9 | "You have no idea what you've taken from me." |
| 9 to 12 | She lifts her gown and walks down the stairs. Unhurried, angry |

She arrives **completely young, at full health**. No wrinkle, no gray hair, no cough. The only change is her face and that she walked down to them.

---

## 5. Stage 3: The Duel (100% to 33%)

The conventional fight, with everything she has today except Desperate Rejuvenation, which waits for 33%. Two things are new: she now has to **raise her shield herself**, and the attacks overlap in planned pairs.

### Young, 100% to 66%
Hexbolt, Withering Curse, Servants, Vanishing Act, Life Drain, Still Life, Raised Ward. Graceful, evenly paced, one thing after another. Pause 24 ticks (as now).

### Aging, 66% to 33%
The same, with her existing aging versions, plus shed runes. Pause 19 ticks (as now). Her hands shake, runes drift out of line, and the shield fails her.

### How the shield ages
This is the clearest picture of the whole fight. The same six-petal shape is used every time, so the difference is easy to see.

| Age | Shield | What players do with it |
|---|---|---|
| Vessels alive | Automatic, perfect, untouchable | Learn to leave it alone |
| **Young** | She raises it by hand: six petals, closed, 3 s, at most every 14 s | Break it (4% of her health in damage) and she's **Exposed** for 2 s. Or wait: it folds away |
| **Aging** | Two of six petals are missing and the rest turns slowly. After 3 s it collapses, she pulls it together once more, and it collapses again | Hit through the gaps. When it collapses, step out of the marks where its runes fall |
| **Ancient** | Always there. A storm of runes that flies apart and slams back together | It can't be broken for good. See stage 6 |

She attacks no one while a raised ward is up in the Young and Aging forms, so it's a breather and a chance, not dead time.

### At 33%: Desperate Rejuvenation
Her signature becomes the turning point, once, in the middle of the dance floor. It plays as it does today: the clock runs backward, she flickers between her ages, players hurt her while it slips, then leave the circle.

- Her health can't drop below 33% here. Hurting her still matters: it cancels what she heals (up to 6%), so a good party starts the last stage with less to do.
- **It fails.** The years come back all at once and she is ancient, for good.
- "I will not grow old. Not for you. Not for anyone."
- Her wards slam shut around her. Bar locked.

---

## 6. Stage 4: The Mirrors

She's sealed and stronger than ever. Hint: "Nothing gets through. She has covered every mirror in this room". After 15 s: "Pull the cloth off the mirrors".

### Pulling the cloth
**Right click the gold hem to grab it, then walk away from the mirror.** The cloth drags behind you, heavy, and slides down bit by bit.

| | Side mirrors (4) | Great mirror |
|---|---|---|
| Distance to pull | 6 blocks | 11 blocks |
| Time alone | About 4 s | About 8 s |
| Two people | A third faster | A third faster |

- You walk at about a third of your speed and can't attack. **You can let go at any moment** (right click again, dodge, or use any ability).
- What's pulled stays pulled. Nothing slides back up, so ducking away never costs progress.
- A hard hit makes you let go. Small ticks don't.
- The gold hem shimmers on every mirror that's still covered, the same way the Widow's stones are lit.
- Going down lets go of the cloth. Anyone can take over.

This is slow and exposed, but the player is always *moving* and always has a decision: finish this pull, or let go and dodge.

### The great mirror opens last
Four gold cords run along the walls from the side mirrors to the great one. Each uncovered mirror drops one cord. While any is left, the great cloth can't move, and grabbing it makes the remaining cords glow.

### What uncovering does to her
Each time a mirror is bared:
1. **She looks.** For 2 s she stops, turns toward it, throws an arm in front of her face. This is the players' breather.
2. **Lash out.** One wide blast toward the mirror (marked cone, 1.6 s warning). Leave the glass.
3. **She avoids it from now on.** She never appears or stands within 7 blocks of an uncovered mirror.
4. Her wards fly apart more often and her pause gets shorter: 16, 14, 12, 10 ticks.

Point 3 makes the order a real choice: every mirror also wins a quieter corner. Her bolts still reach into it.

### Attacks
Hexbolt (ancient, one huge), Withering Curse, Vanishing Act (violent), Life Drain, shed runes. **No servants, no Still Life, no Briar Screen**: there's enough to watch.

### Something for whoever isn't pulling
Hitting her wards does no damage, but **8% of her health in blows scatters them**. She staggers for 2 s and drops whatever she was casting. At most every 12 s, and four runes fall as marks around her.

So a party can split into pullers and people who keep her busy. Alone, you use the breathers instead: after each mirror, after each Vanish, or by scattering her first and then pulling.

### The last cloth
On the platform she uses only Hexbolt and Withering Curse against the puller, never Life Drain or anything that covers the whole platform. Three ways lead off it. Teammates can stand in front and take the bolt.

---

## 7. Stage 5: The Shattered Reflection

### The film, 16 s
The first time through it can't be skipped, afterwards the party can vote (same rule as the finale). As it begins, everyone is placed on the dance floor, at least 14 blocks from the great mirror. All attacks end.

| Seconds | What happens | Camera and sound |
|---|---|---|
| 0 to 1 | The cloth slides off the great mirror | Low, from the dance floor. Heavy fabric |
| 1 to 1.6 | Mid-cast, she freezes. The spell falls out of her hands | Every sound stops |
| 1.6 to 3.4 | She flies to the platform, runes whirling | Camera follows behind her |
| 3.4 to 4.4 | She lands. Her back fills the picture | One footstep |
| 4.4 to 6.4 | **We see her in the glass** | Slow push in over her shoulder |
| 6.4 to 8.6 | One hand comes up and touches her cheek, very slowly | Only the hum of the runes |
| 8.6 to 11 | The other hand goes to her hair and smooths it, the way she did when she was young. It falls back. She tries again | From the side, both of them in view |
| 11 to 12.6 | Her hands stop. Head tilts, shoulders rise, she steps back once. Confusion becomes horror | Close. A high thin tone begins |
| 12.6 to 14 | The runes tremble, lose their shape, pull inward | Tone climbs |
| 14 to 16 | **Detonation.** Wards burst outward, windows blow out, candles go dark | Wide, from the entrance. Silence for half a second, then everything |

She says nothing in the whole scene.

**The reflection** is a second model of her behind the frame, in a shallow recess, playing the same movements mirrored. Minecraft can't reflect, but this looks like it can.

**The shockwave** pushes everyone back as control returns, and does **no damage**. Nobody should be hurt by something they had to watch.

### The mirror, live, 4 s
Players have control again. This part is an attack, so it follows the attack rules.

| Seconds | What happens |
|---|---|
| 0 to 1.2 | She turns to the mirror and claws at the air. It tears out of its frame, stone and gold breaking |
| 1.2 to 2.2 | It rises and **turns until its face points at the nearest player**. A 5-wide red lane follows them |
| 2.2 to 3.1 | The lane stops moving. This is the dodge window: 0.9 s, plus the flight |
| 3.1 to about 4 | It flies, upright and turning slowly, one huge heavy object. No glow, no trail, only wind and falling splinters |

| Part | Damage | Rule |
|---|---|---|
| **Direct hit** | 70, the highest of any boss today (the Knight's sweep is 62) | Hits one lane. Shatters on the first player |
| **Burst** where it breaks | 24, within 5 blocks | Marked during the flight |
| **Falling shards** | 14 each, ten marked circles of 1.3 within 10 blocks, 0.9 s later | At most two can hit the same player |

- A pillar stops it. Standing behind one saves you from the glass itself, but not from the burst if you hug it.
- Nobody can take more than the direct hit *or* the burst, never both.
- To check in testing: the direct hit shouldn't take a healthy, properly geared player from full to zero. Alone, going down ends the run.

**The glass stays on the floor until the end.** Large recognizable pieces of the frame and mirror, plus glitter. Walking on it is safe: permanent damage on the floor would break the "red means it hurts" rule. She uses it instead (Glass Storm).

---

## 8. Stage 6: The Last Confrontation (33% to 0)

Her shields are gone and don't come back. She's ancient to the end, hunched, hair loose, no more graceful poses. The bar unlocks: "She has nothing left to hide behind".

| Attack | In this stage |
|---|---|
| **Hexbolt** | The one huge bolt, plus two that go visibly wide. She can't aim them anymore |
| **Withering Curse** | As now, on everyone |
| **Vanishing Act** | Twice in a row, both with the violent burst. The second place is marked before she arrives |
| **Life Drain** | As now. The stolen years show for a moment in the *tendrils*, not on her |
| **Desperate Rejuvenation** | As now, but **her look never changes**. The clock turns, the light gathers, and nothing happens to her. Still leaves her Exposed |
| **Glass Storm** (new) | Uses the mirror on the floor |

Pause 13 ticks (as now). It's the shortest fighting stage on purpose: fast, loud, few rules, everything already learned.

**Her death:** the existing one. Suggestion: at the moment she falls she's still trying to cast Rejuvenation, and the clock around her stops. She never gives up, never chooses it. Then the portraits are blank.

---

## 9. Attacks

### Existing: kept or changed
| Attack | Verdict | What changes |
|---|---|---|
| Hexbolt | **Keep** | 45 range from the platform. Two stray bolts in stage 6 |
| Withering Curse | **Keep, small change** | Up to half the party in stage 1. Never lands on someone who's being held |
| Servants | **Keep** | Stage 1 and the duel. Target whoever hits a vessel. Wither when the stage ends |
| Vanishing Act | **Keep, small change** | Avoids uncovered mirrors. Double in stage 6 |
| Life Drain | **Keep** | Gold-green like the streams, so it reads as the same theft. No healing while sealed |
| Desperate Rejuvenation | **Keep, moved** | Once at 33% as the turning point with the flickering ages. In stage 6 without them |

Nothing is removed. Rejuvenation has to move because it asks players to hurt her, and in stage 4 nobody can.

### New
| Attack | Stage | Warning | What it does | How to beat it |
|---|---|---|---|---|
| **Still Life** | 1, duel | A gold picture frame draws itself around someone who stayed within 2.5 blocks for 3 s, then 1.2 s | 18 damage and held for 0.8 s, like a painting | Move. Circling a vessel while hitting it is enough |
| **Briar Screen** | 1 | 1 s of growing roses | Covers about half the way around a vessel for 10 s. Can be cut down | Walk to the open side, or cut |
| **Raised Ward** | Duel | She lifts both hands | See section 5 | Break it, hit the gaps, or wait |
| **Shed Runes** | Aging, 4 | 4 circles of 1.6, 1.1 s | 16 each. Fall where the petals were, so always around her, never under a cloth puller | Step between them |
| **Lash Out** | 4 | Cone toward the bared mirror, 1.6 s | 30 and a strong push | Leave the glass, you just finished there |
| **Glass Storm** | 6 | Shards lift and tremble along 3 lanes for 1.3 s | They shoot *toward her*. 26, only one lane can hit you | Read the lanes on the floor. Gaps are at least 4 wide |

Still Life and Briar Screen fit her and nobody else: one preserves you like a portrait, the other is a garden kept in order.

### Planned pairs
| Stage | Pair | The question |
|---|---|---|
| 1 | Still Life + Hexbolt | Keep circling, but put the vessel or a pillar between you and her |
| 1 | Servants + Briar Screen | Clear the way, or go to another vessel |
| Young | Curse, then Vanishing Act | Drop the curse where she isn't going to be |
| Aging | Collapsing ward + Curse | Leave the runes without carrying the clock into friends |
| 4 | Curse + pulling | Is there time to finish, or let go? |
| 6 | Glass Storm + Hexbolt | The big bolt is slow. Choose the lane gap it isn't flying through |

---

## 10. Keeping it fair and readable

**Never at the same time**
- Two attacks that both say "get away from here" (Life Drain, Rejuvenation, Lash Out, Shed Runes).
- Anything that holds a player and anything that erupts under them.
- A new area while the mirror is in the air.
- Large marks on all three ways off the platform.

**How much at once**
| | Alone or two | Three or more |
|---|---|---|
| Large areas | 1 | 1 |
| Aimed attacks in the air | 1 | 2 |
| Servants attacking | 1 | 2 |

**For the eye**
- Marks are drawn over everything. Streams stay overhead, glass glitter stays dull.
- Rune particles thin out while a mark is on the floor. The detonation is the only moment with full effects, and nothing has to be dodged during it.
- Every important cue also has its own sound: chime (shield), heartbeat (vessels), clock (curse), cloth, glass.

**Alone and in a group:** everything works for one player. No objective needs two people, and none has a timer that kills the party. Failing a pull costs time only. Up to 6 players: two targets for vessels and mirrors are always open, so people spread out.

---

## 11. Animations and models needed

She has 9 recorded moves in each of the 3 ages: idle, walk, bolt, curse, summon, vanish, drain, rejuvenation, death. All stay in use. Her models stay as they are.

| New move | Age | For |
|---|---|---|
| Composed stance, hands folded | Young | Stage 1 |
| Looks at her hand, looks down, lifts the gown and descends | Young | Stage 2 film |
| Raise ward, ward breaks | Young, aging | Duel |
| Struggling stance, hands pulling runes together | Ancient | Stage 4 |
| Turns away, arm over her face | Ancient | Mirror bared |
| Stagger | Ancient | Wards scattered |
| Flight and landing | Ancient | Film |
| **Reflection:** cheek, hair, second try, step back | Ancient, plus a mirrored copy | Film |
| Tears out and throws the mirror | Ancient | Live throw |
| Feral stance, glass storm | Ancient | Stage 6 |

**Expressions:** her face is painted pixels, and the only moving part is the blink. Confusion and horror have to come from her head, shoulders and hands. A few extra face textures (cracked composure, horror, fury) on the same model would help a lot in the close-ups.

**New models:** 4 vessels (closed, open, destroyed), great mirror (framed, torn out, pieces on the floor), side mirror, cloth in about 5 positions, portraits in 3 conditions, frame for Still Life, rune petals.

**New blocks**, for the Dungeon Blocks tab: ballroom floor and rose inlay, gilded trim, window with and without light, velvet drape, portrait, chandelier.

---

## 12. What this needs from the code later

Only so the size is clear. No code is part of this proposal.

| Already there | New |
|---|---|
| Sealing her, health floors, stages with their own bar (Seraph, Finale) | A room of its own for floor 8, with a raised platform. Attack heights only know the throne room's steps today |
| Destroyable objects with a timer (Seraph's vines) | A shield that reacts to who hits it and from where |
| Right-clicking arena objects (Chained Widow) | Grab and pull |
| Films, models that only act, skip votes | Mirrored actor, the thrown mirror as an object that blocks and breaks |
| Marks, pools, holds, bolts, servants | Rules for what may overlap. She runs one attack at a time, so pairs come from things that linger |

The biggest pieces are the room, the animations and the reflection film. **Suggested order if approved:** (1) room as a plain blockout with vessels and shield, (2) mirrors and pulling, (3) duel changes, (4) film and throw, (5) final art. Each can be played before the next begins.

---

## 13. Where this differs from the brief

| Brief | Here | Why |
|---|---|---|
| Bodies hang at different heights | They do, but each can be reached from the floor | Melee classes couldn't take part |
| Circles under players in stage 1 | The existing Withering Curse | It already is exactly that. A second one would look the same |
| Shield detonation as a massive shockwave | Pushes, no damage | It ends a film nobody could move in |
| Glass stays on the floor | Stays, but only hurts when she uses it | Invisible constant damage isn't readable |
| Crone form is invulnerable, final form can be killed | Her last 33% is saved for stage 6 | So both are true without adding health |
| "Don't make her another Verdant Sovereign" | Read as the Grand Wizard of floor 10 | That name isn't in the documents. Kept apart by color, by clipped roses instead of wild growth, and by no roots as weapons |

---

## 14. Decisions for Sean

1. **Pulling the cloth:** grab and walk (recommended), or stand still and hold right click for a few seconds? Holding is simpler to build, but it's less physical and roots the player in place.
2. **Fight length:** is 6 to 9 minutes right? The documents say boss length is still open.
3. **The bodies as her ball guests and suitors:** yes, or leave it unsaid who they were?
4. **Servants:** keep Briarhounds and a Gravebloom for now (recommended), or design creatures of her own? The original brief wanted them to look like *her* creations.
5. **Her death:** add the "still casting" detail, or leave it exactly as it is?

Once approved, docs 05 (her entry), 06 (boss places) and 08 (tasks) need the short version of this.
