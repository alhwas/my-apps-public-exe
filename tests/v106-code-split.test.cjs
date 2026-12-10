// 1.0.106: تقسيم MainActivity.kt إلى ملفات منظمة في الحزمة نفسها دون تغيير السلوك.
const test=require('node:test'),assert=require('node:assert/strict'),path=require('node:path'),fs=require('node:fs');
const root=path.resolve(__dirname,'..');
const dir=path.join(root,'app/src/main/java/com/athir/androidplus');
const gradle=fs.readFileSync(path.join(root,'app/build.gradle.kts'),'utf8');
const files=fs.readdirSync(dir).filter(f=>f.endsWith('.kt'));
test('version 1.0.106',()=>{assert.match(gradle,/versionCode = (?:10[6-9]|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9])))/);assert.match(gradle,/versionName = "1\.0\.(?:10[6-9]|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9])))"/)});
test('source is split into themed files of the same package',()=>{
  for(const f of ['MainActivity','AppNetwork','AppModels','OfflineSync','Notifications','Theme','Components','AppUpdates','HomeUi','InventoryUi','MaintenanceUi','Images','Reports','SettingsUi','BarcodeScanner','HandoverUi'])
    assert.ok(files.includes(f+'.kt'),f);
  for(const f of files){const s=fs.readFileSync(path.join(dir,f),'utf8');assert.match(s,/^package com\.athir\.androidplus\n/,f)}
  assert.ok(fs.readFileSync(path.join(dir,'MainActivity.kt'),'utf8').split('\n').length<2400,'MainActivity.kt is much smaller');
});
test('no top-level private left (files must see each other)',()=>{
  for(const f of files){const s=fs.readFileSync(path.join(dir,f),'utf8');assert.doesNotMatch(s,/^(?:@[\w.]+(?:\([^)\n]*\))?\s+)*private (?:suspend )?(?:fun|val|var|const|class|data class|object|enum class)\b/m,f)}
});
test('manifest classes still in the package',()=>{
  const all=files.map(f=>fs.readFileSync(path.join(dir,f),'utf8')).join('\n');
  assert.match(all,/^class MainActivity\b/m);assert.match(all,/^class InventoryFirebaseMessagingService\b/m);
});
test('each declaration exists exactly once across files',()=>{
  const all=files.map(f=>fs.readFileSync(path.join(dir,f),'utf8')).join('\n');
  for(const n of ['fun AndroidPlusContent(','fun HandoverDetailsDialog(','fun BarcodeScannerDialog(','object Api','fun syncOfflineOutboxNow(','fun MaintenanceDialog(','fun InventoryScreen('])
    assert.equal(all.split(n).length-1,1,n);
});
