# OrthodoxCraft

Paper plugin (Minecraft 26.3, Java 25) for an Orthodox Christian Discord's server: virtue score, fasting calendar, prayer, confession, Paschal greeting. **Server-side only**: players use vanilla clients. Anything that would need a client mod gets flagged, not built. Custom visuals go through a server resource pack (planned).

## Commands

- `./gradlew build`: compile (warnings are errors), format check, tests, jar in `build/libs/`
- `./gradlew spotlessApply`: format everything
- `./gradlew runServer`: local Paper 26.3 test server in `run/`
- `./gradlew installGitHooks`: once per clone

## Layout

`src/main/java/com/orthodoxcraft/`, one package per feature. The root package holds `OrthodoxCraft` and `Settings` (parsed config.yml: zone, feature toggles, cooldowns, and one record per feature, e.g. `settings.virtue()`).

| Package | Holds |
|---|---|
| `core` | `ConfigReader` (validated config reads), `ConfigUpgrade` (missing-key and `config-version` warnings), `Cooldown` + `Cooldowns` (PDC), `Messages` (messages.yml), `Sounds` + `Cue` (config `sounds:`), `Feature` toggles, `/oc` (features add `AdminSubcommand`s from `OrthodoxCraft`). Never imports feature packages. |
| `calendar` | `OrthodoxCalendar` (pure Java), `/fast`, `FeastEvents` (the feast-events rule), join and feast announcements via `CalendarView` |
| `virtue` | `VirtueRules` + `VirtueBalance` (pure: range, daily cap, confession), `Deed`, `VirtueSettings`, `VirtueService`, `VirtueStore` (PDC now), title effects, `VirtueDisplay` (tab list, sidebar, boss bar), `/virtue`, kill sins |
| `devotion` | `DevotionService` (pray/confess actions), `/pray`, `/confess`, alms |
| `fasting` | `FastRules` (pure), breaking-the-fast penalty |
| `chat` | profanity, Paschal greeting |
| `integrations` | optional hooks into other plugins: PlaceholderAPI (`PlaceholderHook` is the only class importing it) |

## Code rules

- New config keys go in the feature's settings record (`VirtueSettings`, `FastingSettings`, `ChatSettings`, `DevotionSettings`; cross-cutting ones in `Settings`), read through `ConfigReader` so bad input warns, and in `config.yml` with a comment. The code default must equal config.yml (`SettingsTest` checks). Adding, renaming or removing a key raises `config-version` and `ConfigUpgrade.CURRENT_VERSION`. Never call `getConfig()` from features.
- Persisted keys (PDC names such as `cooldown-<key>`, enum `key()`s) are never renamed; players' saved data would reset.
- Enum-to-key conversions and case-folding use `Locale.ROOT`.
- **All player-facing text goes in `messages.yml`**, never inline in Java. Use `Messages.arg` for values; it doesn't parse tags.
- New deeds and cooldowns are enum constants in `Deed` / `Cooldown`, not strings.
- Read `plugin.settings()` / `plugin.calendar()` per event; don't cache them (they're replaced by `/oc reload`).
- Every feature checks its `Feature` toggle.
- Observers use `@EventHandler(priority = MONITOR, ignoreCancelled = true)`. Listeners that change an event use a lower priority.
- Async events (chat) never touch player state directly; hop to the main thread with `runTask` and re-check `isOnline()`.
- Pin every dependency in `gradle/libs.versions.toml`. Tests use the Paper build MockBukkit targets (`paper-test`).

## Architecture: server authoritative, views swappable

The Paper server owns all rules and state. A client mod, if ever added, is optional and only a richer view; it never owns logic. Keep that cheap to add:

- **Rules are plain Java.** Scoring, calendar, eligibility, thresholds: no `org.bukkit`, `io.papermc` or `net.kyori` imports. They take values (scores, dates, UUIDs), not `Player`. Example: `VirtueRules`, `OrthodoxCalendar`. Test them with plain JUnit, no MockBukkit.
- **Paper glue is thin.** Services, listeners and commands load state, call the rules, save, and hand the result to a view. Example: `VirtueService`.
- **Take only what you use.** New classes get the services and `Supplier`s they need (`this::settings`), not the whole plugin. `Messages` and `Sounds` are safe to hold: reload updates them in place.
- **Output goes through a view interface per feature** (`VirtueView` → `ChatVirtueView`). Rules and services never send chat, titles or sounds directly in new code. A dialog, HUD or client-mod view is another implementation.
- **Player actions are service methods that return a sealed result** (`DevotionService.confess` → `ConfessResult`). Commands, NPC clicks and dialog buttons all call the same method and render the result their own way; none re-implements the checks.
- **One clock.** Read time from `plugin.clock()`, never `System.currentTimeMillis()` or `LocalDate.now()`.
- **State crosses boundaries as records** (`VirtueSnapshot`, `DeedOutcome`). These are what a client channel would send later.
- Don't build a client channel or mod until a feature needs it.

## Tests

- JUnit table tests for pure logic (calendar, greeting matcher); MockBukkit for anything touching Bukkit.
- Every bug fix comes with a test that fails without the fix.
- Calendar changes: add rows to `OrthodoxCalendarTest` and verify them against the GOARCH calendar.

## Content and tone

- Reverent, lightly humorous; it's a game, not a catechism. Joke about players, never about the faith.
- Greek Orthodox usage: Pascha, Theotokos, analogion, Christ is Risen / Truly He is Risen. Don't call the prayer "the Jesus Prayer"; show its words or say "pray".
- The plugin never claims to perform a sacrament or grant absolution. Confession in-game is a reminder, not the real thing.
- **Accuracy check required** for any change to liturgical, calendar or theological content. Use a source from `docs/REFERENCES.md`; GOARCH is definitive. Cite it as `// src: <id>` in code and as `Source: <id>` in the commit message; the commit-msg hook requires this for `calendar/` changes, and `ReferencesTest` checks that the IDs exist. To use a new source, add it to REFERENCES.md first. Never rely on Wikipedia, blogs or memory.
- Player-facing text and wiki copy are terse. State facts; don't explain the obvious.

## Definition of done

1. `./gradlew build` passes (format, `-Werror`, tests).
2. Wiki updated in `wiki/src/`: affected pages in `content/`, and a new entry in `data/changelog.ts` (it sets the displayed version). Plus roadmap shipped/planned/known issues. `cd wiki && npm test && npm run build` passes.
3. Conventional Commit message: `feat|fix|docs|chore|refactor|test|build|ci(scope): subject`.

## Releases

SemVer from git tags: `git tag v0.3.0 && git push --tags` builds and publishes a GitHub Release. Untagged builds are `X.Y.Z-dev`. `feat` bumps minor, `fix` bumps patch. `main` must always build; work on `feat/<name>` or `fix/<name>` branches.

## Wiki

React + Vite in `wiki/`, rendered at build time to static HTML + CSS (no client JS). Deploys to GitHub Pages on every push to `main` touching `wiki/` or `src/main/resources/`, and weekly (keeps computed Pascha dates current). PRs build and test only.

- `wiki/src/kit/`: reusable components and `wiki.css`. Change chrome or styling here, never in a page.
- `wiki/src/content/`: one file per page, content only, composed from kit components. Register new pages in `registry.ts`.
- `wiki/src/data/`: changelog, commands, roadmap, Pascha computus, build constants, and build-time imports of the plugin YAML. Render facts from these; don't retype them.
