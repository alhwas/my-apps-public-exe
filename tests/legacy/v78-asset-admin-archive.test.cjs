// Runs the REAL Worker (default.fetch) against a local SQLite D1 shim and checks that asset
// edit / archive / restore are admin-only (from the verified session), that nothing is hard-deleted,
// and that archived assets stay in old records but cannot be picked for new work orders.
const assert = require('node:assert/strict');
const { DatabaseSync } = require('node:sqlite');

const raw = new DatabaseSync(':memory:');
raw.exec(`CREATE TABLE users (userName TEXT PRIMARY KEY, secret TEXT NOT NULL, section TEXT DEFAULT 'both',
  isAdmin INTEGER DEFAULT 0, updated_at TEXT DEFAULT CURRENT_TIMESTAMP, secret_hash TEXT DEFAULT '')`);
raw.prepare("INSERT INTO users(userName,secret,section,isAdmin) VALUES(?,?,?,?)").run('boss', 'boss-pass', 'both', 1);
raw.prepare("INSERT INTO users(userName,secret,section,isAdmin) VALUES(?,?,?,?)").run('tech', 'tech-pass', 'both', 0);

function stmt(sql) {
  let args = [];
  const s = {
    bind(...v) { args = v; return s; },
    first() { return raw.prepare(sql).get(...args) || null; },
    all() { return { results: raw.prepare(sql).all(...args) }; },
    run() {
      const r = raw.prepare(sql).run(...args);
      return { success: true, meta: { last_row_id: Number(r.lastInsertRowid), changes: Number(r.changes) } };
    },
    _exec() { return s.run(); }
  };
  return s;
}
const DB = {
  prepare: stmt,
  batch(list) {
    raw.exec('BEGIN');
    try { const out = list.map(x => x.run()); raw.exec('COMMIT'); return out; }
    catch (e) { raw.exec('ROLLBACK'); throw e; }
  }
};
const env = { DB, PEPPER: 'test-pepper' };
const ctx = { waitUntil() {} };

const as = (user, pass) => ({ 'X-App-User': user, 'X-App-Secret': pass });
const BOSS = as('boss', 'boss-pass'), TECH = as('tech', 'tech-pass');

(async () => {
  const worker = await import('../inventory-worker-fcm.js');
  async function call(method, path, headers = {}, body) {
    const init = { method, headers: { ...headers } };
    if (body !== undefined) { init.body = JSON.stringify(body); init.headers['Content-Type'] = 'application/json'; }
    const res = await worker.default.fetch(new Request('https://worker.test' + path, init), env, ctx);
    let data = {}; try { data = await res.json(); } catch (_) {}
    return { status: res.status, data };
  }
  const row = id => raw.prepare('SELECT * FROM maintenance_assets WHERE id=?').get(id);
  const audits = (id, action) => raw.prepare("SELECT * FROM audit_log WHERE entity_type='maintenance_asset' AND entity_id=? AND action=?").all(String(id), action);

  // ---- setup ----
  let r = await call('POST', '/maintenance/assets', BOSS, { asset: { asset_code: 'PUMP-1', name: 'Pump 1', site: 'Rig A', barcode: 'B-1' } });
  assert.equal(r.status, 201, JSON.stringify(r.data));
  const a1 = r.data.id;
  r = await call('POST', '/maintenance/assets', BOSS, { asset: { asset_code: 'PUMP-2', name: 'Pump 2', site: 'Rig A', barcode: 'B-2' } });
  const a2 = r.data.id;
  assert.ok(a1 && a2 && a1 !== a2);

  // ---- authorization: only a verified admin session ----
  const routes = [['PATCH', `/maintenance/assets/${a1}`, { name: 'Hacked' }], ['POST', `/maintenance/assets/${a1}/archive`, {}],
    ['POST', `/maintenance/assets/${a1}/restore`, {}], ['DELETE', `/maintenance/assets/${a1}`, {}]];
  for (const [m, p, b] of routes) {
    r = await call(m, p, {}, b);
    assert.equal(r.status, 401, `${m} ${p} without login is rejected`);
    r = await call(m, p, TECH, b);
    assert.equal(r.status, 403, `${m} ${p} for a non-admin is rejected`);
    // forged identity claims in the JSON / extra headers do not elevate a non-admin session
    r = await call(m, p, TECH, { ...b, isAdmin: true, is_admin: 1, role: 'admin', actor: 'boss', userName: 'boss', adminAuth: { userName: 'boss', secret: 'wrong' } });
    assert.equal(r.status, 403, `${m} ${p} ignores admin claims sent by the app`);
    r = await call(m, p, as('boss', 'wrong-pass'), b);
    assert.equal(r.status, 401, `${m} ${p} with a wrong admin password is rejected`);
  }
  assert.equal(row(a1).name, 'Pump 1', 'rejected requests changed nothing');
  assert.equal(row(a1).status, 'active');

  // ---- edit ----
  const creatorBefore = row(a1).created_by;
  r = await call('PATCH', `/maintenance/assets/${a1}`, BOSS, { asset: { name: 'Mud Pump 1', site: 'Rig B', notes: 'overhauled', serial_number: 'SN-9', asset_type: 'pump', barcode: 'B-1X', created_by: 'forged', actor: 'forged' } });
  assert.equal(r.status, 200, JSON.stringify(r.data));
  assert.equal(r.data.asset.name, 'Mud Pump 1');
  assert.equal(r.data.asset.site, 'Rig B');
  assert.equal(r.data.asset.serial_number, 'SN-9');
  assert.equal(row(a1).barcode, 'B-1X');
  assert.equal(row(a1).created_by, creatorBefore, 'creator is untouched by edits and by submitted created_by');
  assert.equal(audits(a1, 'update').length, 1);
  assert.equal(audits(a1, 'update')[0].actor, 'boss', 'audit actor is the authenticated account');

  r = await call('PATCH', `/maintenance/assets/${a1}`, BOSS, { asset_code: 'PUMP-CHANGED' });
  assert.equal(r.status, 400, 'the asset code (link key) cannot change');
  assert.equal(row(a1).asset_code, 'PUMP-1');
  r = await call('PATCH', `/maintenance/assets/${a1}`, BOSS, { asset: { asset_code: 'PUMP-1', name: 'Mud Pump 1b' } });
  assert.equal(r.status, 200, 're-sending the same code is fine');
  r = await call('PATCH', `/maintenance/assets/${a1}`, BOSS, { name: '   ' });
  assert.equal(r.status, 400);
  r = await call('PATCH', `/maintenance/assets/${a1}`, BOSS, { unknown: 'x' });
  assert.equal(r.status, 400, 'no editable fields');
  r = await call('PATCH', `/maintenance/assets/${a1}`, BOSS, { barcode: 'B-2' });
  assert.equal(r.status, 409, 'barcode owned by another asset');
  r = await call('PATCH', '/maintenance/assets/99999', BOSS, { name: 'x' });
  assert.equal(r.status, 404);

  // ---- orders: one on each asset before archiving ----
  r = await call('POST', '/maintenance/work-orders', TECH, { workOrder: { description: 'Seal leak', asset_id: a2, asset_code: 'PUMP-2', site: 'Rig A', created_by: 'forged' } });
  assert.equal(r.status, 201, JSON.stringify(r.data));
  const order2 = r.data.workOrder.id;
  assert.equal(r.data.workOrder.created_by, 'tech');

  // ---- delete is not offered ----
  r = await call('DELETE', `/maintenance/assets/${a2}`, BOSS, {});
  assert.equal(r.status, 405);
  assert.ok(row(a2), 'asset still exists');

  // ---- archive ----
  r = await call('POST', `/maintenance/assets/${a2}/archive`, BOSS, { reason: 'sold', archived_by: 'forged' });
  assert.equal(r.status, 200, JSON.stringify(r.data));
  assert.equal(r.data.asset.status, 'archived');
  assert.equal(row(a2).archived_by, 'boss', 'archived_by comes from the session');
  assert.ok(row(a2).archived_at);
  assert.equal(audits(a2, 'archive').length, 1);
  r = await call('POST', `/maintenance/assets/${a2}/archive`, BOSS, {});
  assert.equal(r.status, 200);
  assert.equal(audits(a2, 'archive').length, 1, 'archiving twice is idempotent');

  r = await call('GET', '/maintenance/assets', TECH);
  assert.deepEqual(r.data.assets.map(a => a.id), [a1], 'default list hides archived assets (old app versions)');
  r = await call('GET', '/maintenance/assets?include_archived=1', TECH);
  assert.deepEqual(r.data.assets.map(a => [a.id, a.status]).sort(), [[a1, 'active'], [a2, 'archived']].sort(), 'archived assets are available for old records');

  r = await call('PATCH', `/maintenance/assets/${a2}`, BOSS, { name: 'Edit archived' });
  assert.equal(r.status, 409, 'archived assets are read-only until restored');

  // ---- archived assets cannot be used for new work, but old records keep them ----
  r = await call('POST', '/maintenance/work-orders', TECH, { workOrder: { description: 'New job', asset_id: a2 } });
  assert.equal(r.status, 409);
  assert.equal(r.data.code, 'asset_archived');
  r = await call('POST', '/maintenance/work-orders', TECH, { workOrder: { description: 'New job', asset_code: 'PUMP-2' } });
  assert.equal(r.status, 409, 'blocked by code as well');
  r = await call('POST', '/maintenance/work-orders', TECH, { workOrder: { description: 'Other job', asset_id: a1, asset_code: 'PUMP-1' } });
  assert.equal(r.status, 201, 'active assets still work');
  const order1 = r.data.workOrder.id;
  r = await call('POST', '/maintenance/work-orders', TECH, { workOrder: { description: 'No asset job' } });
  assert.equal(r.status, 201, 'orders without an asset still work');

  r = await call('GET', '/maintenance/work-orders', TECH);
  const old = r.data.workOrders.find(o => o.id === order2);
  assert.equal(old.asset_id, a2, 'old order keeps its archived asset');
  assert.equal(old.asset_code, 'PUMP-2');

  r = await call('PATCH', `/maintenance/work-orders/${order2}`, TECH, { workOrder: { description: 'Seal leak - fixed', status: 'closed', asset_id: a2, asset_code: 'PUMP-2' } });
  assert.equal(r.status, 200, 'an old order linked to an archived asset can still be edited: ' + JSON.stringify(r.data));
  assert.equal(raw.prepare('SELECT description,status FROM maintenance_work_orders WHERE id=?').get(order2).description, 'Seal leak - fixed', 'PATCH body is actually applied');
  r = await call('PATCH', `/maintenance/work-orders/${order1}`, TECH, { workOrder: { asset_id: a2, asset_code: 'PUMP-2' } });
  assert.equal(r.status, 409, 'cannot move an order onto an archived asset');
  assert.equal(raw.prepare('SELECT asset_id FROM maintenance_work_orders WHERE id=?').get(order1).asset_id, a1);

  // ---- restore ----
  r = await call('POST', `/maintenance/assets/${a2}/restore`, TECH, {});
  assert.equal(r.status, 403, 'restore is admin only');
  r = await call('POST', `/maintenance/assets/${a2}/restore`, BOSS, {});
  assert.equal(r.status, 200);
  assert.equal(row(a2).status, 'active');
  assert.equal(row(a2).archived_at, null);
  assert.equal(audits(a2, 'restore').length, 1);
  r = await call('POST', `/maintenance/assets/${a2}/restore`, BOSS, {});
  assert.equal(audits(a2, 'restore').length, 1, 'restoring twice is idempotent');
  r = await call('POST', '/maintenance/work-orders', TECH, { workOrder: { description: 'After restore', asset_id: a2 } });
  assert.equal(r.status, 201, 'a restored asset can be picked again');

  // ---- nothing was hard-deleted ----
  assert.equal(raw.prepare('SELECT COUNT(*) n FROM maintenance_assets').get().n, 2);
  console.log('PASS v1.0.78 assets: admin-only edit/archive/restore from the verified session; no delete; archived assets stay in old records and are blocked for new work orders.');
})().catch(e => { console.error(e); process.exitCode = 1; });
