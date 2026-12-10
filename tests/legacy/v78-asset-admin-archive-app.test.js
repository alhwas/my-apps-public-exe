// Static checks on the Android source for v1.0.78 (asset edit / archive / restore UI).
// These do NOT compile Kotlin; they guard the wiring between the screen, the callbacks and the Worker routes.
const fs = require('fs');
const assert = require('assert');
const app = require('./_app_source.cjs')();
const gradle = fs.readFileSync('app/build.gradle.kts', 'utf8');
assert.match(gradle, /versionCode = (?:78|79|80|81|82|83|84|85|86)/);
assert.match(gradle, /versionName = "1\.0\.(?:78|79|80|81|82|83|84|85|86)"/);

// Asset list is fetched with archived assets so old records keep resolving them.
assert.match(app, /Api\.request\("\/maintenance\/assets\?include_archived=1", session = s\)/);

// Buttons in the asset page are shown to admins only, and call the new routes.
const details = app.slice(app.indexOf('private fun AssetDetailsDialog'), app.indexOf('private fun AssetEditDialog'));
assert.match(details, /if\(isAdmin\)\{[\s\S]*onClick=onEdit[\s\S]*onClick=onArchive[\s\S]*onClick=onRestore/);
assert.match(details, /if\(!archived\)\{[\s\S]*onEdit[\s\S]*onArchive[\s\S]*\} else \{[\s\S]*onRestore/);
assert.match(app, /Api\.request\("\/maintenance\/assets\/\$id","PATCH",JSONObject\(\)\.put\("asset",x\),session\)/);
assert.match(app, /Api\.request\("\/maintenance\/assets\/\$id\/archive","POST",JSONObject\(\),session\)/);
assert.match(app, /Api\.request\("\/maintenance\/assets\/\$id\/restore","POST",JSONObject\(\),session\)/);
// the app never sends who it is / whether it is admin for these calls: the Worker decides from the session
const calls = app.slice(app.indexOf('onUpdateAsset={id,x->'), app.indexOf('onRefresh={loadPage("maintenance",force=true)}'));
assert.doesNotMatch(calls, /isAdmin|"actor"|created_by|adminAuth/);
// no hard delete of assets from the app
assert.doesNotMatch(app, /"\/maintenance\/assets\/[^"]*","DELETE"/);

// The asset code (link key of orders/records) is read-only in the edit dialog.
const edit = app.slice(app.indexOf('private fun AssetEditDialog'), app.indexOf('private fun AssetsTab'));
assert.doesNotMatch(edit, /put\("asset_code"/);
assert.match(edit, /remember\(key\)/);

// Archived assets: visible (toggle + badge), not selectable for new work.
assert.match(app, /private fun isArchivedAsset/);
assert.match(app, /FilterChip\(selected=showArchived/);
assert.match(app, /WorkOrderDialog\(text,assets=assets\.filterNot\{isArchivedAsset\(it\)\}/);
assert.strictEqual((app.match(/pumpOptions=selectablePumpOptions\(/g) || []).length, 2, 'new + edit maintenance dialogs filter archived pumps');
assert.match(app, /selectablePumpOptions\(parseConfigOptions\(maintenanceConfig\.optJSONArray\("availablePumps"\)\),assets,entry\.raw\.optString\("pump"/,
  'editing an old record keeps its own (archived) pump selectable');
// Old records still resolve their asset (full list, including archived, is used there).
assert.match(app, /val resolvedAsset=assets\.firstOrNull\{it\.optLong\("id"\)==o\.raw\.optLong\("asset_id"\)\}/);
console.log('v78 app ok');
