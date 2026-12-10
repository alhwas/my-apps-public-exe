// 1.0.104: الموظفون من الحسابات الموحدة فقط + ماسح باركود احترافي + بحث تام بالباركود.
const test=require('node:test'),assert=require('node:assert/strict'),path=require('node:path'),fs=require('node:fs');
const root=path.resolve(__dirname,'..');
const app=require('./_app_source.cjs')();
const worker=fs.readFileSync(path.join(root,'deployment/inventory-worker-v1.0.114-crew-roles.js'),'utf8');
const gradle=fs.readFileSync(path.join(root,'app/build.gradle.kts'),'utf8');
// 1.0.106: الماسح في ملف مستقل BarcodeScanner.kt
const scan=require('node:fs').readFileSync(path.join(root,'app/src/main/java/com/athir/androidplus/BarcodeScanner.kt'),'utf8');
test('version 1.0.104',()=>{assert.match(gradle,/versionCode = (?:10[4-9]|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9])))/);assert.match(gradle,/versionName = "1\.0\.(?:10[4-9]|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9])))"/)});
test('legacy employee list is gone (app + server + backups)',()=>{
  assert.doesNotMatch(app,/optJSONObject\("registeredEmployees"\)/);
  assert.match(app,/filter \{ it\.isNotBlank\(\) && it\.lowercase\(Locale\.ROOT\) !in admins \}/);
  assert.match(worker,/UPDATE store SET data=json_remove\(data,'\$\.registeredEmployees'\)/);
  assert.match(worker,/UPDATE backups SET data=json_remove\(data,'\$\.registeredEmployees'\)/);
  assert.match(worker,/delete data\.registeredEmployees;/);assert.match(worker,/delete slim\.registeredEmployees;/);
});
test('scanner: frame-only, confirmed, higher resolution, focus, zoom, limited formats',()=>{
  assert.match(scan,/if \(hits\.get\(\) >= 2 && handled\.compareAndSet\(false, true\)\)/);
  assert.match(scan,/cx < fr\.left - padX/);
  assert.match(scan,/android\.util\.Size\(1280, 720\)/);
  assert.match(scan,/startFocusAndMetering/);assert.match(scan,/detectTransformGestures/);assert.match(scan,/setZoomRatio/);
  assert.doesNotMatch(scan,/FORMAT_ALL_FORMATS/);
  assert.match(scan,/BlendMode\.Clear/);assert.match(scan,/HapticFeedbackType\.LongPress/);
});
test('scan → exact barcode match; not found → add item / text search',()=>{
  assert.match(app,/val matches = itemsState\.filter \{ it\.barcode\.trim\(\)\.equals\(code, ignoreCase = true\) \}/);
  assert.match(app,/if\(exactBarcode\) it\.barcode\.trim\(\)\.equals\(search\.trim\(\),true\)/);
  assert.match(app,/لا توجد قطعة بهذا الباركود/);assert.match(app,/pendingItemBarcode = code; selected = null; dialog = "item"/);
});
test('worker updated in place (node syntax)',()=>{ require('node:child_process').execFileSync(process.execPath,['--check',path.join(root,'deployment/inventory-worker-v1.0.114-crew-roles.js')]) });
