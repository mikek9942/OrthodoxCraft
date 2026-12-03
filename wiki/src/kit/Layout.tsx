import { pluginVersion } from '../data/changelog';
import { site } from '../site';
import { SiteContext } from './SiteContext';
import type { Page } from './types';

export const href = (page: Page) => `${page.slug}.html`;

/** Sidebar pages grouped in site.navGroups order, each group sorted by nav.order. */
export function navGroups(pages: Page[]): { group: string; pages: Page[] }[] {
  return site.navGroups.map((group) => ({
    group,
    pages: pages.filter((p) => p.nav.group === group).sort((a, b) => a.nav.order - b.nav.order),
  }));
}

export function homePage(pages: Page[]): Page {
  const home = pages.find((p) => p.home);
  if (!home) throw new Error('No page in the registry has home: true');
  return home;
}

/** Browser-tab title. */
export function documentTitle(page: Page): string {
  return page.home ? site.wikiName : `${page.title} · ${site.wikiName}`;
}

/** The whole page chrome: header, sidebar nav, version line, breadcrumb, article, footer. */
export function Layout({ page, pages }: { page: Page; pages: Page[] }) {
  const home = homePage(pages);
  const crumb = page.home || page.breadcrumb === false ? null : (page.breadcrumb ?? page.nav.label);
  const Body = page.Body;
  return (
    <SiteContext.Provider value={{ page, pages }}>
      <header className="site-header">
        <div className="inner">
          <a className="wordmark" href={href(home)}>
            <span className="cross">☦</span>
            {site.wikiName}
          </a>
          <span className="tag">{site.tagline}</span>
        </div>
      </header>
      <div className="shell">
        <aside className="sidebar">
          <nav aria-label="Wiki">
            {navGroups(pages).map(({ group, pages: items }) => (
              <NavGroup key={group} group={group} items={items} current={page} />
            ))}
          </nav>
          <p className="version">
            Plugin v{pluginVersion} · Paper {site.paperVersion}
          </p>
        </aside>
        <main className="article">
          {crumb && (
            <p className="breadcrumb">
              <a href={href(home)}>{home.nav.label}</a> › {crumb}
            </p>
          )}
          <Body />
        </main>
      </div>
      <footer className="site-footer">
        {site.name} wiki · documents plugin v{pluginVersion} · updated with every release
      </footer>
    </SiteContext.Provider>
  );
}

function NavGroup({ group, items, current }: { group: string; items: Page[]; current: Page }) {
  return (
    <>
      <h2>{group}</h2>
      <ul>
        {items.map((p) => (
          <li key={p.slug}>
            <a href={href(p)} aria-current={p.slug === current.slug ? 'page' : undefined}>
              {p.nav.label}
            </a>
          </li>
        ))}
      </ul>
    </>
  );
}
