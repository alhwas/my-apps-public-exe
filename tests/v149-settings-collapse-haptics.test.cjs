const test=require('node:test');const assert=require('node:assert');const fs=require('fs');const path=require('path');
const d=path.join(__dirname,'..','app/src/main/java/com/athir/androidplus');const r=f=>fs.readFileSync(path.join(d,f),'utf8');
test('notification types collapsed into one row with a popup list',()=>{const s=r('SettingsUi.kt');
  assert.match(s,/SettingsItem\(SvgIcons\.Bell, notifAccent, text\("أنواع الإشعارات"/);assert.match(s,/popup == "families" -> SettingsPopup/);
  assert.match(s,/onDismiss = \{ popup = "families" \}/);});
test('1.0.150: one selection tick for the whole app (settings use it too)',()=>{const s=r('SettingsUi.kt');const k=r('SettingsKit.kt');const c=r('Components.kt');const m=r('MainActivity.kt');const mu=r('MaintenanceUi.kt');
  assert.match(c,/HapticFeedbackKind \{ SUCCESS, CANCEL, PREVIEW, TICK \}/);assert.match(c,/internal fun uiTick\(\)/);
  assert.match(m,/appHapticsContext = ctx\.applicationContext; appHapticsEnabled = vibrationEnabled && vibrationSupported; appHapticsIntensity = vibrationIntensity/);
  assert.doesNotMatch(k,/LocalSettingsTick/);assert.doesNotMatch(s,/LocalSettingsTick/);
  for(const f of ['SettingsChoiceRow','SettingsSegmented','SettingsSwitchLine']){const i=k.indexOf('fun '+f+'(');assert.ok(k.slice(i,i+500).includes('::uiTick'),f)}
  assert.match(mu,/Tab\(selected=tab==i,onClick=\{if\(tab!=i\)uiTick\(\);onTabChange\(i\)\}/);
  assert.ok(((mu+r('WorkOrdersUi.kt')).match(/uiTick\(\)/g)||[]).length>=9);
  assert.match(m,/onSelect=\{target -> if\(page!=target\)\{\s*uiTick\(\)/);assert.match(m,/fun updateInventoryDraft\(item: Item, delta: Int\) \{\s*uiTick\(\)/);});
test('version 1.0.150',()=>{assert.match(fs.readFileSync(path.join(__dirname,'..','app/build.gradle.kts'),'utf8'),/versionName = "1\.0\.1(?:5[0-9]|[6-9][0-9])"/)});
