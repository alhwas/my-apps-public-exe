// 1.0.102: صلاحية الكاميرا تُطلب قبل فتح كاميرا النظام في كل المسارات (المخزون، الصيانة، التسليم).
const test=require('node:test'),assert=require('node:assert/strict'),path=require('node:path'),fs=require('node:fs');
const root=path.resolve(__dirname,'..');
const app=require('./_app_source.cjs')();
const gradle=fs.readFileSync(path.join(root,'app/build.gradle.kts'),'utf8');
test('version 1.0.102',()=>{assert.match(gradle,/versionCode = (?:10[2-9]|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9])))/);assert.match(gradle,/versionName = "1\.0\.(?:10[2-9]|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9])))"/)});
test('camera gate checks and requests CAMERA',()=>{
  assert.match(app,/@Composable private fun rememberCameraGate\(/);
  assert.match(app,/checkSelfPermission\(Manifest\.permission\.CAMERA\)==PackageManager\.PERMISSION_GRANTED\) action\(\)\s*else \{ pending=action; launcher\.launch\(Manifest\.permission\.CAMERA\) \}/);
  assert.match(app,/ACTION_APPLICATION_DETAILS_SETTINGS/);
});
test('every TakePicture launch goes through the gate',()=>{
  assert.match(app,/fun takePhoto\(\)\{ if\(!uploadBusy\) cameraGate\{ takePhotoNow\(\) \} \}/);
  assert.match(app,/fun launchMaintenanceCamera\(\) \{ if \(!uploadBusy\) maintenanceCameraGate \{ launchMaintenanceCameraNow\(\) \} \}/);
  assert.match(app,/val openCamera:\(\)->Unit=\{ handoverCameraGate\{/);
  // wrappers are declared after their targets (Kotlin local functions)
  assert.ok(app.indexOf('fun takePhotoNow()')<app.indexOf('fun takePhoto()'));
  assert.ok(app.indexOf('fun launchMaintenanceCameraNow()')<app.indexOf('fun launchMaintenanceCamera()'));
});
test('compile fixes: local functions declared before use; no CompositionLocal read inside graphicsLayer',()=>{
  assert.ok(app.indexOf('fun discardHandoverOp(')<app.indexOf('fun handoverAction('));
  assert.ok(app.indexOf('fun loadTeamUsers()')<app.indexOf('fun openHandoverCreate('));
  assert.doesNotMatch(app,/graphicsLayer\{[^}]*\.current/);
});
