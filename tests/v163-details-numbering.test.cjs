// 1.0.164: يحل محل اختبار 1.0.163 — ترتيب نافذة التفاصيل وعلامات SVG للفريق.
const test=require('node:test');const assert=require('node:assert');const fs=require('fs');const path=require('path');
const mu=fs.readFileSync(path.join(__dirname,'..','app/src/main/java/com/athir/androidplus/MaintenanceUi.kt'),'utf8');
test('details order: work details -> equipment -> team -> order & rating',()=>{const i=mu.indexOf('fun MaintenanceDetailsDialog(');const d=mu.slice(i,i+12000);
  const a=d.indexOf('"تفاصيل العمل","Work details"),HeadingDetails'),b=d.indexOf('"المعدة","Equipment"'),c=d.indexOf('"فريق العمل ('),e=d.indexOf('"أمر العمل والتقييم"');
  assert.ok(a>0&&a<b&&b<c&&c<e,'order');assert.doesNotMatch(d,/text\("نوع العمل","Work type"\)/);assert.doesNotMatch(d,/text\("عدد المنفذين"/);});
test('team members use SVG markers, no numbers or letters',()=>{const i=mu.indexOf('fun TeamMemberRow(');const b=mu.slice(i,i+1100);
  assert.match(b,/Icon\(SvgIcons\.Person/);assert.doesNotMatch(b,/index\+1/);});
test('no orphan expression-body lines left after removed declarations',()=>{const m=fs.readFileSync(path.join(__dirname,'..','app/src/main/java/com/athir/androidplus/AppModels.kt'),'utf8');
  assert.doesNotMatch(m,/\}\n\n    maintenanceTeam\(raw\)\.groupingBy/);assert.doesNotMatch(m,/fun maintenanceTeamSummary/);});
