# NeroQuests

> Part of the Neroland sci-fi Minecraft mod ecosystem, built on **Neroland Core**.

NeroQuests requires **Neroland Core 1.39.1 or newer** (below 2.0) on the same Minecraft version and loader.

| Minecraft | Fabric | Forge | NeoForge |
| --- | --- | --- | --- |
| 1.20, 1.20.1 | Yes | Yes | |
| 1.20.2, 1.20.3, 1.20.4 | Yes | Yes | Yes |
| 1.20.5 | Yes | | Yes |
| 1.20.6 | Yes | Yes | Yes |

The Minecraft 1.20 through 1.20.4 builds use Java 17. For optional economy integration on those builds, use NeroEconomy 0.8.0 or newer.

A native, datapack-driven quest engine for the Neroland ecosystem:

- **Quests and chapters as datapack JSON**, read by an in-game **quest book** with a chapter graph.
- **A built-in story line** — three chapters, 28 quests (Groundwork, Industrial Age with a market row,
  The Space Race) — that a pack can extend, rebalance or replace.
- **The Long Signal:** a four-chapter story across every Neroland mod that is installed, with a world-wide finale and
  the Signal Relay block. It needs none of the other mods. See [The Long Signal](wiki/The-Long-Signal.md).
- **Quest packs from other mods:** a mod ships its own quests as data files in its jar — no dependency
  either way — and they appear in the book only while that mod is installed. Eleven Neroland mods ship
  a chapter (see [Sibling chapters](wiki/Sibling-Chapters.md)); to ship your own, see
  [Shipping a quest pack](wiki/Shipping-a-Quest-Pack.md).
- **In-book quest editor:** players the server allows (Creative mode, an operator level or an
  allow-list; lockable) build their own chapters and quests in the quest book — graph, objectives,
  rewards within server caps, a three-step first quest. Built-in and mod-pack quests stay read-only.
  See [Quest editor](wiki/Quest-Editor.md) and [Editor permissions](wiki/Editor-Permissions.md).
- **Thirteen objective types:** `collect_item` (optionally a hand-in), `craft_item`, `kill_entity`,
  `reach_dimension`, `visit_structure`, `quest_complete`, `gate_open`, `custom_event`, `economy`,
  `manual`, `voices`, `supply_relay` and `use_relay`.
- **Nine reward types:** `item`, `xp`, `currency`, `loot_table`, `mod_hook`, `reputation`, `gate`, `voice` and `relay_stage`,
  each paid at most once per player, with undeliverable rewards kept until the player can take them.
- **Daily contracts** paid from the server economy's budget, and optional **NeroEconomy** payouts.
- `/neroquests` operator commands, per-player and world-wide progress, anonymous completion signals
  for other mods, and a NeroLink module (schema 2) for the companion app, including claiming kept
  rewards.

## Build targets

- **Fabric:** Minecraft 1.20 through 1.20.5
- **Forge:** Minecraft 1.20 through 1.20.4
- **NeoForge:** Minecraft 1.20.2 through 1.20.5 (1.20.3 on NeoForge 20.3.8-beta, 1.20.5 on 20.5.21-beta).
- **Fabric, Forge and NeoForge:** Minecraft 1.20.6, 1.21.1, 1.21.3, 1.21.4, 1.21.5, 1.21.7–1.21.8,
  1.21.9–1.21.10, 1.21.11, 26.1, 26.1.1, 26.1.2, 26.2, 26.3, 26.4 and 26.4.1 (26.1 and 26.1.1 on NeoForge's beta loaders)
- **Java:** 17 for Minecraft 1.20 through 1.20.4, 21 for the rest of 1.x and 25 for 26.x
- **Requires:** Neroland Core 1.39.1 or later (below 2.0.0)
- Mod id: `neroquests` · package `za.co.neroland.neroquests`

## Layout

The build is the repo root, with a flattened cross-loader structure driven by Stonecutter:

- `common/` — shared, loader-agnostic source spliced into every loader node
- `fabric/` — Fabric Loom
- `forge/` — ForgeGradle
- `neoforge/` — ModDevGradle
- `stonecutter.gradle.kts` — the real root build script (every build script is Kotlin DSL; the root `build.gradle.kts` is a comment-only file kept for Dependabot)

## Building

```sh
./gradlew :fabric:26.4.1:build        # one cell
./gradlew :neoforge:26.1.2:build :neoforge:26.2:build :neoforge:26.3:build \
          :forge:26.1.2:build :forge:26.2:build :forge:26.3:build \
          :fabric:26.1.2:build :fabric:26.2:build :fabric:26.3:build   # several
```

See [`AGENTS.md`](AGENTS.md) / [`CLAUDE.md`](CLAUDE.md) for agent and contributor context.

## Privacy

NeroQuests keeps quest progress minimal and erasable through Neroland Core's shared erasure hook.
It also ships anonymous, NeroQuests-only crash reporting via Sentry (EU servers) that is
**on by default** and **opt-out**: set `telemetryEnabled=false` in `config/neroquests.properties`
to switch it off. Reports never contain IPs, usernames, UUIDs, quest progress or world data. Full
disclosure: [`PRIVACY.md`](PRIVACY.md).

## Docs

- [`wiki/Home.md`](wiki/Home.md) — player- and contributor-facing documentation
- [`PRIVACY.md`](PRIVACY.md) — data protection (POPIA / GDPR), including crash telemetry

Ecosystem-wide design, feature and dependency docs live in the Neroland planning
repository, outside this mod.
