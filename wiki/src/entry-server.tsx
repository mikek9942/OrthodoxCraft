import { renderToStaticMarkup } from 'react-dom/server';
import { pages } from './content/registry';
import { pluginVersion } from './data/changelog';
import { Layout, documentTitle, renderDocument } from './kit';

export { pages };
export { STYLESHEET } from './kit';

export const hasPage = (slug: string) => pages.some((p) => p.slug === slug);

/** Just the page markup (header, sidebar, article, footer). */
export function renderBody(slug: string): string {
  const page = pages.find((p) => p.slug === slug);
  if (!page) throw new Error(`No page ${slug}`);
  return renderToStaticMarkup(<Layout page={page} pages={pages} version={pluginVersion} />);
}

/** The complete static HTML file for a page. */
export function renderPage(slug: string): string {
  const page = pages.find((p) => p.slug === slug)!;
  return renderDocument({ title: documentTitle(page), body: renderBody(slug) });
}
