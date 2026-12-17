import fs from 'node:fs';
import path from 'node:path';
import { parseMultipartForm } from '../multipart.js';
import { readJsonBody, saveUploadedImage, sendError, sendJson } from '../httpHelpers.js';

const BASE_POST_SELECT = `
  SELECT
    p.id,
    p.user_id,
    p.image_url,
    p.caption,
    p.location,
    p.created_at,
    u.username AS author_username,
    u.full_name AS author_full_name,
    u.avatar_url AS author_avatar_url,
    (SELECT COUNT(*) FROM likes l WHERE l.post_id = p.id) AS likes_count,
    (SELECT COUNT(*) FROM comments c WHERE c.post_id = p.id) AS comments_count,
    EXISTS(SELECT 1 FROM likes l2 WHERE l2.post_id = p.id AND l2.user_id = ?) AS is_liked,
    EXISTS(SELECT 1 FROM bookmarks b WHERE b.post_id = p.id AND b.user_id = ?) AS is_bookmarked
  FROM posts p
  JOIN users u ON u.id = p.user_id
`;

export function formatPostRow(row) {
  return {
    id: Number(row.id),
    imageUrl: row.image_url,
    caption: row.caption,
    location: row.location,
    createdAt: row.created_at,
    likesCount: Number(row.likes_count),
    commentsCount: Number(row.comments_count),
    isLiked: Boolean(row.is_liked),
    isBookmarked: Boolean(row.is_bookmarked),
    author: {
      id: Number(row.user_id),
      username: row.author_username,
      fullName: row.author_full_name,
      avatarUrl: row.author_avatar_url,
    },
  };
}

function parsePagination(query) {
  const limit = Math.min(Math.max(Number(query.get('limit')) || 20, 1), 50);
  const offset = Math.max(Number(query.get('offset')) || 0, 0);
  return { limit, offset };
}

export function registerPostRoutes({ router, db, uploadsDir }) {
  router.add('GET', '/api/posts/feed', async (req, res, ctx) => {
    if (!ctx.user) return sendError(res, 401, 'Unauthorized');
    const { limit, offset } = parsePagination(ctx.query);
    const scope = ctx.query.get('scope') || 'following';

    let rows;
    if (scope === 'discover') {
      rows = db
        .prepare(`${BASE_POST_SELECT} ORDER BY p.created_at DESC, p.id DESC LIMIT ? OFFSET ?`)
        .all(ctx.user.id, ctx.user.id, limit + 1, offset);
    } else {
      rows = db
        .prepare(
          `${BASE_POST_SELECT}
           WHERE p.user_id = ?
              OR p.user_id IN (SELECT following_id FROM follows WHERE follower_id = ?)
           ORDER BY p.created_at DESC, p.id DESC
           LIMIT ? OFFSET ?`
        )
        .all(ctx.user.id, ctx.user.id, ctx.user.id, ctx.user.id, limit + 1, offset);
    }

    const hasMore = rows.length > limit;
    const posts = rows.slice(0, limit).map(formatPostRow);
    return sendJson(res, 200, { posts, hasMore });
  });

  router.add('GET', '/api/posts/explore', async (req, res, ctx) => {
    if (!ctx.user) return sendError(res, 401, 'Unauthorized');
    const { limit, offset } = parsePagination(ctx.query);
    const q = (ctx.query.get('q') || '').trim();

    let rows;
    if (q) {
      const pattern = `%${q}%`;
      rows = db
        .prepare(
          `${BASE_POST_SELECT}
           WHERE p.caption LIKE ? OR p.location LIKE ? OR u.username LIKE ? OR u.full_name LIKE ?
           ORDER BY p.created_at DESC, p.id DESC
           LIMIT ? OFFSET ?`
        )
        .all(ctx.user.id, ctx.user.id, pattern, pattern, pattern, pattern, limit + 1, offset);
    } else {
      rows = db
        .prepare(`${BASE_POST_SELECT} ORDER BY p.created_at DESC, p.id DESC LIMIT ? OFFSET ?`)
        .all(ctx.user.id, ctx.user.id, limit + 1, offset);
    }

    const hasMore = rows.length > limit;
    const posts = rows.slice(0, limit).map(formatPostRow);
    return sendJson(res, 200, { posts, hasMore });
  });

  router.add('GET', '/api/posts/saved', async (req, res, ctx) => {
    if (!ctx.user) return sendError(res, 401, 'Unauthorized');
    const rows = db
      .prepare(
        `${BASE_POST_SELECT}
         JOIN bookmarks bm ON bm.post_id = p.id AND bm.user_id = ?
         ORDER BY bm.created_at DESC, p.id DESC`
      )
      .all(ctx.user.id, ctx.user.id, ctx.user.id);

    return sendJson(res, 200, { posts: rows.map(formatPostRow) });
  });

  router.add('GET', '/api/posts/:id', async (req, res, ctx) => {
    if (!ctx.user) return sendError(res, 401, 'Unauthorized');
    const postId = Number(ctx.params.id);
    const row = db
      .prepare(`${BASE_POST_SELECT} WHERE p.id = ?`)
      .get(ctx.user.id, ctx.user.id, postId);
    if (!row) return sendError(res, 404, 'Post not found');
    return sendJson(res, 200, { post: formatPostRow(row) });
  });

  router.add('POST', '/api/posts', async (req, res, ctx) => {
    if (!ctx.user) return sendError(res, 401, 'Unauthorized');
    const { fields, files } = await parseMultipartForm(req);
    const imageFile = files.image || Object.values(files)[0];
    const imageUrl = saveUploadedImage(imageFile, uploadsDir);
    const caption = String(fields.caption || '').trim().slice(0, 2200);
    const location = String(fields.location || '').trim().slice(0, 120);

    const result = db
      .prepare('INSERT INTO posts (user_id, image_url, caption, location) VALUES (?, ?, ?, ?)')
      .run(ctx.user.id, imageUrl, caption, location);

    const created = db
      .prepare(`${BASE_POST_SELECT} WHERE p.id = ?`)
      .get(ctx.user.id, ctx.user.id, result.lastInsertRowid);

    return sendJson(res, 201, { post: formatPostRow(created) });
  });

  router.add('PATCH', '/api/posts/:id', async (req, res, ctx) => {
    if (!ctx.user) return sendError(res, 401, 'Unauthorized');
    const postId = Number(ctx.params.id);
    const existing = db.prepare('SELECT * FROM posts WHERE id = ?').get(postId);
    if (!existing) return sendError(res, 404, 'Post not found');
    if (existing.user_id !== ctx.user.id) return sendError(res, 403, 'Forbidden');

    const body = await readJsonBody(req);
    const caption = body.caption !== undefined ? String(body.caption).trim().slice(0, 2200) : existing.caption;
    const location = body.location !== undefined ? String(body.location).trim().slice(0, 120) : existing.location;

    db.prepare('UPDATE posts SET caption = ?, location = ? WHERE id = ?').run(caption, location, postId);
    const updated = db
      .prepare(`${BASE_POST_SELECT} WHERE p.id = ?`)
      .get(ctx.user.id, ctx.user.id, postId);
    return sendJson(res, 200, { post: formatPostRow(updated) });
  });

  router.add('DELETE', '/api/posts/:id', async (req, res, ctx) => {
    if (!ctx.user) return sendError(res, 401, 'Unauthorized');
    const postId = Number(ctx.params.id);
    const existing = db.prepare('SELECT * FROM posts WHERE id = ?').get(postId);
    if (!existing) return sendError(res, 404, 'Post not found');
    if (existing.user_id !== ctx.user.id) return sendError(res, 403, 'Forbidden');

    db.prepare('DELETE FROM posts WHERE id = ?').run(postId);

    if (existing.image_url.startsWith('/uploads/')) {
      const filePath = path.join(uploadsDir, path.basename(existing.image_url));
      if (fs.existsSync(filePath)) {
        fs.unlinkSync(filePath);
      }
    }

    return sendJson(res, 200, { deleted: true });
  });

  router.add('POST', '/api/posts/:id/like', async (req, res, ctx) => {
    if (!ctx.user) return sendError(res, 401, 'Unauthorized');
    const postId = Number(ctx.params.id);
    const post = db.prepare('SELECT id FROM posts WHERE id = ?').get(postId);
    if (!post) return sendError(res, 404, 'Post not found');

    const existing = db
      .prepare('SELECT 1 FROM likes WHERE user_id = ? AND post_id = ?')
      .get(ctx.user.id, postId);

    let liked;
    if (existing) {
      db.prepare('DELETE FROM likes WHERE user_id = ? AND post_id = ?').run(ctx.user.id, postId);
      liked = false;
    } else {
      db.prepare('INSERT INTO likes (user_id, post_id) VALUES (?, ?)').run(ctx.user.id, postId);
      liked = true;
    }

    const { cnt } = db.prepare('SELECT COUNT(*) AS cnt FROM likes WHERE post_id = ?').get(postId);
    return sendJson(res, 200, { liked, likesCount: Number(cnt) });
  });

  router.add('POST', '/api/posts/:id/bookmark', async (req, res, ctx) => {
    if (!ctx.user) return sendError(res, 401, 'Unauthorized');
    const postId = Number(ctx.params.id);
    const post = db.prepare('SELECT id FROM posts WHERE id = ?').get(postId);
    if (!post) return sendError(res, 404, 'Post not found');

    const existing = db
      .prepare('SELECT 1 FROM bookmarks WHERE user_id = ? AND post_id = ?')
      .get(ctx.user.id, postId);

    let bookmarked;
    if (existing) {
      db.prepare('DELETE FROM bookmarks WHERE user_id = ? AND post_id = ?').run(ctx.user.id, postId);
      bookmarked = false;
    } else {
      db.prepare('INSERT INTO bookmarks (user_id, post_id) VALUES (?, ?)').run(ctx.user.id, postId);
      bookmarked = true;
    }

    return sendJson(res, 200, { bookmarked });
  });

  router.add('GET', '/api/posts/:id/comments', async (req, res, ctx) => {
    if (!ctx.user) return sendError(res, 401, 'Unauthorized');
    const postId = Number(ctx.params.id);
    const post = db.prepare('SELECT id FROM posts WHERE id = ?').get(postId);
    if (!post) return sendError(res, 404, 'Post not found');

    const rows = db
      .prepare(
        `SELECT
          c.id, c.post_id, c.user_id, c.body, c.created_at,
          u.username, u.full_name, u.avatar_url
         FROM comments c
         JOIN users u ON u.id = c.user_id
         WHERE c.post_id = ?
         ORDER BY c.created_at ASC, c.id ASC`
      )
      .all(postId);

    const comments = rows.map((r) => ({
      id: Number(r.id),
      postId: Number(r.post_id),
      body: r.body,
      createdAt: r.created_at,
      author: {
        id: Number(r.user_id),
        username: r.username,
        fullName: r.full_name,
        avatarUrl: r.avatar_url,
      },
    }));

    return sendJson(res, 200, { comments });
  });

  router.add('POST', '/api/posts/:id/comments', async (req, res, ctx) => {
    if (!ctx.user) return sendError(res, 401, 'Unauthorized');
    const postId = Number(ctx.params.id);
    const post = db.prepare('SELECT id FROM posts WHERE id = ?').get(postId);
    if (!post) return sendError(res, 404, 'Post not found');

    const body = await readJsonBody(req);
    const text = String(body.body || '').trim();
    if (!text) return sendError(res, 400, 'Comment body is required');

    const result = db
      .prepare('INSERT INTO comments (post_id, user_id, body) VALUES (?, ?, ?)')
      .run(postId, ctx.user.id, text.slice(0, 1000));

    const row = db
      .prepare(
        `SELECT
          c.id, c.post_id, c.user_id, c.body, c.created_at,
          u.username, u.full_name, u.avatar_url
         FROM comments c
         JOIN users u ON u.id = c.user_id
         WHERE c.id = ?`
      )
      .get(result.lastInsertRowid);

    return sendJson(res, 201, {
      comment: {
        id: Number(row.id),
        postId: Number(row.post_id),
        body: row.body,
        createdAt: row.created_at,
        author: {
          id: Number(row.user_id),
          username: row.username,
          fullName: row.full_name,
          avatarUrl: row.avatar_url,
        },
      },
    });
  });

  router.add('DELETE', '/api/comments/:commentId', async (req, res, ctx) => {
    if (!ctx.user) return sendError(res, 401, 'Unauthorized');
    const commentId = Number(ctx.params.commentId);
    const comment = db
      .prepare(
        `SELECT c.id, c.user_id, p.user_id AS post_owner_id
         FROM comments c
         JOIN posts p ON p.id = c.post_id
         WHERE c.id = ?`
      )
      .get(commentId);

    if (!comment) return sendError(res, 404, 'Comment not found');
    if (comment.user_id !== ctx.user.id && comment.post_owner_id !== ctx.user.id) {
      return sendError(res, 403, 'Forbidden');
    }

    db.prepare('DELETE FROM comments WHERE id = ?').run(commentId);
    return sendJson(res, 200, { deleted: true });
  });
}
