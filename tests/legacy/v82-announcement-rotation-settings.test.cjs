// Regression: admins configure shared automatic carousel rotation in Worker-backed settings.
const assert = require('node:assert/strict');
const fs = require('node:fs');
const { DatabaseSync } = require('node:sqlite');

const app = require('./_app_source.cjs')();
const workerText = fs.readFileSync('inventory-worker-fcm.js', 'utf8');
assert.match(app, /announcementAutoRotate/);
assert.match(app, /announcementRotationSeconds/);
assert.match(app, /LaunchedEffect\(autoRotate,rotationIntervalSeconds,cards\.size\)/);
assert.match(app, /delay\(rotationIntervalSeconds\.coerceIn\(5,30\)\*1000L\)/);
assert.match(app, /pager\.animateScrollToPage\(nextPage\)/);
assert.match(app, /onSetAutoRotate=/);
assert.match(app, /onSetRotationInterval=/);
assert.match(workerText, /setting_key='auto_rotate'/);
assert.match(workerText, /setting_key='rotation_interval_seconds'/);

const raw = new DatabaseSync(':memory:');
raw.exec(`CREATE TABLE users (userName TEXT PRIMARY KEY, secret TEXT NOT NULL,
  secret_hash TEXT DEFAULT '', section TEXT DEFAULT 'both', isAdmin INTEGER DEFAULT 0,
  updated_at TEXT DEFAULT CURRENT_TIMESTAMP)`);
raw.prepare('INSERT INTO users(userName,secret,section,isAdmin) VALUES(?,?,?,?)')
  .run('boss', 'boss-pass', 'both', 1);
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
  const env = { DB, PEPPER: 'test-pepper' };
  const ctx = { waitUntil() {} };
  async function call(user, secret, method, path, body) {
    const init = { method, headers: { 'X-App-User': user, 'X-App-Secret': secret } };
    if (body !== undefined) {
      init.body = JSON.stringify(body);
      init.headers['Content-Type'] = 'application/json';
    }
    const response = await worker.default.fetch(new Request(`https://worker.test${path}`, init), env, ctx);
    return { status: response.status, data: await response.json() };
  }

  const defaults = await call('boss', 'boss-pass', 'GET', '/announcements/settings');
  assert.equal(defaults.status, 200);
  assert.equal(defaults.data.settings.displayCount, 3);
  assert.equal(defaults.data.settings.autoRotate, true);
  assert.equal(defaults.data.settings.rotationIntervalSeconds, 10);

  raw.prepare('INSERT INTO users(userName,secret,section,isAdmin) VALUES(?,?,?,?)')
    .run('staff', 'staff-pass', 'both', 0);
  const saved = await call('boss', 'boss-pass', 'PUT', '/announcements/settings', {
    autoRotate: false, rotationIntervalSeconds: 15
  });
  assert.equal(saved.status, 200);
  assert.deepEqual(saved.data.settings, { displayCount: 3, autoRotate: false, rotationIntervalSeconds: 15 });

  const shared = await call('staff', 'staff-pass', 'GET', '/announcements/settings');
  assert.equal(shared.status, 200);
  assert.deepEqual(shared.data.settings, saved.data.settings,
    'the same Worker-backed display settings are returned to regular users');
  const denied = await call('staff', 'staff-pass', 'PUT', '/announcements/settings', { autoRotate: true });
  assert.equal(denied.status, 403, 'only admins can change shared rotation settings');
  const invalid = await call('boss', 'boss-pass', 'PUT', '/announcements/settings', { rotationIntervalSeconds: 7 });
  assert.equal(invalid.status, 400, 'unsupported rotation intervals are rejected');
  console.log('v82 shared announcement auto-rotation settings: passed');
})().catch(error => { console.error(error); process.exitCode = 1; });
