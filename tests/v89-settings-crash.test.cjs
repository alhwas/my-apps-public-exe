const test=require('node:test'),assert=require('node:assert/strict'),fs=require('node:fs'),path=require('node:path');
const root=path.resolve(__dirname,'..');
const a=require('./_app_source.cjs')();
const gradle=fs.readFileSync(path.join(root,'app/build.gradle.kts'),'utf8');
test('transient update status is initialized without restoring a saved-state delegate',()=>{
 assert.match(a,/var updateStatus by remember \{ mutableStateOf\("idle"\) \}/);
 assert.doesNotMatch(a,/var updateStatus by rememberSaveable/);
});
test('completed download opens the installer once, then waits for the button',()=>{
 const poll=a.slice(a.indexOf('fun followInventoryUpdateDownload()'),a.indexOf('fun discardInventoryUpdateDownload()'));
 assert.match(poll,/updateStatus = "downloaded"/);
 assert.doesNotMatch(poll,/installDownloadedInventoryUpdate\(\)/,'التثبيت التلقائي من مكان واحد فقط');
 assert.match(a,/LaunchedEffect\(updateStatus, appResumeTick\.intValue\) \{ if \(shouldAutoInstallUpdate\(ctx, uiPrefs, updateStatus\)\) installDownloadedInventoryUpdate\(\) \}/);
 assert.match(a,/appResumeTick\.intValue\+\+/);
});
test('debug test build has a higher version for reinstalling over the previous test APK',()=>{
 assert.match(gradle,/versionCode = (?:9[3456789]|(?:10[0-9]|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9]))))/);
 assert.match(gradle,/versionName = "1\.0\.(?:9[3456789]|(?:10[0-9]|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9]))))"/);
});
