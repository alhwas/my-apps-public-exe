// 1.0.172: حساب «مراقب» للعرض فقط — منع الكتابة في الخادم بنقطة واحدة، وإخفاء أدوات التعديل في التطبيق، وصلاحيتان.
const test=require('node:test');const assert=require('node:assert');const fs=require('fs');const path=require('path');
const root=path.join(__dirname,'..');const kt=(f)=>fs.readFileSync(path.join(root,'app/src/main/java/com/athir/androidplus',f),'utf8');
const w=fs.readFileSync(path.join(root,'deployment/inventory-worker-v1.0.115-crew-roles.js'),'utf8');
test('worker: role columns, one identity, one write gate with a tiny allow-list',()=>{
  for(const c of ['account_role TEXT DEFAULT \'member\'','perm_reports INTEGER DEFAULT 1','perm_export INTEGER DEFAULT 1']) assert.ok(w.includes(c),c);
  assert.match(w,/function identityOf\(row\)/);assert.equal((w.match(/const clean = identityOf\(row\);/g)||[]).length,2);
  assert.match(w,/if \(request\.__who\?\.viewer === true && request\.method !== "GET" && !VIEWER_WRITE_PATHS\.has\(path\)\)/);
  assert.match(w,/const VIEWER_WRITE_PATHS = new Set\(\["\/auth\/session", "\/auth\/logout", "\/errors", "\/notifications\/devices", "\/visits"\]\);/);
  assert.match(w,/if \(who\.viewer === true\) return json\(\{ status: "error", code: "viewer_read_only"/);
  assert.match(w,/path === "\/auth\/me" && request\.method === "GET"/);assert.match(w,/const SCHEMA_VERSION = "schema-6\.[2-9]-[a-z-]+"/);assert.match(w,/build: "1\.0\.17[2-9]-[a-z-]+"/)});
test('worker: identity logic — admin never viewer, perms default on',()=>{
  const i=w.indexOf('function identityOf(row)');const src=w.slice(i,w.indexOf('\n}\n',i)+2);const cleanName=(v)=>String(v??'').trim();
  const f=eval('('+src+')');
  assert.equal(f({userName:'a',isAdmin:1,account_role:'viewer'}).viewer,false);
  const v=f({userName:'b',isAdmin:0,account_role:'viewer',perm_reports:0,perm_export:1});assert.equal(v.viewer,true);assert.equal(v.permReports,false);assert.equal(v.permExport,true);
  const m=f({userName:'c',isAdmin:0,account_role:'member',perm_reports:0,perm_export:0});assert.equal(m.permReports,true);assert.equal(m.permExport,true)});
test('worker: viewers excluded from handover receivers and on-duty urgent targets',()=>{
  assert.match(w,/لا يمكن التسليم لحساب مراقبة/);assert.match(w,/WHERE COALESCE\(account_role,'member'\)!='viewer' OR isAdmin=1/)});
test('app: session carries role, refreshed from /auth/me, applied once via Access.rules',()=>{
  const n=kt('AppNetwork.kt'),m=kt('MainActivity.kt');
  assert.match(n,/val viewer: Boolean = false, val permReports: Boolean = true, val permExport: Boolean = true\)/);
  assert.match(m,/Api\.request\("\/auth\/me", session = active\)/);assert.match(m,/SideEffect \{ Access\.rules = session\?\.accessRules \?: AccessRules\(\)(?:; CurrentSession\.value = session(?:; CurrentSession\.people = maintenanceEmployeeOptions)?)? \}/);
  assert.match(m,/if\(!session!!\.viewer\) HandoverHomeSection\(/)});
test('app: edit controls hidden for viewers; reports/export by permission',()=>{
  const iv=kt('InventoryUi.kt'),mu=kt('MaintenanceUi.kt'),wo=kt('WorkOrdersUi.kt'),rp=kt('Reports.kt');
  assert.match(iv,/if\(canEdit\) InventoryStepButton\("\+"/);assert.match(iv,/if\(Access\.rules\.canEdit\) IconButton\(onClick=onAdd/);assert.match(iv,/if\(Access\.rules\.permExport\) DropdownMenuItem/);
  assert.match(mu,/if\(\(tab<3\|\|tab==6\) && Access\.rules\.canEdit\) Button/);assert.match(mu,/if\(Access\.rules\.viewer\) listOf\(0 to tabTitles\[0\]\)/);
  assert.match(mu,/canManageMaintenanceRecord\(entry:MaintenanceEntry,session:Session\):Boolean = !session\.viewer/);assert.match(mu,/canEditWorkOrder\(order:WorkOrder,session:Session\):Boolean = !session\.viewer/);
  assert.match(wo,/val writable = Access\.rules\.canEdit/);assert.match(wo,/if \(writable\) onStatus/);
  assert.equal((rp.match(/if \(canReport\)/g)||[]).length,3)});
test('app: admin picks type + two switches (on by default); viewers not in worker lists',()=>{
  const su=kt('SettingsUi.kt'),m=kt('MainActivity.kt');
  assert.match(su,/data class AccountAccess\(val viewer: Boolean = false, val reports: Boolean = true, val export: Boolean = true\)/);
  assert.match(su,/AccountAccessField\(access,\{access=it\},text\)/);assert.equal((m.match(/access\.putTo\(JSONObject\(\)/g)||[]).length,2);
  assert.match(m,/all\.filter \{ it\.optString\("account_role"\) != "viewer" \}/);assert.match(m,/accounts\.filter \{ it\.optString\("account_role"\) != "viewer" \}/);
  assert.match(kt('AgendaUi.kt'),/fun visibleAlertFamilies\(\) = AllAlertFamilies\.filter \{ f -> !\(f == FamilyHandover && Access\.rules\.viewer\)/)});
test('version 1.0.173',()=>{assert.match(fs.readFileSync(path.join(root,'app/build.gradle.kts'),'utf8'),/versionCode = 17[3-9][\s\S]*versionName = "1\.0\.17[3-9]"/)});
