import fs from 'node:fs';
import path from 'node:path';
import zlib from 'node:zlib';
import { hashPassword } from './auth.js';
import { createDatabase } from './db.js';

/**
 * Generates a valid RGBA gradient/pattern PNG buffer using pure Node.js zlib.
 */
export function generateGradientPng(width, height, colorTop, colorBottom, accent) {
  const signature = Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]);

  function crc32(buf) {
    let crc = 0xffffffff;
    for (let i = 0; i < buf.length; i++) {
      crc ^= buf[i];
      for (let j = 0; j < 8; j++) {
        crc = (crc >>> 1) ^ (crc & 1 ? 0xedb88320 : 0);
      }
    }
    return (crc ^ 0xffffffff) >>> 0;
  }

  function makeChunk(type, data) {
    const typeBuf = Buffer.from(type, 'ascii');
    const lenBuf = Buffer.alloc(4);
    lenBuf.writeUInt32BE(data.length, 0);
    const crcInput = Buffer.concat([typeBuf, data]);
    const crcBuf = Buffer.alloc(4);
    crcBuf.writeUInt32BE(crc32(crcInput), 0);
    return Buffer.concat([lenBuf, typeBuf, data, crcBuf]);
  }

  const ihdr = Buffer.alloc(13);
  ihdr.writeUInt32BE(width, 0);
  ihdr.writeUInt32BE(height, 4);
  ihdr[8] = 8; // bit depth
  ihdr[9] = 2; // color type: RGB
  ihdr[10] = 0;
  ihdr[11] = 0;
  ihdr[12] = 0;

  const stride = 1 + width * 3;
  const raw = Buffer.alloc(stride * height);
  const cx = width / 2;
  const cy = height / 2;
  const radius = Math.min(width, height) * 0.24;

  for (let y = 0; y < height; y++) {
    const rowStart = y * stride;
    raw[rowStart] = 0; // filter type None
    const t = y / Math.max(height - 1, 1);
    for (let x = 0; x < width; x++) {
      const dx = x - cx;
      const dy = y - cy;
      const inCircle = dx * dx + dy * dy <= radius * radius;
      const r = inCircle
        ? accent[0]
        : Math.round(colorTop[0] + (colorBottom[0] - colorTop[0]) * t);
      const g = inCircle
        ? accent[1]
        : Math.round(colorTop[1] + (colorBottom[1] - colorTop[1]) * t);
      const b = inCircle
        ? accent[2]
        : Math.round(colorTop[2] + (colorBottom[2] - colorTop[2]) * t);

      const px = rowStart + 1 + x * 3;
      raw[px] = r;
      raw[px + 1] = g;
      raw[px + 2] = b;
    }
  }

  const idat = zlib.deflateSync(raw);
  return Buffer.concat([
    signature,
    makeChunk('IHDR', ihdr),
    makeChunk('IDAT', idat),
    makeChunk('IEND', Buffer.alloc(0)),
  ]);
}

export function seedIfEmpty(db, uploadsDir) {
  const { cnt } = db.prepare('SELECT COUNT(*) AS cnt FROM users').get();
  if (Number(cnt) > 0) return false;

  fs.mkdirSync(uploadsDir, { recursive: true });

  const assets = {
    avatarAarav: 'seed-avatar-aarav.png',
    avatarPriya: 'seed-avatar-priya.png',
    avatarRohan: 'seed-avatar-rohan.png',
    post1: 'seed-post-1.png',
    post2: 'seed-post-2.png',
    post3: 'seed-post-3.png',
    post4: 'seed-post-4.png',
  };

  const palettes = {
    [assets.avatarAarav]: [[249, 115, 22], [234, 88, 12], [255, 237, 213]],
    [assets.avatarPriya]: [[236, 72, 153], [147, 51, 234], [252, 231, 243]],
    [assets.avatarRohan]: [[14, 165, 233], [37, 99, 235], [224, 242, 254]],
    [assets.post1]: [[251, 146, 60], [219, 39, 119], [254, 240, 138]],
    [assets.post2]: [[56, 189, 248], [99, 102, 241], [255, 255, 255]],
    [assets.post3]: [[34, 197, 94], [13, 148, 136], [220, 252, 231]],
    [assets.post4]: [[168, 85, 247], [236, 72, 153], [250, 232, 255]],
  };

  for (const [filename, [top, bottom, accent]] of Object.entries(palettes)) {
    const isAvatar = filename.includes('avatar');
    const png = generateGradientPng(
      isAvatar ? 160 : 640,
      isAvatar ? 160 : 640,
      top,
      bottom,
      accent
    );
    fs.writeFileSync(path.join(uploadsDir, filename), png);
  }

  const passHash = hashPassword('demo1234');
  const insertUser = db.prepare(
    `INSERT INTO users (username, full_name, email, password_hash, bio, avatar_url, preferred_lang)
     VALUES (?, ?, ?, ?, ?, ?, ?)`
  );

  const aaravId = insertUser.run(
    'aarav',
    'Aarav Sharma',
    'aarav@picxora.app',
    passHash,
    'Travel, chai & Android dev ☕📱 | जयपुर',
    `/uploads/${assets.avatarAarav}`,
    'hi'
  ).lastInsertRowid;

  const priyaId = insertUser.run(
    'priya',
    'Priya Nair',
    'priya@picxora.app',
    passHash,
    'Photography & Monsoon Stories 🌧️📷 | Kochi',
    `/uploads/${assets.avatarPriya}`,
    'en'
  ).lastInsertRowid;

  const rohanId = insertUser.run(
    'rohan',
    'Rohan Verma',
    'rohan@picxora.app',
    passHash,
    'Code, Fitness & Street Food 🍜💪 | Delhi',
    `/uploads/${assets.avatarRohan}`,
    'hinglish'
  ).lastInsertRowid;

  const insertPost = db.prepare(
    'INSERT INTO posts (user_id, image_url, caption, location) VALUES (?, ?, ?, ?)'
  );

  const p1 = insertPost.run(
    aaravId,
    `/uploads/${assets.post1}`,
    'Jaipur ki subah aur ek cup masala chai! ☀️☕ #Picxora #Jaipur',
    'Jaipur, Rajasthan'
  ).lastInsertRowid;

  const p2 = insertPost.run(
    priyaId,
    `/uploads/${assets.post2}`,
    'Calm blue skies after the evening rain in Fort Kochi. 🌊✨',
    'Fort Kochi, Kerala'
  ).lastInsertRowid;

  const p3 = insertPost.run(
    rohanId,
    `/uploads/${assets.post3}`,
    'Morning run done! Ab garam-garam poha aur jalebi time 🏃‍♂️🌿',
    'Lodhi Garden, New Delhi'
  ).lastInsertRowid;

  const p4 = insertPost.run(
    aaravId,
    `/uploads/${assets.post4}`,
    'नया प्रोजेक्ट Kotlin और Jetpack Compose में शुरू किया! 🚀',
    'Bengaluru, India'
  ).lastInsertRowid;

  // Follow relationships
  const insertFollow = db.prepare('INSERT INTO follows (follower_id, following_id) VALUES (?, ?)');
  insertFollow.run(aaravId, priyaId);
  insertFollow.run(aaravId, rohanId);
  insertFollow.run(priyaId, aaravId);
  insertFollow.run(rohanId, aaravId);

  // Likes & comments
  const insertLike = db.prepare('INSERT INTO likes (user_id, post_id) VALUES (?, ?)');
  insertLike.run(priyaId, p1);
  insertLike.run(rohanId, p1);
  insertLike.run(aaravId, p2);
  insertLike.run(aaravId, p3);
  insertLike.run(priyaId, p4);

  const insertComment = db.prepare(
    'INSERT INTO comments (post_id, user_id, body) VALUES (?, ?, ?)'
  );
  insertComment.run(p1, priyaId, 'Amazing colors! Jaipur is always magical ✨');
  insertComment.run(p1, rohanId, 'Bhai ek cup mere liye bhi rakhna 😄');
  insertComment.run(p4, rohanId, 'Kya baat hai! Compose best hai 🔥');

  // Sample 24h stories
  const insertStory = db.prepare(
    'INSERT INTO stories (user_id, image_url, caption) VALUES (?, ?, ?)'
  );
  insertStory.run(priyaId, `/uploads/${assets.post2}`, 'Monsoon breeze in Kochi 🌧️');
  insertStory.run(rohanId, `/uploads/${assets.post3}`, '6 AM sprint session 💪');
  insertStory.run(aaravId, `/uploads/${assets.post1}`, 'Morning chai vibes ☕');

  // Sample direct messages
  const insertMsg = db.prepare(
    'INSERT INTO messages (sender_id, receiver_id, body) VALUES (?, ?, ?)'
  );
  insertMsg.run(priyaId, aaravId, 'Hey Aarav! Loved your Jaipur shot ✨');
  insertMsg.run(aaravId, priyaId, 'Thanks Priya! Picxora is feeling super smooth.');
  insertMsg.run(rohanId, aaravId, 'Bhai evening me coffee pe milte hain?');

  return true;
}

if (import.meta.url === `file://${process.argv[1]}`) {
  const db = createDatabase();
  const uploadsDir = path.resolve(process.cwd(), 'uploads');
  const seeded = seedIfEmpty(db, uploadsDir);
  console.log(seeded ? 'Database seeded successfully.' : 'Database already has users.');
  db.close();
}
