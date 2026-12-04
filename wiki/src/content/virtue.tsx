import { PASCHAL_PHRASES, PASCHAL_REPLY_SECONDS } from '../data/constants';
import { config, confessed, effects, titleFor } from '../data/plugin';
import {
  Cmd,
  CodeList,
  DataTable,
  Details,
  Infobox,
  Lead,
  PageLink,
  Points,
  SeeAlso,
  Section,
  Toc,
  definePage,
  duration,
  num,
  sections,
} from '../kit';

const { points, cooldowns, virtue } = config;
const radius = config.confession['lectern-radius'];
const { 'recover-percent': recoverPercent, 'recover-max': recoverMax } = config.confession;
const selfDefence = config.sins['self-defence-seconds'];
/** The Paschal reply window: "a minute", "2 minutes", "90 seconds". */
const replyWindow =
  PASCHAL_REPLY_SECONDS === 60 ? 'a minute' : PASCHAL_REPLY_SECONDS % 60 === 0 ? `${PASCHAL_REPLY_SECONDS / 60} minutes` : duration(PASCHAL_REPLY_SECONDS, 'long');

const s = sections({
  titles: 'Titles and effects',
  display: 'Seeing your score',
  pace: 'Gaining and losing',
  deeds: 'Deeds and point values',
  alms: 'Almsgiving',
  paschal: 'The Paschal greeting',
  sins: 'How sins are detected',
  confession: 'Confession',
});

/** Score band for each title, e.g. "60 to 89"; the ends use the configured min and max. */
const titleRows = config.titles.map((t, i, all) => {
  const from = Math.max(t.min, virtue.min);
  const to = i === 0 ? virtue.max : all[i - 1].min - 1;
  return [t.name, `${num(from)} to ${num(to)}`, effects(t)];
});

/** Successive confessions from a deep negative score. */
const confessionSteps = [-80];
while (confessionSteps.length < 4) confessionSteps.push(confessed(confessionSteps[confessionSteps.length - 1]));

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
          ['Range', `${num(virtue.min)} to ${num(virtue.max)}`],
          ['Daily gain cap', `${virtue['daily-gain-cap']} virtue`],
          ['Saved', 'In player data; survives restarts'],
          ['Check with', <Cmd>/virtue</Cmd>],
          [
            'Recover',
            <>
              <Cmd>/confess</Cmd> at a lectern or priest, daily
            </>,
          ],
          ['Shown in', 'Tab list; sidebar or bar with /virtue hud'],
        ]}
      />

      <h1>Virtue system</h1>
      <Lead>
        Good deeds raise your <strong>virtue score</strong>, sins lower it. Your score sets your title, and your title blesses or burdens
        you.
      </Lead>
      <p>
        Changes show above the hotbar, e.g. <Points value={points.pray} suffix="virtue" /> (prayer).
      </p>

      <Toc items={s.list} />

      <Section {...s.titles}>
        <DataTable columns={['Title', 'Score', 'Effects']} rows={titleRows} />
        <p>♥ is extra or lost hearts of health. Luck improves fishing catches and loot chests. Effects change as soon as your title does.</p>
      </Section>

      <Section {...s.display}>
        <ul>
          <li>
            <strong>Tab list:</strong> your title and score at the bottom, everyone's title after their name.
          </li>
          <li>
            <strong>Sidebar:</strong> <Cmd>/virtue hud</Cmd> shows title, score, today's gain and the next title. Run it again to hide it.
            Other plugins' sidebars and scores are hidden while it's on; team colours stay. If another plugin takes over the scoreboard,
            the sidebar steps aside until you run <Cmd>/virtue hud sidebar</Cmd> again.
          </li>
          <li>
            <strong>Bar:</strong> <Cmd>/virtue hud bar</Cmd> shows title and score at the top of the screen. It fills as you near the next
            title: green when the title's effects add up to a blessing, red for a burden, white otherwise.
          </li>
          <li>
            <strong>Above the hotbar:</strong> each change as it happens.
          </li>
        </ul>
      </Section>

      <Section {...s.pace}>
        <ul>
          <li>Everyone starts at 0.</li>
          <li>
            You can gain at most <strong>{virtue['daily-gain-cap']} virtue a day</strong>. Losses have no cap.
          </li>
          <li>
            On Pascha and the <PageLink to="calendar#feasts">great feasts</PageLink>, the cap is {virtue['feast-daily-gain-cap']}.
          </li>
          <li>From {num(virtue['halve-gains-from'])} up, every gain is halved (rounded up).</li>
          <li>Your score only changes through what you do. It never drifts on its own.</li>
        </ul>
      </Section>

      <Section {...s.deeds}>
        <p>
          Defaults; admins can change them in <PageLink to="admin#config">config.yml</PageLink>.
        </p>
        <DataTable
          columns={['Deed', { label: 'Points', num: true }, 'Limit', 'Trigger']}
          rows={[
            [
              'Prayer',
              <Points value={points.pray} />,
              `Once per ${duration(cooldowns.pray)}`,
              <PageLink to="commands#pray">
                <Cmd>/pray</Cmd>
              </PageLink>,
            ],
            [
              'Paschal reply',
              <Points value={points['paschal-reply']} />,
              `Once per ${duration(cooldowns['paschal-reply'])}`,
              <>
                Answering “Christ is Risen!” in chat during the <PageLink to="calendar#paschal">Paschal season</PageLink>
              </>,
            ],
            ['Almsgiving', <Points value={points.alms} />, `Once per ${duration(cooldowns.alms)}`, 'Another player picks up an item you dropped'],
            ['Foul language', <Points value={points.profanity} />, 'Once per message', 'A listed word in chat'],
            [
              'Breaking the fast',
              <Points value={points['break-fast']} />,
              'Every item eaten',
              <>
                Eating forbidden food on a <PageLink to="calendar">fast day</PageLink>
              </>,
            ],
            ['Slaying a villager', <Points value={points['kill-villager']} />, 'Every kill', 'Killing a villager'],
            ['Slaying a tamed animal', <Points value={points['kill-pet']} />, 'Every kill', 'Killing any tamed animal'],
            ['Murder', <Points value={points['kill-player']} />, 'Every kill', 'Killing another player'],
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
          From Pascha to the eve of Ascension, answer <strong>“Christ is Risen!”</strong> with <strong>“Truly He is Risen!”</strong> within {replyWindow} to gain
          virtue.
        </p>
        <Details summary="Accepted phrases">
          <DataTable
            columns={['Language', 'Greeting', 'Reply']}
            rows={PASCHAL_PHRASES.map((p) => [p.language, p.greeting.join(' / '), p.reply.join(' / ')])}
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
            <li>Killing a player who hit you in the last {selfDefence} seconds is self-defence and costs nothing.</li>
          </ul>
        </Details>
        <Details summary="Breaking the fast">
          <p>
            Applied per forbidden item eaten. The food isn't blocked, so check <Cmd>/fast</Cmd>. See{' '}
            <PageLink to="calendar#foods">forbidden foods</PageLink>.
          </p>
        </Details>
        <Details summary="Foul language">
          <p>
            Whole words from the server's list (default <CodeList items={config.profanity} />
            ), once per message.
          </p>
        </Details>
      </Section>

      <Section {...s.confession}>
        <p>
          <Cmd>/confess</Cmd> within {radius} blocks of a lectern or a priest, or right-clicking a priest, recovers {recoverPercent}% of a negative score, at most {recoverMax}, once a day. It
          never takes you above 0. <PageLink to="commands#confess">Details</PageLink>
        </p>
        <p>
          From {num(confessionSteps[0])}, three days of confession: {confessionSteps.map((n) => num(n)).join(' → ')}. Prayer covers the rest.
        </p>
      </Section>

      <SeeAlso links={[{ to: 'commands' }, { to: 'calendar' }, { to: 'admin#config', label: 'Changing point values' }]} />
    </>
  ),
});
