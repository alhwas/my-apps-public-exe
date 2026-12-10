// 1.0.174: ملخص الأسبوع للإدارة والمراقبين + إصلاح حلقة الطلبات.
const test=require('node:test'),assert=require('node:assert/strict'),fs=require('node:fs'),path=require('node:path');
const root=path.join(__dirname,'..'),d=path.join(root,'app/src/main/java/com/athir/androidplus');const kt=f=>fs.readFileSync(path.join(d,f),'utf8');
const w=fs.readFileSync(path.join(root,'deployment/inventory-worker-v1.0.115-crew-roles.js'),'utf8');
test('version >= 1.0.174',()=>{const g=fs.readFileSync(path.join(root,'app/build.gradle.kts'),'utf8');assert.match(g,/versionCode = 17[4-9]/);assert.match(g,/versionName = "1\.0\.17[4-9]"/)});
test('ready points removed from the handover (moving to a checklist section)',()=>{
  const all=fs.readdirSync(d).filter(f=>f.endsWith('.kt')).map(kt).join('\n');
  assert.doesNotMatch(all,/HandoverPoint\b|\"handoverChecklist\"/);
  assert.doesNotMatch(w,/out\.check = check/);
});
test('weekly summary: worker sends once on Sunday to admins and viewers only',()=>{
  assert.match(w,/export async function sendWeeklySummary\(env, now = Date\.now\(\)\)/);
  assert.match(w,/local\.getUTCDay\(\) !== 0 \|\| local\.getUTCHours\(\) < 7/);
  assert.match(w,/WHERE isAdmin=1 OR COALESCE\(account_role,'member'\)='viewer'/);
  assert.match(w,/try \{ await sendWeeklySummary\(env\); \}/);
  assert.match(w,/type: "summary\.weekly"/);
});
test('weekly summary: app family, opens the in-app summary from push, bell and reports',()=>{
  const a=kt('AgendaUi.kt'),n=kt('Notifications.kt'),m=kt('MainActivity.kt');
  assert.match(a,/FamilySummary -> SvgIcons\.Chart/);assert.match(a,/FamilySummary -> Color\(0xFF/);
  assert.match(a,/!\(f == FamilySummary && !Access\.rules\.viewer && !Access\.rules\.admin\)/);
  assert.match(n,/type\.startsWith\("summary\."\) -> NotificationOpenRequest\("summary", 0L, ""\)/);
  assert.match(m,/"summary" -> if \(s\.admin \|\| s\.viewer\) \{ showWeeklySummary = true \}/);
  assert.match(m,/FamilySummary -> \{ showWeeklySummary = true \}/);
  assert.match(kt('Reports.kt'),/NotificationOpenRequest\("summary",0L,""\)/);
  const s=kt('WeeklySummary.kt');assert.match(s,/computePartLifeDue\(config, logs\)/);assert.match(s,/DetailDialogFrame\(/);
});
test('1.0.174: /auth/me refresh is not keyed on every server reply (request loop)',()=>{
  const m=kt('MainActivity.kt');
  assert.match(m,/LaunchedEffect\(session\?\.username, appResumeTick\.intValue\) \{\s*val active = session \?: return@LaunchedEffect\s*val nowMs = SystemClock\.elapsedRealtime\(\); if \(nowMs - lastAuthMeAt < 60_000L\) return@LaunchedEffect else lastAuthMeAt = nowMs[^\n]*\s*try \{\s*val u = Api\.request\("\/auth\/me"/);
  // أي تأثير يرسل طلبًا للخادم لا يُربط بعدّاد الردود نفسه
  const re=/LaunchedEffect\([^)]*serverReachableTick\.intValue\)\s*\{([\s\S]*?)\n    \}/g;let x;
  while((x=re.exec(m))){ const body=x[1]; if(/Api\.request\("\/auth\/me"/.test(body)) assert.fail('auth/me keyed on serverReachableTick'); }
});
test('1.0.176: no request loops — token upgrade stops on empty reply; /auth/me at most once a minute; offline retry backs off',()=>{
  const m=kt('MainActivity.kt');
  assert.match(m,/\} else if \(t\.isBlank\(\)\) tokenUpgradeRefused = true/);
  assert.match(m,/if \(nowMs - lastAuthMeAt < 60_000L\) return@LaunchedEffect/);
  assert.match(m,/offlineRetryGap = \(offlineRetryGap \* 2\)\.coerceAtMost\(300_000L\)/);
  assert.match(m,/if \(!offlineNotice\) offlineRetryGap = 20_000L else if \(hasValidatedInternet\(ctx\) && now - lastOfflineRetryAt >= offlineRetryGap\)/);
});
