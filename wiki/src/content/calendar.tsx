import type { ReactNode } from 'react';
import { FAST_LEVELS, FOOD_CLASSES, type FastLevel, type FoodClass } from '../data/fasting';
import { PASCHA_YEARS, addDays, shownPascha, shownYear } from '../data/pascha';
import { config, describeFoods } from '../data/plugin';
import { site } from '../site';
import {
  Cmd,
  DataTable,
  Details,
  FastBadge,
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

/* ---------- Movable periods: days from Pascha; dates computed for the next Pascha ---------- */

interface Movable {
  period: string;
  /** Days from Pascha; omitted for fixed-date rows. */
  days?: [from: number, to: number];
  rule: ReactNode;
  /** Show computed dates (false for rows that repeat a range above). */
  dates?: boolean;
  /** Fixed date text, for rows not tied to Pascha. */
  fixed?: string;
}

const movable: Movable[] = [
  { period: 'Week of the Publican and Pharisee', days: [-70, -64], rule: <FastBadge level="free" /> },
  { period: 'Cheesefare Week', days: [-55, -49], rule: <FastBadge level="dairy" /> },
  { period: 'Great Lent, weekdays', days: [-48, -9], rule: <FastBadge level="strict" /> },
  { period: 'Great Lent, Sat and Sun', days: [-48, -9], rule: <FastBadge level="wine" />, dates: false },
  { period: 'Annunciation in Lent', rule: <FastBadge level="fish" />, fixed: '25 Mar' },
  { period: 'Lazarus Saturday', days: [-8, -8], rule: <FastBadge level="wine" /> },
  { period: 'Palm Sunday', days: [-7, -7], rule: <FastBadge level="fish" /> },
  {
    period: 'Holy Week',
    days: [-6, -1],
    rule: (
      <>
        <FastBadge level="strict" />; Holy Thursday <FastBadge level="wine" />
      </>
    ),
  },
  { period: 'Pascha and Bright Week', days: [0, 6], rule: <FastBadge level="free" /> },
  { period: 'Ascension', days: [39, 39], rule: 'No fast' },
  { period: 'Pentecost and the week after', days: [49, 55], rule: <FastBadge level="free" /> },
];

const movableRows = movable.map((m) => [
  m.period,
  m.days ? (m.days[0] === m.days[1] ? num(m.days[0]) : `${num(m.days[0])} to ${num(m.days[1])}`) : '',
  m.rule,
  m.fixed ?? (m.days && m.dates !== false ? dateRange(addDays(shownPascha, m.days[0]), addDays(shownPascha, m.days[1])) : ''),
]);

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
            Great feast (Presentation, Dormition, Nativity of the Theotokos): <FastBadge level="fish" />.
          </li>
          <li>
            Major saint (St John Chrysostom 13 Nov, St Catherine 25 Nov, St Barbara 4 Dec, St Nicholas 6 Dec): <FastBadge level="wine" />.
          </li>
        </ul>
      </Section>

      <Section {...s.movable}>
        <DataTable columns={['Period', { label: 'Days from Pascha', num: true }, 'Rule', `${shownYear} dates`]} rows={movableRows} />
      </Section>

      <Section {...s.fixed}>
        <DataTable
          columns={['Period', 'Rule', 'Dates']}
          rows={[
            [
              'Nativity Fast, to St Spyridon',
              <>
                <FastBadge level="fish" />; Wed and Fri <FastBadge level="strict" />
              </>,
              '15 Nov – 12 Dec',
            ],
            [
              'Nativity Fast, after St Spyridon',
              <>
                <FastBadge level="strict" />; Sat and Sun <FastBadge level="wine" />
              </>,
              '13–24 Dec',
            ],
            ['Entrance of the Theotokos', <FastBadge level="fish" />, '21 Nov'],
            ['Nativity to Theophany', <FastBadge level="free" />, '25 Dec – 4 Jan'],
            ['Eve of Theophany', <FastBadge level="strict" />, '5 Jan'],
            ['Theophany', <FastBadge level="free" />, '6 Jan'],
            [
              "Apostles' Fast",
              <>
                Mon, Wed, Fri <FastBadge level="strict" />; Tue, Thu <FastBadge level="wine" />; Sat, Sun <FastBadge level="fish" />
              </>,
              'Pascha + 57 to 28 Jun',
            ],
            [
              'Dormition Fast',
              <>
                <FastBadge level="strict" />; Sat and Sun <FastBadge level="wine" />; Transfiguration <FastBadge level="fish" />
              </>,
              '1–14 Aug',
            ],
            ['Beheading of St John the Forerunner', <FastBadge level="strict" />, '29 Aug'],
            ['Elevation of the Holy Cross', <FastBadge level="strict" />, '14 Sep'],
          ]}
        />
        <Details summary="Apostles' Fast length">
          <p>
            The Apostles' Fast starts on the Monday after All Saints Sunday (Pascha + 57) and ends on the eve of Sts Peter and Paul. Its length depends on how
            late Pascha falls. A late Pascha shortens it to a single day (2027) or removes it (2024).
          </p>
        </Details>
      </Section>

      <Section {...s.feasts}>
        <p>
          Announced on join and shown by <Cmd>/fast</Cmd>.
        </p>
        <DataTable
          columns={['Feast', 'Date']}
          rows={[
            ['Nativity of Christ', '25 Dec'],
            ['Theophany', '6 Jan'],
            ['Presentation of Christ in the Temple', '2 Feb'],
            ['Annunciation', '25 Mar'],
            ['Transfiguration', '6 Aug'],
            ['Dormition of the Theotokos', '15 Aug'],
            ['Nativity of the Theotokos', '8 Sep'],
            ['Elevation of the Holy Cross', '14 Sep'],
            ['Entrance of the Theotokos into the Temple', '21 Nov'],
            ['Palm Sunday, Pascha, Ascension, Pentecost', 'Movable, see above'],
          ]}
        />
        <p>A feast inside a fast may relax it, as listed above; it never lifts it.</p>
        <p>
          At midnight on each of these feasts, a bell rings for everyone online and the feast is announced. The daily virtue cap rises to{' '}
          {config.virtue['feast-daily-gain-cap']}. With <Cmd>features.feast-events</Cmd> off, there's no bell or announcement and the cap stays at{' '}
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
