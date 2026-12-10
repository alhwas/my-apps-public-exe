const test=require('node:test');const assert=require('node:assert');const fs=require('fs');const path=require('path');
const root=path.join(__dirname,'..');const main=fs.readFileSync(path.join(root,'app/src/main/java/com/athir/androidplus/MainActivity.kt'),'utf8');
test('1.0.145: a single place resets the maintenance tab when home or inventory is shown',()=>{
  assert.match(main,/LaunchedEffect\(page\) \{\s*if \(page == "home" \|\| page.startsWith\("inventory"\)\) \{\s*if \(maintenanceTab != 0\) maintenanceTab = 0/);
  // no duplicate resets in loadPage or the bottom bar
  assert.doesNotMatch(main,/if\(target=="maintenance"\)\{ maintenanceTab=0/);
  assert.doesNotMatch(main,/currentModule != "maintenance"\) \{\s*resetMaintenanceListOnEntry = true\s*\/\/[^\n]*\n[^\n]*\n\s*maintenanceTab = 0/);
});
test('work order from home selects tab after loadPage',()=>{
  assert.match(main,/onOpenWorkOrder=\{order->loadPage\("maintenance"\);selectMaintenanceTab\(1\)/);
});
