# Test audit

## 2026-11-16 (0.1.0, first audit)

What the plugin promises, from the README, the decisions and the brief, and what proves each one.

**Covered**
- Challenges need a critter out, aren't sent to yourself, follow Mayor both ways, and fail closed without Mayor: `RulesTest` (every refusal, the same answer whatever the reason) and the bot suite (no critter out, a Mayor circle-only world).
- Nothing starts without the target's yes; a rain check ends it and starts the cooldown; one challenge at a time: bot suite.
- Nothing is said in chat: bot suite.
- Both reach the arena with their own critters sent home first, in adventure mode: bot suite.
- Picks fill in when time runs out with the strongest fighters; the allay never fights: `RulesTest.theStrongestFightersArePickedWhenTimeRunsOut`, bot suite.
- Standoff, countdown, a fight with real hits, a winner, the next critter jumping in at full health: `SideTest`, bot suite (the winner line in the log, no stand-in vanished).
- Back on the same block, with exactly the items and game mode they left with, no damage taken, the room cleared, no origin left: bot suite.
- Nobody teleports into the arena: bot suite.
- Quitting mid-match forfeits and the other goes home; the one who quit goes home on joining: bot suite.
- A crash mid-match: both go home on joining, game mode back, nobody hurt on the way: bot suite.
- Config: safe defaults (require-mayor true), out-of-range values fall back and are reported, vanilla sounds refused, even-level: `SettingsTest`.
- Design choice is the same whoever challenges and rotates every three days: `RulesTest`.

**Gaps added in this pass**
- The crash case that stranded a player in the empty room, now fixed and checked ("nobody died on the way back").
- "With a winner": the match must end through hits, not through the vanished stand-in safety net.

**Gaps skipped, with why**
- The dialog's look and buttons, the bell, titles, music and particles: needs a real client (batched for a play test).
- Saved arena designs from structure files: no design in the test world yet; the plain ring is covered. Worth a bot test once a design exists.
- Multiverse-Inventories and other world plugins: not on the test server. The arena keeps inventories untouched and the bot suite checks items, so the risk is a world plugin acting on the teleport. Check on a clone of the real server before going live.
- Paper 26.2 and 26.3: the bots can't open menus on 26.3 (ViaVersion kicks moving 1.21.11 bots), so the suite runs on 26.1.2.
- `/mobshowdown end` and `/mobshowdown reload` beyond the reload the suite uses: small admin paths; covered by reading.
