// 1.0.138: حرف الشفت (A–D) في حساب المستخدم — على SQLite محلي.
const test=require('node:test'),assert=require('node:assert/strict'),path=require('node:path'),fs=require('node:fs'),os=require('node:os'),{pathToFileURL}=require('node:url');
const {DatabaseSync}=require('node:sqlite');
const workerPath=process.env.WORKER_PATH||path.resolve(__dirname,'..','deployment','inventory-worker-v1.0.114-crew-roles.js');
const load=async()=>{const tmp=path.join(os.tmpdir(),`w138-${Date.now()}-${Math.random()}.mjs`);fs.copyFileSync(workerPath,tmp);return import(pathToFileURL(tmp).href)};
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
  globalThis.fetch=async(url)=>{if(String(url).includes('oauth2'))return new Response(JSON.stringify({access_token:'t',expires_in:3600}));return new Response('{}')};
  const call=async(method,p,user,secret,body)=>{const h={'Content-Type':'application/json'};if(user){h['X-App-User']=user;h['X-App-Secret']=secret;h['X-Admin-User']=user;h['X-Admin-Secret']=secret}
    const waits=[];const res=await w.default.fetch(new Request('https://x'+p,{method,headers:h,body:body?JSON.stringify(body):undefined}),env,{waitUntil:p=>waits.push(p)});await Promise.all(waits);return{status:res.status,json:await res.json().catch(()=>({}))}};
  await call('GET','/users','admin','admin-pass');
  const r=await call('POST','/users/add','admin','admin-pass',{user:{userName:'ahmed',secret:'1111'},adminAuth:{userName:'admin',secret:'admin-pass'}});assert.equal(r.status,201);
  return{w,env,DB,call};
}

const A={userName:'admin',secret:'admin-pass'};
test('حرف الشفت يُحفظ ويُعاد في /users، ويُحافظ عليه عند التعديل',async()=>{
  const {call}=await setup();
  let r=await call('POST','/users/add','admin','admin-pass',{user:{userName:'salem',secret:'1111',jobTitle:'Mud man',shiftCode:'b'},adminAuth:A});
  assert.equal(r.status,201,JSON.stringify(r.json));
  let u=(await call('GET','/users','admin','admin-pass')).json.users.find(x=>x.userName==='salem');
  assert.equal(u.shift_code,'B');
  r=await call('PUT','/users/update','admin','admin-pass',{originalUserName:'salem',user:{userName:'salem',secret:'',section:'both',jobTitle:'Mud man'},adminAuth:A});
  assert.equal(r.status,200,JSON.stringify(r.json));
  u=(await call('GET','/users','admin','admin-pass')).json.users.find(x=>x.userName==='salem');
  assert.equal(u.shift_code,'B','حقل غير مُرسل يبقى كما هو (تطبيقات أقدم)');
  r=await call('PUT','/users/update','admin','admin-pass',{originalUserName:'salem',user:{userName:'salem',secret:'',section:'both',jobTitle:'Mud man',shiftCode:''},adminAuth:A});
  u=(await call('GET','/users','admin','admin-pass')).json.users.find(x=>x.userName==='salem');
  assert.equal(u.shift_code,'');
});
test('حرف غير صالح يُرفض',async()=>{
  const {call}=await setup();
  const r=await call('POST','/users/add','admin','admin-pass',{user:{userName:'ali',secret:'1111',shiftCode:'E'},adminAuth:A});
  assert.equal(r.status,400);
});
test('schema 6.1',()=>{const fs=require('fs'),path=require('path');const w=fs.readFileSync(path.join(__dirname,'..','deployment/inventory-worker-v1.0.115-crew-roles.js'),'utf8');assert.match(w,/schema-6\.(?:1-shift-codes|2-viewer-accounts|3-checklists)/);assert.match(w,/ADD COLUMN shift_code/)});
// التطبيق: الحساب يرسل الحرف، الرئيسية تعرض «دورتي»، السجل يُختم، والإعدادات فيها تاريخ البداية.
test('app wiring for hitch rotation',()=>{
  const fs=require('fs'),path=require('path');const d=path.join(__dirname,'..','app/src/main/java/com/athir/androidplus');const r=f=>fs.readFileSync(path.join(d,f),'utf8');
  const sr=r('ShiftRotation.kt');
  assert.match(sr,/RotationBlock\(at\(0, 14\), at\(0, 20\), RotationPhase\.ARRIVAL\)/);
  assert.match(sr,/RotationBlock\(at\(7, 6\), at\(7, 14\), RotationPhase\.DAY\)/);
  assert.match(sr,/RotationBlock\(at\(7, 20\), at\(8, 6\), RotationPhase\.NIGHT\)/);
  assert.match(sr,/RotationBlock\(at\(13, 18\), at\(14, 5, 30\), RotationPhase\.NIGHT\)/);
  assert.match(sr,/ZoneId\.of\("Asia\/Muscat"\)/);
  const m=r('MainActivity.kt');assert.equal((m.match(/\.put\("shiftCode",code\)/g)||[]).length,2);assert.match(m,/rotationBadge=\{ ShiftRotationTopBadge\(/);assert.match(m,/\.put\("codes", JSONObject\(codes\)\)/);
  const h=r('HomeUi.kt');assert.match(h,/rotationBadge\(\)\n\s*TopIconButton\(if\(soundEnabled\)/);assert.doesNotMatch(h,/rotationSection\(\)/);{const su=r('ScheduleUi.kt');assert.match(su,/fun ShiftScheduleDialog\(/);assert.match(su,/fun RibbonCalendar\(/)}
  const mu=r('MaintenanceUi.kt');assert.match(mu,/out\.put\("shiftCode",code\)\.put\("shiftPhase",ph\.key\)/);assert.match(mu,/RecordShiftTag\(entry\.raw\)/);assert.match(mu,/\.put\("rotationAnchor",rotationAnchorText\.trim\(\)\)/);
  assert.match(fs.readFileSync(path.join(__dirname,'..','app/build.gradle.kts'),'utf8'),/versionName = "1\.0\.1(?:38|39|4[0-9]|5[0-9]|[6-9][0-9])"/);
});
// منطق الدورة نفسه مكرر هنا بـ JS للتحقق من السيناريو (A ليل الآن، يغادر الأحد 6 ديسمبر 5:30).
test('rotation scenario around 2026-12-06',()=>{
  const anchor=Date.UTC(2026,10,22),D=86400000,codes='ABCD';
  const at=(s,d,h,m=0)=>s+d*D+h*3600000+m*60000;
  function status(c,t){const base=anchor+7*D*codes.indexOf(c);const diff=Math.floor((t-base)/D);const s=base+28*D*Math.floor(diff/28);
    if(t<at(s,0,10)||t>=at(s,14,5,30))return'LEAVE';const b=[[at(s,0,14),at(s,0,20),'ARRIVAL']];for(let i=1;i<=6;i++)b.push([at(s,i,6),at(s,i,18),'DAY']);
    b.push([at(s,7,6),at(s,7,14),'DAY'],[at(s,7,20),at(s,8,6),'NIGHT']);for(let i=8;i<=12;i++)b.push([at(s,i,18),at(s,i+1,6),'NIGHT']);b.push([at(s,13,18),at(s,14,5,30),'NIGHT']);
    return (b.find(x=>t>=x[0]&&t<x[1])||[,,'REST'])[2]}
  const T=(d,h,m=0)=>Date.UTC(2026,11,d,h,m);
  assert.equal(status('A',T(3,19)),'NIGHT');assert.equal(status('B',T(3,10)),'DAY');
  assert.equal(status('A',T(6,5,0)),'NIGHT');assert.equal(status('A',T(6,5,45)),'LEAVE');
  assert.equal(status('C',T(6,15)),'ARRIVAL');assert.equal(status('B',T(6,21)),'NIGHT');assert.equal(status('C',T(7,7)),'DAY');
  assert.equal(status('A',T(20,15)),'ARRIVAL');
});
