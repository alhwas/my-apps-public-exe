// 1.0.107: مزامنة التغييرات فقط + صفحة التخزين والمزامنة.
const test=require('node:test'),assert=require('node:assert/strict'),path=require('node:path'),fs=require('node:fs');
const root=path.resolve(__dirname,'..');
const app=require('./_app_source.cjs')();
const worker=fs.readFileSync(path.join(root,'deployment/inventory-worker-v1.0.114-crew-roles.js'),'utf8');
const gradle=fs.readFileSync(path.join(root,'app/build.gradle.kts'),'utf8');
test('version 1.0.107',()=>{assert.match(gradle,/versionCode = (?:10[7-9]|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9])))/);assert.match(gradle,/versionName = "1\.0\.(?:10[7-9]|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9])))"/)});
test('loaders use delta fetch for maintenance and inventory items',()=>{
  assert.equal((app.match(/fetchMaintenanceSmart\(cachePrefs, s\.username, s\)/g)||[]).length,2);
  assert.equal((app.match(/fetchInventoryItemsSmart\(cachePrefs, s\.username, s\)/g)||[]).length,2);
  assert.match(app,/DELTA_FULL_REFRESH_MS = 24L \* 60 \* 60 \* 1000/);
  assert.match(app,/if \(!r\.optBoolean\("delta"\)\) \{ rememberFullSync/,'old servers fall back to full download');
});
test('merge keeps the full-response shape and removes deletions',()=>{
  assert.match(app,/deleted\.forEach \{ byKey\.remove\(it\) \}/);
  assert.match(app,/removed\.forEach \{ byId\.remove\(it\) \}/);
  assert.match(app,/if \(k\.isBlank\(\)\) return null/);
});
test('storage page: sizes, pending work, clear images, re-download',()=>{
  assert.match(app,/fun StorageDialog\(/);assert.match(app,/"remote_images"/);
  assert.match(app,/clearDeltaCursors\(cachePrefs, session!!\.username\)/);
  assert.match(app,/onStorage=\{showStorage=true\}/);
  assert.doesNotMatch(app.slice(app.indexOf('fun StorageDialog(')),/handover_photos"\)\.listFiles\(\)\?\.forEach/,'queued photos are never deleted');
});
test('server: since cursor, tombstones, 30-day limit',()=>{
  assert.match(worker,/WHERE replace\(updated_at,' ','T'\) > \?/);
  assert.match(worker,/await recordDeletion\(env,"maintenance_entry",key\)/);
  assert.match(worker,/DELTA_MAX_AGE_MS = 30 \* 24 \* 60 \* 60 \* 1000/);
});
