const test=require('node:test');const assert=require('node:assert');const fs=require('fs');const path=require('path');
const root=path.join(__dirname,'..');const w=fs.readFileSync(path.join(root,'deployment/inventory-worker-v1.0.115-crew-roles.js'),'utf8');
const grab=n=>{const i=w.indexOf(n);let d=0,j=w.indexOf('{',w.indexOf(')',i));for(let k=j;k<w.length;k++){if(w[k]=='{')d++;else if(w[k]=='}'){d--;if(!d)return w.slice(i,k+1)}}};
const cleanName=v=>String(v??'').trim();
const ROTATION_CODES=["A","B","C","D"];const ROTATION_DEFAULT_ANCHOR="2026-11-22";
const rotationDayNumber=eval('('+grab('function rotationDayNumber')+')');const rotationAnchorDay=eval('('+grab('function rotationAnchorDay')+')');
const hitchOnDutyAt=eval('('+grab('function hitchOnDutyAt')+')');const onDutyShiftCodes=eval('('+grab('function onDutyShiftCodes')+')');
test('worker on-duty codes match the app hitch rotation (Muscat time)',()=>{const a=rotationAnchorDay({});const t=iso=>Date.parse(iso+'+04:00');
  for(const [iso,exp] of [['2026-12-03T10:00:00','B'],['2026-12-03T22:00:00','A'],['2026-12-06T03:00:00','A'],['2026-12-06T15:00:00','C'],['2026-12-06T21:00:00','B'],['2026-12-04T17:30:00','B'],['2026-12-05T05:40:00','A']])
    assert.deepEqual(onDutyShiftCodes(a,t(iso)),[exp],iso);
  assert.equal(rotationAnchorDay({rotationAnchor:'2026-11-23'}),rotationAnchorDay({}),'non-Sunday anchor falls back');});
test('urgent work order push targets on-duty + assignee + admins; others unchanged',()=>{
  assert.match(w,/const urgentTo=cleanName\(row\?\.priority\)\.toLowerCase\(\)==="urgent"\?await urgentOrderRecipients\(env,row\):null;/);
  assert.match(w,/urgentTo\?\{users:urgentTo\}:\{\}\)/);assert.match(w,/catch \(_\) \{ return null; \}/);assert.match(w,/build: "1\.0\.1(?:5[4-9]|[6-9][0-9])-[a-z-]+"/);});
test('app hint and version 1.0.154',()=>{const mu=fs.readFileSync(path.join(root,'app/src/main/java/com/athir/androidplus/WorkOrdersUi.kt'),'utf8');
  assert.match(mu,/if \(priority == "urgent"\) Row/);assert.match(fs.readFileSync(path.join(root,'app/build.gradle.kts'),'utf8'),/versionName = "1\.0\.1(?:5[4-9]|[6-9][0-9])"/)});
