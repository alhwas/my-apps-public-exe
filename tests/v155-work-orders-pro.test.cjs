const test=require('node:test');const assert=require('node:assert');const fs=require('fs');const path=require('path');
const d=path.join(__dirname,'..','app/src/main/java/com/athir/androidplus');const r=f=>fs.readFileSync(path.join(d,f),'utf8');
test('work order dialogs live in one professional file; old ones removed',()=>{const w=r('WorkOrdersUi.kt');const mu=r('MaintenanceUi.kt');
  for(const f of ['WorkOrderDialog','WorkOrderEditDialog','WorkOrderDetailsDialog']){assert.match(w,new RegExp('fun '+f+'\\('));assert.doesNotMatch(mu,new RegExp('fun '+f+'\\('));}
  assert.match(w,/fun DetailDialogFrame\(/);assert.match(w,/fun OrderPriorityPicker\(/);assert.match(w,/fun OrderStatusStepper\(/);
  assert.match(w,/"1\. ما المشكلة؟"/);assert.match(w,/put\("problem_type", problem\.trim\(\)\)/);
  assert.match(r('MainActivity.kt'),/WorkOrderDialog\(text,assets=assets\.filterNot\{isArchivedAsset\(it\)\},employees=employeeNames/);});
test('details keeps previous permissions (status, parts, notes for everyone; edit for creator/admin)',()=>{const w=r('WorkOrdersUi.kt');const i=w.indexOf('fun WorkOrderDetailsDialog(');const b=w.slice(i);
  assert.match(b,/OrderStatusStepper\(order\.status, text\) \{ if \(writable\) onStatus\(workOrderApiStatus\(it\)\) \}/);assert.match(b,/if \(writable && inventory\.isNotEmpty\(\)\) Row\(/);assert.match(b,/if \(canEdit\) OutlinedButton\(onClick = onEdit/);});
test('handover no longer copies orders into tasks (read-only info)',()=>{const h=r('HandoverUi.kt');
  assert.doesNotMatch(h,/orderTaskText/);assert.match(h,/أمر عمل مفتوح باسمك — يبقى في «أوامر العمل»/);});
test('version 1.0.155',()=>{assert.match(fs.readFileSync(path.join(__dirname,'..','app/build.gradle.kts'),'utf8'),/versionName = "1\.0\.1(?:5[5-9]|[6-9][0-9])"/)});
