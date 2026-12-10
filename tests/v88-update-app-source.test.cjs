const test=require('node:test'),assert=require('node:assert/strict'),fs=require('node:fs'),path=require('node:path');
const root=path.resolve(__dirname,'..');const a=require('./_app_source.cjs')();
test('FCM app.update message opens update prompt via notification tap',()=>{assert.match(a,/data\["type"\]=="app\.update"/);assert.match(a,/override fun onNewIntent\(intent: Intent\)/);assert.match(a,/getStringExtra\("type"\) == "app\.update"/);assert.match(a,/putExtras\(extras\)/)});
test('update dialog exists and Later is remembered per version',()=>{assert.match(a,/InventoryUpdateDialog\(/);assert.match(a,/update_dismissed_version/);assert.match(a,/checkInventoryUpdates\(silent = true, force = forced\)/)});
test('APK, PDF print, images, CSV and backup go through the notification-permission gate',()=>{
 assert.match(a,/withDownloadNotifications \{ printInventoryReport\(/);
 assert.match(a,/onDownload=\{item->withDownloadNotifications \{ try \{ downloadImage/);
 assert.match(a,/else withDownloadNotifications \{\s*try \{\s*val filename/);
 assert.match(a,/onExportCsv=\{withLinks->withDownloadNotifications/)});
test('1.0.172: direct install like Android Plus, after verifying the file',()=>{const u=fs.readFileSync(path.join(root,'app/src/main/java/com/athir/androidplus/UpdateDownload.kt'),'utf8');assert.match(u,/fun verifyUpdateApk\(/);assert.match(u,/apk\.packageName != context\.packageName/);assert.match(u,/UpdateInstallOutcome\.SIGNATURE/);assert.match(u,/canRequestPackageInstalls\(\)/);assert.match(a,/fun openInventoryUpdateInBrowser\(\)/);const m=fs.readFileSync(path.join(root,'app/src/main/AndroidManifest.xml'),'utf8');assert.match(m,/REQUEST_INSTALL_PACKAGES/)});
