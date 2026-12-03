import { site } from '../site';

export interface Assets {
  scripts: string[];
  styles: string[];
  preloads?: string[];
}

const escape = (s: string) => s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');

/** The static HTML document around a prerendered page. The client hydrates #root. */
export function renderDocument({ title, slug, body, assets }: { title: string; slug: string; body: string; assets: Assets }): string {
  const styles = assets.styles.map((h) => `<link rel="stylesheet" href="${escape(h)}">`);
  const preloads = (assets.preloads ?? []).map((h) => `<link rel="modulepreload" crossorigin href="${escape(h)}">`);
  const scripts = assets.scripts.map((h) => `<script type="module" crossorigin src="${escape(h)}"></script>`);
  return `<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1, viewport-fit=cover">
<title>${escape(title)}</title>
<meta name="claude:viewport-fit-sides" content="cover">
<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link rel="stylesheet" href="${escape(site.fonts)}">
${[...styles, ...preloads, ...scripts].join('\n')}
</head>
<body>
<div id="root" data-page="${escape(slug)}">${body}</div>
</body>
</html>
`;
}
