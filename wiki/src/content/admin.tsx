import type { ReactNode } from 'react';
import { pluginVersion } from '../data/changelog';
import { usagesFor } from '../data/commands';
import { JAVA_VERSION, LECTERN_RADIUS, PLACEHOLDERS, RANGES, rangeText } from '../data/constants';
import { adminPermission, config, permissionDefault, pluginMeta, type SoundConfig } from '../data/plugin';
import { site } from '../site';
import { Cmd, CodeBlock, CodeList, CodeStack, DataTable, Details, Infobox, Lead, Num, SeeAlso, Section, Toc, definePage, sections } from '../kit';

const jar = `${pluginMeta.name}-${pluginVersion}.jar`;

const s = sections({
  install: 'Installing',
  build: 'Building from source',
  config: 'config.yml reference',
  upgrading: 'Upgrading',
  messages: 'messages.yml',
  permissions: 'Permissions',
  placeholders: 'PlaceholderAPI',
  scoreboards: 'Tab and scoreboard plugins',
  data: 'Data storage',
});

/** What each config.yml key does. Every key in config.yml needs an entry, and every entry a key, or the build fails. */
const meanings: Record<string, ReactNode> = {
  'config-version': "Layout version of the file. Don't edit; see Upgrading.",
  features: (
    <>
      Turn off <CodeList items={Object.keys(config.features)} conjunction="or" />
    </>
  ),
  timezone: (
    <>
      Decides when “today” starts. Use an IANA zone name such as <Cmd>Europe/Athens</Cmd>.
    </>
  ),
  'virtue.min': 'Lowest possible score',
  'virtue.max': 'Highest possible score',
  'virtue.daily-gain-cap': 'Most virtue a player can gain per day. Losses are never capped.',
  'virtue.feast-daily-gain-cap': 'The daily cap on Pascha and the great feasts. Never below daily-gain-cap.',
  'virtue.halve-gains-from': 'At or above this score, gains are halved (rounded up)',
  'points.pray': (
    <>
      Virtue for <Cmd>/pray</Cmd>
    </>
  ),
  'points.alms': 'Virtue for giving an item to another player',
  'points.paschal-reply': 'Virtue for answering “Christ is Risen!”',
  'points.kill-villager': 'Killing a villager',
  'points.kill-pet': 'Killing any tamed animal',
  'points.kill-player': 'Killing a player',
  'points.break-fast': 'Each forbidden food eaten on a fast day',
  'points.profanity': 'A chat message containing a listed word',
  'cooldowns.pray': 'Seconds between rewarded prayers',
  'cooldowns.confess': 'Seconds between confessions',
  'cooldowns.alms': 'Seconds between alms rewards',
  'cooldowns.paschal-reply': 'Seconds between Paschal reply rewards, per player',
  'prayer.regen-seconds': (
    <>
      Regeneration after <Cmd>/pray</Cmd>, {rangeText(RANGES.prayerRegenSeconds)}. <Cmd>0</Cmd> turns the heal off.
    </>
  ),
  'confession.lectern-radius': (
    <>
      Blocks from a lectern or priest for <Cmd>/confess</Cmd>, {rangeText(LECTERN_RADIUS)}
    </>
  ),
  'confession.recover-percent': 'Share of a negative score recovered per confession',
  'confession.recover-max': 'Most recovered per confession. Never goes above 0.',
  'sins.self-defence-seconds': 'Killing a player who hit you this recently costs nothing',
  'sounds.pray': (
    <>
      After <Cmd>/pray</Cmd>
    </>
  ),
  'sounds.confess': 'After a confession',
  'sounds.feast-begins': 'When Pascha or a great feast begins',
  'fasting-foods.meat': (
    <>
      Forbidden on every fast day. Use Minecraft item names, e.g. <Cmd>COOKED_BEEF</Cmd>.
    </>
  ),
  'fasting-foods.dairy': 'Forbidden on fish, wine & oil and strict days',
  'fasting-foods.fish': 'Forbidden on wine & oil and strict days',
  profanity: 'Words penalised in chat (whole word, any case)',
  titles: (
    <>
      List of <Cmd>{'{ min, name, hearts, luck }'}</Cmd>. A player gets the highest title whose <Cmd>min</Cmd> their score reaches.{' '}
      <Cmd>hearts</Cmd> ({rangeText(RANGES.titleHearts)}) and <Cmd>luck</Cmd> are its effects.
    </>
  ),
};

/** Default value cell for a config value. */
function defaultCell(key: string, value: unknown): ReactNode {
  if (typeof value === 'number') return <Num value={value} />;
  if (typeof value === 'string' || typeof value === 'boolean') return <Cmd>{String(value)}</Cmd>;
  if (key.startsWith('sounds.')) {
    const s = value as SoundConfig;
    return (
      <>
        <Cmd>{s.key}</Cmd> ({s.source}, volume {s.volume}, pitch {s.pitch})
      </>
    );
  }
  if (Array.isArray(value)) {
    if (value.every((v) => typeof v === 'string')) return value.length <= 2 ? <CodeList items={value} /> : `${value.length} items`;
    return `${value.length} ${key}`;
  }
  throw new Error(`admin.tsx: can't show default for ${key}`);
}

/** One row per config.yml setting, in file order. `features` collapses to a single `features.*` row. */
function configRows(): ReactNode[][] {
  const rows: ReactNode[][] = [];
  const used = new Set<string>();
  const add = (key: string, label: string, value: unknown) => {
    if (!(key in meanings)) throw new Error(`admin.tsx: config.yml key ${key} has no description`);
    used.add(key);
    rows.push([<Cmd>{label}</Cmd>, defaultCell(key, value), meanings[key]]);
  };
  for (const [key, value] of Object.entries(config)) {
    if (key === 'features') {
      const values = new Set(Object.values(value as Record<string, boolean>));
      add(key, 'features.*', values.size === 1 ? [...values][0] : 'mixed');
    } else if (value && typeof value === 'object' && !Array.isArray(value)) {
      for (const [sub, v] of Object.entries(value)) add(`${key}.${sub}`, `${key}.${sub}`, v);
    } else {
      add(key, key, value);
    }
  }
  for (const key of Object.keys(meanings)) if (!used.has(key)) throw new Error(`admin.tsx: description for ${key}, which config.yml no longer has`);
  return rows;
}

/** What each PlaceholderValues.NAMES entry shows. Must match the Java list both ways, or the build fails. */
const placeholderMeanings: Record<string, string> = {
  score: 'Virtue score',
  title: 'Title',
  next: 'Next title; empty at the top',
  next_points: 'Points to the next title',
  today: 'Virtue gained today (online only)',
  cap: "Today's gain cap (online only)",
  fast: "Today's fasting rule",
};
for (const name of PLACEHOLDERS) if (!(name in placeholderMeanings)) throw new Error(`admin.tsx: placeholder ${name} has no description`);
for (const name of Object.keys(placeholderMeanings)) if (!PLACEHOLDERS.includes(name)) throw new Error(`admin.tsx: placeholder ${name} no longer exists`);

const softDepends = pluginMeta.softdepend ?? [];

export default definePage({
  slug: 'admin',
  title: 'Admin & Config',
  nav: { group: 'Server', label: 'Admin & config', order: 0 },
  description: 'Install, build, config reference',
  Body: () => (
    <>
      <Infobox
        caption="Requirements"
        rows={[
          ['Server', `Paper ${site.paperVersion}`],
          ['Java', `${JAVA_VERSION} or newer`],
          ['Plugin file', <Cmd>{jar}</Cmd>],
          ['Dependencies', pluginMeta.depend?.length ? <CodeList items={pluginMeta.depend} /> : 'None'],
          ...(softDepends.length ? [['Optional', <CodeList items={softDepends} />] as [string, ReactNode]] : []),
          [
            'Permission',
            <>
              <Cmd>{adminPermission}</Cmd> ({permissionDefault(adminPermission)})
            </>,
          ],
        ]}
      />

      <h1>Admin &amp; config</h1>
      <Lead>Installing, building and configuring.</Lead>

      <Toc items={s.list} />

      <Section {...s.install}>
        <ol>
          <li>
            Run a <strong>Paper {site.paperVersion}</strong> server on <strong>Java {JAVA_VERSION}</strong> or newer.
          </li>
          <li>
            Copy <Cmd>{jar}</Cmd> into the server's <Cmd>plugins/</Cmd> folder.
          </li>
          <li>
            Start the server once. It creates <Cmd>config.yml</Cmd> and <Cmd>messages.yml</Cmd> in <Cmd>plugins/{pluginMeta.name}/</Cmd>.
          </li>
          <li>
            Set <Cmd>timezone</Cmd>, then <Cmd>/oc reload</Cmd>.
          </li>
        </ol>
      </Section>

      <Section {...s.build}>
        <p>Gradle fetches Java {JAVA_VERSION} if needed.</p>
        <CodeBlock>
          {`gradlew build       # compile, format check, tests; jar in build/libs/
gradlew runServer   # starts a local Paper ${site.paperVersion} test server with the plugin loaded`}
        </CodeBlock>
        <Details summary="Project layout">
          <CodeBlock>
            {`src/main/java/com/orthodoxcraft/
  OrthodoxCraft.java   plugin entry point
  Settings.java        parsed config.yml, one record per feature
  core/                config reader, cooldowns, messages, feature toggles, /oc
  calendar/            Pascha, fasts and feasts, /fast
  virtue/              scores, titles, sins, /virtue
  devotion/            /pray, /confess, alms
  fasting/             breaking-the-fast penalty
  chat/                profanity, Paschal greeting
  integrations/        optional hooks: PlaceholderAPI
src/main/resources/    plugin.yml, config.yml, messages.yml
src/test/              JUnit + MockBukkit tests
wiki/                  this wiki (React)`}
          </CodeBlock>
        </Details>
      </Section>

      <Section {...s.config}>
        <DataTable columns={['Key', 'Default', 'Meaning']} rows={configRows()} />
        <Details summary="Tips">
          <ul>
            <li>
              Set a point value to <Cmd>0</Cmd> to stop that deed changing virtue. <Cmd>/pray</Cmd> still heals.
            </li>
            <li>Bad values (wrong type, out of range, unknown items, timezone, titles) log a warning naming the key and the value used.</li>
            <li>
              Remove every word from <Cmd>profanity</Cmd> to disable the chat filter.
            </li>
            <li>
              Each <Cmd>sounds</Cmd> entry takes a <Cmd>key</Cmd> (any sound ID, including a resource pack's), a <Cmd>source</Cmd> (the client volume
              slider: <Cmd>master</Cmd>, <Cmd>block</Cmd>, <Cmd>player</Cmd>, …), <Cmd>volume</Cmd> {rangeText(RANGES.soundVolume)} and <Cmd>pitch</Cmd> {rangeText(RANGES.soundPitch)}.
            </li>
          </ul>
        </Details>
      </Section>

      <Section {...s.upgrading}>
        <p>
          A new version never rewrites your <Cmd>config.yml</Cmd>. Keys it adds are missing from your file and use their defaults (the values in the table
          above).
        </p>
        <ul>
          <li>
            On startup and <Cmd>/oc reload</Cmd>, the log lists every missing key in one warning. Copy the ones you want to change from the jar's{' '}
            <Cmd>config.yml</Cmd>.
          </li>
          <li>
            <Cmd>config-version</Cmd> (now <Num value={config['config-version']} />) goes up when keys are added, renamed or removed. An older or missing
            value logs a warning. Set it to the new number once your file is up to date.
          </li>
          <li>
            Or delete <Cmd>config.yml</Cmd> and restart to get a fresh copy, then redo your changes.
          </li>
        </ul>
      </Section>

      <Section {...s.messages}>
        <p>
          All player-facing text, in <a href={site.links.miniMessage}>MiniMessage</a> format. Keep the <Cmd>&lt;placeholders&gt;</Cmd>. Missing keys fall
          back to the defaults.
        </p>
        <p>
          Feast names are under <Cmd>feast:</Cmd> and fasting periods under <Cmd>period:</Cmd>, so the whole calendar can be translated.
        </p>
      </Section>

      <Section {...s.permissions}>
        <DataTable
          columns={['Permission', 'Default', 'Allows']}
          rows={Object.keys(pluginMeta.permissions).map((node) => [
            <Cmd>{node}</Cmd>,
            permissionDefault(node),
            <CodeStack items={usagesFor(node)} />,
          ])}
        />
      </Section>

      <Section {...s.placeholders}>
        <p>
          With <a href="https://placeholderapi.com">PlaceholderAPI</a> installed, other plugins can show these. No setup needed.
        </p>
        <DataTable
          columns={['Placeholder', 'Value']}
          rows={PLACEHOLDERS.map((name) => [<Cmd>{`%orthodoxcraft_${name}%`}</Cmd>, placeholderMeanings[name]])}
        />
        <p>Offline players show their last known score, title and next title.</p>
      </Section>

      <Section {...s.scoreboards}>
        <ul>
          <li>
            With <Cmd>features.virtue-display</Cmd> on, the plugin sets each player's tab-list name and footer every minute. If a tab or
            nick plugin sets them too, turn it off and show the title through the placeholders.
          </li>
          <li>With it off, tab names, footers and scoreboards are left alone.</li>
          <li>
            <Cmd>/virtue hud sidebar</Cmd> puts the player on a private scoreboard. Teams (prefixes, colours, nametag rules) are copied
            from their previous scoreboard each minute; its objectives are not shown. If another plugin then sets a scoreboard, the sidebar
            stops instead of taking it back.
          </li>
        </ul>
      </Section>

      <Section {...s.data}>
        <ul>
          <li>
            <strong>Virtue scores</strong> are stored in each player's data file under <Cmd>orthodoxcraft:virtue</Cmd>. Back up the world's{' '}
            <Cmd>playerdata</Cmd> folder to back them up.
          </li>
          <li>
            <strong>Cooldowns</strong> and the day's virtue gains are stored the same way and survive restarts.
          </li>
          <li>
            <Cmd>plugins/OrthodoxCraft/scores.yml</Cmd> keeps each player's last name and score, for <Cmd>/virtue top</Cmd> and offline lookups.
            Saved every minute and on shutdown. It's a copy; the player data is the original. If it can't be read, it's copied to{' '}
            <Cmd>scores.yml.broken-&lt;time&gt;</Cmd> and not written again until it's fixed and the server restarts.
          </li>
          <li>
            <strong>Priests</strong> are vanilla mannequins saved with the world. Remove one with <Cmd>/oc priest remove</Cmd>.
          </li>
          <li>
            <strong>Title effects</strong> and the tab-list title are not saved; they're applied on join and respawn, and removed when the plugin
            stops. The <Cmd>/virtue hud</Cmd> choice is saved with the player.
          </li>
        </ul>
      </Section>

      <SeeAlso links={[{ to: 'roadmap' }, { to: 'virtue#deeds', label: 'Deeds and point values' }]} />
    </>
  ),
});
