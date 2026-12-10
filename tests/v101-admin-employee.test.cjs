// 1.0.101: المشرف يختار الموظف في تسجيل عمل صيانة جديد، والخادم يحفظه باسم الموظف المختار.
const test=require('node:test'),assert=require('node:assert/strict'),path=require('node:path'),fs=require('node:fs');
const root=path.resolve(__dirname,'..');
const app=require('./_app_source.cjs')();
const worker=fs.readFileSync(path.join(root,'deployment/inventory-worker-v1.0.114-crew-roles.js'),'utf8');
const gradle=fs.readFileSync(path.join(root,'app/build.gradle.kts'),'utf8');
test('version 1.0.101',()=>{assert.match(gradle,/versionCode = (?:10[1-9]|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9])))/);assert.match(gradle,/versionName = "1\.0\.(?:10[1-9]|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9])))"/)});
test('admin sees the employee picker for new and edited records',()=>{
  assert.match(app,/if\(isAdmin&&employeeOptions\.isNotEmpty\(\)\) SelectStringField\(text\("الموظف المسؤول","Employee"\)/);
  assert.match(app,/put\("employee",if\(isAdmin\)employee\.ifBlank\{username\} else if\(initial==null\)username else initial\.person\)/);
  assert.equal((app.match(/employeeOptions=maintenanceEmployeeOptions,/g)||[]).length,2);
  assert.match(app,/if \(session\?\.admin == true && \(dialog == "maintenance" \|\| dialog == "editMaintenance"\)\) loadTeamUsers\(\)/);
});
test('new record keeps the chosen employee (admin only)',()=>{
  assert.match(app,/val assignee = if \(s\.admin\) entry\.optString\("employee"\)\.trim\(\)\.ifBlank \{ s\.username \} else s\.username/);
  assert.match(worker,/if\(actorIsAdmin && wanted && !sameUser\(wanted,actor\)\)\{/);
  assert.match(worker,/entry\.createdBy=assignee; entry\.employee=assignee;/);
});
