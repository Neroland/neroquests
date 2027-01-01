# Changelog

All notable changes to **NeroQuests** are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [0.16.0] - 2027-01-01

### Added

- The **Notice Hall** for NeroColonies 1.15.0 and later: a town hall with a clock tower in three levels. Its Clerk puts up
  new notices every day from a list of 31: bring the Nerans what they ask for and get the reward.

### Changed

- Built against NeoForge 26.4.1.9-beta on Minecraft 26.4.1.

## [0.15.0] - 2027-01-01

### Added

- Quests you finish and daily contracts count towards NeroTrophies' Trophy Seasons: two season challenges.

### Changed

- Needs Neroland Core 1.42.0.
- Crash reports leave out follow-up errors that another mod's failed start causes.

### Fixed

- For contributors: `tools/launch.py`, which the Run, Debug and Server tasks use, also starts on Python 3.8.

## [0.14.0] - 2026-12-28

### Changed

- The Signal Relay and the Answering Light have new shading: their hull and brass are brighter. Every block keeps
  its own colours. The relay's screens and the glowing parts of both blocks are unchanged.
- Requires Neroland Core 1.39.2.
- For contributors: block textures are finished by `tools/neroland_style.py` (`--check`), which
  `tools/gen_signal_assets.py` uses for every texture it writes.

## [0.13.0] - 2026-12-28

### Added

- The Long Signal: one story across every Neroland mod, in four new chapters with up to 62 quests. It starts after Iron
  Age, needs no other mod, grows with each Neroland mod you have, and ends in a finale the whole world takes part in.
- The Signal Relay, a craftable block that listens to the signal, collects your world's voices and takes supplies from
  everybody. It grows as the story goes on, and all relays of a world share one progress.
- The Answering Light, a small lamp with three lights: the keepsake for finishing the story, and craftable.
- Recordings: many quests of the story play a short message when you finish them. It stays on the quest's page in the book.
- For pack makers: quests that exist only with certain mods (`requires_mods`), quests that need only some of their
  prerequisites (`prerequisites_needed`), recordings (`transmission`) and texts that change with the installed mods
  (`description_variants`).
- For pack makers: the objectives `voices`, `supply_relay` and `use_relay`, and the reward `voice`.
- The NeroLink module sends `prerequisites_needed` and the voice a quest brings.
- The demo world exhibit shows the Signal Relay in all its stages, and a bench to place your own.

### Changed

- Requires Neroland Core 1.39.1.
- Builds against NeroEconomy 0.15.0 and NeoForge 26.4.1.7-beta.
- Updated the Neroland build plugins to 0.6.3.
- An objective that asks for a kind of item now shows a readable name for it where there is one.
- For contributors: the Run, Debug and Server tasks in the workspace now build the Neroland mods they need before the game
  starts, through `tools/launch.py`, and the Fabric jars Gradle asks for whichever loader you start. They also cover
  Minecraft 26.4.1.

### Fixed

- A broken mixin of another mod is no longer reported as a NeroQuests crash.
- The hint under the chapter list of the quest book is no longer cut off.
- A quest pack that listens for an event of NeroArcade, NeroCoasters, NeroMaps, NeroShips, NeroStorage or NeroTrophies now
  skips that step while the mod is not installed, as it already did for the other Neroland mods.

## [0.12.0] - 2026-12-24

### Added

- A NeroQuests exhibit in Neroland Core's demo world (Singleplayer, Nero Mods Demo) on Minecraft 26.3 and newer: a study
  with quest books to take, the Groundwork chapter as a wall chart, and three benches with the materials for its first
  three quests, each with a short sign. You do the quests yourself: the exhibit completes nothing for you.

### Changed

- Requires Neroland Core 1.37.3.
- Builds against NeroEconomy 0.14.1.
- Updated the Neroland build plugins to 0.6.1.
- Rewritten store page description: shorter, current, with a first-hour guide.

### Fixed

- The creative inventory no longer crashes when a Forge client joins a server without NeroQuests.

## [0.11.1] - 2026-12-24

### Fixed

- The quest book ticked an objective that needs a mod that is not installed, such as travelling to a Nerospace planet
  without Nerospace, once its quest completed on the other objectives. It now says "Skipped", explains why on hover and
  leaves the objective out of the count, in the quest details, the quest tooltip and the chapter progress. Progress you
  really made stays ticked.

### Changed

- Requires Neroland Core 1.37.1. The optional NeroEconomy integration builds against NeroEconomy 0.14.0, now with a
  matching build for every Minecraft version, and needs that version or newer when NeroEconomy is installed.
- Updated NeoForge for 26.4.1 to 26.4.1.5-beta; Forge for 1.20.6, 1.21.1, 1.21.11, 26.1.2, 26.2, 26.3 and 26.4.1; and
  Fabric API for 26.3 and 26.4.1.
- The opt-out crash reports label the game side and the build type as `mc_side` and `build`, because Sentry reserves the
  old label names. The values are the same.
- Minecraft 26.4.1 is now the main development target. Every older version is still supported.

## [0.11.0] - 2026-12-20

### Added

- Minecraft 26.4.1 on NeoForge, Fabric and Forge.

### Changed

- The Minecraft 26.4 builds now declare 26.4 only; 26.4.1 has its own builds.
- Requires Neroland Core 1.37.0.
- Updated NeoForge for 26.4 to 26.4.0.34-beta and Forge for 26.4 to 26.4-67.0.8.

## [0.10.6] - 2026-12-17

### Added

- Gallery images in `art/gallery/`, taken by the new `captureGallery` Gradle task (a Fabric 26.4 client game test that
  builds the gallery scene and saves 1920x1080 screenshots; see `art/gallery/README.md`).

### Changed

- Builds against Neroland Core 1.35.2, NeroEconomy 0.13.2. Neroland Core 1.35.2 or newer is now required.

## [0.10.5] - 2026-12-17

### Fixed

- Forge 1.21 and newer: crafting (`craft_item`) quest objectives did not count. Forge reads mixin configs only from the jar manifest, which did not name them, so these mixins never ran there. The jar now lists them (Neroland convention plugins 0.6.0).

### Changed

- Dependencies: Neroland Core 1.35.2, NeroEconomy 0.13.2.

## [0.10.4] - 2026-12-14

### Changed

- Build: Gradle 9.9.4 and the Neroland convention plugins 0.5.0 (Stonecutter 0.10.1, Fabric Loom 1.20.2,
  ForgeGradle 7.0.42).
- Dependencies: NeoForge 26.4.0.31-beta, Forge 26.2-65.1.8, Neroland Core 1.35.1, NeroEconomy 0.13.1, Fabric API
  0.155.5+26.1.2, Fabric API 0.161.2+26.2, Fabric API 0.169.4+26.3, Fabric API 0.169.4+26.4, Sentry 8.68.0.
- CI: every GitHub Action now follows its latest major tag, so fixes and minor updates arrive without a change here.
- Tooling: markdownlint 0.42.2 for the local Gradle helper server.

## [0.10.3] - 2026-12-11

### Fixed

- Fabric 26.4: the game crashed while creating or loading a world, because the `/neroquests` admin commands used
  checks that Minecraft 26.4 no longer accepts. Those commands keep a plain permission level on the command itself
  and now check the rest (that the command comes from a player or the server console, never a command block or a
  function, and who may tick manual objectives) when they run, with the same rules as before. A source that may not
  run one gets "unknown command", as before; `/neroquests manual` is now listed for everyone and refuses anyone
  who may not tick manual objectives with its usual message.

### Changed

- Dependencies: Neroland Core 1.33.0, NeroEconomy 0.12.1, NeoForge 26.4.0.19-beta and Forge 26.4-67.0.4 for
  Minecraft 26.4.

## [0.10.2] - 2026-12-10

### Fixed

- Minecraft 26.4: creating or loading a world no longer stops on "Preparing for world creation". Minecraft 26.4
  accepts only its own command argument types, and this mod's commands used Brigadier's text and number arguments,
  which crashed the command setup. They now use Neroland Core's `CommandArguments`, which picks the right type for
  each Minecraft version; the commands work as before.
  Tab completion goes through `CommandArguments.suggest` too, since 26.4 also rejects Brigadier's own suggestion
  providers.

### Changed

- Dependencies: Neroland Core 1.32.0, NeroEconomy 0.12.0.
- Store page: the NeroLink app is out of beta, so the description now links to the app instead of the beta sign-up.

## [0.10.1] - 2026-12-10

### Fixed

- Crash reporting could crash the game: when another mod logged an error whose exception chain loops back on itself,
  the log listener followed the loop until the stack overflowed and the log call threw. It now walks each chain once,
  stops after 64 exceptions, and never lets its own failure reach the code that was logging.

### Changed

- Dependencies: Neroland Core 1.31.1.

## [0.10.0] - 2026-12-08

### Added

- Minecraft 26.4 on NeoForge, Fabric and Forge.
- The code is updated for the Minecraft 26.4 API (block sound sets, menu slot sections, the new screen, command permission and client registry calls).

### Changed

- Dependencies: Forge 26.4-67.0.0, NeoForge 26.4.0.4-beta, Fabric API 0.169.3+26.4, Neroland Core 1.31.0, Forge 26.2-65.1.7, Forge 26.3-66.1.11, JEI 29.54.0.123 (26.1.2), JEI 31.25.0.136
  (26.3), NeroEconomy 0.11.0, the Neroland convention plugins 0.3.0.

## [0.9.0] - 2026-12-05

### Changed

- The "Quest Unlocked" card now goes through Neroland Core's shared HUD notification stack (top left by default),
  so it stacks with other Nero mods' notifications instead of overlapping them. Core's `hudNotificationsCorner` and
  `hudNotificationsEnabled` settings move or hide it; `questUnlockToasts` still turns NeroQuests' cards off.
- Requires Neroland Core 1.28.0.
- Build: the optional NeroEconomy API moves to 0.10.0, and the NeoForge, Forge and Fabric API pins to their latest patch
  releases.

## [0.8.4] - 2026-12-03

### Changed

- Build: the Gradle scripts use neroland-gradle 0.2.0. Maven Central dependencies are fetched through Google's
  mirror first, so release builds stall less often when Maven Central is slow (`-Pneroland.centralMirror=false`
  turns the mirror off).
- The GitHub wiki copy of each page now opens with a link to the same page on nerolandmc.net (wiki publish workflow only; the mod is unchanged).

## [0.8.3] - 2026-12-02

### Changed

- Build: the Gradle scripts now use the shared Neroland convention plugins (`za.co.neroland.*` from
  [neroland-gradle](https://github.com/Neroland/neroland-gradle)), so they hold only what NeroQuests does differently.

### Fixed

- Build: a comment-only root `build.gradle.kts` is back so Dependabot's Gradle updates work again; Gradle never
  evaluates it.
- Forge: `mods.toml` now declares the minimum Forge build NeroQuests was compiled against, and the bundled Sentry
  matches the version the other loaders ship (8.64.0).

## [0.8.2] - 2026-12-01

### Changed

- Build: every Gradle script is now Kotlin DSL (`settings.gradle.kts`, `stonecutter.gradle.kts` and each loader's
  `build.gradle.kts`). The conversion is one to one: the jars, their contents and the build tasks are unchanged. The
  unused root `build.gradle` is gone.

## [0.8.1] - 2026-11-27

### Fixed

- The NeoForge 1.20.2 and 1.20.3 builds failed to publish because NeroEconomy 0.8.1 has no jar for those lines. They
  now compile the optional NeroEconomy bridge against its 1.20.4 build, which has the same API. Nothing is bundled
  and NeroEconomy stays optional.

## [0.8.0] - 2026-11-27

### Added

- A "Quest Unlocked" notification in the top-left corner when a quest becomes available to you: the
  quest's icon and title slide in, stay a few seconds and slide out. Several unlocks queue one after
  another, and a large batch (first join, a datapack reload, a gate opening a chapter) collapses into
  one card with "+N more". Hidden while F3 is open or the HUD is hidden. Turn it off with the client
  setting `questUnlockToasts`.
- New `neroquests:quest_unlocked` server-to-client payload, sent only to the player it is about.
- Minecraft 1.21.3, 26.1 and 26.1.1 on Fabric, Forge and NeoForge, and 1.20.2 and 1.20.3 on NeoForge.

## [0.7.1]

### Added

- Minecraft 1.20.5 on NeoForge 20.5.21-beta, with Neroland Core 1.24.0 or newer.

## [0.7.0] - 2026-11-26

### Added

- Minecraft 1.20 through 1.20.6 on Fabric, 1.20 through 1.20.4 and 1.20.6 on Forge, and
  1.20.4 and 1.20.6 on NeoForge.
- The optional NeroEconomy integration uses NeroEconomy 0.8.0 or newer on Minecraft 1.20 through 1.20.4.

## [0.6.0] - 2026-11-26

### Added

- Minecraft 1.20 through 1.20.6 on Fabric, 1.20 through 1.20.4 and 1.20.6 on Forge, and
  1.20.4 and 1.20.6 on NeoForge.
- The optional NeroEconomy integration uses NeroEconomy 0.8.0 or newer on Minecraft 1.20 through 1.20.4.

### Changed

- Requires Neroland Core 1.23.0 or newer.

## [0.5.3] - 2026-11-26

### Added

- Your quest data now appears in Neroland Core's `/neroland data exportme` (Core 1.20.1): the same document as
  `/neroquests export`, for online and offline players, with nothing added when NeroQuests stores nothing for you.
- Milestone record gates for trophies and quest packs: `neroquests:chapter/<namespace>/<path>` for every loaded chapter (sibling chapters too), `neroquests:all_chapters`, `neroquests:completed/25` and `/100`, and `neroquests:first_contract`. They are derived from the completed-quest set NeroQuests already stores, checked after every quest completion (so earlier progress is credited on the next completion), and only the player's UUID goes into Neroland Core's gate store.
- `SiblingPacksTest` now also validates the NeroMaps and NeroTrophies quest packs.

### Changed

- Builds against Neroland Core 1.20.1 (was 1.17.6), so Core 1.20.1 or later is required.

## [0.5.2] - 2026-11-21

### Changed

- Transitioning to stable versions: the alpha/beta label is dropped from the version number, so this release is **0.5.2** (previously 0.5.2-beta.1). Nothing else changes with the version label.

### Dependencies

- Updated Neroland Core from 1.17.0 to 1.17.6.
- Updated NeroEconomy from 0.5.0-beta.1 to 0.5.1-beta.1.
- Updated Fabric Loader from 0.19.5 to 0.20.1.
- Updated Fabric API (Minecraft 1.21.1) from 0.116.17+1.21.1 to 0.116.18+1.21.1.
- Updated Fabric API (Minecraft 26.3) from 0.162.0+26.3 to 0.166.2+26.3.
- Updated NeoForge (Minecraft 1.21.1) from 21.1.265 to 21.1.266.
- Updated NeoForge (Minecraft 26.1.2) from 26.1.2.116 to 26.1.2.126.
- Updated NeoForge (Minecraft 26.2) from 26.2.0.90 to 26.2.0.93.
- Updated NeoForge (Minecraft 26.3) from 26.3.0.76 to 26.3.0.103.
- Updated Forge (Minecraft 1.21.1) from 1.21.1-52.1.20 to 1.21.1-52.1.21.
- Updated Forge (Minecraft 1.21.11) from 1.21.11-61.2.4 to 1.21.11-61.2.5.
- Updated Forge (Minecraft 26.1.2) from 26.1.2-64.1.4 to 26.1.2-64.1.6.
- Updated Forge (Minecraft 26.2) from 26.2-65.1.4 to 26.2-65.1.6.
- Updated Forge (Minecraft 26.3) from 26.3-66.0.11 to 26.3-66.1.8.
- Updated JEI (Minecraft 26.1.2) from 29.47.0.109 to 29.53.0.115.
- Updated JEI (Minecraft 26.2) from 30.42.0.236 to 30.48.0.244.
- Updated JEI (Minecraft 26.3) from 31.12.0.65 to 31.17.0.113.
- Updated the EMI port for Minecraft 26.3 to build+62 on Fabric and NeoForge.
- Updated Stonecutter from 0.9.8 to 0.10.
- Updated the Gradle distribution from 9.8.1 to 9.9.1.
- Updated the Sentry Java SDK from 8.60.0 to 8.64.0.

## [0.5.2-beta.1] - 2026-11-14

### Fixed

- The reputation reward example in the quest-format documentation and the wiki now uses the real Miner Union id, `nerofactions:miner_union`.

## [0.5.1-beta.1] - 2026-10-31

### Changed

- Release uploads now target CurseForge and GitHub Releases only.
- Removed automatic project description and gallery uploads.
- Renamed the website overview source to `art/description.md` and refreshed public documentation links.

## [0.5.0-beta.1] - 2026-10-30

First NeroQuests builds for Minecraft 1.21.x, a version-safe quest sync, and the quest book's own
creative tab. Existing worlds load unchanged. **Now requires Neroland Core 1.17.0 or later** on every
Minecraft version.

### Added

- **Minecraft 1.21.x builds.** NeroQuests now also builds for Minecraft 1.21.1, 1.21.4, 1.21.5,
  1.21.8 (also runs on 1.21.7), 1.21.10 (also runs on 1.21.9) and 1.21.11, on NeoForge, Fabric and
  Forge, next to the 26.x jars. The 1.21.x jars need Java 21. Quests, rewards, daily contracts, the
  quest book and editor, optional NeroEconomy payouts and economy objectives, and player-data export
  and erasure all work the same as on 26.x. On 1.21.1 the recipes are converted to that version's
  format at build time.

### Changed

- **Now requires Neroland Core 1.17.0 or later.**
- **The quest book now lives in NeroQuests' own creative tab** (`itemGroup.neroquests`) instead of
  Neroland Core's shared tab, which now holds only Core's items.

### Fixed

- **Joining a server that runs a different NeroQuests version no longer disconnects you**
  (MC-NEROQUESTS-1). The quest list sync had no version marker, so a client meeting a server on an
  older or newer NeroQuests (easy over LAN tunnels such as e4mc) misread it and was kicked with a
  decode error. Each sync page now starts with a format marker and version; a page the client cannot
  read is skipped with one log line and the quest book stays empty, while everything else keeps
  working. Server and client should still run the same NeroQuests version to see quests.

## [0.4.1-beta.1] - 2026-10-14

A craftable quest book, a fix for the quest book ignoring left clicks on Minecraft 26.3, and
dependency updates. No data or config changes; worlds update in place.

### Added

- **Craftable quest book.** Shapeless recipe: a book and a piece of paper make a
  `neroquests:quest_book`. The recipe unlocks in the recipe book as soon as the player holds a book.

### Fixed

- **Quest book clicks on Minecraft 26.3.** 26.3 moved input from GLFW to SDL, which renumbered the
  mouse buttons, so every left click on the quest graph, chapter tabs, zoom buttons, drawer close
  button and editor picker was ignored, and right-click prerequisite removal in the editor misfired.
  The book and editor now compare against Minecraft's own button constants, which each MC version
  compiles with its correct values.

### Changed

- **Dependencies updated:** NeoForge 26.1.2.116 / 26.2.0.90 / 26.3.0.76 (all three now stable
  releases rather than betas), Forge 64.1.4 / 65.1.4 / 66.0.11, Fabric Loader 0.19.5 with Fabric API
  0.155.3 / 0.161.0 / 0.162.0, JEI 29.47.0.109 / 30.42.0.236 / 31.12.0.65, Sentry 8.60.0, and the
  optional NeroEconomy compile API 0.4.0-beta.1. Neroland Core stays at 1.15.0.
- **Build:** Gradle 9.8.1, ModDevGradle 2.0.148, Fabric Loom 1.18.4, JUnit 6.1.3, Forge eventbus
  validator 7.0.6. The GitHub Packages repository is now restricted to the Neroland Core group, so
  other artifacts are never looked up there.

## [0.4.0-beta.1] - 2026-10-11

Quest packs from other Neroland mods, an in-book quest editor for players the server trusts, a
reward-integrity pass (every reward pays at most once and is never lost), companion-app link schema 2,
and optional NeroEconomy integration: budgeted quest payouts, daily contracts and an economy objective.
NeroEconomy stays optional — NeroQuests builds, loads and runs without it. See **Migration** before
updating a world.

### Added

- **Budgeted quest payouts.** With NeroEconomy 0.3.0 or later installed, `neroquests:currency` credit
  rewards are paid through its budgeted payout API (reason `quest_reward`) with a request key of
  `nq:<sequence>:<quest id>` (never a player id or name). A refused payout is explained to the player
  in chat and kept as **owed** in the quest data, then retried on their next join and every five
  minutes while online with the same key, so it can never pay twice. Other currencies, or no
  NeroEconomy, keep Core's `CurrencyApi.deposit`, whose result is now checked (a failed deposit is
  also kept as owed).
- **Daily contracts** (`/neroquests contracts`, `/neroquests contracts submit <contract>`, open to
  every player): a few data-driven hand-in contracts drawn per UTC day from
  `data/<namespace>/neroquests/contracts/`, each doable once per player per day, paid under the reason
  `daily_contract`. A contract is offered only while the economy's budget can still pay it; without a
  budgeted economy nothing is offered. Eight vanilla-item contracts ship. New settings
  `dailyContractsEnabled` (default `true`) and `dailyContractsPerDay` (default `3`).
- **`neroquests:economy` objective** — `event` `sold` | `bought` | `earned`, optional `item` or
  `tag`, `count`. Fed by NeroEconomy's trade events; `earned` excludes NeroQuests' own payouts.
  Without an economy mod it loads and never advances.
- **Market quests** — *Open for Business*, *Iron Trader* and *Seasoned Trader* on a new row of the
  Industrial Age chapter, using economy objectives and NeroEconomy's milestone gates. Hidden behind
  the `neroeconomy:first_sale` gate, so they never appear without NeroEconomy.
- **Hand-in objectives:** `collect_item` takes `"consume": true` to take the items when the quest
  completes (all hand-ins of a quest are checked first, then taken together).
- **`once_per_world`** on `neroquests:currency`: pay only the first player in the world who completes
  the quest.
- **Quest sources.** Every quest and chapter now has a source resolved from its namespace: `spine`
  (`neroquests:`), `pack` (any other datapack namespace — a mod's own quest pack or a server datapack)
  or `custom` (reserved for quests made in game). Spine and pack definitions are read-only at runtime.
  A datapack file in the reserved `custom` namespace is dropped with a reason in `reload-check`.
- **Quest-pack rules.** A pack quest is dropped with a named reason (never a crash) when it carries a
  `gate` or `reputation` reward, uses `"scope": "server"` without a chapter of its own namespace that
  sets `"allow_server_scope": true`, depends (prerequisite or `quest_complete`) on a quest outside its
  own namespace and the spine, or uses literal text instead of translation keys for its title or
  description. A pack chapter's title must be a key too, and a pack chapter may list only its own
  namespace's quests.
- **Packs follow their mod.** A pack whose mod is not installed loads nothing. A chapter can set
  `"show_when_absent": true` to stay visible anyway: its quests show a "needs a mod that is not
  installed" badge in the book and can never be completed. A server datapack's own namespace always
  loads. Pack quests never use `missingModObjectivePolicy=autocomplete`.
- **`neroquests:manual` objective** — `{ "type": "neroquests:manual", "label": "<lang key>" }` for
  "build a thing" quests. It never advances on its own; a quest author ticks it for an online player
  with `/neroquests manual complete <quest> <player>` (a player who may author quests — see the editor
  permissions below — or the console). Each use is counted in the log, never named.
- **`neroquests:visit_structure` objective** — stand inside a generated structure, by `structure` id
  or structure `tag` (exactly one). Checked on the once-a-second sweep against the structure pieces of
  the chunk the player stands in; once visited it stays done. No position is stored.
- **Completion signals for other mods.** Every quest completion publishes an anonymous crossing on
  Neroland Core's event bus: `neroquests:quest_completed` (scope = quest id, value = how many times
  that quest has been completed in this world), and `neroquests:chapter_completed` (scope = chapter
  id) when it finishes a chapter for that player. They never say who. The world counts are stored with
  no player identifier.
- **`neroquests:mod_hook` reward** — `{ "type": "neroquests:mod_hook", "gate": "<ns>:hook/<id>" }`
  opens a player-scope record gate that the pack's own mod ships, for the completing player (also when
  offline), so that mod can apply its own effect by listening on Core's gate events. The gate must be
  in the quest's own namespace under `hook/`; undefined gates grant nothing and are logged once. Hook
  gates gate nothing and are written even with `gateWritesEnabled=false`.
- **`/neroquests reload-check` reports per source** — `spine N / pack <namespace> N … / custom N` —
  lists packs skipped because their mod is not installed, and keeps naming every dropped definition
  with the rule it broke.
- **Wiki:** [Quest format](wiki/Quest-Format.md) is now the complete contract for quest packs, and the
  new [Shipping a quest pack](wiki/Shipping-a-Quest-Pack.md) page walks a mod author through shipping
  quests with data files only, including a copyable validator test.
- **Custom quests (server side of the in-game editor).** A new world store (`neroquests:custom_quests`,
  with recovery backup) holds chapters and quests made in game under random `custom:` ids. They load
  through the same definitions pipeline as datapacks and follow extra rules: player scope only, 1–12
  objectives of the standard types, at most 9 rewards of `item` (one stack each), `loot_table`, `xp` and
  `currency`, never gate, reputation or mod_hook; spine and pack quests may never depend on a custom
  quest. Every edit re-checks the author's permission on the server, refuses spine/pack ids, validates
  every id against the running game, rejects prerequisite cycles, previews the whole pipeline before
  applying, then re-syncs everyone like a `/reload` (unfinished progress on changed objectives resets).
  New settings: `customQuestMaxTotal` (500), `customChapterMax` (20), `customRewardMaxStacks` (9),
  `customRewardMaxXp` (500), `customRewardMaxCurrency` (1000).
- **Editor permissions.** Who may author (and tick `manual` objectives): Creative mode
  (`editorRequiresCreative`, default `true`), permission level `editorMinOpLevel` (default 2) or the
  editor allow-list; never spectators or dead players; while locked, only level 4. Per-author rate
  limits on edits (20/s, 200/min) and on manual completions (10/min). The definitions sync tells each
  player whether they may author (`can_author`), re-sent when their game mode, level, the lock or the
  allow-list changes.
- **Author text is inert.** Titles (64), descriptions (512) and manual labels (64) are stripped of
  formatting codes, control/format characters and braces, stored as plain strings and shown only with
  literal text components — never as translation keys, never in logs or crash reports.
- **`neroquests:loot_table` reward** — `{ "type": "neroquests:loot_table", "table": "<id>" }` rolls a
  loot table per completion for the player; unfit or offline items are kept like item rewards.
- **Repeatable custom quests** — off by default; with a cooldown of 60 s to 30 days a completed quest
  re-arms per player and pays again at most once per cooldown (a per-player last-paid time in the quest
  data, exported and erased; `revoke --repay` clears it).
- **Escrow mode** (`customRewardsEscrowed`, default `false`) — item rewards of custom quests are
  deposited from the author's inventory (1–64 copies), paid from the deposit, and refunded to the author
  (kept for them if offline) when changed or deleted; loot-table rewards are refused while it is on.
- **Commands:** `/neroquests editor allow|deny|check|list` (level 3, shows counts, never names),
  `/neroquests editor lock|unlock` (level 4), `/neroquests custom export [<chapter>]` (level 3; writes
  `datapacks/neroquests_custom_export/` with translation keys and an `en_us.json`, no author ids),
  `/neroquests custom import <folder> [--dry-run]` (level 4; validated, all-or-nothing, within the caps)
  and `/neroquests custom delete <id> [confirm]` (level 3; confirm within 30 s; prunes every player's
  progress and paid record for it). Player or console only, never command blocks. `reload-check` shows
  the editor lock, allow-list size, escrow mode and custom counts.
- **Data export** now includes the custom quests a player authored and their allow-list membership;
  **erasure** clears `created_by` on those quests (they stay) and removes them from the allow-list.
- **In-book quest editor.** Players the server allows to author see an **Edit** button in the quest
  book (shown only when the definitions sync says `can_author`; the book drops back to reading mode with
  a message if that changes while editing). Every change is a serverbound request that the server
  re-authorises, rate-limits and validates through the custom-quest API, answered with a short message
  in the book; the client decides nothing.
- **Chapter column for editing:** NeroQuests' chapters first, then mod packs grouped by mod, then custom
  chapters by their order. In edit mode a padlock (tooltip "Provided by <mod name> — cannot be edited")
  marks read-only chapters and a pencil marks custom ones; a badge marks chapters of mods that are not
  installed. Custom chapters can be added, renamed, moved up/down and deleted (with confirmation).
- **Graph editing** on custom chapters: drag a quest to place it on the grid, drag from a quest's edge
  handle onto another quest to add a requirement (cycles refused by the server), right-click a link to
  remove it; read-only chapters refuse drags with a short message.
- **Quest panel** with *Details* (title, description, icon with a searchable item picker or the held
  item, repeatable + cooldown, requirements across chapters), *Objectives* (a small form per type: item
  or tag, creature or tag, dimension, structure, gate, event channel seen this session, quest, manual
  label; counts 1–1,000,000), *Rewards* (items, loot table, experience, credits, with running totals
  against the server's caps and the escrow notice and deposit field when escrow is on) and *Preview*.
- **Three-step first quest:** "Name it → Add an objective → Add a reward" with inline hints; advanced
  options (more objectives, repeatable, a requirement, escrow copies) behind **More**.
- The quest book's layout now adapts to small screens (GUI scale 1–4 at 854×480): the panel shrinks to
  fit and the chapter column turns icon-only, with titles in tooltips. On larger screens the reading
  view is unchanged.
- Custom quests show who wrote them only as "you" or "another player".
- **Wiki:** new [Editor permissions](wiki/Editor-Permissions.md) (admins) and
  [Quest editor](wiki/Quest-Editor.md) (players) pages; the player page walks through the editor. New
  [Sibling chapters](wiki/Sibling-Chapters.md) page lists the chapter each Neroland mod adds to the book.

### Changed

- Redesigned quest book: the graph opens fitted and centred, pans by drag or WASD/arrow keys and zooms
  with the wheel (0.5x-1.5x, about the cursor) or the new zoom/fit buttons, with edge chevrons wherever the graph
  continues. Nodes are larger with state styling (completed check, in-progress bar, pulsing available glow,
  padlocked locked quests), titles under nodes and right-angled dependency lines with arrowheads. A header shows
  the chapter and its progress, chapter rows show done/total bars, and quest details open in a drawer that slides
  over the graph. Chapters with nothing discovered yet stay hidden until their first quest appears.
- *Pressed and Powdered* and *Alloy Ambitions* are now hand-ins, so one item set no longer completes
  them on every alternate account.
- `/neroquests` subcommands carry the operator check individually so `contracts` can be open to
  players; `list` and `reload-check` still require permission level 2 (`grant`, `revoke`, `reset`
  and `export` now need level 3 — see below).
- Owed rewards and daily-contract records are stored with the player's quest data, exported by
  `/neroquests export` and erased with it (see `PRIVACY.md`).
- The jar ships a `pack.mcmeta` for its bundled resources and data (`pack_format` 84, accepted up to
  121), so every supported Minecraft version reads them as a valid pack.
- The `telemetryEnabled` setting's comment now says crash reporting is on by default and that turning
  it off takes effect on restart. The README and the Telemetry wiki page state the opt-out plainly,
  and `PRIVACY.md` carries the telemetry notice the store pages show.
- An `economy` objective's `earned` exclusion of NeroQuests' own payouts is one shared check, covered
  by a test.
- **The built-in story line is 28 quests** (was 30). *Breathing Room*, *Full Larder* and *Settled
  Ground* left The Space Race: NeroColonies now ships them in its own quest pack, so they appear only
  where that mod is installed. A new first Groundwork quest, *What This Book Is*, explains view and
  edit mode, chapters arriving with other Neroland mods, and player-authored chapters (it is not a
  prerequisite of anything, so existing progress is untouched).
- **Companion-app link schema 2.** Quest and chapter rows carry `source` (`spine`/`pack`/`custom`),
  `namespace`, `mod_present` and English `title_text`/`description_text` (custom quests send their
  player-written text only there); chapters carry `order`. New sections `custom_authoring` (a boolean),
  `owed` (the claim list) and `progress` (a full snapshot instead of an empty body); new events
  `reward_owed` and `reward_claimed`; `claim_reward` accepts an owed entry `key` and answers a repeated
  key as already settled. Two app alerts with fixed text: "A reward is waiting for you" and "A new
  chapter appeared". Schema-1 fields stay for this release. See [Link module](wiki/Link-Module.md).

### Migration

- On the first load of a world's quest progress after updating (store format 2), progress, the paid
  ledger, revoke markers, repeat timestamps, owed rewards, once-per-world slots and the world completion
  counter recorded for `neroquests:space_race/breathing_room`, `full_larder` and `settled_ground` move to
  `nerocolonies:colony_chronicle/breathing_room`, `full_larder` and `settled_ground`. Completed quests stay
  completed and paid; running it again changes nothing. Without NeroColonies installed the moved rows
  are kept like any other row for a quest that is not loaded.
- **Built-in story line 30 → 28 quests.** The three quests above now ship in NeroColonies' own quest pack
  (*Colony Chronicle*) and appear only where NeroColonies is installed; *What This Book Is* is new. A
  datapack that overrode or depended on `neroquests:space_race/breathing_room`, `full_larder` or
  `settled_ground` must use the `nerocolonies:colony_chronicle/…` ids.
- **Paid ledger.** Worlds saved by 0.3.0-beta.1 or earlier have no record of which rewards were paid; on
  first load every completed quest is entered as paid (player and world-level), so nothing pays again
  after updating. Each stored progress row is also stamped with its quest's current objective list on
  the first evaluation (existing counters are kept).
- **Owed-reward queue.** Credit rewards kept as owed by earlier 0.4.0 test builds keep their entries; an
  entry without a request key is given one stable key the first time it is retried. Item and experience rewards that could
  not be delivered are now kept in the same queue (at most 64 entries per player) instead of being
  dropped or skipped.
- **Companion-app link schema 1 → 2.** The quest module reports `schema_version` 2. The schema-1
  fields are still sent in this release (except title/description keys on custom quests, which have
  none) so older companion apps keep working; they will be removed in a later release, so apps should move to the schema-2 fields (see [Link module](wiki/Link-Module.md)).
- **New world file** `neroquests:custom_quests` holds custom quests, the editor allow-list and the editor
  lock (see `PRIVACY.md`).
- **New settings** in `config/neroquests.properties`, all added with their defaults on first start; the
  defaults keep 0.3.0 behaviour except where noted:
  - `degradedCompletionsPay` = `false` — quests completed through `missingModObjectivePolicy=autocomplete`
    no longer pay unless set to `true`;
  - `owedItemsDropWhenFull` = `false` — item rewards that do not fit are kept instead of dropped;
  - `dailyContractsEnabled` = `true`, `dailyContractsPerDay` = `3` (1–10);
  - `editorRequiresCreative` = `true`, `editorMinOpLevel` = `2` (1–4);
  - `customQuestMaxTotal` = `500` (0–5000), `customChapterMax` = `20` (0–200);
  - `customRewardMaxStacks` = `9` (0–9), `customRewardMaxXp` = `500` (0–100000),
    `customRewardMaxCurrency` = `1000` (0–1000000);
  - `customRewardsEscrowed` = `false`;
  - `customLootTablePrefixes` = `minecraft:chests/,minecraft:gameplay/fishing`,
    `customCurrencyDailyCap` = `2000` (0–1000000000), `customRewardsPerPlayerDaily` = `20` (0–10000).

### Fixed (audit)

- **A quest pays its rewards at most once.** A per-player paid ledger (and a world-level one for
  `scope: server` quests) is kept with the quest data, exported and erased with it. Revoking or
  resetting a quest no longer lets it pay again; `/neroquests revoke <player> <quest> --repay` (also
  `reset <player> <quest> --repay`) is the explicit way to allow one more payout. A revoked quest
  stays revoked until the player's progress on it actually changes, instead of being re-completed by
  the next sweep. Revoke warns how many completed dependents stay complete. Existing completions are
  entered into the ledger on first load.
- **Erasing an online player** no longer re-completes (and re-pays) their quests a second later: they
  are left alone until they rejoin.
- **Retention** no longer purges players who play daily but have nothing left to progress (joining
  counts as activity), and the sweep now runs once per in-game day as well as at start-up.
- **Missing content can no longer complete a quest for free.** A quest with no objective present in
  the installation is not completable under either `missingModObjectivePolicy`; a completion that
  relied on `autocomplete` pays no rewards unless the new server setting `degradedCompletionsPay`
  (default `false`) is on. An id that does not resolve although its mod is loaded (a typo) now drops
  the quest with a reason in `/neroquests reload-check`. A `gate_open` objective naming a gate nothing
  defines is treated as missing content instead of blocking forever. `custom_event` presence is decided
  by the quest's namespace and by channels actually seen this session.
- **Any decode error drops the whole quest, chapter or contract file** instead of loading a partial
  definition; an unknown `scope` is a decode error rather than an exception.
- **Changed objectives reset stale progress.** Each progress row remembers which objective list it was
  counted against; when a reload changes it, unfinished rows start over (finished ones stay finished
  without paying again) and rows of removed quests expire with `questDataRetentionDays`.
- Owed rewards: one invalid (permanently refused) entry no longer blocks the rest of the queue — it is
  kept but not retried, and the player is told once; every owed entry keeps one stable request key;
  refused retries no longer count as activity; the player is told when the 64-entry cap drops an old
  entry. `once_per_world` claims are per reward rather than per quest.
- **Item and experience rewards are no longer lost.** A recipient who is offline, dead or leaving, or
  whose inventory is full, has the reward kept for them (with the same 64-entry cap as owed credits)
  and handed over on join, on respawn or once there is room, oldest first and possibly in part. The
  server setting `owedItemsDropWhenFull` (default `false`) restores dropping the overflow at the
  player's feet. Kept rewards are included in `/neroquests export` and erased with the player. A
  player-scope gate reward for an offline player is opened directly (when its requirements hold).
- **Server-scope quests reward everyone who could take part**, not the first player in the list: the
  triggering player and every online player who has the quest available are each paid once (their own
  ledger entry), with currency paid per player and anything undeliverable kept. A server gate is still
  set once for the world.
- **NeroLink `claim_reward` hands over kept rewards** (optionally for one quest): owed credits even
  while the player is offline, items and experience while they are in the world. The response lists
  what was delivered and what remains, and keeps its earlier fields.
- **Quest re-evaluation no longer recurses or runs off-thread.** A gate opened by a reward inside an
  engine pass re-evaluates after that pass instead of recursively; gate, threshold and economy events
  from other threads are moved onto the server thread first.
- **Reward amounts are capped in the data format**: experience and currency at 1,000,000 per reward,
  item rewards at 2,304 (a full inventory). A quest beyond a cap is dropped with a reason in
  `/neroquests reload-check`.
- **Gate rewards respect the gate's own scope and requirements.** A server-scope quest only sets a
  server gate when the gate is declared server-scope and its requirements hold; player and team gates
  are opened per player. An undefined gate id is logged once. `gate` and `reputation` rewards are only
  accepted in quests of the `neroquests` namespace (others are dropped at load). United Frontier no
  longer rewards the `deep_space` gate it already requires, and stays hidden until First Colony.
- **A corrupt quest-progress file is kept and recovered from backup.** NeroQuests now uses Neroland
  Core's saved-data recovery (last-known-good backup) and first copies a damaged file aside as
  `quest_progress.corrupt-<time>`. Erasure, `reset <player>` and retention purges also clear the
  player from the backup at once.
- `/neroquests grant`, `revoke`, `reset` and `export` need permission level 3 and a player or the
  server console; command blocks and functions can no longer run them. A console export no longer
  prints the player's UUID into the log.
- `/neroquests reload-check` reports on the definitions actually in use (the last `/reload`) instead
  of re-reading pack files on its own, and resets the missing-content warnings.
- NeroQuests registers with Neroland Core's player-data erasure right after its config, before
  anything else that could fail during start-up.
- **The quest book, the server and NeroLink agree on quest state.** One shared rule decides completed,
  locked, in progress and available everywhere; each prerequisite is checked in its own scope (a
  player quest can wait on a world milestone), and a started quest whose prerequisite is not complete
  shows as locked. A `quest_complete` objective resolves the quest it names by that quest's own scope
  in the same way.
- **Hidden quests stay hidden.** A quest behind a closed `visible_gate` is no longer sent to that
  player's client at all (nor named in a chapter, a NeroLink prerequisite list or another quest's
  objective, which reads "an undiscovered quest"); opening or closing a gate re-syncs the book.
- Quest progress is sent to clients at most once per player per tick; a burst of shared (server-scope)
  progress no longer sends every player one update per evaluation.
- **Large quest packs sync reliably.** Quest definitions are sent in pages of at most 512 KiB and the
  book updates only once the whole set has arrived; a single definition too large to send is skipped
  with a warning instead of breaking the sync. Malformed sync packets are rejected instead of being
  half-read.
- **Crash reporting is self-contained and sends less.** NeroQuests uses its own Sentry client
  instead of the global one (so it no longer clashes with Neroland Core's or another mod's reporting
  and installs no global crash handler), and never sends exception or log message text — only error
  types and stack frames. PRIVACY.md and the Telemetry wiki page list exactly what is sent.
- Stopping a world drops everything NeroQuests held about it at once, instead of keeping the stopped
  server in memory until the next world started.
- Removed dead code (an unused Gradle file for `common`, unused trigger hooks and accessors) and a
  build comment that described a JEI plugin that does not exist.
- `/neroquests list`, `list <player>`, `reload-check` and `contracts`, and the quest book's fallback
  labels for ids without a display name, are now fully translatable (no hard-coded English words or
  colour codes).
- The NeroEconomy bridge detects the installed NeroEconomy API without reflection.
- **The Space Race no longer shows quests a pack cannot finish.** Each of its quests, and *Alloy
  Ambitions*, stays hidden until the milestone that makes it finishable is open (Industrial Power,
  Reached Orbit, First Colony, or a colony mod's Colony Established), so with only Neroland Core the
  chapter ends after *Launch Materials* instead of showing a permanently stuck quest. The Story
  chapters wiki page no longer claims the whole line is playable without other mods, and documents
  that `gateWritesEnabled=false` hides the Space Race unless another mod opens Industrial Power.
- **Loader metadata is accurate.** Each jar now declares only the Minecraft version it was built for
  (for example `>=26.2 <26.3` / `[26.2,26.3)`), the Fabric manifest requires Neroland Core below 2.0.0
  and Java 25 (it said Java 21 and left Core uncapped), and all three manifests carry a real
  description, the homepage and the issue tracker.
- **Documentation brought up to date.** The README and the wiki home page describe the current beta
  (28 built-in quests, ten objective types, seven reward types, nine loader × version builds,
  Neroland Core 1.15.0) instead of an early skeleton; the Core notes cover the optional NeroEconomy
  dependency and Core's saved-data recovery; the store pages list Minecraft 26.3 and describe the
  stored data accurately (they promised a per-player tracking opt-out that does not exist); the
  `quest_complete` objective page states the scope rule.
- **A crash can no longer pay a credit reward twice.** Each NeroEconomy payout is written, with its
  request key, to a small journal in the world's `data/` folder and forced to disk before the economy is
  asked, and removed once the call has returned. A payout left there by an unclean stop is retried on the
  next start with the same key — the economy answers "already applied" if it went through — or kept as
  owed when still refused.

### Security

- **Hidden quests cannot be probed from the editor.** Naming a quest that is hidden from you (behind a
  closed visibility gate) as a requirement or a `quest_complete` target is refused with the same message
  as an id that does not exist.
- **`manual complete` no longer changes built-in or quest-pack progress for authors.** A quest author may
  tick `manual` objectives of custom quests only; on built-in and quest-pack quests it takes a trusted
  operator (level 3 or the console), counted like `grant`.
- **The custom-quest store holds custom ids only.** Editor content is merged into the quest list only as
  `custom:` ids and never replaces a built-in or quest-pack definition, and a save file edited by hand to
  carry another id does not load it.
- **Editor packets are checked before they are read.** The server re-derives the editor permission and
  takes the rate-limit token *before* it decodes a request's objectives or rewards; past 40 editor
  packets a second a player's requests are dropped unread, at most 200 edits a second are applied
  server-wide, and refusals are answered at most twice a second. A flood from a client that may not edit
  now costs almost nothing.
- **Credits need more than Creative mode.** Creative mode alone still lets a player author, but only an
  operator (`editorMinOpLevel`) or an allow-listed player may set `currency` rewards, change a custom
  quest that pays credits, or tick `manual` objectives with `manual complete`.
- **Daily limits for custom-quest payouts.** New settings `customCurrencyDailyCap` (credits all custom
  quests together may pay per UTC day, default 2000, 0 = no cap) and `customRewardsPerPlayerDaily` (paid
  custom completions per player per UTC day, default 20, 0 = no limit). The per-player tally is held in
  memory only.
- **Loot-table rewards of custom quests are bounded.** Each takes one `customRewardMaxStacks` slot and
  must name a table under the new `customLootTablePrefixes` setting (default `minecraft:chests/`,
  `minecraft:gameplay/fishing`), checked when set and at payout. While escrow mode is on, custom quests
  pay no loot-table rewards, also when saved before escrow was switched on.
- **`custom export` writes an inert template.** Exports go to `neroquests_exports/<UTC date-time>/` in
  the world folder instead of `datapacks/`, so a `/reload` or restart can no longer load them next to the
  originals and pay every reward twice.
- **Datapacks cannot claim NeroQuests' namespace or a sibling's hooks.** `neroquests:` quests and chapters
  load only from NeroQuests' own mod files: a datapack file there is dropped and a datapack copy of a
  built-in quest is ignored (both reported in `reload-check`). `mod_hook` rewards in quests from a
  datapack are dropped.
- **Editor flooding of every player's sync is coalesced.** Definitions re-sync after custom-quest edits at
  most once a second, and a `custom_event` objective's `event_scope` in a custom quest must be 1–64 id-like
  characters.
- **Kept rewards cannot be pushed out by editors.** Custom-quest rewards never evict a player's other kept
  rewards or an author's escrow refund from the 64-entry queue, and `manual complete` on custom quests is
  refused for a player whose queue is full.
- **Escrow of an erased author is discarded**, never handed to whoever edits or deletes the quest.
- **No hidden quest ids in custom quests.** A custom quest that requires, or has a `quest_complete`
  objective for, a quest hidden from a player is not sent to that player. The editor accepts any
  well-formed gate id in a `gate_open` objective, so its answer no longer reveals which hidden gates exist.
- **Text hygiene.** Invisible filler characters (Hangul fillers, the braille blank and similar) and more
  than two combining marks on one character are removed from custom titles, descriptions and labels; a
  title that is blank afterwards is refused.
- **Core currency deposits are journaled** like economy payouts; a deposit interrupted by a crash is not
  repeated (Core's deposit takes no request key) and is counted in the log.
- **The editor lock also covers level-3 players' `custom delete` and `manual complete` on custom quests**
  (level 4 or the console only while locked).
- **`claim_reward` from the companion app always runs on the server thread**, and kept items leave the
  queue before they are handed over (put back if they do not fit), so a claim can never deliver twice.

### Build

- Requires **Neroland Core 1.15.0** (was 1.13.0): its saved-data recovery and the offline gate API
  are used. Every loader's manifest floors at that version and stays below 2.0.0.
- NeroEconomy is a `compileOnly` dependency (`neroeconomy_version=0.3.1-beta.1`), resolved from
  `mavenLocal()` or its GitHub Packages repository when credentials are present. Declared optional in
  every loader's metadata (Fabric `suggests`, `breaks` below 0.3.0-beta.1).
- The Eclipse compiler used by `ecjCheck` is pinned to `3.46.100` instead of the latest release.

## [0.3.0-beta.1] - 2026-09-24

EMI compatibility. No gameplay, id, tag or config change.

### Added

- **EMI support.** NeroQuests adds no recipes of its own, so nothing needed a plugin. The build now
  compiles against the community EMI Unofficial Port (Unstable), the only EMI build for Minecraft 26.x,
  and dev clients load it with `-PwithEmi` (default runs stay JEI-only). EMI stays optional.

## [0.2.0-beta.1] - 2026-09-20

Minecraft **26.3** support, plus the changes previously listed under *Unreleased*.

### Added

- **`neroquests:custom_event`, the seventh objective type** — a quest can now wait on another mod
  reporting that one of its tracked quantities crossed a threshold: a region's pollution, a colony's
  life support, a boss changing phase. The publisher fires a crossing on Neroland Core's
  `ThresholdEvents` bus and NeroQuests listens, so neither mod imports the other and both depend only
  on Core. This closes the last gap in the objective set: `gate_open` already covered *your*
  progress, and this covers *the world's*.
- The objective matches on exactly what a crossing carries and nothing else — `channel`,
  `event_scope` (the crossing's scope key, named so it can never be read as the quest's own `scope`),
  `direction` (`rising` / `falling` / `any`), `min_value` / `max_value` and `count`.
- **Channels follow a `<modid>:<channel>` convention, and that convention is load-bearing.** The
  namespace is how the objective works out whether the publishing mod is installed at all: a channel
  nobody publishes can never fire, so it is treated as missing content and degrades under
  `missingModObjectivePolicy` — `skip` or `autocomplete` — exactly like an unregistered item id or an
  unloaded dimension, instead of blocking the quest forever. A publisher that is installed but
  switched off (NeroColonies' `thresholdEventsEnabled`, Nerotech's `pollutionEventThreshold`) is
  deliberately *not* missing content: the objective waits, because an operator can turn it back on.
- **`audience` decides who a broadcast is credited to, and the default is the safe one.** A crossing
  names a place or a system and never a person — Core's contract, for POPIA/GDPR reasons — so nothing
  in the event says whose quest should move. `audience: world` (the default) moves the quest's
  **shared** counter exactly once per crossing, however many players were online; `audience:
  everyone` is the explicit opt-in that credits every online player working on the quest. Without
  that split, one colony's good news would silently complete a personal quest for a player asleep on
  the other side of the world.
- Shared counters move **once** per crossing even though the trigger fans out over every online
  player: each objective instance is claimed by the first pass that credits it, by identity.
- A `custom_event` left on `audience: world` inside a `scope: player` quest has no shared counter to
  write and could never advance, so `QuestDefinitions` now **drops that quest at load time** with the
  reason named in `/neroquests reload-check`, rather than shipping a counter that never ticks. The
  check runs through a new `ObjectiveSpec.unusableInScope(QuestScope)` seam, so it is a general
  "this objective cannot work here" rule and not a special case for one type.
- `CoreEvents.onThreshold` is now subscribed from `QuestTriggers.init()`, alongside the existing
  progression-gate subscription. Both of Core's buses are **add-only** — there is no way to remove a
  listener — so the only correct lifecycle is one subscription per JVM, which common init gives:
  nothing leaks across an integrated-server world switch and there is nothing to unsubscribe on
  server stop. Per-*server* state is dropped instead, by the existing server-instance check in
  `serverTick`, and the handler does nothing while there is no current server.
- **Three new quests in The Space Race**, branching off *First Colony* and taking the chapter to 10
  (27 across the whole spine): **Breathing Room** (`nerocolonies:oxygen`, `scope: server`), **Full
  Larder** (`nerocolonies:food_stock`, `scope: server`) and **Settled Ground**
  (`nerocolonies:structures` past its third building, `scope: player` with `audience: everyone`).
  They are the `alloy_ambitions` pattern applied to events: an optional branch that fills in when a
  colony mod is present and degrades quietly when it is not, so the spine still plays through on a
  Core-only server.
- Quest-book line for the new type (`gui.neroquests.objective.custom_event`), showing the raw channel
  id — its meaning belongs to the publishing mod, and NeroQuests has no dependency on it to ask for a
  nicer name.

### Documentation

- `wiki/Quest-Format.md` gains a full `custom_event` section: the field table, the
  `<modid>:<channel>` convention, the broadcast-versus-player-scoped semantics, the degradation
  behaviour, and **a table of the six channels that actually exist today** across Nerotech,
  NeroColonies and NeroCreatures — what each scope key and value means, and what `rising` means on
  each (it is *not* a synonym for "good": rising is recovery on `nerocolonies:oxygen` and a
  worsening on `nerotech:pollution`).
- `wiki/Objectives.md` documents the type in full alongside the other six; `wiki/Story-Chapters.md`
  covers the new branch; `USING-CORE.md` moves `event.ThresholdEvents` out of *Deferred* and into the
  consumed-API table.

### Notes

- `ThresholdEvents` shipped in Core **1.7.0**, so the objective itself needed no Core bump; the
  release as a whole requires Core **1.13.0** for the 26.3 port (below).
- Core exposes no `removeCrossingListener`. That is fine for a once-per-JVM subscription, but it does
  mean a listener cannot be withdrawn — worth an upstream look if Core ever grows unloadable modules.
- Runtime verification of the new objective needs a second mod to fire a crossing; it is not covered
  by the compile-verify pass.

### Minecraft 26.3

- **Minecraft 26.3** as a new Stonecutter node on every loader — NeoForge `26.3.0.7-beta`,
  Forge `26.3-66.0.2` and Fabric (fabric-api `0.161.0+26.3`, NeoForm `26.3-1`) — built alongside
  26.1.2 and 26.2, so every release now ships **nine** loader × version jars.
- VS Code run/debug configurations (`.vscode/launch.json`, `.vscode/tasks.json`) gain the three
  26.3 cells; the "Build all" task now builds all nine.
- CI (`multiloader.yml`, `publish.yml`) builds, attaches and publishes the 26.3 jars.
- Requires **Neroland Core 1.13.0** (was `1.9.0`) — the first Core release with a 26.3
  build. The loader range still derives from the pin (`[${nerolandcore_version},2.0)`).
- JEI pins moved to the newest published builds on each Minecraft version: `29.40.0.101` (26.1.2), `30.35.0.223` (26.2) and `31.3.0.18` (26.3). Compile-time API only — JEI remains a soft dependency and the shipped jar gains no hard requirement.

### 26.3 port notes

- 26.3 API differences are handled with Stonecutter blocks: `PoseStack#rotate` (was `mulPose`), the new `Prediction` argument on `drop` / `placeItemBackInInventory`, `setPermanentlyInvulnerable`, and similar renames.
- Build: the shared `common/` Java source is now preprocessed by Stonecutter for every non-active node (`stonecutterProcessCommon`), so common code can carry `//? if >=26.3 {` blocks, and `common/src/main/resources-<mc>` overlay folders are merged over the shared resources for matching nodes (`mergeCommonResources`). The active node still compiles the raw `common/` folder.
- Build plugins aligned with Neroland Core: ModDevGradle `2.0.147` (the older 2.0.141 cannot set up NeoForge 26.3), ForgeGradle `7.0.40`, Stonecutter `0.9.8`.

## [0.1.0-beta.1] - 2026-08-02

Tag `v0.1.0-beta.1`. The first release with gameplay in it: a native quest engine, a datapack
quest format, per-player progress storage, six objective types, five reward types, client sync,
the Quest Book item and its screen, the `/neroquests` admin tree, the NeroLink module and a
24-quest story spine across three chapters. Everything below is compile-verified across all six
cells (`:{fabric,neoforge,forge}:{26.1.2,26.2}:build`); runtime verification is the remaining
stage.

### Added

**Foundation — Core, config, telemetry and the platform seams**

- NeroQuests builds and runs against **Neroland Core 1.9.0**, its only hard dependency and the
  only mod it depends on at all. Every loader manifest declares it required — Forge and NeoForge
  with `ordering = "AFTER"` so Core loads first, Fabric with `>=1.9.0` — and the version floor is
  the **compiled** Core version, so a Core too old to have the APIs this jar was built against is
  refused by the loader instead of failing later with a `NoSuchMethodError`.
- `platform/Services`, `PlatformInfo` and `NetworkPlatform` — NeroQuests' own seams, one
  implementation per loader behind `META-INF/services`. `NetworkPlatform` is deliberately **not**
  Core's: Core drains its payload lists during its own bootstrap (on Forge the channel is
  `build()`-sealed inside Core's constructor), so a downstream registration on Core's channel
  would be silently dropped.
- `config/neroquests.properties`, built on Core's config framework and hot-reloadable with
  `/neroland config reload`. Four keys: `gateWritesEnabled` (whether reward payouts write Core
  progression gates at all), `missingModObjectivePolicy` (`skip` or `autocomplete` for objectives
  naming content from an absent mod), `questDataRetentionDays` and `telemetryEnabled`. The
  gameplay keys are server-authoritative; **`telemetryEnabled` deliberately is not** — crash
  reporting opt-out is a per-client choice a server must never force.
- Opt-out, NeroQuests-only Sentry crash reporting (EU ingest): `sendDefaultPii=false`, no host or
  server name, no user identity, no player names or UUIDs, no world or quest-progress data,
  OS-account names scrubbed from file paths, an event dropped unless its stack trace touches
  `za.co.neroland.neroquests`, per-session de-duplication, a hard cap of 10 events per session
  and at most 300 mod ids attached as context. Development runs report too, tagged
  `environment=development` so they stay out of release metrics.

**The quest data model — datapack-driven**

- `Quest` is an immutable record with a codec, loaded one JSON per quest from
  `data/<namespace>/neroquests/quests/**.json`; the id is the file's namespace plus its path
  without the extension, so a pack adds, overrides or removes a quest simply by shipping the same
  id. Fields: `title`, `description`, `icon`, `prerequisites`, `objectives`, `rewards`, `scope`
  and an optional `visible_gate` that keeps a quest hidden until a Core gate opens.
- `Chapter` definitions load the same way from `.../neroquests/chapters/**.json`, each carrying a
  title key, an icon and its quests with **abstract grid coordinates** (`x` / `y`), not pixels —
  the book turns them into a layout, so a pack author never has to think in screen space.
- `QuestScope` is `player` or `server`: a player quest is tracked and completed independently by
  everyone; a server quest is one shared instance the first finisher closes for the whole world.
  It mirrors Core's `GateScope` so scope reads the same way in both mods' JSON.
- `ObjectiveTypes` and `RewardTypes` are plain `ConcurrentHashMap` registries rather than
  Minecraft registries — the same pattern Core uses for `NeroLinkRegistry` — because type ids are
  pure code contracts that must resolve before any datapack load, on every loader, with no
  registry-freeze timing games. An add-on registers its own types the same way.
- **Bad content is never fatal.** An unregistered objective or reward type decodes to an inert
  `UnknownObjective` / `UnknownReward` rather than throwing, so the loader can drop exactly the
  offending quest with a precise warning and leave the rest of the pack loaded. Malformed JSON,
  dangling prerequisites, prerequisite cycles, duplicate ids and quests with no objectives are all
  logged against their resource id and dropped, and are collected as `ValidationIssue`s so
  `/neroquests reload-check` can show an operator what a pack got wrong without making them read
  the server log.
- `QuestDefinitions` reads lazily from the running server's `ResourceManager` and caches, following
  Core's `GateDefinitions` — and goes one step further by **surviving `/reload` in pure common
  code**: the cache is keyed on the `ResourceManager` _instance_, which `reloadResources` replaces
  wholesale, so a reload is detected by an identity comparison with no per-loader reload-listener
  API to register three different ways. A `generation()` counter lets anything derived from the
  definitions know when to rebuild. Re-reading never touches stored progress.

**Progress storage and privacy**

- `QuestProgressState` — one `SavedData` store (`neroquests:quest_progress`) on the overworld, in
  two sections mirroring `QuestScope`: player rows (`UUID → quest id → QuestProgress`, plus one
  last-updated stamp per player) and server rows (`quest id → QuestProgress`), the latter holding
  no UUIDs at all.
- **Every accessor goes through `data/SavedDataRecovery`.** Vanilla's `computeIfAbsent` reads the
  `.dat` on first access and lets a corrupt or truncated file propagate unchecked; since progress
  is fetched from tick and command paths, one bad file would crash the server repeatedly. The
  guard substitutes a fresh empty store, installs it in the storage cache so the bad file is not
  re-read, and marks it dirty so a clean file is written at the next save — degraded but playable
  instead of unloadable. This is the minimal port of Nerospace's version; NeroQuests keeps no
  side-car backups, so a recovery starts empty. The failure is logged with the saved-data name and
  dimension key only and reported as a handled event through the scrubbed, opt-out telemetry pipe.
- Player rows hold **only** quest ids, integer objective counters and epoch-millis timestamps,
  keyed by the player's existing Minecraft game UUID. No names, IPs, chat or coordinates.

**Objectives — six types**

- `neroquests:collect_item` and `neroquests:craft_item` take an item id **or an item tag** plus a
  count; `neroquests:kill_entity` takes an entity id or tag; `neroquests:reach_dimension` takes a
  dimension id; `neroquests:gate_open` waits on a Neroland Core progression gate; and
  `neroquests:quest_complete` chains one quest onto another. That covers gather, make, fight,
  travel, ecosystem progression and chaining, which is the complete set the engine needs.
- `neroquests:gate_open` is what makes a quest react to **another mod with zero coupling**:
  Nerospace opening `nerolandcore:reached_orbit` completes an objective here, and neither mod
  imports the other — both depend only on Core.
- An objective naming content from an absent mod (unknown id, empty tag) is handled by
  `missingModObjectivePolicy` and warns **once** per definition generation through
  `MissingContent`, rather than once per evaluation.

**Rewards — five types**

- `neroquests:item`, `neroquests:xp`, `neroquests:gate`, `neroquests:currency` and
  `neroquests:reputation`. Rewards fire automatically when a quest completes, in the order the
  file lists them, each inside its own try/catch — the completion is already written by the time
  payout runs, so a reward that throws can never take the completion or the other rewards with it.
  Failures are logged by quest id and reward type only.
- **The two economy payouts degrade rather than lie.** Core defines the contracts and a sibling
  mod supplies the store, so `currency` checks `CurrencyApi.hasRealProvider()` and `reputation`
  checks `ReputationApi.hasRealProvider()`; with only Core's volatile in-memory fallback present
  they log once at debug and grant nothing. The quest still completes and its other rewards still
  pay out. `currency` defaults to `nerolandcore:credits`; `reputation`'s amount is a signed delta,
  because a quest that sides with one faction may legitimately cost you standing with its rival.
- Currency and reputation are UUID-keyed and land whether or not the recipient is online; items,
  experience, the completion chat line and player-scope gate writes need a live player and are
  skipped with a debug line when there is none — reachable only for a `scope: server` quest whose
  triggering player logged off between trigger and payout. `gate` writes obey `gateWritesEnabled`.

**The engine and its triggers**

- `QuestTriggers` is the one loader-agnostic front door: every "something happened" funnels through
  a static method there, so `QuestEngine` never sees a loader type.
- **Progression gates need no per-loader wiring at all** — `CoreEvents.onProgression` is plain
  server-side Java, so one subscription in common init covers all three loaders.
- **Crafting is one shared vanilla mixin**, `ItemStackMixin` on `ItemStack#onCraftedBy`, rather
  than three loader subscriptions. That method is vanilla's single choke point for "this player
  took this many of this item out of a result slot" — crafting grid, furnace output, stonecutter,
  smithing table and villager trade all route through it with the exact count — so one hook is less
  code, identical on every loader, impossible to double-count, and it covers Fabric, which ships no
  crafting event at all. The loader modules deliberately register no craft event.
- **Kills, server tick and player join are per-loader**, because no vanilla seam credits a kill or
  ticks the server without one; each loader entry point registers its own (NeoForge/Forge
  `LivingDeathEvent` / `ServerTickEvent.Post` / `PlayerEvent.PlayerLoggedInEvent`, Fabric
  `ServerLivingEntityEvents.AFTER_DEATH` / `ServerTickEvents.END_SERVER_TICK` /
  `ServerPlayConnectionEvents.JOIN`). A kill credits the direct attacker if that is a player, and
  otherwise whoever the game credits — which covers arrows, pets and other indirect kills.
- **Dimensions and inventories are measured, not evented.** A 1 Hz sweep (20 ticks) re-measures
  every online player and does nothing at all when no quests are loaded. Measuring is idempotent,
  so the interval is a latency knob and not a correctness one — and it keeps behaviour identical on
  all three loaders, which a per-loader "changed world" event would not.

**Client sync**

- `QuestNetwork` on NeroQuests' own channel: a declare-once payload registry (type + stream codec +
  client handler) that each loader iterates and wires to its own API — NeoForge's
  `PayloadRegistrar`, Forge's `ChannelBuilder`, Fabric's `PayloadTypeRegistry` +
  `ClientPlayNetworking`. Two payloads, `QuestDefinitionsPayload` and `QuestProgressPayload`.
- **Server to client only.** The server is authoritative for every quest decision and the client
  renders what it is told, so there is nothing for a client to send; the serverbound half of the
  seam exists and follows the same declare-once pattern for later interactions.
- `QuestSync` is the single push point, fired at three moments: on join, after a datapack reload
  (both halves may have changed meaning), and at the end of an evaluation pass that actually
  mutated something. The definition snapshot is expensive and identical for everyone, so it is
  cached against `QuestDefinitions.generation()`; progress snapshots are per-player and built
  fresh.
- **A progress payload is only ever addressed to the player whose rows it contains.** A
  `scope: server` change fans out one individually built snapshot per player, each carrying that
  player's own rows plus the identifier-free shared section — never another player's progress.
- `ClientQuestDefinitions` and `ClientQuestProgress` are immutable client mirrors holding no
  client-only imports, so the payload classes are safe to load on a dedicated server, where the
  handlers are registered as types but never invoked.

**The Quest Book**

- `neroquests:quest_book`, a single-stack item that opens the book screen when used. It joins
  **Core's shared creative tab** (NeroQuests has no tab of its own) and Core's
  `neroland:highlight/tools` item tag, and ships its own item texture.
- A key binding as well — **G** by default (`key.neroquests.open_quest_book`), in a NeroQuests
  category registered once from the binding class's static initialiser, which is what guarantees
  exactly one `KeyMapping.Category.register` call per JVM on every loader.
- The screen is chapter tabs down the left, a pannable quest graph on the right and a detail page
  for whichever quest you click, with locked / available / complete states read from the mirrors.
- **It is a pure view.** Every value comes from the two client mirrors the server already pushed
  plus Core's `ClientGates`; opening the book sends nothing, completes nothing and grants nothing,
  and clicking a node only changes what the screen draws.
- **It needs no GUI artwork.** Everything is drawn with `GuiGraphicsExtractor` primitives —
  rectangles, text and item icons — so no sheet exists to break against a resource pack.

**Commands and the privacy surface**

- One `/neroquests` tree, built in shared code and registered identically on all three loaders:
  `grant`, `revoke`, `reset`, `list`, `reload-check` and `export`. Everything is
  server-authoritative and gated at permission level 2 (`Commands.LEVEL_GAMEMASTERS`), the same
  level as `/neroland`.
- **`export` is the data-access path**, returning one player's own rows as JSON. Output goes to the
  invoker alone.
- **`<player>` is an online player's name or a raw UUID, never a profile-cache lookup** — the same
  shape Core's `/neroland data erase <uuid>` takes. The privacy commands have to reach offline
  players, and turning an offline name into a UUID means driving a name/UUID correlation lookup
  from user input. Quest ids are plain strings with live suggestions rather than a registry
  argument type (a quest id is a datapack id, not a registry entry), and an id with no namespace is
  read as `neroquests:`, mirroring Core's `parseGateId`.
- `reload-check` reports what survived the last definition load and lists every dropped entry with
  its reason.

**The NeroLink module**

- `link/QuestLinkModule` registers three surfaces with Core's link registry, **last** in common init
  so its completion listener runs behind reward execution — a companion client is never told about
  a completion before its payout was attempted. Pure server-side Java against Core's API: no loader
  wiring, no networking, no HTTP. With no bridge mod installed it costs one registry entry and a
  listener.
- Read: the `quests` and `chapters` sections, each scoped to the requesting UUID's own progress
  plus identifier-free shared world progress. Quests behind an unopened `visible_gate` are filtered
  out server-side, exactly as they are in game.
- Write: one action, `claim_reward`, which in this version **pays out nothing and says so** —
  rewards already fire automatically on completion, and claiming again must never double-pay. It
  exists so a companion client has a stable id to code against from day one; a "claim" button
  written today keeps working unchanged when the deferred-reward queue lands. Validation is
  server-authoritative and a hidden quest answers exactly like a quest that does not exist, so its
  existence cannot be probed.
- Live: two topics, `quest_completed` and `progress`, on Core's shared event bus.
- Snapshot **schema version 1**, bumped on any change to a section's shape so a client can tell what
  it is parsing.

**Story content — 24 quests in 3 chapters**

- **Groundwork (10)** — `first_tools`, `first_shelter`, `coal_and_torches`, `pest_control`,
  `iron_age`, `ironclad`, `diamond_standard`, `redstone_awakening`, `moving_parts`,
  `breaking_ground`.
- **Industrial (7)** — `forge_ahead`, `bulk_smelting`, `pressed_and_powdered`, `machine_shop`,
  `alloy_ambitions`, `power_up`, `age_of_industry`.
- **Space Race (7)** — `eyes_on_the_sky`, `launch_materials`, `reach_for_orbit`, `green_horizon`,
  `first_colony`, `deep_space`, `united_frontier`.
- Every objective and icon uses **vanilla ids or vanilla tags**, so no quest can dangle on a mod
  that is not installed; the ecosystem is reached through `gate_open` objectives on Core gates
  instead. Reward payouts are xp, vanilla items and credits, so the spine plays through with Core
  alone and gains its economy payouts the moment NeroEconomy registers a provider.
- All titles and descriptions are translation keys, shipped in `en_us.json`.

**Documentation**

- `PRIVACY.md` and a full `wiki/`: `Home`, `Quest-Format`, `Objectives`, `Rewards`,
  `Story-Chapters`, `Quest-Book`, `Sync`, `Commands`, `Data-Storage`, `Link-Module` and
  `Telemetry`.

### Privacy

- The per-player data-erasure hook is registered **early** in common init, ahead of the store it
  purges: `QuestData` hands Core's `PlayerDataErasure` a callback that drops every quest row and the
  retention stamp held for that UUID, so one POPIA/GDPR request purges a player across every Nero
  mod at once. Shared `scope: server` progress is untouched — it belongs to the world and holds no
  identifiers.
- Retention: with `questDataRetentionDays` above zero, rows whose last-updated stamp is older are
  pruned on first access per server session. **Only counts are logged, never identity** — the same
  rule erasure follows.
- Nothing in the link module, the command output, the sync payloads or the crash reports carries
  another player's UUID, name or position.

### Notes

- **Runtime verification is still outstanding.** The release is compile-verified on all six cells;
  it has not yet been played through end to end.
- **`neroquests:custom_event` does not exist yet.** Core's `ThresholdEvents` bus is the designed
  coupling point for it — NeroColonies already publishes on `nerocolonies:food_stock`,
  `nerocolonies:oxygen`, `nerocolonies:morale` and `nerocolonies:structures` — but with no objective
  type to feed, `CoreEvents.onThreshold` is left unsubscribed rather than registered as a no-op
  listener. See the TODO on `QuestTriggers.init()`.
- **There is no deferred-reward queue.** Rewards are granted at the moment of completion; a
  player-bound reward with no live player to give it to is skipped rather than parked. The
  `claim_reward` link action is the seam that will hand parked rewards over when the queue lands.
- `QuestTriggers.dimensionEntered` is part of the facade but nothing calls it today —
  `reach_dimension` is measured by the sweep, which registers arrival within a second on every
  loader with no per-loader event to keep in step. It stays because it is the correct hook for a
  teleport command or a rocket landing that wants the change reflected immediately.
- The Fabric access widener ships empty: nothing in NeroQuests needs widened access yet.
- NeroQuests registers **no blocks and no machines** — one item and one screen. The give-only
  `sentry_test` end-to-end telemetry check other Nero mods carry therefore has nowhere to live and
  arrives with the first content registry.

## [0.0.1-alpha.1] - 2026-08-02

Tag `v0.0.1-alpha.1`, an interim tag cut part-way through the same day's work: the multiloader
skeleton (the Stonecutter build across `{fabric,neoforge,forge}` x `{26.1.2,26.2}`, CI, the Core
dependency through GitHub Packages, the publishing and wiki workflows, the store listings) plus the
first half of 0.1.0 — the config schema, the telemetry pipeline, the platform seams, the quest and
chapter data model and the progress store. It was never published; its contents are folded into the
0.1.0-beta.1 entry above, which is the first release with a playable engine on top of them.
