# OrthodoxCraft

Paper plugin (Minecraft 26.3, Java 25) for an Orthodox Christian Discord's server: virtue score, fasting calendar, prayer, confession, Paschal greeting. **Server-side only**: players use vanilla clients. Anything that would need a client mod gets flagged, not built. Custom visuals and sounds go through a server resource pack (planned; sounds are already configurable).

## Commands

- `./gradlew build`: compile (warnings are errors), format check, tests, jar in `build/libs/`
- `./gradlew spotlessApply`: format everything
- `./gradlew runServer`: local Paper 26.3 test server in `run/`
- `./gradlew installGitHooks`: once per clone
- `cd wiki && npm ci && npm test && npm run build`; `npm run dev` for a live preview

## Layout

`src/main/java/com/orthodoxcraft/`, one package per feature. The root package holds `OrthodoxCraft` (wiring) and `Settings`: parsed config.yml (zone, feature toggles, cooldowns) aggregating one record per feature (`settings.virtue()`, `.fasting()`, `.chat()`, `.devotion()`, `.sounds()`). Features read the root `Settings`.

| Package | Holds |
|---|---|
| `core` | `ConfigReader` (validated reads), `ConfigUpgrade` (missing keys, `config-version`), `Cooldown` + `Cooldowns` (PDC), `Messages` (messages.yml), `Cue` + `Sounds` + `SoundSettings` (config `sounds:`), `Feature` toggles, `Durations`, `/oc` (`AdminCommand`; features register `AdminSubcommand`s in `OrthodoxCraft`). Never refers to another `com.orthodoxcraft` package, root included (`CoreBoundaryTest`). |
| `calendar` | `OrthodoxCalendar` (pure), `FeastEvents` (the feast-events rule and raised cap), `DayRollover`, `FeastAnnouncer`, `CalendarJoinListener`, `CalendarView` → `ChatCalendarView`, `/fast` |
| `virtue` | `VirtueRules` + `VirtueBalance` + `Leaderboard` (pure), `Deed`, `Title`, `VirtueSettings`, `VirtueService`, `VirtueStore` → `PdcVirtueStore`, `ScoreIndex` → `YamlScoreIndex` (scores.yml: names and last scores for `/virtue top` and offline lookups), effects, `VirtueView`, `VirtueDisplay` → `TabVirtueDisplay` (tab list) with `HudMode` + `HudRenderer` (`SidebarHud`, `BossBarHud`), `/virtue`, `SinListener` |
| `devotion` | `DevotionService` (pray/confess, sealed results), `DevotionSettings`, `DevotionView` → `ChatDevotionView`, `/pray`, `/confess`, `Priests` + `PriestListener` + `PriestSubcommand` (`/oc priest`), alms |
| `fasting` | `FastRules` (pure), `FastingSettings`, `FastingListener` (breaking-the-fast penalty) |
| `chat` | `ChatSettings`, profanity, Paschal greeting |
| `integrations` | optional hooks: PlaceholderAPI (`PlaceholderHook` is the only class importing it; values in `PlaceholderValues`) |

## Code rules

- Config: see Extending. Never call `getConfig()` from features; read the root `Settings`.
- Persisted keys are never renamed: PDC names, `Cooldown`/`Deed`/`HudMode` keys, `Cue` keys (config). Players' data or servers' config would silently reset.
- Enum-to-key conversions and case-folding use `Locale.ROOT`.
- **All player-facing text goes in `messages.yml`**, never inline in Java. Use `Messages.arg` for values; it doesn't parse tags.
- New deeds, cooldowns and sound cues are enum constants (`Deed`, `Cooldown`, `Cue`), not strings.
- Every feature checks its `Feature` toggle.
- Observers use `@EventHandler(priority = MONITOR, ignoreCancelled = true)`; listeners that change an event use a lower priority. Deliberate exception: `PriestListener` runs at `LOWEST` and ignores cancellation, so spawn protection can't block clicks on our own NPCs.
- Async events (chat) never touch player state directly; hop to the main thread with `runTask` and re-check `isOnline()`. PlaceholderAPI may call off-thread: read only what the main thread published.
- Pin every dependency in `gradle/libs.versions.toml`. Tests use the Paper build MockBukkit targets (`paper-test`).
- CI: third-party actions are pinned to a commit SHA with a `# vX.Y.Z` comment; `actions/*` use major tags. Dependabot (`.github/dependabot.yml`) bumps actions, npm and Gradle weekly.

## Architecture: server authoritative, views swappable

The Paper server owns all rules and state. A client mod, if ever added, is optional and only a richer view; it never owns logic.

- **Rules are plain Java.** Scoring, calendar, eligibility, thresholds: no `org.bukkit`, `io.papermc` or `net.kyori` imports. They take values (scores, dates, UUIDs), not `Player`. Test them with plain JUnit.
- **Paper glue is thin.** Services, listeners and commands load state, call the rules, save, and hand the result to a view.
- **Take only what you use.** Classes get the services and `Supplier`s they need (`this::settings`, `this::calendar`), not the plugin. Call the Supplier per event; never store its value (`/oc reload` replaces it). `Messages` and `Sounds` are safe to hold: reload updates them in place. Listeners and commands that still take `OrthodoxCraft` are legacy; convert them when you touch them.
- **One clock.** Take a `java.time.Clock`; never `System.currentTimeMillis()`, `Instant.now()` or `LocalDate.now()`.
- **Output goes through a view interface per feature** (`VirtueView`, `CalendarView`, `DevotionView`). Rules and services never send chat, titles or sounds. A dialog, HUD or client-mod view is another implementation.
- **Player actions are service methods that return a sealed result** (`DevotionService.confess` → `ConfessResult`). Commands, NPC clicks and dialog buttons call the same method and render the result their own way.
- **State crosses boundaries as records** (`VirtueSnapshot`, `DeedOutcome`).
- Don't build a client channel or mod until a feature needs it.

## Extending

- **Config key**: field in the feature's settings record (cross-cutting: root `Settings`), read via `ConfigReader` so bad input warns; add it to `config.yml` with a comment; code default equals config.yml (`SettingsTest`). Raise `config-version` and `ConfigUpgrade.CURRENT_VERSION`. Add its meaning in `wiki/src/content/admin.tsx` (the wiki build fails without it).
- **Sound cue**: `Cue` constant with its config key (literal, never renamed) and defaults, entry under `sounds:` in config.yml, wiki meaning; play via `Sounds` from a view. Raise `config-version` and `ConfigUpgrade.CURRENT_VERSION`.
- **Placeholder**: constant in `PlaceholderValues.Placeholder`; thread-safe reads only; regenerate wiki data; wiki meaning in `admin.tsx`.
- **HUD mode**: `HudMode` constant, a `HudRenderer` wired in `TabVirtueDisplay`, a `virtue.hud-<key>` message. Usage text picks it up via `<modes>`; add its `/virtue hud <key>` row in `wiki/src/data/commands.ts`.
- **Admin subcommand**: implement `AdminSubcommand` in the feature package; register it in `OrthodoxCraft` (core never imports features). Add its usage to `wiki/src/data/commands.ts` and the expected list in `wiki/test/data.test.ts`.
- **Message placeholder rename**: pass both the new and the old name forever; servers' messages.yml never updates. Note it in the changelog.
- Never rename persisted keys (above).

## Tests

- JUnit table tests for pure logic; MockBukkit for anything touching Bukkit.
- Every bug fix comes with a test that fails without the fix.
- Calendar changes: add rows to `OrthodoxCalendarTest`, verified against GOARCH, and regenerate the wiki data (see Wiki). `GoarchFastingTest` checks every day in `src/test/resources/goarch/fasting.tsv`, scraped from the GOARCH chapel calendar; extend it with new years, never edit rows by hand.
- Plugin-level MockBukkit tests whose outcome depends on the date pin it with `new MutableClock(...).useIn(plugin)`, never the real date. Capture log warnings with `CapturedLog`.
- Constants the wiki shows are public and referenced directly by `GeneratedWikiDataTest`; config validation bounds go in its `ranges`.

## Content and tone

- Reverent, lightly humorous; it's a game, not a catechism. Joke about players, never about the faith.
- Greek Orthodox usage: Pascha, Theotokos, analogion, Christ is Risen / Truly He is Risen. Don't call the prayer "the Jesus Prayer"; show its words or say "pray".
- The plugin never claims to perform a sacrament or grant absolution. Confession in-game is a reminder, not the real thing.
- **Accuracy check required** for liturgical, calendar or theological content. Use a source from `docs/REFERENCES.md`; GOARCH is definitive. Cite it as `// src: <id>` in code and `Source: <id>` (comma-separated for several) in the commit message. `ReferencesTest` checks cited IDs exist. New source: add it to REFERENCES.md first; never mark one `read` without reading it. Never rely on Wikipedia, blogs or memory.
- `.githooks/commit-msg` requires `Source:` with known IDs when a commit touches: `calendar/`, `fasting/`, `chat/PaschalGreeting.java`; `wiki/src/data/{calendar,fasting,pascha}.ts`, `wiki/src/content/calendar.tsx`, `wiki/src/data/generated/calendar.json`; messages.yml sections `pray`, `fast`, `period`, `feast`, `fast-command`, `feast-events`, `join`; config.yml `fasting-foods`. A commit that touches those paths without changing liturgical content (rename, signature change) uses `Source: none (<reason>)`; never cite a source you didn't use. CI runs the hook on every PR commit.
- Player-facing text and wiki copy are terse. State facts; don't explain the obvious.

## Definition of done

1. `./gradlew build` passes (format, `-Werror`, tests).
2. Wiki updated in `wiki/src/`: affected pages in `content/`; items added to the `Unreleased` entry at the top of `data/changelog.ts` (create it if missing; include upgrade notes such as renamed message placeholders); roadmap shipped/planned/known issues. `cd wiki && npm test && npm run build` passes.
3. Conventional Commit: `type(scope)!: subject`, types `feat fix docs chore refactor test build ci perf style`; `!` marks a breaking change.

## Releases

SemVer from git tags. `main` must always build; work on `feat/<name>` or `fix/<name>` branches. `feat` bumps minor, `fix` patch.

1. In `wiki/src/data/changelog.ts`, rename `Unreleased` to `X.Y.Z` and add today's date. Commit.
2. `git tag vX.Y.Z && git push origin vX.Y.Z` (that one tag, not `--tags`).

`release.yml` fails unless a changelog entry matches the tag, builds the notes from it, and marks only the highest tag Latest (backports like v0.4.1 work). Untagged builds are `X.Y.(Z+1)-dev`.

## Deploying (production)

The Apex server is production. Committing, pushing and releasing on GitHub are free; deploying is not.

- `deploy.yml` uploads a release jar to the server over FTP (GitHub environment `apex`: variable `FTP_HOST`, secrets `FTP_USER`, `FTP_PASSWORD`). It runs **only by hand** from the Actions tab; never call it from another workflow or trigger it on release, push or schedule.
- **Claude never deploys or touches the server's FTP** (running the workflow, `gh workflow run deploy.yml`, curl/FTP to the host, retries) without the owner's explicit go-ahead for that specific deploy, in chat, naming the tag. Approval for one deploy doesn't carry to the next, and a failed deploy is reported, not retried.
- Before asking for that go-ahead: the tag is released, its changes were tested on the local server (`run/`, `run/TESTING.md` checklist) or reviewed, and the changelog entry lists anything server owners must do.
- The jar lands in `plugins/update/` (first deploy: `plugins/`), so it takes effect on the owner's next restart.

## Wiki

React + Vite in `wiki/`, rendered at build time to static HTML + CSS (no client JS). Deploys to GitHub Pages on every push to `main` touching `wiki/` or `src/main/resources/`, and weekly (keeps computed Pascha dates current). PRs build and test only.

- `wiki/src/kit/`: reusable components and `wiki.css`; imports nothing from `data/` or `content/`. Change chrome or styling here, never in a page.
- `wiki/src/content/`: one file per page, content only. Register new pages in `registry.ts`.
- `wiki/src/data/`: changelog, commands, roadmap, Pascha computus, and build-time imports of the plugin YAML. Render facts from these; never retype them.
- `wiki/src/data/generated/*.json`: calendar and Java constants, written by `GeneratedWikiDataTest` (which fails when they're stale). Regenerate: `./gradlew test --tests com.orthodoxcraft.GeneratedWikiDataTest -Pregenerate`. Calendar changes regenerate and commit `calendar.json` with `Source:`. A Java constant the wiki shows goes in the export, never retyped in TS (build values like `JAVA_VERSION` in `constants.ts` are the exception).
