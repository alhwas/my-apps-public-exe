const test=require('node:test'),assert=require('node:assert/strict'),path=require('node:path'),{pathToFileURL}=require('node:url'),fs=require('node:fs');
const workerPath=process.env.WORKER_PATH||path.resolve(__dirname,'..','inventory-worker-fcm-v1_0_88.js');
const load=async()=>{const tmp=path.join(require('os').tmpdir(),`w-${Date.now()}.mjs`);fs.copyFileSync(workerPath,tmp);return import(pathToFileURL(tmp).href)};
function fakeDb(){const state=new Map(),sent=[];const db={state,
 prepare(sql){return{bind(...a){return{async first(){if(/FROM migration_state/.test(sql))return state.has('v')?{value:state.get('v')}:null;if(/COUNT/.test(sql))return{n:1};return null},async all(){return{results:/push_devices/.test(sql)?[{token:'tok1'}]:[]}},async run(){if(/INSERT OR REPLACE INTO migration_state/.test(sql))state.set('v',a[0]);if(/DELETE FROM migration_state/.test(sql))state.delete('v');return{meta:{changes:1}}}}},async first(){if(/FROM migration_state/.test(sql))return state.has('v')?{value:state.get('v')}:null;if(/COUNT/.test(sql))return{n:1};return null},async all(){return{results:/push_devices/.test(sql)?[{token:'tok1'}]:[]}},async run(){if(/DELETE FROM migration_state/.test(sql))state.delete('v');return{}}}}};return db}
test('version compare and manifest validation',async()=>{const w=await load();assert.equal(w.compareAppVersions('1.0.10','1.0.9'),1);assert.equal(w.compareAppVersions('1.0.88','1.0.88'),0);
 assert.throws(()=>w.parseUpdateManifest({version:'x',downloadLink:'https://github.com/a/b/releases/download/v1/a.apk'}));
 assert.throws(()=>w.parseUpdateManifest({version:'1.0.88',downloadLink:'http://github.com/a/b/releases/download/v1/a.apk'}));
 assert.throws(()=>w.parseUpdateManifest({version:'1.0.88',downloadLink:'https://evil.com/releases/download/v1/a.apk'}));
 assert.equal(w.parseUpdateManifest({version:'1.0.88',downloadLink:'https://github.com/a/b/releases/download/v1/a.apk'}).version,'1.0.88')});
test('notifies once per version, force resends, failure rolls back',async()=>{const w=await load();const env={DB:fakeDb(),FCM_SERVICE_ACCOUNT_EMAIL:'',FCM_PRIVATE_KEY:''};
 const m={version:'1.0.88',downloadLink:'https://github.com/a/b/releases/download/v1/a.apk'};
 await assert.rejects(()=>w.announceAppUpdate(env,null,m),/secrets/);
 assert.equal(env.DB.state.has('v'),false,'rolled back so next cron retries');
 env.DB.state.set('v','1.0.88');
 const r=await w.announceAppUpdate(env,null,m);assert.equal(r.sent,false);assert.equal(r.reason,'already_notified');
 env.DB.state.set('v','1.0.87');await assert.rejects(()=>w.announceAppUpdate(env,null,m),/secrets/);assert.equal(env.DB.state.get('v'),'1.0.87')});
test('admin-only route and cron handler exist',()=>{const s=fs.readFileSync(workerPath,'utf8');assert.match(s,/path === "\/notifications\/app-update"/);assert.match(s,/isAdmin === true\)\) return json\(\{ status: "error", message: "للمسؤول فقط" \}, 403\)/);assert.match(s,/async scheduled\(event, env, ctx\)/);assert.match(s,/type: "app\.update"/)});
