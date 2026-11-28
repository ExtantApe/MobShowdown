# MobShowdown

Friendly critter battles for MobSquad on Paper: a challenge both players accept, a standoff, then posses of up to five take turns in a private arena room. Players never take damage.

Gotta coax em all... Pokemob!

**Status:** early, private, version 0.2.1, for Posse 0.11.0. 0.2.1 keeps LevelledMobs off match fighters; the suite passed 48 of 48 on Paper 26.1.2 with LevelledMobs 4.5.3.2 and MobSquad 0.13.1 (26.2 and 26.3 not rerun). The config key `require-mayor` is now `require-posse`, and the old key isn't read. The bot suite passed 46 of 46 on Paper 26.1.2 with MobSquad 0.9.0 and Posse 0.11.0 on 2026-11-25. Before that, 16 unit tests cover the rules, picks, design choice, match sides and config. A bot suite passes 46 of 46 checks on a throwaway Paper 26.1.2 server with MobSquad 0.9.0 and an earlier Posse build, 0.7.0 (0.1.2, 2026-11-23), and a separate bot run with kids' and adults' chat circles passed 22 of 22. It covers challenges and refusals, a full match through to a winner, getting home with the same items and game mode, quitting mid-match, and a crash with players in the arena. Bots can't click a dialog or crouch where the server sees it, so the console answers for them and a test-only tag stands in for crouching. Nobody has played a match in a real game client yet, so the dialog, the standoff and how a fight looks are untested, and so is Paper 26.2 and 26.3 with real players.

## What it does

- **Challenging:** crouch and right-click another player while one of your critters is out. They get a dialog: "Sam wants to throw down! Are you ready to tussle, cowboy?" with **Hold my bread!** and **Rain check.** Nothing starts without their yes, and you see their answer in a short pop-up. There are no commands for players, and nothing happens from chat or from standing close.
- **Who can be challenged:** only players Posse lets you talk to, both ways. Without Posse, challenges stay off unless `require-posse` is set to false. After a rain check, or a challenge left unanswered or closed, the same challenge waits a minute.
- **The arena:** a hidden world nobody can walk or teleport into. Each match gets its own room, 256 blocks from the next, from a design an admin saved with a structure block, or a plain fenced ring if there are none. A pair often gets the same design, and it changes every few days. The room is cleared after.
- **Getting there and back:** a short fade. Where you stood, which way you faced and your game mode are saved to disk first, so a disconnect or a crash still sends you home on your next join. If your spot became unsafe, you land on the nearest safe block.
- **Your things:** the arena is adventure mode with no drops, pickups, breaking, placing or item use, so you come back with exactly what you had. Your critters out in the world go home to your Bunkhouse before you leave.
- **The match:** pick up to 5 critters in the room's Bunkhouse menu, in the order they'll fight. If time runs out, your strongest are picked. Then the standoff: both first critters line up facing each other, the bell rings and a countdown runs while nobody moves. One critter each fights at a time; when one is tuckered out the next jumps in, and the first side to run out loses. The allay never fights, so it can't be picked.
- **Nothing is wagered or lost:** the critters in the ring are stand-ins MobShowdown spawns, and their health is the match's own. Every critter is at full health afterward, and nothing about a real critter changes. Players never take damage.
- **Even levels:** `even-level` puts every critter at one level for the match, so fresh critters fight on equal terms.
- **Music:** sounds from your own resource pack, played only to the two players: an intro when they arrive, a battle loop, and a win or lose sting. It never replaces a vanilla sound. With none set, it's silent apart from the bell.

## Install or build

Needs Paper 26.1 or newer, Java 25, and MobSquad 0.7.0 or newer. Posse is optional but recommended (see `require-posse`).

```
./gradlew build    # build/libs/MobShowdown-<version>.jar
```

Put the jar in `plugins/` next to MobSquad's and start the server. The arena world, `mobshowdown_arena`, is made on first start. To add a room design, build it anywhere, save it with a structure block named `mobshowdown:<name>` (up to 33 by 30 by 33 blocks), and keep open floor along its middle on the east-west line, one block above its bottom layer: critters stand 5 blocks either side of the center and players watch from 9.

## Commands

| Command | Who | What |
| --- | --- | --- |
| `/mobshowdown` | everyone | How to challenge someone |
| `/mobshowdown status` | `mobshowdown.admin` | Matches running, challenges waiting, saved designs |
| `/mobshowdown end <player>` | `mobshowdown.admin` | Ends that player's match and sends both home |
| `/mobshowdown reload` | `mobshowdown.admin` | Reads config.yml again (the arena world and `require-posse` change after a restart) |
| `/mobshowdown answer <player> yes\|no` | console only | Answers a challenge in a player's place, for automated tests |

`mobshowdown.challenge` (default true) lets a player challenge and be challenged.

## Tests

`./gradlew test` runs the unit tests: the challenge rules, picks, design choice, match sides and config.

`test/suite.mjs` runs the bot tests on one throwaway Paper server on 127.0.0.1, with bots joining through ViaVersion. It needs Node, `npm install` in `test/`, and:

```
MSD_TEST_WORK=/empty/folder MSD_TEST_JARS=/folder/with/jars MSD_TEST_PORT=<free port> MSD_TEST_JAVA=/path/to/java25 node test/suite.mjs
```

`MSD_TEST_JARS` holds `paper-26.1.2.jar`, `ViaVersion-5.12.2.jar` and `ViaBackwards-5.12.2.jar` (`MSD_TEST_PAPER` picks another Paper jar). It runs on 26.1.2 because Paper 26.3 kicks the 1.21.11 bots when they move, and a bot that can't move can't open a menu. The server starts with `-Dmobshowdown.test.sneak-tag=true`, which makes the scoreboard tag `mobshowdown-test-sneak` count as crouching. Without that flag the tag does nothing. MobSquad and Posse come from their own builds next to this repo. `MSD_TEST_EXTRA` adds more plugin jars, comma-separated: on 2026-11-16 the suite passed 42/42 on 26.1.2 with Multiverse-Core 5.8.2 and Multiverse-Inventories 5.3.6 added, so a match returns inventories unchanged when Multiverse-Inventories swaps them between worlds.

## Not affiliated

MobShowdown isn't affiliated with or endorsed by the makers of any creature-collecting game.

## License

Not decided yet. Private repos carry no license.
