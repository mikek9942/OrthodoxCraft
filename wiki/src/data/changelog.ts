// Release notes, newest first. The newest released entry sets the plugin version shown across the wiki.
// Work merged but not yet tagged goes in one entry at the top with version: UNRELEASED and no date.
// Items use inline markup: `code` and [label](href).

export const UNRELEASED = 'Unreleased';

export type ChangelogEntry =
  | {
      /** SemVer without the v, e.g. 0.5.0; a vX.Y.Z tag must match the newest one. */
      version: string;
      /** ISO date, e.g. 2026-12-01 */
      date: string;
      items: string[];
    }
  | { version: typeof UNRELEASED; date?: undefined; items: string[] };

export type Release = ChangelogEntry & { date: string };

export const changelog: ChangelogEntry[] = [
  {
    version: '0.6.0',
    date: '2026-12-06',
    items: [
      'Fast levels match the GOARCH calendar day for day (checked 2024–2030): saints\' days ease Wednesdays and Fridays, Lent and the end of the Nativity Fast; Wednesdays and Fridays from Pascha to Pentecost are wine and oil; the Apostles\' Fast is fish except Wednesday and Friday; St Spyridon is wine and oil; Theophany, Pentecost and the Sunday of the Publican and Pharisee are ordinary days. See [Fasting & feasts](calendar.html).',
      'Sounds are configurable under `sounds:`, ready for a resource pack.',
      '`prayer.regen-seconds` sets the heal after `/pray`.',
      '`config-version` and a log warning listing missing keys. See [Upgrading](admin.html#upgrading).',
      '`cooldowns.confess` defaults to 1 day. A missing `timezone` defaults to `America/New_York`.',
      'Bad config values always log a warning.',
      'An unreadable `scores.yml` is kept as `scores.yml.broken-<time>`. See [Data storage](admin.html#data).',
      'Title effects return after death.',
      '`/virtue top`: tied scores share a rank; scores of 0 are left out.',
      'The new title is announced after a confession or `/virtue set`.',
      "With the display off, other plugins' tab list and scoreboards are left alone.",
      'The sidebar steps aside for other scoreboard plugins, keeps team colours, no longer flickers and restores the previous scoreboard. See [Tab and scoreboard plugins](admin.html#scoreboards).',
      'The bar colour follows hearts and luck.',
      '`/virtue hud` usage lists the modes.',
      '`features.feast-events: false` also removes the higher feast cap.',
      "A feast isn't announced twice after a timezone change.",
      'Profanity in Greek and Cyrillic letters is matched.',
      '`/pray` cooldown reads e.g. "5m".',
      'Priest clicks work under spawn protection.',
      '`/virtue set` without permission says so.',
      '`/oc priest remove` shows the radius searched.',
      'messages.yml: `pray.cooldown` uses `<time>` (`<seconds>` still works); `admin.priest-none` takes `<radius>`, `admin.usage` `<commands>` (new `admin.usage-priest`), `admin.version` `<config>`, `virtue.usage` and `virtue.usage-hud` `<modes>`; `virtue.unknown-player` reworded. See [messages.yml](admin.html#messages).',
    ],
  },
  {
    version: '0.5.0',
    date: '2026-12-03',
    items: [
      "The tab list shows your title and score, and every player's title after their name.",
      "`/virtue hud sidebar` shows your title, score, today's gain and the next title; `/virtue hud bar` shows a bar at the top that fills toward the next title. The choice is saved.",
      'Switch both off with `features.virtue-display`.',
      '`/virtue top` lists the most virtuous players. `/virtue <player>` works for players who are offline.',
      'Priests: `/oc priest` places one. Right-click it to confess; `/confess` also works near one.',
      'A bell and a message when Pascha or a Great Feast begins (`features.feast-events`). On those days you can gain up to 15 virtue.',
      '[PlaceholderAPI](admin.html#placeholders) placeholders, if it is installed.',
    ],
  },
  {
    version: '0.4.0',
    date: '2026-12-02',
    items: [
      'Scores run from −100 to +100. Everyone starts at 0, Faithful. Existing scores are clamped.',
      'Titles are spaced evenly around 0 and carry effects: Pious and up gain luck and hearts; Lukewarm and down lose them.',
      'At most 10 virtue gained per day; from 60 up, gains are halved. Losses are never capped.',
      '`/confess` recovers half of a negative score, at most 25, once a day. Sin then confess no longer wipes the slate.',
      'Killing a player who hit you in the last 30 seconds is self-defence and costs nothing.',
      '`/virtue` shows your title effects and the points to the next title.',
      'Servers upgrading: replace `titles:` in config.yml with the new defaults; the old thresholds are out of range.',
    ],
  },
  {
    version: '0.3.0',
    date: '2026-12-01',
    items: [
      'Fast days now use the five GOARCH levels: strict, wine & oil, fish, dairy, fast-free. Fish is forbidden on strict and wine & oil days (`fasting-foods.fish`).',
      'Weekends in Lent and the Dormition Fast are wine & oil; Nativity Fast weekdays allow fish until St Spyridon (12 Dec).',
      'A great feast on a Wednesday or Friday allows fish.',
      'Feast names follow GOARCH: Presentation of Christ, Entrance of the Theotokos.',
      '`/confess` just resets your score and points to your priest.',
      'GOARCH is the reference for all rules and dates. The `calendar` option is gone; feasts follow the civil calendar.',
    ],
  },
  {
    version: '0.2.0',
    date: '2026-12-01',
    items: [
      '`/oc reload` applies config and message changes without a restart; `/oc version`.',
      'All player-facing text moved to `messages.yml`.',
      'Each feature can be switched off under `features:`.',
      'Cooldowns survive restarts.',
      '`/confess` no longer says your sins are absolved; it resets your score.',
      'Source on [GitHub](https://github.com/mikek9942/OrthodoxCraft) with automated builds, tests and releases.',
    ],
  },
  {
    version: '0.1.1',
    date: '2026-12-01',
    items: [
      'Feasts inside fasts are now announced (e.g. Entry of the Theotokos, Annunciation).',
      'Palm Sunday shows as its own day, fish allowed.',
      'Paschal reply reward limited to once per 10 minutes per player.',
      'Actions cancelled by other plugins (protection, mutes) no longer change virtue.',
      '`/pray` and `/confess` work from command blocks and NPCs via `/execute as`.',
      'Bad config values fall back to defaults instead of disabling the plugin; lectern radius capped at 8.',
      '`/virtue set` shows usage on wrong arguments.',
    ],
  },
  {
    version: '0.1.0',
    date: '2026-11-30',
    items: [
      'First release for Paper 26.3.',
      'Virtue score, titles, sins and good deeds.',
      'Commands `/pray`, `/confess`, `/virtue`, `/fast`.',
      'Orthodox calendar with Old and New Calendar support.',
      'Fasting penalties, feast notices and the Paschal greeting.',
    ],
  },
];

export const isReleased = (e: ChangelogEntry): e is Release => e.version !== UNRELEASED;

/** Released entries, newest first. */
export const releases: Release[] = changelog.filter(isReleased);

/** Changes merged since the last release, if any; only ever the first entry. */
export const unreleased: ChangelogEntry | undefined = changelog[0]?.version === UNRELEASED ? changelog[0] : undefined;

/** The newest release; its version is the plugin version the wiki documents. */
export const latest: Release = releases[0];
export const pluginVersion = latest.version;
