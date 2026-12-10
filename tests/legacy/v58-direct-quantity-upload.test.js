const fs = require('node:fs');
const assert = require('node:assert/strict');
const app = require('./_app_source.cjs')();
const gradle = fs.readFileSync('app/build.gradle.kts', 'utf8');
const saveStart = app.indexOf('suspend fun saveInventoryDraft()');
const saveEnd = app.indexOf('LaunchedEffect(inventoryEditActivity', saveStart);
assert(saveStart >= 0 && saveEnd > saveStart, 'quantity save function exists');
const save = app.slice(saveStart, saveEnd);
assert.match(save, /persistPendingInventoryEdits\(\)[\s\S]*?hasValidatedInternet\(ctx\)[\s\S]*?syncQuantityOperationViaInventory/,
  'persist recoverable edit then try upload directly only when network is validated');
assert.ok(save.indexOf('syncQuantityOperationViaInventory') < save.indexOf('queueOfflineOperation("movement", payload'),
  'create durable outbox fallback only after direct attempt');
assert.match(save, /queueOfflineOperation\("movement", payload, opId, eventAt, queuedStatus, queuedMessage\)/,
  'fallback preserves operation ID and original event time');
assert.match(app, /serverQty == target[\s\S]*?serverQty != expected[\s\S]*?Api\.request\("\/inventory", "PUT"/,
  'reconcile actual server quantity before writing target');
assert.match(app, /eventTimes\[id\] = it/, 'local pending edit restores event timestamp after interruption');
assert.match(save, /\.put\(\"directAttempt\", true\)/, 'immediate online write is distinct from delayed offline retry');
assert.match(app, /serverUpdatedAt = candidate\.optString\(\"updated_at\"[\s\S]*?Instant\.parse\(op\.optString\(\"eventAt\"\)\)[\s\S]*?workerAt\.isAfter\(savedAt\)[\s\S]*?status\", \"conflict\"/, 'offline retry preserves a newer Worker item based on saved date/time');
assert.match(gradle, /versionCode = (?:69|70|71|72|73|74|75|76|77|78|79|80|81|82|83|84|85|86)/);
assert.match(gradle, /versionName = "1\.0\.(?:69|70|71|72|73|74|75|76|77|78|79|80|81|82|83|84|85|86)"/);
console.log('PASS v1.0.62 direct-online quantity upload with offline durable fallback and target reconciliation');
