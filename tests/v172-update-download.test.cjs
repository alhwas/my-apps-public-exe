// 1.0.172: Android DownloadManager is the single owner of update download, progress and public APK URI.
const test=require('node:test'),assert=require('node:assert/strict'),fs=require('node:fs'),path=require('node:path');
const root=path.join(__dirname,'..');
const d=path.join(root,'app/src/main/java/com/athir/androidplus');const r=f=>fs.readFileSync(path.join(d,f),'utf8');
const app=path.join(root,'app/src/main');
const u=r('UpdateDownload.kt'),m=r('MainActivity.kt');

test('version is 173 / 1.0.173',()=>{
  const g=fs.readFileSync(path.join(root,'app/build.gradle.kts'),'utf8');
  assert.match(g,/versionCode = 17[3-9]/);assert.match(g,/versionName = "1\.0\.17[3-9]"/);
});

test('update APK is downloaded by Android DownloadManager directly to public Downloads',()=>{
  assert.match(u,/DownloadManager\.Request\(uri\)/);
  assert.match(u,/\.setDestinationInExternalPublicDir\(Environment\.DIRECTORY_DOWNLOADS, "\$UPDATE_FOLDER_NAME\/\$UPDATE_FIXED_NAME"\)/);
  assert.match(u,/else request\.setDestinationInExternalFilesDir\(context, Environment\.DIRECTORY_DOWNLOADS/,'1.0.174: Android 8–9 بلا صلاحية كتابة');
  assert.match(u,/VISIBILITY_VISIBLE_NOTIFY_COMPLETED/);
  assert.match(u,/manager\.enqueue\(request\)/);
  assert.match(u,/manager\.query\(DownloadManager\.Query\(\)\.setFilterById\(id\)\)/);
  assert.match(u,/getUriForDownloadedFile\(id\)/);
  assert.doesNotMatch(u,/class UpdateDownloadService|startForegroundService|HttpURLConnection/);
  assert.doesNotMatch(m,/UpdateDownloadService/);
});

test('installer receives the exact DownloadManager content URI and APK MIME type',()=>{
  assert.match(u,/getUriForDownloadedFile\(id\)/);
  assert.match(u,/\.setDataAndType\(uri, "application\/vnd\.android\.package-archive"\)/);
  assert.match(u,/FLAG_GRANT_READ_URI_PERMISSION/);
  assert.doesNotMatch(u,/Intent\(Intent\.ACTION_VIEW, uri\)\s*\.setType/);
});

test('unknown-app-sources permission is requested before launching installer',()=>{
  const man=fs.readFileSync(path.join(app,'AndroidManifest.xml'),'utf8');
  assert.match(man,/REQUEST_INSTALL_PACKAGES/);
  assert.match(u,/canRequestPackageInstalls\(\)/);
  assert.match(u,/ACTION_MANAGE_UNKNOWN_APP_SOURCES/);
  assert.match(u,/UPDATE_PERMISSION_PENDING_KEY, true/);
  assert.match(u,/fun shouldAutoInstallUpdate\(/);
  assert.match(m,/shouldAutoInstallUpdate\(ctx, uiPrefs, updateStatus\)/);
});

test('custom foreground service and its permissions are removed',()=>{
  const man=fs.readFileSync(path.join(app,'AndroidManifest.xml'),'utf8');
  assert.doesNotMatch(man,/\.UpdateDownloadService|FOREGROUND_SERVICE/);
  assert.doesNotMatch(u,/class UpdateDownloadService|startForeground\(/);
});

test('downloaded APK package and signer are checked before install',()=>{
  assert.match(u,/fun verifyUpdateApk\(/);
  assert.match(u,/apk\.packageName != context\.packageName/);
  assert.match(u,/updateSignerDigests\(apk\)/);
  assert.doesNotMatch(u,/versionName != expectedVersion|apk\.versionName/);
  assert.match(m,/compareInventoryVersions\(manifest\.version, installedAppVersion\) > 0/);
});

test('update UI and worker/backend source are preserved',()=>{
  const all=fs.readdirSync(d).filter(f=>f.endsWith('.kt')).map(r).join('\n');
  assert.equal(all.split('fun InventoryUpdateDialog(').length-1,1);
  assert.match(u,/WavyDownloadRing\(/);
  const dir=path.join(root,'deployment');
  const worker=fs.readdirSync(dir).filter(f=>f.endsWith('.js')&&/worker/i.test(f));
  assert.ok(worker.length>0,'worker file present');
});
