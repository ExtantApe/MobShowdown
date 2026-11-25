# Changelog

## 0.2.0

Works with Posse 0.11.0 (formerly Mayor); the Mayor name is no longer recognized (D196, D292).

- **The config key `require-mayor` is now `require-posse`.** It still defaults to true. The old key is not read, so a config that still has `require-mayor: false` gets the default, true, and challenges stay off without Posse. Rename the key before the first start if you meant it to be false.
- The plugin looks for the plugin `Posse` and its `com.extantape.posse.api.ReachService`. An old Mayor jar is ignored. Without Posse (and `require-posse` true), challenges are refused, with the same answer as any other refusal.
- The soft dependency in `paper-plugin.yml` is `Posse`. The log lines, README and decisions say Posse.
- Tested: unit tests (including that the old key is ignored); the bot suite with the real Posse 0.11.0 jar and MobSquad 0.9.0 on throwaway Paper 26.1.2 (46/46). On 26.2 it also passed 46/46. Not tested: a bot run with no Posse jar at all (the unit tests cover the refusal), a real game client, a live server.

## 0.1.2 and earlier

See `docs/decisions.md` and the git history.
