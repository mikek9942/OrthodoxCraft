import { describe, expect, it } from 'vitest';
import { changelog } from '../src/data/changelog';
import { pages, renderBody } from '../src/entry-server';
import { site } from '../src/site';

const rendered = new Map(pages.map((p) => [p.slug, renderBody(p.slug)]));

const ids = (html: string) => new Set([...html.matchAll(/\sid="([^"]+)"/g)].map((m) => m[1]));

describe('registry', () => {
  it('has unique slugs and exactly one home page', () => {
    const slugs = pages.map((p) => p.slug);
    expect(new Set(slugs).size).toBe(slugs.length);
    expect(pages.filter((p) => p.home)).toHaveLength(1);
  });

  it('puts every page in a known nav group', () => {
    for (const p of pages) expect(site.navGroups as readonly string[]).toContain(p.nav.group);
  });
});

describe.each(pages.map((p) => p.slug))('%s.html', (slug) => {
  const html = rendered.get(slug)!;

  it('renders content', () => {
    expect(html).toContain('<h1');
    expect(html).toContain(`href="${slug}.html" aria-current="page"`);
  });

  it('links only to registered pages and existing anchors', () => {
    for (const [, file, hash] of html.matchAll(/href="([^"#:]*\.html)(?:#([^"]*))?"/g)) {
      const target = file.replace(/\.html$/, '');
      expect(rendered.has(target), `${slug} links to unknown page ${file}`).toBe(true);
      if (hash) expect(ids(rendered.get(target)!).has(hash), `${slug} links to missing #${hash} in ${file}`).toBe(true);
    }
    for (const [, hash] of html.matchAll(/href="#([^"]+)"/g)) {
      expect(ids(html).has(hash), `${slug} links to missing #${hash}`).toBe(true);
    }
  });

  it('has unique ids', () => {
    const all = [...html.matchAll(/\sid="([^"]+)"/g)].map((m) => m[1]);
    expect(new Set(all).size).toBe(all.length);
  });
});

describe('changelog', () => {
  it('is newest first and the version shows on every page', () => {
    const versions = changelog.map((e) => e.version.split('.').map(Number));
    for (let i = 1; i < versions.length; i++) {
      const [a, b] = [versions[i - 1], versions[i]];
      expect(a[0] * 1e6 + a[1] * 1e3 + a[2]).toBeGreaterThan(b[0] * 1e6 + b[1] * 1e3 + b[2]);
    }
    for (const html of rendered.values()) expect(html.replace(/<!-- -->/g, '')).toContain(`Plugin v${changelog[0].version}`);
  });
});
