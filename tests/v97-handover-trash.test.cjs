// v1.0.97: التسليم لطرفيه والمشرف فقط؛ الحذف من المُسلِّم أو المشرف إلى سلة 30 يومًا يديرها المشرف.
const test=require('node:test'),assert=require('node:assert/strict'),path=require('node:path'),fs=require('node:fs'),os=require('node:os'),{pathToFileURL}=require('node:url');
const {DatabaseSync}=require('node:sqlite');
const root=path.resolve(__dirname,'..');
const workerPath=process.env.WORKER_PATH||path.join(root,'deployment','inventory-worker-v1.0.114-crew-roles.js');
const load=async()=>{const tmp=path.join(os.tmpdir(),`w97-${Date.now()}-${Math.random()}.mjs`);fs.copyFileSync(workerPath,tmp);return import(pathToFileURL(tmp).href)};
function d1(){const db=new DatabaseSync(':memory:');const norm=a=>a.map(v=>v===undefined?null:(typeof v==='boolean'?(v?1:0):v));
 const stmt=(sql,args=[])=>({bind:(...a)=>stmt(sql,a),async first(){const r=db.prepare(sql).get(...norm(args));return r?{...r}:null},async all(){return{results:db.prepare(sql).all(...norm(args)).map(r=>({...r}))}},async run(){const r=db.prepare(sql).run(...norm(args));return{meta:{changes:Number(r.changes),last_row_id:Number(r.lastInsertRowid)}}},_exec(){const p=db.prepare(sql);return /^\s*(SELECT|WITH)/i.test(sql)?{results:p.all(...norm(args)).map(r=>({...r}))}:(r=>({meta:{changes:Number(r.changes),last_row_id:Number(r.lastInsertRowid)}}))(p.run(...norm(args)))}});
 return{raw:db,prepare:sql=>stmt(sql),async batch(list){db.exec('BEGIN');try{const o=list.map(s=>s._exec());db.exec('COMMIT');return o}catch(e){db.exec('ROLLBACK');throw e}}}}
async function setup(){const w=await load();const DB=d1();const env={DB,PEPPER:'p',ADMIN_INITIAL_SECRET:'admin-pass',UPDATE_MANIFEST_URL:'https://invalid.local/v.json'};
 const call=async(method,p,user,secret,body)=>{const h={'Content-Type':'application/json','X-App-User':user,'X-App-Secret':secret,'X-Admin-User':user,'X-Admin-Secret':secret};const waits=[];const res=await w.default.fetch(new Request('https://x'+p,{method,headers:h,body:body?JSON.stringify(body):undefined}),env,{waitUntil:p=>waits.push(p)});await Promise.all(waits);return{status:res.status,json:await res.json().catch(()=>({}))}};
 await call('GET','/users','admin','admin-pass');
 for(const [u,s] of [['ahmed','1111'],['salim','2222'],['omar','3333']]) await call('POST','/users/add','admin','admin-pass',{user:{userName:u,secret:s}});
 const c=await call('POST','/handovers','ahmed','1111',{receiver:'salim',title:'مهام نهاية الشفت',items:['أ','ب']});
 return{w,env,DB,call,id:c.json.handover.id}}
test('only the two parties and the admin can see a handover',async()=>{
 const {call,id}=await setup();
 assert.equal((await call('GET','/handovers','omar','3333')).json.handovers.length,0);
 assert.equal((await call('GET',`/handovers/${id}`,'omar','3333')).status,403);
 assert.equal((await call('GET','/handovers','salim','2222')).json.handovers.length,1);
 assert.equal((await call('GET','/handovers','admin','admin-pass')).json.handovers.length,1);
});
test('sender deletes into the trash, receiver cannot; admin restores or purges',async()=>{
 const {call,id,DB}=await setup();
 assert.equal((await call('POST',`/handovers/${id}/delete`,'salim','2222',{})).status,403,'receiver cannot delete');
 let r=await call('POST',`/handovers/${id}/delete`,'ahmed','1111',{});assert.ok(r.json.handover.deletedAt);
 assert.equal((await call('GET','/handovers','salim','2222')).json.handovers.length,0,'gone for everyone');
 assert.equal((await call('POST',`/handovers/${id}/accept`,'salim','2222',{})).status,410);
 assert.equal((await call('GET','/handovers/trash','ahmed','1111')).status,403,'trash is admin-only');
 r=await call('GET','/handovers/trash','admin','admin-pass');assert.equal(r.json.handovers.length,1);assert.ok(r.json.handovers[0].purgeAt);assert.equal(r.json.handovers[0].deletedBy,'ahmed');
 r=await call('POST',`/handovers/${id}/restore`,'admin','admin-pass',{});assert.equal(r.json.handover.deletedAt,'');
 assert.equal((await call('GET','/handovers','salim','2222')).json.handovers.length,1,'restored');
 await call('POST',`/handovers/${id}/delete`,'admin','admin-pass',{});
 r=await call('POST',`/handovers/${id}/purge`,'admin','admin-pass',{});assert.equal(r.json.purged,true);
 assert.equal(DB.raw.prepare('SELECT COUNT(*) n FROM shift_handovers').get().n,0);
});
test('deleting from the offline queue works and repeats are harmless',async()=>{
 const {call,id}=await setup();
 const op={operationId:'op-del',type:'handover_action',eventAt:'2026-11-28T19:00:00Z',payload:{id,action:'delete',body:{}}};
 assert.equal((await call('POST','/offline/operations','ahmed','1111',op)).status,200);
 assert.equal((await call('POST','/offline/operations','ahmed','1111',{...op,operationId:'op-del-2'})).status,200);
});
test('trash older than 30 days is purged by the cron',async()=>{
 const {w,env,call,id,DB}=await setup();
 await call('POST',`/handovers/${id}/delete`,'ahmed','1111',{});
 DB.raw.prepare('UPDATE shift_handovers SET deleted_at=?').run(new Date(Date.now()-31*24*3600e3).toISOString());
 const waits=[];await w.default.scheduled({},env,{waitUntil:p=>waits.push(p)});await Promise.all(waits);
 assert.equal(DB.raw.prepare('SELECT COUNT(*) n FROM shift_handovers').get().n,0);
});
test('app: delete for sender/admin, trash in admin settings, version 1.0.97',()=>{
 const app=require('./_app_source.cjs')();
 const gradle=fs.readFileSync(path.join(root,'app/build.gradle.kts'),'utf8');
 assert.match(gradle,/versionCode = (?:9[789]|(?:10[0-9]|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9]))))/);assert.match(gradle,/versionName = "1\.0\.(?:9[789]|(?:10[0-9]|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9]))))"/);
 assert.match(app,/@Composable private fun HandoverTrashScreen\(/);
 assert.match(app,/"handover_trash" -> if\(session\?\.admin==true\)/);
 assert.match(app,/text\("سلة محذوفات التسليمات","Handover trash"\)/);
 assert.match(app,/val canDelete=isSender \|\| session\.admin/);
});
