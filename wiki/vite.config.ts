/// <reference types="vitest/config" />
import { resolve } from 'node:path';
import { defineConfig, type Plugin, type ViteDevServer } from 'vite';
import react from '@vitejs/plugin-react';
import { parse } from 'yaml';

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

/** Dev only: serves /, /<slug>.html by server-rendering the page, like the prerender does. */
function devPages(): Plugin {
  return {
    name: 'oc-dev-pages',
    configureServer(server: ViteDevServer) {
      server.middlewares.use(async (req, res, next) => {
        const path = (req.url ?? '/').split('?')[0];
        const m = path === '/' ? ['', 'index'] : /^\/([\w-]+)\.html$/.exec(path);
        if (!m) return next();
        try {
          const mod = await server.ssrLoadModule('/src/entry-server.tsx');
          if (!mod.hasPage(m[1])) return next();
          const html = mod.renderPage(m[1], { scripts: ['/src/entry-client.tsx'], styles: [] });
          res.setHeader('Content-Type', 'text/html');
          res.end(await server.transformIndexHtml(path, html));
        } catch (e) {
          server.ssrFixStacktrace(e as Error);
          next(e);
        }
      });
    },
  };
}

export default defineConfig({
  base: './',
  plugins: [react(), yamlPlugin(), devPages()],
  server: { fs: { allow: [resolve(__dirname, '..')] } },
  build: {
    manifest: true,
    rollupOptions: { input: 'src/entry-client.tsx' },
  },
  test: { environment: 'node' },
});
