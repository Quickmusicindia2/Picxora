import { hashPassword, signToken, verifyPassword } from '../auth.js';
import { readJsonBody, sanitizeUser, sendError, sendJson } from '../httpHelpers.js';

const VALID_LANGS = new Set(['en', 'hi', 'hinglish']);
const USERNAME_REGEX = /^[a-z0-9_.]{3,30}$/;

export function registerAuthRoutes({ router, db, jwtSecret }) {
  router.add('POST', '/api/auth/register', async (req, res) => {
    const body = await readJsonBody(req);
    const username = String(body.username || '').trim().toLowerCase();
    const fullName = String(body.fullName || '').trim();
    const email = String(body.email || '').trim().toLowerCase();
    const password = String(body.password || '');
    const preferredLang = VALID_LANGS.has(body.preferredLang) ? body.preferredLang : 'en';

    if (!USERNAME_REGEX.test(username)) {
      return sendError(res, 400, 'Username must be 3-30 characters (letters, numbers, _ or .)');
    }
    if (!fullName || fullName.length < 2) {
      return sendError(res, 400, 'Full name is required');
    }
    if (!email.includes('@') || email.length < 5) {
      return sendError(res, 400, 'Valid email is required');
    }
    if (password.length < 6) {
      return sendError(res, 400, 'Password must be at least 6 characters');
    }

    const existing = db
      .prepare('SELECT id FROM users WHERE username = ? OR email = ?')
      .get(username, email);
    if (existing) {
      return sendError(res, 409, 'Username or email already exists');
    }

    const passwordHash = hashPassword(password);
    const result = db
      .prepare(
        `INSERT INTO users (username, full_name, email, password_hash, preferred_lang)
         VALUES (?, ?, ?, ?, ?)`
      )
      .run(username, fullName, email, passwordHash, preferredLang);

    const userRow = db.prepare('SELECT * FROM users WHERE id = ?').get(result.lastInsertRowid);
    const token = signToken({ userId: userRow.id, username: userRow.username }, jwtSecret);
    return sendJson(res, 201, { token, user: sanitizeUser(userRow) });
  });

  router.add('POST', '/api/auth/login', async (req, res) => {
    const body = await readJsonBody(req);
    const identifier = String(body.identifier || body.username || body.email || '')
      .trim()
      .toLowerCase();
    const password = String(body.password || '');

    if (!identifier || !password) {
      return sendError(res, 400, 'Username/email and password are required');
    }

    const userRow = db
      .prepare('SELECT * FROM users WHERE username = ? OR email = ?')
      .get(identifier, identifier);

    if (!userRow || !verifyPassword(password, userRow.password_hash)) {
      return sendError(res, 401, 'Invalid credentials');
    }

    const token = signToken({ userId: userRow.id, username: userRow.username }, jwtSecret);
    return sendJson(res, 200, { token, user: sanitizeUser(userRow) });
  });

  router.add('GET', '/api/auth/me', async (req, res, ctx) => {
    if (!ctx.user) return sendError(res, 401, 'Unauthorized');

    const stats = db
      .prepare(
        `SELECT
          (SELECT COUNT(*) FROM posts WHERE user_id = ?) AS postsCount,
          (SELECT COUNT(*) FROM follows WHERE following_id = ?) AS followersCount,
          (SELECT COUNT(*) FROM follows WHERE follower_id = ?) AS followingCount`
      )
      .get(ctx.user.id, ctx.user.id, ctx.user.id);

    return sendJson(res, 200, {
      user: {
        ...sanitizeUser(ctx.user),
        postsCount: Number(stats.postsCount),
        followersCount: Number(stats.followersCount),
        followingCount: Number(stats.followingCount),
      },
    });
  });
}
