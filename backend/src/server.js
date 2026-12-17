import path from 'node:path';
import { createApp } from './app.js';
import { createDatabase } from './db.js';
import { seedIfEmpty } from './seed.js';

const PORT = Number(process.env.PORT || 4000);
const HOST = process.env.HOST || '0.0.0.0';
const DB_PATH = process.env.DB_PATH || path.resolve(process.cwd(), 'data/picxora.db');
const UPLOADS_DIR = process.env.UPLOADS_DIR || path.resolve(process.cwd(), 'uploads');

const db = createDatabase(DB_PATH);
if (process.env.SKIP_SEED !== '1') {
  seedIfEmpty(db, UPLOADS_DIR);
}

const server = createApp({ db, uploadsDir: UPLOADS_DIR });

server.listen(PORT, HOST, () => {
  console.log(`Picxora backend listening on http://${HOST}:${PORT}`);
});
