const fs = require('fs');
const assert = require('assert');
const app = require('./_app_source.cjs')();
const worker = fs.readFileSync('inventory-worker-fcm.js', 'utf8');
const gradle = fs.readFileSync('app/build.gradle.kts', 'utf8');

assert.match(app, /"seat_top" to "مقعد فالف علوي"/);
assert.match(app, /"seat_bottom" to "مقعد فالف سفلي"/);
assert.match(app, /item\(key="pump-life-monitor"\)/);
const screen = app.slice(app.indexOf('@Composable private fun MaintenanceScreen'), app.indexOf('@Composable private fun MaintenanceConfigScreen'));
const logTab = screen.slice(screen.indexOf('0 -> {'), screen.indexOf('1 -> WorkOrdersTab('));
assert.doesNotMatch(logTab, /pump-life-monitor|PumpPartsMonitoringSection/, 'monitor must not be appended below the maintenance records');
assert.match(screen, /text\("عمر الأجزاء","Part lifespan"\)/, 'lifespan has a dedicated Maintenance tab');
assert.match(screen, /5 -> LazyColumn[\s\S]*?item\(key="pump-life-monitor"\)[\s\S]*?PumpPartsMonitoringSection\(/, 'monitor renders in the dedicated tab');
assert.match(screen, /listOf\(text\("السجل","Logs"\)[\s\S]*?text\("عمر الأجزاء","Part lifespan"\)\)/, 'existing Maintenance tabs remain alongside the new peer');
assert.match(screen, /PumpPartsMonitoringSection\([\s\S]*?lifespanHours=config\.optJSONObject\("pumpPartLifespanHours"\)/);
assert.doesNotMatch(screen, /onRecordPumpReplacement|onRecordReplacement|pumpPartInstallations.*put|maintenanceTimestamp.*put/);

const monitor = app.slice(app.indexOf('@Composable private fun PumpPartsMonitoringSection'), app.indexOf('@Composable private fun MaintenanceFormSection'));
assert.match(monitor, /SelectChoiceField\(text\("المعدة \/ المضخة"/);
assert.match(monitor, /parts\.forEach/);
assert.match(monitor, /partInstallationMillis\(logs,installations,pump,part,position\)/);
assert.match(monitor, /partAgeHours\(installed\)/);
assert.match(monitor, /ratio>=1\.0->Danger;ratio>=\.8->Warning/);
assert.doesNotMatch(monitor, /onRecordReplacement|pendingReplacement|onRecordPumpReplacement|pumpPartInstallations.*put|maintenanceTimestamp.*put/, 'monitoring panel stays read-only; cell taps only reveal details');
assert.match(monitor, /detail=part to position/);
assert.match(monitor, /AlertDialog\(onDismissRequest=\{detail=null\}/, 'tapping a cell opens its details dialog');

const formStart = app.indexOf('@Composable private fun MaintenanceDialog');
const formEnd = app.indexOf('if(similarHistoryOpen) AlertDialog', formStart);
const form = app.slice(formStart, formEnd);
assert.match(form, /PumpPartsPicker\(partTypes,positionOptions,pumpPartSel/);
assert.match(form, /var replacedPumpPartSel by remember\(initial,pump\)\{mutableStateOf\(existingReplacementKeys\)\}/);
assert.match(form, /حدد المواضع التي استُبدلت بقطع جديدة فعليًا/);
assert.match(form, /FilterChip\([\s\S]*?onClick=\{replacedPumpPartSel=/);
assert.match(form, /val selectedPositions=partTypes\.flatMap/);
assert.match(form, /key in replacedPumpPartSel && key in pumpPartSel && key !in existingReplacementKeys[\s\S]*?put\("installedAt",timestamp\)/);
assert.match(form, /put\("replacedPumpParts",replacementEvents\)/);
assert.match(form, /pumpPartSel=pumpPartSel-k;replacedPumpPartSel=replacedPumpPartSel-k/);
assert.match(form, /pump=next;pumpPartSel=emptySet\(\);replacedPumpPartSel=emptySet\(\)/);
assert.doesNotMatch(form, /PumpPartsMonitoringSection|onRecordPumpReplacement|pumpPartInstallations/);

const createFlow = app.slice(app.indexOf('"maintenance" -> MaintenanceDialog'), app.indexOf('"editMaintenance" ->'));
assert.match(createFlow, /maintenanceTimestampMillis\(entry\)\.takeIf\{it>0L\}/);
assert.match(createFlow, /queueOfflineOperation\("maintenance_create",\s*JSONObject\(\)\.put\("entry",\s*JSONObject\(entry\.toString\(\)\)\)/);
assert.match(worker, /const entry=payload\.entry && typeof payload\.entry === "object" \? \{\.\.\.payload\.entry\}/);
assert.match(worker, /const data=JSON\.stringify\(storedMaintenanceData\(entry\)\)/);
const cleanStored = worker.slice(worker.indexOf('function storedMaintenanceData(item)'), worker.indexOf('// تنفيذ الأوامر', worker.indexOf('function storedMaintenanceData(item)')));
assert.doesNotMatch(cleanStored, /replacedPumpParts/);

assert.match(app, /pumpPartLifespanHours/);
assert.match(app, /العمر الافتراضي بالساعات/);
assert.match(app, /"maintenance_settings" -> if\(session\?\.admin==true/);
assert.match(app, /Button\(onClick=\{val updated=JSONObject\(config\.toString\(\)\)/);
assert.match(app, /lifespanHours\.optLong\(part,0L\)\.takeIf\{it>0L\}/, 'unset hours remain unset');
assert.match(gradle, /versionCode = 7[6789]|versionCode = 80|versionCode = 81|versionCode = 82|versionCode = 83|versionCode = 84|versionCode = (?:85|86)/);
assert.match(gradle, /versionName = "1\.0\.7[6789]"|versionName = "1\.0\.(?:80|81|82|83|84|85|86)"/);
console.log('PASS v1.0.75: replacement is explicitly selected in add and edit maintenance, monitor is a separate peer tab, and cell taps reveal read-only details.');

const orderDetails = app.slice(app.indexOf('@Composable private fun WorkOrderDetailsDialog'), app.indexOf('@Composable private fun WorkOrderEditDialog'));
assert.match(app, /private fun canEditWorkOrder\(order:WorkOrder,session:Session\):Boolean = session\.admin \|\| workOrderOwner\(order\)\.equals\(session\.username\.trim\(\),ignoreCase=true\)/, 'edit access is limited in the app to creator or admin');
assert.match(orderDetails, /if\(canEdit\) TextButton\(onClick=onEdit\)/, 'other staff do not see the edit control');
assert.match(orderDetails, /ملاحظات الموظفين عن العمل المنجز/);
assert.match(orderDetails, /note\.optString\("user_name"\)/, 'comment cards show author when supplied');
assert.match(app, /current==null \|\| !canEditWorkOrder\(o,current\)/, 'save action rechecks ownership');
const apiPatch = worker.slice(worker.indexOf('if (path.startsWith("/maintenance/work-orders/") && request.method === "PATCH")'), worker.indexOf('if (path === "/maintenance/audit"'));
assert.match(apiPatch, /UPDATE maintenance_work_orders/);
assert.match(apiPatch, /canManageWorkOrder\(actor,before\)/, 'Worker PATCH enforces creator/admin ownership');
