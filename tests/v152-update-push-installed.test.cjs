const test=require('node:test');const assert=require('node:assert');const fs=require('fs');const path=require('path');
const n=fs.readFileSync(path.join(__dirname,'..','app/src/main/java/com/athir/androidplus/Notifications.kt'),'utf8');
test('update push ignored when the installed version is the same or newer',()=>{
  const i=n.indexOf('if(data["type"]=="app.update")');const blk=n.slice(i,i+1400);
  assert.match(blk,/compareInventoryVersions\(offered,installed\) <= 0/);
  assert.ok(blk.indexOf('compareInventoryVersions')<blk.indexOf('routePush'),'check happens before routing/posting');
  assert.ok(blk.indexOf('compareInventoryVersions')<blk.indexOf('requestUpdatePrompt'),'no prompt either');});
test('version 1.0.152',()=>{assert.match(fs.readFileSync(path.join(__dirname,'..','app/build.gradle.kts'),'utf8'),/versionName = "1\.0\.1(?:5[2-9]|[6-9][0-9])"/)});
