const test=require('node:test');const assert=require('node:assert');const fs=require('fs');const path=require('path');
const mu=fs.readFileSync(path.join(__dirname,'..','app/src/main/java/com/athir/androidplus/MaintenanceUi.kt'),'utf8');
test('record card: two-panel design, tap opens full details popup (no inline expand)',()=>{
  const i=mu.indexOf('fun MaintenanceRecordCard(');const card=mu.slice(i,mu.indexOf('fun CurvedStatusPanel(',i));
  assert.match(card,/Modifier\.fillMaxWidth\(\)\.clickable\{ uiTick\(\); onOpen\(\) \}/);assert.doesNotMatch(card,/AnimatedVisibility\(expanded/);assert.doesNotMatch(card,/var expanded/);
  assert.match(card,/CurvedStatusPanel\(statusColor,rtl,Modifier\.width\(92\.dp\)\.fillMaxHeight\(\)\)/);assert.match(card,/fontSize=16\.sp/);assert.match(card,/SvgIcons\.Calendar/);
  assert.match(mu,/fun CurvedStatusPanel\(/);});
test('details popup carries location, creator, order number + copy',()=>{const i=mu.indexOf('fun MaintenanceDetailsDialog(');const d=mu.slice(i,i+12000);assert.match(d,/DetailInlineLine\(SvgIcons\.Home,it,HeadingLocation\)/);assert.match(d,/text\("أنشأه: ","Created by: "\)\+creator/);assert.match(d,/newPlainText\("رقم أمر العمل",displayOrderNo\)/);});
test('version 1.0.159',()=>{assert.match(fs.readFileSync(path.join(__dirname,'..','app/build.gradle.kts'),'utf8'),/versionName = "1\.0\.1(?:59|[6-9][0-9])"/)});
test('1.0.162: curved 3D panel with diamond decoration on the coloured panel, drawn by the shared grid',()=>{
  const th=fs.readFileSync(path.join(__dirname,'..','app/src/main/java/com/athir/androidplus/Theme.kt'),'utf8');
  assert.match(th,/fun androidx\.compose\.ui\.graphics\.drawscope\.DrawScope\.drawDiamondGrid\(/);assert.equal((th.match(/drawDiamondGrid\(/g)||[]).length,3);
  assert.match(mu,/clipPath\(front\) \{\s*drawDiamondGrid\(/);assert.match(mu,/drawPath\(curve\(rimPx\),color\.copy\(alpha=\.32f\)\)/);});
