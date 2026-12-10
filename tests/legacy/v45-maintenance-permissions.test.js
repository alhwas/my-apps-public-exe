// Focused permission regression test for the shipped Worker source.
// The ownership helpers below are extracted verbatim from deployment/worker-2-announcements.js.
const fs = require('fs');
const vm = require('vm');
const assert = require('assert');
const source = fs.readFileSync('deployment/worker-2-announcements.js', 'utf8');
const clean = source.match(/const cleanName = value =>[^\n]+/)[0];
const helper = name => {
  const re = new RegExp(`function ${name}\\([\\s\\S]*?\\n}`);
  const match = source.match(re);
  assert(match, `Worker helper ${name} exists`);
  return match[0];
};
const sandbox = {};
vm.createContext(sandbox);
vm.runInContext([clean, helper('entryKey'), helper('maintenanceRecordOwner'), helper('mayManageMaintenanceRecord'), helper('storedMaintenanceData'),
`globalThis.api={entryKey,maintenanceRecordOwner,mayManageMaintenanceRecord,storedMaintenanceData,cleanName};`].join('\n'), sandbox);
const {api} = sandbox;
const rowAlice = {id:'a1', createdBy:'alice', employee:'mallory'};
const rowLegacy = {id:'old1', employee:'bob'};
assert.strictEqual(api.mayManageMaintenanceRecord({userName:'admin',isAdmin:true}, rowAlice), true, 'admin manages any record');
assert.strictEqual(api.mayManageMaintenanceRecord({userName:'alice',isAdmin:false}, rowAlice), true, 'owner manages own record');
assert.strictEqual(api.mayManageMaintenanceRecord({userName:'bob',isAdmin:false}, rowAlice), false, 'other employee cannot manage record');
assert.strictEqual(api.mayManageMaintenanceRecord({userName:'Alice',isAdmin:false}, rowAlice), false, 'identity comparison is exact and matches UI');
assert.strictEqual(api.mayManageMaintenanceRecord({userName:'bob',isAdmin:false}, rowLegacy), true, 'legacy employee attribution is supported');
assert.strictEqual(api.mayManageMaintenanceRecord({userName:'',isAdmin:false}, rowAlice), false, 'missing actor cannot manage');
assert.strictEqual(api.maintenanceRecordOwner(rowAlice), 'alice', 'server-trusted createdBy wins over client employee value');
assert.strictEqual(api.entryKey({_entryKey:'stable',id:'other'},0), 'stable', 'stable key precedence');
assert.strictEqual(api.storedMaintenanceData({_entryKey:'x',id:'a'})._entryKey, undefined, 'transport key is not persisted as record data');

// Route/security wiring regression checks against actual source, not a handwritten mock.
const authGate = source.indexOf('const who = await authenticate(request, body, env)');
const firstBusinessRoute = source.indexOf('if (path === "/admin/scrub-secrets"');
assert(authGate > 0 && firstBusinessRoute > authGate && source.indexOf('request.__who = who', authGate) < firstBusinessRoute,
  'authentication and actor assignment precede business routes');
const deleteStart = source.indexOf('if (path === "/maintenance/entries" && request.method === "DELETE")');
const deleteEnd = source.indexOf('if (path === "/maintenance" && ["PUT", "POST"].includes(request.method))', deleteStart);
assert(deleteStart > 0 && deleteEnd > deleteStart, 'dedicated DELETE route exists before general maintenance PUT');
const deleteRoute = source.slice(deleteStart, deleteEnd);
for (const token of ['request.__who', 'SELECT entry_key,data FROM maintenance_entries', 'mayManageMaintenanceRecord(actor,record)', 'DELETE FROM maintenance_entries WHERE entry_key=?', 'deleted.meta?.changes>0'])
  assert(deleteRoute.includes(token), `DELETE route enforces ${token}`);
const putRoute = source.slice(deleteEnd, source.indexOf('if (path === "/visits"', deleteEnd));
for (const token of ['maintenanceRecordOwner(previous)', 'mayManageMaintenanceRecord(actor,previous)', 'candidate.createdBy=actorName', 'if(!incomingByKey.has(key))'])
  assert(putRoute.includes(token), `PUT route enforces ${token}`);
assert(putRoute.includes('رُفض الحفظ: لا يمكن حذف سجل عبر الحفظ العام'), 'bulk PUT cannot delete records by omission');

const app = require('./_app_source.cjs')();
assert(app.includes('session.admin || maintenanceRecordOwner(entry.raw) == session.username'), 'details/edit/delete visibility uses exact matching owner or admin');
assert(app.includes('isAdmin || maintenanceRecordOwner(e.raw) == username'), 'record-card edit affordance uses same exact matching rule');
assert(/Api\.request\(\"\/maintenance\/entries\",\s*\"DELETE\"/.test(app), 'UI delete action invokes protected DELETE endpoint');
assert(app.includes('.put("createdBy",s.username)'), 'UI stamps new record creator; Worker authoritatively overwrites from authenticated actor');
assert(putRoute.includes('Do not let a submitted unchanged legacy row acquire ownership from the editor'), 'unowned legacy rows cannot be claimed by the editing user');
console.log('PASS: Worker helper, route, and UI authorization regression assertions');
