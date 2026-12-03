# Draconic Evolution Fixes

Unofficial crash fixes and a respawnable Chaos Guardian for **Draconic Evolution 1.20.1** (Forge 47).
Not affiliated with the Draconic Evolution team. This mod contains no Draconic Evolution code or assets; it patches a few methods at runtime with Mixins. It is needed on both the client and the server.

See [CHANGELOG.md](CHANGELOG.md) for everything it changes.

## Features

- **Crash fixes:** Chaos Crystal shape crashes, doubled Chaos Crystal rendering, Brandon's Core "process is null" in singleplayer, Guardian Crystal client save, modular items without a module host.
- **Insta-kill damage** uses `MAX_VALUE / 100` (upstream 1.21 backport).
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

- Minecraft 1.20.1, Forge 47+
- Draconic Evolution 3.1.2.x, Brandon's Core 3.2.1.x

## Building

Java 17. The Draconic Evolution, Brandon's Core and CodeChickenLib jars are compile-only and not included in this repository: put these files (from CurseForge) into `libs/` first:

- `Draconic-Evolution-1.20.1-3.1.2.621-universal.jar`
- `BrandonsCore-1.20.1-3.2.1.302-universal.jar`
- `CodeChickenLib-1.20.1-4.4.0.528-universal.jar`

Then run `./gradlew build`. The jar is in `build/libs/`. Those jars are SRG-named, so every mixin uses `remap = false` and SRG method names.

## License

MIT, see [LICENSE](LICENSE).
