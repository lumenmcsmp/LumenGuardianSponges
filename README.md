# LumenGuardianSponges

![LumenGuardianSponges](docs/thumbnail.png)

Guardians (not elder guardians) have a configurable chance to drop a sponge on **any** death: player kill, fall, lava, `/kill`, whatever. Like any other mob loot, nothing drops while the `mob_drops` game rule is off. Server-side only, so players don't need to install it.

Renamed from GuardianSponges (1.1.0). The mod registers no blocks, items or entities, so nothing in existing worlds is affected.

## Config
`config/lumenguardiansponges.json`, created on first start (an existing `config/guardiansponges.json` is copied over once, the old file is kept):

```json
{ "enabled": true, "oneIn": 1000, "amount": 1 }
```

- `oneIn`: 1 in N chance per guardian death (1 = always). Default 1000.
- `amount`: sponges dropped on success (1 to 64).
- `/lumenguardiansponges reload` (op) re-reads the file without a restart. `/guardiansponges` still works as an alias.

Requires Fabric API, Minecraft 26.3, Java 25.

## Tests
`./gradlew test` (config) and `./gradlew runServerTest` (headless dedicated server on port 25855).

Report issues: https://github.com/lumenmcsmp/LumenGuardianSponges/issues
