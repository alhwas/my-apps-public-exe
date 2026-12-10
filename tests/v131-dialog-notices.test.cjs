// 1.0.131: رسائل النجاح/الرفض تظهر داخل الحوار المفتوح نفسه.
const test=require('node:test');const assert=require('node:assert');const fs=require('fs');const path=require('path');
const dir=path.join(__dirname,'..','app/src/main/java/com/athir/androidplus');
const read=f=>fs.readFileSync(path.join(dir,f),'utf8');
test('global toast list and dialog host',()=>{const c=read('Components.kt');assert.match(c,/internal var appToastEvents by mutableStateOf/);assert.match(c,/fun DialogNoticeHost\(/);assert.match(c,/PopupProperties\(focusable = false\)/);assert.match(c,/fun InlineFormNotice\(/)});
test('root toast hidden while a dialog is open',()=>{const m=read('MainActivity.kt');assert.match(m,/if \(appDialogNoticeStack\.isEmpty\(\)\) CompactToast/);assert.doesNotMatch(m,/var toastEvents by remember/)});
test('every Dialog and AlertDialog hosts notices',()=>{for(const f of fs.readdirSync(dir).filter(f=>f.endsWith('.kt'))){const s=read(f);const n=(s.match(/(?<![A-Za-z0-9_.])(?:Alert)?Dialog\(onDismissRequest/g)||[]).length;const h=(s.match(/DialogNoticeHost\(\);/g)||[]).length;assert.ok(h>=n,`${f}: ${h} hosts < ${n} dialogs`)}});
test('announcement save reason shown beside button',()=>{const s=read('SettingsUi.kt');assert.match(s,/InlineFormNotice\(if\(title\.isBlank\(\)/);assert.match(s,/publishHint=ar\("لم يُحفظ/)});
test('version 1.0.131+',()=>{const g=fs.readFileSync(path.join(__dirname,'..','app/build.gradle.kts'),'utf8');assert.match(g,/versionCode = (?:13[1-9]|1[4-9][0-9])/);assert.match(g,/versionName = "1\.0\.(?:13[1-9]|1[4-9][0-9])"/)});
