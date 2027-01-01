# Project context for AI coding agents — neroquests

> Modrinth is temporarily being removed from the upload and is no longer being referenced. Avoid making references to modrinth.

> This and `AGENTS.md` are kept identical; update both together.

## The mod

- **NeroQuests** — part of the Neroland sci-fi Minecraft mod ecosystem, built on **Neroland Core**.
  A **native, datapack-driven quest engine**: quest/chapter definitions loaded from datapacks, an
  objective + trigger engine, rewards (items, XP, loot tables, Core gates, currency, reputation, mod hooks), per-player and
  server-scope progress storage, server→client sync, the in-game quest book GUI, the `/neroquests`
  operator commands, and a NeroLink link module exposing quest data to companion clients. It ships a
  **built-in story line (three chapters, 28 quests), the cross-mod campaign The Long Signal (four chapters, 62 quests)
  and eight daily contracts** as datapack JSON under
  `common/src/main/resources/data/neroquests/neroquests/`; packs extend or replace them. Add shared
  content under `common/` and wire it through each loader entry point, and document every feature
  with its own page under `wiki/`.
- Mod id: **`neroquests`** (matches the registry namespace + every loader manifest). Package root:
  `za.co.neroland.neroquests`. Author: **Neroland**.
- Version: **0.15.0**. 0.15.0 adds `progression/QuestDeeds`: reports to Core's deeds each time (quests finished by playing,
  never granted or custom ones, and daily contracts; an id is never renamed), and NeroTrophies' season challenges over them
  in `data/neroquests/neroland_seasons/` (`SeasonDataTest`). 0.14.0 finishes the block textures in the Neroland block style. 0.13.0 adds The Long Signal and its blocks (see "The Long Signal"). 0.12.0 adds `demo/NeroQuestsDemoModule`, the exhibit for Core's Nero Mods Demo world (`>=26.3`
  only). Its wall chart is read from the loaded Groundwork chapter, and it never
  completes a quest, pays a reward or writes progress. If the first three Groundwork quests change, change its benches
  and signs too; check it with `:fabric:26.4.1:captureDemo`.
- Requires **Neroland Core 1.42.0+** (`nerolandcore_version` in `gradle.properties`, resolved from
  `mavenLocal()`); manifests floor at that version and cap below 2.0.0. NeroEconomy is an optional
  `compileOnly` dependency.
- Targets **MC 1.20 through 26.4.1** (`mc_versions` in `gradle.properties`) on **NeoForge, MinecraftForge/Forge, and Fabric**:
  60 cells (no NeoForge on 1.20/1.20.1, no Forge on 1.20.5, which Forge has not released; matrix in `.github/workflows/publish.yml`). The 26.x
  cells are the primary targets.
  **Java 25.** Mappings = official Mojang names (26.x ships de-obfuscated; no Parchment).

## The Long Signal

- **Works with Core alone.** Every quest of the campaign that names a sibling carries `requires_mods`, and the chain never waits
  for it: `QuestDefinitions.fitted` drops such quests on an installation without the mod and hands their prerequisites on.
  `quest/LongSignalTest` plays the whole story with no mods, each mod alone, all but one and all. A new Neroland mod gets a
  quest with a voice in `story_2_hands` or `story_3_dark`, on a gate no server setting can shut, and an entry in that test.
- **Campaign fields** live in `quest/QuestStory` (`requires_mods`, `prerequisites_needed`, `transmission`,
  `description_variants`), settled on the server before anything is synced. Custom quests do not have them.
- **`signal/`**: `SignalState` (the `SavedData` `neroquests:signal`, through Core's `SavedDataRecovery`: voices and stage, world
  data only), `Voices` (pure), `RelayUse` (what using a relay does) and `SignalShow` (the finale). Never store, log or show who
  brought supplies or a voice. Stages only go up, and the finale runs once in a world.
- **Blocks:** `block/SignalRelayBlock` (`stage` 0..3 follows `SignalState`; a relay marked as an exhibit is for show) and
  `block/AnsweringLightBlock`. Models, textures, recipes, drops and tags come from `tools/gen_signal_assets.py` (`--check`): edit
  the Python, never its output. The relay's moving parts are drawn by `client/render`.
- **Recordings** go to the client in `network/RecordingPayload` (translation keys only) and show through Core's notification
  stack.

## Quest sources

- Every quest and chapter has a `QuestSource` resolved from its namespace (`Quest.source()`):
  **SPINE** = `neroquests:` (the built-in story line), **PACK** = any other datapack namespace (a sibling
  mod's own pack or a server datapack), **CUSTOM** = `custom:` (made in game, stored in
  `custom/CustomQuestState`, never read from datapacks — a datapack file in `custom` is dropped).
- SPINE and PACK definitions are **read-only at runtime**. Every mutation path asks
  `QuestSources.requireMutable(id)` and refuses spine/pack ids with a lock message; custom content is
  merged into `QuestDefinitions` only as `custom:` ids and never replaces another definition.
- Spine and pack quests may never depend on a custom quest (`CustomRules.referencesCustom`).
- Origin beats namespace for the spine: `QuestDefinitions` reads `neroquests:` files only from mod
  resources — a world/server datapack file there is dropped, a datapack copy of a spine file ignored — and
  drops `mod_hook` rewards from datapack quests (`fromDatapack`, vanilla pack metadata, all loaders).

## Editor lock and permissions

- `custom/CustomQuests` is the **single writer** of custom content (also used by the network handlers in
  `network/EditorRequests` and the `/neroquests custom` commands). Every request goes through
  `custom/EditGate`: re-derive `EditorPermissions.canAuthor` now → rate limit (20/s, 200/min per player)
  → spine/pack lock → validate → `QuestDefinitions.preview` → apply → re-sync (coalesced to ≤1/s). The
  client decides nothing. Editor packets meet `network/EditorIntake` (40/s inbound cap, global slot,
  refusal replies ≤2/s) and are authorised and charged **before** any JSON is decoded.
- Who may author: Creative mode (`editorRequiresCreative`), permission level `editorMinOpLevel`, or the
  editor allow-list; never spectators or dead players. `/neroquests editor lock` closes the editor to
  everyone below level 4 (also `custom delete` / custom `manual complete` by level-3 players). The
  definitions sync carries `can_author`, re-sent whenever it flips.
- Creative alone is not privileged (`EditorPermissions.decidePrivileged`: op ≥ `editorMinOpLevel` or the
  allow-list): only privileged authors set `currency` rewards or change a quest that pays them, and tick
  `manual` objectives. Custom payouts are capped per UTC day (`custom/CustomRewardPolicy`), loot tables by
  prefix and stack slot; custom-quest owed entries never evict spine/pack/refund entries.
- Author-written text goes through `custom/TextSanitizer`, is rendered only with `Component.literal`
  (`quest/QuestText`), and must **never** be logged, put in telemetry or used as a translation key.
- `created_by` is the author's game UUID: exported with the player's data and cleared (quest kept) on
  erasure. Keep it out of logs, link payloads and datapack exports.

## Quest-pack contract

- The public contract is `wiki/Quest-Format.md` + `wiki/Shipping-a-Quest-Pack.md`; change them with the
  code. Rules live in `quest/PackRules` and `QuestDefinitions.validate`: no `gate`/`reputation` rewards
  outside `neroquests`, server scope only with a same-namespace chapter that sets
  `allow_server_scope`, prerequisites and `quest_complete` only within the own namespace or the spine,
  translation keys (not literal text) for titles/descriptions, `mod_hook` gates `<own ns>:hook/<id>`.
  A broken file is **dropped with a reason** (shown by `/neroquests reload-check`), never a crash.
- A pack whose mod is not installed loads nothing unless its chapter sets `show_when_absent` (badge,
  never completable). Any decode error drops the whole file (`QuestDefinitions.decodeStrict`).
- Sibling packs are validated by `pack/SiblingPacksTest` (reads `../<repo>/common/src/main/resources`,
  skipped when a sibling is not checked out) through `pack/QuestPackValidator`.

## Working rules

- **Keep responses concise and direct** — minimal verbosity, minimal formatting.
- **POPIA & GDPR**: keep all logging/telemetry/scripts compliant — only public version strings, never
  personal data; minimise data, set retention limits, support export/erasure and opt-out.
- **NEVER commit or push automatically.** Leave changes **staged**; the developer reviews and commits
  with native git (the source of truth).
- **Use relative paths only** — never hard-code machine-specific absolute paths in committed files.
- **Never run commands against production databases.** Treat any DB command as illustrative.

## Repo layout — flattened cross-loader build

- **The build IS the repo root.** `common/` (shared source spliced into every node), `neoforge/`
  (ModDevGradle), `forge/` (ForgeGradle), `fabric/` (Fabric Loom). Root build files: `settings.gradle.kts`,
  `stonecutter.gradle.kts` (the REAL root build script — Stonecutter repoints `buildFileName` here; the
  root `build.gradle.kts` is a comment-only file kept for Dependabot), `gradle.properties`, `gradlew`, `gradle/`. Every build script is **Kotlin DSL**
  (`.gradle.kts`); each loader's `build.gradle.kts` is the central script for all of its nodes.
- **Version/loader axis = Stonecutter.** Each loader×MC is a real node `:<loader>:<mc>`
  (`:fabric:26.1.2 :fabric:26.2 :fabric:26.3 :neoforge:26.1.2 :neoforge:26.2 :neoforge:26.3 :forge:26.1.2 :forge:26.2 :forge:26.3`). `common` is
  NOT a node — its source is spliced via `rootProject.ext.commonJava` / `commonResources`. Dependency pins
  live in `gradle.properties` as `*_version_<mc>` keys; `mc_versions=1.20,…,26.4`.
- **Version-specific code in `common/`.** Non-active nodes run `common/` through Stonecutter (`stonecutterProcessCommon`), so shared code uses the same `//? if >=26.3 {` blocks as the loader `src/` trees. Keep the files in the 26.4.1 state (the main target, always the newest Minecraft line), and never put a `*/` inside a disabled block. Datapack files whose format differs by version go in `common/src/main/resources-<mc>/`, which is merged over `common/src/main/resources` for every node at or above `<mc>` (`mergeCommonResources`).
- **Shared build conventions.** The scripts apply the `za.co.neroland.*` convention plugins from
  [neroland-gradle](https://github.com/Neroland/neroland-gradle) (`settings`, `controller`, `neoforge`, `forge`,
  `fabric`) and hold only what this mod does differently, through the `neroland { }` extension. Change shared build
  behaviour in neroland-gradle, not here; plugin and loader-tool versions are pinned there.

## Build & verify

- Build the cells with the Gradle wrapper, e.g. `./gradlew :fabric:26.4.1:build` or several 26.x cells:
  `:neoforge:26.1.2:build :neoforge:26.2:build :neoforge:26.3:build :forge:26.1.2:build :forge:26.2:build :forge:26.3:build
  :fabric:26.1.2:build :fabric:26.2:build :fabric:26.3:build`.
- Static analysis: `./gradlew :fabric:26.4.1:ecjCheck` (the VS Code Problems panel, via `tools/ecj.prefs`).
  The task only FAILS on errors.
- Tests: `./gradlew :fabric:26.4.1:test` (JUnit 5 over `common/src/test/java`, run on that cell only).
- A Cowork agent sandbox cannot decompile Minecraft — run builds natively (or via the local gradle MCP)
  on the developer's machine.
- **Verify the cells build before marking a task done.** Never sign off on an uncompiled change.

## Conventions (cross-loader)

- **Resources are HAND-AUTHORED in `common/src/main/resources`** — the multiloader does not run datagen.
  Validate JSON after edits.
- **Block textures go through `tools/neroland_style.py`** (`save_block` in a generator, `--check` to verify). It keeps every
  pixel's colour and only changes the shading, with one fixed curve for every texture. Natural blocks, glows and screens are left as drawn, by
  name. Never run a hue change over a block.
- **Platform seams via ServiceLoader (no Architectury).** Put loader-agnostic code in `common/`; ship one
  impl per loader plus a `META-INF/services` entry. Keep `common/` free of `net.neoforged.*` /
  `net.fabricmc.*` / `net.minecraftforge.*` imports.
- Loader entry points: `NeroQuestsFabric` (+ `NeroQuestsFabricClient`), `NeroQuestsForge`,
  `NeroQuestsNeoForge` — each calls `NeroQuestsCommon.init()` during construction.
- NeoForge/Forge debug tasks use `-PneroquestsDebug`; Fabric Loom honours Gradle `--debug-jvm`.

## IDE (VS Code) run & debug

- Workspace: **`neroquests.code-workspace`** (single-root `"."`). Import the Stonecutter nodes as **static
  Eclipse projects**: `./gradlew eclipse` (live Buildship/Loom import is disabled —
  `java.import.gradle.enabled=false`). Re-run `./gradlew eclipse` after dependency changes, then reload
  VS Code. Per-node Eclipse project names are `neroquests-<loader>-<mc>`.
- **Run/Debug** a cell from `tasks.json` / `launch.json`.

## Wiki — keep `wiki/` updated

- This mod has its own **dedicated wiki** in `wiki/` at the repo root: the player- and
  contributor-facing docs for NeroQuests (features, blocks/items, machines, progression, recipes, FAQ).
- **Whenever you add, change, or remove a feature, update `wiki/` in the same change** — treat the
  wiki as part of "done"; code without a matching wiki update is incomplete.
- One page per topic; keep `wiki/Home.md` as the index that links every page, with relative links
  between pages. Validate Markdown via the gradle MCP `markdown_check` (honours `.markdownlint.json`).
- The wiki is **per-mod** — document only NeroQuests here; cross-mod / ecosystem concepts belong in the
  relevant other mod's own wiki.

## DO NOT

- Commit or push automatically — leave changes staged for the developer.
- Hard-code absolute machine paths in committed files.
- Add loader-specific code to `common/` — use the platform seams.

## Translation workflow

English is the source language for new and changed text. Community translations are intended to be contributed through Weblate; other-language translations are not required when implementing a feature. Preserve existing translations. This supersedes older instructions that require translating every change.
