// v1.0.95: التسليم بدون إنترنت يُرسل لاحقًا عبر /offline/operations دون تكرار، ولا توجد خانة معدة.
const test=require('node:test'),assert=require('node:assert/strict'),path=require('node:path'),fs=require('node:fs'),os=require('node:os'),{pathToFileURL}=require('node:url');
const {DatabaseSync}=require('node:sqlite');
const root=path.resolve(__dirname,'..');
const workerPath=process.env.WORKER_PATH||path.join(root,'deployment','inventory-worker-v1.0.114-crew-roles.js');
const load=async()=>{const tmp=path.join(os.tmpdir(),`w95-${Date.now()}-${Math.random()}.mjs`);fs.copyFileSync(workerPath,tmp);return import(pathToFileURL(tmp).href)};
function d1(){const db=new DatabaseSync(':memory:');const norm=a=>a.map(v=>v===undefined?null:(typeof v==='boolean'?(v?1:0):v));
 const stmt=(sql,args=[])=>({bind:(...a)=>stmt(sql,a),async first(){const r=db.prepare(sql).get(...norm(args));return r?{...r}:null},async all(){return{results:db.prepare(sql).all(...norm(args)).map(r=>({...r}))}},async run(){const r=db.prepare(sql).run(...norm(args));return{meta:{changes:Number(r.changes),last_row_id:Number(r.lastInsertRowid)}}},_exec(){const p=db.prepare(sql);return /^\s*(SELECT|WITH)/i.test(sql)?{results:p.all(...norm(args)).map(r=>({...r}))}:(r=>({meta:{changes:Number(r.changes),last_row_id:Number(r.lastInsertRowid)}}))(p.run(...norm(args)))}});
 return{raw:db,prepare:sql=>stmt(sql),async batch(list){db.exec('BEGIN');try{const o=list.map(s=>s._exec());db.exec('COMMIT');return o}catch(e){db.exec('ROLLBACK');throw e}}}}
async function setup(){const w=await load();const DB=d1();const env={DB,PEPPER:'p',ADMIN_INITIAL_SECRET:'admin-pass'};
 const call=async(method,p,user,secret,body)=>{const h={'Content-Type':'application/json','X-App-User':user,'X-App-Secret':secret,'X-Admin-User':user,'X-Admin-Secret':secret};const waits=[];const res=await w.default.fetch(new Request('https://x'+p,{method,headers:h,body:body?JSON.stringify(body):undefined}),env,{waitUntil:p=>waits.push(p)});await Promise.all(waits);return{status:res.status,json:await res.json().catch(()=>({}))}};
 await call('GET','/users','admin','admin-pass');
 for(const [u,s] of [['ahmed','1111'],['salim','2222']]) await call('POST','/users/add','admin','admin-pass',{user:{userName:u,secret:s}});
 return{call,DB}}
test('queued create is applied once even when the phone resends it',async()=>{
 const {call,DB}=await setup();
 const op={operationId:'op-create-1',type:'handover_create',eventAt:'2026-11-28T18:00:00.000Z',payload:{handover:{receiver:'salim',title:'تشييك نهاية الشفت',items:['فحص الضغط','تنظيف الفلتر']}}};
 let r=await call('POST','/offline/operations','ahmed','1111',op);assert.equal(r.status,200,JSON.stringify(r.json));assert.equal(r.json.handover.clientId,'op-create-1');assert.equal(r.json.handover.equipment,'');
 r=await call('POST','/offline/operations','ahmed','1111',op);assert.equal(r.json.duplicate,true);
 assert.equal(DB.raw.prepare('SELECT COUNT(*) n FROM shift_handovers').get().n,1);
 const id=r.json.handover.id;
 const accept={operationId:'op-accept-1',type:'handover_action',eventAt:'2026-11-28T18:05:00.000Z',payload:{id,action:'accept',body:{}}};
 r=await call('POST','/offline/operations','salim','2222',accept);assert.equal(r.json.handover.status,'in_progress');
 r=await call('POST','/offline/operations','salim','2222',accept);assert.equal(r.json.duplicate,true);
 r=await call('POST','/offline/operations','salim','2222',{operationId:'op-accept-2',type:'handover_action',eventAt:'x',payload:{id,action:'accept',body:{}}});assert.equal(r.status,200,'accepting again is harmless');
 r=await call('POST','/offline/operations','salim','2222',{operationId:'op-done',type:'handover_action',eventAt:'2026-11-28T18:30:00.000Z',payload:{id,action:'complete',body:{items:[{id:'p1',done:true},{id:'p2',done:true}],comment:'تم'}}});
 assert.equal(r.json.handover.status,'completed');
 r=await call('POST','/offline/operations','salim','2222',{operationId:'op-done-2',type:'handover_action',eventAt:'x',payload:{id,action:'return',body:{reason:'x'}}});
 assert.equal(r.status,409,'a real conflict is reported so the card shows the orange dot');
});
test('handover needs only tasks: no equipment field required',async()=>{
 const {call}=await setup();
 const r=await call('POST','/handovers','ahmed','1111',{receiver:'salim',title:'مهام نهاية الشفت'});assert.equal(r.status,201);
 const bad=await call('POST','/handovers','ahmed','1111',{receiver:'salim'});assert.equal(bad.status,400);
});
test('app: offline-first handover with SVG clock and no equipment field',()=>{
 const app=require('./_app_source.cjs')();
 const gradle=fs.readFileSync(path.join(root,'app/build.gradle.kts'),'utf8');
 assert.match(gradle,/versionCode = (?:9[56789]|(?:10[0-9]|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9]))))/);assert.match(gradle,/versionName = "1\.0\.(?:9[56789]|(?:10[0-9]|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9]))))"/);
 assert.match(app,/queueHandoverOp\("handover_create"/);
 assert.match(app,/queueHandoverOp\("handover_action"/);
 assert.match(app,/private fun mergePendingHandovers\(/);
 assert.match(app,/@Composable private fun HandoverClockGlyph\(/);
 assert.match(app,/text\("تسليم مهام العمل","Handed-over tasks"\)/);
 assert.doesNotMatch(app.slice(app.indexOf('private fun HandoverCreateDialog')),/المعدة أو مكان العمل/);
 const action=app.slice(app.indexOf('fun handoverAction('),app.indexOf('fun createHandover('));
 assert.doesNotMatch(action,/Api\.request/,'actions never wait on the network');
});
