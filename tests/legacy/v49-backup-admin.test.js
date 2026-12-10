// Regression checks for authenticated admin-only access to sensitive inventory backups.
// The tested helper is extracted verbatim from the Worker source; route checks ensure each
// live backup handler applies the authorization before reading or writing backup data.
const fs = require('fs');
const vm = require('vm');
const assert = require('assert');
const source = fs.readFileSync('deployment/worker-2-announcements.js', 'utf8');
const helper = source.match(/function hasAdminRole\(request\) \{[\s\S]*?\n\}/);
assert(helper, 'Worker has the backup role check');
const sandbox = {};
vm.createContext(sandbox);
vm.runInContext(`${helper[0]}; globalThis.hasAdminRole = hasAdminRole;`, sandbox);
const isAdmin = sandbox.hasAdminRole;
assert.strictEqual(isAdmin({__who:{userName:'worker1',isAdmin:false}}), false, 'authenticated employee is not admin');
assert.strictEqual(isAdmin({__who:{userName:'admin',isAdmin:true}}), true, 'authenticated admin role is accepted');
assert.strictEqual(isAdmin({__who:{userName:'admin',isAdmin:false}}), false, 'username alone cannot grant admin');
assert.strictEqual(isAdmin({__who:{userName:'worker1',isAdmin:1}}), false, 'role must be the authenticated boolean set by Worker');
assert.strictEqual(isAdmin({}), false, 'missing identity is denied, including monitor mode');
function routeBlock(start, next) {
  const i = source.indexOf(start);
  assert(i >= 0, `route exists: ${start}`);
  const j = source.indexOf(next, i + start.length);
  assert(j > i, `route ends before ${next}`);
  return source.slice(i,j);
}
const getRoute = routeBlock('if (path === "/backup" && request.method === "GET") {','if (path === "/backup" && ["PUT", "POST"].includes(request.method)) {');
const writeRoute = routeBlock('if (path === "/backup" && ["PUT", "POST"].includes(request.method)) {','if (path === "/inventory" && request.method === "GET") {');
for (const [label, route, before] of [
  ['GET',getRoute,'const stored = await getStore(env, "backup")'],
  ['PUT/POST',writeRoute,'const data = body.data || body']
]) {
  const guard = 'if (!hasAdminRole(request)) return json({ status: "error", message: "Unauthorized: Admin required" }, 403);';
  assert(route.includes(guard), `${label} rejects non-admin with 403`);
  assert(route.indexOf(guard) < route.indexOf(before), `${label} checks role before backup access`);
}
assert(writeRoute.includes('["PUT", "POST"].includes(request.method)'), 'both existing write methods remain protected');
assert(getRoute.includes('SELECT data, updated_at FROM backups'), 'admin GET retains prior backup recovery behavior');
assert(writeRoute.includes('await setStore(env, "backup", fitted.data)'), 'admin write retains prior backup storage behavior');
assert(source.includes('version: "4.1.0"'), 'updated Worker health version is identifiable after deployment');
console.log('PASS: employee GET/PUT denied; admin role accepted; username-only and missing identity denied; backup data behavior retained.');
