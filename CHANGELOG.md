# Changelog

## Unreleased

- **LevelledMobs leaves fighters alone.** LevelledMobs 4 levels every mob by default, so a stand-in in the ring got LevelledMobs' extra health, damage and speed and a second, different level in its nametag beside the match's own `Lv` label. Each fighter is now marked with LevelledMobs' own opt-out key, `levelledmobs:nolevel`, before it enters the world. Nothing changes without LevelledMobs, and no LevelledMobs setting is needed. Fighters are never saved with the world, so there are no old levelled ones to fix.
- Tested: unit tests (`./gradlew clean build`, including the key's exact name). The bot suite gains a check when `MSD_TEST_LM` names a LevelledMobs jar: during a real match, a fighter carries the key and has no LevelledMobs level. Not tested on a server: that check was written but not run (test servers had to give way to other work); MobSquad's identical change passed its LevelledMobs bot section on 26.1.2 and 26.2. Not tested: a real game client.

## 0.2.0

Works with Posse 0.11.0 (formerly Mayor); the Mayor name is no longer recognized (D196, D292).

- **The config key `require-mayor` is now `require-posse`.** It still defaults to true. The old key is not read, so a config that still has `require-mayor: false` gets the default, true, and challenges stay off without Posse. Rename the key before the first start if you meant it to be false.
- The plugin looks for the plugin `Posse` and its `com.extantape.posse.api.ReachService`. An old Mayor jar is ignored. Without Posse (and `require-posse` true), challenges are refused, with the same answer as any other refusal.
- The soft dependency in `paper-plugin.yml` is `Posse`. The log lines, README and decisions say Posse.
- Tested: unit tests (including that the old key is ignored); the bot suite with the real Posse 0.11.0 jar and MobSquad 0.9.0 on throwaway Paper 26.1.2 (46/46). On 26.2 it also passed 46/46. Not tested: a bot run with no Posse jar at all (the unit tests cover the refusal), a real game client, a live server.

## 0.1.2 and earlier

See `docs/decisions.md` and the git history.
