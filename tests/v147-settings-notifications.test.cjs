// 1.0.147: إعدادات موحّدة بنوافذ عائمة + إشعارات التطبيق كله من مصدر واحد + الجرس وقت الإشعار فقط.
const test=require('node:test');const assert=require('node:assert');const fs=require('fs');const path=require('path');
const d=path.join(__dirname,'..','app/src/main/java/com/athir/androidplus');const r=f=>fs.readFileSync(path.join(d,f),'utf8');
test('version 1.0.147',()=>{const g=fs.readFileSync(path.join(__dirname,'..','app/build.gradle.kts'),'utf8');assert.match(g,/versionCode = 1(?:4[7-9]|5[0-9]|[6-9][0-9])/);assert.match(g,/versionName = "1\.0\.1(?:4[7-9]|5[0-9]|[6-9][0-9])"/)});
test('all app families with label, hint, SVG icon and colour',()=>{const a=r('AgendaUi.kt');
  assert.match(a,/AllAlertFamilies = listOf\(FamilyMaintenance, FamilyInventory, FamilyHandover, FamilyWork, FamilyLeave, FamilyAppointment, (?:FamilyOccasion, )?FamilyParts, FamilyUpdates(?:, FamilySummary)?\)/);
  for(const f of ['FamilyMaintenance','FamilyInventory','FamilyHandover','FamilyOccasion','FamilyParts','FamilyUpdates']){assert.match(a,new RegExp(f+' -> SvgIcons\\.'));assert.match(a,new RegExp(f+' -> Color\\(0xFF'));}
  assert.match(a,/fun localAlertFamilyHint\(/);});
test('single source of truth for on/off (no second toggle)',()=>{const a=r('AgendaUi.kt');const p=r('PartLifeAlerts.kt');
  assert.match(a,/fun shiftAlertsEnabled\(ctx: Context\) = AlertDisplayStore\.enabled\(ctx, FamilyWork\)/);assert.doesNotMatch(a,/getBoolean\("shift_alerts"/);
  assert.match(p,/fun enabled\(ctx: Context\) = AlertDisplayStore\.enabled\(ctx, FamilyParts\)/);assert.doesNotMatch(p,/getBoolean\("enabled", true\)/);
  assert.match(a,/out\.filter \{ AlertDisplayStore\.enabled\(ctx, it\.family\) \}/);
  assert.match(a,/if \(family in LocalScheduledFamilies\) RotationReminders\.scheduleAll\(ctx\)/);});
test('server pushes routed through the same settings and bell',()=>{const n=r('Notifications.kt');
  assert.match(n,/internal fun routePush\(context: Context, family: String/);
  for(const f of ['FamilyMaintenance','FamilyHandover','FamilyInventory','FamilyUpdates'])assert.match(n,new RegExp('routePush\\((?:applicationContext|context),\\s*'+f));
  assert.match(n,/PUSH_BANNER = "androidplus_push_v3"/);assert.match(n,/PUSH_SOUND = "androidplus_push_v3_sound"/);
  assert.match(n,/handoverRefreshTick\.intValue \+ 1 \}\s*\n\s*val ch=routePush/);});
test('bell appears only when there is an unread alert; parts card only at alert time',()=>{const h=r('HomeUi.kt');const m=r('MainActivity.kt');
  assert.match(h,/AnimatedVisibility\(visible = alertsUnread > 0/);assert.doesNotMatch(h,/var alertsDetail/);
  assert.match(m,/LocalAlertStore\.hasUnread\(ctx, FamilyParts\)/);});
test('settings: uniform SVG rows and floating popups',()=>{const s=r('SettingsUi.kt');const k=r('SettingsKit.kt');
  const screen=s.slice(s.indexOf('fun SettingsScreen('),s.indexOf('fun InventoryUpdateCard('));
  assert.doesNotMatch(screen,/Icons\.Default\.(?!ArrowBack|ArrowForward)/);assert.ok(screen.includes('Icons.Default.ArrowBack')&&screen.includes('Icons.Default.ArrowForward'));assert.ok((screen.match(/SettingsItem\(SvgIcons\./g)||[]).length>=14);
  assert.match(screen,/visibleAlertFamilies\(\)\.forEachIndexed \{ i, fam ->/);assert.match(k,/fun NotificationFamilyPopup\(/);assert.match(k,/fun sendTestAlert\(/);
  assert.match(k,/DialogProperties\(usePlatformDefaultWidth = false\)/);assert.match(k,/DialogNoticeHost\(\);/);});
