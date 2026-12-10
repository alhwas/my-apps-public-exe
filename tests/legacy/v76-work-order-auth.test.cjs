const assert = require('node:assert/strict');
const fs = require('node:fs');

(async () => {
  const worker = await import('../worker-inventory.js');
  const { canManageWorkOrder, workOrderActorName } = worker;
  const order = { id: 19, created_by: 'maint-tech' };

  assert.equal(canManageWorkOrder({ ok: true, userName: 'maint-tech', isAdmin: false }, order), true,
    'the authenticated creator can edit their order');
  assert.equal(canManageWorkOrder({ ok: true, userName: 'admin', isAdmin: true }, order), true,
    'an authenticated admin can edit any order');
  assert.equal(canManageWorkOrder({ ok: true, userName: 'other-tech', isAdmin: false }, order), false,
    'another employee cannot edit the order');
  assert.equal(canManageWorkOrder({ ok: false, userName: 'maint-tech', isAdmin: false }, order), false,
    'an unauthenticated identity cannot claim ownership');
  assert.equal(canManageWorkOrder({ ok: true, userName: 'maint-tech', isAdmin: false }, { created_by: '' }), false,
    'legacy orders without a recorded creator are admin-only');

  assert.equal(workOrderActorName({ ok: true, userName: 'real-tech' }), 'real-tech');
  assert.equal(workOrderActorName({ ok: false, userName: 'forged-tech' }), '',
    'unverified identities cannot author comments');

  const source = fs.readFileSync('worker-inventory.js', 'utf8');
  const create = source.slice(source.indexOf('if (path === "/maintenance/work-orders" && request.method === "POST")'),
    source.indexOf('if (path.startsWith("/maintenance/work-orders/") && request.method === "PATCH")'));
  assert.match(create, /workOrderActorName\(actor\)/);
  assert.match(create, /actorName,x\.description/);
  assert.doesNotMatch(create, /x\.created_by/,
    'new creator identity comes from authentication, not submitted JSON');

  const patch = source.slice(source.indexOf('if (path.startsWith("/maintenance/work-orders/") && request.method === "PATCH")'),
    source.indexOf('if (path === "/maintenance/audit"'));
  assert.match(patch, /if\(!canManageWorkOrder\(actor,before\)\)[\s\S]*?return json\([^\n]*,403\)/,
    'PATCH rejects unauthorized editors before update');
  assert.match(patch, /audit\(env,'maintenance_work_order',id,'update',actorName/,
    'audit attribution uses the authenticated actor');

  const comments = source.slice(source.indexOf('if (path.startsWith("/maintenance/work-orders/") && path.endsWith("/comments") && request.method === "POST")'),
    source.indexOf('if (path === "/reports/maintenance/summary"'));
  assert.match(comments, /workOrderActorName\(actor\)/);
  assert.match(comments, /bind\(id,comment,actorName\)/,
    'comment author stored on server is the authenticated account');
  assert.doesNotMatch(comments, /body\.userName/,
    'client-submitted username is not trusted for comments');

  for (const name of ['inventory-worker-fcm.js', 'deployment/worker-2-announcements.js']) {
    const copy = fs.readFileSync(name, 'utf8');
    assert.match(copy, /export function canManageWorkOrder/);
    assert.match(copy, /if\(!canManageWorkOrder\(actor,before\)\)/);
    assert.match(copy, /bind\(id,comment,actorName\)/);
  }
  console.log('PASS v1.0.76 work-order auth: creator/admin allowed; other/unauthenticated staff denied; create ownership and comment authorship use authenticated identity.');
})().catch(error => { console.error(error); process.exitCode = 1; });
