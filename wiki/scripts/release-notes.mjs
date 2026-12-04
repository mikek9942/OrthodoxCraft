// Prints GitHub release notes (Markdown) for a version from src/data/changelog.ts.
// Usage: node wiki/scripts/release-notes.mjs 0.5.0
// Fails unless the version is the newest released entry, so a tag can't ship without its changelog.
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
const { latest } = await import(`data:text/javascript;base64,${Buffer.from(js).toString('base64')}`);

if (latest.version !== version) {
  console.error(`release-notes: tag v${version} is not the newest released changelog entry (${latest.version}). Add or fix it in wiki/src/data/changelog.ts.`);
  process.exit(1);
}

// Items use `code` and [label](href); relative hrefs point into the wiki.
const absolute = (item) => item.replace(/\]\((?![a-z]+:)([^)]+)\)/g, (_, href) => `](${new URL(href, WIKI_URL)})`);
console.log(latest.items.map((item) => `- ${absolute(item)}`).join('\n'));
console.log(`\nFull notes: ${WIKI_URL}roadmap.html#changelog`);
