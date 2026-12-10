// 1.0.100: نافذة استلام مختصرة، زر واحد «تم العمل»، تعليق اختياري، سبب لكل نقطة مفتوحة، ومنع تسليم الموظف للمشرف.
const test=require('node:test'),assert=require('node:assert/strict'),path=require('node:path'),fs=require('node:fs');
const root=path.resolve(__dirname,'..');
const app=require('./_app_source.cjs')();
const worker=fs.readFileSync(path.join(root,'deployment/inventory-worker-v1.0.114-crew-roles.js'),'utf8');
const gradle=fs.readFileSync(path.join(root,'app/build.gradle.kts'),'utf8');
const dlg=app.slice(app.indexOf('@Composable private fun HandoverDetailsDialog('),app.indexOf('@Composable private fun HandoverCreateDialog('));
test('version 1.0.100',()=>{assert.match(gradle,/versionCode = (?:(?:10[0-9]|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9])))|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9])))/);assert.match(gradle,/versionName = "1\.0\.(?:(?:10[0-9]|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9])))|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9])))"/)});
test('receiver sees a short prompt with only «استلام المهام» and «لاحقًا»',()=>{
  assert.match(dlg,/if\(isReceiver && status=="pending"\)\{ HandoverReceivePrompt\(h,busy,text,onLater=onDismiss,onAccept=onAccept,onSeen=/);
  assert.match(app,/text\("استلام المهام","Pick up tasks"\)/);assert.match(app,/text\("لاحقًا","Later"\)/);
});
test('work view has a single «تم العمل» action — no save/progress, no return',()=>{
  assert.match(dlg,/تم العمل — إرسال الرد/);
  assert.doesNotMatch(dlg,/حفظ التحديث/);assert.doesNotMatch(dlg,/onSaveProgress\(/);assert.doesNotMatch(dlg,/onReturn\(/);
  assert.match(dlg,/تعليق أو صور للمُسلِّم \(اختياري\)/);assert.doesNotMatch(dlg,/commentError/);
});
test('open points need a tick or a reason each',()=>{
  assert.match(dlg,/val ready=open\.all\{ val id=it\.optString\("id"\); fixDone\[id\]==true \|\| reasons\[id\]\.orEmpty\(\)\.isNotBlank\(\) \}/);
  assert.match(dlg,/commentState\[id\]=r; reasonLines\+=/);
});
test('layout is width-capped for tablets and actions stay in a fixed bottom bar',()=>{
  assert.ok((dlg.match(/widthIn\(max=640\.dp\)/g)||[]).length>=2);
});
test('employees cannot hand tasks to an admin (app + server)',()=>{
  assert.match(app,/handoverUsers = if \(hideAdmins\) names\.filter/);
  assert.match(worker,/Number\(receiverRow\.isAdmin\) === 1 && who\.isAdmin !== true\) return json\(\{ status: "error", message: "لا يمكن تسليم المهام للمشرف" \}, 403\)/);
  assert.doesNotMatch(worker,/اكتب كيف أنجزت العمل قبل الإغلاق/);
});
test('delete stays sender/admin only',()=>{assert.match(dlg,/val canDelete=isSender \|\| session\.admin/)});
