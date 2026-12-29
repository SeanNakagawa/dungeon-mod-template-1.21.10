# Bosses

Code: `BeastFights.java` (Stag, Reliquary), `Aurelia.java`, `Seraph.java`, `Finale.java`, `BossFights.java` (stand-ins), base class `BossFight`, attacks run by `Brain`. Boss list: `Bosses.java`. Each boss has an intro film `intro_<id>`.

## Rules for every boss
- One clear mechanic or question per boss, not a bigger health bar.
- Phases at a share of health, each adding or changing attacks. Can't be hurt while changing.
- Attacks come from its body and story. Readable windup, exact hit, recovery.
- Works for one player and for a party (health +40% per extra player).
- Bosses can't be stunned out of attacks or carried, but take the damage.
- Unique drops and collection rewards by the same id.

## Floors
| Floor | Boss | State |
|---|---|---|
| 1 | The Unburied | stand-in: sword combos, winded afterward |
| 2 | **The Hollow Stag** | real |
| 3 | Old Root | stand-in: survive until its heart opens |
| 4 | **The Graven Reliquary** | real |
| 5 | The Chained Widow | stand-in: light enough chain stones at once, then hurt her |
| 6 | **The Hanged Seraph** | real |
| 7 | The Brothers Hollow | stand-in: bring both down close together |
| 8 | **Aurelia, the Eternal Bloom** | real |
| 9 | The Pale Magister | stand-in: beat his students to bring him down |
| 10 | **The Throne Knight, then the Grand Wizard** | real |

The plan has always been big designed bosses on the even floors. The odd ones are the older stand-ins. (The Gate Warden only appears if a floor has no boss.)

## Floor 2: The Hollow Stag
Hunched giant of branches and vines with a stag skull made of many small skulls, writhing vines inside, one bone antler and one wooden one, old weapons stuck in it. Three models (b, c, d), one picked per fight.
Phases at 65% and 35%. **Antler Sweep** · **Gravebound Charge**: on all fours, make it hit a wall → stunned, takes more, rocks fall · **Splintering Slam** · **Bonegrowth** under marks · **Hollow Grasp** (phase 2): vines lash, creatures drop out · **The Hollow Call** (phase 3): roar slows you, then a huge burst, so run early.

## Floor 4: The Graven Reliquary
A mausoleum that got up on 5 or 7 uneven root legs. **The building is the creature**: no face, no eyes, not a spider. Its double doors matter.
Phases at 60% and 30%. **Stamp** with a leg (rings to jump over) · **Sweep** · **Charge** into the wall (rocks fall, then it takes more damage) · **Collapse**: drops its whole weight · **Grave Offering** (phase 2): doors open, something pulls you in.

## Floor 6: The Hanged Seraph
A broken stone angel (model "the Veiled") used as a puppet by vines from the ceiling.
**Rules:** the stone isn't alive, no glowing eyes, not a golem. Every move is explained by a string pulling. It never stands, it hangs. It never uses its stone sword. Broken stays broken. No explosion when it dies.
**Fight:** nothing hurts the stone. Every 6 to 11 s (sooner as it loses pieces) the vines between two pieces stretch and turn red for 4 to 5 s: cut them. Damage to them stays. Six cuts: **first leg, second leg, first arm (it gets flung), second arm, neck, last strings.** Pieces stay where they fall, and each stage has its own attacks: groundfall, sweep, weight, lash, chains, thorns, thornwake, snare, grasp, canopy, wallbreaker, briarburst, ceiling collapse. It drifts slowly and sometimes gets **yanked** at you.

## Floor 8: Aurelia, the Eternal Bloom
A witch who used magic to stay young. **Hurting her makes her age**: three looks of the same woman (blonde, elegant gown; graying and worn; ancient). A mole only when older. Violet, magenta and black, sickly highlights. Elegance turns to decay, and so does her magic.
Phases at 66% and 33%. **Hexbolt**: three small when young, one huge when old · **Withering Curse**: a clock that goes off · **Servants** she made · **Vanishing Act** when you're close · **Life Drain** near her: get away · **Desperate Rejuvenation** (phase 3): turns the clock back over the arena, hurt her while it slips, then leave the circle.

**The whole fight, in the game since 29 Dec 2026.** The question: what keeps her young, and what happens when she has to see herself without it? Set in the Gilded Hall (06). All six attacks are in it. The two objectives cost her no health, and her total health shouldn't go up for them.

1. **The Eternal Youth.** She stands on her platform and can't be hurt. **The Dial**, three rings of twelve runes, swings open around whatever hits her, bounces projectiles off and pushes melee back. Each hit sends light backward along gold streams to four **life vessels**: withered people wound into root cocoons (the Chrysalis). Break the shell, then the body. All can be reached with a sword.
2. **The end of perfection.** The last stream snaps, the Dial goes out, and she walks down the stairs, still young. "You have no idea what you've taken from me."
3. **Young, 100 to 66%.** The six attacks, plus the **Ward**: she holds the Dial open for about 2 s, at most every 15 s.
4. **Aging, 66 to 33%.** "I will not grow old. Not for you. Not for anyone." Faster. The Ward sometimes collapses: the outer ring slips first, then it bursts, and she stumbles and takes more damage.
5. **Ancient, held at 33%.** Desperate Rejuvenation fails and makes her ancient. The Dial storms around her by itself and nothing gets through. Drag the cloth off four mirrors (hold it and walk backward, three rows of pins, progress stays), then off the great mirror. Every bare mirror makes her recoil.
6. **The shattered reflection.** She sees herself, touches her cheek, tries to fix her hair. The rings sink to the floor, rise again and explode. She tears the great mirror out whole and throws it down a marked lane. A direct hit downs anyone who isn't close to full health.
7. **The last of her, 33 to 0%.** No shield. She stays ancient to the end and never gives up.

- **Changed attacks:** Life Drain and Desperate Rejuvenation no longer heal her, only her face or her reflections turn young for a moment. Servants are the Porcelain Handmaid, Vanity Moth and Kept One, instead of Briarhounds and a Gravebloom.
- **New attacks:** Drawn Curtain (blocks the way to a vessel), Held Gaze (a beam on whoever stands still), Loose Runes and Shard Recall (stand between the lines).
- **Two at once** (after Sean's playtest, 29 Dec): from part 3 on, Hexbolt and Withering Curse sometimes come together, more often as she ages. From part 4 on, bolts burst where they end, and Life Drain throws bolts at whoever runs.
- **Colors:** gold is stolen life and never hurts. Violet, magenta and sick green are hers and always do.

## The story
Long ago the **Grand Wizard**, an ancient human sorcerer, cast one enormous spell that woke everything in the catacombs. It left him exhausted. The **Knight**, who had been at his side, stabbed him, took his golden thorn crown and the throne, and calls himself king. His runes are a crude copy of the Wizard's. Every creature lives only by the Wizard's magic: when he dies, all of it stops.

## Floor 10: the finale
Room: the throne room, see 06. One continuous fight, parts in `Finale.Part`:
1. **SUMMON.** The Knight stays seated and raises a hand.
2. **SINS.** Survive the Seven Sins for 60 s. They can't die.
3. **RISE, SWEEP.** He gets up and swings once across the whole room: **jump**. It kills the Sins and cuts a pillar, which stays standing.
4. **KNIGHT.** Phases at 70% and 35%. Royal Cleave, Executioner's Descent, King's Advance, Crownbreaker, Sovereign Dash (sudden speed with afterimages), Final Decree (get out of the circle).
5. **STORY.** Everyone is held and placed to watch. "Enough!", he limps back using the sword as a cane, speaks, charges, and a thorned wooden spear comes through the wall and pins him. The Wizard floats in. Two flashbacks: the awakening, the betrayal. The Wizard drains the Knight, who goes limp **before** the crown flies back. **First time it can't be skipped, later the party can vote.**
6. **WIZARD.** Phases at 72% (The Overgrowth) and 40% (The Unbound). Verdant Lance, Thornwake, Verdant Grasp, Forced Bloom, First Growth, Blooming Ruin, Briarfall, Rootbound Prison (teammates cut you out), Lifebinder (cut the roots it comes from), Thousandfold Growth (find the gaps), Cataclysmic Growth (look up / jump).
7. **RECLAIM** at 30%. The Sins' remains become **the Reclaimed** (7 s forming), then 50 s to tear it apart. Slam, sweep, spores, devour. It visibly comes apart piece by piece. **Fail = everyone dies.** Win = it falls into the cut pillar, which buries the Wizard. That only interrupts him.
8. **FALLEN**, fight goes on until he's beaten.
9. **END.** Staff falls, last words, the crown rolls, spins and stops. **Only then** one wave runs through the dungeon and everything stops moving. Quiet throne room, results. No last surprise.

**The Knight:** closed dark steel armor, no visible face, **no plants on him**, crown sitting crooked. Greatsword with two hooked, scythe-like tips, edge forward, hands really on the grip. Arrogant, slow and heavy with rare bursts of speed. Runes are restrained.
**The Wizard:** human, old, composed, never screaming. Vines around one arm, flowers on the other shoulder, embroidered robes, floating leaf cloak, huge twisted staff. His runes share the Knight's style but are far more elaborate.
**The spear:** wood and thorns only. Through the chest or the stomach is TBD (Sean's original brief says chest). The Knight stays pinned in view for the whole second fight.

Two film lines were made up by Claude and not in Sean's script: "Now. Where were we." and "No, wait—".
