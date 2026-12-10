// Regression: /maintenance must return each record's DB revision, or safe edits are blocked.
const assert = require('node:assert/strict');
const fs = require('node:fs');
const vm = require('node:vm');
const source = fs.readFileSync('deployment/worker-2-announcements.js', 'utf8');
const start = source.indexOf('async function readMaintenanceEntries(env) {');
const end = source.indexOf('\n\nasync function getStore', start);
assert(start >= 0 && end > start, 'readMaintenanceEntries helper exists');
const helper = source.slice(start, end);
let observedSql = '';
const env = { DB: { prepare(sql) { observedSql = sql; return { async all() { return { results: [
  { entry_key: 'entry-7', data: JSON.stringify({ workType: 'إصلاح', timestamp: 1732443000000 }), updated_at: '2026-11-24T18:00:00.000Z' }
] }; } }; } } };
const context = { String, JSON };
vm.createContext(context);
vm.runInContext(`${helper}\nglobalThis.readMaintenanceEntries = readMaintenanceEntries;`, context);
(async () => {
  const rows = await context.readMaintenanceEntries(env);
  assert.match(observedSql, /SELECT\s+entry_key\s*,\s*data\s*,\s*updated_at/i, 'query selects the revision used by edit concurrency checks');
  assert.equal(rows.length, 1);
  assert.equal(rows[0]._entryKey, 'entry-7');
  assert.equal(rows[0]._recordUpdatedAt, '2026-11-24T18:00:00.000Z', 'server revision reaches the app so a valid edit can be queued');
  console.log('v62 maintenance edit revision regression passed');
})().catch(error => { console.error(error); process.exitCode = 1; });
