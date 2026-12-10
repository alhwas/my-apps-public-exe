const fs=require('node:fs');
const assert=require('node:assert/strict');
const app=require('./_app_source.cjs')();
const worker=fs.readFileSync('deployment/worker-2-announcements.js','utf8');
const gradle=fs.readFileSync('app/build.gradle.kts','utf8');
assert.match(gradle,/versionCode\s*=\s*(?:69|70|71|72|73|74|75|76|77|78|79|80|81|82|83|84|85|86)/);
assert.match(gradle,/versionName\s*=\s*"1\.0\.(?:69|70|71|72|73|74|75|76|77|78|79|80|81|82|83|84|85|86)"/);
assert.match(app,/private fun maintenanceWorkOrderNumber\(operationId:String\):String[\s\S]*?"MNT-" \+ operationId\.filter \{ it\.isLetterOrDigit\(\) \}/);
assert.match(app,/val opId = UUID\.randomUUID\(\)\.toString\(\)[\s\S]*?put\("workOrderNo",maintenanceWorkOrderNumber\(opId\)\)[\s\S]*?operationId=opId/);
assert.match(app,/if \(op\.optString\("type"\) == "maintenance_create"\) syncMaintenanceWorkOrderForRecord\(session, op\)/);
assert.match(app,/if\(entry\.optLong\("workOrderId",0L\)>0L\) return/);
assert.match(app,/private suspend fun syncMaintenanceWorkOrderForRecord[\s\S]*?findExisting\(\)[\s\S]*?status=\$encodedStatus[\s\S]*?assigned_to=\$encodedAssignee[\s\S]*?Api\.request\("\/maintenance\/work-orders","POST"[\s\S]*?if\(runCatching \{ findExisting\(\) \}[\s\S]*?throw e/);
assert.match(app,/\.put\("work_order_no",number\)/);
assert.match(app,/val apiStatus=workOrderApiStatus\(lifecycle\)[\s\S]*?\.put\("status",apiStatus\)/);
assert.match(app,/\.put\("description",description\)/);
assert.match(app,/No parts are sent here: usedParts were already deducted atomically with maintenance_create/);
// The server ledger acknowledges exact replays, rejects changed payload for the same operation ID,
// and performs maintenance plus used-parts deduction in one guarded batch.
const apply=worker.slice(worker.indexOf('async function applyOfflineOperation'),worker.indexOf('\nfunction entryKey'));
assert.match(apply,/if \(cleanName\(previous\.request_hash\) !== requestHash\)/);
assert.match(apply,/if \(cleanName\(previous\.actor\) !== actor\)/);
assert.match(apply,/if \(type === "maintenance_create"\)[\s\S]*?INSERT INTO maintenance_entries/);
assert.match(apply,/operationId\+":part:"\+x\.id/);
assert.match(apply,/env\.DB\.batch\(stmts\)/);
// The separate order endpoint accepts the stable number and enforces uniqueness in its table.
assert.match(worker,/work_order_no TEXT NOT NULL UNIQUE/);
const post=worker.slice(worker.indexOf('if (path === "/maintenance/work-orders" && request.method === "POST")'),worker.indexOf('if (path.startsWith("/maintenance/work-orders/") && request.method === "PATCH")'));
assert.match(post,/const x=body\.workOrder\|\|body; const no=cleanName\(x\.work_order_no\)/);
assert.match(post,/INSERT INTO maintenance_work_orders[\s\S]*?VALUES\(/);
// Work-order close detects the stable number before producing a second maintenance entry.
assert.match(app,/private fun hasWorkOrderMaintenanceLog[\s\S]*?row\.optString\("workOrderNo"\)==workOrderNo/);
assert.match(app,/workOrderMaintenanceEntry\(o\.raw,issued,active\.username,assetCode\)/);
console.log('PASS v1.0.69 stable maintenance-to-order key, retry reconciliation, Worker uniqueness/idempotency, and no duplicate parts path');
