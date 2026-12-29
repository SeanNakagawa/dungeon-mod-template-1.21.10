---
name: investigate-bug
description: Find out why something in the dungeon mod is broken and make the smallest fix. Use for crashes, wrong behavior, things that don't show or don't hit, desync between players, failed tests, and "this feels wrong" reports. Not for tuning numbers (review-balance) or changing how something is meant to work (the design skills).
---
# Investigate a bug

Find the cause before changing anything.

## 1. Pin it down
- What happened, what should have happened, and how to make it happen again. Ask only for what you can't find out: floor, class, weapon, alone or together, and which version.
- Look in `docs/08_CURRENT_TASKS.md` under "Known rough edges", "Asked for, not in yet" and "Stand-ins". It may be known, or not built yet.
- Look up how it's meant to work in that one section of 01 to 06. If the documents don't say, that's a question for Sean, not a bug to fix.

## 2. Find the cause
- Use "Where things are" and "Known traps" in `docs/07_TECHNICAL_ARCHITECTURE.md` to pick the files. Open those by name and follow the path from the button press or tick to the wrong result.
- Check the history of those files if it used to work: `git log -p -- <file>`.
- For a failed test, read the log for `PROBLEM` and look at its screenshots.
- Say what proves the cause. If it's only likely, say so, and add a test or a log line to settle it.

Common places: server and client disagreeing, state left over from an earlier run or world, swapping weapons or dying in the middle of a move, ticks compared with seconds, a second player.

## 3. Decide
| It is | Do |
|---|---|
| A clear mistake | Fix it, step 4 |
| Working as designed, but unpleasant | Explain, and offer the design skill or `review-balance` |
| Not decided anywhere | Ask Sean, with concrete choices |
| A much bigger change than expected | Explain the cause and the options before starting |

## 4. Fix
- The smallest change that removes the cause, on `work`. No cleanup on the side.
- Look for the same mistake in similar weapons, enemies or screens, and mention what you find.
- Add or extend a test that fails without the fix. Commit with `[only ThatTest]` in the message.
- Never skip or weaken a test to get it green.

## Finish
Tell Sean the cause in one plain sentence, what changed, how to check it, and what wasn't confirmed. Propose an update to 08 if the bug was listed there or something stays open.
