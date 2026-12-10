// 1.0.132: طريقة عرض الرابط + معاينة الموقع + حفظ إعدادات الإعلان — على SQLite محلي.
const test=require('node:test'),assert=require('node:assert/strict'),path=require('node:path'),fs=require('node:fs'),os=require('node:os'),{pathToFileURL}=require('node:url');
const {DatabaseSync}=require('node:sqlite');
const workerPath=process.env.WORKER_PATH||path.resolve(__dirname,'..','deployment','inventory-worker-v1.0.114-crew-roles.js');
const load=async()=>{const tmp=path.join(os.tmpdir(),`w132-${Date.now()}-${Math.random()}.mjs`);fs.copyFileSync(workerPath,tmp);return import(pathToFileURL(tmp).href)};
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

const page=`<html><head><title>عنوان احتياطي</title><meta property="og:title" content="وزارة الصحة &amp; التوعية"><meta content="/img/cover.jpg" property="og:image"></head><body>x</body></html>`;
function mockSite(env){const prev=globalThis.fetch;globalThis.fetch=async(url,init)=>{const u=String(url);if(u.startsWith('https://site.example'))return new Response(page,{headers:{'content-type':'text/html; charset=utf-8'}});if(u.startsWith('https://slow.example'))throw new Error('timeout');return prev(url,init)}}
test('الحفظ يجلب عنوان الموقع وصورته ويحفظ طريقة العرض والإعدادات',async()=>{
  const {call,env}=await setup();mockSite(env);
  const c=await call('POST','/announcements','admin','admin-pass',{announcement:{title:'إعلان',message:'نص',link:'https://site.example/page',linkMode:'direct',subtype:'operation',pinned:true,autoMode:'manual',shortText:'مختصر',expiresAt:'2027-01-01'}});
  assert.equal(c.status,201,JSON.stringify(c.json));
  const a=c.json.announcement;
  assert.equal(a.linkMode,'direct');assert.equal(a.linkTitle,'وزارة الصحة & التوعية');assert.equal(a.linkImage,'https://site.example/img/cover.jpg');
  const list=await call('GET','/announcements?limit=100','admin','admin-pass');
  const f=list.json.announcements.find(x=>x.id===a.id);
  assert.equal(f.subtype,'operation');assert.equal(f.pinned,true);assert.equal(f.shortText,'مختصر');assert.equal(f.expiresAt,'2027-01-01');assert.equal(f.linkMode,'direct');
});
test('رابط وحده يكفي ويأخذ عنوان الموقع، والافتراضي معاينة',async()=>{
  const {call,env}=await setup();mockSite(env);
  const c=await call('POST','/announcements','admin','admin-pass',{announcement:{title:'',message:'',link:'https://site.example/'}});
  assert.equal(c.status,201,JSON.stringify(c.json));
  assert.equal(c.json.announcement.title,'وزارة الصحة & التوعية');assert.equal(c.json.announcement.linkMode,'preview');
  const s=await call('POST','/announcements','admin','admin-pass',{announcement:{title:'',message:'',link:'https://slow.example/a'}});
  assert.equal(s.status,201,JSON.stringify(s.json));assert.equal(s.json.announcement.title,'slow.example');assert.equal(s.json.announcement.linkImage,'');
});
test('طريقة عرض غير صالحة تُرفض، وPUT يحافظ على الإعدادات ويعيد جلب المعاينة عند تغيير الرابط',async()=>{
  const {call,env}=await setup();mockSite(env);
  const bad=await call('POST','/announcements','admin','admin-pass',{announcement:{title:'x',link:'https://site.example',linkMode:'popup'}});
  assert.equal(bad.status,400);
  const c=await call('POST','/announcements','admin','admin-pass',{announcement:{title:'x',link:'https://slow.example',linkMode:'external',pinned:true}});
  const id=c.json.announcement.id;assert.equal(c.json.announcement.linkTitle,'');
  const u=await call('PUT','/announcements','admin','admin-pass',{announcement:{id,link:'https://site.example/n'}});
  assert.equal(u.status,200,JSON.stringify(u.json));
  assert.equal(u.json.announcement.linkMode,'external');assert.equal(u.json.announcement.pinned,true);assert.equal(u.json.announcement.linkTitle,'وزارة الصحة & التوعية');
  const u2=await call('PUT','/announcements','admin','admin-pass',{announcement:{id,linkMode:'preview'}});
  assert.equal(u2.status,200,JSON.stringify(u2.json));assert.equal(u2.json.announcement.linkMode,'preview');
});
test('قاعدة قديمة بلا عمود options_json تُرقّى',async()=>{
  const w=await load();const DB=d1();const env={DB,PEPPER:'test-pepper',ADMIN_INITIAL_SECRET:'admin-pass'};
  DB.raw.exec("CREATE TABLE announcements(id INTEGER PRIMARY KEY AUTOINCREMENT,title TEXT NOT NULL,message TEXT NOT NULL DEFAULT '',image_url TEXT NOT NULL DEFAULT '',link TEXT NOT NULL DEFAULT '',category TEXT NOT NULL DEFAULT 'general',related_type TEXT NOT NULL DEFAULT '',related_id TEXT NOT NULL DEFAULT '',enabled INTEGER NOT NULL DEFAULT 1,notify_users INTEGER NOT NULL DEFAULT 0,sound_enabled INTEGER NOT NULL DEFAULT 0,sort_order INTEGER NOT NULL DEFAULT 0,created_by TEXT NOT NULL DEFAULT '',created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,updated_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP)");
  DB.raw.exec("INSERT INTO announcements(title) VALUES('قديم')");
  globalThis.fetch=async()=>new Response('{}');
  const call=async(method,p,body)=>{const h={'Content-Type':'application/json','X-App-User':'admin','X-App-Secret':'admin-pass','X-Admin-User':'admin','X-Admin-Secret':'admin-pass'};const waits=[];const res=await w.default.fetch(new Request('https://x'+p,{method,headers:h,body:body?JSON.stringify(body):undefined}),env,{waitUntil:p=>waits.push(p)});await Promise.all(waits);return{status:res.status,json:await res.json().catch(()=>({}))}};
  await call('GET','/users');
  const c=await call('POST','/announcements',{announcement:{title:'بعد الترقية',linkMode:'direct'}});
  assert.equal(c.status,201,JSON.stringify(c.json));assert.equal(c.json.announcement.linkMode,'direct');
  const list=await call('GET','/announcements?limit=100');
  const old=list.json.announcements.find(a=>a.title==='قديم');assert.ok(old);assert.equal(old.linkMode,'preview');
});
// تطبيق: المحرر يرسل linkMode، والبطاقة والتفاصيل تفتح حسب الطريقة.
test('app wiring for link modes',()=>{
  const dir=path.resolve(__dirname,'..','app/src/main/java/com/athir/androidplus');const r=f=>fs.readFileSync(path.join(dir,f),'utf8');
  const lp=r('LinkPreviewUi.kt');assert.match(lp,/fun LinkModePicker\(/);assert.match(lp,/fun AnnouncementWebPage\(/);assert.match(lp,/fun AnnouncementLinkPreview\(/);
  assert.match(r('SettingsUi.kt'),/LinkModePicker\(linkMode\)/);
  assert.match(r('MainActivity.kt'),/\.put\("linkMode",linkMode\)/);
  const h=r('HomeUi.kt');assert.match(h,/linkMode=="external"\)openLinkExternally/);assert.match(h,/AnnouncementLinkPreview\(item\)/);
  assert.match(fs.readFileSync(path.resolve(__dirname,'..','app/build.gradle.kts'),'utf8'),/versionName = "1\.0\.(?:13[2-9]|1[4-9][0-9])"/);
});
test('1.0.133: in-app web page has no top bar',()=>{const lp=fs.readFileSync(path.resolve(__dirname,'..','app/src/main/java/com/athir/androidplus/LinkPreviewUi.kt'),'utf8');assert.doesNotMatch(lp,/Color\(0xFF0B5A3B\), LinkSectionColor/);assert.match(lp,/windowInsetsTopHeight\(WindowInsets\.statusBars\)/);assert.match(lp,/BackHandler/)});
