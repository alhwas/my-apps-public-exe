const test=require('node:test');const assert=require('node:assert');const fs=require('fs');const path=require('path');
const root=path.join(__dirname,'..');const m=fs.readFileSync(path.join(root,'app/src/main/java/com/athir/androidplus/MainActivity.kt'),'utf8');
const w=fs.readFileSync(path.join(root,'deployment/inventory-worker-v1.0.115-crew-roles.js'),'utf8');
test('stopped edit resurfaces the retry banner with its reason',()=>{
  assert.match(m,/if\(isQueueProblem\(pendingEdit\)\) \{\s*dismissedProblemId=""\s*offlineQueueMessage=queueProblemMessage\(cachePrefs,s\.username,""\)/);
  assert.match(m,/تعديلك السابق لهذا السجل متوقف/);});
test('worker: owner of the linked maintenance log may edit its work order',()=>{
  assert.match(w,/async function ownsLinkedMaintenanceLog\(env, actor, workOrder\)/);
  assert.match(w,/if\(!canManageWorkOrder\(actor,before\) && !\(await ownsLinkedMaintenanceLog\(env,actor,before\)\)\)/);
  assert.match(w,/mayManageMaintenanceRecord\(actor, item\)/);});
test('version 1.0.148',()=>{assert.match(fs.readFileSync(path.join(root,'app/build.gradle.kts'),'utf8'),/versionName = "1\.0\.1(?:4[8-9]|5[0-9]|[6-9][0-9])"/)});
