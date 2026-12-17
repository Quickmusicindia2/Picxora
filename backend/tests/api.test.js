import assert from 'node:assert/strict';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import { after, before, test } from 'node:test';
import { createApp } from '../src/app.js';
import { createDatabase } from '../src/db.js';
import { generateGradientPng, seedIfEmpty } from '../src/seed.js';

let server;
let baseUrl;
let tempDir;
let db;
let uploadsDir;

before(async () => {
  tempDir = fs.mkdtempSync(path.join(os.tmpdir(), 'picxora-test-'));
  uploadsDir = path.join(tempDir, 'uploads');
  db = createDatabase(':memory:');
  seedIfEmpty(db, uploadsDir);
  server = createApp({ db, uploadsDir, jwtSecret: 'test-secret' });

  await new Promise((resolve) => {
    server.listen(0, '127.0.0.1', () => {
      const addr = server.address();
      baseUrl = `http://127.0.0.1:${addr.port}`;
      resolve();
    });
  });
});

after(async () => {
  await new Promise((resolve) => server.close(resolve));
  db.close();
  fs.rmSync(tempDir, { recursive: true, force: true });
});

async function apiJson(route, { method = 'GET', token, body } = {}) {
  const headers = {};
  if (token) headers.Authorization = `Bearer ${token}`;
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  const res = await fetch(`${baseUrl}${route}`, {
    method,
    headers,
    body: body !== undefined ? JSON.stringify(body) : undefined,
  });
  const data = await res.json();
  return { status: res.status, data };
}

test('GET /health returns ok and seeded images are served', async () => {
  const { status, data } = await apiJson('/health');
  assert.equal(status, 200);
  assert.equal(data.status, 'ok');

  const imgRes = await fetch(`${baseUrl}/uploads/seed-post-1.png`);
  assert.equal(imgRes.status, 200);
  assert.equal(imgRes.headers.get('content-type'), 'image/png');
  const buf = Buffer.from(await imgRes.arrayBuffer());
  assert.ok(buf.length > 100);
});

test('Register, login, duplicate conflict, and /me flow', async () => {
  const reg = await apiJson('/api/auth/register', {
    method: 'POST',
    body: {
      username: 'neha_k',
      fullName: 'Neha Kapoor',
      email: 'neha@example.com',
      password: 'password123',
      preferredLang: 'hinglish',
    },
  });
  assert.equal(reg.status, 201);
  assert.ok(reg.data.token);
  assert.equal(reg.data.user.username, 'neha_k');
  assert.equal(reg.data.user.preferredLang, 'hinglish');

  const dup = await apiJson('/api/auth/register', {
    method: 'POST',
    body: {
      username: 'neha_k',
      fullName: 'Neha Duplicate',
      email: 'other@example.com',
      password: 'password123',
    },
  });
  assert.equal(dup.status, 409);

  const login = await apiJson('/api/auth/login', {
    method: 'POST',
    body: { identifier: 'neha_k', password: 'password123' },
  });
  assert.equal(login.status, 200);
  assert.ok(login.data.token);

  const me = await apiJson('/api/auth/me', { token: login.data.token });
  assert.equal(me.status, 200);
  assert.equal(me.data.user.username, 'neha_k');
  assert.equal(me.data.user.postsCount, 0);
});

test('Full social workflow: post upload, like, bookmark, comment, follow, feed, profile update, delete', async () => {
  const aaravLogin = await apiJson('/api/auth/login', {
    method: 'POST',
    body: { identifier: 'aarav', password: 'demo1234' },
  });
  assert.equal(aaravLogin.status, 200);
  const aaravToken = aaravLogin.data.token;

  const nehaLogin = await apiJson('/api/auth/login', {
    method: 'POST',
    body: { identifier: 'neha_k', password: 'password123' },
  });
  const nehaToken = nehaLogin.data.token;
  const nehaId = nehaLogin.data.user.id;

  // Neha uploads a post with a PNG image via multipart/form-data
  const pngBuffer = generateGradientPng(64, 64, [255, 0, 0], [0, 0, 255], [255, 255, 255]);
  const form = new FormData();
  form.append('image', new Blob([pngBuffer], { type: 'image/png' }), 'sunset.png');
  form.append('caption', 'Mumbai marine drive sunset!');
  form.append('location', 'Mumbai');

  const createRes = await fetch(`${baseUrl}/api/posts`, {
    method: 'POST',
    headers: { Authorization: `Bearer ${nehaToken}` },
    body: form,
  });
  assert.equal(createRes.status, 201);
  const createdData = await createRes.json();
  const postId = createdData.post.id;
  assert.equal(createdData.post.caption, 'Mumbai marine drive sunset!');
  assert.ok(createdData.post.imageUrl.startsWith('/uploads/'));

  // Aarav cannot edit Neha's post
  const forbiddenEdit = await apiJson(`/api/posts/${postId}`, {
    method: 'PATCH',
    token: aaravToken,
    body: { caption: 'Hacked' },
  });
  assert.equal(forbiddenEdit.status, 403);

  // Neha edits her post
  const editRes = await apiJson(`/api/posts/${postId}`, {
    method: 'PATCH',
    token: nehaToken,
    body: { caption: 'Mumbai marine drive sunset! #Mumbai' },
  });
  assert.equal(editRes.status, 200);
  assert.equal(editRes.data.post.caption, 'Mumbai marine drive sunset! #Mumbai');

  // Aarav follows Neha -> Neha's post appears in Aarav's following feed
  const followRes = await apiJson(`/api/users/${nehaId}/follow`, {
    method: 'POST',
    token: aaravToken,
  });
  assert.equal(followRes.status, 200);
  assert.equal(followRes.data.following, true);
  assert.equal(followRes.data.followersCount, 1);

  const feedRes = await apiJson('/api/posts/feed?scope=following', { token: aaravToken });
  assert.equal(feedRes.status, 200);
  assert.ok(feedRes.data.posts.some((p) => p.id === postId));

  // Aarav likes & bookmarks Neha's post
  const likeRes = await apiJson(`/api/posts/${postId}/like`, {
    method: 'POST',
    token: aaravToken,
  });
  assert.equal(likeRes.status, 200);
  assert.equal(likeRes.data.liked, true);
  assert.equal(likeRes.data.likesCount, 1);

  const bmRes = await apiJson(`/api/posts/${postId}/bookmark`, {
    method: 'POST',
    token: aaravToken,
  });
  assert.equal(bmRes.status, 200);
  assert.equal(bmRes.data.bookmarked, true);

  const savedRes = await apiJson('/api/posts/saved', { token: aaravToken });
  assert.equal(savedRes.status, 200);
  assert.ok(savedRes.data.posts.some((p) => p.id === postId));

  // Aarav comments and deletes own comment
  const commentRes = await apiJson(`/api/posts/${postId}/comments`, {
    method: 'POST',
    token: aaravToken,
    body: { body: 'Bahut sundar photo!' },
  });
  assert.equal(commentRes.status, 201);
  const commentId = commentRes.data.comment.id;

  const listComments = await apiJson(`/api/posts/${postId}/comments`, { token: nehaToken });
  assert.equal(listComments.status, 200);
  assert.equal(listComments.data.comments.length, 1);

  const delComment = await apiJson(`/api/comments/${commentId}`, {
    method: 'DELETE',
    token: aaravToken,
  });
  assert.equal(delComment.status, 200);

  // User search & profile update with avatar + Hindi language
  const searchRes = await apiJson('/api/users/search?q=neha', { token: aaravToken });
  assert.equal(searchRes.status, 200);
  assert.equal(searchRes.data.users.length, 1);
  assert.equal(searchRes.data.users[0].isFollowing, true);

  const avatarForm = new FormData();
  avatarForm.append('avatar', new Blob([pngBuffer], { type: 'image/png' }), 'avatar.png');
  avatarForm.append('bio', 'Exploring India');
  avatarForm.append('preferredLang', 'hi');

  const patchProfile = await fetch(`${baseUrl}/api/users/me`, {
    method: 'PATCH',
    headers: { Authorization: `Bearer ${nehaToken}` },
    body: avatarForm,
  });
  assert.equal(patchProfile.status, 200);
  const profileData = await patchProfile.json();
  assert.equal(profileData.user.preferredLang, 'hi');
  assert.ok(profileData.user.avatarUrl.startsWith('/uploads/'));

  // Neha deletes her post -> image file is removed from disk
  const uploadedFilename = path.basename(createdData.post.imageUrl);
  assert.ok(fs.existsSync(path.join(uploadsDir, uploadedFilename)));

  const delPost = await apiJson(`/api/posts/${postId}`, {
    method: 'DELETE',
    token: nehaToken,
  });
  assert.equal(delPost.status, 200);
  assert.equal(fs.existsSync(path.join(uploadsDir, uploadedFilename)), false);
});

test('Stories (upload, list, view, delete) and Direct Chat (send, inbox, read)', async () => {
  const aaravLogin = await apiJson('/api/auth/login', {
    method: 'POST',
    body: { identifier: 'aarav', password: 'demo1234' },
  });
  const aaravToken = aaravLogin.data.token;
  const aaravId = aaravLogin.data.user.id;

  const nehaLogin = await apiJson('/api/auth/login', {
    method: 'POST',
    body: { identifier: 'neha_k', password: 'password123' },
  });
  const nehaToken = nehaLogin.data.token;

  // Neha uploads a story
  const pngBuffer = generateGradientPng(64, 64, [20, 200, 120], [10, 40, 180], [255, 255, 255]);
  const form = new FormData();
  form.append('image', new Blob([pngBuffer], { type: 'image/png' }), 'story.png');
  form.append('caption', 'Chai break!');

  const createStory = await fetch(`${baseUrl}/api/stories`, {
    method: 'POST',
    headers: { Authorization: `Bearer ${nehaToken}` },
    body: form,
  });
  assert.equal(createStory.status, 201);
  const storyId = (await createStory.json()).story.id;

  // Aarav lists stories and sees Neha's story as unseen, then marks it viewed
  const beforeView = await apiJson('/api/stories', { token: aaravToken });
  assert.equal(beforeView.status, 200);
  const nehaGroupBefore = beforeView.data.groups.find((g) => g.author.username === 'neha_k');
  assert.ok(nehaGroupBefore);
  assert.equal(nehaGroupBefore.hasUnseen, true);

  const markView = await apiJson(`/api/stories/${storyId}/view`, {
    method: 'POST',
    token: aaravToken,
  });
  assert.equal(markView.status, 200);

  const afterView = await apiJson('/api/stories', { token: aaravToken });
  const nehaGroupAfter = afterView.data.groups.find((g) => g.author.username === 'neha_k');
  assert.equal(nehaGroupAfter.hasUnseen, false);

  const delStory = await apiJson(`/api/stories/${storyId}`, {
    method: 'DELETE',
    token: nehaToken,
  });
  assert.equal(delStory.status, 200);

  // Direct Chat: Neha sends a message to Aarav
  const sendMsg = await apiJson(`/api/messages/${aaravId}`, {
    method: 'POST',
    token: nehaToken,
    body: { body: 'Namaste Aarav!' },
  });
  assert.equal(sendMsg.status, 201);
  assert.equal(sendMsg.data.message.body, 'Namaste Aarav!');

  const inbox = await apiJson('/api/messages/conversations', { token: aaravToken });
  assert.equal(inbox.status, 200);
  const nehaConvo = inbox.data.conversations.find((c) => c.partner.username === 'neha_k');
  assert.ok(nehaConvo);
  assert.equal(nehaConvo.unreadCount, 1);

  const thread = await apiJson(`/api/messages/${nehaLogin.data.user.id}`, { token: aaravToken });
  assert.equal(thread.status, 200);
  assert.equal(thread.data.messages.length, 1);

  const inboxAfter = await apiJson('/api/messages/conversations', { token: aaravToken });
  const nehaConvoAfter = inboxAfter.data.conversations.find((c) => c.partner.username === 'neha_k');
  assert.equal(nehaConvoAfter.unreadCount, 0);
});
