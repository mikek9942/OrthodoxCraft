// Post-build check: every href/src in dist/*.html is external, or resolves to a file in dist
// (and, for page.html#anchor or #anchor, to an element with that id).
import { existsSync, readdirSync, readFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';

const dist = fileURLToPath(new URL('../dist/', import.meta.url));
const pages = readdirSync(dist).filter((f) => f.endsWith('.html'));
if (pages.length === 0) throw new Error('dist has no pages; run the build first');

const html = Object.fromEntries(pages.map((f) => [f, readFileSync(dist + f, 'utf8')]));
const ids = (file) => new Set([...html[file].matchAll(/\sid="([^"]+)"/g)].map((m) => m[1]));
const decode = (s) => s.replace(/&amp;/g, '&');

const errors = [];
let checked = 0;
for (const [file, text] of Object.entries(html)) {
  for (const [, attr, raw] of text.matchAll(/\s(href|src)="([^"]*)"/g)) {
    const url = decode(raw);
    if (/^[a-z][a-z0-9+.-]*:|^\/\//i.test(url)) continue; // external
    checked++;
    const [path, anchor] = url.split('#');
    const target = path === '' ? file : path.split('?')[0];
    if (!existsSync(dist + target)) {
      errors.push(`${file}: ${attr}="${url}" -> missing ${target}`);
      continue;
    }
    if (anchor && target.endsWith('.html') && !ids(target).has(anchor)) errors.push(`${file}: ${attr}="${url}" -> no #${anchor} in ${target}`);
  }
}

if (errors.length) {
  console.error(errors.join('\n'));
  process.exit(1);
}
console.log(`links ok: ${checked} internal links in ${pages.length} pages`);
