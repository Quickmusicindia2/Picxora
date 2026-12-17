import assert from 'node:assert/strict';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import { after, before, test } from 'node:test';
import { createDatabase } from '../../backend/src/db.js';
import { seedIfEmpty } from '../../backend/src/seed.js';
import { createWebPreviewServer } from '../server.js';

let server;
let baseUrl;
let tempDir;
let db;

before(async () => {
  tempDir = fs.mkdtempSync(path.join(os.tmpdir(), 'picxora-web-test-'));
  const uploadsDir = path.join(tempDir, 'uploads');
  db = createDatabase(':memory:');
  seedIfEmpty(db, uploadsDir);
  server = createWebPreviewServer({ db, uploadsDir });

  await new Promise((resolve) => {
    server.listen(0, '127.0.0.1', () => {
      baseUrl = `http://127.0.0.1:${server.address().port}`;
      resolve();
    });
  });
});

after(async () => {
  await new Promise((resolve) => server.close(resolve));
  db.close();
  fs.rmSync(tempDir, { recursive: true, force: true });
});

test('Web preview serves HTML, CSS, JS, logo asset, and API on same origin', async () => {
  const htmlRes = await fetch(`${baseUrl}/`);
  assert.equal(htmlRes.status, 200);
  const html = await htmlRes.text();
  assert.ok(html.includes('Picxora'));

  const cssRes = await fetch(`${baseUrl}/styles.css`);
  assert.equal(cssRes.status, 200);

  const jsRes = await fetch(`${baseUrl}/app.js`);
  assert.equal(jsRes.status, 200);

  const logoRes = await fetch(`${baseUrl}/assets/picxora-logo.svg`);
  assert.equal(logoRes.status, 200);
  assert.equal(logoRes.headers.get('content-type'), 'image/svg+xml');

  const loginRes = await fetch(`${baseUrl}/api/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ identifier: 'aarav', password: 'demo1234' }),
  });
  assert.equal(loginRes.status, 200);
  const loginData = await loginRes.json();
  assert.ok(loginData.token);
});
