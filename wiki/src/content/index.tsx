import { config } from '../data/plugin';
import { pluginVersion } from '../data/changelog';
import { site } from '../site';
import { Callout, Cmd, CodeStack, Infobox, Lead, Portal, Section, definePage, duration } from '../kit';

export default definePage({
  slug: 'index',
  title: 'Main page',
  home: true,
  nav: { group: 'Guide', label: 'Main page', order: 0 },
  Body: () => (
    <>
      <Infobox
        caption={site.name}
        emblem="☦"
        rows={[
          ['Type', 'Paper server plugin'],
          ['Version', pluginVersion],
          ['Minecraft', site.paperVersion],
          ['Client mods', 'None needed'],
          ['Commands', { className: 'stack', content: <CodeStack items={['/pray', '/confess', '/virtue', '/fast']} /> }],
        ]}
      />

      <h1>{site.name}</h1>
      <Lead>
        <strong>{site.name}</strong> brings Orthodox Christian life to the server: a <a href="virtue.html">virtue score</a>, the{' '}
        <a href="calendar.html">fasting calendar</a>, confession and the Paschal greeting.
      </Lead>

      <Section id="quick-start" title="Quick start for players">
        <ul>
          <li>
            <Cmd>/fast</Cmd> · what you may eat today
          </li>
          <li>
            <Cmd>/pray</Cmd> · virtue and a short heal, every {duration(config.cooldowns.pray, 'long')}
          </li>
          <li>
            <Cmd>/virtue</Cmd> · your score and title
          </li>
          <li>
            <Cmd>/confess</Cmd> · at a lectern, clears a negative score
          </li>
        </ul>
        <Callout title="Costs virtue:">
          killing villagers, pets or players, eating forbidden food on a fast day, and swearing. <a href="virtue.html#deeds">Full table</a>
        </Callout>
      </Section>

      <Section id="pages" title="Wiki pages">
        <Portal />
      </Section>
    </>
  ),
});
