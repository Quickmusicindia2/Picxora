import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';
import { createApp } from './app.js';
import { createDatabase } from './db.js';
import { seedIfEmpty } from './seed.js';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const BACKEND_DIR = path.resolve(__dirname, '..');

const PORT = Number(process.env.PORT || 4000);
const HOST = process.env.HOST || '0.0.0.0';
const DB_PATH = process.env.DB_PATH || path.join(BACKEND_DIR, 'data/picxora.db');
const UPLOADS_DIR = process.env.UPLOADS_DIR || path.join(BACKEND_DIR, 'uploads');

const db = createDatabase(DB_PATH);
if (process.env.SKIP_SEED !== '1') {
  seedIfEmpty(db, UPLOADS_DIR);
}

const webServerPath = path.resolve(BACKEND_DIR, '../web/server.js');
let server;
if (fs.existsSync(webServerPath)) {
  const { createWebPreviewServer } = await import(pathToFileURL(webServerPath).href);
  server = createWebPreviewServer({ db, uploadsDir: UPLOADS_DIR });
} else {
  server = createApp({ db, uploadsDir: UPLOADS_DIR });
}

server.listen(PORT, HOST, () => {
  const displayHost = HOST === '0.0.0.0' ? '127.0.0.1' : HOST;
  console.log(`Picxora server (API + Preview) listening on http://${displayHost}:${PORT}`);
});
