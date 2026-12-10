// 1.0.105: رمز جلسة بدل كلمة المرور مع كل طلب؛ تحويل صامت للهواتف المسجّلة؛ إلغاء الجلسات.
const test=require('node:test'),assert=require('node:assert/strict'),path=require('node:path'),fs=require('node:fs');
const root=path.resolve(__dirname,'..');
const app=require('./_app_source.cjs')();
const worker=fs.readFileSync(path.join(root,'deployment/inventory-worker-v1.0.114-crew-roles.js'),'utf8');
const gradle=fs.readFileSync(path.join(root,'app/build.gradle.kts'),'utf8');
test('version 1.0.105',()=>{assert.match(gradle,/versionCode = (?:10[5-9]|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9])))/);assert.match(gradle,/versionName = "1\.0\.(?:10[5-9]|(?:11[0-9]|(?:12[0-9]|1[3-9][0-9])))"/)});
test('requests send X-App-Token when a session token exists, never the password',()=>{
  assert.match(app,/if \(session\.usesToken\) setRequestProperty\("X-App-Token", session\.secret\.removePrefix\(SESSION_TOKEN_PREFIX\)\)/);
  assert.equal((app.match(/setRequestProperty\("X-App-Secret"/g)||[]).length,1,'only inside applySessionAuth');
  assert.doesNotMatch(app,/put\("secret",session!!\.secret\)/,'admin bodies no longer carry the secret');
});
test('login stores the token, not the password',()=>{
  assert.match(app,/val sessionToken=response\.optJSONObject\("session"\)\?\.optString\("token"\)/);
  assert.match(app,/if\(sessionToken\.isNotBlank\(\)\) SESSION_TOKEN_PREFIX\+sessionToken else secret/);
});
test('silent upgrade for phones that are already signed in',()=>{
  assert.match(app,/Api\.request\("\/auth\/session", "POST"/);
  assert.match(app,/prefs\.edit\(\)\.putString\("secret", upgraded\.secret\)\.apply\(\)/);
});
test('expired/revoked session returns to sign-in without losing offline work',()=>{
  assert.match(app,/result\.optString\("code"\) == "session_expired"/);
  assert.match(app,/LaunchedEffect\(sessionExpiredTick\.intValue\)/);
  assert.match(app,/"\/users\/sessions\/revoke"/);
});
test('server: hashed tokens, 30-day sliding, revoke on password change, legacy switch',()=>{
  assert.match(worker,/SESSION_TTL_MS = 30 \* 24 \* 60 \* 60 \* 1000/);
  assert.match(worker,/token_hash TEXT PRIMARY KEY/);
  assert.match(worker,/if \(passwordChanged\) revoked = await revokeSessions\(env, oldName\)/);
  assert.match(worker,/cleanName\(env\.LEGACY_AUTH\) === "off"/);
});
