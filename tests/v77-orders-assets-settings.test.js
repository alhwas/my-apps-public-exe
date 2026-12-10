const fs = require('fs');
const assert = require('assert');
const app = require('./_app_source.cjs')();

// Work orders and assets tabs use dedicated screens instead of the old plain cards.
assert.match(app, /1 -> WorkOrdersTab\(orders,text,onOrder\)/);
assert.match(app, /2 -> AssetsTab\(assets,orders,logs,text,isAdmin,onOrder,onUpdateAsset,onArchiveAsset,onRestoreAsset\)/);
assert.doesNotMatch(app, /1 -> if\(orders\.isEmpty\(\)\)EmptyState/);

// Work orders: status filters, search, colour coding, age of active orders.
const orders = app.slice(app.indexOf('private fun WorkOrdersTab'), app.indexOf('private fun AssetCard'));
assert.match(orders, /OrderFilterStat\(/);
assert.match(orders, /OutlinedTextField\(query/);
assert.match(orders, /orderPriorityRank/);
assert.match(app, /private fun orderAgeDays/);

// Assets: per-asset stats come from linked work orders/logs and open a details dialog.
assert.match(app, /private fun buildAssetStats/);
assert.match(app, /o\.raw\.optLong\("asset_id",0L\)==id/);
assert.match(app, /private fun AssetDetailsDialog/);

// Maintenance settings are reachable from the main Settings screen (admin group).
const settings = app.slice(app.indexOf('fun SettingsScreen('), app.indexOf('fun InventoryUpdateDialog('));
// 1.0.177: أدوات الأدمن انتقلت إلى «مركز التحكم» (سطر واحد في الإعدادات)
assert.match(app, /onMaintenanceSettings: \(\) -> Unit/);
assert.match(app, /ProjectSheetOption\(text\(\"إعدادات الصيانة\", \"Maintenance settings\"\)[^\n]*\{ go\(onMaintenanceSettings\) \}/);
assert.match(settings, /if \(isAdmin\) \{[\s\S]*?text\(\"مركز التحكم\", \"Control center\"\)[\s\S]*?onClick = onAdminDashboard\)/);
assert.match(app, /onMaintenanceSettings=\{if\(maintenanceConfig\.length\(\)==0\)restoreCached\("maintenance",markOffline=false\);navigateTo\("maintenance_settings"\)\}/);

// Safety: never show the editable form (and its Save) over an empty, not-yet-loaded config.
assert.match(app, /maintenanceConfig\.length\(\)==0\) MaintenanceConfigNotLoaded\(/);
assert.match(app, /"maintenance_settings" -> if\(session\?\.admin==true && /);

// Settings form is now grouped, collapsible sections.
const cfg = app.slice(app.indexOf('private fun MaintenanceConfigScreen('), app.indexOf('private fun settingsAccent'));
assert.match(cfg, /ConfigSection\(settingsIcon\(key\)/);
assert.doesNotMatch(cfg, /MaintenanceSettingsOptionCard\(/);
console.log('v77 ok');
