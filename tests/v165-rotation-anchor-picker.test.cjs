// 1.0.165: تاريخ وصول الشفت A يُختار من منتقي تاريخ يقبل الأحد فقط، مع «الافتراضي»، ونسخة الويب أُزيلت.
const test=require('node:test');const assert=require('node:assert');const fs=require('fs');const path=require('path');
const root=path.join(__dirname,'..');const mu=fs.readFileSync(path.join(root,'app/src/main/java/com/athir/androidplus/MaintenanceUi.kt'),'utf8');
test('anchor is picked with a DatePickerDialog snapped to Sunday',()=>{assert.match(mu,/android\.app\.DatePickerDialog\(anchorCtx,/);assert.match(mu,/TemporalAdjusters\.previousOrSame\(java\.time\.DayOfWeek\.SUNDAY\)/);assert.match(mu,/datePicker\.firstDayOfWeek=java\.util\.Calendar\.SUNDAY/);assert.doesNotMatch(mu,/OutlinedTextField\(rotationAnchorText/)});
test('default badge when blank or 2026-11-22, reset button otherwise',()=>{assert.match(mu,/val anchorIsDefault=rotationAnchorText\.isBlank\(\)\|\|rotationAnchorText\.trim\(\)==DefaultRotationAnchor/);assert.match(mu,/rotationAnchorText=DefaultRotationAnchor/);assert.ok(fs.readFileSync(path.join(root,'app/src/main/java/com/athir/androidplus/ShiftRotation.kt'),'utf8').includes('DefaultRotationAnchor = "2026-11-22"'))});
test('save still rejects a non-Sunday anchor in one place',()=>{assert.equal((mu.match(/dayOfWeek==java\.time\.DayOfWeek\.SUNDAY/g)||[]).length,1)});
test('web version removed from the project',()=>{assert.ok(!fs.existsSync(path.join(root,'web')))});

const kt=(f)=>fs.readFileSync(path.join(root,'app/src/main/java/com/athir/androidplus',f),'utf8');
const worker=fs.readFileSync(path.join(root,'deployment/inventory-worker-v1.0.115-crew-roles.js'),'utf8');
test('pump positions shown physically: right on the right in Arabic (both grids, one helper)',()=>{
  assert.match(mu,/fun physicalPumpPositions\(positions: List<Pair<String, String>>\): List<Pair<String, String>> =\n    if \(LocalLayoutDirection\.current == LayoutDirection\.Rtl\) positions\.reversed\(\) else positions/);
  for(const fn of ['fun PumpPartsPicker(','fun PumpPartsMonitoringSection(']){const i=mu.indexOf(fn);const body=mu.slice(i,mu.indexOf('\n}\n',i));assert.ok(body.includes('val shownPositions = physicalPumpPositions(positions)'),fn);assert.doesNotMatch(body,/[^n]positions\.forEach/,fn)}});
test('one timestamp parser: numbers are read, never replaced by "now"',()=>{const c=kt('Components.kt');
  assert.match(c,/fun timestampMillisOrNull\(value:String\):Long\? = maintenanceTimestampMillis\(/);
  assert.match(c,/fun formatLocalTimestamp\(value:String\):String\{val millis=timestampMillisOrNull\(value\)\?:return value\.trim\(\)/);
  assert.doesNotMatch(c,/c\.timeInMillis=java\.time\.Instant\.parse\(value\)/);
  assert.match(mu,/fun logDateKey\(raw:JSONObject\):String = maintenanceTimestampMillis\(raw\)/);
  assert.match(mu,/datePicker\.maxDate=System\.currentTimeMillis\(\)/)});
test('worker keeps an edited event time (ms), rejects future, keeps old when unreadable',()=>{
  const i=worker.indexOf('function maintenanceEventMillis');const f=eval('('+worker.slice(i,worker.indexOf('\n}\n',i)+2)+')');
  assert.equal(f(1764946920000),1764946920000);assert.equal(f('1764946920000'),1764946920000);assert.equal(f('2026-12-01T10:00:00Z'),Date.parse('2026-12-01T10:00:00Z'));
  assert.equal(f('nonsense'),null);assert.equal(f(''),null);assert.equal(f('2019-01-01T00:00:00Z'),null);
  assert.doesNotMatch(worker,/if\(beforeEntry\.timestamp!==undefined\) proposed\.timestamp=beforeEntry\.timestamp;\n    proposed\.updatedBy/);
  assert.match(worker,/editedTs>Date\.now\(\)\+10\*60\*1000/);assert.match(worker,/build: "1\.0\.1(?:6[5-9]|[7-9][0-9])-[a-z-]+"/)});
