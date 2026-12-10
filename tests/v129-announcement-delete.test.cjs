// 1.0.129: حذف الإعلان حقيقي — يشغّل الـ Worker فعليًا على SQLite محلي.
const test=require('node:test'),assert=require('node:assert/strict'),path=require('node:path'),fs=require('node:fs'),os=require('node:os'),{pathToFileURL}=require('node:url');
const {DatabaseSync}=require('node:sqlite');
const workerPath=process.env.WORKER_PATH||path.resolve(__dirname,'..','deployment','inventory-worker-v1.0.114-crew-roles.js');
const load=async()=>{const tmp=path.join(os.tmpdir(),`w129-${Date.now()}-${Math.random()}.mjs`);fs.copyFileSync(workerPath,tmp);return import(pathToFileURL(tmp).href)};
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
const ann={title:'إعلان اختبار',message:'نص الاختبار'};
test('DELETE /announcements يمسح الصف نهائيًا ويُبقي القائمة نظيفة',async()=>{
  const {call,DB}=await setup();
  const created=await call('POST','/announcements','admin','admin-pass',{announcement:ann});
  assert.equal(created.status,201,JSON.stringify(created.json));
  const id=created.json.announcement.id;assert.ok(id>0);
  const del=await call('DELETE','/announcements','admin','admin-pass',{id});
  assert.equal(del.status,200,JSON.stringify(del.json));
  assert.equal(del.json.status,'success');
  assert.equal(del.json.deletedId,id);
  const row=await DB.raw.prepare('SELECT * FROM announcements WHERE id=?').get(id);
  assert.equal(row,undefined,'الصف ما زال موجودًا في قاعدة البيانات');
  const list=await call('GET','/announcements?limit=100','admin','admin-pass');
  assert.ok(!list.json.announcements.some(a=>a.id===id),'الإعلان المحذوف ما زال في القائمة');
  const again=await call('DELETE','/announcements','admin','admin-pass',{id});
  assert.equal(again.status,404,'حذف إعلان غير موجود يجب أن يرجع 404');
});
test('غير الأدمن لا يستطيع الحذف، والباقي (POST/PUT/GET) يعمل',async()=>{
  const {call}=await setup();
  const created=await call('POST','/announcements','admin','admin-pass',{announcement:ann});
  const id=created.json.announcement.id;
  const forbidden=await call('DELETE','/announcements','ahmed','1111',{id});
  assert.equal(forbidden.status,403);
  const upd=await call('PUT','/announcements','admin','admin-pass',{announcement:{id,enabled:false}});
  assert.equal(upd.status,200,JSON.stringify(upd.json));
  const list=await call('GET','/announcements?limit=100','admin','admin-pass');
  assert.ok(list.json.announcements.some(a=>a.id===id),'التعديل/الإيقاف لم يعد يعمل');
  const del=await call('DELETE','/announcements','admin','admin-pass',{id});
  assert.equal(del.status,200);
});
