import { changelog, latest } from '../data/changelog';
import { ideas, limitations, nextFocus, planned, shipped } from '../data/roadmap';
import { Badge, Callout, Changelog, DataTable, Infobox, Inline, PageLink, SeeAlso, Section, ShippedBadge, Toc, date, definePage, sections } from '../kit';

const s = sections({
  current: 'Current features',
  planned: 'Planned',
  ideas: 'Ideas',
  limitations: 'Known limitations',
  changelog: 'Changelog',
});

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
          ['Next focus', nextFocus],
        ]}
      />

      <h1>Current &amp; future</h1>
      <Callout title="Updated every release." />

      <Toc items={s.list} />

      <Section {...s.current}>
        <DataTable
          columns={['Feature', 'Status', 'Page']}
          rows={shipped.map((f) => [<Inline text={f.feature} />, <ShippedBadge since={f.since} />, <PageLink to={f.link}>{f.label}</PageLink>])}
        />
      </Section>

      <Section {...s.planned}>
        <DataTable
          columns={['Feature', 'Status', 'Notes']}
          rows={planned.map((p) => [p.feature, <Badge variant="planned">Planned</Badge>, <Inline text={p.notes} />])}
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
          {limitations.map((l) => (
            <li key={l}>
              <Inline text={l} />
            </li>
          ))}
        </ul>
      </Section>

      <Section {...s.changelog}>
        <Changelog entries={changelog} />
      </Section>

      <SeeAlso links={[{ to: 'index' }, { to: 'admin' }]} />
    </>
  ),
});
