// Writes dist/<slug>.html for every registered page, using the SSR build and the client manifest.
import { readFile, rm, writeFile } from 'node:fs/promises';
import { fileURLToPath, pathToFileURL } from 'node:url';

const root = fileURLToPath(new URL('..', import.meta.url));
const dist = `${root}dist`;
const ssrEntry = `${root}dist-ssr/entry-server.js`;

const manifest = JSON.parse(await readFile(`${dist}/.vite/manifest.json`, 'utf8'));
const entry = manifest['src/entry-client.tsx'];
if (!entry) throw new Error('entry-client missing from the Vite manifest');

// Relative URLs: the site is served from a sub-path (/OrthodoxCraft/).
const preloads = (entry.imports ?? []).map((key) => manifest[key].file);
const assets = { scripts: [entry.file], styles: entry.css ?? [], preloads };

const { pages, renderPage } = await import(pathToFileURL(ssrEntry).href);
for (const page of pages) {
  await writeFile(`${dist}/${page.slug}.html`, renderPage(page.slug, assets));
  console.log(`prerendered ${page.slug}.html`);
}
await rm(`${root}dist-ssr`, { recursive: true, force: true });
await rm(`${dist}/.vite`, { recursive: true, force: true });
