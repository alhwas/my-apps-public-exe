// 1.0.130: رابط موقع بدل HTML وPDF — يشغّل الـ Worker فعليًا على SQLite محلي.
const test=require('node:test'),assert=require('node:assert/strict'),path=require('node:path'),fs=require('node:fs'),os=require('node:os'),{pathToFileURL}=require('node:url');
const {DatabaseSync}=require('node:sqlite');
const workerPath=process.env.WORKER_PATH||path.resolve(__dirname,'..','deployment','inventory-worker-v1.0.114-crew-roles.js');
const load=async()=>{const tmp=path.join(os.tmpdir(),`w130-${Date.now()}-${Math.random()}.mjs`);fs.copyFileSync(workerPath,tmp);return import(pathToFileURL(tmp).href)};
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
test('رابط https يُحفظ ويُرجع في GET وPOST',async()=>{
  const {call}=await setup();
  const created=await call('POST','/announcements','admin','admin-pass',{announcement:{title:'إعلان رابط',message:'نص',link:'https://example.com/a?x=1'}});
  assert.equal(created.status,201,JSON.stringify(created.json));
  assert.equal(created.json.announcement.link,'https://example.com/a?x=1');
  const list=await call('GET','/announcements?limit=100','admin','admin-pass');
  const found=list.json.announcements.find(a=>a.id===created.json.announcement.id);
  assert.ok(found);
  assert.equal(found.link,'https://example.com/a?x=1');
});
test('رابط http مقبول والحفظ بدون رابط يعطي سلسلة فارغة',async()=>{
  const {call}=await setup();
  const withHttp=await call('POST','/announcements','admin','admin-pass',{announcement:{title:'http',message:'نص',link:'http://example.com'}});
  assert.equal(withHttp.status,201,JSON.stringify(withHttp.json));
  assert.equal(withHttp.json.announcement.link,'http://example.com');
  const without=await call('POST','/announcements','admin','admin-pass',{announcement:{title:'بدون رابط',message:'نص'}});
  assert.equal(without.status,201,JSON.stringify(without.json));
  assert.equal(without.json.announcement.link,'');
});
test('رابط غير صالح يُرفض، وPUT يعدّل الرابط',async()=>{
  const {call}=await setup();
  const bad=await call('POST','/announcements','admin','admin-pass',{announcement:{title:'سيء',message:'نص',link:'javascript:alert(1)'}});
  assert.equal(bad.status,400,JSON.stringify(bad.json));
  const created=await call('POST','/announcements','admin','admin-pass',{announcement:{title:'للتعديل',message:'نص',link:'https://old.example'}});
  const id=created.json.announcement.id;
  const upd=await call('PUT','/announcements','admin','admin-pass',{announcement:{id,link:'https://new.example/x'}});
  assert.equal(upd.status,200,JSON.stringify(upd.json));
  const list=await call('GET','/announcements?limit=100','admin','admin-pass');
  const found=list.json.announcements.find(a=>a.id===id);
  assert.ok(found);
  assert.equal(found.link,'https://new.example/x');
});

// مراجعة: بدون رفع رقم المخطط لا يُنفَّذ ALTER TABLE على قاعدة D1 الحالية، فيفشل إنشاء الإعلان وتعديله بخطأ "no column named link".
test('schema version bumped so the link column migration runs on existing databases', () => {
  const fs = require('fs'); const path = require('path');
  for (const f of ['inventory-worker-v1.0.114-crew-roles.js', 'inventory-worker-v1.0.115-crew-roles.js']) {
    const w = fs.readFileSync(path.resolve(__dirname, '..', 'deployment', f), 'utf8');
    require('node:assert').match(w, /const SCHEMA_VERSION = "schema-(?:5\.9-announcement-link|6\.0-link-modes|6\.1-shift-codes|6\.2-viewer-accounts|6\.3-checklists)"/);
  }
});
