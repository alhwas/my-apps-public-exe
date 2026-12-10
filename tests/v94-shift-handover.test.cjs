// يشغّل الـ Worker فعليًا على SQLite محلي (node:sqlite) لاختبار دورة التسليم كاملة.
const test=require('node:test'),assert=require('node:assert/strict'),path=require('node:path'),fs=require('node:fs'),os=require('node:os'),{pathToFileURL}=require('node:url');
const {DatabaseSync}=require('node:sqlite');
const workerPath=process.env.WORKER_PATH||path.resolve(__dirname,'..','deployment','inventory-worker-v1.0.114-crew-roles.js');
const load=async()=>{const tmp=path.join(os.tmpdir(),`w94-${Date.now()}-${Math.random()}.mjs`);fs.copyFileSync(workerPath,tmp);return import(pathToFileURL(tmp).href)};
function d1(){
  const db=new DatabaseSync(':memory:');
  const norm=a=>a.map(v=>v===undefined?null:(typeof v==='boolean'?(v?1:0):v));
  const stmt=(sql,args=[])=>({
    bind:(...a)=>stmt(sql,a),
    async first(){const r=db.prepare(sql).get(...norm(args));return r?{...r}:null},
    async all(){return{results:db.prepare(sql).all(...norm(args)).map(r=>({...r}))}},
    async run(){const r=db.prepare(sql).run(...norm(args));return{meta:{changes:Number(r.changes),last_row_id:Number(r.lastInsertRowid)}}},
    _exec(){const p=db.prepare(sql);return /^\s*(SELECT|WITH)/i.test(sql)?{results:p.all(...norm(args)).map(r=>({...r}))}:(r=>({meta:{changes:Number(r.changes),last_row_id:Number(r.lastInsertRowid)}}))(p.run(...norm(args)))}
  });
  return{raw:db,prepare:sql=>stmt(sql),async batch(list){db.exec('BEGIN');try{const out=list.map(s=>s._exec());db.exec('COMMIT');return out}catch(e){db.exec('ROLLBACK');throw e}}};
}
async function setup(){
  const w=await load();const DB=d1();const env={DB,PEPPER:'test-pepper',ADMIN_INITIAL_SECRET:'admin-pass'};
  const sent=[];
  globalThis.fetch=async(url,init)=>{if(String(url).includes('oauth2'))return new Response(JSON.stringify({access_token:'t',expires_in:3600}));sent.push(JSON.parse(init.body).message);return new Response('{}')};
  const call=async(method,p,user,secret,body)=>{const h={'Content-Type':'application/json'};if(user){h['X-App-User']=user;h['X-App-Secret']=secret;h['X-Admin-User']=user;h['X-Admin-Secret']=secret}
    const waits=[];const res=await w.default.fetch(new Request('https://x'+p,{method,headers:h,body:body?JSON.stringify(body):undefined}),env,{waitUntil:p=>waits.push(p)});await Promise.all(waits);return{status:res.status,json:await res.json().catch(()=>({}))}};
  await call('GET','/users','admin','admin-pass');
  for(const [u,s] of [['ahmed','1111'],['salim','2222'],['omar','3333']]) {const r=await call('POST','/users/add','admin','admin-pass',{user:{userName:u,secret:s},adminAuth:{userName:'admin',secret:'admin-pass'}});assert.equal(r.status,201)}
  return{w,env,DB,call,sent};
}
test('full handover cycle: create → accept → progress → partial complete → acknowledge hides card',async()=>{
  const {call,DB}=await setup();
  let r=await call('POST','/handovers','ahmed','1111',{handover:{equipment:'مضخة التبريد',title:'اختبار التشغيل',note:'تم تغيير الجلدة',receiver:'Salim',items:['تشغيل المضخة','فحص الضغط','فحص التسريب']}});
  assert.equal(r.status,201,JSON.stringify(r.json));const h=r.json.handover;
  assert.equal(h.receiver,'salim');assert.equal(h.status,'pending');assert.equal(h.totalCount,3);assert.equal(h.homeVisible,true);
  r=await call('POST',`/handovers/${h.id}/accept`,'omar','3333',{});assert.equal(r.status,403,'only receiver accepts');
  r=await call('GET','/handovers','salim','2222');assert.equal(r.json.handovers[0].homeVisible,true);
  r=await call('GET','/handovers','omar','3333');assert.equal(r.json.handovers.length,0,'v1.0.97: unrelated users do not see other people\'s handovers');
  r=await call('POST',`/handovers/${h.id}/accept`,'salim','2222',{});assert.equal(r.json.handover.status,'in_progress');
  r=await call('POST',`/handovers/${h.id}/progress`,'salim','2222',{items:[{id:'p1',done:true,comment:'اشتغلت'}],comment:''});
  assert.equal(r.json.handover.doneCount,1);assert.equal(r.json.handover.items[0].doneBy,'salim');
  r=await call('POST',`/handovers/${h.id}/complete`,'salim','2222',{items:[{id:'p1',done:true},{id:'p2',done:true}],comment:'تم التشغيل والضغط سليم'});
  assert.equal(r.status,400,'partial needs a reason');assert.equal(r.json.remaining,1);
  r=await call('POST',`/handovers/${h.id}/complete`,'salim','2222',{items:[{id:'p1',done:true},{id:'p2',done:true}],comment:'تم التشغيل والضغط سليم',reason:'قطعة التسريب غير متوفرة'});
  assert.equal(r.json.handover.status,'partial');assert.equal(r.json.handover.homeVisible,false,'hidden for receiver after closing');
  r=await call('GET','/handovers','ahmed','1111');assert.equal(r.json.handovers[0].homeVisible,true,'sender sees result');
  r=await call('POST',`/handovers/${h.id}/acknowledge`,'ahmed','1111',{});assert.ok(r.json.handover.acknowledgedAt);assert.equal(r.json.handover.homeVisible,false);
  r=await call('GET',`/handovers/${h.id}`,'admin','admin-pass');assert.deepEqual(r.json.events.map(e=>e.action),['created','accepted','progress','partial','acknowledged']);
});
test('auto-hide after 12 hours and validation rules',async()=>{
  const {w,call}=await setup();
  // 1.0.103: الظهور 12 ساعة من الإرسال (أو المدة المختارة) مهما كانت الحالة.
  const row={status:'completed',sender:'ahmed',receiver:'salim',acknowledged_at:null,created_at:new Date(Date.now()-13*3600e3).toISOString()};
  assert.equal(w.handoverHomeVisible(row,'Ahmed'),false);
  assert.equal(w.handoverHomeVisible({...row,created_at:new Date(Date.now()-11*3600e3).toISOString()},'ahmed'),true);
  assert.equal(w.handoverHomeVisible({...row,status:'pending',created_at:new Date(Date.now()-13*3600e3).toISOString()},'salim'),false,'active but past 12h → hidden');
  let r=await call('POST','/handovers','ahmed','1111',{equipment:'x',title:'y',receiver:'ahmed'});assert.equal(r.status,400);
  r=await call('POST','/handovers','ahmed','1111',{equipment:'x',title:'y',receiver:'ghost'});assert.equal(r.status,400);
  r=await call('POST','/handovers','ahmed','1111',{equipment:'x',title:'y',receiver:'salim'});const id=r.json.handover.id;
  r=await call('POST',`/handovers/${id}/complete`,'salim','2222',{items:[{id:'p1',done:true}],comment:''});assert.equal(r.json.handover.status,'completed','v1.0.100: receiver comment is optional');
  r=await call('POST',`/handovers/${id}/cancel`,'ahmed','1111',{});assert.equal(r.status,409);
});
test('notifications go only to the targeted user and maintenance uses an opaque open reference',async()=>{
  const {call,DB,sent,env}=await setup();
  const {privateKey}=require('node:crypto').generateKeyPairSync('rsa',{modulusLength:2048});
  env.FCM_SERVICE_ACCOUNT_EMAIL='svc@x';env.FCM_PRIVATE_KEY=privateKey.export({type:'pkcs8',format:'pem'});
  DB.raw.exec("INSERT INTO push_devices(token,user_name) VALUES('tok-salim','Salim'),('tok-ahmed','ahmed'),('tok-omar','omar')");
  const created=await call('POST','/handovers','ahmed','1111',{equipment:'مضخة',title:'فحص',receiver:'salim'});
  assert.deepEqual(sent.map(m=>m.token),['tok-salim'],'new handover goes to the receiver only');
  assert.equal(sent[0].notification.title,'تسليم عمل جديد','system-displayed so it arrives while the app is closed');
  assert.equal(sent[0].android.notification.channel_id,'androidplus_alerts_v2');
  assert.equal(sent[0].data.type,'handover.new');assert.equal(sent[0].data.handoverId,String(created.json.handover.id));
  sent.length=0;await call('POST',`/handovers/${created.json.handover.id}/accept`,'salim','2222',{});
  assert.deepEqual(sent.map(m=>m.token),['tok-ahmed'],'acceptance goes back to the sender only');
  const src=fs.readFileSync(workerPath,'utf8');
  assert.match(src,/WHERE lower\(user_name\) IN/);
  assert.match(src,/notify\(row, "handover\.new", \[row\.receiver\]\)/);
  assert.match(src,/startsWith\("handover\."\)\?\{notification:\{channel_id/);
  assert.match(src,/withOpenRef\(env,await maintenanceNotification\(env,after,"maintenance\.completed"(?:,\{title:x\.notify_title,crew:x\.notify_crew\})?\),"work_order",id\)/);
  const r=await call('POST','/maintenance/work-orders','ahmed','1111',{description:'صيانة'});assert.equal(r.status,201);
  const ref=DB.raw.prepare('SELECT token,entity_type,entity_id FROM notification_refs').get();
  assert.equal(ref.entity_type,'work_order');assert.equal(ref.entity_id,String(r.json.workOrder.id));
  const open=await call('GET',`/notifications/ref/${ref.token}`,'omar','3333');assert.deepEqual([open.json.type,open.json.id],['work_order',String(r.json.workOrder.id)]);
});
test('3-hour reminder is sent once by the cron',async()=>{
  const {w,env,call,DB}=await setup();
  const r=await call('POST','/handovers','ahmed','1111',{equipment:'مضخة',title:'فحص',receiver:'salim'});
  DB.raw.prepare('UPDATE shift_handovers SET created_at=? WHERE id=?').run(new Date(Date.now()-4*3600e3).toISOString(),r.json.handover.id);
  env.UPDATE_MANIFEST_URL='https://invalid.local/v.json';
  const waits=[];await w.default.scheduled({},env,{waitUntil:p=>waits.push(p)});await Promise.all(waits);
  assert.ok(DB.raw.prepare('SELECT reminded_at FROM shift_handovers').get().reminded_at);
  assert.equal(DB.raw.prepare("SELECT COUNT(*) n FROM shift_handover_events WHERE action='reminder'").get().n,1);
  const again=[];await w.default.scheduled({},env,{waitUntil:p=>again.push(p)});await Promise.all(again);
  assert.equal(DB.raw.prepare("SELECT COUNT(*) n FROM shift_handover_events WHERE action='reminder'").get().n,1);
});
test('app: handover card, tab, details, deep links and version 1.0.94',()=>{
  const root=path.resolve(__dirname,'..');
  const app=require('./_app_source.cjs')();
  const gradle=fs.readFileSync(path.join(root,'app/build.gradle.kts'),'utf8');
  assert.match(gradle,/versionCode = (?:9[456789]|(?:10[0-9]|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9]))))/);assert.match(gradle,/versionName = "1\.0\.(?:9[456789]|(?:10[0-9]|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9]))))"/);
  assert.match(app,/handoverSection=\{[\s\S]{0,160}HandoverHomeSection\(/);
  assert.match(app,/6 -> HandoversTab\(handovers,username,isAdmin,text,onOpenHandover\)/);
  assert.match(app,/listOf\(0 to tabTitles\[0\],6 to/,'handovers tab sits next to Logs');
  assert.match(app,/HandoverDetailsDialog\(h, handoverEvents/);
  assert.match(app,/if\(items\.any\{ doneState\[it\.optString\("id"\)\]!=true \}\) closeDialog=true/,'closing with open points asks for a reason per point');
  assert.match(app,/type\.startsWith\("handover\."\) -> intent\?\.getStringExtra\("handoverId"\)/);
  assert.match(app,/if \(!requestNotificationOpen\(intent\)\) requestMaintenanceAlert\(intent\)/,'old maintenance notices still show the summary dialog');
  assert.match(app,/Api\.request\("\/notifications\/ref\/\$\{request\.ref\}"/);
  assert.match(app,/val s = session \?: return@LaunchedEffect/,'notification taps wait for sign-in');
  assert.match(app,/if \(savedInstanceState == null\) handleNotificationIntent\(intent\)/,'rotation does not reopen the last notification');
});
test('v1.0.100: employee → admin is blocked; admin → employee is allowed',async()=>{
  const {call}=await setup();
  let r=await call('POST','/handovers','ahmed','1111',{title:'x',receiver:'admin'});assert.equal(r.status,403);
  r=await call('POST','/handovers','admin','admin-pass',{title:'x',receiver:'ahmed'});assert.equal(r.status,201,JSON.stringify(r.json));
});
test('v1.0.101: admin records maintenance work under the chosen employee; employees cannot',async()=>{
  const {call,DB}=await setup();
  const mk=(id,emp)=>({operationId:id,type:'maintenance_create',eventAt:new Date().toISOString(),payload:{entry:{workType:'عمل صيانة',pump:'A',workStatus:'Completed',employee:emp,usedParts:[]}}});
  let r=await call('POST','/offline/operations','admin','admin-pass',mk('m-admin-1','Salim'));assert.equal(r.status,200,JSON.stringify(r.json));
  let row=DB.raw.prepare("SELECT data FROM maintenance_entries WHERE entry_key='offline-m-admin-1'").get();const d=JSON.parse(row.data);
  assert.equal(d.employee,'salim');assert.equal(d.createdBy,'salim');assert.equal(d.recordedBy,'admin');
  r=await call('POST','/offline/operations','ahmed','1111',mk('m-ahmed-1','salim'));assert.equal(r.status,200,JSON.stringify(r.json));
  row=DB.raw.prepare("SELECT data FROM maintenance_entries WHERE entry_key='offline-m-ahmed-1'").get();assert.equal(JSON.parse(row.data).employee,'ahmed');
});

test('v1.0.103: work report, duration, sender edit, expiry',async()=>{
  const {w,call,DB}=await setup();
  let r=await call('POST','/handovers','ahmed','1111',{receiver:'salim',works:[{text:'فحص المضخة A',time:new Date(Date.now()-3600e3).toISOString()},{text:'تنظيف الفلاتر',time:new Date(Date.now()-7200e3).toISOString()}],durationHours:8});
  assert.equal(r.status,201,JSON.stringify(r.json));
  let h=r.json.handover;
  assert.equal(h.kind,'report');assert.equal(h.items.length,0);assert.equal(h.works.length,2);assert.equal(h.works[0].text,'تنظيف الفلاتر','sorted by time');assert.equal(h.durationHours,8);
  assert.ok(Math.abs(Date.parse(h.expiresAt)-Date.parse(h.createdAt)-8*3600e3)<5000);
  r=await call('POST',`/handovers/${h.id}/complete`,'salim','2222',{items:[],comment:''});assert.equal(r.json.handover.status,'completed');
  r=await call('POST','/handovers','ahmed','1111',{receiver:'salim',items:[{text:'أ',urgent:false},{text:'ب',urgent:true}]});
  h=r.json.handover;assert.equal(h.priority,'urgent');assert.equal(h.durationHours,12);
  r=await call('POST',`/handovers/${h.id}/progress`,'salim','2222',{items:[{id:'p1',done:true}]});assert.equal(r.status,200);
  r=await call('POST',`/handovers/${h.id}/edit`,'salim','2222',{items:[]});assert.equal(r.status,403,'receiver cannot edit');
  r=await call('POST',`/handovers/${h.id}/edit`,'ahmed','1111',{items:[{id:'p2',text:'ب معدّلة'},{text:'ج'}],durationHours:24});
  assert.equal(r.status,200,JSON.stringify(r.json));h=r.json.handover;
  assert.deepEqual(h.items.map(i=>i.text),['أ','ب معدّلة','ج'],'done item kept (locked), others updated, new appended');
  assert.equal(h.items[0].done,true);assert.equal(h.items[2].isNew,true);assert.equal(h.items[2].id,'p3');assert.equal(h.durationHours,24);
  DB.raw.prepare("UPDATE shift_handovers SET expires_at=? WHERE id=?").run(new Date(Date.now()-1000).toISOString(),h.id);
  r=await call('POST',`/handovers/${h.id}/complete`,'salim','2222',{items:[]});assert.equal(r.status,409);
  r=await call('GET','/handovers','ahmed','1111');assert.equal(r.json.handovers.find(x=>x.id===h.id).status,'expired');
  assert.equal(await w.expireHandovers({DB}),1);
  assert.equal(DB.raw.prepare("SELECT status FROM shift_handovers WHERE id=?").get(h.id).status,'expired');
});
test('v1.0.104: legacy registeredEmployees (with PINs) never leaves the server and is scrubbed from backups',async()=>{
  const {call,DB}=await setup();
  DB.raw.prepare("INSERT OR REPLACE INTO store(key,data,updated_at) VALUES('maintenance',?,?)").run(JSON.stringify({registeredEmployees:{old:'1234'},pumps:[]}),new Date().toISOString());
  DB.raw.prepare("INSERT INTO backups(type,data,updated_at) VALUES('maintenance',?,?)").run(JSON.stringify({registeredEmployees:{old:'1234'}}),new Date().toISOString());
  const r=await call('GET','/maintenance','ahmed','1111');
  assert.equal(r.status,200,JSON.stringify(r.json));
  assert.ok(!JSON.stringify(r.json).includes('registeredEmployees'),'not sent to phones');
});
test('v1.0.105: session tokens — login issues token, token works, sliding, revoke on password change/delete/admin, legacy still accepted',async()=>{
  const {w,env,call,DB}=await setup();
  const raw=async(method,p,headers,body)=>{const waits=[];const res=await w.default.fetch(new Request('https://x'+p,{method,headers:{'Content-Type':'application/json',...headers},body:body?JSON.stringify(body):undefined}),env,{waitUntil:x=>waits.push(x)});await Promise.all(waits);return{status:res.status,json:await res.json().catch(()=>({}))}};
  // دخول جديد يعيد رمزًا
  let r=await raw('POST','/login',{},{userName:'ahmed',secret:'1111',device:'test'});
  assert.equal(r.status,200);const tok=r.json.session.token;assert.ok(tok&&tok.length>=40);
  assert.ok(!DB.raw.prepare("SELECT 1 FROM auth_sessions WHERE token_hash=?").get(tok),'raw token never stored');
  r=await raw('GET','/handovers',{'X-App-Token':tok});assert.equal(r.status,200,JSON.stringify(r.json));
  // تحويل كلمة مرور محفوظة إلى رمز (هاتف قديم)
  r=await call('POST','/auth/session','salim','2222',{device:'old phone'});assert.equal(r.status,200);const tok2=r.json.token;assert.equal(r.json.user.userName,'salim');
  r=await raw('GET','/handovers',{'X-App-Token':tok2});assert.equal(r.status,200);
  // رمز خاطئ → session_expired
  r=await raw('GET','/handovers',{'X-App-Token':'nope'});assert.equal(r.status,401);assert.equal(r.json.code,'session_expired');
  // الطريقة القديمة ما زالت مقبولة
  r=await call('GET','/handovers','ahmed','1111');assert.equal(r.status,200);
  // المشرف يرى عدد الأجهزة
  r=await call('GET','/users','admin','admin-pass');assert.equal(r.json.users.find(u=>u.userName==='ahmed').sessions,1);
  // تغيير كلمة المرور يُخرج الحساب
  r=await call('PUT','/users/update','admin','admin-pass',{originalUserName:'ahmed',user:{userName:'ahmed',secret:'9999'}});assert.equal(r.status,200);assert.equal(r.json.sessionsRevoked,1);
  r=await raw('GET','/handovers',{'X-App-Token':tok});assert.equal(r.status,401);
  // نفس كلمة المرور (تعديل القسم فقط) لا يُخرج
  r=await call('PUT','/users/update','admin','admin-pass',{originalUserName:'salim',user:{userName:'salim',secret:'2222',section:'both'}});assert.equal(r.json.sessionsRevoked,0);
  r=await raw('GET','/handovers',{'X-App-Token':tok2});assert.equal(r.status,200);
  // المشرف: خروج من كل الأجهزة
  r=await call('POST','/users/sessions/revoke','admin','admin-pass',{userName:'salim'});assert.equal(r.json.revoked,1);
  r=await raw('GET','/handovers',{'X-App-Token':tok2});assert.equal(r.status,401);
  // انتهاء الصلاحية
  r=await raw('POST','/login',{},{userName:'omar',secret:'3333'});const tok3=r.json.session.token;
  DB.raw.prepare("UPDATE auth_sessions SET expires_at=? WHERE lower(user_name)='omar'").run(new Date(Date.now()-1000).toISOString());
  r=await raw('GET','/handovers',{'X-App-Token':tok3});assert.equal(r.status,401);
  // تسجيل الخروج يحذف الرمز
  r=await raw('POST','/login',{},{userName:'omar',secret:'3333'});const tok4=r.json.session.token;
  r=await raw('POST','/auth/logout',{'X-App-Token':tok4});assert.equal(r.status,200);
  r=await raw('GET','/handovers',{'X-App-Token':tok4});assert.equal(r.status,401);
  // LEGACY_AUTH=off يوقف الطريقة القديمة
  env.LEGACY_AUTH='off';r=await call('GET','/handovers','salim','2222');assert.equal(r.status,401);delete env.LEGACY_AUTH;
});
test('v1.0.107: delta sync — only changed maintenance rows, deletions and inventory changes since cursor',async()=>{
  const {call}=await setup();
  const mk=(id)=>({operationId:id,type:'maintenance_create',eventAt:new Date().toISOString(),payload:{entry:{workType:'عمل صيانة',pump:'A',workStatus:'Completed',usedParts:[]}}});
  for(const id of ['d1','d2']){const r=await call('POST','/offline/operations','ahmed','1111',mk(id));assert.equal(r.status,200,JSON.stringify(r.json))}
  let r=await call('GET','/maintenance','ahmed','1111');assert.equal(r.status,200);
  const cursor=r.json.cursor;assert.ok(cursor);assert.equal(r.json.data.maintenanceLog.length,2);assert.ok(!r.json.delta);
  await new Promise(res=>setTimeout(res,20));
  // التغييرات بعد cursor: سجل جديد + حذف سجل
  r=await call('POST','/offline/operations','ahmed','1111',mk('d3'));assert.equal(r.status,200);
  r=await call('DELETE','/maintenance/entries','ahmed','1111',{entryKey:'offline-d1'});assert.equal(r.status,200,JSON.stringify(r.json));
  // cursor متأخر 5 ثوانٍ، فنستخدم وقتًا بعد إنشاء d1/d2 مباشرة
  const since=new Date(Date.now()-10).toISOString();
  r=await call('GET','/maintenance?since='+encodeURIComponent(new Date(Date.now()-1000).toISOString()),'ahmed','1111');
  assert.equal(r.json.delta,true);assert.ok(r.json.data.maintenanceLog.some(x=>x._entryKey==='offline-d3'));
  assert.ok(r.json.deletedKeys.includes('offline-d1'));assert.ok(r.json.data.maintenanceLog.length<=3);
  // since قديم جدًا → كامل
  r=await call('GET','/maintenance?since='+encodeURIComponent(new Date(Date.now()-40*864e5).toISOString()),'ahmed','1111');assert.ok(!r.json.delta);
  // الأصناف
  r=await call('POST','/inventory/items','admin','admin-pass',{item:{name_ar:'فلتر',qty:3}});
  r=await call('GET','/inventory/items','ahmed','1111');assert.ok(r.json.cursor);const n=r.json.items.length;assert.ok(n>=1);
  const t0=new Date(Date.now()-1000).toISOString();
  r=await call('GET','/inventory/items?since='+encodeURIComponent(t0),'ahmed','1111');assert.equal(r.json.delta,true);assert.ok(r.json.items.length>=1);
  const id=r.json.items[0].id;
  r=await call('DELETE','/inventory/items','admin','admin-pass',{itemId:id});assert.equal(r.status,200,JSON.stringify(r.json));
  r=await call('GET','/inventory/items?since='+encodeURIComponent(t0),'ahmed','1111');assert.ok(r.json.removedIds.includes(id));
  r=await call('GET','/inventory/items?since='+encodeURIComponent(new Date(Date.now()+30000).toISOString()),'ahmed','1111');assert.equal(r.json.items.length,0);
});
test('v1.0.108: error log — grouped by fingerprint, admin-only listing, fixed/reopened',async()=>{
  const {call}=await setup();
  const rep=(over={})=>({kind:'crash',section:'maintenance',message:'NullPointerException: x',stack:'at a.b(C.kt:1)\nat d.e(F.kt:2)',device:'Samsung A54',appVersion:'1.0.108',...over});
  let r=await call('POST','/errors','ahmed','1111',{reports:[rep(),rep()]});assert.equal(r.status,200,JSON.stringify(r.json));assert.equal(r.json.newIssues,1);
  r=await call('POST','/errors','salim','2222',{reports:[rep({device:'Pixel 7'})]});assert.equal(r.json.newIssues,0,'same issue → no new notification');
  r=await call('GET','/errors','ahmed','1111');assert.equal(r.status,403,'employees cannot read the log');
  r=await call('GET','/errors','admin','admin-pass');assert.equal(r.status,200);
  assert.equal(r.json.errors.length,1);const e=r.json.errors[0];
  assert.equal(e.count,3);assert.deepEqual(e.users.sort(),['ahmed','salim']);assert.ok(e.devices.includes('Pixel 7'));assert.equal(r.json.summary.open,1);
  r=await call('POST',`/errors/${e.fingerprint}/fixed`,'admin','admin-pass',{});assert.equal(r.status,200);
  r=await call('GET','/errors','admin','admin-pass');assert.equal(r.json.errors[0].status,'fixed');assert.equal(r.json.summary.open,0);
  r=await call('POST','/errors','ahmed','1111',{reports:[rep()]});assert.equal(r.json.newIssues,1,'fixed issue came back');
  r=await call('GET','/errors','admin','admin-pass');assert.equal(r.json.errors[0].status,'open');assert.equal(r.json.errors[0].reopened,true);
  r=await call('POST','/errors','ahmed','1111',{reports:[rep({message:'Other failure',stack:''})]});assert.equal(r.json.newIssues,1);
  r=await call('POST','/errors','ahmed','1111',{reports:Array.from({length:30},(_,i)=>rep({message:'m'+i}))});assert.equal(r.json.accepted,20);
});
