import { command, commands, mainCommands, permissionCommands, usageBlock } from '../data/commands';
import { PRAY_EFFECT } from '../data/constants';
import { isoDate, pascha } from '../data/pascha';
import { adminPermission, config, effects, message, titleFor, titleOf } from '../data/plugin';
import { Cmd, CodeBlock, CodeList, DataTable, Details, Lead, Points, SeeAlso, Section, definePage, duration } from '../kit';

const { cooldowns } = config;
const radius = config.confession['lectern-radius'];
const cooldownOf = (name: string) => cooldowns[command(name).cooldown!];

// Sample output, built from messages.yml so it matches what players see.
const virtueSample = [
  message('virtue.show', { player: 'Seraphim', title: titleFor(64), score: 64 }),
  message('virtue.show-effects', { effects: effects(titleOf(64)) }),
  message('virtue.show-next', { points: config.titles[0].min - 64, title: config.titles[0].name }),
].join('\n');
const sampleDay = '2026-11-30';
const fastSample = [
  message('fast-command.date-reason', { date: sampleDay, reason: 'Nativity Fast' }),
  message('fast-command.rule', { rule: message('fast.fish') }),
  message('fast-command.pascha', { date: isoDate(pascha(Number(sampleDay.slice(0, 4)))) }),
].join('\n');

export default definePage({
  slug: 'commands',
  title: 'Commands',
  nav: { group: 'Guide', label: 'Commands', order: 2 },
  description: mainCommands.map((c) => c.name).join(', '),
  Body: () => (
    <>
      <h1>Commands</h1>
      <Lead>
        Only <CodeList items={permissionCommands.map((c) => c.name)} conjunction="and" /> need a permission.
      </Lead>

      <DataTable
        columns={['Command', 'What it does', 'Cooldown', 'Who']}
        rows={commands.map((c) => [
          <a href={`#${c.anchor}`}>
            <Cmd>{c.name}</Cmd>
          </a>,
          c.summary,
          c.cooldown ? duration(cooldowns[c.cooldown]) : 'None',
          c.permission ? <Cmd>{c.permission}</Cmd> : c.who,
        ])}
      />

      <Section id="pray" title="/pray">
        <p>
          <em>“{message('pray.prayer')}”</em>
        </p>
        <p>
          A bell rings: <Points value={config.points.pray} /> virtue and {PRAY_EFFECT.name} for {duration(config.prayer['regen-seconds'])}.
        </p>
        <Details summary="Cooldown behaviour">
          <p>
            {duration(cooldownOf('/pray'), 'long')}. During it, <Cmd>/pray</Cmd> only shows the time left. Survives logouts and restarts.
          </p>
        </Details>
      </Section>

      <Section id="confess" title="/confess">
        <p>
          Near a lectern or a priest, recovers {config.confession['recover-percent']}% of a negative score, at most {config.confession['recover-max']}. Once per{' '}
          {duration(cooldownOf('/confess'), 'long').replace(/^1 /, '')}.
        </p>
        <Details summary="Mechanics">
          <ul>
            <li>The lectern or priest must be within {radius} blocks in any direction.</li>
            <li>Right-clicking a priest does the same as the command.</li>
            <li>At 0 or above, nothing happens and no cooldown starts.</li>
            <li>
              Admins place priests with <Cmd>/oc priest</Cmd>.
            </li>
          </ul>
        </Details>
      </Section>

      <Section id="virtue" title="/virtue">
        <p>Score, title, title effects, and how far to the next title.</p>
        <CodeBlock>{virtueSample}</CodeBlock>
        <CodeBlock>{usageBlock('virtue')}</CodeBlock>
        <Details summary="Notes">
          <ul>
            <li>For offline players, shows their score when they last played.</li>
            <li>
              The <Cmd>hud</Cmd> choice is remembered across restarts.
            </li>
            <li>
              <Cmd>set</Cmd> needs <Cmd>{adminPermission}</Cmd> (ops by default).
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

      <SeeAlso links={[{ to: 'virtue' }, { to: 'admin#config', label: 'Changing cooldowns and points' }]} />
    </>
  ),
});
