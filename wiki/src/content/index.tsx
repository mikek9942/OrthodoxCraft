import { command, mainCommands } from '../data/commands';
import { pluginVersion } from '../data/changelog';
import { config } from '../data/plugin';
import { site } from '../site';
import { Callout, Cmd, CodeStack, Infobox, Lead, PageLink, Portal, Section, definePage, duration } from '../kit';

/** Quick start, in the order a new player needs them. */
const quickStart: [name: string, text: string][] = [
  ['/fast', 'what you may eat today'],
  ['/pray', `virtue and a short heal, every ${duration(config.cooldowns[command('/pray').cooldown!], 'long')}`],
  ['/virtue', 'your score, title and its effects'],
  ['/confess', 'at a lectern or priest, recovers part of a negative score'],
];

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
          ['Commands', <CodeStack items={mainCommands.map((c) => c.name)} />],
        ]}
      />

      <h1>{site.name}</h1>
      <Lead>
        <strong>{site.name}</strong> brings Orthodox Christian life to the server: a <PageLink to="virtue">virtue score</PageLink>, the{' '}
        <PageLink to="calendar">fasting calendar</PageLink>, confession and the Paschal greeting.
      </Lead>

      <Section id="quick-start" title="Quick start for players">
        <ul>
          {quickStart.map(([name, text]) => (
            <li key={name}>
              <Cmd>{command(name).name}</Cmd> · {text}
            </li>
          ))}
        </ul>
        <Callout title="Costs virtue:">
          killing villagers, pets or players, eating forbidden food on a fast day, and swearing. <PageLink to="virtue#deeds">Full table</PageLink>
        </Callout>
      </Section>

      <Section id="pages" title="Wiki pages">
        <Portal />
      </Section>
    </>
  ),
});
