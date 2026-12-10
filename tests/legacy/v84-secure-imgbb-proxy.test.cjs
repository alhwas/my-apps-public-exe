// Regression: the Android client uploads through the authenticated Worker; ImgBB credentials stay server-side.
const assert = require('node:assert/strict');
const fs = require('node:fs');
const { DatabaseSync } = require('node:sqlite');
const app = require('./_app_source.cjs')();
const gradle = fs.readFileSync('app/build.gradle.kts', 'utf8');
const workerText = fs.readFileSync('inventory-worker-fcm.js', 'utf8');
assert.match(gradle, /versionCode = (?:85|86)/);
assert.match(gradle, /versionName = "1\.0\.(?:85|86)"/);
assert.doesNotMatch(app, /IMGBB_KEY|api\.imgbb\.com/);
assert.match(app, /API_ORIGIN\/images\/upload/);
assert.match(app, /Bitmap\.CompressFormat\.JPEG, 80/);
assert.match(app, /setFixedLengthStreamingMode\(bytes\.size\)/);
assert.match(app, /maxSide = 1600/);
assert.match(app, /coroutineScope/);
assert.match(app, /X-App-User/);
assert.match(app, /X-App-Secret/);
assert.match(workerText, /env\.IMGBB_API_KEY/);
assert.match(workerText, /path === "\/images\/upload"/);
assert.match(workerText, /if \(imageUploadRequest\)/);
assert.match(workerText, /handleImageUpload\(request, env, \{ ok: true, \.\.\.who \}\)/);
assert.match(workerText, /return await handleImageUpload/);
assert.match(workerText, /request\.body\?\.getReader\(\)/);
assert.match(workerText, /new Blob\(chunks, \{ type: imageType \}\)/);
assert.match(workerText, /maxImageBytes = 5 \* 1024 \* 1024/);

const raw = new DatabaseSync(':memory:');
raw.exec(`CREATE TABLE users (userName TEXT PRIMARY KEY, secret TEXT NOT NULL,
  secret_hash TEXT DEFAULT '', section TEXT DEFAULT 'both', isAdmin INTEGER DEFAULT 0,
  updated_at TEXT DEFAULT CURRENT_TIMESTAMP)`);
raw.prepare('INSERT INTO users(userName,secret,section,isAdmin) VALUES(?,?,?,?)')
  .run('uploader', 'valid-pass', 'both', 0);
function stmt(sql) {
  let args = [];
  const s = {
    bind(...values) { args = values; return s; },
    first() { return raw.prepare(sql).get(...args) || null; },
    all() { return { results: raw.prepare(sql).all(...args) }; },
    run() {
      const result = raw.prepare(sql).run(...args);
      return { success: true, meta: { last_row_id: Number(result.lastInsertRowid), changes: Number(result.changes) } };
    }
  };
  return s;
}
const DB = {
  prepare: stmt,
  batch(statements) {
    raw.exec('BEGIN');
    try { const out = statements.map(statement => statement.run()); raw.exec('COMMIT'); return out; }
    catch (error) { raw.exec('ROLLBACK'); throw error; }
  }
};

(async () => {
  const worker = await import('../inventory-worker-fcm.js');
  const env = { DB, PEPPER: 'test-pepper', IMGBB_API_KEY: 'test-server-only-key' };
  const ctx = { waitUntil() {} };
  const originalFetch = global.fetch;
  let upstreamCalls = 0;
  global.fetch = async (url, init) => {
    upstreamCalls++;
    assert.equal(url, 'https://api.imgbb.com/1/upload');
    assert.equal(init.method, 'POST');
    const form = init.body;
    assert.equal(form.get('key'), 'test-server-only-key');
    const image = form.get('image');
    assert.equal(image.type, 'image/png');
    assert.equal(image.size, 4);
    return new Response(JSON.stringify({ success: true, data: { url: 'https://i.ibb.co/test/photo.png' } }), {
      status: 200, headers: { 'Content-Type': 'application/json' }
    });
  };
  try {
    const denied = await worker.default.fetch(new Request('https://worker.test/images/upload', { method: 'POST' }), env, ctx);
    assert.equal(denied.status, 401, 'upload requires an authenticated account');

    const response = await worker.default.fetch(new Request('https://worker.test/images/upload', {
      method: 'POST',
      headers: { 'X-App-User': 'uploader', 'X-App-Secret': 'valid-pass', 'Content-Type': 'image/png' },
      body: new Uint8Array([1, 2, 3, 4])
    }), env, ctx);
    const result = await response.json();
    assert.equal(response.status, 200);
    assert.deepEqual(result, { status: 'success', url: 'https://i.ibb.co/test/photo.png' });
    assert.equal(upstreamCalls, 1);

    const noSecret = await worker.default.fetch(new Request('https://worker.test/images/upload', {
      method: 'POST',
      headers: { 'X-App-User': 'uploader', 'X-App-Secret': 'valid-pass' },
      headers: { 'X-App-User': 'uploader', 'X-App-Secret': 'valid-pass', 'Content-Type': 'image/png' },
      body: new Uint8Array()
    }), { DB, PEPPER: 'test-pepper' }, ctx);
    assert.equal(noSecret.status, 503, 'missing Cloudflare secret is reported without calling ImgBB');
    assert.equal(upstreamCalls, 1);
  } finally {
    global.fetch = originalFetch;
  }
  console.log('PASS v1.0.85: compressed image uploads use the authenticated fast Worker proxy keeps ImgBB key server-side and returns the uploaded URL.');
})().catch(error => { console.error(error); process.exitCode = 1; });
