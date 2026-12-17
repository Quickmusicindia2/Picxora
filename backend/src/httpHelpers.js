import crypto from 'node:crypto';
import fs from 'node:fs';
import path from 'node:path';
import { readRawBody } from './multipart.js';

const MAX_JSON_BYTES = 1024 * 1024; // 1 MB

const ALLOWED_IMAGE_EXTS = new Map([
  ['image/jpeg', '.jpg'],
  ['image/jpg', '.jpg'],
  ['image/png', '.png'],
  ['image/webp', '.webp'],
]);

export function sendJson(res, statusCode, payload) {
  const body = JSON.stringify(payload);
  res.writeHead(statusCode, {
    'Content-Type': 'application/json; charset=utf-8',
    'Content-Length': Buffer.byteLength(body),
  });
  res.end(body);
}

export function sendError(res, statusCode, message) {
  sendJson(res, statusCode, { error: message });
}

export async function readJsonBody(req) {
  const buf = await readRawBody(req, MAX_JSON_BYTES);
  if (buf.length === 0) return {};
  try {
    return JSON.parse(buf.toString('utf8'));
  } catch {
    const err = new Error('Invalid JSON body');
    err.statusCode = 400;
    throw err;
  }
}

export function sanitizeUser(row) {
  if (!row) return null;
  return {
    id: row.id,
    username: row.username,
    fullName: row.full_name,
    email: row.email,
    bio: row.bio,
    avatarUrl: row.avatar_url,
    preferredLang: row.preferred_lang,
    createdAt: row.created_at,
  };
}

/**
 * Saves an uploaded image buffer to uploadsDir with a randomized filename.
 * Returns the relative public URL path (e.g. '/uploads/abc123.jpg').
 */
export function saveUploadedImage(file, uploadsDir) {
  if (!file || !file.data || file.data.length === 0) {
    const err = new Error('Image file is required');
    err.statusCode = 400;
    throw err;
  }

  let ext = ALLOWED_IMAGE_EXTS.get(String(file.contentType).toLowerCase());
  if (!ext && file.filename) {
    const rawExt = path.extname(file.filename).toLowerCase();
    if (['.jpg', '.jpeg', '.png', '.webp'].includes(rawExt)) {
      ext = rawExt === '.jpeg' ? '.jpg' : rawExt;
    }
  }
  if (!ext) {
    const err = new Error('Unsupported image format. Use JPG, PNG, or WebP.');
    err.statusCode = 400;
    throw err;
  }

  fs.mkdirSync(uploadsDir, { recursive: true });
  const filename = `${Date.now()}-${crypto.randomBytes(8).toString('hex')}${ext}`;
  fs.writeFileSync(path.join(uploadsDir, filename), file.data);
  return `/uploads/${filename}`;
}
