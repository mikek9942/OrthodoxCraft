import type { ReactNode } from 'react';
import { config, describeFoods } from '../data/plugin';
import { site } from '../site';
import { Cmd, DataTable, Details, FastBadge, Infobox, Lead, SeeAlso, Section, Toc, definePage, num, sections } from '../kit';

const s = sections({
  weekly: 'Wednesdays and Fridays',
  movable: 'Lent, Pascha and Pentecost',
  fixed: 'Fixed fasts and fast days',
  feasts: 'Feasts',
  foods: 'Forbidden foods',
  paschal: 'Paschal season',
  sources: 'Sources',
});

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

const yes = 'Yes';
const no = 'No';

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
          ['Pascha', 'Every year 1900–2099'],
          ['Pascha 2027', '2 May'],
          ['Check today', <Cmd>/fast</Cmd>],
          ['Penalty', { className: 'neg', content: `${num(config.points['break-fast'])} per forbidden item` }],
        ]}
      />

      <h1>Fasting &amp; feasts</h1>
      <Lead>
        The server keeps the church year by <strong>today's real date</strong>. Eating forbidden food on a fast day costs virtue.
      </Lead>
      <p>
        Levels follow the <a href={site.links.goarchCalendar}>GOARCH calendar</a>. Bread, vegetables and fruit are always allowed.
      </p>
      <DataTable
        columns={['Level', 'Meat', 'Dairy, eggs', 'Fish', 'Wine, oil']}
        rows={[
          [<FastBadge level="strict" />, no, no, no, no],
          [<FastBadge level="wine" />, no, no, no, yes],
          [<FastBadge level="fish" />, no, no, yes, yes],
          [<FastBadge level="dairy" />, no, yes, yes, yes],
          [
            <>
              <FastBadge level="free" /> / no fast
            </>,
            yes,
            yes,
            yes,
            yes,
          ],
        ]}
      />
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
        <DataTable
          columns={['Period', { label: 'Days from Pascha', num: true }, 'Rule', '2027 dates']}
          rows={[
            ['Week of the Publican and Pharisee', '−70 to −64', <FastBadge level="free" />, '21–27 Feb'],
            ['Cheesefare Week', '−55 to −49', <FastBadge level="dairy" />, '8–14 Mar'],
            ['Great Lent, weekdays', '−48 to −9', <FastBadge level="strict" />, '15 Mar – 23 Apr'],
            ['Great Lent, Sat and Sun', '−48 to −9', <FastBadge level="wine" />, ''],
            ['Annunciation in Lent', '', <FastBadge level="fish" />, '25 Mar'],
            ['Lazarus Saturday', '−8', <FastBadge level="wine" />, '24 Apr'],
            ['Palm Sunday', '−7', <FastBadge level="fish" />, '25 Apr'],
            [
              'Holy Week',
              '−6 to −1',
              <>
                <FastBadge level="strict" />; Holy Thursday <FastBadge level="wine" />
              </>,
              '26 Apr – 1 May',
            ],
            ['Pascha and Bright Week', '0 to 6', <FastBadge level="free" />, '2–8 May'],
            ['Ascension', '39', 'No fast', '10 Jun'],
            ['Pentecost and the week after', '49 to 55', <FastBadge level="free" />, '20–26 Jun'],
          ]}
        />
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
          <a href="virtue.html#paschal">answering it</a> in chat earns virtue.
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
          [
            'commands.html#fast',
            <>
              <Cmd>/fast</Cmd>
            </>,
          ],
          ['admin.html#config', 'Calendar and food settings'],
        ]}
      />
    </>
  ),
});
