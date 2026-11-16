# Decisions

Dated decisions for this repo, newest last.

- 2026-11-15: created from the ops starter kit, area `minecraft-plugins`.
- **Name and standoff (owner, 2026-11-14, ops D200):** the arena add-on is MobShowdown, and every match opens with the standoff: both squads line up facing each other, the bell rings, and a short countdown runs while nobody moves.
- **The arena (owner, 2026-11-14, ops brief "Arenas"):** challenges by crouch-right-click with a critter out, a native dialog with the owner's words ("Sam wants to throw down! Are you ready to tussle, cowboy?", "Hold my bread!", "Rain check."), only players Mayor lets you talk to, a hidden arena world with rooms from admin structure designs picked by a hash of the pair and the day, return to the exact block and facing, adventure mode with no drops or pickups, up to 5 critters, one at a time, full heal after, an even-level setting, players never hurt, nothing wagered.
- **Built on MobSquad's API (2026-11-15):** MobSquad 0.7.0 exposes a read-only API, and the critters in the ring are MobShowdown's own stand-ins with match-only health. So MobSquad's safety rules (critters fight hostile mobs only, never players) stay exactly as they are, and MobSquad is kept off in the arena world.
- **Fail closed without Mayor (2026-11-15):** kids play on the server, so `require-mayor` defaults to true and challenges stay off without Mayor. A refusal never says why, so it doesn't reveal another player's chat settings.
- **Bots answer through the console (2026-11-15):** bots can't click a dialog, so `/mobshowdown answer` lets the console answer for a player. It's refused from any player.
- **Going public waits for the owner's OK** (ops brief), like MobSquad. Private until then, with no license.
- **Arena is Easy, with spawning off (2026-11-16):** Peaceful removes hostile mobs, so skeleton and creeper stand-ins vanished and a fight could never end (found by the bot suite). The arena runs on Easy with mob and monster spawning off. Players are no less safe: Guard cancels all player damage in the arena, and stand-ins never target anyone.
- **Nobody stays in the arena outside a match (2026-11-16):** a player who quit mid-match, rejoined, went home, and then lost that move to a crash came back in the empty room with no origin, then fell and died (found by the bot suite). Anyone in the arena without a match now goes home within half a second, or to their spawn point in the server's default game mode, and no fall distance carries out of the arena.
- **A stand-in that vanishes comes back, three times at most (2026-11-16):** after that the match is called off with no winner and both go home, so no match can hang.
- **Test-only crouch tag (2026-11-16):** bots can't crouch where Paper sees it, so a server started with `-Dmobshowdown.test.sneak-tag=true` counts the tag `mobshowdown-test-sneak` as crouching, the same approach MobSquad's tests use. Without the flag the tag means nothing.
