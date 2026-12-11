const test=require('node:test');const assert=require('node:assert');const fs=require('fs');const path=require('path');
const d=path.join(__dirname,'..','app/src/main/java/com/athir/androidplus');const r=f=>fs.readFileSync(path.join(d,f),'utf8');
test('version stays 1.0.176',()=>{const g=fs.readFileSync(path.join(__dirname,'..','app/build.gradle.kts'),'utf8');assert.match(g,/versionCode = 176/);assert.match(g,/versionName = "1\.0\.176"/);});
test('safeRequestScrollFocus guards dialog focus (no FocusRequester crash)',()=>{
  const h=r('HomeUi.kt');
  assert.match(h,/internal suspend fun safeRequestScrollFocus\(requester: FocusRequester\)/);
  const fn=h.slice(h.indexOf('internal suspend fun safeRequestScrollFocus'),h.indexOf('internal fun Modifier.windowsSmoothScroll'));
  assert.match(fn,/try \{ requester.requestFocus\(\)/);
  assert.match(fn,/catch \(_: Exception\)/);
  assert.match(fn,/kotlinx\.coroutines\.delay\(60\)/);
  assert.match(fn,/repeat\(10\)/);
  // every scroll focus request goes through the safe helper; no raw dialog requestFocus left
  const rawVars=['dlgScrollFocus','empScrollFocus','simScrollFocus','partsListFocus','helperListFocus','moveListFocus','errListFocus','homeScrollFocus','settingsScrollFocus','maintenanceScrollFocus','partLifeScrollFocus','workScrollFocus','windowsListFocusRequester','searchFocusRequester'];
  for(const f of ['HomeUi.kt','MaintenanceUi.kt','WorkOrdersUi.kt','InventoryUi.kt','SettingsUi.kt','SettingsKit.kt','AgendaUi.kt','HandoverUi.kt','ShiftRotation.kt','Notifications.kt']){
    const s=r(f);
    for(const v of rawVars){assert.doesNotMatch(s,new RegExp(v+'\\.requestFocus\\(\\)'),f+' raw '+v);}
    const n=(s.match(/safeRequestScrollFocus\(/g)||[]).length;
    assert.ok(n>=1,f+' must use safeRequestScrollFocus, got '+n);
  }
});
test('every remembered scroll FocusRequester has a matching Modifier.focusRequester',()=>{
  const checks={
    'HomeUi.kt':['homeScrollFocus','dlgScrollFocus'],
    'MaintenanceUi.kt':['maintenanceScrollFocus','partLifeScrollFocus','workScrollFocus','dlgScrollFocus','empScrollFocus','simScrollFocus','partsListFocus','helperListFocus'],
    'WorkOrdersUi.kt':['dlgScrollFocus'],
    'InventoryUi.kt':['searchFocusRequester','windowsListFocusRequester','dlgScrollFocus','moveListFocus'],
    'SettingsUi.kt':['dlgScrollFocus','settingsScrollFocus','errListFocus'],
    'AgendaUi.kt':['dlgScrollFocus'],
    'HandoverUi.kt':['dlgScrollFocus'],
    'ShiftRotation.kt':['dlgScrollFocus'],
    'Notifications.kt':['dlgScrollFocus'],
    'SettingsKit.kt':['dlgScrollFocus'],
  };
  for(const [f,vars] of Object.entries(checks)){
    const s=r(f);
    for(const v of vars){assert.ok(s.includes('remember')&&s.includes(v),f+' '+v);assert.ok(s.includes('.focusRequester('+v+')'),f+' missing Modifier.focusRequester('+v+')');}
  }
});
test('maintenance edit dialog stays scrollable + settings back button kept',()=>{
  const m=r('MaintenanceUi.kt');
  const i=m.indexOf('fun MaintenanceDialog(');const dlg=m.slice(i,i+9000);
  assert.match(dlg,/safeRequestScrollFocus\(dlgScrollFocus\)/);
  assert.match(m,/\.focusRequester\(dlgScrollFocus\)\.focusable\(\)\.windowsSmoothScroll\(dlgScrollState,dlgScrollScope\)\.verticalScroll\(dlgScrollState\)/);
  const s=r('SettingsUi.kt');
  assert.ok(s.includes('onBack')&&s.includes('Icons.Default.ArrowBack')&&s.includes('Icons.Default.ArrowForward'));
});
