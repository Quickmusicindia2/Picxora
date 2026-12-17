import fs from 'node:fs';
import path from 'node:path';
import { parseMultipartForm } from '../multipart.js';
import { saveUploadedImage, sendError, sendJson } from '../httpHelpers.js';

export function registerStoryRoutes({ router, db, uploadsDir }) {
  router.add('GET', '/api/stories', async (_req, res, ctx) => {
    if (!ctx.user) return sendError(res, 401, 'Unauthorized');

    const rows = db
      .prepare(
        `SELECT
          s.id,
          s.user_id,
          s.image_url,
          s.caption,
          s.created_at,
          s.expires_at,
          u.username,
          u.full_name,
          u.avatar_url,
          EXISTS(SELECT 1 FROM story_views sv WHERE sv.story_id = s.id AND sv.user_id = ?) AS is_viewed
         FROM stories s
         JOIN users u ON u.id = s.user_id
         WHERE s.expires_at > strftime('%Y-%m-%dT%H:%M:%SZ', 'now')
         ORDER BY
           CASE WHEN s.user_id = ? THEN 0 ELSE 1 END ASC,
           s.created_at ASC,
           s.id ASC`
      )
      .all(ctx.user.id, ctx.user.id);

    const groupsMap = new Map();
    for (const row of rows) {
      const uid = Number(row.user_id);
      if (!groupsMap.has(uid)) {
        groupsMap.set(uid, {
          author: {
            id: uid,
            username: row.username,
            fullName: row.full_name,
            avatarUrl: row.avatar_url,
          },
          isOwn: uid === ctx.user.id,
          hasUnseen: false,
          stories: [],
        });
      }
      const group = groupsMap.get(uid);
      const isViewed = Boolean(row.is_viewed);
      if (!isViewed) group.hasUnseen = true;
      group.stories.push({
        id: Number(row.id),
        imageUrl: row.image_url,
        caption: row.caption,
        createdAt: row.created_at,
        expiresAt: row.expires_at,
        isViewed,
      });
    }

    return sendJson(res, 200, { groups: Array.from(groupsMap.values()) });
  });

  router.add('POST', '/api/stories', async (req, res, ctx) => {
    if (!ctx.user) return sendError(res, 401, 'Unauthorized');
    const { fields, files } = await parseMultipartForm(req);
    const imageFile = files.image || Object.values(files)[0];
    const imageUrl = saveUploadedImage(imageFile, uploadsDir);
    const caption = String(fields.caption || '').trim().slice(0, 300);

    const result = db
      .prepare('INSERT INTO stories (user_id, image_url, caption) VALUES (?, ?, ?)')
      .run(ctx.user.id, imageUrl, caption);

    const row = db.prepare('SELECT * FROM stories WHERE id = ?').get(result.lastInsertRowid);
    return sendJson(res, 201, {
      story: {
        id: Number(row.id),
        imageUrl: row.image_url,
        caption: row.caption,
        createdAt: row.created_at,
        expiresAt: row.expires_at,
        isViewed: false,
      },
    });
  });

  router.add('POST', '/api/stories/:id/view', async (_req, res, ctx) => {
    if (!ctx.user) return sendError(res, 401, 'Unauthorized');
    const storyId = Number(ctx.params.id);
    const story = db.prepare('SELECT id FROM stories WHERE id = ?').get(storyId);
    if (!story) return sendError(res, 404, 'Story not found');

    db.prepare(
      'INSERT OR IGNORE INTO story_views (story_id, user_id) VALUES (?, ?)'
    ).run(storyId, ctx.user.id);

    return sendJson(res, 200, { viewed: true });
  });

  router.add('DELETE', '/api/stories/:id', async (_req, res, ctx) => {
    if (!ctx.user) return sendError(res, 401, 'Unauthorized');
    const storyId = Number(ctx.params.id);
    const existing = db.prepare('SELECT * FROM stories WHERE id = ?').get(storyId);
    if (!existing) return sendError(res, 404, 'Story not found');
    if (existing.user_id !== ctx.user.id) return sendError(res, 403, 'Forbidden');

    db.prepare('DELETE FROM stories WHERE id = ?').run(storyId);
    if (existing.image_url.startsWith('/uploads/')) {
      const filePath = path.join(uploadsDir, path.basename(existing.image_url));
      if (fs.existsSync(filePath)) fs.unlinkSync(filePath);
    }

    return sendJson(res, 200, { deleted: true });
  });
}
