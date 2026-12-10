// 1.0.171: «ما الجديد» مرة واحدة بعد كل تحديث حسب رقم الإصدار، ولا تظهر عند أول تثبيت؛ محتوى للمستخدم فقط.
const test=require('node:test');const assert=require('node:assert');const fs=require('fs');const path=require('path');
const root=path.join(__dirname,'..');const kt=(f)=>fs.readFileSync(path.join(root,'app/src/main/java/com/athir/androidplus',f),'utf8');
const wn=kt('WhatsNew.kt'),ma=kt('MainActivity.kt');
test('shown once per versionCode, skipped on first install, only when signed in',()=>{
  assert.match(wn,/if \(seen >= code\) return@LaunchedEffect/);assert.match(wn,/info\.firstInstallTime == info\.lastUpdateTime/);assert.match(wn,/p\.edit\(\)\.putLong\("seen", code\)\.apply\(\)\s*show = true/);
  assert.match(ma,/if \(session != null\) WhatsNewAutoShow\(\)/)});
test('same project look: DetailDialogFrame, numbered sections, close button',()=>{assert.match(wn,/DetailDialogFrame\(/);assert.match(wn,/number = no\+\+/);assert.match(wn,/Text\(tr\("إغلاق", "Close"\)/);assert.doesNotMatch(wn,/AlertDialog\(/)});
test('user-facing content only: no admin or technical wording',()=>{const body=wn.slice(wn.indexOf('internal val WhatsNewLatest'),wn.indexOf('internal const val WHATS_NEW_PREFS'));
  assert.doesNotMatch(body,/مشرف|المسؤول فقط|الإدارة|Worker|D1|R8|FCM|admin/i);assert.ok((body.match(/" to "/g)||[]).length<=14,'keep it short')});
