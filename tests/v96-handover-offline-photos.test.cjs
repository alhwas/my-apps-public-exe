// v1.0.96: صور التسليم تُحفظ في الجهاز بدون إنترنت وتُرفع تلقائيًا قبل إرسال العملية.
const test=require('node:test'),assert=require('node:assert/strict'),fs=require('node:fs'),path=require('node:path');
const root=path.resolve(__dirname,'..');
const app=require('./_app_source.cjs')();
const gradle=fs.readFileSync(path.join(root,'app/build.gradle.kts'),'utf8');
test('version 1.0.96',()=>{assert.match(gradle,/versionCode = (?:9[6789]|(?:10[0-9]|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9]))))/);assert.match(gradle,/versionName = "1\.0\.(?:9[6789]|(?:10[0-9]|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9]))))"/)});
test('photo is copied locally first, uploaded when online, queued otherwise with one distinctive notice',()=>{
 const picker=app.slice(app.indexOf('private fun rememberHandoverPhotoPicker'),app.indexOf('private fun HandoverAddPhotoTile'));
 assert.match(picker,/saveHandoverPhotoLocally\(ctx,uri\)/);
 assert.match(picker,/onAdded\(local\)[\s\S]*if\(!hasValidatedInternet\(ctx\)\)\{ queuedOffline\(\)/,'no network wait when offline');
 assert.match(picker,/if\(!offlineShown\)\{ offlineShown=true; onOffline\(\) \}/,'notice shown once per dialog');
 assert.match(app,/text\("لا يوجد اتصال بالإنترنت","No internet connection"\)/);
 assert.match(app,/LaunchedEffect\(Unit\)\{ delay\(4000L\); onDismiss\(\) \}/,'notice closes by itself');
});
test('sync uploads local photos before sending and keeps the operation queued on network failure',()=>{
 const syncStart=app.indexOf('private suspend fun syncOfflineOutboxNow');const sync=app.slice(syncStart,app.indexOf('OutboxSyncResult.DONE\n}',syncStart));
 assert.match(sync,/resolveLocalHandoverPhotos\(context, session/);
 assert.match(sync,/catch \(_: Exception\) \{ return@withLock OutboxSyncResult\.RETRY \}/);
 assert.match(app,/syncOfflineOutboxNow\(prefs, actor, session, applicationContext\)/,'background worker can upload photos too');
 assert.match(app,/if \(uri\.scheme == "file"\) "image\/jpeg"/);
});
