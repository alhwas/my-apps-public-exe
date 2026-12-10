const test=require('node:test');const assert=require('node:assert');const fs=require('fs');const path=require('path');
const m=fs.readFileSync(path.join(__dirname,'..','app/src/main/java/com/athir/androidplus/MainActivity.kt'),'utf8');
test('back from any maintenance section goes straight to the log (no tab history)',()=>{
  assert.doesNotMatch(m,/maintenanceTabBackStack/);
  assert.match(m,/fun selectMaintenanceTab\(next: Int\) \{ if \(next != maintenanceTab\) maintenanceTab = next \}/);
  assert.match(m,/page == "maintenance" && maintenanceTab != 0 -> \{\s*maintenanceTab = 0\s*lastRootBackAt = 0L/);});
test('version 1.0.151',()=>{assert.match(fs.readFileSync(path.join(__dirname,'..','app/build.gradle.kts'),'utf8'),/versionName = "1\.0\.1(?:5[1-9]|[6-9][0-9])"/)});
