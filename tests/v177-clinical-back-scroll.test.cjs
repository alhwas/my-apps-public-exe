// 1.0.176 clinical: every section has visible back + keyboard-focusable smooth scrolling.
const test=require('node:test');const assert=require('node:assert');const fs=require('fs');const path=require('path');
const d=path.join(__dirname,'..','app/src/main/java/com/athir/androidplus');const r=f=>fs.readFileSync(path.join(d,f),'utf8');
test('version stays 1.0.176 (clinical audit)',()=>{const g=fs.readFileSync(path.join(__dirname,'..','app/build.gradle.kts'),'utf8');assert.match(g,/versionCode = 176/);assert.match(g,/versionName = "1\.0\.176"/);});
test('main lists use smooth animateScrollBy scrolling (no jumpy scrollBy)',()=>{
  for(const [f,pat] of [['HomeUi.kt','windowsSmoothScroll(homeScrollState, homeScrollScope)'],['InventoryUi.kt','windowsSmoothListScroll(listState, windowsScrollScope)'],['MaintenanceUi.kt','windowsSmoothListScroll(listState, listScope)'],['MaintenanceUi.kt','windowsSmoothListScroll(partLifeScrollState, listScope)'],['MaintenanceUi.kt','windowsSmoothListScroll(workScrollState, workScrollScope)']]){
    const s=r(f);assert.ok(s.includes(pat),f+' missing '+pat);assert.doesNotMatch(s,/windowsKeyScroll \{ delta/);}
});
test('every sub-screen has a visible RTL-aware back button wired to handleBack',()=>{
  const m=r('MainActivity.kt');
  for(const call of ['InventoryMoreScreen(english,text,onBack={handleBack()}','HandoverTrashScreen(handoverTrash,handoverTrashLoading,english,text,onBack={handleBack()}','onHandoverTrash={navigateTo("handover_trash")},onBack={handleBack()}','onRevokeSessions={u-> revokeSessionsTarget=u.optString("userName") },onBack={handleBack()}']){
    assert.ok(m.includes(call),'MainActivity missing wiring: '+call);}
  const inv=r('InventoryUi.kt');
  assert.match(inv,/fun InventoryMoreScreen\([\s\S]*?onBack:\(\)->Unit/);assert.match(inv,/fun InventoryInsightsScreen/);
  assert.ok(inv.includes('if(english)Icons.Default.ArrowBack else Icons.Default.ArrowForward'),'insights/more back must be RTL-aware');
  const h=r('HandoverUi.kt');assert.match(h,/fun HandoverTrashScreen\([\s\S]*?onBack/);
  const c=r('ControlCenterUi.kt');assert.match(c,/onBack:\s*\(\)\s*->\s*Unit/);assert.ok(c.includes('SvgIcons.ChevronRight')&&c.includes('SvgIcons.ChevronLeft'));assert.ok(!/Icons\.Default\./.test(c),'control center SVG icons only');
  const s=r('SettingsUi.kt');assert.match(s,/fun AccountsScreen\([\s\S]*?onBack/);
});
test('every scroll container in main sections is focusable + smooth (clinical sweep)',()=>{
  const checks=[
    ['InventoryUi.kt','insightsScrollFocus','insightsListState'],['InventoryUi.kt','moreScrollFocus','moreScrollState'],
    ['MaintenanceUi.kt','assetsScrollFocus','assetsListState'],['MaintenanceUi.kt','perfScrollFocus','perfListState'],['MaintenanceUi.kt','cfgScrollFocus','cfgScrollState'],
    ['ChecklistUi.kt','listScrollFocus','listState'],['ChecklistUi.kt','runScrollFocus','runScrollState'],
    ['ChecklistTemplates.kt','tplScrollFocus','tplScrollState'],['ControlCenterUi.kt','ccScrollFocus','ccScrollState'],
    ['HandoverUi.kt','trashScrollFocus','trashListState'],['HandoverUi.kt','closeScrollFocus','closeScrollState'],['HandoverUi.kt','hovScrollFocus','hovListState'],
    ['ProjectSheets.kt','sheetScrollFocus','sheetScrollState'],['Reports.kt','repScrollFocus','repListState'],['Reports.kt','imgScrollFocus','imgScrollState'],
    ['SettingsUi.kt','accScrollFocus','accListState'],['SettingsUi.kt','annScrollFocus','annScrollState'],['SettingsUi.kt','stoScrollFocus','stoScrollState'],
  ];
  for(const [f,v,sv] of checks){
    const s=r(f);
    assert.ok(s.includes('remember { FocusRequester() }')||s.includes('remember{FocusRequester()}'),f+' '+v+' not remembered');
    assert.ok(s.includes('.focusRequester('+v+')'),f+' missing Modifier.focusRequester('+v+')');
    assert.ok(s.includes('safeRequestScrollFocus('+v+')')||(f==='SettingsUi.kt'&&v==='annScrollFocus'),f+' '+v+' not safely requested');
    assert.ok(s.includes(sv),f+' missing scroll state '+sv);
  }
});
test('no raw requestFocus on new clinical vars; safe helper still the only dialog path',()=>{
  const rawVars=['insightsScrollFocus','moreScrollFocus','assetsScrollFocus','perfScrollFocus','cfgScrollFocus','listScrollFocus','runScrollFocus','tplScrollFocus','ccScrollFocus','trashScrollFocus','closeScrollFocus','hovScrollFocus','sheetScrollFocus','repScrollFocus','imgScrollFocus','accScrollFocus','annScrollFocus','stoScrollFocus'];
  for(const f of ['HomeUi.kt','MaintenanceUi.kt','WorkOrdersUi.kt','InventoryUi.kt','SettingsUi.kt','SettingsKit.kt','AgendaUi.kt','HandoverUi.kt','ShiftRotation.kt','Notifications.kt','ChecklistUi.kt','ChecklistTemplates.kt','ControlCenterUi.kt','ProjectSheets.kt','Reports.kt']){
    const s=r(f);
    for(const v of rawVars){assert.doesNotMatch(s,new RegExp(v+'\\.requestFocus\\(\\)'),f+' raw '+v);}
  }
});
test('escape still routes through handleBack (desktop dispatchBack + root BackHandler)',()=>{
  const rt=fs.readFileSync(path.join(__dirname,'..','desktop/src/main/kotlin/com/athir/desktop/DesktopRuntime.kt'),'utf8');
  assert.match(rt,/fun dispatchBack\(\)/);
  const mm=r('MainActivity.kt');assert.match(mm,/BackHandler\(enabled\s*=\s*true\)\s*\{\s*handleBack\(\)\s*\}/);
});
