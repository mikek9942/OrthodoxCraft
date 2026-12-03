/// <reference types="vitest/config" />
import { readFile } from 'node:fs/promises';
import { resolve } from 'node:path';
import { defineConfig, type Plugin } from 'vite';
import { parse } from 'yaml';

const stylesheet = resolve(__dirname, 'src/kit/wiki.css');

/** Imports *.yml files as parsed JSON at build time (used for the plugin's resources). */
function yamlPlugin(): Plugin {
  return {
    name: 'oc-yaml',
    transform(code, id) {
      if (!/\.ya?ml$/.test(id.split('?')[0])) return null;
      return { code: `export default ${JSON.stringify(parse(code))};`, map: null };
    },
  };
}

/** Dev only: serves /, /<slug>.html (rendered fresh per request) and /wiki.css, like the static build. Reload to see changes. */
function devPages(): Plugin {
  return {
    name: 'oc-dev-pages',
    configureServer(server) {
      server.middlewares.use(async (req, res, next) => {
        const path = (req.url ?? '/').split('?')[0];
        try {
          if (path === '/wiki.css') {
            res.setHeader('Content-Type', 'text/css');
            return res.end(await readFile(stylesheet));
          }
          const m = path === '/' ? ['', 'index'] : /^\/([\w-]+)\.html$/.exec(path);
          if (!m) return next();
          const mod = await server.ssrLoadModule('/src/entry-server.tsx');
          if (!mod.hasPage(m[1])) return next();
          res.setHeader('Content-Type', 'text/html');
          res.end(mod.renderPage(m[1]));
        } catch (e) {
          server.ssrFixStacktrace(e as Error);
          next(e);
        }
      });
    },
  };
}

export default defineConfig({
  plugins: [yamlPlugin(), devPages()],
  server: { fs: { allow: [resolve(__dirname, '..')] } },
  test: { environment: 'node' },
});
