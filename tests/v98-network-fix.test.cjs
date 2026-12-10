// v1.0.98: التطبيق لا يظن نفسه «دون اتصال» بسبب رفض من الخادم أو غياب علامة VALIDATED، وحذف المستخدمين يعمل بجلسة المشرف.
const test=require('node:test'),assert=require('node:assert/strict'),path=require('node:path'),fs=require('node:fs'),os=require('node:os'),{pathToFileURL}=require('node:url');
const {DatabaseSync}=require('node:sqlite');
const root=path.resolve(__dirname,'..');
const app=require('./_app_source.cjs')();
const workerPath=process.env.WORKER_PATH||path.join(root,'deployment','inventory-worker-v1.0.114-crew-roles.js');
function d1(){const db=new DatabaseSync(':memory:');const norm=a=>a.map(v=>v===undefined?null:(typeof v==='boolean'?(v?1:0):v));
 const stmt=(sql,args=[])=>({bind:(...a)=>stmt(sql,a),async first(){const r=db.prepare(sql).get(...norm(args));return r?{...r}:null},async all(){return{results:db.prepare(sql).all(...norm(args)).map(r=>({...r}))}},async run(){const r=db.prepare(sql).run(...norm(args));return{meta:{changes:Number(r.changes),last_row_id:Number(r.lastInsertRowid)}}},_exec(){const p=db.prepare(sql);return /^\s*(SELECT|WITH)/i.test(sql)?{results:p.all(...norm(args)).map(r=>({...r}))}:(r=>({meta:{changes:Number(r.changes),last_row_id:Number(r.lastInsertRowid)}}))(p.run(...norm(args)))}});
 return{raw:db,prepare:sql=>stmt(sql),async batch(list){db.exec('BEGIN');try{const o=list.map(s=>s._exec());db.exec('COMMIT');return o}catch(e){db.exec('ROLLBACK');throw e}}}}
test('admin manages accounts with the normal app session (no X-Admin headers)',async()=>{
 const tmp=path.join(os.tmpdir(),`w98-${Date.now()}.mjs`);fs.copyFileSync(workerPath,tmp);const w=await import(pathToFileURL(tmp).href);
 const env={DB:d1(),PEPPER:'p',ADMIN_INITIAL_SECRET:'admin-pass'};
 const call=async(method,p,user,secret,body)=>{const res=await w.default.fetch(new Request('https://x'+p,{method,headers:{'Content-Type':'application/json','X-App-User':user,'X-App-Secret':secret},body:body?JSON.stringify(body):undefined}),env,{waitUntil(){}});return{status:res.status,json:await res.json().catch(()=>({}))}};
 await call('GET','/users','admin','admin-pass');
 assert.equal((await call('POST','/users/add','admin','admin-pass',{user:{userName:'salim',secret:'2222'}})).status,201);
 assert.equal((await call('DELETE','/users/delete','salim','2222',{userName:'admin'})).status,403);
 assert.equal((await call('POST','/users/add','salim','2222',{user:{userName:'x',secret:'1'}})).status,403,'non-admins still refused');
 assert.equal((await call('DELETE','/users/delete','admin','admin-pass',{userName:'salim'})).status,200);
});
test('server rejections are not treated as being offline',()=>{
 assert.match(app,/if \(e is ApiHttpException\) return false/);
 assert.match(app,/!capabilities\.hasCapability\(NetworkCapabilities\.NET_CAPABILITY_CAPTIVE_PORTAL\)/);
 assert.doesNotMatch(app.slice(app.indexOf('private fun hasValidatedInternet'),app.indexOf('private object DataCache')),/NET_CAPABILITY_VALIDATED\)\s*\n?\s*\} catch/);
});
test('banner clears on any server reply, reloads when the network returns, and refresh never moves the user',()=>{
 assert.match(app,/LaunchedEffect\(serverReachableTick\.intValue\) \{ if \(serverReachableTick\.intValue > 0\) offlineNotice = false \}/);
 assert.match(app,/registerDefaultNetworkCallback\(callback\)/);
 assert.match(app,/force = true, navigate = false\)/);
 const g=fs.readFileSync(path.join(root,'app/build.gradle.kts'),'utf8');assert.match(g,/versionCode = (?:9[89]|(?:10[0-9]|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9]))))/);assert.match(g,/versionName = "1\.0\.(?:9[89]|(?:10[0-9]|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9]))))"/);
});
