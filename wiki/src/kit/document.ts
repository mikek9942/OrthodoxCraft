import { site } from '../site';

/** Path of the stylesheet, relative to each page (the site is served from a sub-path). */
export const STYLESHEET = 'wiki.css';

const escape = (s: string) => s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');

/**
 * The static HTML document around a prerendered page. Pages ship no JavaScript.
 * (To add an interactive island later: bundle a client entry and add its <script> here.)
 */
export function renderDocument({ title, body }: { title: string; body: string }): string {
  return `<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1, viewport-fit=cover">
<title>${escape(title)}</title>
<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link rel="stylesheet" href="${escape(site.fonts)}">
<link rel="stylesheet" href="${STYLESHEET}">
</head>
<body>
${body}
</body>
</html>
`;
}
