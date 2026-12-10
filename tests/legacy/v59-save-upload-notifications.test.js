const fs = require('node:fs');
const assert = require('node:assert/strict');
const source = require('./_app_source.cjs')();
const gradle = fs.readFileSync('app/build.gradle.kts', 'utf8');
assert.match(gradle, /versionCode = (?:69|70|71|72|73|74|75|76|77|78|79|80|81|82|83|84|85|86)/);
assert.match(gradle, /versionName = "1\.0\.(?:69|70|71|72|73|74|75|76|77|78|79|80|81|82|83|84|85|86)"/);
for (const fragment of [
  'soundEnabled by remember { mutableStateOf(uiPrefs.getBoolean("soundEnabled", true)) }',
  'uiPrefs.edit().putBoolean("soundEnabled", next).commit()',
  'CompactToast(event=toastEvents.firstOrNull(), accent=sectionAccent(page)',
  'fun claimConfirmedUploadNotices',
  'row.put("uploadNotified", true)',
  'status == "synced"',
  '!it.optBoolean("uploadNotified", false)',
  'if (!allowInAppOnly && (isAndroidPlusForeground() || !systemPermissionGranted)) return 0',
  'notifyConfirmedUploads(applicationContext, prefs, actor)',
  'notifyConfirmedUploads(ctx, cachePrefs, actor, allowInAppOnly = true)',
  'announce("upload", "تم الحفظ والرفع", "Saved and uploaded")',
  'announce("save", "حُفظ على الجهاز", "Saved on this device")',
  'if(display) "تم النشر" else "تم حفظ الإعلان"',
  'delay(20_000L)',
  'POST_NOTIFICATIONS',
  'setSound(null, null)',
  '"save" -> R.raw.grain_vivo',
  '"upload" -> R.raw.rise',
  'تم التفعيل',
]) assert.ok(source.includes(fragment), `missing contract: ${fragment}`);
assert.match(source, /"maintenance" -> MaintenanceDialog[\s\S]*?"maintenance_create"[\s\S]*?scope\.launch \{ syncOutboxAndConfirm\(\) \}/);
assert.match(source, /"editMaintenance"[\s\S]*?"maintenance_edit"[\s\S]*?scope\.launch \{ syncOutboxAndConfirm\(\) \}/);
console.log('PASS v1.0.62 short save/upload notices, opt-in sound, permission-aware deduped worker notifications, autosave, maintenance sync, and version contract');
