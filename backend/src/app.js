import fs from 'node:fs';
import http from 'node:http';
import path from 'node:path';
import { verifyToken } from './auth.js';
import { sendError, sendJson } from './httpHelpers.js';
import { registerAuthRoutes } from './routes/auth.js';
import { registerMessageRoutes } from './routes/messages.js';
import { registerPostRoutes } from './routes/posts.js';
import { registerStoryRoutes } from './routes/stories.js';
import { registerUserRoutes } from './routes/users.js';

const MIME_TYPES = new Map([
  ['.jpg', 'image/jpeg'],
  ['.jpeg', 'image/jpeg'],
  ['.png', 'image/png'],
  ['.webp', 'image/webp'],
]);

class Router {
  constructor() {
    this.routes = [];
  }

  add(method, pattern, handler) {
    const segments = pattern.split('/').filter(Boolean);
    const dynamicCount = segments.filter((s) => s.startsWith(':')).length;
    this.routes.push({ method, pattern, segments, dynamicCount, handler });
    // Prefer routes with fewer dynamic params so /users/search beats /users/:username
    this.routes.sort((a, b) => a.dynamicCount - b.dynamicCount);
  }

  match(method, pathname) {
    const incoming = pathname.split('/').filter(Boolean);
    for (const route of this.routes) {
      if (route.method !== method) continue;
      if (route.segments.length !== incoming.length) continue;

      const params = {};
      let matched = true;
      for (let i = 0; i < route.segments.length; i++) {
        const expected = route.segments[i];
        const actual = incoming[i];
        if (expected.startsWith(':')) {
          params[expected.slice(1)] = decodeURIComponent(actual);
        } else if (expected !== actual) {
          matched = false;
          break;
        }
      }
      if (matched) return { handler: route.handler, params };
    }
    return null;
  }
}

export function createRequestHandler({
  db,
  uploadsDir = path.resolve(process.cwd(), 'uploads'),
  jwtSecret = process.env.JWT_SECRET || 'picxora-dev-secret-change-in-production',
}) {
  fs.mkdirSync(uploadsDir, { recursive: true });
  const router = new Router();

  router.add('GET', '/health', async (_req, res) => {
    sendJson(res, 200, { status: 'ok', service: 'picxora-backend' });
  });

  registerAuthRoutes({ router, db, jwtSecret });
  registerPostRoutes({ router, db, uploadsDir });
  registerStoryRoutes({ router, db, uploadsDir });
  registerMessageRoutes({ router, db });
  registerUserRoutes({ router, db, uploadsDir });

  return async (req, res) => {
    res.setHeader('Access-Control-Allow-Origin', '*');
    res.setHeader('Access-Control-Allow-Methods', 'GET, POST, PATCH, DELETE, OPTIONS');
    res.setHeader('Access-Control-Allow-Headers', 'Content-Type, Authorization');

    if (req.method === 'OPTIONS') {
      res.writeHead(204);
      res.end();
      return;
    }

    const urlObj = new URL(req.url || '/', `http://${req.headers.host || 'localhost'}`);
    const pathname = urlObj.pathname;

    // Serve uploaded images securely
    if (req.method === 'GET' && pathname.startsWith('/uploads/')) {
      const safeName = path.basename(pathname);
      const resolved = path.resolve(uploadsDir, safeName);
      if (!resolved.startsWith(path.resolve(uploadsDir)) || !fs.existsSync(resolved)) {
        return sendError(res, 404, 'File not found');
      }
      const ext = path.extname(resolved).toLowerCase();
      const mime = MIME_TYPES.get(ext) || 'application/octet-stream';
      const stat = fs.statSync(resolved);
      res.writeHead(200, {
        'Content-Type': mime,
        'Content-Length': stat.size,
        'Cache-Control': 'public, max-age=86400',
      });
      fs.createReadStream(resolved).pipe(res);
      return;
    }

    // Authenticate bearer token if present
    let user = null;
    const authHeader = req.headers.authorization || '';
    if (authHeader.startsWith('Bearer ')) {
      const token = authHeader.slice(7).trim();
      const payload = verifyToken(token, jwtSecret);
      if (payload?.userId) {
        user = db.prepare('SELECT * FROM users WHERE id = ?').get(payload.userId) || null;
      }
    }

    const matched = router.match(req.method || 'GET', pathname);
    if (!matched) {
      return sendError(res, 404, 'Endpoint not found');
    }

    try {
      await matched.handler(req, res, {
        params: matched.params,
        query: urlObj.searchParams,
        user,
      });
    } catch (err) {
      const status = err?.statusCode || 500;
      const message = status >= 500 ? 'Internal server error' : err.message;
      if (status >= 500) {
        console.error('Unhandled request error:', err);
      }
      if (!res.headersSent) {
        sendError(res, status, message);
      }
    }
  };
}

export function createApp(options) {
  return http.createServer(createRequestHandler(options));
}
