# Changelog

## 1.3.0
- Commands: everything the mod offers now hangs from the single `/lumen` root (see the table in LumenMC `docs/COMANDOS.md`). The old `/lumen*` roots are gone, with no aliases.

## 1.2.0
- Every command now starts with `/lumen` (see the README); the old short names and aliases were removed.

## 1.1.2
- Command messages in Spanish for es_* clients (resolved on the server) and es_ar mod description.

## 1.1.1
- Fixed: players without op could run `/guardiansponges reload` (the alias did not require permission).
- Fixed: sponges dropped even with the `mob_drops` game rule off.
- Fixed: `reload` reported success when the config file could not be read.

## 1.1.0
- Renamed from GuardianSponges to LumenGuardianSponges; the old config is copied once.

## 1.0.0
- First release.
