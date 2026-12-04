import { Fragment, type ReactNode } from 'react';
import { WEEKDAYS, apostlesYears, calendar, fastLevel, feastOn, monthDay, type FastKey, type Weekday, type WeekdayRule } from '../data/calendar';
import { FAST_LEVELS, FOOD_CLASSES, type FastLevel, type FoodClass } from '../data/fasting';
import { PASCHA_YEARS, addDays, shownPascha, shownYear } from '../data/pascha';
import { config, describeFoods, message } from '../data/plugin';
import { site } from '../site';
import { FastBadge } from './badges';
import {
  Cmd,
  DataTable,
  Details,
  Infobox,
  Lead,
  PageLink,
  Points,
  SeeAlso,
  Section,
  Toc,
  dateRange,
  dayMonth,
  definePage,
  num,
  sections,
} from '../kit';

const s = sections({
  weekly: 'Wednesdays and Fridays',
  movable: 'Lent, Pascha and Pentecost',
  fixed: 'Fixed fasts and fast days',
  feasts: 'Feasts',
  foods: 'Forbidden foods',
  paschal: 'Paschal season',
  sources: 'Sources',
});

/* ---------- Fast-level matrix, from data/fasting.ts ---------- */

const levelRows = (Object.keys(FAST_LEVELS) as FastLevel[]).map((level) => [
  level === 'free' ? (
    <>
      <FastBadge level="free" /> / no fast
    </>
  ) : (
    <FastBadge level={level} />
  ),
  ...(Object.keys(FOOD_CLASSES) as FoodClass[]).map((food) => (FAST_LEVELS[level].allows[food] ? 'Yes' : 'No')),
]);

/* ---------- Calendar rules, from OrthodoxCalendar via data/calendar.ts (generated/calendar.json) ---------- */

/** Period names where the wiki's wording differs from messages.yml's period.* text. */
const periodOverrides: Record<string, string> = {
  'bright-week': 'Pascha and Bright Week',
  'after-pentecost': 'Pentecost and the week after',
  'after-nativity': 'Nativity to Theophany',
  theophany: 'Theophany',
};
const periodLabel = (key: string) => periodOverrides[key] ?? message(`period.${key}`);
const feastName = (key: string) => (key === 'pascha' ? 'Pascha' : message(`feast.${key}`));
const feastNameOn = (mmdd: string) => {
  const feast = feastOn(mmdd);
  if (!feast) throw new Error(`calendar.tsx: no feast on ${mmdd}`);
  return feastName(feast.feast);
};

/** Saints whose day changes a rule. Must match the dates OrthodoxCalendar uses both ways, or the build fails. */
const saints: Record<string, string> = {
  '11-13': 'St John Chrysostom',
  '11-25': 'St Catherine',
  '12-04': 'St Barbara',
  '12-06': 'St Nicholas',
  '12-12': 'St Spyridon',
};
const saint = (mmdd: string) => {
  const name = saints[mmdd];
  if (!name) throw new Error(`calendar.tsx: no saint named for ${mmdd}`);
  return name;
};

const DAY_LABELS: Record<Weekday, string> = { mon: 'Mon', tue: 'Tue', wed: 'Wed', thu: 'Thu', fri: 'Fri', sat: 'Sat', sun: 'Sun' };
const dayList = (days: Weekday[]) => {
  const labels = days.map((d) => DAY_LABELS[d]);
  return labels.length === 2 ? labels.join(' and ') : labels.join(', ');
};

const Level = ({ fast }: { fast: FastKey }) => {
  const level = fastLevel(fast);
  return level ? <FastBadge level={level} /> : <>No fast</>;
};

/** A weekday rule as "Strict; Sat and Sun Wine & oil": the most common level, then the others by day. */
function Rule({ rule }: { rule: WeekdayRule }) {
  const groups = new Map<FastKey, Weekday[]>();
  for (const d of WEEKDAYS) {
    const fast = rule[d];
    if (fast) groups.set(fast, [...(groups.get(fast) ?? []), d]);
  }
  const [main, ...rest] = [...groups.entries()].sort((a, b) => b[1].length - a[1].length);
  return (
    <>
      <Level fast={main[0]} />
      {rest.map(([fast, days]) => (
        <Fragment key={fast}>
          ; {dayList(days)} <Level fast={fast} />
        </Fragment>
      ))}
    </>
  );
}

const offsets = (from: number, to: number) => (from === to ? num(from) : `${num(from)} to ${num(to)}`);
const paschaDates = (from: number, to: number) => dateRange(addDays(shownPascha, from), addDays(shownPascha, to));
const fixedDates = (from: string, to: string) => dateRange(monthDay(from), monthDay(to));
const byKey = <K extends string | number>(rows: [K, ReactNode[]][]) => rows.sort((a, b) => (a[0] < b[0] ? -1 : a[0] > b[0] ? 1 : 0)).map(([, row]) => row);

/* Movable periods by days from Pascha, with dates for the next Pascha; then the dates that change them, and
   great feasts outside them (Ascension). */
const movableRows = byKey<number>([
  ...calendar.movable.map((m): [number, ReactNode[]] => [m.from, [periodLabel(m.period), offsets(m.from, m.to), <Rule rule={m.fast} />, paschaDates(m.from, m.to)]]),
  ...calendar.movableExceptions.map((e): [number, ReactNode[]] => {
    const period = calendar.movable.find((m) => m.period === e.period)!;
    return [period.from + 0.5, [`${feastNameOn(e.date)} in ${periodLabel(e.period)}`, '', <Level fast={e.fast} />, dayMonth(monthDay(e.date))]];
  }),
  ...calendar.feasts
    .filter((f) => f.great && f.offset !== undefined && !calendar.movable.some((m) => f.offset! >= m.from && f.offset! <= m.to))
    .map((f): [number, ReactNode[]] => [f.offset!, [feastName(f.feast), num(f.offset!), <Level fast={f.fast!} />, paschaDates(f.offset!, f.offset!)]]),
]);

/* Fixed periods and days, in church-year order (from 1 September). */
const churchYear = (mmdd: string) => (mmdd < '09-01' ? '1' : '0') + mmdd;
const { apostles } = calendar;
const fixedRows = byKey<string>([
  ...calendar.fixed.map((f, _, all): [string, ReactNode[]] => {
    const parts = all.filter((x) => x.period === f.period);
    const at = parts.indexOf(f);
    const label = periodLabel(f.period) + (parts.length < 2 ? '' : at === 0 ? `, to ${saint(f.to)}` : `, after ${saint(parts[at - 1].to)}`);
    return [churchYear(f.from), [label, <Rule rule={f.fast} />, fixedDates(f.from, f.to)]];
  }),
  ...calendar.fixedExceptions
    .filter((e) => e.days === 'all')
    .map((e): [string, ReactNode[]] => [churchYear(e.date), [feastNameOn(e.date), <Level fast={e.fast} />, dayMonth(monthDay(e.date))]]),
  [
    churchYear(apostles.end),
    [periodLabel('apostles-fast'), <Rule rule={apostles.fast} />, `Pascha + ${apostles.startOffset} to ${dayMonth(monthDay(apostles.end))}`],
  ],
]);

/** The first year from the one shown whose Apostles' Fast lasts `days` days. */
const nextApostlesYear = (days: number) => apostlesYears(days).find((y) => y >= shownYear);
const [oneDayYear, noDaysYear] = [nextApostlesYear(1), nextApostlesYear(0)];

/* Wednesdays and Fridays that aren't strict: great feasts (fish) and saints (wine and oil). */
const wedFri = [
  ...calendar.weekly,
  ...calendar.fixedExceptions.filter((e) => e.days !== 'all' && e.days.every((d) => d === 'wed' || d === 'fri')),
].sort((a, b) => churchYear(a.date).localeCompare(churchYear(b.date)));
for (const d of wedFri) if (d.fast !== 'fish' && d.fast !== 'wine-oil') throw new Error(`calendar.tsx: unexpected ${d.fast} on Wed/Fri ${d.date}`);
const wedFriFeasts = wedFri.filter((d) => d.fast === 'fish').map((d) => feastNameOn(d.date));
const wedFriSaints = wedFri.filter((d) => d.fast === 'wine-oil').map((d) => `${saint(d.date)} ${dayMonth(monthDay(d.date))}`);
for (const date of Object.keys(saints)) {
  if (!wedFri.some((d) => d.date === date) && !calendar.fixed.some((f) => f.to === date)) {
    throw new Error(`calendar.tsx: saint on ${date}, which OrthodoxCalendar no longer uses`);
  }
}

/* Great feasts: fixed dates, then the movable ones. */
const feastRows: ReactNode[][] = [
  ...calendar.feasts.filter((f) => f.great && f.date).map((f) => [feastName(f.feast), dayMonth(monthDay(f.date!))]),
  [
    calendar.feasts
      .filter((f) => f.great && f.offset !== undefined)
      .sort((a, b) => a.offset! - b.offset!)
      .map((f) => feastName(f.feast))
      .join(', '),
    'Movable, see above',
  ],
];

/* ---------- Forbidden foods, from config.yml ---------- */

/** Labels for config.yml's fasting-foods groups. A new group in config.yml must be added here. */
const foodGroups: Record<string, { label: string; forbiddenOn: ReactNode }> = {
  meat: { label: 'Meat', forbiddenOn: 'Every fast day' },
  dairy: {
    label: 'Dairy and eggs',
    forbiddenOn: (
      <>
        <FastBadge level="fish" /> and stricter
      </>
    ),
  },
  fish: {
    label: 'Fish',
    forbiddenOn: (
      <>
        <FastBadge level="wine" /> and <FastBadge level="strict" />
      </>
    ),
  },
};

const foodRows = Object.entries(config['fasting-foods']).map(([group, items]) => {
  const info = foodGroups[group];
  if (!info) throw new Error(`calendar.tsx: no label for fasting-foods.${group}`);
  return [info.label, info.forbiddenOn, describeFoods(items)];
});

export default definePage({
  slug: 'calendar',
  title: 'Fasting & Feasts',
  nav: { group: 'Guide', label: 'Fasting & feasts', order: 3 },
  description: 'Fasts, fast-free weeks, feasts, Paschal season',
  Body: () => (
    <>
      <Infobox
        caption="Church calendar"
        rows={[
          ['Date used', 'Real-world date, server timezone'],
          ['Pascha', `Every year ${PASCHA_YEARS.from}–${PASCHA_YEARS.to}`],
          [`Pascha ${shownYear}`, dayMonth(shownPascha)],
          ['Check today', <Cmd>/fast</Cmd>],
          ['Penalty', <Points value={config.points['break-fast']} suffix="per forbidden item" />],
        ]}
      />

      <h1>Fasting &amp; feasts</h1>
      <Lead>
        The server keeps the church year by <strong>today's real date</strong>. Eating forbidden food on a fast day costs virtue.
      </Lead>
      <p>
        Levels follow the <a href={site.links.goarchCalendar}>GOARCH calendar</a>. Bread, vegetables and fruit are always allowed.
      </p>
      <DataTable columns={['Level', ...Object.values(FOOD_CLASSES)]} rows={levelRows} />
      <p>
        Shellfish are allowed on every fast day. Minecraft has no wine or oil, so in game <FastBadge level="strict" /> and <FastBadge level="wine" /> forbid
        the same food.
      </p>

      <Toc items={s.list} />

      <Section {...s.weekly}>
        <p>
          <FastBadge level="strict" /> outside the fast-free weeks, with two exceptions:
        </p>
        <ul>
          <li>
            Great feast ({wedFriFeasts.join(', ')}): <FastBadge level="fish" />.
          </li>
          <li>
            Major saint ({wedFriSaints.join(', ')}): <FastBadge level="wine" />.
          </li>
        </ul>
      </Section>

      <Section {...s.movable}>
        <DataTable columns={['Period', { label: 'Days from Pascha', num: true }, 'Rule', `${shownYear} dates`]} rows={movableRows} />
      </Section>

      <Section {...s.fixed}>
        <DataTable columns={['Period', 'Rule', 'Dates']} rows={fixedRows} />
        <Details summary="Apostles' Fast length">
          <p>
            The Apostles' Fast starts on the Monday after All Saints Sunday (Pascha + {apostles.startOffset}) and ends on the eve of Sts Peter and
            Paul. Its length depends on how late Pascha falls.
            {oneDayYear && noDaysYear && ` A late Pascha shortens it to a single day (${oneDayYear}) or removes it (${noDaysYear}).`}
          </p>
        </Details>
      </Section>

      <Section {...s.feasts}>
        <p>
          Announced on join and shown by <Cmd>/fast</Cmd>.
        </p>
        <DataTable columns={['Feast', 'Date']} rows={feastRows} />
        <p>A feast inside a fast may relax it, as listed above; it never lifts it.</p>
        <p>
          At midnight on each of these feasts, a sound plays for everyone online and the feast is announced. The daily virtue cap rises to{' '}
          {config.virtue['feast-daily-gain-cap']}. With <Cmd>features.feast-events</Cmd> off, there's no sound or announcement and the cap stays at{' '}
          {config.virtue['daily-gain-cap']}.
        </p>
      </Section>

      <Section {...s.foods}>
        <DataTable columns={['Group', 'Forbidden on', 'Items']} rows={foodRows} />
        <Details summary="What isn't checked">
          <ul>
            <li>Cake eaten from a placed cake block isn't detected.</li>
            <li>Everything not listed is always allowed.</li>
          </ul>
        </Details>
      </Section>

      <Section {...s.paschal}>
        <p>
          Pascha to the eve of Ascension. Players are greeted with <strong>“Christ is Risen!”</strong> on join, and{' '}
          <PageLink to="virtue#paschal">answering it</PageLink> in chat earns virtue.
        </p>
      </Section>

      <Section {...s.sources}>
        <p>
          Rules and dates follow the <a href={site.links.goarchCalendar}>GOARCH calendar</a>; your parish's rule wins. Full list:{' '}
          <a href={site.links.references}>REFERENCES.md</a>.
        </p>
      </Section>

      <SeeAlso
        links={[
          { to: 'commands#fast', label: <Cmd>/fast</Cmd> },
          { to: 'admin#config', label: 'Calendar and food settings' },
        ]}
      />
    </>
  ),
});
