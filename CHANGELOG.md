# Changelog

## 1.3.1 (NeoForge 1.21.1)
- Performance: Draconic Evolution searched its list of dead Ender Dragons for every mob that dropped loot (mob farms included). Only Ender Dragons are checked now.
- That list never got cleared and slowed down with every dragon killed. It is now a hash set that remembers the last 8192 dragons.
- Draconium Dust from the Ender Dragon and the Chaos Guardian drops as full stacks instead of one item entity per dust. The amount is unchanged.

## 1.3.0 (NeoForge 1.21.1)
- First build for Minecraft 1.21.1 / NeoForge, with everything from the 1.20.1 build up to 1.3.0:
  the Chaos Altar, configurable Chaos Guardian drops, the Chaos Crystal client sync, the Brandon's Core
  "process is null" fix and the Guardian Crystal client save fix.
- Needs Draconic Evolution 3.1.4+ and Brandon's Core 3.2.1+ for 1.21.1.
- Not included because Draconic Evolution 1.21.1 already fixes them itself: the Chaos Crystal shape crash,
  the MAX_VALUE/100 insta-kill damage and modular items without a module host.

## 1.3.0
- The config is now one file for the whole instance or server: `config/draconicfixes-common.toml`. The old per-world `serverconfig/draconicfixes-server.toml` is no longer read.
- Configurable Chaos Guardian drops: `[guardianDrops] drops = ["item;count;chance", ...]`, count is a number or a range (`2-5`), chance 0.0–1.0 per entry. The default is the Dragon Heart, same as Draconic Evolution.
- Brandon's Core is now a declared dependency; Draconic Evolution is limited to 3.1.2.x (the fixes target that code).
- Mod logo.

## 1.2.0
- Chaos Altar is no longer craftable; it only appears when the Chaos Guardian dies (creative tab for admins).
- The altar refuses while the Chaos Crystal still stands ("Break the Chaos Crystal first to get its Chaos Shards").
- The altar disappears after a successful payment; a new one appears when that Guardian dies.
- Fixed Brandon's Core "process is null" client crash in singleplayer: server-thread `DelayedTask.run` calls now go to the server process handler, and client process lists are only changed on the render thread.

## 1.1.0
- Chaos Altar: appears above the arena when the Chaos Guardian dies; pay the configured cost (default 4 End Crystals, main or off-hand) to bring back the Chaos Crystal and the Guardian.
- Chaos Crystal data is synced to clients again (DE's tick never called it): fixes the extra crystals drawn above and below a re-placed crystal.
- The modular item fix now actually applies (it moved from an interface mixin to a redirect).

## 1.0.0
- Chaos Crystal: null-safe shape for parts without a parent (client crash when breaking/looking at it, server crash in mob pathfinding). Backport of upstream 1.21.
- Insta-kill damage MAX_VALUE/5 → MAX_VALUE/100 (Mob Grinder, Chaos Guardian beam, modular armor /kill). Backport of upstream 1.21.
- Guardian Crystal: no crash when saved client-side.
- Modular items without a module host no longer crash the player tick.
