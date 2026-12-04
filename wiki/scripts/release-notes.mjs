// Prints GitHub release notes (Markdown) for a version from src/data/changelog.ts.
// Usage: node wiki/scripts/release-notes.mjs 0.5.0
// Fails unless a released entry has that version, so a tag can't ship without its changelog. Backports (e.g. 0.4.1) work.
import { readFile } from 'node:fs/promises';
import ts from 'typescript';

const WIKI_URL = 'https://mikek9942.github.io/OrthodoxCraft/';

const version = process.argv[2];
if (!version) {
  console.error('usage: release-notes.mjs <version>');
  process.exit(2);
}

const source = await readFile(new URL('../src/data/changelog.ts', import.meta.url), 'utf8');
const js = ts.transpileModule(source, { compilerOptions: { module: ts.ModuleKind.ESNext, target: ts.ScriptTarget.ES2022 } }).outputText;
const { releases } = await import(`data:text/javascript;base64,${Buffer.from(js).toString('base64')}`);

const entry = releases.find((e) => e.version === version);
if (!entry) {
  console.error(`release-notes: no released changelog entry for v${version}. Rename Unreleased to ${version} with a date in wiki/src/data/changelog.ts.`);
  process.exit(1);
}

// Items use `code` and [label](href); relative hrefs point into the wiki.
const absolute = (item) => item.replace(/\]\((?![a-z]+:)([^)]+)\)/g, (_, href) => `](${new URL(href, WIKI_URL)})`);
console.log(entry.items.map((item) => `- ${absolute(item)}`).join('\n'));
console.log(`\nFull notes: ${WIKI_URL}roadmap.html#changelog`);
