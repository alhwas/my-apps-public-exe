// 1.0.169: النوافذ تُعاد قياسها بعد تدوير الشاشة — في مكان واحد (DialogNoticeHost) تستدعيه كل النوافذ.
const test=require('node:test');const assert=require('node:assert');const fs=require('fs');const path=require('path');
const root=path.join(__dirname,'..');const dir=path.join(root,'app/src/main/java/com/athir/androidplus');const c=fs.readFileSync(path.join(dir,'Components.kt'),'utf8');
test('dialog host relayouts its window when screen size/orientation changes',()=>{
  assert.match(c,/LaunchedEffect\(screen\.screenWidthDp, screen\.screenHeightDp, screen\.orientation\)/);
  assert.match(c,/\(dialogView\.parent as\? DialogWindowProvider\)\?\.window\?\.let \{ window ->\s*val attrs = window\.attributes\s*window\.setLayout\(attrs\.width, attrs\.height\)/);
  assert.match(c,/dialogView\.rootView\.requestLayout\(\)/)});
test('every full Dialog calls DialogNoticeHost so the fix reaches all of them',()=>{
  for(const f of fs.readdirSync(dir).filter(x=>x.endsWith('.kt'))){const s=fs.readFileSync(path.join(dir,f),'utf8');
    for(const m of s.matchAll(/(?<!Alert)Dialog\(onDismissRequest[^\n]*/g)){const after=s.slice(m.index,m.index+2600);assert.ok(after.includes('DialogNoticeHost('),f+': '+m[0].slice(0,80))}}});
