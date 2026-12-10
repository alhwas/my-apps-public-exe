const assert = require('node:assert/strict');
const fs = require('node:fs');
const worker = fs.readFileSync('deployment/worker-2-announcements.js', 'utf8');
const app = require('./_app_source.cjs')();
const gradle = fs.readFileSync('app/build.gradle.kts', 'utf8');

// The endpoint must attribute operations from authenticated middleware, never JSON payload.
const route = worker.slice(worker.indexOf('if (path === "/offline/operations"'), worker.indexOf('if (path === "/inventory/items" && request.method === "GET")'));
assert.match(route, /const actor=cleanName\(request\.__who && request\.__who\.userName\)/);
assert.doesNotMatch(route, /body\.userName|payload\.userName/);
assert.match(route, /applyOfflineOperation\(env,request.__who,body\)/);

// Durable per-account local outbox, actor binding, system connectivity retry and stable IDs.
assert.match(app, /private fun offlineOutboxKey\(actor: String\) = "\$\{actor\}_offline_outbox"/);
assert.match(app, /DataCache\.putDurable\(prefs, offlineOutboxKey\(actor\)/);
assert.match(app, /setRequiredNetworkType\(NetworkType\.CONNECTED\)/);
assert.match(app, /if \(currentActor != actor \|\| secret\.isBlank\(\)\) return Result\.success\(\)/);
assert.match(app, /if \(op\.optString\("actor"\) != actor\) continue/);
assert.match(app, /operationId.*UUID\.randomUUID\(\)/);
assert.match(app, /return Result\.retry\(\)/);
assert.match(app, /"\/offline\/operations"/);

// Both inventory and maintenance are queued locally, with original event time and payload.
assert.match(app, /queueOfflineOperation\("item_create", JSONObject\(\)\.put\("item", JSONObject\(item\.toString\(\)\)\)\)/);
assert.match(app, /queueOfflineOperation\("item_update"[\s\S]{0,240}expectedUpdatedAt/);
assert.match(app, /queueOfflineOperation\("movement"[\s\S]{0,1200}eventAt/);
assert.match(app, /queueOfflineOperation\("maintenance_create"[\s\S]{0,200}eventAt=eventAt/);
assert.match(app, /queueOfflineOperation\("maintenance_edit"[\s\S]{0,300}expectedUpdatedAt/);
assert.match(app, /mergePendingMaintenanceRows/);
assert.match(worker, /type === \"maintenance_edit\"/);
assert.ok(worker.includes('if(!actorIsAdmin && maintenanceRecordOwner(beforeEntry)!==actor)'), 'admin or record owner may edit');
assert.match(worker, /UPDATE maintenance_entries SET data=\?,updated_at=\? WHERE entry_key=\? AND updated_at=\?/);
assert.match(worker, /operationId\+":part:"\+change\.id/);
assert.match(worker, /Math\.max\(Date\.now\(\),Number\.isFinite\(priorUpdatedMs\)\?priorUpdatedMs\+1:0\)/);
assert.match(app, /"usedParts"/);
assert.match(app, /private fun isQueueProblem\(op: JSONObject\) = op\.optString\("status"\) == "conflict" \|\| op\.optString\("status"\) == "needs_login"/);
assert.match(app, /_localPending/);

// Worker's offline route supports all operation kinds, records separate event/receipt times,
// uses an atomic guard + op ledger, and returns conflicts instead of overwriting stale edits.
const apply = worker.slice(worker.indexOf('async function applyOfflineOperation'), worker.indexOf('\nfunction entryKey'));
for (const kind of ['item_create', 'item_update', 'movement', 'maintenance_create', 'maintenance_edit']) assert.ok(apply.includes(`type === "${kind}"`), `supports ${kind}`);
assert.match(apply, /offline_operations\(operation_id,actor,operation_type,event_at,received_at,request_hash,result\)/);
assert.match(apply, /requestHash/);
assert.match(apply, /WHERE operation_id=\?/);
assert.match(apply, /if \(cleanName\(previous\.actor\) !== actor\)/);
assert.match(apply, /if \(cleanName\(previous\.request_hash\) !== requestHash\)/);
assert.match(apply, /eventAt, receivedAt/);
assert.match(apply, /expectedUpdatedAt/);
assert.match(apply, /versionSql="updated_at=\?"/);
assert.match(apply, /payload\.base/);
assert.match(apply, /quantity=\? AND quantity\+\?>=0/);
assert.match(apply, /quantity!=\? OR quantity<\?/);
assert.match(apply, /env\.DB\.batch\(stmts\)/);
assert.match(apply, /event_at,operation_id/);
assert.match(apply, /entry\.createdBy=actor; entry\.employee=actor/);
assert.match(apply, /operationId\+":part:"\+x\.id/);

// Barcode remains attached from input through queue, Worker DB write, API list, and Android search.
assert.match(app, /put\("barcode",barcodeValue\)/);
assert.match(app, /put\("barcode",item\.barcode\)/);
assert.match(app, /optString\("barcode"\)/);
assert.match(app, /it\.barcode\.contains\(search,true\)/);
assert.match(worker, /barcode: row\.barcode \|\| ""/);
assert.match(worker, /const barcode=cleanName\(item\.barcode \|\| item\.barCode\)/);
assert.match(worker, /INSERT INTO inventory_items\(name_ar,name_en,barcode,quantity/);
assert.match(worker, /SELECT \* FROM inventory_items WHERE active=1 ORDER BY name_ar/);
assert.match(worker, /idx_inventory_items_barcode/);

assert.match(gradle, /versionCode = (?:69|70|71|72|73|74|75|76|77|78|79|80|81|82|83|84|85|86)/);
assert.match(gradle, /versionName = "1\.0\.(?:69|70|71|72|73|74|75|76|77|78|79|80|81|82|83|84|85|86)"/);

// v1.0.54: a stuck operation must be recoverable and must not block the rest of the queue.
const doWork = app.slice(app.indexOf('private suspend fun syncOfflineOutboxNow'), app.indexOf('private suspend fun applyMaintenancePartMovements'));
assert.match(doWork, /if \(status == "conflict"\) continue/);
assert.doesNotMatch(doWork, /status == "conflict" \|\| status == "needs_login"\) return/);
assert.match(doWork, /e\.statusCode == 408 \|\| e\.statusCode == 425 \|\| e\.statusCode == 429\)\) return@withLock OutboxSyncResult\.RETRY/);
assert.match(doWork, /e\.statusCode in 400\.\.499[\s\S]{0,260}continue/);
assert.match(app, /fun retryQueueProblems\(\)/);
assert.match(app, /fun discardQueueProblems\(\)/);
assert.match(app, /private fun OfflineQueueBanner\(/);
assert.match(app, /confirmDiscardQueue/);
assert.match(app, /put\("base", JSONObject\(\)\.put\("name_ar", refreshedOld\.ar\)/);
console.log('PASS v1.0.54 maintenance-edit source-contract tests (queue recovery UI, non-blocking conflicts, 429 retry, field-version edits); includes the v1.0.52 contract:: durable per-account outbox/reconnect; authenticated actor; inventory and maintenance operation paths; timestamp/idempotency/CAS conflict guards; barcode persistence through Worker list and device search; version metadata.');

// v1.0.55: instant foreground sync, no blocking banner after save.
assert.match(app, /syncOutboxAndConfirm\(\)/);
assert.match(app, /ExistingWorkPolicy\.REPLACE/);
assert.doesNotMatch(app, /جاري مزامنة تغييرات الكمية بأمان/);
console.log('PASS v1.0.55 instant-sync contract');
