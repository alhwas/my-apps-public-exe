// Regression: the announcement list API defaults to one row when `limit` is omitted
// (Number(null) is 0). Android must request the supported page explicitly so older
// independent announcements remain visible after a new one is added.
const assert = require('node:assert/strict');
const fs = require('node:fs');
const { DatabaseSync } = require('node:sqlite');

const app = require('./_app_source.cjs')();
assert.match(app, /Api\.request\("\/announcements\?limit=100", session = s\)/,
  'initial announcement refresh requests the full supported list');
assert.equal((app.match(/Api\.request\("\/announcements\?limit=100"/g) || []).length, 7,
  'all announcement list reads request the full supported list');
assert.equal((app.match(/Api\.request\("\/announcements",\s*session\s*=/g) || []).length, 0,
  'no announcement list read relies on the broken one-row default');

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
  async function call(method, path, body) {
    const init = { method, headers: { 'X-App-User': 'boss', 'X-App-Secret': 'boss-pass' } };
    if (body !== undefined) {
      init.body = JSON.stringify(body);
      init.headers['Content-Type'] = 'application/json';
    }
    const response = await worker.default.fetch(new Request(`https://worker.test${path}`, init), env, ctx);
    return { status: response.status, data: await response.json() };
  }

  const first = await call('POST', '/announcements', { announcement: {
    title: 'Maintenance one', message: 'First independent card', relatedType: '', relatedId: '', enabled: true
  } });
  const second = await call('POST', '/announcements', { announcement: {
    title: 'Maintenance two', message: 'Second independent card', relatedType: '', relatedId: '', enabled: true
  } });
  assert.equal(first.status, 201);
  assert.equal(second.status, 201);
  assert.notEqual(first.data.announcement.id, second.data.announcement.id,
    'each create inserts a distinct announcement instead of overwriting the previous one');

  const list = await call('GET', '/announcements?limit=100');
  assert.equal(list.status, 200);
  assert.deepEqual(list.data.announcements.map(row => row.title), ['Maintenance two', 'Maintenance one'],
    'the explicit app list request returns both saved announcements');
  console.log('v81 announcement list limit: passed (two distinct cards are returned)');
})().catch(error => { console.error(error); process.exitCode = 1; });
