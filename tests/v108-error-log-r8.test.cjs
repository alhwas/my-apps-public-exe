// 1.0.108: سجل الأعطال + R8 بالطريقة الآمنة + مفاتيح القوائم.
const test=require('node:test'),assert=require('node:assert/strict'),path=require('node:path'),fs=require('node:fs');
const root=path.resolve(__dirname,'..');
const app=require('./_app_source.cjs')();
const worker=fs.readFileSync(path.join(root,'deployment/inventory-worker-v1.0.114-crew-roles.js'),'utf8');
const gradle=fs.readFileSync(path.join(root,'app/build.gradle.kts'),'utf8');
const rules=fs.readFileSync(path.join(root,'app/proguard-rules.pro'),'utf8');
test('version 1.0.108',()=>{assert.match(gradle,/versionCode = (?:10[89]|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9])))/);assert.match(gradle,/versionName = "1\.0\.(?:10[89]|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9])))"/)});
test('crashes are captured, stored on the phone and uploaded later',()=>{
  assert.match(app,/Thread\.setDefaultUncaughtExceptionHandler/);
  assert.match(app,/ErrorReporter\.install\(applicationContext\);(?: syncAppLanguage\(applicationContext\);)? super\.onCreate/);
  assert.match(app,/"error_reports"/);
  assert.match(app,/Api\.request\("\/errors", "POST"/);
  assert.match(app,/if \(e !is ApiHttpException \|\| e\.statusCode >= 500\) ErrorReporter\.record\(ctx, e\)/,'only unexpected errors, not normal rejections');
});
test('admin screen + notification opens the exact error',()=>{
  assert.match(app,/fun ErrorLogDialog\(/);assert.match(app,/onErrorLog=\{errorLogFocus="";showErrorLog=true\}/);
  assert.match(app,/type == "app\.error" -> NotificationOpenRequest\("error", 0L/);
  assert.match(app,/"error" -> if \(s\.admin\) \{ errorLogFocus = request\.ref; showErrorLog = true \} else Unit/);
});
test('server groups, notifies admins once, purges after 90 days',()=>{
  assert.match(worker,/export async function recordAppErrors/);
  assert.match(worker,/ERROR_RETENTION_MS = 90 \* 24 \* 60 \* 60 \* 1000/);
  assert.match(worker,/type: "app\.error"/);
});
test('R8 is on, without obfuscation, with keep rules for manifest components',()=>{
  assert.match(gradle,/isMinifyEnabled = true/);assert.match(gradle,/isShrinkResources = true/);
  assert.match(rules,/^-dontobfuscate$/m);assert.match(rules,/LineNumberTable/);
  assert.match(rules,/-keep class com\.athir\.androidplus\.InventoryFirebaseMessagingService/);
  assert.match(rules,/-keep class com\.athir\.androidplus\.OfflineOutboxSyncWorker/);
});
test('remaining lists have safe stable keys',()=>{
  assert.match(app,/items\(visible,key=orderKey,contentType=\{"work-order"\}\)/);
  assert.match(app,/items\(visible,key=assetKey,contentType=\{"asset"\}\)/);
});
