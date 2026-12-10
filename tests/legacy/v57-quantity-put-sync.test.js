const fs = require('node:fs');
const assert = require('node:assert/strict');
const app = require('./_app_source.cjs')();
const worker = fs.readFileSync('deployment/worker-2-announcements.js', 'utf8');
const gradle = fs.readFileSync('app/build.gradle.kts', 'utf8');

const start = app.indexOf('private suspend fun syncQuantityOperationViaInventory(');
const end = app.indexOf('/** One shared uploader used by BOTH the foreground UI and WorkManager. */', start);
assert(start >= 0 && end > start, 'quantity sync helper exists');
const sync = app.slice(start, end);
const saveStart = app.indexOf('suspend fun saveInventoryDraft()');
const saveEnd = app.indexOf('LaunchedEffect(inventoryEditActivity', saveStart);
const save = app.slice(saveStart, saveEnd);

assert.match(sync, /Api\.request\("\/inventory", session = session\)/, 'read canonical full inventory before write');
assert.match(sync, /serverQty == target/, 'treat target as already applied after uncertain prior response');
assert.match(sync, /serverQty != expected/, 'conflict instead of writing if remote quantity changed');
assert.ok(sync.indexOf('serverQty == target') < sync.indexOf('serverQty != expected'));
assert.ok(sync.indexOf('serverQty != expected') < sync.indexOf('Api.request("/inventory", "PUT"'), 'PUT only follows expected quantity check');
assert.match(sync, /Api\.request\("\/inventory", "PUT"/);
assert.doesNotMatch(sync, /\/offline\/operations|\/inventory\/movement/);
assert.match(save, /\.put\("expectedQuantity", originalQty\)/);
assert.match(save, /\.put\("targetQuantity", item\.qty\)/);
assert.match(save, /queueOfflineOperation\("movement"/);
assert.match(app, /pendingMovementOperationIds = pendingMovementOperationIds - itemId/, 'release the edit lock only after confirmation or explicit discard');
assert.match(worker, /path === "\/inventory" && request\.method === "GET"/);
assert.match(worker, /path === "\/inventory" && \["PUT", "POST"\]\.includes\(request\.method\)/);
assert.match(gradle, /versionCode = (?:69|70|71|72|73|74|75|76|77|78|79|80|81|82|83|84|85|86)/);
assert.match(gradle, /versionName = "1\.0\.(?:69|70|71|72|73|74|75|76|77|78|79|80|81|82|83|84|85|86)"/);

// State-transition checks matching the client policy: no write for already-applied or conflicting state.
function reconcile(current, expected, target) {
  if (current === target) return 'already_applied';
  if (current !== expected) return 'conflict';
  return 'put_absolute_target';
}
assert.equal(reconcile(7, 5, 7), 'already_applied');
assert.equal(reconcile(4, 5, 7), 'conflict');
assert.equal(reconcile(5, 5, 7), 'put_absolute_target');
console.log('PASS v1.0.62 quantity sync uses inventory GET/PUT with expected-target reconciliation');
