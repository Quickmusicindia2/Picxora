import { readJsonBody, sendError, sendJson } from '../httpHelpers.js';

export function registerMessageRoutes({ router, db }) {
  router.add('GET', '/api/messages/conversations', async (_req, res, ctx) => {
    if (!ctx.user) return sendError(res, 401, 'Unauthorized');

    const rows = db
      .prepare(
        `SELECT
          m.id,
          m.sender_id,
          m.receiver_id,
          m.body,
          m.read_at,
          m.created_at,
          CASE WHEN m.sender_id = ? THEN m.receiver_id ELSE m.sender_id END AS partner_id,
          u.username AS partner_username,
          u.full_name AS partner_full_name,
          u.avatar_url AS partner_avatar_url
         FROM messages m
         JOIN users u
           ON u.id = CASE WHEN m.sender_id = ? THEN m.receiver_id ELSE m.sender_id END
         WHERE m.sender_id = ? OR m.receiver_id = ?
         ORDER BY m.created_at DESC, m.id DESC`
      )
      .all(ctx.user.id, ctx.user.id, ctx.user.id, ctx.user.id);

    const byPartner = new Map();
    for (const row of rows) {
      const partnerId = Number(row.partner_id);
      if (!byPartner.has(partnerId)) {
        byPartner.set(partnerId, {
          partner: {
            id: partnerId,
            username: row.partner_username,
            fullName: row.partner_full_name,
            avatarUrl: row.partner_avatar_url,
          },
          lastMessage: row.body,
          lastMessageAt: row.created_at,
          unreadCount: 0,
        });
      }
      if (Number(row.receiver_id) === ctx.user.id && !row.read_at) {
        byPartner.get(partnerId).unreadCount += 1;
      }
    }

    return sendJson(res, 200, { conversations: Array.from(byPartner.values()) });
  });

  router.add('GET', '/api/messages/:userId', async (_req, res, ctx) => {
    if (!ctx.user) return sendError(res, 401, 'Unauthorized');
    const partnerId = Number(ctx.params.userId);
    const partner = db
      .prepare('SELECT id, username, full_name, avatar_url FROM users WHERE id = ?')
      .get(partnerId);
    if (!partner) return sendError(res, 404, 'User not found');

    db.prepare(
      `UPDATE messages
       SET read_at = strftime('%Y-%m-%dT%H:%M:%SZ', 'now')
       WHERE sender_id = ? AND receiver_id = ? AND read_at IS NULL`
    ).run(partnerId, ctx.user.id);

    const rows = db
      .prepare(
        `SELECT id, sender_id, receiver_id, body, read_at, created_at
         FROM messages
         WHERE (sender_id = ? AND receiver_id = ?)
            OR (sender_id = ? AND receiver_id = ?)
         ORDER BY created_at ASC, id ASC`
      )
      .all(ctx.user.id, partnerId, partnerId, ctx.user.id);

    return sendJson(res, 200, {
      partner: {
        id: Number(partner.id),
        username: partner.username,
        fullName: partner.full_name,
        avatarUrl: partner.avatar_url,
      },
      messages: rows.map((r) => ({
        id: Number(r.id),
        senderId: Number(r.sender_id),
        receiverId: Number(r.receiver_id),
        body: r.body,
        readAt: r.read_at || '',
        createdAt: r.created_at,
      })),
    });
  });

  router.add('POST', '/api/messages/:userId', async (req, res, ctx) => {
    if (!ctx.user) return sendError(res, 401, 'Unauthorized');
    const partnerId = Number(ctx.params.userId);
    if (partnerId === ctx.user.id) {
      return sendError(res, 400, 'Cannot message yourself');
    }

    const partner = db.prepare('SELECT id FROM users WHERE id = ?').get(partnerId);
    if (!partner) return sendError(res, 404, 'User not found');

    const body = await readJsonBody(req);
    const text = String(body.body || '').trim();
    if (!text) return sendError(res, 400, 'Message body is required');

    const result = db
      .prepare('INSERT INTO messages (sender_id, receiver_id, body) VALUES (?, ?, ?)')
      .run(ctx.user.id, partnerId, text.slice(0, 2000));

    const row = db.prepare('SELECT * FROM messages WHERE id = ?').get(result.lastInsertRowid);
    return sendJson(res, 201, {
      message: {
        id: Number(row.id),
        senderId: Number(row.sender_id),
        receiverId: Number(row.receiver_id),
        body: row.body,
        readAt: row.read_at || '',
        createdAt: row.created_at,
      },
    });
  });
}
