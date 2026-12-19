# Changelog

## 4.5.0

**Released:** 2026-12-19  
**Minecraft:** 1.21 – 26.4.x · **Java:** 21+ · **API version:** 1.21 · **One universal jar**

Support for Minecraft 26.3 and 26.4 (incl. 26.4.1), legacy colour codes in formats, a fix for older 1.21
servers, and up-to-date build tooling.

### Added

- **Minecraft 26.3 and 26.4.x support.** Tested on Paper 26.3, Paper 26.4.1 and Folia 26.3.
- `modernApiCompile` build check: compiles LPC against the newest Paper API (26.4.1, Java 25) on every
  build, so an API that a new Minecraft version removes breaks CI instead of a server.
- `legacyCompatTest` build check: runs all tests against Adventure 4.17 (bundled by Paper 1.21 – 1.21.3).
- **Legacy colour codes** (`&a`, `§b`) in formats, prefixes, suffixes and message styles are now converted
  instead of breaking MiniMessage parsing, e.g. when PlaceholderAPI returns legacy text (#54, fixes #53,
  thanks @jruk8).

### Fixed

- **LPC failed to start on Paper 1.21 – 1.21.3** (`NoSuchMethodError: StandardTags.shadowColor()`).
  The `<shadow>` and `<pride>` chat tags need Adventure 4.18+; on older servers they are now skipped
  instead of stopping the plugin.
- `/lpc version` showed a garbled Minecraft range (`1.21.xâ26.4.x`); the build info is now read as UTF-8.

### Changed

- Dependencies: Adventure 4.26.1 (shaded for Spigot), Gson 2.15.0, PlaceholderAPI 2.12.3, JUnit 6.1.3.
- Build: Gradle 9.9.3, Shadow 9.6.1, foojay toolchain resolver 1.0.0; CI uses Java 25 + 21,
  `actions/checkout` v7 and `softprops/action-gh-release` v3.

### Compatibility

- Verified on Paper 1.21.1, 1.21.4, 1.21.8, 1.21.11, 26.3, 26.4.1 and Folia 26.3 with LuckPerms 5.5.95
  and PlaceholderAPI 2.12.3: plugin start, `/lpc version`, `/lpc reload`, formatted chat with LuckPerms
  prefix, mentions, emoji, clickable links, `[item]` hover, join/quit messages, and no click event
  from player input.
- Spigot was not re-tested for this release (no code change on the Spigot path).

## 4.1.0

**Released:** 2026-06-16  
**Minecraft:** 26.1.2 · **Java:** 25 · **API version:** 26.1.2

Native Folia support with region-aware scheduling while retaining full Paper/Spigot compatibility.

### Added

- `folia-supported: true` in `plugin.yml`.
- Cross-platform scheduler abstraction in `de.ayont.lpc.scheduler`:
  - `Scheduler` interface with `run`, `runAsync`, `runDelayed` and `runOnEntity`.
  - `PaperSchedulerImpl` using `GlobalRegionScheduler`, `AsyncScheduler` and `EntityScheduler`.
  - `BukkitSchedulerImpl` fallback for plain Spigot/Bukkit.
  - Runtime platform detection via `Schedulers.create(...)`.
- Folia detection in `LPC` with dedicated log output.
- `onDisable` cancels all scheduled tasks cleanly.

### Changed

- `UpdateChecker` now schedules its network request via `plugin.getScheduler().runAsync(...)`.
- `MentionService.pingAll` now schedules per-target pings via `plugin.getScheduler().runOnEntity(...)`.

### Compatibility

- Verified on Folia 26.1.2 build 8.
- Paper/Spigot fallback remains intact.

## 4.0.0

**Released:** 2026-06-15  
**Minecraft:** 26.1.2 · **Java:** 25 · **API version:** 26.1.2

Major rewrite release with a new MiniMessage chat formatter, an integrated moderation toolkit, and a much more flexible configuration.

### Added

- **New MiniMessage chat formatter** with a clear separation between trusted format strings and player messages.
- **Group & track formats** per LuckPerms group or track (`group-formats`, `track-formats`).
- **`[item]` placeholder** – shows the held item in chat (hover tooltip on Paper).
- **Placeholder support:** `{prefix}`, `{suffix}`, `{prefixes}`, `{suffixes}`, `{world}`, `{displayname}`, `{username-color}`, `{message-color}`, and `{gradient-name}`.
- **Optional PlaceholderAPI integration** for formats.
- **@Mentions** with highlighting, sound + action-bar ping on Paper (Spigot gets highlighting only).
- **Emoji replacement** via configurable shortcuts like `:heart:` → ❤.
- **Clickable links** in chat (`openUrl`, clickable on Paper, colored/underlined on Spigot).
- **Per-rank message styles** – groups/tracks can get their own message coloring without needing MiniMessage permissions.
- **Gradient names** via LuckPerms meta or per group (`{gradient-name}`).
- **Join / quit / first-join / death messages** in MiniMessage format, individually toggleable.
- **Integrated moderation toolkit** (all toggleable):
  - Anti-spam cooldown
  - Repeat-message filter
  - Caps filter (BLOCK or LOWERCASE)
  - Profanity filter (BLOCK or MASK)
  - Anti-advertising / anti-IP (BLOCK or REDACT)
- **Mute system** with `/lpc mute <player> [duration]` and `/lpc unmute <player>`, plus support for external mute permission nodes.
- **Modrinth update checker** with in-game notification for players with `lpc.update`.
- **Paper, Folia & Spigot compatibility** with automatic fallback to legacy rendering and region-aware scheduling on Folia.
- **Unit tests** for emoji replacement, legacy colors, mentions, player messages, URL linkification, moderation text checks, and version comparison.

### Changed

- Complete rewrite of chat rendering: player messages are inserted as pre-built components and are never re-parsed.
- Interactive tags (`click`, `hover`, `insertion`, …) in player messages are always stripped.
- Default config bumped to `config-version: 3`.

### Security

- Player messages cannot inject MiniMessage tags or PlaceholderAPI placeholders.
- Prefix/suffix values and format strings are parsed in a trusted context.
- Gradient specifications are validated against an allowed character set.

### Permissions

- `lpc.reload`, `lpc.chatcolor`, `lpc.itemplaceholder`, `lpc.update`
- `lpc.emoji`, `lpc.chatlinks`, `lpc.mention.exempt`
- `lpc.mute`, `lpc.muted`
- `lpc.bypass.spam`, `lpc.bypass.repeat`, `lpc.bypass.caps`, `lpc.bypass.profanity`, `lpc.bypass.advert`

### Known Limitations

- Legacy color codes (`&a`, `§b`) in prefixes/suffixes are not supported – use MiniMessage.
