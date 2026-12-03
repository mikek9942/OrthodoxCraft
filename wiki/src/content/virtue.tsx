import { config, titleFor } from '../data/plugin';
import { Cmd, CodeList, DataTable, Details, Infobox, Lead, Points, SeeAlso, Section, Toc, definePage, duration, num, signed, sections } from '../kit';

const { points, cooldowns } = config;
const radius = config.confession['lectern-radius'];

const s = sections({
  titles: 'Titles',
  deeds: 'Deeds and point values',
  alms: 'Almsgiving',
  paschal: 'The Paschal greeting',
  sins: 'How sins are detected',
  confession: 'Confession',
});

/** Titles from config.yml; the last one is the floor, shown as "below <previous min>". */
const titleRows = config.titles.map((t, i, all) => [t.name, i === all.length - 1 ? `below ${num(all[i - 1].min)}` : num(t.min)]);

const pts = (n: number) => ({ className: n < 0 ? 'neg' : 'pos', content: signed(n) });

export default definePage({
  slug: 'virtue',
  title: 'Virtue System',
  nav: { group: 'Guide', label: 'Virtue system', order: 1 },
  description: 'Scores, titles, sins and good deeds',
  Body: () => (
    <>
      <Infobox
        caption="Virtue"
        rows={[
          [
            'Starting score',
            <>
              0 (<em>{titleFor(0)}</em>)
            </>,
          ],
          ['Range', 'Unlimited, positive or negative'],
          ['Saved', 'In player data; survives restarts'],
          ['Check with', <Cmd>/virtue</Cmd>],
          [
            'Reset score',
            <>
              <Cmd>/confess</Cmd> at a lectern
            </>,
          ],
          ['Shown as', 'Action-bar message on each change'],
        ]}
      />

      <h1>Virtue system</h1>
      <Lead>
        Good deeds raise your <strong>virtue score</strong>, sins lower it, and your score sets your title.
      </Lead>
      <p>
        Changes show above the hotbar, e.g. <Points value={points.pray} suffix="virtue" /> (prayer).
      </p>

      <Toc items={s.list} />

      <Section {...s.titles}>
        <DataTable columns={['Title', { label: 'Minimum score', num: true }]} rows={titleRows} />
      </Section>

      <Section {...s.deeds}>
        <p>
          Defaults; admins can change them in <a href="admin.html#config">config.yml</a>.
        </p>
        <DataTable
          columns={['Deed', { label: 'Points', num: true }, 'Limit', 'Trigger']}
          rows={[
            ['Prayer', pts(points.pray), `Once per ${duration(cooldowns.pray)}`, <a href="commands.html#pray"><Cmd>/pray</Cmd></a>],
            [
              'Paschal reply',
              pts(points['paschal-reply']),
              'Once per greeting',
              <>
                Answering “Christ is Risen!” in chat during the <a href="calendar.html#paschal">Paschal season</a>
              </>,
            ],
            ['Almsgiving', pts(points.alms), `Once per ${duration(cooldowns.alms)}`, 'Another player picks up an item you dropped'],
            ['Foul language', pts(points.profanity), 'Once per message', 'A listed word in chat'],
            [
              'Breaking the fast',
              pts(points['break-fast']),
              'Every item eaten',
              <>
                Eating forbidden food on a <a href="calendar.html">fast day</a>
              </>,
            ],
            ['Slaying a villager', pts(points['kill-villager']), 'Every kill', 'Killing a villager'],
            ['Slaying a tamed animal', pts(points['kill-pet']), 'Every kill', 'Killing any tamed animal'],
            ['Murder', pts(points['kill-player']), 'Every kill', 'Killing another player'],
          ]}
        />
      </Section>

      <Section {...s.alms}>
        <p>
          Drop an item (<kbd>Q</kbd>) for another player to pick up.
        </p>
        <Details summary="Mechanics">
          <ul>
            <li>The giver must still be online at pickup.</li>
            <li>At most one reward per {duration(cooldowns.alms, 'long')}.</li>
            <li>Pickups by mobs or hoppers don't count.</li>
          </ul>
        </Details>
      </Section>

      <Section {...s.paschal}>
        <p>
          From Pascha to the eve of Ascension, answer <strong>“Christ is Risen!”</strong> with <strong>“Truly He is Risen!”</strong> within a minute
          to gain virtue.
        </p>
        <Details summary="Accepted phrases">
          <DataTable
            columns={['Language', 'Greeting', 'Reply']}
            rows={[
              ['English', 'Christ is risen', 'Truly he is risen / Indeed he is risen'],
              ['Greek', 'Χριστὸς ἀνέστη', 'Ἀληθῶς ἀνέστη'],
              ['Church Slavonic', 'Христос воскресе', 'Воистину воскресе'],
            ]}
          />
          <p>Case and surrounding words don't matter.</p>
        </Details>
        <Details summary="Rules">
          <ul>
            <li>Only the latest greeting counts; you can't answer your own.</li>
            <li>One reward per greeting, and at most one every {duration(cooldowns['paschal-reply'], 'long')}.</li>
            <li>The greeter earns nothing; repliers do.</li>
          </ul>
        </Details>
      </Section>

      <Section {...s.sins}>
        <Details summary="Killing">
          <ul>
            <li>Only direct player kills count.</li>
            <li>Wandering traders and zombie villagers aren't villagers.</li>
            <li>Any tamed animal counts, including your own.</li>
          </ul>
        </Details>
        <Details summary="Breaking the fast">
          <p>
            Applied per forbidden item eaten; the food isn't blocked. See <a href="calendar.html#foods">forbidden foods</a>.
          </p>
        </Details>
        <Details summary="Foul language">
          <p>
            Whole words from the server's list (default{' '}
            <CodeList items={config.profanity} />
            ), once per message.
          </p>
        </Details>
      </Section>

      <Section {...s.confession}>
        <p>
          <Cmd>/confess</Cmd> within {radius} blocks of a lectern resets a negative score to 0. <a href="commands.html#confess">Details</a>
        </p>
      </Section>

      <SeeAlso
        links={[
          ['commands.html', 'Commands'],
          ['calendar.html', 'Fasting & feasts'],
          ['admin.html#config', 'Changing point values'],
        ]}
      />
    </>
  ),
});
