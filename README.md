# Draconic Evolution Fixes

Unofficial crash fixes and a respawnable Chaos Guardian for **Draconic Evolution 1.21.1** (NeoForge 21.1). This branch is the 1.21.1 build; the 1.20.1 Forge build is on `main`.
Not affiliated with the Draconic Evolution team. This mod contains no Draconic Evolution code or assets; it patches a few methods at runtime with Mixins. It is needed on both the client and the server.

See [CHANGELOG.md](CHANGELOG.md) for everything it changes.

## Features

- **Crash fixes:** doubled Chaos Crystal rendering / unbreakable crystal parts (client sync), Brandon's Core "process is null" in singleplayer, Guardian Crystal client save.
  (Draconic Evolution 1.21.1 already fixes the Chaos Crystal shape crash, the insta-kill damage and modular items without a module host, so the 1.20.1 build's patches for those are not needed here.)
- **Less lag from mob farms:** the dead dragon list is only checked for Ender Dragons and no longer grows forever; dragon dust drops as stacks.
- **Chaos Altar:** appears when the Chaos Guardian dies. Break the Chaos Crystal for its shards, then pay the altar (default 4 End Crystals) to respawn the crystal and the Guardian. Not craftable; it disappears after use.
- **Configurable Guardian drops:** `"item;count;chance"` entries.

## Config

`config/draconicfixes-common.toml`

```toml
[chaosAltar]
enabled = true
costItem = "minecraft:end_crystal"
costCount = 4

[guardianDrops]
# "item;count;chance" — count: 3 or 2-5, chance: 0.0-1.0 (optional, default 1.0)
drops = ["draconicevolution:dragon_heart;1;1.0"]
```

## Requirements

- Minecraft 1.21.1, NeoForge 21.1+
- Draconic Evolution 3.1.4+, Brandon's Core 3.2.1+

## Building

Java 21. Draconic Evolution, Brandon's Core and CodeChickenLib are compile-only dependencies, downloaded from CurseForge through [CurseMaven](https://www.cursemaven.com/).

Run `./gradlew build`. The jar is in `build/libs/`. NeoForge 1.21.1 runs on Mojang names, so the mixins use plain method names with `remap = false`.

## License

MIT, see [LICENSE](LICENSE).
