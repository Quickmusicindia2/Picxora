import fs from 'node:fs';
import http from 'node:http';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { createRequestHandler } from '../backend/src/app.js';
import { createDatabase } from '../backend/src/db.js';
import { seedIfEmpty } from '../backend/src/seed.js';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const ROOT_DIR = path.resolve(__dirname, '..');

const STATIC_MIME = new Map([
  ['.html', 'text/html; charset=utf-8'],
  ['.css', 'text/css; charset=utf-8'],
  ['.js', 'application/javascript; charset=utf-8'],
  ['.jpg', 'image/jpeg'],
  ['.jpeg', 'image/jpeg'],
  ['.png', 'image/png'],
  ['.svg', 'image/svg+xml'],
]);

function serveFile(res, filePath) {
  if (!fs.existsSync(filePath) || fs.statSync(filePath).isDirectory()) {
    return false;
  }
  const ext = path.extname(filePath).toLowerCase();
  const mime = STATIC_MIME.get(ext) || 'application/octet-stream';
  const stat = fs.statSync(filePath);
  res.writeHead(200, {
    'Content-Type': mime,
    'Content-Length': stat.size,
  });
  fs.createReadStream(filePath).pipe(res);
  return true;
}

export function createWebPreviewServer({
  db,
  uploadsDir = path.join(ROOT_DIR, 'backend/uploads'),
  publicDir = path.join(__dirname, 'public'),
  assetsDir = path.join(ROOT_DIR, 'assets'),
} = {}) {
  const apiHandler = createRequestHandler({ db, uploadsDir });

  return http.createServer(async (req, res) => {
    const urlObj = new URL(req.url || '/', `http://${req.headers.host || 'localhost'}`);
    const pathname = urlObj.pathname;

    if (
      pathname.startsWith('/api/') ||
      pathname.startsWith('/uploads/') ||
      pathname === '/health'
    ) {
      return apiHandler(req, res);
    }

    if (req.method === 'GET') {
      if (pathname.startsWith('/assets/')) {
        const safeName = path.basename(pathname);
        const assetPath = path.resolve(assetsDir, safeName);
        if (assetPath.startsWith(path.resolve(assetsDir)) && serveFile(res, assetPath)) {
          return;
        }
      }

      const relPath = pathname === '/' ? 'index.html' : pathname.replace(/^\/+/, '');
      const candidate = path.resolve(publicDir, relPath);
      if (candidate.startsWith(path.resolve(publicDir)) && serveFile(res, candidate)) {
        return;
      }

      // SPA fallback to index.html
      if (serveFile(res, path.join(publicDir, 'index.html'))) {
        return;
      }
    }

    res.writeHead(404, { 'Content-Type': 'text/plain; charset=utf-8' });
    res.end('Not found');
  });
}

if (import.meta.url === `file://${process.argv[1]}`) {
  const PORT = Number(process.env.PORT || 3000);
  const HOST = process.env.HOST || '0.0.0.0';
  const dbPath = process.env.DB_PATH || path.join(ROOT_DIR, 'backend/data/picxora.db');
  const uploadsDir = process.env.UPLOADS_DIR || path.join(ROOT_DIR, 'backend/uploads');

  const db = createDatabase(dbPath);
  if (process.env.SKIP_SEED !== '1') {
    seedIfEmpty(db, uploadsDir);
  }

  const server = createWebPreviewServer({ db, uploadsDir });
  server.listen(PORT, HOST, () => {
    console.log(`Picxora preview server running at http://127.0.0.1:${PORT}`);
  });
}
