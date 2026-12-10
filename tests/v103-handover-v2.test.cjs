// 1.0.103: مدة الظهور (افتراضي 12 ساعة)، تقرير الأعمال المنجزة بخط زمني، تعديل المُسلِّم، وشاشة إنشاء جديدة.
const test=require('node:test'),assert=require('node:assert/strict'),path=require('node:path'),fs=require('node:fs');
const root=path.resolve(__dirname,'..');
const app=require('./_app_source.cjs')();
const worker=fs.readFileSync(path.join(root,'deployment/inventory-worker-v1.0.114-crew-roles.js'),'utf8');
const gradle=fs.readFileSync(path.join(root,'app/build.gradle.kts'),'utf8');
const create=app.slice(app.indexOf('@Composable private fun HandoverCreateDialog('),app.indexOf('@Composable private fun HandoverAvatar('));
test('version 1.0.103',()=>{assert.match(gradle,/versionCode = (?:10[3-9]|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9])))/);assert.match(gradle,/versionName = "1\.0\.(?:10[3-9]|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9])))"/)});
test('home hides after the chosen duration, default 12h',()=>{
  assert.match(app,/private const val HANDOVER_DEFAULT_HOURS = 12/);
  assert.match(app,/handovers\.filter\{it\.optBoolean\("homeVisible"\) && System\.currentTimeMillis\(\)<handoverExpiresMillis\(it\)\}/);
  assert.match(worker,/if \(nowMs >= handoverExpiresMs\(row\)\) return false;/);
  assert.match(worker,/const HANDOVER_DEFAULT_HOURS = 12;/);
});
test('create screen: done-works timeline + tasks + duration chips, full screen',()=>{
  assert.match(create,/ما أنجزته في شفتي/);assert.match(create,/مهام للشفت التالي/);
  assert.match(create,/listOf\(4,8,12,24\)\.forEach/);assert.match(create,/TimePickerDialog\(ctx/);
  assert.match(create,/DialogProperties\(usePlatformDefaultWidth=false/);assert.match(create,/widthIn\(max=640\.dp\)/);
  assert.match(create,/put\("works",ws\)(?:\.put\("checklists",[^\n]*?\}\))?\.put\("durationHours",hours\)/);
  assert.doesNotMatch(create,/ExposedDropdownMenuBox/);
});
test('report-only handover: receiver just taps «اطّلعت»',()=>{
  assert.match(app,/if\(report\) Button\(onClick=onSeen/);
  assert.match(app,/onSeen=\{ onComplete\(JSONArray\(\),"",JSONArray\(\),""\) \}/);
  assert.match(worker,/\(items\.length \? "handover\.completed" : "handover\.seen"\)/);
});
test('sender edit: app button + server action with locked done points',()=>{
  assert.match(app,/onEdit = \{ handoverDetail = null; openHandoverCreate\(\); handoverEditing = h \}/);
  assert.match(app,/handoverAction\(editing, "edit", payload,/);
  assert.match(worker,/if \(action === "edit"\) \{/);
  assert.match(worker,/"cancel", "delete", "edit"\]\.includes\(action\)/);
});
test('expired status everywhere',()=>{
  assert.match(app,/"expired" -> text\("انتهت المدة","Expired"\)/);
  assert.match(worker,/export async function expireHandovers\(/);
  assert.match(worker,/await expireHandovers\(env\);/);
});
