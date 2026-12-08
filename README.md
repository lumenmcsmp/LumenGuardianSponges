# GuardianSponges

![GuardianSponges](docs/thumbnail.png)

Guardians (not elder guardians) have a configurable chance to drop a sponge on **any** death: player kill, fall, lava, `/kill`, whatever. Server-side only, so players don't need to install it.

## Config
`config/guardiansponges.json`, created on first start:

```json
{ "enabled": true, "oneIn": 1000, "amount": 1 }
```

- `oneIn`: 1 in N chance per guardian death (1 = always). Default 1000.
- `amount`: sponges dropped on success (1 to 64).
- `/guardiansponges reload` (op) re-reads the file without a restart.

Requires Fabric API, Minecraft 26.3, Java 25.

Report issues: https://github.com/LeivurGargiulo/GuardianSponges/issues
