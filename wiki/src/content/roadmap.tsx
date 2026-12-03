import { changelog, latest } from '../data/changelog';
import { shipped } from '../data/features';
import { Badge, Callout, Changelog, Cmd, DataTable, Infobox, Inline, SeeAlso, Section, ShippedBadge, Toc, date, definePage, sections } from '../kit';

const s = sections({
  current: 'Current features',
  planned: 'Planned',
  ideas: 'Ideas',
  limitations: 'Known limitations',
  changelog: 'Changelog',
});

const planned = [
  ['Server resource pack', 'Downloads automatically on join. Custom textures for icons, prayer ropes, censers and holy water using vanilla base items.'],
  ['Church bell and chant sounds', 'Part of the resource pack; used by `/pray`, `/confess` and feasts.'],
  ['Priest NPC for confession', 'Uses the Citizens plugin, as an alternative to the lectern.'],
  ['Score display', 'Sidebar or tab-list title, and PlaceholderAPI placeholders for other plugins.'],
  ['Feast-day server events', 'Broadcasts, bells and small bonuses on great feasts.'],
  ['Offline player lookup', "`/virtue` for players who aren't online, and a leaderboard."],
];

const ideas = [
  'Prayer rope item that counts prayers as you use it',
  'Icons in item frames that grant a small blessing when venerated',
  'Recognising a consecrated church build (dome, altar, iconostasis)',
];

export default definePage({
  slug: 'roadmap',
  title: 'Current & Future',
  nav: { group: 'Server', label: 'Current & future', order: 1 },
  description: 'Shipped, planned, known issues, changelog',
  Body: () => (
    <>
      <Infobox
        caption="Development"
        rows={[
          ['Current version', latest.version],
          ['Released', date(latest.date, 'short')],
          ['Shipped features', String(shipped.length)],
          ['Next focus', 'Resource pack, priest NPC'],
        ]}
      />

      <h1>Current &amp; future</h1>
      <Callout title="Updated every release." />

      <Toc items={s.list} />

      <Section {...s.current}>
        <DataTable
          columns={['Feature', 'Status', 'Page']}
          rows={shipped.map((f) => [<Inline text={f.feature} />, <ShippedBadge since={f.since} />, <a href={f.href}>{f.page}</a>])}
        />
      </Section>

      <Section {...s.planned}>
        <DataTable
          columns={['Feature', 'Status', 'Notes']}
          rows={planned.map(([feature, notes]) => [feature, <Badge variant="planned">Planned</Badge>, <Inline text={notes} />])}
        />
      </Section>

      <Section {...s.ideas}>
        <p>Not committed. Community suggestions land here.</p>
        <ul>
          {ideas.map((idea) => (
            <li key={idea}>
              {idea} <Badge variant="idea">Idea</Badge>
            </li>
          ))}
        </ul>
      </Section>

      <Section {...s.limitations}>
        <ul>
          <li>Cake eaten from a placed cake block isn't detected as breaking the fast.</li>
          <li>Forbidden food isn't blocked; each item eaten costs virtue, with no cap.</li>
          <li>
            <Cmd>/virtue &lt;player&gt;</Cmd> only works for online players.
          </li>
          <li>Alms and prayer can still be farmed slowly; daily caps are under discussion.</li>
          <li>Pascha is only calculated correctly for 1900–2099.</li>
          <li>Only four saints relax a Wednesday or Friday fast; the full list is still being checked against the GOARCH calendar.</li>
          <li>Saints' days don't yet relax the Apostles' Fast.</li>
        </ul>
      </Section>

      <Section {...s.changelog}>
        <Changelog entries={changelog} />
      </Section>

      <SeeAlso
        links={[
          ['index.html', 'Main page'],
          ['admin.html', 'Admin & config'],
        ]}
      />
    </>
  ),
});
