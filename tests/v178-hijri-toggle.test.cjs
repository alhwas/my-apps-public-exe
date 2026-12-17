// 1.0.178: التبديل ميلادي ↔ هجري يبقى على نفس الفترة، وإحصائيات الشهر للفترة المعروضة.
const test=require('node:test');const assert=require('node:assert');const fs=require('fs');const path=require('path');
const root=path.join(__dirname,'..'),d=path.join(root,'app/src/main/java/com/athir/androidplus');const r=f=>fs.readFileSync(path.join(d,f),'utf8');
test('version 1.0.178',()=>{const g=fs.readFileSync(path.join(root,'app/build.gradle.kts'),'utf8');assert.match(g,/versionCode = 178/);assert.match(g,/versionName = "1\.0\.178"/)});
test('toggle keeps the same period (today, else mid-month)',()=>{const u=r('ScheduleUi.kt');
  assert.match(u,/val ref = if \(!today\.isBefore\(first\) && !today\.isAfter\(last\)\) today else first\.plusDays\(14\)/);
  assert.doesNotMatch(u,/fromGregorian\(gMonth\.atDay\(1\)\)/)});
test('stats follow the shown month (Gregorian or Hijri)',()=>{const u=r('ScheduleUi.kt'),c=r('ScheduleCore.kt');
  assert.match(c,/fun schedRangeStats\(first: LocalDate, last: LocalDate/);assert.match(u,/schedRangeStats\(first, last, code, anchor\)/);assert.match(u,/scheduleStatsText\(big, first, last, code, anchor\)/)});
