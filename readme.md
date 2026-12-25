<div align="center">

[![LPC: a plain chat line before, colored ranks, mentions and item tooltips after](https://cdn.modrinth.com/data/LOlAU5yB/images/763875bdde4a34bf9e56c97a5aade0c203367f61.png)](https://modrinth.com/plugin/lpc-chat)

# LPC - LuckPerms Chat Formatter

**A flexible chat formatting plugin with MiniMessage support for LuckPerms**

[![Release](https://img.shields.io/github/v/release/Ayont/LPC-with-minimessage?color=b754f4)](https://github.com/Ayont/LPC-with-minimessage/releases)
[![Downloads](https://img.shields.io/modrinth/dt/lpc-chat?logo=modrinth&color=b754f4)](https://modrinth.com/plugin/lpc-chat)
[![Build](https://img.shields.io/github/actions/workflow/status/Ayont/LPC-with-minimessage/publish.yml)](https://github.com/Ayont/LPC-with-minimessage/actions/workflows/publish.yml)
[![Discord](https://img.shields.io/discord/1322873747535040512?logo=discord&logoColor=white&label=discord&color=5865f2)](https://discord.gg/ZPyb9g6Gs4)
[![License](https://img.shields.io/badge/license-MIT-b754f4)](LICENSE)

[Modrinth](https://modrinth.com/plugin/lpc-chat) | [Releases](https://github.com/Ayont/LPC-with-minimessage/releases) | [Changelog](CHANGELOG.md) | [Discord](https://discord.gg/ZPyb9g6Gs4)

</div>

LPC puts the prefixes, suffixes and colors from [LuckPerms](https://luckperms.net/) into your chat and formats everything with [MiniMessage](https://docs.advntr.dev/minimessage/format.html). Groups and tracks can have their own format, and [PlaceholderAPI](https://www.spigotmc.org/resources/placeholderapi.6245/) works in all of them.

## Compatibility

One jar runs on everything, you don't have to pick a build for your server version.

| Needs | Version |
|---|---|
| Minecraft | 1.21 to 26.4.x, including 1.21.11, 26.3 and 26.4.1 |
| Server | Paper, Folia or Spigot |
| Java | 21 or newer, runs on 21 and 25 |
| LuckPerms | Required |
| PlaceholderAPI | Optional |

Version 4.5.0 was tested on real servers: Paper 1.21.1, 1.21.4, 1.21.8, 1.21.11, 26.3 and 26.4.1, and Folia 26.3.

<details>
<summary>What was tested, and how one jar covers all versions</summary>

The server test covered plugin start, `/lpc version`, `/lpc reload`, formatted chat, mentions, emoji, links, `[item]`, join and quit messages and the click-injection guard.

The jar is compiled once against the lowest platform: Paper 1.21, Adventure 4, Java 21 and `api-version: 1.21`. Java 21 bytecode runs on Java 25, Paper 26.x accepts `api-version: 1.21`, and the Adventure APIs LPC uses stay binary compatible from Adventure 4 to 5. Three CI checks prove this on every build:

- `crossCompatTest` runs the tests against Adventure 5, which Paper 26.x bundles
- `legacyCompatTest` runs them against Adventure 4.17, which Paper 1.21 to 1.21.3 bundle
- `modernApiCompile` compiles the sources against the newest Paper API (26.4.x)

</details>

## Installation

1. Stop your server and put `LPC-<version>.jar` into `plugins/`, next to LuckPerms.
2. Start the server to create `config.yml`.
3. Edit the config and run `/lpc reload`.

## Features

| | On by default | Off by default |
|---|---|---|
| Formatting | MiniMessage, formats per group and track, `[item]` with a tooltip on Paper | Message styles per rank, gradient names with `{gradient-name}` |
| Social | Mentions with a sound and action bar text (Paper), emoji shortcuts such as `:heart:`, clickable links on Paper and colored ones on Spigot | |
| Moderation | | Spam cooldown, repeated messages, caps, profanity mask, advertising filter, mutes |
| Server messages | | Join, first join, quit and death messages |

Worlds listed in `disabled-worlds` keep their normal chat. The plugin also checks Modrinth for updates when it starts, all commands have tab completion, and punishment plugins can mute players through a LuckPerms permission. On Folia it uses region-aware scheduling, on Spigot it falls back to legacy text.

> [!NOTE]
> Players can use MiniMessage in chat with `lpc.chatcolor`, but only cosmetic tags: colors, decorations and optionally `<gradient>` and `<rainbow>`. They can never inject `click`, `hover` or `insertion`, so no hidden commands or fake tooltips. Messages go through a restricted MiniMessage parser, and a second step removes every interactive event from player text and item names.

## Configuration

```yaml
# Main chat format (MiniMessage)
chat-format: "{prefix}{name}<dark_gray> »<reset> {message}"

# Formats per group (optional)
group-formats:
#  default: "<gray>[User]</gray> {name}<dark_gray> »<reset> {message}"
#  admin: "<red>[Admin]</red> {name}<dark_gray> »<reset> {message}"

# Formats per track (optional), groups take priority over tracks
track-formats:
#  staff_track: "<gold>[Staff]</gold> {name}<dark_gray> »<reset> {message}"

# Enable the [item] placeholder
use-item-placeholder: true

# Allow <gradient> and <rainbow> for players with lpc.chatcolor
allow-gradient-tags: true

# Worlds where LPC does not format chat
disabled-worlds: []

# Check Modrinth for updates on startup
update-checker: true

# Reload message
reload-message: "<green>Reloaded LPC configuration!"
```

Mentions, emoji, links, join messages and moderation have their own sections in the same file.

| Placeholder | Shows |
|---|---|
| `{message}` | The message, inserted safely and never parsed again |
| `{name}` | Name of the player |
| `{displayname}` | Display name or nickname |
| `{world}` | World the player is in |
| `{prefix}`, `{suffix}` | Prefix and suffix with the highest priority |
| `{prefixes}`, `{suffixes}` | All of them, highest priority first |
| `{username-color}`, `{message-color}` | Colors from the LuckPerms meta |

Use MiniMessage for prefixes and colors where you can. Legacy codes such as `&a` and `§b` work too.

## Commands and permissions

| Command | Permission | What it does |
|---|---|---|
| `/lpc reload` | `lpc.reload` | Reload the configuration |
| `/lpc version` | none | Show the installed version |
| `/lpc help` | none | List the commands |
| `/lpc mute <player> [duration]` | `lpc.mute` | Mute a player, for example for `10m` or `2h`, without a duration for good |
| `/lpc unmute <player>` | `lpc.mute` | Unmute a player |

| Permission | Default | What it allows |
|---|---|---|
| `lpc.chatcolor` | nobody | Colors and cosmetic MiniMessage tags in chat |
| `lpc.itemplaceholder` | op | `[item]` in chat, give it to the default group to turn it on for everyone |
| `lpc.emoji` | everyone | Emoji shortcuts, only checked with `emoji.require-permission` |
| `lpc.chatlinks` | everyone | Clickable links |
| `lpc.mention.exempt` | nobody | No mention pings for this player |
| `lpc.update` | op | Update message on join |
| `lpc.reload` | op | `/lpc reload` |
| `lpc.mute` | op | `/lpc mute` and `/lpc unmute` |
| `lpc.muted` | nobody | Marks a player as muted, usually set by a punishment plugin |
| `lpc.bypass.spam`, `.repeat`, `.caps`, `.profanity`, `.advert` | op | Skips that moderation filter |

## Building

```bash
./gradlew shadowJar
```

You need JDK 25. The jar is `build/libs/LPC-<version>.jar`.

## Notes

- LPC is made by [Veylor-Development](https://veylor.net), the team behind Veylor.NET, which releases free plugins on Modrinth.
- LPC is not affiliated with LuckPerms, please don't ask its author for support.
- The older legacy version is [wikmor/LPC](https://github.com/wikmor/LPC).

<div align="center">
<sub><a href="LICENSE">MIT</a> | Developed by <a href="https://veylor.net">Veylor-Development</a></sub>
</div>
