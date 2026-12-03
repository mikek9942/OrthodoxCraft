import { renderToString } from 'react-dom/server';
import { pages } from './content/registry';
import { Layout, documentTitle, renderDocument, type Assets } from './kit';

export { pages };

export const hasPage = (slug: string) => pages.some((p) => p.slug === slug);

/** Just the page markup (what the client hydrates). */
export function renderBody(slug: string): string {
  const page = pages.find((p) => p.slug === slug);
  if (!page) throw new Error(`No page ${slug}`);
  return renderToString(<Layout page={page} pages={pages} />);
}

/** The complete static HTML file for a page. */
export function renderPage(slug: string, assets: Assets): string {
  const page = pages.find((p) => p.slug === slug)!;
  return renderDocument({ title: documentTitle(page), slug, body: renderBody(slug), assets });
}
