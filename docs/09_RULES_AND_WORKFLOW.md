# Rules and Workflow

## GitHub
- Allowed: pushing to `SeanNakagawa/dungeon-mod-template-1.21.10` on `work` and `dungeon-26.3`.
- **Never touch `master`.** Don't delete branches, don't force-push. No other repos.
- The repo is **public**: nothing private in it. Ask before adding other people's work or new libraries.
- Flow: commit to `work` with `[only …]` tests → green → full run → fast-forward `dungeon-26.3` → its green run updates the download → tell Sean.
- Update README when controls, commands or content change.

## Design rules
**Style**
- Player model stays vanilla and blocky. The game must still look like Minecraft.
- Human faces: simple Minecraft skin pixels, muted colors, nothing goofy. Monsters: detailed, mostly smooth textures.
- Weapons: hands really on the handle, edge facing forward, believable grip in first and third person.
- No accidental faces, no floating parts, no cartoon eyes.
- Restrained glow. Physical attacks look physical, magic looks magic.

**Catacombs creatures:** nature repurposes and never restores, no eyes on nature monsters, dead stays dead, one strong silhouette each. Full rules in 04. The Knight has no plants on him, the Wizard is human.

**Combat**
- Readable windup, exact hit, clear recovery. Every strong attack can be dodged.
- Distinct identities over more numbers. No two weapons, enemies or bosses that play the same.
- Bonuses add, conditional damage caps at 60%, no infinite loops, no copies of the same upgrade.
- Valuable items are never silently destroyed by default.
- Co-op: loot per player, effects synced, nobody blocks the others.
- Failing something optional never blocks the run.

**Menus:** dark, clean, clear rarity colors, Overwatch Stadium as inspiration (not a copy). Everything explains itself in short lines. All menus look like the same game.

**Writing in the game:** short and plain. Hints say what to do ("Jump", "Cut the red ones while you can").

## Rejected or replaced: don't bring back
- Magic crits.
- Rend in the Marksman tree (it's the throwing weapons' right click now).
- Changing class in the K menu (the Class Trainer does it).
- "Best for" and long one-handed text on weapon tooltips.
- Orbs below Epic.
- Vanilla enchanting (reforging took its place).
- The first even-floor bosses (warrior, tree, ghost) and an undead sorcerer as final boss. Similar fights live on as odd-floor stand-ins.
- Models that weren't picked. The Blockbench zip has them too, so being in it doesn't mean approved.
