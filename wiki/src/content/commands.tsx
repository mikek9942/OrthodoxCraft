import { adminPermission, config, message, titleFor } from '../data/plugin';
import { Cmd, CodeBlock, DataTable, Details, Lead, Points, SeeAlso, Section, definePage, duration } from '../kit';

const { cooldowns } = config;
const radius = config.confession['lectern-radius'];

// Sample output, built from messages.yml so it matches what players see.
const virtueSample = message('virtue.show', { player: 'Seraphim', title: titleFor(64), score: 64 });
const fastSample = [
  message('fast-command.date-reason', { date: '2026-11-30', reason: 'Nativity Fast' }),
  message('fast-command.rule', { rule: message('fast.fish') }),
  message('fast-command.pascha', { date: '2026-04-12' }),
].join('\n');

const perm = <Cmd>{adminPermission}</Cmd>;

export default definePage({
  slug: 'commands',
  title: 'Commands',
  nav: { group: 'Guide', label: 'Commands', order: 2 },
  description: '/pray, /confess, /virtue, /fast',
  Body: () => (
    <>
      <h1>Commands</h1>
      <Lead>
        Only <Cmd>/virtue set</Cmd> and <Cmd>/oc</Cmd> need a permission.
      </Lead>

      <DataTable
        columns={['Command', 'What it does', 'Cooldown', 'Who']}
        rows={[
          [<a href="#pray"><Cmd>/pray</Cmd></a>, 'Pray; virtue and a short heal', duration(cooldowns.pray), 'Players'],
          [<a href="#confess"><Cmd>/confess</Cmd></a>, 'Reset a negative score to 0, near a lectern', duration(cooldowns.confess), 'Players'],
          [<a href="#virtue"><Cmd>/virtue</Cmd></a>, "Show your or another player's score and title", 'None', 'Everyone'],
          [<a href="#virtue"><Cmd>/virtue set</Cmd></a>, "Set a player's score", 'None', perm],
          [<a href="#fast"><Cmd>/fast</Cmd></a>, "Show today's fasting rule and feast", 'None', 'Everyone'],
          [<a href="#oc"><Cmd>/oc</Cmd></a>, 'Reload config and messages; show version', 'None', perm],
        ]}
      />

      <Section id="pray" title="/pray">
        <p>
          <em>“{message('pray.prayer')}”</em>
        </p>
        <p>
          A bell rings: <Points value={config.points.pray} /> virtue and Regeneration I for 10 s.
        </p>
        <Details summary="Cooldown behaviour">
          <p>
            {duration(cooldowns.pray, 'long')}. During it, <Cmd>/pray</Cmd> only shows the time left. Survives logouts and restarts.
          </p>
        </Details>
      </Section>

      <Section id="confess" title="/confess">
        <p>Near a lectern, resets a negative score to 0. Once per {duration(cooldowns.confess, 'long').replace(/^1 /, '')}.</p>
        <Details summary="Mechanics">
          <ul>
            <li>The lectern must be within {radius} blocks in any direction.</li>
            <li>At 0 or above, nothing happens and no cooldown starts.</li>
            <li>
              Any lectern works; a priest requirement is <a href="roadmap.html#planned">planned</a>.
            </li>
          </ul>
        </Details>
      </Section>

      <Section id="virtue" title="/virtue">
        <p>
          e.g. <Cmd>{virtueSample}</Cmd>
        </p>
        <CodeBlock>
          {`/virtue                       your own score
/virtue <player>              another online player's score
/virtue set <player> <score>  set a score (admins)`}
        </CodeBlock>
        <Details summary="Notes">
          <ul>
            <li>The player must be online.</li>
            <li>
              <Cmd>set</Cmd> needs {perm} (ops by default).
            </li>
          </ul>
        </Details>
      </Section>

      <Section id="fast" title="/fast">
        <p>Today's fasting rule, any feast, and this year's Pascha.</p>
        <CodeBlock>{fastSample}</CodeBlock>
        <p>Uses the real date in the server's timezone, not the in-game day.</p>
      </Section>

      <Section id="oc" title="/oc">
        <p>
          <Cmd>/oc reload</Cmd> applies changes to <Cmd>config.yml</Cmd> and <Cmd>messages.yml</Cmd>. <Cmd>/oc version</Cmd> shows the plugin
          version. Alias of <Cmd>/orthodoxcraft</Cmd>.
        </p>
      </Section>

      <SeeAlso
        links={[
          ['virtue.html', 'Virtue system'],
          ['admin.html#config', 'Changing cooldowns and points'],
        ]}
      />
    </>
  ),
});
