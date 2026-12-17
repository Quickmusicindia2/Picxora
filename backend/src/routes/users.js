import { parseMultipartForm } from '../multipart.js';
import {
  readJsonBody,
  sanitizeUser,
  saveUploadedImage,
  sendError,
  sendJson,
} from '../httpHelpers.js';
import { formatPostRow } from './posts.js';

const VALID_LANGS = new Set(['en', 'hi', 'hinglish']);

const USER_POSTS_SELECT = `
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
  WHERE p.user_id = ?
  ORDER BY p.created_at DESC, p.id DESC
`;

function formatUserSummary(row) {
  return {
    id: Number(row.id),
    username: row.username,
    fullName: row.full_name,
    bio: row.bio,
    avatarUrl: row.avatar_url,
    isFollowing: Boolean(row.is_following),
  };
}

export function registerUserRoutes({ router, db, uploadsDir }) {
  router.add('GET', '/api/users/search', async (req, res, ctx) => {
    if (!ctx.user) return sendError(res, 401, 'Unauthorized');
    const q = (ctx.query.get('q') || '').trim();
    const pattern = `%${q}%`;

    const rows = db
      .prepare(
        `SELECT
          u.id, u.username, u.full_name, u.bio, u.avatar_url,
          EXISTS(SELECT 1 FROM follows f WHERE f.follower_id = ? AND f.following_id = u.id) AS is_following
         FROM users u
         WHERE u.username LIKE ? OR u.full_name LIKE ?
         ORDER BY u.username ASC
         LIMIT 30`
      )
      .all(ctx.user.id, pattern, pattern);

    return sendJson(res, 200, { users: rows.map(formatUserSummary) });
  });

  router.add('PATCH', '/api/users/me', async (req, res, ctx) => {
    if (!ctx.user) return sendError(res, 401, 'Unauthorized');
    const contentType = req.headers['content-type'] || '';

    let fields = {};
    let avatarUrl = ctx.user.avatar_url;

    if (contentType.includes('multipart/form-data')) {
      const parsed = await parseMultipartForm(req);
      fields = parsed.fields;
      const avatarFile = parsed.files.avatar || Object.values(parsed.files)[0];
      if (avatarFile) {
        avatarUrl = saveUploadedImage(avatarFile, uploadsDir);
      }
    } else {
      fields = await readJsonBody(req);
    }

    const fullName =
      fields.fullName !== undefined
        ? String(fields.fullName).trim().slice(0, 80)
        : ctx.user.full_name;
    if (!fullName) return sendError(res, 400, 'Full name cannot be empty');

    const bio =
      fields.bio !== undefined ? String(fields.bio).trim().slice(0, 300) : ctx.user.bio;
    const preferredLang =
      fields.preferredLang !== undefined && VALID_LANGS.has(fields.preferredLang)
        ? fields.preferredLang
        : ctx.user.preferred_lang;

    db.prepare(
      'UPDATE users SET full_name = ?, bio = ?, avatar_url = ?, preferred_lang = ? WHERE id = ?'
    ).run(fullName, bio, avatarUrl, preferredLang, ctx.user.id);

    const updated = db.prepare('SELECT * FROM users WHERE id = ?').get(ctx.user.id);
    return sendJson(res, 200, { user: sanitizeUser(updated) });
  });

  router.add('GET', '/api/users/:username', async (req, res, ctx) => {
    if (!ctx.user) return sendError(res, 401, 'Unauthorized');
    const username = String(ctx.params.username || '').trim().toLowerCase();
    const target = db.prepare('SELECT * FROM users WHERE username = ?').get(username);
    if (!target) return sendError(res, 404, 'User not found');

    const stats = db
      .prepare(
        `SELECT
          (SELECT COUNT(*) FROM posts WHERE user_id = ?) AS postsCount,
          (SELECT COUNT(*) FROM follows WHERE following_id = ?) AS followersCount,
          (SELECT COUNT(*) FROM follows WHERE follower_id = ?) AS followingCount,
          EXISTS(SELECT 1 FROM follows WHERE follower_id = ? AND following_id = ?) AS isFollowing`
      )
      .get(target.id, target.id, target.id, ctx.user.id, target.id);

    const postRows = db
      .prepare(USER_POSTS_SELECT)
      .all(ctx.user.id, ctx.user.id, target.id);

    return sendJson(res, 200, {
      user: {
        id: Number(target.id),
        username: target.username,
        fullName: target.full_name,
        bio: target.bio,
        avatarUrl: target.avatar_url,
        preferredLang: target.preferred_lang,
        createdAt: target.created_at,
        postsCount: Number(stats.postsCount),
        followersCount: Number(stats.followersCount),
        followingCount: Number(stats.followingCount),
        isFollowing: Boolean(stats.isFollowing),
        isOwnProfile: target.id === ctx.user.id,
      },
      posts: postRows.map(formatPostRow),
    });
  });

  router.add('POST', '/api/users/:id/follow', async (req, res, ctx) => {
    if (!ctx.user) return sendError(res, 401, 'Unauthorized');
    const targetId = Number(ctx.params.id);
    if (targetId === ctx.user.id) {
      return sendError(res, 400, 'Cannot follow yourself');
    }

    const target = db.prepare('SELECT id FROM users WHERE id = ?').get(targetId);
    if (!target) return sendError(res, 404, 'User not found');

    const existing = db
      .prepare('SELECT 1 FROM follows WHERE follower_id = ? AND following_id = ?')
      .get(ctx.user.id, targetId);

    let following;
    if (existing) {
      db.prepare('DELETE FROM follows WHERE follower_id = ? AND following_id = ?').run(
        ctx.user.id,
        targetId
      );
      following = false;
    } else {
      db.prepare('INSERT INTO follows (follower_id, following_id) VALUES (?, ?)').run(
        ctx.user.id,
        targetId
      );
      following = true;
    }

    const { cnt } = db
      .prepare('SELECT COUNT(*) AS cnt FROM follows WHERE following_id = ?')
      .get(targetId);

    return sendJson(res, 200, { following, followersCount: Number(cnt) });
  });

  router.add('GET', '/api/users/:id/followers', async (req, res, ctx) => {
    if (!ctx.user) return sendError(res, 401, 'Unauthorized');
    const targetId = Number(ctx.params.id);

    const rows = db
      .prepare(
        `SELECT
          u.id, u.username, u.full_name, u.bio, u.avatar_url,
          EXISTS(SELECT 1 FROM follows f2 WHERE f2.follower_id = ? AND f2.following_id = u.id) AS is_following
         FROM follows f
         JOIN users u ON u.id = f.follower_id
         WHERE f.following_id = ?
         ORDER BY f.created_at DESC`
      )
      .all(ctx.user.id, targetId);

    return sendJson(res, 200, { users: rows.map(formatUserSummary) });
  });

  router.add('GET', '/api/users/:id/following', async (req, res, ctx) => {
    if (!ctx.user) return sendError(res, 401, 'Unauthorized');
    const targetId = Number(ctx.params.id);

    const rows = db
      .prepare(
        `SELECT
          u.id, u.username, u.full_name, u.bio, u.avatar_url,
          EXISTS(SELECT 1 FROM follows f2 WHERE f2.follower_id = ? AND f2.following_id = u.id) AS is_following
         FROM follows f
         JOIN users u ON u.id = f.following_id
         WHERE f.follower_id = ?
         ORDER BY f.created_at DESC`
      )
      .all(ctx.user.id, targetId);

    return sendJson(res, 200, { users: rows.map(formatUserSummary) });
  });
}
