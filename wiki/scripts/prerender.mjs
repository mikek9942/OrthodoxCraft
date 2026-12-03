// Writes dist/<slug>.html for every registered page from the SSR build, plus dist/wiki.css. No JavaScript is shipped.
import { copyFile, mkdir, rm, writeFile } from 'node:fs/promises';
import { fileURLToPath, pathToFileURL } from 'node:url';

const root = fileURLToPath(new URL('..', import.meta.url));
const dist = `${root}dist`;
const ssrDir = `${root}dist-ssr`;

await rm(dist, { recursive: true, force: true });
await mkdir(dist);

const { pages, renderPage, STYLESHEET } = await import(pathToFileURL(`${ssrDir}/entry-server.js`).href);
await copyFile(`${root}src/kit/wiki.css`, `${dist}/${STYLESHEET}`);
for (const page of pages) {
  await writeFile(`${dist}/${page.slug}.html`, renderPage(page.slug));
  console.log(`prerendered ${page.slug}.html`);
}
await rm(ssrDir, { recursive: true, force: true });
