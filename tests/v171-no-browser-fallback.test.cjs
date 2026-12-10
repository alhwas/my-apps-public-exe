// 1.0.171: إزالة مسار فتح المتصفح عند فشل التثبيت — زر «تثبيت» يفتح مثبّت أندرويد من الملف الداخلي فقط، ولا يُفتح GitHub في Chrome أبدًا.
const test=require('node:test'),assert=require('node:assert/strict'),fs=require('node:fs'),path=require('node:path');
const root=path.join(__dirname,'..');
const d=path.join(root,'app/src/main/java/com/athir/androidplus');
const r=f=>fs.readFileSync(path.join(d,f),'utf8');
const m=r('MainActivity.kt'), u=r('UpdateDownload.kt');

test('version pinned to 173 / 1.0.173',()=>{
  const g=fs.readFileSync(path.join(root,'app/build.gradle.kts'),'utf8');
  assert.match(g,/versionCode = 17[3-9]/); assert.match(g,/versionName = "1\.0\.17[3-9]"/);
});

test('openInventoryUpdateInBrowser no longer opens the browser',()=>{
  const fn = m.slice(m.indexOf('fun openInventoryUpdateInBrowser()'), m.indexOf('fun downloadInventoryUpdate()'));
  assert.doesNotMatch(fn,/startActivity/);
  assert.doesNotMatch(fn,/ACTION_VIEW/);
  assert.doesNotMatch(fn,/Uri\.parse\(link\)/);
  assert.match(fn,/updateStatus = "error"/);
});

test('install FAILED outcome shows in-app error instead of opening the browser',()=>{
  assert.doesNotMatch(m,/UpdateInstallOutcome\.FAILED -> \{ openInventoryUpdateInBrowser/);
  assert.match(m,/UpdateInstallOutcome\.FAILED -> \{ updateStatus = "error" \}/);
  assert.doesNotMatch(u,/يُفتح رابط التحديث في المتصفح/);
  assert.doesNotMatch(u,/the update link opens in the browser/);
});

test('MANAGE_EXTERNAL_STORAGE stays removed and completeness check stays',()=>{
  const man=fs.readFileSync(path.join(root,'app/src/main/AndroidManifest.xml'),'utf8');
  assert.doesNotMatch(man,/MANAGE_EXTERNAL_STORAGE/);
  assert.match(u,/DownloadManager\.STATUS_SUCCESSFUL/); assert.match(u,/getUriForDownloadedFile\(id\)/);
});
