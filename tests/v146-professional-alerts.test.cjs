// 1.0.146: إشعارات احترافية مميزة للمواعيد/العمل/الإجازة + نافذة حدث احترافية عند اللمس + صوت notif_shine — محليًا بلا Worker.
const test=require('node:test');const assert=require('node:assert');const fs=require('fs');const path=require('path');
const root=path.join(__dirname,'..');const d=path.join(root,'app/src/main/java/com/athir/androidplus');
const r=f=>fs.readFileSync(path.join(d,f),'utf8');const a=r('AgendaUi.kt');const m=r('MainActivity.kt');
test('version 1.0.146',()=>{const g=fs.readFileSync(path.join(root,'app/build.gradle.kts'),'utf8');assert.match(g,/versionCode = 1(?:4[6-9]|5[0-9]|[6-9][0-9])/);assert.match(g,/versionName = "1\.0\.1(?:4[6-9]|5[0-9]|[6-9][0-9])"/)});
test('per-family channels with shine sound',()=>{
  for(const c of ['reminders_appointment_v2','reminders_work_v2','reminders_leave_v2']) assert.ok(a.includes(c),c);
  assert.match(a,/fun ensureChannels\(ctx: Context\)/);assert.match(a,/R\.raw\.notif_shine/);assert.match(a,/setSound\(sound, attrs\)/);
  assert.match(a,/fun channelFor\(family: String\)/);assert.match(a,/fun iconFor\(family: String\)/);assert.match(a,/fun colorFor\(family: String\)/);
  assert.match(a,/fun colorFor\(family: String\): Int = with\(localAlertColor\(family\)\)/);assert.match(a,/FamilyAppointment -> Color\(0xFF4F46E5\)/);assert.match(a,/FamilyLeave -> Color\(0xFF0E9F6E\)/);assert.match(a,/else -> Color\(0xFFD97706\)/);
});
test('distinct vector icons per family exist',()=>{
  for(const f of ['ic_notif_appointment.xml','ic_notif_work.xml','ic_notif_leave.xml']){const p=path.join(root,'app/src/main/res/drawable',f);assert.ok(fs.existsSync(p),f);assert.match(fs.readFileSync(p,'utf8'),/<vector/)}
  assert.match(a,/R\.drawable\.ic_notif_appointment/);assert.match(a,/R\.drawable\.ic_notif_work/);assert.match(a,/R\.drawable\.ic_notif_leave/);
  const raw=path.join(root,'app/src/main/res/raw/notif_shine.mp3');assert.ok(fs.existsSync(raw),'notif_shine.mp3 missing');assert.ok(fs.statSync(raw).size>1000,'sound too small');
});
test('families planned: appointment, work/shift, leave, part-life as work',()=>{
  assert.match(a,/FamilyAppointment, a\.id, a\.location/);assert.match(a,/FamilyWork, "shift:/);assert.match(a,/FamilyLeave, "leave:/);
  assert.match(a,/FamilyParts, "part:\$\{d\.key\}"/);assert.match(a,/internal const val FamilyAppointment = "appointment"/);assert.match(a,/internal const val FamilyWork = "work"/);assert.match(a,/internal const val FamilyLeave = "leave"/);
});
test('notification identity: BigText, color, icon, details action',()=>{
  assert.match(a,/BigTextStyle\(\)/);assert.match(a,/setBigContentTitle\(title\)/);assert.match(a,/addAction\(android\.R\.drawable\.ic_menu_view, tr\("عرض التفاصيل", "View details"\), pi\)/);
  assert.match(a,/setSmallIcon\(iconFor\(family\)\)/);assert.match(a,/setColor\(colorFor\(family\)\)/);
});
test('tap deep link carries family extras from cold start',()=>{
  for(const k of ['putExtra("type", "local.alert")','putExtra("alertFamily", family)','putExtra("alertEventId", eventId)','putExtra("alertTitle", title)','putExtra("alertBody", body)','putExtra("alertLocation", location)','putExtra("alertEventAt", eventAtMillis)']) assert.ok(a.includes(k),k);
  assert.match(m,/intent\?\.getStringExtra\("type"\) == "local\.alert" -> requestLocalAlert\(intent\)/);
  assert.match(m,/if \(savedInstanceState == null\) handleNotificationIntent\(intent\)/);assert.match(m,/override fun onNewIntent\(intent: Intent\)/);
  assert.match(a,/internal fun localAlertFromIntent\(intent: Intent\?\)/);assert.match(a,/internal fun requestLocalAlert\(intent: Intent\?\)/);
});
test('receiver forwards family extras to post',()=>{
  assert.match(a,/intent\.getStringExtra\("family"\)/);assert.match(a,/intent\.getStringExtra\("eventId"\)/);assert.match(a,/intent\.getStringExtra\("location"\)/);assert.match(a,/intent\.getLongExtra\("eventAt", 0L\)/);
  assert.match(a,/\.putExtra\("family", family\)/);assert.match(a,/\.putExtra\("eventId", eventId\)/);
});
test('professional event dialog with location and full-details actions',()=>{
  assert.match(a,/fun ProfessionalEventDialog\(/);assert.match(a,/fun localAlertMapsUrl\(location: String\)/);assert.match(a,/google\.com\/maps\/search\/\?api=1&query=/);
  assert.match(a,/rotationCountdown\(now, ev/);assert.match(a,/NotificationDetailLine\(/);
  assert.match(a,/فتح الموقع/);assert.match(a,/عرض التفاصيل الكاملة/);assert.match(a,/إغلاق/);
  assert.match(m,/ProfessionalEventDialog\(alert, english, text/);
  assert.match(m,/FamilyParts -> \{ loadPage\("maintenance"\); selectMaintenanceTab\(5\) \}/);assert.match(m,/else -> loadPage\("home"\)/);
});
test('appointment location field stored and edited',()=>{
  assert.match(a,/val location: String = ""/);assert.match(a,/put\("location", location\)/);assert.match(a,/o\.optString\("location"\)/);assert.match(a,/الموقع \(اختياري\)/);
});
test('1.0.145 single maintenance-tab reset intact',()=>{
  assert.match(m,/LaunchedEffect\(page\) \{\s*if \(page == "home" \|\| page\.startsWith\("inventory"\)\) \{\s*if \(maintenanceTab != 0\) maintenanceTab = 0/);
  assert.doesNotMatch(m,/if\(target=="maintenance"\)\{ maintenanceTab=0/);
  assert.doesNotMatch(m,/currentModule != "maintenance"\) \{\s*resetMaintenanceListOnEntry = true\s*\/\/[^\n]*\n[^\n]*\n\s*maintenanceTab = 0/);
});
test('save/upload sounds unchanged and worker untouched',()=>{
  const c=r('Components.kt');assert.match(c,/R\.raw\.grain_vivo/);assert.match(c,/R\.raw\.rise/);
  const w=fs.readFileSync(path.join(root,'deployment/inventory-worker-v1.0.115-crew-roles.js'),'utf8');assert.match(w,/schema-6\.(?:1-shift-codes|2-viewer-accounts|3-checklists)/);
});

const home=r('HomeUi.kt');const settings=r('SettingsUi.kt');
test('unread badge count derivation and zero hides badge',()=>{
  assert.match(a,/fun localAlertUnreadCount\(alerts: List<StoredAlert>\): Int = alerts\.count \{ !it\.read \}/);
  assert.match(a,/if \(count <= 0\) null else if \(count > 99\) "99\+" else count\.toString\(\)/);
  assert.match(home,/fun AlertsBellButton\(unreadCount: Int/);assert.match(home,/if \(badge != null\)/);assert.match(home,/AlertsBellButton\(alertsUnread/);
  assert.match(home,/val alertsUnread = remember\(alertsTick\) \{ LocalAlertStore\.unreadCount\(alertsCtx\) \}/);
});
test('mark-read clears badge: item read and opening list marks all read',()=>{
  assert.match(a,/fun markRead\(ctx: Context, id: String\)/);assert.match(a,/fun markAllRead\(ctx: Context\)/);
  assert.match(home,/LocalAlertStore\.markRead\(alertsCtx, item\.id\)/);assert.match(home,/onOpened = \{ LocalAlertStore\.markAllRead\(alertsCtx\) \}/);
  assert.match(a,/LaunchedEffect\(Unit\) \{ onOpened\(\) \}/);
});
test('alerts popup is grouped by type and dismissible without losing navigation',()=>{
  assert.match(a,/fun AlertsListDialog\(/);assert.match(a,/visibleAlertFamilies\(\)\.forEach \{ fam ->/);assert.match(a,/alerts\.filter \{ it\.family == fam \}/);
  assert.match(a,/onDismissRequest = onDismiss/);assert.match(home,/AlertsListDialog\(LocalAlertStore\.load\(alertsCtx\)/);
  assert.match(home,/onOpenAlert\(item\.toPayload\(\)\)/);assert.match(m,/onOpenAlert=\{ localAlert=it \}/);
});
test('per-type display settings: on/off + 3 modes persisted and applied',()=>{
  const kit=r('SettingsKit.kt');assert.match(settings,/NotificationFamilyPopup\(popup\.removePrefix\("fam:"\)/);assert.match(kit,/AlertDisplayStore\.setEnabled\(ctx, family, it\)/);assert.match(kit,/AlertDisplayStore\.setMode\(ctx, family, it\)/);
  assert.match(a,/internal const val AlertModeBannerSound = "banner"/);assert.match(a,/internal const val AlertModeSoundOnly = "sound"/);assert.match(a,/internal const val AlertModeInApp = "inapp"/);
  assert.match(a,/object AlertDisplayStore/);assert.match(a,/getBoolean\("enabled_\$family", true\)/);assert.match(a,/getString\("mode_\$family", AlertModeBannerSound\)/);
  assert.match(kit,/fun alertModeShort\(/);assert.match(kit,/شريط وصوت/);assert.match(kit,/صوت فقط/);assert.match(kit,/داخل التطبيق/); // 1.0.158: التسميات في SettingsKit (أُزيلت الدالة المكررة غير المستخدمة)
});
test('display modes map to notification presentation; off = no alert at all',()=>{
  assert.match(a,/fun channelForMode\(family: String, mode: String\)/);assert.match(a,/channelFor\(family\) \+ "_sound"/);assert.match(a,/NotificationManager\.IMPORTANCE_DEFAULT/);
  assert.match(a,/if \(!AlertDisplayStore\.enabled\(ctx, family\)\) return/);assert.match(a,/if \(displayMode == AlertModeInApp\) return/);assert.match(a,/val channel = channelForMode\(family, displayMode\)/);
  assert.match(a,/LocalAlertStore\.record\(ctx, LocalAlertPayload\(family, eventId, title, body, location, eventAtMillis\)\)/);
});

test('1.0.146 calendar/appointment colors reuse the Maintenance record system (no new palette)',()=>{
  const sr=r('ShiftRotation.kt');
  assert.match(a,/internal fun agendaKindColor\(k: String\) = when \(k\) \{ "work" -> HeadingDetails; "course" -> HeadingEquipment; else -> SectionReports \}/);
  assert.doesNotMatch(a,/agendaKindColor\(k: String\) = when \(k\) \{ "work" -> Color\(0xFF/);
  assert.doesNotMatch(a,/agendaKindColor\(k: String\) = when \(k\) \{[^}]*Color\(0xFF/);
  assert.doesNotMatch(a,/text\("صيانة", "Work log"\) to Color\(0xFF/);
  assert.doesNotMatch(a,/Icon\(SvgIcons\.Wrench, null, tint = Color\(0xFF/);
  assert.doesNotMatch(sr,/Color\(0xFF0E9F6E\)/);assert.match(sr,/else HeadingStatus\)\)/);
  assert.match(a,/text\("صيانة", "Work log"\) to HeadingStatus/);
  assert.match(a,/agendaKindColor\(a\.kind\)\)\.border\(0\.5\.dp/);
});
test('1.0.146 calendar: selected-day highlight + per-type dots + full legend',()=>{
  assert.match(a,/var selectedDay by remember \{ mutableStateOf<LocalDate\?>\(null\) \}/);
  assert.match(a,/date == selectedDay\) \{ selectedDay = date; dayOpen = date \}/);
  assert.match(a,/text\("موعد عمل", "Work appt"\) to agendaKindColor\("work"\)/);
  assert.match(a,/text\("دورة", "Course"\) to agendaKindColor\("course"\)/);
  assert.match(a,/text\("ملاحظة", "Note"\) to agendaKindColor\("note"\)/);
  assert.match(a,/FlowRow\(Modifier\.fillMaxWidth\(\)\.padding\(top = 8\.dp\)/);
  const sr=r('ShiftRotation.kt');
  assert.match(sr,/isSelected: Boolean = false/);assert.match(sr,/if \(isToday \|\| isSelected\)/);
  assert.match(sr,/date == selectedDay\) \{ selectedDay = date; dayOpen = date \}/);
});
test('1.0.146 entry form uses Maintenance form sections + 14dp inputs (Maintenance dialog chrome)',()=>{
  assert.match(a,/shape = RoundedCornerShape\(22\.dp\), containerColor = dialogSurface\(\), tonalElevation = 6\.dp/);
  const sec=(a.match(/MaintenanceFormSection\(/g)||[]).length;assert.ok(sec>=5,'sections: '+sec);
  assert.match(a,/MaintenanceFormSection\(text\("نوع الموعد",[\s\S]*?kindAccent,agendaKindIcon\(kind\)\)/);
  assert.match(a,/MaintenanceFormSection\(text\("العنوان والملاحظات",[\s\S]*?HeadingDetails,Icons\.Default\.Description\)/);
  assert.match(a,/MaintenanceFormSection\(text\("التاريخ والوقت",[\s\S]*?HeadingDate,Icons\.Default\.CalendarMonth\)/);
  assert.match(a,/MaintenanceFormSection\(text\("الموقع",[\s\S]*?HeadingLocation,Icons\.Default\.Place\)/);
  assert.match(a,/MaintenanceFormSection\(text\("التذكير",[\s\S]*?HeadingStatus,Icons\.Default\.NotificationsActive\)/);
  assert.match(a,/Modifier\.fillMaxWidth\(\)\.heightIn\(max=570\.dp\)\.focusRequester\(dlgScrollFocus\)\.focusable\(\)\.windowsSmoothScroll\(dlgScrollState, dlgScrollScope\)\.verticalScroll\(dlgScrollState\)/);
  const ed=a.slice(a.indexOf('fun AgendaEditorDialog('),a.indexOf('fun AgendaDaySection('));
  assert.doesNotMatch(ed,/RoundedCornerShape\(12\.dp\)/);
  assert.match(ed,/shape = RoundedCornerShape\(14\.dp\)/);
  assert.match(a,/OutlinedTextField\(q, \{ q = it \}[\s\S]*?RoundedCornerShape\(14\.dp\)/);
  assert.match(a,/Icon\(SvgIcons\.Wrench, null, tint = HeadingStatus/);
});
test('1.0.146 appointment lists use the Maintenance numbered rows (FlatNumberedRow)',()=>{
  const day=a.slice(a.indexOf('fun AgendaDaySection('),a.indexOf('fun RotationCalendarScreen('));
  assert.match(day,/FlatNumberedRow\(agendaKindLabel\(a\.kind\)/);
  assert.match(day,/agendaKindColor\(a\.kind\)/);assert.match(day,/i \+ 1/);
  const row=a.slice(a.indexOf('fun AgendaListRow('),a.indexOf('fun AgendaSearchDialog('));
  assert.match(row,/FlatNumberedRow\(agendaKindLabel\(a\.kind\)/);
  assert.match(row,/number, c, agendaKindIcon\(a\.kind\)\)/);
  assert.match(a,/AgendaListRow\(a, i \+ 1, dark, ink, sub\)/);
});
