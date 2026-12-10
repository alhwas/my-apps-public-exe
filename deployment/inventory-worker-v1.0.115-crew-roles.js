/* Athir partial movement: POST /inventory/movement {itemName|itemId|barcode, delta}. Quantity 0 stays active. */
/**
 * Athir Inventory Worker — D1 items, movements, minimum stock and barcode
 * Required binding: env.DB (D1)
 */

let initialized = false;
let legacyMigrationChecked = false;
const SCHEMA_VERSION = "schema-6.3-checklists"; // 1.0.172: users.account_role/perm_reports/perm_export (حساب المراقب). 1.0.138: users.shift_code (حرف دورة الهتش A–D). 1.0.132: options_json (طريقة عرض الرابط + معاينته + إعدادات الإعلان التي كانت تُفقد). 1.0.130: link

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Methods": "GET, POST, PUT, PATCH, DELETE, OPTIONS",
  "Access-Control-Allow-Headers": "Content-Type, Accept, X-App-User, X-App-Secret, X-App-Token, X-Admin-User, X-Admin-Secret, If-None-Match",
  "Access-Control-Expose-Headers": "ETag, X-Updated-At",
  "Access-Control-Max-Age": "86400"
};

const json = (data, status = 200, extra = {}) => new Response(JSON.stringify(data), {
  status,
  headers: { ...corsHeaders, "Content-Type": "application/json; charset=utf-8", ...extra }
});

const cleanName = value => String(value ?? "").trim();
// Work-order ownership must come from the persisted row and authenticated request, never request JSON.
export function workOrderActorName(actor) {
  return actor && actor.ok === true ? cleanName(actor.userName) : "";
}
export function canManageWorkOrder(actor, workOrder) {
  const userName = workOrderActorName(actor);
  if (!userName || !workOrder) return false;
  return actor.isAdmin === true || cleanName(workOrder.created_by).toLowerCase() === userName.toLowerCase();
}
// 1.0.147: تعديل سجل الصيانة يحدّث أمر العمل المرتبط به (workOrderNo). صاحب السجل — بنفس قاعدة
// mayManageMaintenanceRecord — يملك تعديل أمره المرتبط حتى لو أنشأه حساب آخر أو الترحيل القديم.
// القرار من الجلسة الموثّقة وبيانات السجل المخزّنة في القاعدة، لا من أي حقل في الطلب.
async function ownsLinkedMaintenanceLog(env, actor, workOrder) {
  const no = cleanName(workOrder && workOrder.work_order_no);
  if (!no || !workOrderActorName(actor)) return false;
  try {
    const rows = await env.DB.prepare("SELECT data FROM maintenance_entries WHERE json_valid(data) AND (json_extract(data,'$.workOrderNo')=? OR json_extract(data,'$.work_order_no')=?) LIMIT 5").bind(no, no).all();
    return (rows.results || []).some(r => { try { const item = JSON.parse(r.data); return mayManageMaintenanceRecord(actor, item) || sameUser(maintenanceRecordOwner(item), actor.userName); } catch (_) { return false; } });
  } catch (_) { return false; }
}
// Asset administration (edit / archive / restore) is admin-only. The decision uses the verified session
// (request.__who from authenticate), never admin flags or names found in the request JSON.
export function canManageAssets(actor) {
  return !!workOrderActorName(actor) && actor.isAdmin === true;
}
const ASSET_EDITABLE_FIELDS = ["name", "asset_type", "site", "serial_number", "barcode", "notes"];
const number = (value, fallback = 0) => Number.isFinite(Number(value)) ? Number(value) : fallback;
const nowIso = () => new Date().toISOString();
async function offlineRequestHash(op) {
  const raw = JSON.stringify({ type: cleanName(op.type), eventAt: cleanName(op.eventAt || op.event_at), payload: op.payload || {} });
  const digest = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(raw));
  return [...new Uint8Array(digest)].map(b => b.toString(16).padStart(2, "0")).join("");
}

async function ensureTables(env) {
  if (initialized) return;
  // مسار سريع: إذا كانت الجداول جاهزة مسبقاً نتخطى عشرات أوامر CREATE/ALTER (أكبر سبب لبطء أول استجابة بعد كل إعادة تشغيل للـ Worker)
  try {
    const flag = await env.DB.prepare("SELECT value FROM migration_state WHERE key='schema_version'").first();
    if (flag && flag.value === SCHEMA_VERSION) { initialized = true; return; }
  } catch (_) {}
  await env.DB.batch([
    env.DB.prepare(`CREATE TABLE IF NOT EXISTS store (
      key TEXT PRIMARY KEY, data TEXT NOT NULL, updated_at TEXT DEFAULT CURRENT_TIMESTAMP
    )`),
    env.DB.prepare(`CREATE TABLE IF NOT EXISTS users (
      userName TEXT PRIMARY KEY, secret TEXT NOT NULL, section TEXT DEFAULT 'both',
      isAdmin INTEGER DEFAULT 0, updated_at TEXT DEFAULT CURRENT_TIMESTAMP
    )`),
    env.DB.prepare(`CREATE TABLE IF NOT EXISTS inventory_items (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      name_ar TEXT NOT NULL UNIQUE,
      name_en TEXT DEFAULT '',
      barcode TEXT UNIQUE,
      quantity INTEGER NOT NULL DEFAULT 0,
      minimum_quantity INTEGER NOT NULL DEFAULT 0,
      image_url TEXT DEFAULT '',
      active INTEGER NOT NULL DEFAULT 1,
      updated_at TEXT DEFAULT CURRENT_TIMESTAMP
    )`),
    env.DB.prepare(`CREATE TABLE IF NOT EXISTS inventory_movements (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      item_id INTEGER NOT NULL,
      item_name TEXT NOT NULL,
      delta INTEGER NOT NULL,
      quantity_before INTEGER NOT NULL,
      quantity_after INTEGER NOT NULL,
      operation TEXT NOT NULL,
      user_name TEXT DEFAULT '',
      note TEXT DEFAULT '',
      created_at TEXT DEFAULT CURRENT_TIMESTAMP,
      event_at TEXT DEFAULT '',
      operation_id TEXT
    )`),
    env.DB.prepare(`CREATE INDEX IF NOT EXISTS idx_inventory_movements_item ON inventory_movements(item_id, created_at)`),
    env.DB.prepare(`CREATE INDEX IF NOT EXISTS idx_inventory_items_barcode ON inventory_items(barcode)`),
    env.DB.prepare(`CREATE TABLE IF NOT EXISTS maintenance_entries (
      entry_key TEXT PRIMARY KEY, data TEXT NOT NULL, ts INTEGER DEFAULT 0, updated_at TEXT DEFAULT CURRENT_TIMESTAMP
    )`),
    env.DB.prepare(`CREATE TABLE IF NOT EXISTS inventory_log (
      id INTEGER PRIMARY KEY AUTOINCREMENT, item TEXT NOT NULL, old_qty INTEGER,
      new_qty INTEGER, operation TEXT, user TEXT, ts INTEGER, date TEXT,
      created_at TEXT DEFAULT CURRENT_TIMESTAMP
    )`),
    env.DB.prepare(`CREATE TABLE IF NOT EXISTS backups (
      id INTEGER PRIMARY KEY AUTOINCREMENT, type TEXT NOT NULL, data TEXT NOT NULL,
      updated_at TEXT DEFAULT CURRENT_TIMESTAMP
    )`),
    env.DB.prepare(`CREATE TABLE IF NOT EXISTS app_visits (
      id INTEGER PRIMARY KEY AUTOINCREMENT, user_name TEXT NOT NULL,
      session_id TEXT NOT NULL UNIQUE, visited_at TEXT NOT NULL, visit_date TEXT NOT NULL,
      visit_hour INTEGER NOT NULL, created_at TEXT DEFAULT CURRENT_TIMESTAMP
    )`),
    env.DB.prepare(`CREATE INDEX IF NOT EXISTS idx_app_visits_user_date ON app_visits(user_name, visit_date)`)
  ]);
  await env.DB.batch([
    env.DB.prepare(`CREATE TABLE IF NOT EXISTS migration_state (key TEXT PRIMARY KEY, value TEXT NOT NULL, updated_at TEXT DEFAULT CURRENT_TIMESTAMP)`),
    env.DB.prepare(`CREATE TABLE IF NOT EXISTS maintenance_assets (
      id INTEGER PRIMARY KEY AUTOINCREMENT, asset_code TEXT NOT NULL UNIQUE, name TEXT NOT NULL,
      asset_type TEXT DEFAULT 'equipment', site TEXT DEFAULT '', serial_number TEXT DEFAULT '',
      barcode TEXT UNIQUE, status TEXT NOT NULL DEFAULT 'active', notes TEXT DEFAULT '',
      created_by TEXT DEFAULT '', created_at TEXT DEFAULT CURRENT_TIMESTAMP, updated_at TEXT DEFAULT CURRENT_TIMESTAMP
    )`),
    env.DB.prepare(`CREATE TABLE IF NOT EXISTS maintenance_work_orders (
      id INTEGER PRIMARY KEY AUTOINCREMENT, work_order_no TEXT NOT NULL UNIQUE, asset_id INTEGER,
      asset_code TEXT DEFAULT '', site TEXT DEFAULT '', problem_type TEXT DEFAULT '',
      priority TEXT NOT NULL DEFAULT 'medium', status TEXT NOT NULL DEFAULT 'open', assigned_to TEXT DEFAULT '',
      created_by TEXT DEFAULT '', description TEXT NOT NULL DEFAULT '', root_cause TEXT DEFAULT '',
      solution TEXT DEFAULT '', started_at TEXT, completed_at TEXT, approved_by TEXT DEFAULT '',
      source TEXT NOT NULL DEFAULT 'app', legacy_key TEXT UNIQUE, created_at TEXT DEFAULT CURRENT_TIMESTAMP,
      updated_at TEXT DEFAULT CURRENT_TIMESTAMP
    )`),
    env.DB.prepare(`CREATE TABLE IF NOT EXISTS maintenance_actions (
      id INTEGER PRIMARY KEY AUTOINCREMENT, work_order_id INTEGER NOT NULL,
      action_type TEXT NOT NULL DEFAULT 'note', details TEXT NOT NULL DEFAULT '', user_name TEXT DEFAULT '',
      created_at TEXT DEFAULT CURRENT_TIMESTAMP
    )`),
    env.DB.prepare(`CREATE TABLE IF NOT EXISTS maintenance_parts (
      id INTEGER PRIMARY KEY AUTOINCREMENT, work_order_id INTEGER NOT NULL, inventory_item_id INTEGER,
      item_name TEXT NOT NULL, quantity INTEGER NOT NULL DEFAULT 1, movement_id INTEGER,
      status TEXT NOT NULL DEFAULT 'reserved', created_by TEXT DEFAULT '', created_at TEXT DEFAULT CURRENT_TIMESTAMP
    )`),
    env.DB.prepare(`CREATE TABLE IF NOT EXISTS maintenance_schedules (
      id INTEGER PRIMARY KEY AUTOINCREMENT, asset_id INTEGER NOT NULL, title TEXT NOT NULL,
      interval_days INTEGER NOT NULL DEFAULT 30, last_completed_at TEXT, next_due_at TEXT,
      assigned_to TEXT DEFAULT '', active INTEGER NOT NULL DEFAULT 1, notes TEXT DEFAULT '',
      created_by TEXT DEFAULT '', created_at TEXT DEFAULT CURRENT_TIMESTAMP, updated_at TEXT DEFAULT CURRENT_TIMESTAMP
    )`),
    env.DB.prepare(`CREATE TABLE IF NOT EXISTS maintenance_attachments (
      id INTEGER PRIMARY KEY AUTOINCREMENT, work_order_id INTEGER NOT NULL, url TEXT NOT NULL,
      kind TEXT DEFAULT 'photo', caption TEXT DEFAULT '', created_by TEXT DEFAULT '', created_at TEXT DEFAULT CURRENT_TIMESTAMP
    )`),
    env.DB.prepare(`CREATE TABLE IF NOT EXISTS maintenance_comments (
      id INTEGER PRIMARY KEY AUTOINCREMENT, work_order_id INTEGER NOT NULL, comment TEXT NOT NULL,
      user_name TEXT DEFAULT '', created_at TEXT DEFAULT CURRENT_TIMESTAMP
    )`),
    env.DB.prepare(`CREATE TABLE IF NOT EXISTS audit_log (
      id INTEGER PRIMARY KEY AUTOINCREMENT, entity_type TEXT NOT NULL, entity_id TEXT NOT NULL,
      action TEXT NOT NULL, actor TEXT DEFAULT '', before_json TEXT, after_json TEXT,
      request_id TEXT DEFAULT '', created_at TEXT DEFAULT CURRENT_TIMESTAMP
    )`),
    env.DB.prepare(`CREATE TABLE IF NOT EXISTS announcements (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      title TEXT NOT NULL,
      message TEXT NOT NULL DEFAULT '',
      image_url TEXT NOT NULL DEFAULT '',
      link TEXT NOT NULL DEFAULT '',
      options_json TEXT NOT NULL DEFAULT '{}',
      category TEXT NOT NULL DEFAULT 'general',
      related_type TEXT NOT NULL DEFAULT '',
      related_id TEXT NOT NULL DEFAULT '',
      enabled INTEGER NOT NULL DEFAULT 1,
      notify_users INTEGER NOT NULL DEFAULT 0,
      sound_enabled INTEGER NOT NULL DEFAULT 0,
      sort_order INTEGER NOT NULL DEFAULT 0,
      created_by TEXT NOT NULL DEFAULT '',
      created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
      updated_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
    )`),
    env.DB.prepare(`CREATE INDEX IF NOT EXISTS idx_announcements_visibility ON announcements(enabled, updated_at DESC, id DESC)`),
    env.DB.prepare(`CREATE TABLE IF NOT EXISTS announcement_settings (
      setting_key TEXT PRIMARY KEY, setting_value TEXT NOT NULL DEFAULT '', updated_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
    )`),
    env.DB.prepare(`CREATE TABLE IF NOT EXISTS push_devices (
      token TEXT PRIMARY KEY, user_name TEXT NOT NULL, platform TEXT NOT NULL DEFAULT 'android',
      created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP, updated_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
    )`),
    env.DB.prepare("CREATE INDEX IF NOT EXISTS idx_push_devices_user ON push_devices(user_name)"),
    env.DB.prepare(`CREATE TABLE IF NOT EXISTS sync_queue (
      id INTEGER PRIMARY KEY AUTOINCREMENT, device_id TEXT NOT NULL, operation_id TEXT NOT NULL UNIQUE,
      entity_type TEXT NOT NULL, entity_id TEXT DEFAULT '', payload TEXT NOT NULL,
      status TEXT NOT NULL DEFAULT 'pending', attempts INTEGER NOT NULL DEFAULT 0,
      last_error TEXT DEFAULT '', created_at TEXT DEFAULT CURRENT_TIMESTAMP, processed_at TEXT
    )`),
    env.DB.prepare(`CREATE INDEX IF NOT EXISTS idx_work_orders_status ON maintenance_work_orders(status, priority, updated_at)`),
    env.DB.prepare(`CREATE INDEX IF NOT EXISTS idx_work_orders_asset ON maintenance_work_orders(asset_id, created_at)`),
    env.DB.prepare(`CREATE INDEX IF NOT EXISTS idx_work_orders_assignee ON maintenance_work_orders(assigned_to, status)`),
    env.DB.prepare(`CREATE INDEX IF NOT EXISTS idx_actions_work_order ON maintenance_actions(work_order_id, created_at)`),
    env.DB.prepare(`CREATE INDEX IF NOT EXISTS idx_parts_work_order ON maintenance_parts(work_order_id)`),
    env.DB.prepare(`CREATE INDEX IF NOT EXISTS idx_schedules_due ON maintenance_schedules(next_due_at, active)`),
    env.DB.prepare(`CREATE INDEX IF NOT EXISTS idx_audit_entity ON audit_log(entity_type, entity_id, created_at)`),
    env.DB.prepare(`CREATE INDEX IF NOT EXISTS idx_sync_queue_status ON sync_queue(status, created_at)`),
    env.DB.prepare(`CREATE TABLE IF NOT EXISTS shift_handovers (
      id INTEGER PRIMARY KEY AUTOINCREMENT, equipment TEXT NOT NULL DEFAULT '', asset_id INTEGER, asset_code TEXT DEFAULT '',
      title TEXT NOT NULL DEFAULT '', note TEXT NOT NULL DEFAULT '', priority TEXT NOT NULL DEFAULT 'normal',
      sender TEXT NOT NULL, receiver TEXT NOT NULL, status TEXT NOT NULL DEFAULT 'pending',
      items_json TEXT NOT NULL DEFAULT '[]', photos_before TEXT NOT NULL DEFAULT '[]', photos_after TEXT NOT NULL DEFAULT '[]',
      receiver_comment TEXT NOT NULL DEFAULT '', close_reason TEXT NOT NULL DEFAULT '',
      accepted_at TEXT, completed_at TEXT, acknowledged_at TEXT, reminded_at TEXT,
      created_at TEXT NOT NULL, updated_at TEXT NOT NULL
    )`),
    env.DB.prepare("CREATE INDEX IF NOT EXISTS idx_handovers_receiver ON shift_handovers(receiver, status)"),
    env.DB.prepare("CREATE INDEX IF NOT EXISTS idx_handovers_sender ON shift_handovers(sender, status)"),
    env.DB.prepare(`CREATE TABLE IF NOT EXISTS shift_handover_events (
      id INTEGER PRIMARY KEY AUTOINCREMENT, handover_id INTEGER NOT NULL, action TEXT NOT NULL,
      actor TEXT NOT NULL DEFAULT '', details TEXT NOT NULL DEFAULT '', created_at TEXT NOT NULL
    )`),
    env.DB.prepare("CREATE INDEX IF NOT EXISTS idx_handover_events ON shift_handover_events(handover_id, id)"),
    env.DB.prepare(`CREATE TABLE IF NOT EXISTS notification_refs (
      token TEXT PRIMARY KEY, entity_type TEXT NOT NULL, entity_id TEXT NOT NULL, created_at TEXT NOT NULL
    )`),
    env.DB.prepare(`CREATE TABLE IF NOT EXISTS offline_operations (
      operation_id TEXT PRIMARY KEY, actor TEXT NOT NULL, operation_type TEXT NOT NULL,
      event_at TEXT NOT NULL, received_at TEXT NOT NULL, request_hash TEXT NOT NULL DEFAULT '', result TEXT NOT NULL
    )`)
  ]);

  try { await env.DB.prepare("ALTER TABLE users ADD COLUMN secret_hash TEXT DEFAULT ''").run(); } catch (_) {}
  // 1.0.113: المسمى الوظيفي جزء من الحساب (رج منجر، تول بوشر، دريك مان…)
  try { await env.DB.prepare("ALTER TABLE users ADD COLUMN job_title TEXT DEFAULT ''").run(); } catch (_) {}
  // 1.0.138: حرف الشفت في دورة الهتش (A/B/C/D) — الحالة اليومية تُحسب في التطبيق من الحرف وتاريخ مرجعي واحد.
  try { await env.DB.prepare("ALTER TABLE users ADD COLUMN shift_code TEXT DEFAULT ''").run(); } catch (_) {}
  // 1.0.172: نوع الحساب (موظف/مراقب) وصلاحيتا المراقب: التقارير، وطباعة/تصدير المخزون (مفعّلتان افتراضيًا).
  try { await env.DB.prepare("ALTER TABLE users ADD COLUMN account_role TEXT DEFAULT 'member'").run(); } catch (_) {}
  try { await env.DB.prepare("ALTER TABLE users ADD COLUMN perm_reports INTEGER DEFAULT 1").run(); } catch (_) {}
  try { await env.DB.prepare("ALTER TABLE users ADD COLUMN perm_export INTEGER DEFAULT 1").run(); } catch (_) {}
  try { await env.DB.prepare("ALTER TABLE inventory_movements ADD COLUMN event_at TEXT DEFAULT ''").run(); } catch (_) {}
  try { await env.DB.prepare("ALTER TABLE inventory_movements ADD COLUMN operation_id TEXT").run(); } catch (_) {}
  try { await env.DB.prepare("ALTER TABLE offline_operations ADD COLUMN request_hash TEXT NOT NULL DEFAULT ''").run(); } catch (_) {}
  try { await env.DB.prepare("CREATE UNIQUE INDEX IF NOT EXISTS idx_inventory_movements_operation_id ON inventory_movements(operation_id)").run(); } catch (_) {}
  try { await env.DB.prepare("ALTER TABLE announcements ADD COLUMN sort_order INTEGER NOT NULL DEFAULT 0").run(); } catch (_) {}
  try { await env.DB.prepare("ALTER TABLE announcements ADD COLUMN link TEXT NOT NULL DEFAULT ''").run(); } catch (_) {}
  // 1.0.132: إعدادات الإعلان (الوضع التلقائي، النوع، التثبيت، الانتهاء، طريقة عرض الرابط ومعاينته) — كانت تُرسل ولا تُحفظ.
  try { await env.DB.prepare("ALTER TABLE announcements ADD COLUMN options_json TEXT NOT NULL DEFAULT '{}'").run(); } catch (_) {}
  try { await env.DB.prepare("ALTER TABLE maintenance_assets ADD COLUMN archived_at TEXT").run(); } catch (_) {}
  try { await env.DB.prepare("ALTER TABLE maintenance_assets ADD COLUMN archived_by TEXT DEFAULT ''").run(); } catch (_) {}
  // v1.0.95: معرّف يولّده الجهاز للتسليم، يجعل الإرسال المؤجل (بدون إنترنت) آمنًا من التكرار.
  try { await env.DB.prepare("ALTER TABLE shift_handovers ADD COLUMN client_id TEXT").run(); } catch (_) {}
  try { await env.DB.prepare("CREATE UNIQUE INDEX IF NOT EXISTS idx_handovers_client ON shift_handovers(client_id)").run(); } catch (_) {}
  // v1.0.97: سلة المحذوفات — الحذف يخفي التسليم 30 يومًا والمشرف يستعيده أو يحذفه نهائيًا.
  try { await env.DB.prepare("ALTER TABLE shift_handovers ADD COLUMN deleted_at TEXT").run(); } catch (_) {}
  try { await env.DB.prepare("ALTER TABLE shift_handovers ADD COLUMN deleted_by TEXT DEFAULT ''").run(); } catch (_) {}
  // 1.0.104: قائمة موظفي النظام القديم كانت تحفظ أرقام الدخول بنص مكشوف داخل إعدادات الصيانة ونسخها الاحتياطية.
  // الموظفون الآن من الحسابات الموحدة فقط؛ تُمسح القائمة من الإعدادات ومن النسخ الاحتياطية.
  try { await env.DB.prepare("UPDATE store SET data=json_remove(data,'$.registeredEmployees') WHERE key='maintenance' AND json_valid(data) AND json_extract(data,'$.registeredEmployees') IS NOT NULL").run(); } catch (_) {}
  try { await env.DB.prepare("UPDATE backups SET data=json_remove(data,'$.registeredEmployees') WHERE json_valid(data) AND json_extract(data,'$.registeredEmployees') IS NOT NULL").run(); } catch (_) {}
  // 1.0.103: سجل الأعمال المنجزة، ومدة ظهور التسليم (افتراضي 12 ساعة).
  try { await env.DB.prepare("ALTER TABLE shift_handovers ADD COLUMN works_json TEXT DEFAULT '[]'").run(); } catch (_) {}
  try { await env.DB.prepare("ALTER TABLE shift_handovers ADD COLUMN duration_hours INTEGER DEFAULT 12").run(); } catch (_) {}
  try { await env.DB.prepare("ALTER TABLE shift_handovers ADD COLUMN expires_at TEXT").run(); } catch (_) {}
  // 1.0.175: الفحص لست — جدول مستقل، والتسليم يحمل بطاقات ملخص للفحصات المرفقة.
  try { await env.DB.prepare(`CREATE TABLE IF NOT EXISTS checklists (
      id INTEGER PRIMARY KEY AUTOINCREMENT, client_id TEXT UNIQUE, template_id TEXT NOT NULL DEFAULT '', title TEXT NOT NULL DEFAULT '',
      created_by TEXT NOT NULL, created_at TEXT NOT NULL, data TEXT NOT NULL DEFAULT '{}', ok_count INTEGER NOT NULL DEFAULT 0,
      fault_count INTEGER NOT NULL DEFAULT 0, total_count INTEGER NOT NULL DEFAULT 0, deleted_at TEXT, deleted_by TEXT)`).run(); } catch (_) {}
  try { await env.DB.prepare("CREATE INDEX IF NOT EXISTS idx_checklists_created ON checklists(created_at)").run(); } catch (_) {}
  try { await env.DB.prepare("ALTER TABLE shift_handovers ADD COLUMN checklists_json TEXT DEFAULT '[]'").run(); } catch (_) {}
  await env.DB.prepare("INSERT OR IGNORE INTO announcement_settings(setting_key,setting_value) VALUES('display_count','3')").run();
  await env.DB.prepare("INSERT OR IGNORE INTO announcement_settings(setting_key,setting_value) VALUES('auto_rotate','1')").run();
  await env.DB.prepare("INSERT OR IGNORE INTO announcement_settings(setting_key,setting_value) VALUES('rotation_interval_seconds','10')").run();
  await migrateSecretHashes(env);
  const admin = await env.DB.prepare("SELECT userName FROM users WHERE userName='admin'").first();
  if (!admin) {
    // لا توجد كلمة مرور افتراضية داخل الكود: تُؤخذ من متغير سري في Cloudflare (ADMIN_INITIAL_SECRET).
    const initial = cleanName(env.ADMIN_INITIAL_SECRET);
    if (initial) {
      await env.DB.prepare(
        "INSERT INTO users (userName, secret, secret_hash, section, isAdmin) VALUES ('admin', '', ?, 'both', 1)"
      ).bind(await hashSecret(env, initial)).run();
    } else {
      console.warn("[auth] لا يوجد حساب admin ولم يُضبط ADMIN_INITIAL_SECRET: لن يُنشأ حساب مسؤول.");
    }
  }
  // الأصناف المؤرشفة سابقاً كانت تحتفظ بباركودها فتمنع استخدامه لصنف جديد: نفرّغه مرة واحدة.
  try { await env.DB.prepare("UPDATE inventory_items SET barcode=NULL WHERE active=0 AND barcode IS NOT NULL").run(); } catch (_) {}
  try { await env.DB.prepare("INSERT OR REPLACE INTO migration_state(key,value,updated_at) VALUES('schema_version',?,?)").bind(SCHEMA_VERSION, nowIso()).run(); } catch (_) {}
  initialized = true;
}


let pepperCache = null;
async function getPepper(env) {
  if (pepperCache) return pepperCache;
  if (cleanName(env.PEPPER)) { pepperCache = String(env.PEPPER); return pepperCache; }
  const row = await env.DB.prepare("SELECT value FROM migration_state WHERE key='pepper'").first();
  if (row && row.value) { pepperCache = String(row.value); return pepperCache; }
  const bytes = crypto.getRandomValues(new Uint8Array(32));
  const hex = [...bytes].map(b => b.toString(16).padStart(2, "0")).join("");
  await env.DB.prepare("INSERT OR IGNORE INTO migration_state(key,value,updated_at) VALUES('pepper',?,?)").bind(hex, nowIso()).run();
  const again = await env.DB.prepare("SELECT value FROM migration_state WHERE key='pepper'").first();
  pepperCache = String(again.value);
  return pepperCache;
}
async function hashSecret(env, secret) {
  const pepper = await getPepper(env);
  const key = await crypto.subtle.importKey("raw", new TextEncoder().encode(pepper), { name: "HMAC", hash: "SHA-256" }, false, ["sign"]);
  const sig = await crypto.subtle.sign("HMAC", key, new TextEncoder().encode(String(secret ?? "")));
  return [...new Uint8Array(sig)].map(b => b.toString(16).padStart(2, "0")).join("");
}
function safeEqual(a, b) {
  const aa = String(a ?? ""), bb = String(b ?? "");
  const len = Math.max(aa.length, bb.length);
  let diff = aa.length ^ bb.length;
  for (let i = 0; i < len; i++) diff |= (aa.charCodeAt(i) || 0) ^ (bb.charCodeAt(i) || 0);
  return diff === 0;
}
async function secretMatches(env, row, secret) {
  if (!row || !secret) return false;
  if (row.secret_hash && safeEqual(row.secret_hash, await hashSecret(env, secret))) return true;
  return safeEqual(String(row.secret || ""), secret);
}
async function migrateSecretHashes(env) {
  const { results } = await env.DB.prepare("SELECT userName, secret, secret_hash FROM users").all();
  for (const u of results || []) {
    if (!u.secret_hash && u.secret) {
      const hash = await hashSecret(env, u.secret);
      await env.DB.prepare("UPDATE users SET secret_hash=? WHERE userName=?").bind(hash, u.userName).run();
    }
  }
}


/* ===================== المصادقة وتحديد المحاولات ===================== */
const MAX_FAILS = 10;                 // محاولات فاشلة مسموحة لكل عنوان IP
const FAIL_WINDOW_MS = 10 * 60 * 1000; // نافذة العد
const LOCK_MS = 10 * 60 * 1000;        // مدة الحظر المؤقت
let loginLimitReady = false;
async function ensureLoginLimit(env) {
  if (loginLimitReady) return;
  await env.DB.prepare("CREATE TABLE IF NOT EXISTS login_attempts (key TEXT PRIMARY KEY, fails INTEGER NOT NULL DEFAULT 0, first_at INTEGER NOT NULL, locked_until INTEGER NOT NULL DEFAULT 0)").run();
  loginLimitReady = true;
}
const clientKey = request => "ip:" + (request.headers.get("CF-Connecting-IP") || request.headers.get("X-Forwarded-For") || "unknown");
async function limitStatus(env, key) {
  await ensureLoginLimit(env);
  const row = await env.DB.prepare("SELECT fails, first_at, locked_until FROM login_attempts WHERE key=?").bind(key).first();
  const now = Date.now();
  if (row && Number(row.locked_until) > now) return { blocked: true, retryAfter: Math.ceil((Number(row.locked_until) - now) / 1000) };
  return { blocked: false, retryAfter: 0 };
}
async function limitFail(env, key) {
  await ensureLoginLimit(env);
  const now = Date.now();
  const row = await env.DB.prepare("SELECT fails, first_at FROM login_attempts WHERE key=?").bind(key).first();
  let fails = 1, first = now;
  if (row && now - Number(row.first_at) < FAIL_WINDOW_MS) { fails = Number(row.fails) + 1; first = Number(row.first_at); }
  const lockedUntil = fails >= MAX_FAILS ? now + LOCK_MS : 0;
  await env.DB.prepare("INSERT OR REPLACE INTO login_attempts(key, fails, first_at, locked_until) VALUES(?,?,?,?)").bind(key, fails, first, lockedUntil).run();
}
async function limitClear(env, key) {
  await ensureLoginLimit(env);
  await env.DB.prepare("DELETE FROM login_attempts WHERE key=?").bind(key).run();
}

// ذاكرة مؤقتة قصيرة لنتيجة التحقق (تقلل قراءات D1) — تُمسح عند أي تغيير في الحسابات
const authCache = new Map();
const AUTH_CACHE_MS = 60 * 1000;
async function verifyCredentials(env, userName, secret) {
  if (!userName || !secret) return null;
  const hash = await hashSecret(env, secret);
  const ck = userName + "\u0000" + hash;
  const hit = authCache.get(ck);
  if (hit && hit.exp > Date.now()) return hit.row;
  const row = await env.DB.prepare("SELECT userName, secret, secret_hash, isAdmin, section, COALESCE(account_role,'member') AS account_role, COALESCE(perm_reports,1) AS perm_reports, COALESCE(perm_export,1) AS perm_export FROM users WHERE userName=?").bind(userName).first();
  const ok = row && await secretMatches(env, row, secret);
  if (!ok) return null;
  const clean = identityOf(row);
  if (authCache.size > 500) authCache.clear();
  authCache.set(ck, { row: clean, exp: Date.now() + AUTH_CACHE_MS });
  return clean;
}
// 1.0.172: هوية موحّدة لكل مسارات الدخول — المراقب للعرض فقط (المشرف لا يكون مراقبًا أبدًا).
function identityOf(row) {
  const isAdmin = Number(row.isAdmin) === 1;
  const viewer = !isAdmin && cleanName(row.account_role) === "viewer";
  return { userName: row.userName, isAdmin, section: row.section || "both", viewer,
    permReports: !viewer || Number(row.perm_reports ?? 1) === 1, permExport: !viewer || Number(row.perm_export ?? 1) === 1 };
}
/** نوع الحساب وصلاحيتاه من طلب الإدارة؛ أي حقل غائب يبقى كما كان. */
function accountFields(u, before) {
  const roleIn = u.accountRole ?? u.account_role;
  const role = roleIn === undefined ? (cleanName(before.account_role) === "viewer" ? "viewer" : "member") : (cleanName(roleIn) === "viewer" ? "viewer" : "member");
  const flag = (v, old) => v === undefined ? (Number(old ?? 1) === 1 ? 1 : 0) : (v === true || v === 1 || v === "1" ? 1 : 0);
  return { role, reports: flag(u.permReports ?? u.perm_reports, before.perm_reports), export: flag(u.permExport ?? u.perm_export, before.perm_export) };
}
function identityJson(w) { return { userName: w.userName, isAdmin: w.isAdmin === true, section: w.section || "both", viewer: w.viewer === true, permReports: w.permReports !== false, permExport: w.permExport !== false }; }
// ───── 1.0.108: سجل أعطال التطبيق ─────
// الهاتف يرسل الأعطال (انهيار أو خطأ غير متوقع). الأعطال المتشابهة تُجمع ببصمة واحدة مع عدد التكرار.
// عطل جديد أو عائد بعد «تم الإصلاح» → إشعار للمشرفين مرة واحدة؛ التكرار يزيد العدد فقط.
const ERROR_RETENTION_MS = 90 * 24 * 60 * 60 * 1000;
let errorsReady = false;
async function ensureErrorsTable(env) {
  if (errorsReady) return;
  await env.DB.prepare(`CREATE TABLE IF NOT EXISTS app_errors(fingerprint TEXT PRIMARY KEY, kind TEXT NOT NULL, section TEXT DEFAULT '', message TEXT NOT NULL, stack TEXT DEFAULT '',
    first_seen TEXT NOT NULL, last_seen TEXT NOT NULL, count INTEGER NOT NULL DEFAULT 1, users_json TEXT DEFAULT '[]', devices_json TEXT DEFAULT '[]', versions_json TEXT DEFAULT '[]',
    status TEXT NOT NULL DEFAULT 'open', fixed_at TEXT, reopened INTEGER NOT NULL DEFAULT 0)`).run();
  await env.DB.prepare("CREATE INDEX IF NOT EXISTS idx_app_errors_last ON app_errors(status, last_seen)").run();
  errorsReady = true;
}
function addCapped(listJson, value, cap = 12) {
  const v = cleanName(value).slice(0, 80);
  const list = parseJsonArray(listJson).map(x => cleanName(x)).filter(Boolean);
  if (v && !list.some(x => x.toLowerCase() === v.toLowerCase())) list.unshift(v);
  return JSON.stringify(list.slice(0, cap));
}
const ERROR_SECTIONS = { inventory: "المخزون", maintenance: "الصيانة", handover: "تسليم الشفت", home: "الرئيسية", settings: "الإعدادات", accounts: "الحسابات", sync: "المزامنة", background: "الخلفية" };
export async function recordAppErrors(env, reports, who, ctx) {
  await ensureErrorsTable(env);
  const stamp = nowIso();
  const fresh = [];
  for (const raw of (Array.isArray(reports) ? reports : []).slice(0, 20)) {
    const kind = cleanName(raw?.kind) === "crash" ? "crash" : "error";
    const message = cleanName(raw?.message).slice(0, 300) || "خطأ غير معروف";
    const stack = String(raw?.stack ?? "").slice(0, 4000);
    const section = cleanName(raw?.section).slice(0, 40);
    let fp = cleanName(raw?.fingerprint).toLowerCase();
    if (!/^[0-9a-f]{16,64}$/.test(fp)) fp = (await sha256Hex(kind + "|" + message.replace(/\d+/g, "#") + "|" + stack.split("\n").slice(0, 5).join("|"))).slice(0, 40);
    const at = Number.isFinite(Date.parse(raw?.at)) ? new Date(Date.parse(raw.at)).toISOString() : stamp;
    const times = Math.max(1, Math.min(1000, Number(raw?.count) || 1));
    const row = await env.DB.prepare("SELECT * FROM app_errors WHERE fingerprint=?").bind(fp).first();
    if (!row) {
      await env.DB.prepare("INSERT INTO app_errors(fingerprint,kind,section,message,stack,first_seen,last_seen,count,users_json,devices_json,versions_json) VALUES(?,?,?,?,?,?,?,?,?,?,?)")
        .bind(fp, kind, section, message, stack, at, at, times, addCapped("[]", who), addCapped("[]", raw?.device), addCapped("[]", raw?.appVersion)).run();
      fresh.push({ fp, kind, section, message, device: cleanName(raw?.device), version: cleanName(raw?.appVersion), reopened: false });
    } else {
      const reopen = row.status === "fixed";
      await env.DB.prepare("UPDATE app_errors SET count=count+?, last_seen=CASE WHEN last_seen>? THEN last_seen ELSE ? END, users_json=?, devices_json=?, versions_json=?, stack=CASE WHEN length(stack)=0 THEN ? ELSE stack END, status='open', reopened=CASE WHEN status='fixed' THEN 1 ELSE reopened END WHERE fingerprint=?")
        .bind(times, at, at, addCapped(row.users_json, who), addCapped(row.devices_json, raw?.device), addCapped(row.versions_json, raw?.appVersion), stack, fp).run();
      if (reopen) fresh.push({ fp, kind, section: row.section, message: row.message, device: cleanName(raw?.device), version: cleanName(raw?.appVersion), reopened: true });
    }
  }
  if (fresh.length) {
    const admins = ((await env.DB.prepare("SELECT userName FROM users WHERE isAdmin=1").all()).results || []).map(r => r.userName);
    for (const e of fresh.slice(0, 3)) {
      const where = ERROR_SECTIONS[e.section] || e.section || "التطبيق";
      const title = e.reopened ? "عطل عاد للظهور" : (e.kind === "crash" ? "انهيار جديد في التطبيق" : "عطل جديد في التطبيق");
      const body = `${where} — ${[e.device, e.version].filter(Boolean).join(" — ")}`.slice(0, 200) + `\n${e.message}`.slice(0, 120);
      const n = { title, body, data: { type: "app.error", fingerprint: e.fp, title, summary: body } };
      const send = sendFcmNotification(env, n, { users: admins }).catch(() => {});
      if (ctx?.waitUntil) ctx.waitUntil(send); else await send;
    }
  }
  return fresh.length;
}

// ───── 1.0.107: مزامنة التغييرات فقط ─────
// الهاتف يرسل ?since=<cursor> فيرد الخادم بما تغيّر بعده فقط (+ المحذوف). cursor متأخر 5 ثوانٍ عن الآن
// حتى لا تضيع كتابة متزامنة؛ الدمج في الهاتف يتحمّل التكرار.
const DELTA_MAX_AGE_MS = 30 * 24 * 60 * 60 * 1000;
let deletionsReady = false;
async function ensureDeletionsTable(env) {
  if (deletionsReady) return;
  await env.DB.prepare("CREATE TABLE IF NOT EXISTS sync_deletions(entity TEXT NOT NULL, entity_key TEXT NOT NULL, deleted_at TEXT NOT NULL, PRIMARY KEY(entity, entity_key))").run();
  deletionsReady = true;
}
async function recordDeletion(env, entity, key) {
  await ensureDeletionsTable(env);
  await env.DB.prepare("INSERT OR REPLACE INTO sync_deletions(entity,entity_key,deleted_at) VALUES(?,?,?)").bind(entity, String(key), nowIso()).run();
}
/** since صالح وحديث بما يكفي (وإلا يُرسل كل شيء) */
export function deltaSince(url) {
  const raw = cleanName(url.searchParams.get("since"));
  const t = Date.parse(raw);
  if (!raw || !Number.isFinite(t) || Date.now() - t > DELTA_MAX_AGE_MS || t > Date.now() + 60000) return "";
  return new Date(t).toISOString();
}
const deltaCursor = () => new Date(Date.now() - 5000).toISOString();

// ───── 1.0.105: جلسات الدخول ─────
// كلمة المرور تُرسل مرة واحدة عند الدخول؛ بعدها يستخدم الهاتف رمز جلسة عشوائيًا (X-App-Token).
// الرمز يُحفظ في الخادم مُجزّأً (SHA-256) فقط، وصلاحيته 30 يومًا من آخر استخدام (تتجدد تلقائيًا).
export const SESSION_TTL_MS = 30 * 24 * 60 * 60 * 1000;
const SESSION_TOUCH_MS = 6 * 60 * 60 * 1000;
let sessionsReady = false;
async function sha256Hex(text) {
  const d = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(String(text ?? "")));
  return [...new Uint8Array(d)].map(b => b.toString(16).padStart(2, "0")).join("");
}
async function ensureSessionsTable(env) {
  if (sessionsReady) return;
  await env.DB.prepare("CREATE TABLE IF NOT EXISTS auth_sessions(token_hash TEXT PRIMARY KEY, user_name TEXT NOT NULL, created_at TEXT NOT NULL, last_used_at TEXT NOT NULL, expires_at TEXT NOT NULL, device TEXT DEFAULT '')").run();
  await env.DB.prepare("CREATE INDEX IF NOT EXISTS idx_auth_sessions_user ON auth_sessions(user_name)").run();
  sessionsReady = true;
}
export async function issueSession(env, userName, device = "") {
  await ensureSessionsTable(env);
  const bytes = new Uint8Array(32); crypto.getRandomValues(bytes);
  const token = base64Url(bytes);
  const now = Date.now(), iso = new Date(now).toISOString(), expiresAt = new Date(now + SESSION_TTL_MS).toISOString();
  await env.DB.prepare("INSERT INTO auth_sessions(token_hash,user_name,created_at,last_used_at,expires_at,device) VALUES(?,?,?,?,?,?)")
    .bind(await sha256Hex(token), cleanName(userName), iso, iso, expiresAt, cleanName(device).slice(0, 80)).run();
  return { token, expiresAt };
}
async function sessionWho(env, token) {
  const hash = await sha256Hex(token);
  const ck = "t\u0000" + hash;
  const hit = authCache.get(ck);
  if (hit && hit.exp > Date.now()) return hit.row;
  await ensureSessionsTable(env);
  const row = await env.DB.prepare("SELECT s.expires_at, s.last_used_at, u.userName, u.isAdmin, u.section, COALESCE(u.account_role,'member') AS account_role, COALESCE(u.perm_reports,1) AS perm_reports, COALESCE(u.perm_export,1) AS perm_export FROM auth_sessions s JOIN users u ON lower(u.userName)=lower(s.user_name) WHERE s.token_hash=?").bind(hash).first();
  const now = Date.now();
  if (!row || !(Date.parse(row.expires_at) > now)) {
    if (row) await env.DB.prepare("DELETE FROM auth_sessions WHERE token_hash=?").bind(hash).run();
    return null;
  }
  // تجديد الصلاحية مع الاستخدام (كتابة واحدة كل 6 ساعات على الأكثر)
  if (now - (Date.parse(row.last_used_at) || 0) > SESSION_TOUCH_MS)
    await env.DB.prepare("UPDATE auth_sessions SET last_used_at=?, expires_at=? WHERE token_hash=?").bind(new Date(now).toISOString(), new Date(now + SESSION_TTL_MS).toISOString(), hash).run();
  const clean = identityOf(row);
  if (authCache.size > 500) authCache.clear();
  authCache.set(ck, { row: clean, exp: now + AUTH_CACHE_MS });
  return clean;
}
export async function revokeSessions(env, userName) {
  await ensureSessionsTable(env);
  const r = await env.DB.prepare("DELETE FROM auth_sessions WHERE lower(user_name)=lower(?)").bind(cleanName(userName)).run();
  authCache.clear();
  return Number(r.meta?.changes || 0);
}
function requestToken(request) { return cleanName(decode(request.headers.get("X-App-Token"))); }

/** يتحقق من هوية الطلب: رمز الجلسة X-App-Token، أو (مؤقتًا للهواتف القديمة) ترويسات X-App-* أو X-Admin-* أو body.adminAuth */
async function authenticate(request, body, env) {
  const token = requestToken(request);
  if (token) {
    const r = await sessionWho(env, token);
    return r ? { ok: true, presented: true, viaToken: true, ...r } : { ok: false, presented: true, sessionExpired: true, userName: "", isAdmin: false };
  }
  // بعد تحديث كل الهواتف: أضف المتغير LEGACY_AUTH=off لإيقاف الدخول بكلمة المرور مع كل طلب.
  if (cleanName(env.LEGACY_AUTH) === "off") return { ok: false, presented: false, userName: "", isAdmin: false };
  const appUser = cleanName(decode(request.headers.get("X-App-User")));
  const appSecret = cleanName(decode(request.headers.get("X-App-Secret")));
  const adm = body && body.adminAuth || {};
  const admUser = cleanName(adm.userName || decode(request.headers.get("X-Admin-User")));
  const admSecret = cleanName(adm.secret || decode(request.headers.get("X-Admin-Secret")));
  const presented = !!((appUser && appSecret) || (admUser && admSecret));
  if (appUser && appSecret) { const r = await verifyCredentials(env, appUser, appSecret); if (r) return { ok: true, presented, ...r }; }
  if (admUser && admSecret) { const r = await verifyCredentials(env, admUser, admSecret); if (r && r.isAdmin) return { ok: true, presented, ...r }; }
  return { ok: false, presented, userName: "", isAdmin: false };
}

// مسح كلمات المرور النصية القديمة (يُفعَّل بإضافة المتغير SCRUB_PLAINTEXT=1 ثم حذفه بعد أول طلب)
let scrubDone = false;
async function maybeScrub(env) {
  if (scrubDone || cleanName(env.SCRUB_PLAINTEXT) !== "1") return;
  scrubDone = true;
  await migrateSecretHashes(env);
  await env.DB.prepare("UPDATE users SET secret='' WHERE secret_hash IS NOT NULL AND secret_hash!='' AND secret!=''").run();
  authCache.clear();
}

async function bodyOf(request) { try { return await request.json(); } catch { return {}; } }

function decode(value) {
  const v = cleanName(value);
  if (v.startsWith("b64:")) {
    try {
      const raw = atob(v.slice(4));
      return new TextDecoder().decode(Uint8Array.from(raw, c => c.charCodeAt(0)));
    } catch { return v.slice(4); }
  }
  try { return decodeURIComponent(v); } catch { return v; }
}

// Backup snapshots include sensitive inventory data: require the authenticated admin role for every backup route.
function hasAdminRole(request) {
  return !!(request && request.__who && request.__who.isAdmin === true);
}

async function adminAuth(request, body, env) {
  const auth = body?.adminAuth || {};
  const user = cleanName(auth.userName || decode(request.headers.get("X-Admin-User")));
  const secret = cleanName(auth.secret || decode(request.headers.get("X-Admin-Secret")));
  if (user !== "admin" || !secret) return false;
  const row = await env.DB.prepare("SELECT secret, secret_hash, isAdmin FROM users WHERE userName='admin'").first();
  return !!row && Number(row.isAdmin) === 1 && await secretMatches(env, row, secret);
}

async function appIdentity(request, env) {
  if (request.__who?.ok) return { userName: request.__who.userName, isAdmin: request.__who.isAdmin === true };
  const user = cleanName(decode(request.headers.get("X-App-User")));
  const secret = cleanName(decode(request.headers.get("X-App-Secret")));
  if (!user || !secret) return { userName: user || "", isAdmin: false };
  const row = await env.DB.prepare("SELECT userName, secret, secret_hash, isAdmin FROM users WHERE userName=?").bind(user).first();
  return row && await secretMatches(env, row, secret) ? { userName: row.userName, isAdmin: Number(row.isAdmin) === 1 } : { userName: "", isAdmin: false };
}

// Firebase Cloud Messaging HTTP v1. Keep service-account credentials in Worker secrets only.
let fcmCachedAccessToken = "";
let fcmAccessTokenExpiresAt = 0;
let fcmAccessTokenPromise = null;
function base64Url(bytes) {
  const binary = typeof bytes === "string" ? bytes : String.fromCharCode(...new Uint8Array(bytes));
  return btoa(binary).replace(/\+/g, "-").replace(/\//g, "_").replace(/=+$/g, "");
}
async function firebaseAccessToken(env) {
  if (fcmCachedAccessToken && Date.now() < fcmAccessTokenExpiresAt - 60000) return fcmCachedAccessToken;
  if (fcmAccessTokenPromise) return fcmAccessTokenPromise;
  fcmAccessTokenPromise = (async () => {
    const email = cleanName(env.FCM_SERVICE_ACCOUNT_EMAIL);
    const pem = String(env.FCM_PRIVATE_KEY || "").replace(/\\n/g, "\n");
    if (!email || !pem) throw new Error("FCM service-account secrets are not configured");
    const projectId = cleanName(env.FCM_PROJECT_ID) || "inventory-1285a";
    const keyBody = pem.replace(/-----BEGIN PRIVATE KEY-----/g, "").replace(/-----END PRIVATE KEY-----/g, "").replace(/\s+/g, "");
    const keyBytes = Uint8Array.from(atob(keyBody), ch => ch.charCodeAt(0));
    const key = await crypto.subtle.importKey("pkcs8", keyBytes, { name: "RSASSA-PKCS1-v1_5", hash: "SHA-256" }, false, ["sign"]);
    const now = Math.floor(Date.now() / 1000);
    const unsigned = `${base64Url(JSON.stringify({alg:"RS256",typ:"JWT"}))}.${base64Url(JSON.stringify({iss:email,scope:"https://www.googleapis.com/auth/firebase.messaging",aud:"https://oauth2.googleapis.com/token",iat:now,exp:now+3600}))}`;
    const signature = await crypto.subtle.sign("RSASSA-PKCS1-v1_5", key, new TextEncoder().encode(unsigned));
    const assertion = `${unsigned}.${base64Url(signature)}`;
    const response = await fetch("https://oauth2.googleapis.com/token", {
      method: "POST", headers: { "Content-Type": "application/x-www-form-urlencoded" },
      body: new URLSearchParams({ grant_type:"urn:ietf:params:oauth:grant-type:jwt-bearer", assertion })
    });
    const tokenData = await response.json().catch(() => ({}));
    if (!response.ok || !tokenData.access_token) throw new Error(`FCM OAuth failed (${response.status})`);
    fcmCachedAccessToken = tokenData.access_token;
    fcmAccessTokenExpiresAt = Date.now() + Math.max(60, Number(tokenData.expires_in || 3600)) * 1000;
    return fcmCachedAccessToken;
  })();
  try { return await fcmAccessTokenPromise; }
  finally { fcmAccessTokenPromise = null; }
}
// options.users: يرسل لأجهزة هؤلاء المستخدمين فقط (إشعارات التسليم موجّهة لشخص محدد لا للجميع).
async function sendFcmNotification(env, notification, options = {}) {
  const projectId = cleanName(env.FCM_PROJECT_ID) || "inventory-1285a";
  const targetUsers = Array.isArray(options.users) ? [...new Set(options.users.map(u => cleanName(u).toLowerCase()).filter(Boolean))] : null;
  if (targetUsers && !targetUsers.length) return { devices: 0, sent: 0, failed: 0, removed: 0, errors: [] };
  const rows = targetUsers
    ? (await env.DB.prepare(`SELECT token FROM push_devices WHERE lower(user_name) IN (${targetUsers.map(() => "?").join(",")})`).bind(...targetUsers).all()).results || []
    : (await env.DB.prepare("SELECT token FROM push_devices").all()).results || [];
  const stats = { devices: rows.length, sent: 0, failed: 0, removed: 0, errors: [] };
  if (!rows.length) return stats;

  const accessToken = await firebaseAccessToken(env);
  const data = Object.fromEntries(Object.entries(notification.data || {}).map(([k,v]) => [k, String(v ?? "")]));
  for (let i=0; i<rows.length; i+=20) {
    await Promise.all(rows.slice(i,i+20).map(async row => {
      try {
        const response = await fetch(`https://fcm.googleapis.com/v1/projects/${encodeURIComponent(projectId)}/messages:send`, {
          method:"POST", headers:{Authorization:`Bearer ${accessToken}`, "Content-Type":"application/json"},
          body:JSON.stringify({message:{token:row.token,...(String(data.type||"").startsWith("maintenance.")?{}:{notification:{title:notification.title,body:notification.body}}),data,
            // التسليم يُرسل كإشعار يعرضه Android بنفسه حتى لو كان التطبيق مغلقًا أو مقيّدًا بتوفير البطارية؛ لمسه يفتح البطاقة عبر data.
            android:{priority:"HIGH",...(String(data.type||"").startsWith("handover.")?{notification:{channel_id:"androidplus_alerts_v2",tag:`handover-${data.handoverId||""}`,default_sound:true}}:{})}}})
        });
        const result = await response.json().catch(() => ({}));
        if (response.ok) { stats.sent++; return; }

        const details = Array.isArray(result.error?.details) ? result.error.details : [];
        const fcmStatus = cleanName(result.error?.status) || "UNKNOWN";
        const unregistered = fcmStatus === "UNREGISTERED" || details.some(d => d.errorCode === "UNREGISTERED");
        if (unregistered) {
          await env.DB.prepare("DELETE FROM push_devices WHERE token=?").bind(row.token).run();
          stats.removed++;
          return;
        }
        stats.failed++;
        if (stats.errors.length < 5) stats.errors.push({ http: response.status, status: fcmStatus, message: String(result.error?.message || "FCM rejected message").slice(0,160) });
      } catch (error) {
        stats.failed++;
        if (stats.errors.length < 5) stats.errors.push({ status: "NETWORK_ERROR", message: String(error?.message || "Network error").slice(0,160) });
      }
    }));
  }

  // لا نخفي رفض Firebase: على مسار تحديث التطبيق يجب أن يصل الخطأ إلى المستدعي كي يعيد المحاولة.
  if (stats.failed > 0) {
    const error = new Error(`FCM_SEND_FAILED: ${stats.sent} sent, ${stats.failed} failed, ${stats.removed} invalid tokens removed`);
    error.fcmStats = stats;
    throw error;
  }
  return stats;
}
// ───────── 1.0.174: ملخص الأسبوع للإدارة والمراقبين ─────────
// مرة واحدة كل أحد بعد 07:00 بتوقيت مسقط (+4). الأرقام هنا مختصرة للإشعار؛ التفاصيل تُحسب في التطبيق عند لمسه.
export async function sendWeeklySummary(env, now = Date.now()) {
  const local = new Date(now + 4 * 3600000);
  if (local.getUTCDay() !== 0 || local.getUTCHours() < 7) return { skipped: "not_time" };
  const week = local.toISOString().slice(0, 10);
  const done = await env.DB.prepare("SELECT value FROM migration_state WHERE key='weekly_summary'").first();
  if (done && done.value === week) return { skipped: "already_sent" };
  // يُسجَّل قبل الإرسال حتى لا يتكرر مع تشغيلات المجدول المتقاربة.
  await env.DB.prepare("INSERT OR REPLACE INTO migration_state(key,value,updated_at) VALUES('weekly_summary',?,?)").bind(week, nowIso()).run();
  const users = ((await env.DB.prepare("SELECT userName FROM users WHERE isAdmin=1 OR COALESCE(account_role,'member')='viewer'").all()).results || []).map(r => r.userName).filter(Boolean);
  if (!users.length) return { skipped: "no_recipients" };
  const count = async (sql, ...args) => Number((await env.DB.prepare(sql).bind(...args).first())?.n || 0);
  const jobs = await count("SELECT COUNT(*) n FROM maintenance_entries WHERE ts>=?", now - 7 * 86400000);
  const open = await count("SELECT COUNT(*) n FROM maintenance_work_orders WHERE lower(status) NOT IN ('closed','completed','cancelled','canceled')");
  const low = await count("SELECT COUNT(*) n FROM inventory_items WHERE active=1 AND quantity <= MAX(0, minimum_quantity)");
  const stats = await sendFcmNotification(env, {
    title: "ملخص الأسبوع",
    body: `صيانة: ${jobs} · أوامر مفتوحة: ${open} · نواقص المخزن: ${low}`,
    data: { type: "summary.weekly", week }
  }, { users });
  return { sent: stats.sent, week, jobs, open, low };
}
// ───────── 1.0.176: مراقبة استهلاك الحدود اليومية المجانية (يصفر 00:00 UTC = 4 فجرًا بتوقيت مسقط) ─────────
// يقرأ العدد الرسمي من Cloudflare (GraphQL) برمز «قراءة فقط»: CF_API_TOKEN (Secret) + CF_ACCOUNT_ID (Text).
// مرة كل ساعة على الأكثر من المجدول، والنتيجة تُحفظ في migration_state('usage_today') ويقرؤها «مركز التحكم» بلا طلب خارجي.
// تنبيه للأدمن عند 50% ثم 80% لكل مقياس — مرة واحدة في اليوم لكل مستوى.
const USAGE_LIMITS = { requests: 100000, rowsRead: 5000000, rowsWritten: 100000 };
const USAGE_LABELS = { requests: "طلبات الخادم", rowsRead: "قراءة قاعدة البيانات", rowsWritten: "كتابة قاعدة البيانات" };
async function readUsageState(env) {
  try { const r = await env.DB.prepare("SELECT value FROM migration_state WHERE key='usage_today'").first(); return r ? JSON.parse(r.value) : null; } catch (_) { return null; }
}
async function fetchCloudflareUsage(env, now = Date.now()) {
  const day = new Date(now).toISOString().slice(0, 10);
  const query = `query($a:String!,$s:Time!,$e:Time!,$d:Date!){viewer{accounts(filter:{accountTag:$a}){
    workersInvocationsAdaptive(limit:100,filter:{datetime_geq:$s,datetime_leq:$e}){sum{requests}}
    d1AnalyticsAdaptiveGroups(limit:100,filter:{date_geq:$d,date_leq:$d}){sum{rowsRead rowsWritten}}}}}`;
  const res = await fetch("https://api.cloudflare.com/client/v4/graphql", { method: "POST",
    headers: { "Authorization": `Bearer ${env.CF_API_TOKEN}`, "Content-Type": "application/json" },
    body: JSON.stringify({ query, variables: { a: String(env.CF_ACCOUNT_ID).trim(), s: `${day}T00:00:00Z`, e: new Date(now).toISOString(), d: day } }) });
  const j = await res.json().catch(() => ({}));
  if (!res.ok || (j.errors && j.errors.length)) throw new Error((j.errors && j.errors[0] && j.errors[0].message) || `HTTP ${res.status}`);
  const acc = (((j.data || {}).viewer || {}).accounts || [])[0] || {};
  const sum = (arr, k) => (arr || []).reduce((t, g) => t + Number((g.sum || {})[k] || 0), 0);
  return { day, requests: sum(acc.workersInvocationsAdaptive, "requests"), rowsRead: sum(acc.d1AnalyticsAdaptiveGroups, "rowsRead"), rowsWritten: sum(acc.d1AnalyticsAdaptiveGroups, "rowsWritten") };
}
export async function checkUsage(env, force = false, now = Date.now()) {
  if (!env.CF_API_TOKEN || !env.CF_ACCOUNT_ID) return { enabled: false };
  const prev = await readUsageState(env);
  const day = new Date(now).toISOString().slice(0, 10);
  if (!force && prev && prev.day === day && now - Date.parse(prev.at || 0) < 55 * 60000) return { enabled: true, ...prev };
  let state;
  try { state = { ...(await fetchCloudflareUsage(env, now)), at: new Date(now).toISOString(), error: "" }; }
  catch (e) { state = { ...(prev && prev.day === day ? prev : { day, requests: 0, rowsRead: 0, rowsWritten: 0 }), at: new Date(now).toISOString(), error: String(e && e.message || "unknown").slice(0, 160) }; }
  state.alerted = prev && prev.day === day && Array.isArray(prev.alerted) ? prev.alerted : [];
  const fresh = [];
  for (const k of Object.keys(USAGE_LIMITS)) {
    const pct = Math.floor((Number(state[k] || 0) * 100) / USAGE_LIMITS[k]);
    for (const level of [80, 50]) if (pct >= level && !state.alerted.includes(`${k}:${level}`)) { fresh.push({ k, level, pct }); state.alerted.push(`${k}:${level}`); if (level === 80 && !state.alerted.includes(`${k}:50`)) state.alerted.push(`${k}:50`); break; }
  }
  await env.DB.prepare("INSERT OR REPLACE INTO migration_state(key,value,updated_at) VALUES('usage_today',?,?)").bind(JSON.stringify(state), nowIso()).run();
  if (fresh.length) {
    const users = ((await env.DB.prepare("SELECT userName FROM users WHERE isAdmin=1").all()).results || []).map(r => r.userName).filter(Boolean);
    const top = fresh.sort((a, b) => b.pct - a.pct)[0];
    if (users.length) await sendFcmNotification(env, {
      title: top.level >= 80 ? "تنبيه عاجل: استهلاك الخادم" : "تنبيه: استهلاك الخادم",
      body: fresh.map(f => `${USAGE_LABELS[f.k]} ${f.pct}% من الحد اليومي`).join(" · ") + " — يتصفّر 4 فجرًا",
      data: { type: "usage.alert", key: `${day}:${top.k}:${top.level}` }
    }, { users });
  }
  return { enabled: true, ...state };
}
// ───────── 1.0.154: أمر العمل العاجل يصل للمناوب الآن فقط ─────────
// نفس منطق جدول الهتش في التطبيق (ShiftRotation.kt): دورة 28 يومًا تبدأ الأحد، الحروف A–D بفارق 7 أيام،
// توقيت مسقط ثابت (+4 بلا توقيت صيفي). المرجع rotationAnchor من إعدادات الصيانة.
const ROTATION_CODES = ["A", "B", "C", "D"];
// 1.0.172: الكتابات الوحيدة المسموحة لحساب المراقب: الجلسة، تقارير الأعطال، تسجيل جهاز الإشعارات، وإحصاء الزيارة.
const VIEWER_WRITE_PATHS = new Set(["/auth/session", "/auth/logout", "/errors", "/notifications/devices", "/visits"]);
const ROTATION_DEFAULT_ANCHOR = "2026-11-22";
function rotationDayNumber(ymd) {
  const m = /^(\d{4})-(\d{2})-(\d{2})$/.exec(cleanName(ymd));
  if (!m) return NaN;
  const day = Math.floor(Date.UTC(+m[1], +m[2] - 1, +m[3]) / 86400000);
  return new Date(day * 86400000).getUTCDay() === 0 ? day : NaN; // يجب أن يكون أحدًا
}
function rotationAnchorDay(config) {
  const day = rotationDayNumber(config && config.rotationAnchor);
  return Number.isFinite(day) ? day : rotationDayNumber(ROTATION_DEFAULT_ANCHOR);
}
function hitchOnDutyAt(start, t) {
  const at = (d, h, m = 0) => (start + d) * 1440 + h * 60 + m;
  const blocks = [[at(0, 14), at(0, 20)]];
  for (let i = 1; i <= 6; i++) blocks.push([at(i, 6), at(i, 18)]);
  blocks.push([at(7, 6), at(7, 14)], [at(7, 20), at(8, 6)]);
  for (let i = 8; i <= 12; i++) blocks.push([at(i, 18), at(i + 1, 6)]);
  blocks.push([at(13, 18), at(14, 5, 30)]);
  return blocks.some(([a, b]) => t >= a && t < b);
}
function onDutyShiftCodes(anchorDay, ms = Date.now()) {
  const local = new Date(ms + 4 * 3600000);
  const day = Math.floor(Date.UTC(local.getUTCFullYear(), local.getUTCMonth(), local.getUTCDate()) / 86400000);
  const t = day * 1440 + local.getUTCHours() * 60 + local.getUTCMinutes();
  return ROTATION_CODES.filter((code, i) => {
    const base = anchorDay + 7 * i;
    const start = base + 28 * Math.floor((day - base) / 28);
    return hitchOnDutyAt(start, t) || hitchOnDutyAt(start - 28, t);
  });
}
/** مستلمو إشعار العاجل: المناوبون الآن + المسؤول عن الأمر + المشرفون. null = للجميع (لا حروف مضبوطة بعد). */
async function urgentOrderRecipients(env, row) {
  try {
    const stored = await getStore(env, "maintenance");
    const codes = onDutyShiftCodes(rotationAnchorDay(stored.data || {}));
    // 1.0.172: المراقب لا يُحسب من المناوبين المنفذين (يصله ما يختاره من أنواع الإشعارات العامة فقط).
    const users = (await env.DB.prepare("SELECT userName, isAdmin, COALESCE(shift_code,'') AS shift_code FROM users WHERE COALESCE(account_role,'member')!='viewer' OR isAdmin=1").all()).results || [];
    if (!users.some(u => ROTATION_CODES.includes(normalizeShiftCode(u.shift_code)))) return null;
    const onDuty = users.filter(u => codes.includes(normalizeShiftCode(u.shift_code))).map(u => u.userName);
    const admins = users.filter(u => Number(u.isAdmin) === 1).map(u => u.userName);
    const assigned = cleanName(row && row.assigned_to);
    return [...new Set([...onDuty, ...admins, ...(assigned ? [assigned] : [])].map(cleanName).filter(Boolean))];
  } catch (_) { return null; } // أي خطأ في الحساب لا يمنع الإشعار: يُرسل للجميع كالسابق
}

function scheduleFcm(env, ctx, notification, options = {}) {
  const task = sendFcmNotification(env, notification, options).catch(error => {
    console.warn("[fcm] notification skipped/failed:", String(error?.message || "unknown").slice(0,160));
  });
  if (ctx && typeof ctx.waitUntil === "function") { ctx.waitUntil(task); return; }
  return task;
}
async function maintenanceNotification(env,row,eventType,extra={}) {
  // 1.0.113: الإشعار يذكر مسمى المسؤول وطاقم المساعدين وعدد المنفذين.
  const CREW_ROLE_LABELS={roustabout:"رستبوت",floorman:"فلور",mudman:"مدستر"};
  const notifyCrew=(raw)=>{
    let list=raw; if(typeof list==="string"){ try{ list=JSON.parse(list); }catch(_){ list=[]; } }
    if(!Array.isArray(list)) return [];
    // 1.0.114: الوظائف قابلة للتعديل من إعدادات الصيانة؛ الاسم يأتي من roleLabel إن لم تكن وظيفة افتراضية.
    return list.slice(0,30).map(m=>{const role=cleanName(m&&m.role).slice(0,40)||"roustabout";return {name:cleanName(m&&m.name).slice(0,60),role,label:CREW_ROLE_LABELS[role]||cleanName(m&&m.roleLabel).slice(0,40)||role};}).filter(m=>m.name);
  };
  let asset=null;
  try {
    if(Number(row?.asset_id)>0) asset=await env.DB.prepare("SELECT name,asset_type,site FROM maintenance_assets WHERE id=?").bind(Number(row.asset_id)).first();
    if(!asset&&cleanName(row?.asset_code)) asset=await env.DB.prepare("SELECT name,asset_type,site FROM maintenance_assets WHERE asset_code=?").bind(cleanName(row.asset_code)).first();
  } catch (_) { /* Notification enrichment must never block saving maintenance work. */ }
  const assetName=cleanName(asset?.name).slice(0,120);
  const assetType=cleanName(asset?.asset_type).slice(0,120);
  const description=cleanName(row?.description).slice(0,1100);
  const problemType=cleanName(row?.problem_type).slice(0,120);
  const site=cleanName(row?.site||asset?.site).slice(0,160);
  const rawStatus=cleanName(row?.status).slice(0,40);
  const completed=eventType==="maintenance.completed";
  const status=completed?"completed":rawStatus;
  const rawCompletionAt=cleanName(row?.completed_at);
  const completionAt=completed?(Number.isFinite(Date.parse(rawCompletionAt))?new Date(Date.parse(rawCompletionAt)).toISOString():nowIso()):"";
  const priority=cleanName(row?.priority).slice(0,40);
  const assignedTo=cleanName(row?.assigned_to).slice(0,120);
  let assignedTitle=cleanName(extra.title).slice(0,60);
  if(!assignedTitle&&assignedTo){ try{ assignedTitle=cleanName((await env.DB.prepare("SELECT COALESCE(job_title,'') AS t FROM users WHERE lower(userName)=lower(?)").bind(assignedTo).first())?.t).slice(0,60); }catch(_){} }
  const crew=notifyCrew(extra.crew);
  const ownerLine=assignedTo?`المسؤول: ${assignedTo}${assignedTitle?` · ${assignedTitle}`:""}`:"";
  const crewLines=crew.length?[`الطاقم: ${crew.map(m=>`${m.name} (${m.label})`).join("، ")}`,`عدد المنفذين: ${crew.length+1}`]:[];
  const title=completed?"تم عمل صيانة":eventType==="maintenance.in_progress"?"بدأ تنفيذ الصيانة":"صيانة جديدة";
  const subject=description||problemType||"عمل صيانة";
  const summary=completed?title:[subject,assetName,site].filter(Boolean).join(" · ").slice(0,140)||title;
  const statusLabel=({open:"جديد",new:"جديد",pending:"معلق",in_progress:"قيد التنفيذ",completed:"مكتمل",closed:"مكتمل"})[status.toLowerCase()]||status;
  const priorityLabel=({urgent:"عاجل",high:"مرتفع",medium:"متوسط",low:"منخفض"})[priority.toLowerCase()]||priority;
  const details=completed
    ? [title,assetType?`نوع المعدة: ${assetType}`:"","مكتمل",completionAt?`التاريخ والوقت: ${completionAt}`:"",ownerLine,...crewLines].filter(Boolean).join("\n")
    : [
        assetName?`المعدة: ${assetName}`:"",
        description?`العمل: ${description}`:problemType?`العمل: ${problemType}`:"",
        problemType&&problemType!==description?`نوع العمل: ${problemType}`:"",
        site?`الموقع: ${site}`:"",
        statusLabel?`الحالة: ${statusLabel}`:"",
        priorityLabel?`الأولوية: ${priorityLabel}`:"",
        ownerLine,
        ...crewLines
      ].filter(Boolean).join("\n").slice(0,2200)||summary;
  return {title,body:summary,data:{type:eventType,title,summary,details,assetType,assetName,description,problemType,site,status,completionAt,priority,assignedTo,assignedTitle,crew:JSON.stringify(crew.map(m=>({name:m.name,role:m.role,roleLabel:m.label}))),workersCount:String(crew.length+1)}};
}
function lowStock(row) {
  return !!row && Number(row.active ?? 1) !== 0 && Number(row.quantity || 0) <= Math.max(0, Number(row.minimum_quantity || 0));
}
function lowStockCrossed(before, after) {
  return !!before && Number(before.active) === 1 && Number(after?.active ?? 0) === 1 && !lowStock(before) && lowStock(after);
}
function inventoryChangeEvent(kind, item, before, after, extra = {}) {
  const quantityBefore = before == null ? 0 : Number(before);
  const quantityAfter = Number(after ?? item?.quantity ?? 0);
  const minimum = Number(item?.minimum_quantity || 0);
  return {
    kind,
    itemId: Number(item?.id || extra.itemId || 0),
    itemName: cleanName(item?.name_ar || item?.name || extra.itemName) || "صنف",
    quantityBefore,
    quantityAfter,
    delta: quantityAfter - quantityBefore,
    minimumQuantity: minimum,
    lowStock: lowStock({ ...item, quantity: quantityAfter }),
    ...extra
  };
}
function inventoryNotification(event) {
  if (!event || !event.itemName) return null;
  const added = event.kind === "item_added";
  const delta = Number(event.delta || 0);
  const action = delta < 0 ? "صُرف" : "أُضيف";
  let body = added
    ? `أُضيف صنف جديد: ${event.itemName}؛ الكمية ${Number(event.quantityAfter || 0)}`
    : `${action} ${event.itemName}: من ${Number(event.quantityBefore || 0)} إلى ${Number(event.quantityAfter || 0)}`;
  if (event.source === "maintenance_part") body += ` ضمن أمر الصيانة ${event.workOrderId || ""}`;
  if (event.lowStock) body += ` — مخزون منخفض (الحد ${Number(event.minimumQuantity || 0)})`;
  return {
    title: added ? "صنف جديد في المخزون" : "مستجدات المخزون",
    body: body.slice(0, 220),
    data: {
      type: added ? "inventory.item_added" : "inventory.stock_changed",
      itemId: event.itemId,
      itemName: event.itemName,
      quantityBefore: event.quantityBefore,
      quantityAfter: event.quantityAfter,
      delta: event.delta,
      minimumQuantity: event.minimumQuantity,
      lowStock: event.lowStock,
      source: event.source || "inventory",
      operation: event.operation || "",
      workOrderId: event.workOrderId || ""
    }
  };
}
function notifyInventoryEvent(env, ctx, event) {
  const notification = inventoryNotification(event);
  if (notification) scheduleFcm(env, ctx, notification);
}
function notifyLowStock(env, ctx, before, after) {
  if (!lowStockCrossed(before, after)) return;
  scheduleFcm(env, ctx, {
    title: "تنبيه انخفاض المخزون",
    body: `${cleanName(after.name_ar) || "صنف"}: المتبقي ${Number(after.quantity || 0)} (الحد الأدنى ${Number(after.minimum_quantity || 0)})`,
    data: { type:"inventory.low_stock", itemId:after.id, itemName:cleanName(after.name_ar), quantity:after.quantity, minimumQuantity:after.minimum_quantity }
  });
}

// ───────────── إشعار تحديث التطبيق (FCM) ─────────────
// المصدر الوحيد للحقيقة: version.json على GitHub (نفس الملف الذي يفحصه التطبيق). لا يُرسل الرابط في الإشعار؛
// التطبيق يعيد قراءة version.json ويتحقق من الرابط بنفسه قبل أي تنزيل.
const DEFAULT_UPDATE_MANIFEST_URL = "https://raw.githubusercontent.com/alhwas/app-updates/main/inventory/version.json";
const VERSION_PATTERN = /^\d+(?:\.\d+){1,3}$/;
export function compareAppVersions(left, right) {
  const a = String(left).split(".").map(n => BigInt(n)), b = String(right).split(".").map(n => BigInt(n));
  for (let i = 0; i < Math.max(a.length, b.length); i++) {
    const x = a[i] ?? 0n, y = b[i] ?? 0n;
    if (x !== y) return x > y ? 1 : -1;
  }
  return 0;
}
export function parseUpdateManifest(raw) {
  const version = cleanName(raw?.version), link = cleanName(raw?.downloadLink);
  if (!VERSION_PATTERN.test(version)) throw new Error("رقم الإصدار في version.json غير صالح");
  let u; try { u = new URL(link); } catch { throw new Error("رابط التحديث غير صالح"); }
  if (u.protocol !== "https:" || u.hostname !== "github.com" || !u.pathname.includes("/releases/download/") || !/\.apk$/i.test(u.pathname))
    throw new Error("رابط التحديث يجب أن يكون ملف APK على GitHub Releases");
  return { version, downloadLink: link };
}
async function fetchUpdateManifest(env) {
  const url = cleanName(env.UPDATE_MANIFEST_URL) || DEFAULT_UPDATE_MANIFEST_URL;
  const response = await fetch(url, { headers: { Accept: "application/json", "Cache-Control": "no-cache" } });
  if (!response.ok) throw new Error(`تعذر قراءة version.json (HTTP ${response.status})`);
  return parseUpdateManifest(JSON.parse((await response.text()).slice(0, 32768)));
}
// يرسل إشعار التحديث مرة واحدة لكل إصدار، ولا يسجل الإصدار إلا بعد قبول Firebase لكل الأجهزة الصالحة.
export async function announceAppUpdate(env, ctx, manifest, { force = false } = {}) {
  const row = await env.DB.prepare("SELECT value FROM migration_state WHERE key='app_update_notified_version'").first();
  const last = cleanName(row?.value);
  if (!force && last && VERSION_PATTERN.test(last) && compareAppVersions(manifest.version, last) <= 0) {
    return { sent: false, reason: "already_notified", version: manifest.version, lastNotified: last, devices: 0 };
  }

  const restorePreviousState = async () => {
    // لا نمسح قيمة أحدث كتبها تشغيل متزامن آخر.
    if (last) {
      await env.DB.prepare("UPDATE migration_state SET value=?,updated_at=? WHERE key='app_update_notified_version' AND value=?")
        .bind(last, nowIso(), manifest.version).run();
    } else {
      await env.DB.prepare("DELETE FROM migration_state WHERE key='app_update_notified_version' AND value=?")
        .bind(manifest.version).run();
    }
  };

  // الحجز يمنع Cron والطلب اليدوي من إرسال الإصدار نفسه في الوقت ذاته.
  await env.DB.prepare("INSERT OR REPLACE INTO migration_state(key,value,updated_at) VALUES('app_update_notified_version',?,?)")
    .bind(manifest.version, nowIso()).run();
  try {
    const stats = await sendFcmNotification(env, {
      title: "تحديث جديد للنظام المتكامل",
      body: `الإصدار ${manifest.version} متاح الآن. افتح التطبيق للتنزيل والتثبيت.`,
      data: { type: "app.update", version: manifest.version }
    });

    if (stats.devices === 0 || stats.sent === 0) {
      await restorePreviousState();
      return {
        sent: false,
        reason: stats.devices === 0 ? "no_registered_devices" : "no_valid_devices",
        version: manifest.version,
        devices: stats.devices,
        sentCount: stats.sent,
        removedInvalidTokens: stats.removed
      };
    }
    return { sent: true, version: manifest.version, devices: stats.devices, sentCount: stats.sent, removedInvalidTokens: stats.removed };
  } catch (error) {
    await restorePreviousState();
    if (error?.fcmStats) error.message += `; stats=${JSON.stringify(error.fcmStats)}`;
    throw error;
  }
}

// ───────────── v1.0.94: تسليم واستلام الشفت (Handover) ─────────────
// المُسلِّم أي مستخدم مسجّل؛ المستلم مستخدم مسجّل محدد. الحالة: pending → in_progress → completed | partial | returned (أو cancelled قبل الاستلام).
// البطاقة تظهر في الرئيسية للطرفين أثناء التنفيذ، وبعد الإنجاز للمُسلِّم فقط حتى يضغط «اطّلعت» أو تمضي 12 ساعة.
const HANDOVER_ACTIVE = new Set(["pending", "in_progress"]);
const HANDOVER_FINAL = new Set(["completed", "partial", "returned", "expired"]);
const HANDOVER_DEFAULT_HOURS = 12;
const HANDOVER_MAX_HOURS = 72;
export function clampHandoverHours(v) { const n = Math.round(Number(v)); return Number.isFinite(n) && n >= 1 ? Math.min(n, HANDOVER_MAX_HOURS) : HANDOVER_DEFAULT_HOURS; }
// نهاية ظهور التسليم: expires_at، أو وقت الإنشاء + المدة للسجلات القديمة.
export function handoverExpiresMs(row) {
  const e = Date.parse(row?.expires_at || "");
  if (Number.isFinite(e)) return e;
  const c = Date.parse(row?.created_at || "");
  return Number.isFinite(c) ? c + clampHandoverHours(row?.duration_hours) * 3600000 : 0;
}
export function handoverTimedOut(row, nowMs = Date.now()) { return !!row && HANDOVER_ACTIVE.has(row.status) && nowMs >= handoverExpiresMs(row); }
export function cleanHandoverWorks(list) {
  return (Array.isArray(list) ? list : []).slice(0, 40).map((w, i) => {
    const text = cleanName(typeof w === "string" ? w : w && w.text).slice(0, 300);
    const t = cleanName(w && w.time).slice(0, 40);
    return { id: cleanName(w && w.id).slice(0, 24) || `w${i + 1}`, time: Number.isFinite(Date.parse(t)) ? new Date(Date.parse(t)).toISOString() : "", text };
  }).filter(w => w.text).sort((a, b) => (a.time || "").localeCompare(b.time || ""));
}
const HANDOVER_REMIND_MS = 3 * 60 * 60 * 1000;
const HANDOVER_TRASH_MS = 30 * 24 * 60 * 60 * 1000;
// لا يرى التسليم إلا طرفاه والمشرف.
export function canViewHandover(row, who) {
  return !!row && (who?.isAdmin === true || sameUser(row.sender, workOrderActorName(who)) || sameUser(row.receiver, workOrderActorName(who)));
}
function parseJsonArray(value) { try { const a = JSON.parse(value || "[]"); return Array.isArray(a) ? a : []; } catch { return []; } }
function cleanPhotoList(list) {
  return (Array.isArray(list) ? list : []).map(u => cleanName(u)).filter(u => { try { return u.length <= 2048 && new URL(u).protocol === "https:"; } catch { return false; } }).slice(0, 12);
}
const sameUser = (a, b) => !!cleanName(a) && cleanName(a).toLowerCase() === cleanName(b).toLowerCase();
// 1.0.103: يظهر التسليم على الرئيسية طوال مدته فقط (افتراضي 12 ساعة من الإرسال) ثم يختفي ويبقى في السجل.
export function handoverHomeVisible(row, userName, nowMs = Date.now()) {
  if (!row || !cleanName(userName) || row.deleted_at) return false;
  if (nowMs >= handoverExpiresMs(row)) return false;
  if (HANDOVER_ACTIVE.has(row.status)) return sameUser(row.sender, userName) || sameUser(row.receiver, userName);
  // بعد الإغلاق: يبقى عند المُسلِّم حتى «اطّلعت» أو انتهاء المدة، ويختفي عند المستلم.
  if (HANDOVER_FINAL.has(row.status) && row.status !== "expired") return sameUser(row.sender, userName) && !row.acknowledged_at;
  return false;
}
function handoverFromRow(row, userName, nowMs = Date.now()) {
  const items = parseJsonArray(row.items_json).filter(x => x && typeof x === "object").map(x => ({
    id: String(x.id || ""), text: cleanName(x.text), done: x.done === true,
    doneBy: cleanName(x.doneBy), doneAt: cleanName(x.doneAt), comment: cleanName(x.comment),
    urgent: x.urgent === true, isNew: x.isNew === true
  }));
  const created = Date.parse(row.created_at || "");
  const works = cleanHandoverWorks(parseJsonArray(row.works_json));
  const checklists = cleanChecklistRefs(parseJsonArray(row.checklists_json));
  const expiresMs = handoverExpiresMs(row);
  return {
    id: Number(row.id), clientId: row.client_id || "", equipment: row.equipment || "", assetId: row.asset_id == null ? null : Number(row.asset_id), assetCode: row.asset_code || "",
    title: row.title || "", note: row.note || "", priority: row.priority || "normal", sender: row.sender || "", receiver: row.receiver || "",
    status: handoverTimedOut(row, nowMs) ? "expired" : (row.status || "pending"), items, works, checklists, kind: items.length ? "tasks" : "report",
    durationHours: clampHandoverHours(row.duration_hours), expiresAt: expiresMs ? new Date(expiresMs).toISOString() : "", doneCount: items.filter(x => x.done).length, totalCount: items.length,
    photosBefore: parseJsonArray(row.photos_before), photosAfter: parseJsonArray(row.photos_after),
    receiverComment: row.receiver_comment || "", closeReason: row.close_reason || "",
    acceptedAt: row.accepted_at || "", completedAt: row.completed_at || "", acknowledgedAt: row.acknowledged_at || "",
    createdAt: row.created_at || "", updatedAt: row.updated_at || "",
    deletedAt: row.deleted_at || "", deletedBy: row.deleted_by || "",
    purgeAt: row.deleted_at && Number.isFinite(Date.parse(row.deleted_at)) ? new Date(Date.parse(row.deleted_at) + HANDOVER_TRASH_MS).toISOString() : "",
    overdue: row.status === "pending" && Number.isFinite(created) && nowMs - created >= HANDOVER_REMIND_MS,
    homeVisible: handoverHomeVisible(row, userName, nowMs)
  };
}
export function mergeHandoverItems(current, submitted, actor, stamp) {
  const byId = new Map((Array.isArray(submitted) ? submitted : []).filter(x => x && typeof x === "object").map(x => [String(x.id), x]));
  return current.map(item => {
    const s = byId.get(String(item.id));
    if (!s) return item;
    const next = { ...item, comment: cleanName(s.comment).slice(0, 500) };
    if (s.done === true && !item.done) { next.done = true; next.doneBy = actor; next.doneAt = stamp; }
    else if (s.done !== true && item.done) { next.done = false; next.doneBy = ""; next.doneAt = ""; }
    return next;
  });
}
export function handoverNotification(row, type) {
  // منذ 1.0.95 لا توجد خانة معدة: عنوان المهام هو الموضوع، والمعدة تبقى للسجلات القديمة فقط.
  const firstItem = parseJsonArray(row.items_json).find(x => x && cleanName(x.text));
  const isReport = !parseJsonArray(row.items_json).length && cleanHandoverWorks(parseJsonArray(row.works_json)).length > 0;
  const equipment = cleanName(row.equipment) || cleanName(row.title) || (firstItem ? cleanName(firstItem.text) : "") || (isReport ? "تقرير أعمال الشفت" : "مهام عمل");
  const work = cleanName(row.equipment) ? cleanName(row.title) : "";
  const comment = cleanName(row.receiver_comment).slice(0, 120);
  const reason = cleanName(row.close_reason).slice(0, 120);
  const items = parseJsonArray(row.items_json);
  const done = items.filter(x => x && x.done === true).length;
  const map = {
    "handover.new": isReport ? ["تقرير أعمال الشفت", `${cleanName(row.sender)} أرسل لك ما أنجزه: ${equipment}`] : ["تسليم عمل جديد", `${cleanName(row.sender)} سلّمك: ${equipment}${work ? " — " + work : ""}`],
    "handover.updated": ["تم تحديث التسليم", `${cleanName(row.sender)} عدّل: ${equipment}`],
    "handover.seen": ["اطُّلع على تقريرك", `${cleanName(row.receiver)} اطّلع على: ${equipment}`],
    "handover.expired": ["انتهت مدة التسليم", `${equipment} — لم يُغلق خلال ${clampHandoverHours(row.duration_hours)} ساعة (${cleanName(row.receiver)})`],
    "handover.reminder": ["تذكير: تسليم بانتظار الاستلام", `${equipment}${work ? " — " + work : ""} (من ${cleanName(row.sender)})`],
    "handover.accepted": ["تم استلام العمل", `${cleanName(row.receiver)} استلم: ${equipment}`],
    "handover.completed": ["تم إنجاز العمل", `${cleanName(row.receiver)} أنجز: ${equipment}${comment ? " — " + comment : ""}`],
    "handover.partial": ["إنجاز جزئي للتسليم", `${cleanName(row.receiver)} أنجز ${done} من ${items.length} نقاط: ${equipment}${reason ? " — " + reason : ""}`],
    "handover.returned": ["أُرجع التسليم", `${cleanName(row.receiver)} أرجع: ${equipment}${reason ? " — " + reason : ""}`],
    "handover.cancelled": ["أُلغي التسليم", `${cleanName(row.sender)} ألغى تسليم: ${equipment}`]
  };
  const [title, body] = map[type] || ["تسليم الشفت", equipment];
  return { title, body: body.slice(0, 220), data: { type, handoverId: String(row.id), title, summary: body.slice(0, 220), equipment, status: row.status || "" } };
}
// مرجع عشوائي قصير العمر لفتح السجل من الإشعار دون إرسال معرّف أمر العمل نفسه داخل الحمولة.
async function withOpenRef(env, notification, entityType, entityId) {
  if (!notification || !entityId) return notification;
  try {
    const token = crypto.randomUUID().replace(/-/g, "");
    await env.DB.prepare("INSERT INTO notification_refs(token,entity_type,entity_id,created_at) VALUES(?,?,?,?)").bind(token, entityType, String(entityId), nowIso()).run();
    notification.data = { ...(notification.data || {}), openRef: token };
  } catch (_) { /* الإشعار يُرسل حتى لو تعذر إنشاء المرجع */ }
  return notification;
}
async function handoverEvent(env, id, action, actor, details = "") {
  await env.DB.prepare("INSERT INTO shift_handover_events(handover_id,action,actor,details,created_at) VALUES(?,?,?,?,?)")
    .bind(Number(id), action, cleanName(actor), String(details || "").slice(0, 600), nowIso()).run();
}
async function purgeHandoverTrash(env, before) {
  const rows = (await env.DB.prepare("SELECT id FROM shift_handovers WHERE deleted_at IS NOT NULL AND deleted_at<?").bind(before).all()).results || [];
  for (const r of rows) {
    await env.DB.batch([
      env.DB.prepare("DELETE FROM shift_handover_events WHERE handover_id=?").bind(r.id),
      env.DB.prepare("DELETE FROM shift_handovers WHERE id=? AND deleted_at IS NOT NULL").bind(r.id)
    ]);
  }
  return rows.length;
}
// 1.0.103: التسليم الذي انتهت مدته دون إغلاق يصبح «انتهت المدة» ويُبلَّغ المُسلِّم.
export async function expireHandovers(env, nowMs = Date.now()) {
  const rows = (await env.DB.prepare("SELECT * FROM shift_handovers WHERE status IN ('pending','in_progress') AND deleted_at IS NULL ORDER BY id LIMIT 500").all()).results || [];
  let n = 0;
  for (const row of rows) {
    if (!handoverTimedOut(row, nowMs)) continue;
    const at = new Date(handoverExpiresMs(row)).toISOString();
    const r = await env.DB.prepare("UPDATE shift_handovers SET status='expired',completed_at=?,updated_at=? WHERE id=? AND status IN ('pending','in_progress')").bind(at, nowIso(), row.id).run();
    if (Number(r.meta?.changes || 0) > 0) {
      n++;
      await handoverEvent(env, row.id, "expired", "system", `انتهت المدة (${clampHandoverHours(row.duration_hours)} ساعة)`);
      if (parseJsonArray(row.items_json).length) await sendFcmNotification(env, handoverNotification({ ...row, status: "expired" }, "handover.expired"), { users: [row.sender] }).catch(() => {});
    }
  }
  return n;
}
async function remindPendingHandovers(env, ctx) {
  const cutoff = new Date(Date.now() - HANDOVER_REMIND_MS).toISOString();
  await expireHandovers(env);
  const rows = (await env.DB.prepare("SELECT * FROM shift_handovers WHERE status='pending' AND reminded_at IS NULL AND deleted_at IS NULL AND created_at<=? ORDER BY id LIMIT 50").bind(cutoff).all()).results || [];
  for (const row of rows) {
    if (handoverTimedOut(row)) continue;
    const r = await env.DB.prepare("UPDATE shift_handovers SET reminded_at=? WHERE id=? AND reminded_at IS NULL AND status='pending'").bind(nowIso(), row.id).run();
    if (Number(r.meta?.changes || 0) > 0) {
      await handoverEvent(env, row.id, "reminder", "system", "تذكير المستلم بعد 3 ساعات");
      await sendFcmNotification(env, handoverNotification(row, "handover.reminder"), { users: [row.receiver] }).catch(() => {});
    }
  }
  await purgeHandoverTrash(env, new Date(Date.now() - HANDOVER_TRASH_MS).toISOString());
  await env.DB.prepare("DELETE FROM notification_refs WHERE created_at<?").bind(new Date(Date.now() - 45 * 24 * 60 * 60 * 1000).toISOString()).run();
}
async function performHandoverCreate(env, ctx, who, x) {
  const me = workOrderActorName(who);
  const notify = (row, type, users) => scheduleFcm(env, ctx, handoverNotification(row, type), { users });
  const equipment = cleanName(x.equipment).slice(0, 160);
  const title = cleanName(x.title).slice(0, 200);
  const note = cleanName(x.note).slice(0, 2000);
  const priority = cleanName(x.priority) === "urgent" ? "urgent" : "normal";
  const receiverInput = cleanName(x.receiver);
  const rawItems = (Array.isArray(x.items) ? x.items : []).map(i => ({ text: cleanName(typeof i === "string" ? i : i && i.text).slice(0, 300), urgent: !!(i && typeof i === "object" && i.urgent === true) })).filter(i => i.text).slice(0, 30);
  const texts = rawItems.map(i => i.text);
  const works = cleanHandoverWorks(x.works);
  const checklistRefs = cleanChecklistRefs(x.checklists);
  const durationHours = clampHandoverHours(x.durationHours);
  if (!title && !texts.length && !works.length && !checklistRefs.length) return json({ status: "error", message: "أضف عملًا أنجزته أو مهمة للشفت التالي" }, 400);
  const clientId = cleanName(x.clientId).slice(0, 80);
  if (clientId) {
    const existing = await env.DB.prepare("SELECT * FROM shift_handovers WHERE client_id=?").bind(clientId).first();
    if (existing) return sameUser(existing.sender, me) ? json({ status: "success", handover: handoverFromRow(existing, me), duplicate: true }) : json({ status: "error", message: "معرّف التسليم مستخدم" }, 409);
  }
  if (!receiverInput) return json({ status: "error", message: "اختر المستلم" }, 400);
  const receiverRow = await env.DB.prepare("SELECT userName, isAdmin, COALESCE(account_role,'member') AS account_role FROM users WHERE lower(userName)=lower(?)").bind(receiverInput).first();
  if (!receiverRow) return json({ status: "error", message: "المستلم غير مسجّل في النظام" }, 400);
  // 1.0.172: التسليم بين المنفذين فقط؛ حساب المراقب لا يستلم تسليمات.
  if (Number(receiverRow.isAdmin) !== 1 && cleanName(receiverRow.account_role) === "viewer") return json({ status: "error", message: "لا يمكن التسليم لحساب مراقبة" }, 400);
  // 1.0.100: الموظف لا يسلّم مهامًا للمشرف؛ المشرف وحده يرسل للجميع.
  if (Number(receiverRow.isAdmin) === 1 && who.isAdmin !== true) return json({ status: "error", message: "لا يمكن تسليم المهام للمشرف" }, 403);
  if (sameUser(receiverRow.userName, me)) return json({ status: "error", message: "لا يمكنك تسليم العمل لنفسك" }, 400);
  // تقرير أعمال فقط (بلا مهام) لا يحتاج نقاطًا؛ المستلم يطّلع عليه.
  const items = (rawItems.length ? rawItems : (works.length || checklistRefs.length ? [] : [{ text: title, urgent: false }])).map((t, i) => ({ id: `p${i + 1}`, text: t.text, urgent: t.urgent, done: false, doneBy: "", doneAt: "", comment: "" }));
  const priorityFinal = priority === "urgent" || items.some(i => i.urgent) ? "urgent" : "normal";
  const assetId = Number(x.assetId || x.asset_id) > 0 ? Number(x.assetId || x.asset_id) : null;
  const stamp = nowIso();
  const expiresAt = new Date(Date.parse(stamp) + durationHours * 3600000).toISOString();
  const r = await env.DB.prepare(`INSERT INTO shift_handovers(client_id,equipment,asset_id,asset_code,title,note,priority,sender,receiver,status,items_json,photos_before,photos_after,created_at,updated_at,works_json,duration_hours,expires_at)
    VALUES(?,?,?,?,?,?,?,?,?,'pending',?,?,'[]',?,?,?,?,?)`).bind(clientId || null, equipment, assetId, cleanName(x.assetCode || x.asset_code).slice(0, 80), title, note, priorityFinal, me, receiverRow.userName,
    JSON.stringify(items), JSON.stringify(cleanPhotoList(x.photos || x.photosBefore)), stamp, stamp, JSON.stringify(works), durationHours, expiresAt).run();
  if (checklistRefs.length) await env.DB.prepare("UPDATE shift_handovers SET checklists_json=? WHERE id=?").bind(JSON.stringify(checklistRefs), r.meta?.last_row_id).run();
  const row = await env.DB.prepare("SELECT * FROM shift_handovers WHERE id=?").bind(r.meta?.last_row_id).first();
  await handoverEvent(env, row.id, "created", me, `سُلّم إلى ${row.receiver}`);
  notify(row, "handover.new", [row.receiver]);
  return json({ status: "success", handover: handoverFromRow(row, me) }, 201);
}
// v1.0.95: عمليات التسليم المحفوظة بدون إنترنت تصل عبر /offline/operations بمعرّف عملية ثابت؛
// النتيجة الناجحة تُسجَّل في offline_operations فلا تُنفَّذ مرتين عند إعادة الإرسال.
// ───────── 1.0.175: الفحص لست ─────────
// سجل الفحص يحمل نسخة من أسماء النوع والمواقع والأجزاء وقت التنفيذ، فتعديل القوالب لاحقًا لا يغيّر الفحصات السابقة.
function cleanChecklistData(x) {
  const sections = (Array.isArray(x && x.sections) ? x.sections : []).slice(0, 40).map(sec => ({
    id: cleanName(sec && sec.id).slice(0, 40), name: cleanName(sec && sec.name).slice(0, 120), name_en: cleanName(sec && sec.name_en).slice(0, 120),
    image: cleanPhotoList([sec && sec.image])[0] || "",
    parts: (Array.isArray(sec && sec.parts) ? sec.parts : []).slice(0, 80).map(p => {
      const status = cleanName(p && p.status);
      const out = { id: cleanName(p && p.id).slice(0, 40), name: cleanName(p && p.name).slice(0, 160), name_en: cleanName(p && p.name_en).slice(0, 160), image: cleanPhotoList([p && p.image])[0] || "", status: status === "ok" || status === "fault" || status === "na" ? status : "" };
      if (out.status === "fault") {
        const sev = cleanName(p && p.severity);
        out.reason = cleanName(p && p.reason).slice(0, 80); out.severity = sev === "low" || sev === "stop" ? sev : "fix";
        out.note = cleanName(p && p.note).slice(0, 500); out.photos = cleanPhotoList(p && p.photos).slice(0, 4);
      }
      return out;
    }).filter(p => p.name)
  })).filter(sec => sec.name && sec.parts.length);
  const groups = (Array.isArray(x && x.groups) ? x.groups : []).slice(0, 10).map(g => cleanName(g).slice(0, 80)).filter(Boolean);
  const crew = (Array.isArray(x && x.crew) ? x.crew : []).slice(0, 12).map(m => ({ name: cleanName(m && m.name).slice(0, 60), role: cleanName(m && m.role).slice(0, 60), role_en: cleanName(m && m.role_en).slice(0, 60) })).filter(m => m.name);
  return { sections, groups, crew };
}
function checklistFromRow(row) {
  let data = {}; try { data = JSON.parse(row.data || "{}"); } catch {}
  return { id: Number(row.id), clientId: row.client_id || "", templateId: row.template_id || "", title: row.title || "", createdBy: row.created_by || "",
    createdAt: row.created_at || "", okCount: Number(row.ok_count || 0), faultCount: Number(row.fault_count || 0), totalCount: Number(row.total_count || 0),
    groups: Array.isArray(data.groups) ? data.groups : [], crew: Array.isArray(data.crew) ? data.crew : [], sections: Array.isArray(data.sections) ? data.sections : [] };
}
async function performChecklistCreate(env, who, x) {
  const me = workOrderActorName(who);
  if (!me) return json({ status: "error", message: "تسجيل الدخول مطلوب" }, 401);
  const clientId = cleanName(x && x.clientId).slice(0, 80);
  const title = cleanName(x && x.title).slice(0, 120);
  if (!clientId || !title) return json({ status: "error", message: "بيانات الفحص ناقصة" }, 400);
  const existing = await env.DB.prepare("SELECT * FROM checklists WHERE client_id=?").bind(clientId).first();
  if (existing) return sameUser(existing.created_by, me) ? json({ status: "success", checklist: checklistFromRow(existing), duplicate: true }) : json({ status: "error", message: "معرّف الفحص مستخدم" }, 409);
  const data = cleanChecklistData(x);
  const parts = data.sections.flatMap(s => s.parts);
  if (!parts.length) return json({ status: "error", message: "لا توجد أجزاء في الفحص" }, 400);
  const at = Number.isFinite(Date.parse(cleanName(x.createdAt))) ? new Date(Date.parse(cleanName(x.createdAt))).toISOString() : nowIso();
  await env.DB.prepare("INSERT INTO checklists(client_id,template_id,title,created_by,created_at,data,ok_count,fault_count,total_count) VALUES(?,?,?,?,?,?,?,?,?)")
    .bind(clientId, cleanName(x.templateId).slice(0, 60), title, me, at, JSON.stringify(data), parts.filter(p => p.status === "ok").length, parts.filter(p => p.status === "fault").length, parts.length).run();
  const row = await env.DB.prepare("SELECT * FROM checklists WHERE client_id=?").bind(clientId).first();
  return json({ status: "success", checklist: checklistFromRow(row) }, 201);
}
/** بطاقات الملخص المرفقة بالتسليم (حتى 5). */
function cleanChecklistRefs(list) {
  return (Array.isArray(list) ? list : []).slice(0, 5).map(c => ({
    clientId: cleanName(c && c.clientId).slice(0, 80), id: Number(c && c.id) > 0 ? Number(c.id) : 0, title: cleanName(c && c.title).slice(0, 120), groups: cleanName(c && c.groups).slice(0, 200), stop: Math.max(0, Math.round(Number(c && c.stop) || 0)),
    ok: Math.max(0, Math.round(Number(c && c.ok) || 0)), fault: Math.max(0, Math.round(Number(c && c.fault) || 0)), total: Math.max(0, Math.round(Number(c && c.total) || 0)),
    at: Number.isFinite(Date.parse(cleanName(c && c.at))) ? new Date(Date.parse(cleanName(c && c.at))).toISOString() : ""
  })).filter(c => c.clientId && c.title);
}
// ───────── 1.0.177: «مركز التحكم» للأدمن — طلب واحد عند فتح الصفحة يجمع ما يحتاج تدخلًا ونشاط الطاقم وصحة النظام ─────────
const OPEN_WO_SQL = "lower(status) NOT IN ('closed','completed','cancelled','canceled','done','approved')";
// الاستهلاك لمركز التحكم: من آخر قراءة محفوظة؛ «تحديث» من الأدمن يقرأ من Cloudflare الآن.
async function adminUsage(env, force) {
  let u; try { u = await checkUsage(env, force); } catch (e) { u = { enabled: true, error: String(e && e.message || "unknown").slice(0, 160) }; }
  return { ...u, limits: USAGE_LIMITS };
}
async function adminOverview(request, env) {
  const url = new URL(request.url);
  if (!hasAdminRole(request)) return json({ status: "error", message: "غير مصرح: للأدمن فقط" }, 403);
  const now = Date.now(), iso = (ms) => new Date(ms).toISOString();
  const weekAgo = iso(now - 7 * 86400000), lateBefore = iso(now - 3 * 86400000), today = iso(now).slice(0, 10);
  const one = async (sql, ...a) => (await env.DB.prepare(sql).bind(...a).first()) || {};
  const all = async (sql, ...a) => ((await env.DB.prepare(sql).bind(...a).all()).results) || [];
  // فحوصات الأسبوع: أعطال «إيقاف العمل» + من فحص
  const checks = await all("SELECT id,title,created_by,created_at,data FROM checklists WHERE deleted_at IS NULL AND created_at>=? ORDER BY created_at DESC LIMIT 300", weekAgo);
  const stopItems = []; const checksBy = {};
  for (const c of checks) {
    const by = cleanName(c.created_by).toLowerCase(); checksBy[by] = (checksBy[by] || 0) + 1;
    let n = 0; try { for (const s of (JSON.parse(c.data || "{}").sections || [])) for (const p of (s.parts || [])) if (p && p.status === "fault" && p.severity === "stop") n++; } catch (_) {}
    if (n > 0) stopItems.push({ id: c.id, title: c.title, by: c.created_by, at: c.created_at, count: n });
  }
  const wo = await one(`SELECT SUM(CASE WHEN ${OPEN_WO_SQL} THEN 1 ELSE 0 END) open, SUM(CASE WHEN ${OPEN_WO_SQL} AND datetime(created_at) < datetime(?) THEN 1 ELSE 0 END) late, SUM(CASE WHEN ${OPEN_WO_SQL} AND priority IN ('urgent','high') THEN 1 ELSE 0 END) urgent FROM maintenance_work_orders`, lateBefore);
  const ho = await one("SELECT COUNT(*) n FROM shift_handovers WHERE deleted_at IS NULL AND status='pending' AND (expires_at IS NULL OR expires_at > ?)", iso(now));
  const low = await all("SELECT name_ar, quantity, minimum_quantity FROM inventory_items WHERE active=1 AND quantity <= MAX(0, minimum_quantity) ORDER BY quantity ASC LIMIT 6");
  const lowCount = await one("SELECT COUNT(*) n FROM inventory_items WHERE active=1 AND quantity <= MAX(0, minimum_quantity)");
  let errors = 0; try { errors = Number((await one("SELECT COUNT(*) n FROM app_errors WHERE status='open' AND last_seen>=?", weekAgo)).n || 0); } catch (_) {}
  // الطاقم: الحسابات + زيارات اليوم + آخر نشاط + فحوصات الأسبوع
  const users = await all("SELECT userName, isAdmin, COALESCE(job_title,'') job_title, COALESCE(account_role,'member') account_role FROM users ORDER BY userName");
  const visits = {}; for (const r of await all("SELECT lower(user_name) u, COUNT(*) n FROM app_visits WHERE visit_date=? GROUP BY lower(user_name)", today)) visits[r.u] = Number(r.n || 0);
  const seen = {}; try { for (const r of await all("SELECT lower(user_name) u, MAX(last_used_at) t FROM auth_sessions GROUP BY lower(user_name)")) seen[r.u] = r.t || ""; } catch (_) {}
  const crew = users.map(u => { const k = cleanName(u.userName).toLowerCase(); return { name: u.userName, title: u.job_title, admin: Number(u.isAdmin) === 1, viewer: u.account_role === "viewer", visitsToday: visits[k] || 0, lastSeen: seen[k] || "", checksWeek: checksBy[k] || 0 }; });
  return json({ status: "success", generatedAt: iso(now),
    attention: { stop: { count: stopItems.reduce((a, b) => a + b.count, 0), checks: stopItems.slice(0, 10) },
      workOrders: { open: Number(wo.open || 0), late: Number(wo.late || 0), urgent: Number(wo.urgent || 0) },
      handovers: { pending: Number(ho.n || 0) }, lowStock: { count: Number(lowCount.n || 0), items: low.map(r => ({ name: r.name_ar, qty: Number(r.quantity || 0), min: Number(r.minimum_quantity || 0) })) },
      errors: { open: errors } },
    crew, system: { build: "1.0.176-usage-watch", schema: SCHEMA_VERSION, checksWeek: checks.length },
    usage: await adminUsage(env, url.searchParams.get("usage") === "refresh") });
}

async function handleChecklistRoute(request, env, path, url) {
  if (path !== "/checklists" && !path.startsWith("/checklists/")) return null;
  const who = request.__who || {};
  const me = workOrderActorName(who);
  if (!who.ok || !me) return json({ status: "error", message: "تسجيل الدخول مطلوب" }, 401);
  if (path === "/checklists" && request.method === "GET") {
    const limit = Math.min(300, Math.max(1, Number(url.searchParams.get("limit")) || 120));
    const rows = (await env.DB.prepare("SELECT * FROM checklists WHERE deleted_at IS NULL ORDER BY created_at DESC, id DESC LIMIT ?").bind(limit).all()).results || [];
    return json({ status: "success", checklists: rows.map(checklistFromRow) });
  }
  const byClient = path.match(/^\/checklists\/client\/([A-Za-z0-9_.:-]{1,80})$/);
  if (byClient && request.method === "GET") {
    const row = await env.DB.prepare("SELECT * FROM checklists WHERE client_id=? AND deleted_at IS NULL").bind(byClient[1]).first();
    return row ? json({ status: "success", checklist: checklistFromRow(row) }) : json({ status: "error", message: "الفحص غير موجود" }, 404);
  }
  const del = path.match(/^\/checklists\/(\d+)$/);
  if (del && request.method === "DELETE") {
    const row = await env.DB.prepare("SELECT * FROM checklists WHERE id=? AND deleted_at IS NULL").bind(Number(del[1])).first();
    if (!row) return json({ status: "error", message: "الفحص غير موجود" }, 404);
    if (who.isAdmin !== true && !sameUser(row.created_by, me)) return json({ status: "error", message: "الحذف لصاحب الفحص أو الإدارة فقط" }, 403);
    await env.DB.prepare("UPDATE checklists SET deleted_at=?, deleted_by=? WHERE id=?").bind(nowIso(), me, row.id).run();
    return json({ status: "success", deletedId: Number(row.id) });
  }
  return json({ status: "error", message: "المسار غير موجود" }, 404);
}
async function handleOfflineHandover(env, ctx, who, op) {
  const actor = workOrderActorName(who);
  const operationId = cleanName(op.operationId || op.operation_id);
  const type = cleanName(op.type);
  const eventAt = cleanName(op.eventAt || op.event_at) || nowIso();
  const payload = op.payload && typeof op.payload === "object" ? op.payload : {};
  if (!actor) return json({ ok: false, status: "error", message: "تسجيل الدخول مطلوب" }, 401);
  if (!operationId || operationId.length > 160) return json({ ok: false, status: "error", message: "معرّف العملية غير صالح" }, 400);
  const requestHash = await offlineRequestHash({ type, eventAt, payload });
  const previous = await env.DB.prepare("SELECT actor, request_hash, result FROM offline_operations WHERE operation_id=?").bind(operationId).first();
  if (previous) {
    if (!sameUser(previous.actor, actor) || cleanName(previous.request_hash) !== requestHash) return json({ ok: false, status: "error", conflict: true, message: "أُعيد استخدام معرّف العملية بمحتوى مختلف" }, 409);
    let result = {}; try { result = JSON.parse(previous.result || "{}"); } catch {}
    return json({ ...result, ok: true, duplicate: true });
  }
  let response;
  if (type === "handover_create") {
    const x = payload.handover && typeof payload.handover === "object" ? { ...payload.handover } : {};
    x.clientId = cleanName(x.clientId) || operationId;
    response = await performHandoverCreate(env, ctx, who, x);
  } else if (type === "handover_action") {
    const action = cleanName(payload.action);
    if (!["accept", "progress", "complete", "return", "acknowledge", "cancel", "delete", "edit"].includes(action) || !(Number(payload.id) > 0))
      return json({ ok: false, status: "error", message: "عملية تسليم غير صالحة" }, 400);
    response = await performHandoverAction(env, ctx, who, Number(payload.id), action, payload.body && typeof payload.body === "object" ? payload.body : {});
  } else if (type === "handover_checklist") {
    // 1.0.175: الفحص يمر بنفس طابور التسليم (صور «معطل» المحفوظة بدون إنترنت تُرفع قبله).
    const x = payload.checklist && typeof payload.checklist === "object" ? { ...payload.checklist } : {};
    x.clientId = cleanName(x.clientId) || operationId;
    response = await performChecklistCreate(env, who, x);
  } else return json({ ok: false, status: "error", message: "نوع عملية المزامنة غير مدعوم" }, 400);
  const data = await response.clone().json().catch(() => ({}));
  if (response.status >= 200 && response.status < 300) {
    const result = { status: "success", type, eventAt, handover: data.handover || null, ...(data.checklist ? { checklist: data.checklist } : {}) };
    await env.DB.prepare("INSERT OR IGNORE INTO offline_operations(operation_id,actor,operation_type,event_at,received_at,request_hash,result) VALUES(?,?,?,?,?,?,?)")
      .bind(operationId, actor, type, eventAt, nowIso(), requestHash, JSON.stringify(result)).run();
    return json({ ...result, ok: true, duplicate: false });
  }
  return json({ ok: false, ...data, conflict: response.status === 409 }, response.status);
}
async function handleHandoverRoute(request, env, ctx, path, url, body) {
  if (path === "/notifications/ref" || path.startsWith("/notifications/ref/")) {
    if (request.method !== "GET") return null;
    const token = cleanName(path.split("/")[3]);
    if (!/^[a-f0-9]{32}$/.test(token)) return json({ status: "error", message: "مرجع الإشعار غير صالح" }, 400);
    const ref = await env.DB.prepare("SELECT entity_type,entity_id FROM notification_refs WHERE token=?").bind(token).first();
    if (!ref) return json({ status: "error", message: "انتهت صلاحية مرجع الإشعار" }, 404);
    return json({ status: "success", type: ref.entity_type, id: ref.entity_id });
  }
  if (path !== "/handovers" && !path.startsWith("/handovers/")) return null;
  const who = request.__who || {};
  const me = workOrderActorName(who);
  if (!who.ok || !me) return json({ status: "error", message: "تسجيل الدخول مطلوب" }, 401);
  const notify = (row, type, users) => scheduleFcm(env, ctx, handoverNotification(row, type), { users });

  if (path === "/handovers" && request.method === "GET") {
    // المشرف يرى الكل؛ غيره يرى ما أرسله أو استلمه فقط. المحذوف في السلة لا يظهر هنا.
    const recent = (who.isAdmin === true
      ? await env.DB.prepare("SELECT * FROM shift_handovers WHERE deleted_at IS NULL ORDER BY id DESC LIMIT 300").all()
      : await env.DB.prepare("SELECT * FROM shift_handovers WHERE deleted_at IS NULL AND (lower(sender)=lower(?) OR lower(receiver)=lower(?)) ORDER BY id DESC LIMIT 300").bind(me, me).all()).results || [];
    // التسليمات الجارية الخاصة بي تُضاف دائمًا حتى لو كانت أقدم من آخر 300.
    const mine = (await env.DB.prepare("SELECT * FROM shift_handovers WHERE deleted_at IS NULL AND status IN ('pending','in_progress') AND (lower(sender)=lower(?) OR lower(receiver)=lower(?))").bind(me, me).all()).results || [];
    const byId = new Map([...recent, ...mine].map(r => [Number(r.id), r]));
    const nowMs = Date.now();
    const list = [...byId.values()].sort((a, b) => Number(b.id) - Number(a.id)).map(r => handoverFromRow(r, me, nowMs));
    return json({ status: "success", handovers: list, serverTime: nowIso() });
  }
  if (path === "/handovers" && request.method === "POST") {
    return await performHandoverCreate(env, ctx, who, body.handover && typeof body.handover === "object" ? body.handover : body);
  }
  if (path === "/handovers/trash" && request.method === "GET") {
    if (who.isAdmin !== true) return json({ status: "error", message: "سلة المحذوفات للمشرف فقط" }, 403);
    const rows = (await env.DB.prepare("SELECT * FROM shift_handovers WHERE deleted_at IS NOT NULL ORDER BY deleted_at DESC LIMIT 500").all()).results || [];
    return json({ status: "success", handovers: rows.map(r => handoverFromRow(r, me)), retentionDays: 30 });
  }
  if (path === "/handovers/trash/empty" && request.method === "POST") {
    if (who.isAdmin !== true) return json({ status: "error", message: "سلة المحذوفات للمشرف فقط" }, 403);
    const removed = await purgeHandoverTrash(env, "9999-12-31T23:59:59.999Z");
    await audit(env, "shift_handover", "trash", "empty", me, null, { removed });
    return json({ status: "success", removed });
  }
  const m = path.match(/^\/handovers\/(\d+)(?:\/(accept|progress|complete|return|acknowledge|cancel|delete|restore|purge|edit))?$/);
  if (!m) return json({ status: "error", message: "المسار غير موجود" }, 404);
  const id = Number(m[1]), action = m[2] || "";
  if (!action && request.method === "GET") {
    const row = await env.DB.prepare("SELECT * FROM shift_handovers WHERE id=?").bind(id).first();
    if (!row || (row.deleted_at && who.isAdmin !== true)) return json({ status: "error", message: "التسليم غير موجود" }, 404);
    if (!canViewHandover(row, who)) return json({ status: "error", message: "غير مصرح: التسليم لطرفيه والمشرف فقط" }, 403);
    const events = (await env.DB.prepare("SELECT action,actor,details,created_at FROM shift_handover_events WHERE handover_id=? ORDER BY id").bind(id).all()).results || [];
    // يساعد المُسلِّم على معرفة سبب عدم وصول الإشعار: المستلم لم يفتح التطبيق بحسابه على أي جهاز.
    const devices = await env.DB.prepare("SELECT COUNT(*) n FROM push_devices WHERE lower(user_name)=lower(?)").bind(row.receiver).first();
    return json({ status: "success", handover: { ...handoverFromRow(row, me), receiverDevices: Number(devices?.n || 0) }, events });
  }
  if (!action || request.method !== "POST") return json({ status: "error", message: "المسار غير موجود" }, 404);
  return await performHandoverAction(env, ctx, who, id, action, body);
}
async function performHandoverAction(env, ctx, who, id, action, body) {
  const me = workOrderActorName(who);
  const notify = (row, type, users) => scheduleFcm(env, ctx, handoverNotification(row, type), { users });
  const row = await env.DB.prepare("SELECT * FROM shift_handovers WHERE id=?").bind(id).first();
  if (!row) return json({ status: "error", message: "التسليم غير موجود" }, 404);
  if (action === "restore" || action === "purge") {
    if (who.isAdmin !== true) return json({ status: "error", message: "للمشرف فقط" }, 403);
    if (!row.deleted_at) return json({ status: "error", message: "التسليم ليس في سلة المحذوفات" }, 409);
    if (action === "purge") {
      await env.DB.batch([
        env.DB.prepare("DELETE FROM shift_handover_events WHERE handover_id=?").bind(id),
        env.DB.prepare("DELETE FROM shift_handovers WHERE id=?").bind(id)
      ]);
      await audit(env, "shift_handover", id, "purge", me, { title: row.title, sender: row.sender, receiver: row.receiver }, null);
      return json({ status: "success", purged: true, id });
    }
    await env.DB.prepare("UPDATE shift_handovers SET deleted_at=NULL,deleted_by='' WHERE id=?").bind(id).run();
    await handoverEvent(env, id, "restored", me);
    return json({ status: "success", handover: handoverFromRow(await env.DB.prepare("SELECT * FROM shift_handovers WHERE id=?").bind(id).first(), me) });
  }
  if (row.deleted_at) {
    // حذف مكرر من الانتظار لا يُعدّ خطأ؛ أي إجراء آخر على تسليم محذوف يُرفض.
    if (action === "delete" && (sameUser(row.sender, me) || who.isAdmin === true)) return json({ status: "success", handover: handoverFromRow(row, me) });
    return json({ status: "error", message: "حُذف هذا التسليم" }, 410);
  }
  if (action === "delete") {
    if (!sameUser(row.sender, me) && who.isAdmin !== true) return json({ status: "error", message: "الحذف للمُسلِّم أو المشرف فقط" }, 403);
    const stamp = nowIso();
    await env.DB.prepare("UPDATE shift_handovers SET deleted_at=?,deleted_by=?,updated_at=? WHERE id=?").bind(stamp, me, stamp, id).run();
    await handoverEvent(env, id, "deleted", me, "نُقل إلى سلة المحذوفات");
    return json({ status: "success", handover: handoverFromRow(await env.DB.prepare("SELECT * FROM shift_handovers WHERE id=?").bind(id).first(), me) });
  }
  const isReceiver = sameUser(row.receiver, me), isSender = sameUser(row.sender, me), isAdmin = who.isAdmin === true;
  const stamp = nowIso();
  // تحديث مشروط بآخر نسخة مقروءة حتى لا يكتب جهازان فوق بعضهما.
  const save = async (sets, values) => {
    const r = await env.DB.prepare(`UPDATE shift_handovers SET ${sets.join(",")},updated_at=? WHERE id=? AND updated_at=?`).bind(...values, stamp, id, row.updated_at).run();
    if (!(Number(r.meta?.changes || 0) > 0)) return null;
    return await env.DB.prepare("SELECT * FROM shift_handovers WHERE id=?").bind(id).first();
  };
  const conflict = () => json({ status: "error", message: "تغيّر التسليم من جهاز آخر؛ حدّث ثم أعد المحاولة" }, 409);
  const reply = async (next) => json({ status: "success", handover: handoverFromRow(next, me) });
  if (handoverTimedOut(row) && ["accept", "progress", "complete", "return", "cancel", "edit"].includes(action))
    return json({ status: "error", message: "انتهت مدة هذا التسليم" }, 409);

  if (action === "edit") {
    // 1.0.103: المُسلِّم (أو المشرف) يعدّل التسليم ما دام مفتوحًا؛ النقاط المنجزة مقفلة.
    if (!isSender && !isAdmin) return json({ status: "error", message: "التعديل للمُسلِّم فقط" }, 403);
    if (!HANDOVER_ACTIVE.has(row.status)) return json({ status: "error", message: "التسليم مغلق ولا يقبل التعديل" }, 409);
    const current = parseJsonArray(row.items_json).filter(x => x && typeof x === "object");
    let items = current.map(i => ({ ...i, isNew: false }));
    if (Array.isArray(body.items)) {
      const byId = new Map(current.map(i => [String(i.id), i]));
      let maxN = current.reduce((m, i) => Math.max(m, Number(String(i.id).replace(/\D/g, "")) || 0), 0);
      const kept = new Set(), next = [];
      for (const s of body.items.slice(0, 30)) {
        const text = cleanName(typeof s === "string" ? s : s && s.text).slice(0, 300);
        const ex = s && typeof s === "object" && s.id ? byId.get(String(s.id)) : null;
        if (ex) {
          kept.add(String(ex.id));
          if (ex.done) next.push({ ...ex, isNew: false });
          else if (text) next.push({ ...ex, text, urgent: s.urgent === true, isNew: false });
        } else if (text) {
          maxN++;
          next.push({ id: `p${maxN}`, text, urgent: !!(s && s.urgent === true), done: false, doneBy: "", doneAt: "", comment: "", isNew: true, addedAt: stamp });
        }
      }
      for (const ex of current) if (ex.done && !kept.has(String(ex.id))) next.unshift({ ...ex, isNew: false });
      items = next;
    }
    const works = body.works === undefined ? cleanHandoverWorks(parseJsonArray(row.works_json)) : cleanHandoverWorks(body.works);
    const title = body.title === undefined ? cleanName(row.title) : cleanName(body.title).slice(0, 200);
    const checklistRefs = body.checklists === undefined ? cleanChecklistRefs(parseJsonArray(row.checklists_json)) : cleanChecklistRefs(body.checklists);
    if (!items.length && !works.length && !title && !checklistRefs.length) return json({ status: "error", message: "أضف عملًا أنجزته أو مهمة للشفت التالي" }, 400);
    const hours = body.durationHours === undefined ? clampHandoverHours(row.duration_hours) : clampHandoverHours(body.durationHours);
    const expiresMs = Date.parse(row.created_at || stamp) + hours * 3600000;
    if (expiresMs <= Date.now()) return json({ status: "error", message: "المدة المختارة انتهت بالفعل؛ اختر مدة أطول" }, 400);
    const note = body.note === undefined ? (row.note || "") : cleanName(body.note).slice(0, 2000);
    const photos = body.photos === undefined ? parseJsonArray(row.photos_before) : cleanPhotoList(body.photos);
    const priority = cleanName(body.priority) === "urgent" || items.some(i => i.urgent && !i.done) ? "urgent" : "normal";
    const next = await save(["items_json=?", "works_json=?", "title=?", "note=?", "photos_before=?", "priority=?", "duration_hours=?", "expires_at=?", "checklists_json=?"],
      [JSON.stringify(items), JSON.stringify(works), title, note, JSON.stringify(photos), priority, hours, new Date(expiresMs).toISOString(), JSON.stringify(checklistRefs)]);
    if (!next) return conflict();
    const added = items.filter(i => i.isNew).length;
    await handoverEvent(env, id, "edited", me, added ? `أُضيفت ${added} مهام` : "تحديث التسليم");
    notify(next, "handover.updated", [next.receiver]);
    return reply(next);
  }

  if (action === "accept") {
    if (!isReceiver) return json({ status: "error", message: "الاستلام للمستلم المحدد فقط" }, 403);
    if (row.status === "in_progress") return reply(row); // إرسال مؤجل مكرر للاستلام نفسه
    if (row.status !== "pending") return json({ status: "error", message: "هذا التسليم ليس بانتظار الاستلام" }, 409);
    const next = await save(["status='in_progress'", "accepted_at=?"], [stamp]);
    if (!next) return conflict();
    await handoverEvent(env, id, "accepted", me);
    notify(next, "handover.accepted", [next.sender]);
    return reply(next);
  }
  if (action === "progress" || action === "complete") {
    if (!isReceiver && !isAdmin) return json({ status: "error", message: "تحديث الإنجاز للمستلم فقط" }, 403);
    if (!HANDOVER_ACTIVE.has(row.status)) return json({ status: "error", message: "التسليم مغلق ولا يقبل التعديل" }, 409);
    const items = mergeHandoverItems(parseJsonArray(row.items_json), body.items, me, stamp);
    const comment = cleanName(body.comment).slice(0, 2000);
    const photos = body.photosAfter === undefined ? parseJsonArray(row.photos_after) : cleanPhotoList(body.photosAfter);
    const sets = ["items_json=?", "photos_after=?", "receiver_comment=?"];
    const values = [JSON.stringify(items), JSON.stringify(photos), comment];
    const autoAccept = row.status === "pending";
    if (autoAccept) { sets.push("accepted_at=?"); values.push(stamp); }
    if (action === "progress") {
      sets.push("status='in_progress'");
      const next = await save(sets, values);
      if (!next) return conflict();
      if (autoAccept) { await handoverEvent(env, id, "accepted", me); notify(next, "handover.accepted", [next.sender]); }
      await handoverEvent(env, id, "progress", me, `${items.filter(x => x.done).length} من ${items.length} نقاط`);
      return reply(next);
    }
    // 1.0.100: تعليق المستلم اختياري.
    const remaining = items.filter(x => !x.done).length;
    const reason = cleanName(body.reason).slice(0, 600);
    if (remaining > 0 && !reason) return json({ status: "error", message: "بقيت نقاط غير منجزة؛ اكتب سبب الإكمال الجزئي", remaining }, 400);
    const finalStatus = remaining > 0 ? "partial" : "completed";
    sets.push(`status='${finalStatus}'`, "completed_at=?", "close_reason=?");
    values.push(stamp, remaining > 0 ? reason : "");
    const next = await save(sets, values);
    if (!next) return conflict();
    await handoverEvent(env, id, items.length ? finalStatus : "seen", me, remaining > 0 ? `بقيت ${remaining} نقاط: ${reason}` : (comment.slice(0, 300) || (items.length ? "تم العمل" : "اطّلع على التقرير")));
    notify(next, finalStatus === "partial" ? "handover.partial" : (items.length ? "handover.completed" : "handover.seen"), [next.sender]);
    return reply(next);
  }
  if (action === "return") {
    if (!isReceiver && !isAdmin) return json({ status: "error", message: "الإرجاع للمستلم فقط" }, 403);
    if (!HANDOVER_ACTIVE.has(row.status)) return json({ status: "error", message: "التسليم مغلق" }, 409);
    const reason = cleanName(body.reason).slice(0, 600);
    if (!reason) return json({ status: "error", message: "اكتب سبب الإرجاع" }, 400);
    const next = await save(["status='returned'", "close_reason=?", "completed_at=?"], [reason, stamp]);
    if (!next) return conflict();
    await handoverEvent(env, id, "returned", me, reason);
    notify(next, "handover.returned", [next.sender]);
    return reply(next);
  }
  if (action === "acknowledge") {
    if (!isSender) return json({ status: "error", message: "الاطلاع للمُسلِّم فقط" }, 403);
    if (!HANDOVER_FINAL.has(row.status)) return json({ status: "error", message: "لم يُغلق التسليم بعد" }, 409);
    if (row.acknowledged_at) return reply(row);
    const next = await save(["acknowledged_at=?"], [stamp]);
    if (!next) return conflict();
    await handoverEvent(env, id, "acknowledged", me);
    return reply(next);
  }
  if (action === "cancel") {
    if (!isSender && !isAdmin) return json({ status: "error", message: "الإلغاء للمُسلِّم فقط" }, 403);
    if (row.status === "cancelled") return reply(row);
    if (row.status !== "pending") return json({ status: "error", message: "لا يمكن الإلغاء بعد الاستلام" }, 409);
    const next = await save(["status='cancelled'", "completed_at=?"], [stamp]);
    if (!next) return conflict();
    await handoverEvent(env, id, "cancelled", me);
    notify(next, "handover.cancelled", [next.receiver]);
    return reply(next);
  }
  return json({ status: "error", message: "المسار غير موجود" }, 404);
}

function itemFromRow(row) {
  return {
    id: row.id,
    name_ar: row.name_ar,
    name_en: row.name_en || "",
    barcode: row.barcode || "",
    qty: Number(row.quantity || 0),
    minimum_quantity: Number(row.minimum_quantity || 0),
    min_qty: Number(row.minimum_quantity || 0),
    imageUrl: row.image_url || "",
    active: Number(row.active) !== 0,
    updated_at: row.updated_at
  };
}

async function listItems(env) {
  const result = await env.DB.prepare("SELECT * FROM inventory_items WHERE active=1 ORDER BY name_ar").all();
  return (result.results || []).map(itemFromRow);
}

async function upsertItem(env, item, options = {}) {
  const name = cleanName(item.name_ar || item.name || item.item);
  if (!name) throw new Error("اسم الصنف مطلوب");
  const nameEn = cleanName(item.name_en || item.nameEn);
  const barcode = cleanName(item.barcode || item.barCode) || null;
  const min = Math.max(0, Math.floor(number(item.minimum_quantity ?? item.min_qty ?? item.minQty, 0)));
  const image = cleanName(item.imageUrl || item.image_url);
  const existing = await env.DB.prepare("SELECT * FROM inventory_items WHERE name_ar=?").bind(name).first();
  if (barcode) {
    const owner = await env.DB.prepare("SELECT id,name_ar,active FROM inventory_items WHERE barcode=?").bind(barcode).first();
    if (owner && (!existing || Number(owner.id) !== Number(existing.id))) {
      if (Number(owner.active) === 0) await env.DB.prepare("UPDATE inventory_items SET barcode=NULL WHERE id=?").bind(owner.id).run();
      else throw Object.assign(new Error(`الباركود ${barcode} مستخدم لصنف آخر: ${owner.name_ar}`), { status: 409 });
    }
  }
  if (existing) {
    await env.DB.prepare(`UPDATE inventory_items SET name_en=?, barcode=?, minimum_quantity=?, image_url=?, active=1, updated_at=? WHERE id=?`)
      .bind(nameEn, barcode, min, image, nowIso(), existing.id).run();
    return Number(existing.id);
  }
  const quantity = Math.max(0, Math.floor(number(item.qty ?? item.quantity, 0)));
  const result = await env.DB.prepare(`INSERT INTO inventory_items
    (name_ar, name_en, barcode, quantity, minimum_quantity, image_url, updated_at)
    VALUES (?, ?, ?, ?, ?, ?, ?)`)
    .bind(name, nameEn, barcode, quantity, min, image, nowIso()).run();
  const id = result.meta?.last_row_id;
  if (quantity && options.recordInitialMovement) {
    await env.DB.prepare(`INSERT INTO inventory_movements
      (item_id,item_name,delta,quantity_before,quantity_after,operation,user_name,note)
      VALUES (?, ?, ?, 0, ?, 'add', ?, 'initial item')`)
      .bind(id, name, quantity, quantity, cleanName(options.userName)).run();
  }
  return id;
}

async function applyMovement(env, payload, request, ctx) {
  const delta = Math.trunc(number(payload.delta, NaN));
  if (!Number.isFinite(delta) || delta === 0) throw new Error("delta يجب أن يكون رقمًا غير صفري");
  const id = number(payload.itemId, 0);
  const barcode = cleanName(payload.barcode);
  const name = cleanName(payload.itemName || payload.name_ar || payload.name);
  let row = id ? await env.DB.prepare("SELECT * FROM inventory_items WHERE id=? AND active=1").bind(id).first() : null;
  if (!row && barcode) row = await env.DB.prepare("SELECT * FROM inventory_items WHERE barcode=? AND active=1").bind(barcode).first();
  if (!row && name) row = await env.DB.prepare("SELECT * FROM inventory_items WHERE name_ar=? AND active=1").bind(name).first();
  if (!row) throw new Error("الصنف غير موجود");
  const before = Number(row.quantity || 0);
  const after = before + delta;
  if (after < 0) return { ok: false, status: 409, message: "لا يمكن أن تصبح الكمية سالبة", item: itemFromRow(row) };
  const identity = await appIdentity(request, env);
  const userName = cleanName(request.__who && request.__who.userName);
  const operation = cleanName(payload.operation) || (delta > 0 ? "increase" : "decrease");
  await env.DB.batch([
    env.DB.prepare("UPDATE inventory_items SET quantity=?, updated_at=? WHERE id=?").bind(after, nowIso(), row.id),
    env.DB.prepare(`INSERT INTO inventory_movements
      (item_id,item_name,delta,quantity_before,quantity_after,operation,user_name,note)
      VALUES (?, ?, ?, ?, ?, ?, ?, ?)`)
      .bind(row.id, row.name_ar, delta, before, after, operation, userName, cleanName(payload.note)),
    env.DB.prepare(`INSERT INTO inventory_log (item,old_qty,new_qty,operation,user,ts,date)
      VALUES (?, ?, ?, ?, ?, ?, ?)`)
      .bind(row.name_ar, before, after, operation, userName, Date.now(), new Date().toISOString().slice(0, 10))
  ]);
  notifyInventoryEvent(env, ctx, inventoryChangeEvent("stock_changed", row, before, after, { operation, source: "inventory_movement" }));
  return { ok: true, item: itemFromRow({ ...row, quantity: after, updated_at: nowIso() }), movement: { itemId: row.id, delta, quantity_before: before, quantity_after: after, operation, userName } };
}


async function diagnoseConflict(env, type, payload) {
  const generic = "تعارض: تغيرت بيانات الخادم؛ بقيت العملية محفوظة محليًا";
  try {
    const item = payload.item && typeof payload.item === "object" ? payload.item : payload;
    const name = cleanName(item.name_ar || item.name || item.item);
    const barcode = cleanName(item.barcode || item.barCode);
    const id = Math.floor(number(item.id, 0));
    if (type === "item_create" || type === "item_update") {
      if (name) {
        const byName = await env.DB.prepare("SELECT id FROM inventory_items WHERE name_ar=? AND active=1").bind(name).first();
        if (byName && (type === "item_create" || Number(byName.id) !== id)) return `الاسم «${name}» مستخدم لصنف آخر؛ غيّر الاسم ثم أعد المحاولة`;
      }
      if (barcode) {
        const byCode = await env.DB.prepare("SELECT id,name_ar FROM inventory_items WHERE barcode=? AND active=1").bind(barcode).first();
        if (byCode && Number(byCode.id) !== id) return `الباركود ${barcode} مستخدم لصنف «${byCode.name_ar}»؛ غيّره ثم أعد المحاولة`;
      }
    }
    if (type === "item_update") {
      const row = await env.DB.prepare("SELECT quantity FROM inventory_items WHERE id=?").bind(id).first();
      if (!row) return "الصنف لم يعد موجودًا على الخادم";
      if (Number(row.quantity) + Math.trunc(number(payload.delta, 0)) < 0) return `الكمية على الخادم (${row.quantity}) لا تكفي لهذا التعديل`;
      return "عُدّل هذا الصنف من مستخدم آخر بعد فتحه؛ حدّث البيانات ثم أعد التعديل";
    }
    if (type === "movement") return "الكمية على الخادم تغيّرت ولا تكفي لهذه الحركة؛ حدّث المخزون ثم أعد المحاولة";
    if (type === "maintenance_create") return "الكمية المتاحة من القطع المستخدمة لا تكفي الآن؛ راجع المخزون ثم أعد المحاولة";
  } catch (_) {}
  return generic;
}

// وقت حدث الصيانة: رقم مللي ثانية، أو نص رقمي، أو ISO. يرجع null إن لم يُقرأ أو كان قبل 2020.
function maintenanceEventMillis(value){
  if(value===null || value===undefined || value==="") return null;
  const raw=typeof value==="number" ? value : (/^\d{12,14}$/.test(String(value).trim()) ? Number(String(value).trim()) : Date.parse(String(value).trim()));
  return Number.isFinite(raw) && raw>=Date.UTC(2020,0,1) ? Math.floor(raw) : null;
}

async function applyOfflineOperation(env, actor, op) {
  const actorInfo = actor && typeof actor === "object" ? actor : { userName: actor, isAdmin: false };
  actor = cleanName(actorInfo.userName);
  const actorIsAdmin = actorInfo.isAdmin === true;
  const operationId = cleanName(op.operationId || op.operation_id);
  const type = cleanName(op.type);
  const eventAt = cleanName(op.eventAt || op.event_at) || nowIso();
  if (!operationId || operationId.length > 160 || !actor) return { ok:false, status:400, message:"معرّف العملية أو هوية الحساب غير صالح" };
  const parsedEvent = Date.parse(eventAt);
  if (!Number.isFinite(parsedEvent)) return { ok:false, status:400, message:"وقت العملية الأصلي غير صالح" };
  const eventMs = parsedEvent;
  const receivedAt = nowIso();
  const stamp = nowIso();
  const payload = op.payload && typeof op.payload === "object" ? op.payload : {};
  const requestHash = await offlineRequestHash({ type, eventAt, payload });
  let pushInventoryEvents = [];

  const previous = await env.DB.prepare("SELECT actor, request_hash, result FROM offline_operations WHERE operation_id=?").bind(operationId).first();
  if (previous) {
    if (cleanName(previous.actor) !== actor) return { ok:false, status:409, conflict:true, message:"معرّف العملية مرتبط بحساب آخر" };
    if (cleanName(previous.request_hash) !== requestHash) return { ok:false, status:409, conflict:true, message:"أُعيد استخدام معرّف العملية بمحتوى مختلف" };
    let result={}; try { result=JSON.parse(previous.result || "{}"); } catch {}
    return { ok:true, duplicate:true, ...result };
  }

  let stmts=[];
  const ledger = (whereSql, whereBinds, result) => {
    // A failed guard inserts NULL into the NOT NULL actor column, aborting the transactional D1 batch.
    // No partial stock/maintenance writes escape when a guard fails.
    stmts.push(env.DB.prepare(`INSERT INTO offline_operations(operation_id,actor,operation_type,event_at,received_at,request_hash,result)
      SELECT ?,CASE WHEN (${whereSql}) THEN ? ELSE NULL END,?,?,?,?,?`)
      .bind(operationId, ...whereBinds, actor, type, eventAt, receivedAt, requestHash, JSON.stringify(result)));
  };

  if (type === "item_create") {
    const item = payload.item && typeof payload.item === "object" ? payload.item : payload;
    const name=cleanName(item.name_ar || item.name || item.item);
    const barcode=cleanName(item.barcode || item.barCode) || null;
    if(!name) return {ok:false,status:400,message:"اسم الصنف مطلوب"};
    const qty=Math.max(0,Math.floor(number(item.qty ?? item.quantity,0)));
    const min=Math.max(0,Math.floor(number(item.minimum_quantity ?? item.min_qty,0)));
    const image=cleanName(item.imageUrl || item.image_url), nameEn=cleanName(item.name_en || item.nameEn);
    const result={status:"success",type,barcode:barcode||"",eventAt,receivedAt};
    // الصنف المؤرشف بنفس الاسم يُعاد تفعيله بدل أن يتعارض مع قيد UNIQUE.
    const archived=await env.DB.prepare("SELECT id FROM inventory_items WHERE name_ar=? AND active=0").bind(name).first();
    pushInventoryEvents=[inventoryChangeEvent("item_added",{id:Number(archived?.id||0),name_ar:name,minimum_quantity:min},0,qty,{source:"offline_item_create"})];
    result.pushInventoryEvents=pushInventoryEvents;
    // الحارس يعتمد الأصناف الفعالة فقط؛ فشله يُلغي الدفعة كلها.
    ledger("NOT EXISTS(SELECT 1 FROM inventory_items WHERE active=1 AND (name_ar=? OR (? IS NOT NULL AND barcode=?)))",[name,barcode,barcode],result);
    if(barcode) stmts.push(env.DB.prepare("UPDATE inventory_items SET barcode=NULL WHERE barcode=? AND active=0 AND name_ar!=?").bind(barcode,name));
    if(archived) stmts.push(env.DB.prepare(`UPDATE inventory_items SET name_en=?,barcode=?,quantity=?,minimum_quantity=?,image_url=?,active=1,updated_at=? WHERE name_ar=? AND active=0`)
      .bind(nameEn,barcode,qty,min,image,stamp,name));
    else stmts.push(env.DB.prepare(`INSERT INTO inventory_items(name_ar,name_en,barcode,quantity,minimum_quantity,image_url,active,updated_at) VALUES(?,?,?,?,?,?,1,?)`)
      .bind(name,nameEn,barcode,qty,min,image,stamp));
    if(qty>0){
      stmts.push(env.DB.prepare(`INSERT INTO inventory_movements(item_id,item_name,delta,quantity_before,quantity_after,operation,user_name,note,event_at,operation_id)
        SELECT id,name_ar,?,0,?,'add',?,'offline initial stock',?,? FROM inventory_items WHERE name_ar=? AND updated_at=?`)
        .bind(qty,qty,actor,eventAt,operationId+":initial",name,stamp));
      stmts.push(env.DB.prepare(`INSERT INTO inventory_log(item,old_qty,new_qty,operation,user,ts,date) SELECT name_ar,0,?,'add',?,?,? FROM inventory_items WHERE name_ar=? AND updated_at=?`)
        .bind(qty,actor,eventMs,eventAt.slice(0,10),name,stamp));
    }
  } else if (type === "item_update") {
    const item=payload.item && typeof payload.item === "object" ? payload.item : payload;
    const id=Math.floor(number(item.id,0));
    const expected=cleanName(payload.expectedUpdatedAt || item.expectedUpdatedAt);
    const base=payload.base && typeof payload.base==="object" ? payload.base : null;
    if(!id || (!expected && !base)) return {ok:false,status:400,message:"بيانات الإصدار الأصلي للصنف ناقصة"};
    const name=cleanName(item.name_ar), barcode=cleanName(item.barcode || item.barCode) || null;
    if(!name) return {ok:false,status:400,message:"اسم الصنف مطلوب"};
    const delta=Math.trunc(number(payload.delta,0));
    const nameEn=cleanName(item.name_en), minimum=Math.max(0,Math.floor(number(item.minimum_quantity,0))), image=cleanName(item.imageUrl);
    // الإصدار الأصلي = الحقول التي رآها المستخدم عند الفتح؛ حركة كمية من مستخدم آخر لا تُعدّ تعارضاً.
    // العمليات المحفوظة من نسخ أقدم (بلا base) تبقى على مطابقة updated_at.
    let versionSql, versionBinds;
    if(base){
      versionSql="name_ar=? AND COALESCE(name_en,'')=? AND COALESCE(barcode,'')=? AND minimum_quantity=? AND COALESCE(image_url,'')=?";
      versionBinds=[cleanName(base.name_ar),cleanName(base.name_en),cleanName(base.barcode),Math.max(0,Math.floor(number(base.minimum_quantity,0))),cleanName(base.imageUrl)];
    } else { versionSql="updated_at=?"; versionBinds=[expected]; }
    const current=await env.DB.prepare(`SELECT id,name_ar,quantity,minimum_quantity,active FROM inventory_items WHERE id=? AND ${versionSql}`).bind(id,...versionBinds).first();
    const before=Number(current?.quantity||0), after=before+delta;
    const result={status:"success",type,eventAt,receivedAt,itemId:id,barcode:barcode||"",quantityBefore:before,quantityAfter:after};
    if (current && Number(current.minimum_quantity||0)<before && after<=minimum) result.pushLowStock={id,name,quantity:after,minimum_quantity:minimum};
    if (current && Number(current.active) !== 1) {
      pushInventoryEvents=[inventoryChangeEvent("item_added",{id,name_ar:name,minimum_quantity:minimum,active:1},0,after,{source:"offline_item_reactivated"})];
    } else if (current && delta !== 0) {
      pushInventoryEvents=[inventoryChangeEvent("stock_changed",{id,name_ar:name,minimum_quantity:minimum,active:1},before,after,{source:"offline_item_edit"})];
    }
    result.pushInventoryEvents=pushInventoryEvents;
    ledger(`EXISTS(SELECT 1 FROM inventory_items WHERE id=? AND quantity=? AND quantity+?>=0 AND ${versionSql}) AND NOT EXISTS(SELECT 1 FROM inventory_items WHERE active=1 AND id!=? AND (name_ar=? OR (? IS NOT NULL AND barcode=?)))`,
      [id,before,delta,...versionBinds,id,name,barcode,barcode],result);
    // الأصناف المؤرشفة لا تحجز الباركود ولا الاسم: تُفرَّغ/تُعاد تسميتها داخل نفس الدفعة.
    if(barcode) stmts.push(env.DB.prepare("UPDATE inventory_items SET barcode=NULL WHERE barcode=? AND active=0 AND id!=?").bind(barcode,id));
    stmts.push(env.DB.prepare("UPDATE inventory_items SET name_ar=name_ar||' (مؤرشف #'||id||')' WHERE name_ar=? AND active=0 AND id!=?").bind(name,id));
    stmts.push(env.DB.prepare(`UPDATE inventory_items SET name_ar=?,name_en=?,barcode=?,quantity=quantity+?,minimum_quantity=?,image_url=?,active=1,updated_at=? WHERE id=? AND quantity=?`)
      .bind(name,nameEn,barcode,delta,minimum,image,stamp,id,before));
    if(delta!==0){
      const operation=delta>0?"edit_add":"edit_remove";
      stmts.push(env.DB.prepare(`INSERT INTO inventory_movements(item_id,item_name,delta,quantity_before,quantity_after,operation,user_name,note,event_at,operation_id) VALUES(?,?,?,?,?,?,?,?,?,?)`)
        .bind(id,name,delta,before,after,operation,actor,"offline item edit",eventAt,operationId));
      stmts.push(env.DB.prepare(`INSERT INTO inventory_log(item,old_qty,new_qty,operation,user,ts,date) VALUES(?,?,?,?,?,?,?)`)
        .bind(name,before,after,operation,actor,eventMs,eventAt.slice(0,10)));
    }
  } else if (type === "movement") {
    const id=Math.floor(number(payload.itemId,0));
    const delta=Math.trunc(number(payload.delta,0));
    if(!id || !delta) return {ok:false,status:400,message:"بيانات حركة المخزون غير صالحة"};
    const row=await env.DB.prepare("SELECT id,name_ar,quantity,minimum_quantity FROM inventory_items WHERE id=? AND active=1").bind(id).first();
    if(!row) return {ok:false,status:409,conflict:true,message:"الصنف غير موجود أو مؤرشف؛ الحركة بقيت محفوظة على الجهاز"};
    const before=Number(row.quantity||0), after=before+delta;
    const result={status:"success",type,eventAt,receivedAt,itemId:id,quantityBefore:before,quantityAfter:after};
    if (before>Number(row.minimum_quantity||0) && after<=Number(row.minimum_quantity||0)) result.pushLowStock={id,name:row.name_ar,quantity:after,minimum_quantity:Number(row.minimum_quantity||0)};
    pushInventoryEvents=[inventoryChangeEvent("stock_changed",row,before,after,{source:"offline_movement",operation:cleanName(payload.operation)||(delta<0?"remove":"add")})];
    result.pushInventoryEvents=pushInventoryEvents;
    ledger("EXISTS(SELECT 1 FROM inventory_items WHERE id=? AND active=1 AND quantity=? AND quantity+?>=0)",[id,before,delta],result);
    stmts.push(env.DB.prepare("UPDATE inventory_items SET quantity=?,updated_at=? WHERE id=? AND active=1 AND quantity=?")
      .bind(after,stamp,id,before));
    stmts.push(env.DB.prepare(`INSERT INTO inventory_movements(item_id,item_name,delta,quantity_before,quantity_after,operation,user_name,note,event_at,operation_id)
      VALUES(?,?,?,?,?,?,?,?,?,?)`).bind(id,row.name_ar,delta,before,after,cleanName(payload.operation)||(delta<0?"remove":"add"),actor,cleanName(payload.note),eventAt,operationId));
    stmts.push(env.DB.prepare(`INSERT INTO inventory_log(item,old_qty,new_qty,operation,user,ts,date) VALUES(?,?,?,?,?,?,?)`)
      .bind(row.name_ar,before,after,cleanName(payload.operation)||(delta<0?"remove":"add"),actor,eventMs,eventAt.slice(0,10)));
  } else if (type === "maintenance_create") {
    const entry=payload.entry && typeof payload.entry === "object" ? {...payload.entry} : {...payload};
    const parts=Array.isArray(entry.usedParts) ? entry.usedParts : [];
    const quantities=new Map();
    for(const part of parts){
      const id=Math.floor(number(part.itemId || part.inventoryItemId,0));
      const qty=Math.max(0,Math.floor(number(part.qty ?? part.quantity,0)));
      if(qty>0){ if(!id) return {ok:false,status:409,conflict:true,message:"قطعة مستخدمة بلا معرّف مخزون؛ السجل بقي محفوظًا محليًا"}; quantities.set(id,(quantities.get(id)||0)+qty); }
    }
    const resolved=[];
    for(const [id,qty] of quantities){
      const item=await env.DB.prepare("SELECT id,name_ar,quantity,minimum_quantity,active FROM inventory_items WHERE id=?").bind(id).first();
      if(!item || Number(item.active)!==1) return {ok:false,status:409,conflict:true,message:"قطعة مستخدمة غير موجودة؛ سجل الصيانة بقي محفوظًا محليًا"};
      resolved.push({id,qty,before:Number(item.quantity||0),minimum:Number(item.minimum_quantity||0),name:item.name_ar});
    }
    const entryKey="offline-"+operationId;
    // 1.0.100: المشرف يسجّل العمل باسم موظف آخر؛ غير المشرف يُسجَّل باسمه دائمًا.
    let assignee=actor;
    const wanted=cleanName(entry.employee);
    if(actorIsAdmin && wanted && !sameUser(wanted,actor)){
      const u=await env.DB.prepare("SELECT userName FROM users WHERE lower(userName)=lower(?)").bind(wanted).first();
      assignee=u ? u.userName : wanted.slice(0,80);
    }
    entry.createdBy=assignee; entry.employee=assignee; entry._entryKey=entryKey;
    if(assignee!==actor) entry.recordedBy=actor; else delete entry.recordedBy;
    if(!entry.timestamp) entry.timestamp=eventMs;
    entry.createdAt=eventAt;
    const data=JSON.stringify(storedMaintenanceData(entry));
    const shortages=resolved.map(()=>"(id=? AND (active!=1 OR quantity!=? OR quantity<?))").join(" OR ") || "0";
    const ids=resolved.map(()=>"?").join(",") || "NULL";
    const conditions=["NOT EXISTS(SELECT 1 FROM maintenance_entries WHERE entry_key=?)"];
    const guardBinds=[entryKey];
    if(resolved.length){
      conditions.push(`(SELECT COUNT(*) FROM inventory_items WHERE id IN (${ids}) AND active=1)=?`);
      guardBinds.push(...resolved.map(x=>x.id),resolved.length);
      conditions.push(`NOT EXISTS(SELECT 1 FROM inventory_items WHERE ${shortages})`);
      guardBinds.push(...resolved.flatMap(x=>[x.id,x.before,x.qty]));
    }
    const result={status:"success",type,eventAt,receivedAt,entryKey};
    const lowItems=resolved.filter(x=>x.before>x.minimum && x.before-x.qty<=x.minimum).map(x=>({id:x.id,name:x.name,quantity:x.before-x.qty,minimum_quantity:x.minimum}));
    if(lowItems.length) result.pushLowStock=lowItems;
    pushInventoryEvents=resolved.map(x=>inventoryChangeEvent("stock_changed",{id:x.id,name_ar:x.name,minimum_quantity:x.minimum},x.before,x.before-x.qty,{source:"maintenance_part",workOrderId:entry.workOrderId||entry.work_order_id||""}));
    result.pushInventoryEvents=pushInventoryEvents;
    ledger(conditions.join(" AND "),guardBinds,result);
    for(const x of resolved){
      stmts.push(env.DB.prepare("UPDATE inventory_items SET quantity=quantity-?,updated_at=? WHERE id=? AND active=1 AND quantity=?")
        .bind(x.qty,stamp,x.id,x.before));
      const partOp=operationId+":part:"+x.id;
      stmts.push(env.DB.prepare(`INSERT INTO inventory_movements(item_id,item_name,delta,quantity_before,quantity_after,operation,user_name,note,event_at,operation_id) VALUES(?,?,?,?,?,'maintenance_use',?,?,?,?)`)
        .bind(x.id,x.name,-x.qty,x.before,x.before-x.qty,actor,"offline maintenance:"+entryKey,eventAt,partOp));
      stmts.push(env.DB.prepare(`INSERT INTO inventory_log(item,old_qty,new_qty,operation,user,ts,date) VALUES(?,?,?,'maintenance_use',?,?,?)`)
        .bind(x.name,x.before,x.before-x.qty,actor,eventMs,eventAt.slice(0,10)));
    }
    stmts.push(env.DB.prepare("INSERT INTO maintenance_entries(entry_key,data,ts,updated_at) VALUES(?,?,?,?)")
      .bind(entryKey,data,eventMs,stamp));
  } else if (type === "maintenance_edit") {
    const key=cleanName(payload.entryKey);
    const expected=cleanName(payload.expectedUpdatedAt);
    const proposed=payload.entry && typeof payload.entry === "object" ? {...payload.entry} : null;
    if(!key || !expected || !proposed) return {ok:false,status:400,message:"مفتاح السجل وإصداره وتفاصيل التعديل مطلوبة"};
    const recordRow=await env.DB.prepare("SELECT entry_key,data,ts,updated_at FROM maintenance_entries WHERE entry_key=?").bind(key).first();
    if(!recordRow) return {ok:false,status:409,conflict:true,message:"سجل الصيانة غير موجود على الخادم؛ حدّث القائمة قبل التعديل"};
    let beforeEntry={}; try { beforeEntry=JSON.parse(recordRow.data||"{}"); } catch {}
    if(!actorIsAdmin && maintenanceRecordOwner(beforeEntry)!==actor) return {ok:false,status:403,conflict:true,message:"غير مصرح: يمكنك تعديل سجلاتك فقط"};
    if(cleanName(recordRow.updated_at)!==expected) return {ok:false,status:409,conflict:true,message:"عُدّل سجل الصيانة من جهاز آخر؛ حدّث السجل ثم أعد التعديل"};

    const aggregateParts=async parts=>{
      const totals=new Map();
      for(const part of (Array.isArray(parts)?parts:[])){
        const qty=Math.max(0,Math.floor(number(part.qty ?? part.quantity,0)));
        if(!qty) continue;
        let id=Math.floor(number(part.itemId || part.inventoryItemId,0));
        const name=cleanName(part.name_ar || part.name || part.item_name || part.itemName);
        let item=id?await env.DB.prepare("SELECT id,name_ar,active FROM inventory_items WHERE id=?").bind(id).first():null;
        if(!item && name){
          const found=await env.DB.prepare("SELECT id,name_ar,active FROM inventory_items WHERE name_ar=? AND active=1").bind(name).all();
          const matches=found.results||[];
          if(matches.length===1) { item=matches[0]; id=Number(item.id); }
        }
        if(!item || Number(item.active)!==1) throw Object.assign(new Error(`قطعة الصيانة «${name||id}» غير موجودة أو مؤرشفة؛ لم يُحفظ التعديل`),{offlineStatus:409});
        const old=totals.get(id);
        totals.set(id,{id,qty:qty+(old?.qty||0),name:item.name_ar});
      }
      return totals;
    };
    let oldParts,newParts;
    try {
      oldParts=await aggregateParts(beforeEntry.usedParts);
      newParts=await aggregateParts(proposed.usedParts);
    } catch(e) { return {ok:false,status:e.offlineStatus||409,conflict:true,message:e.message||"تعذر مطابقة قطع الصيانة"}; }
    const ids=new Set([...oldParts.keys(),...newParts.keys()]);
    const changes=[];
    for(const id of ids){
      const old=oldParts.get(id), next=newParts.get(id);
      const delta=(old?.qty||0)-(next?.qty||0);
      if(delta===0) continue;
      const item=await env.DB.prepare("SELECT id,name_ar,quantity,minimum_quantity,active FROM inventory_items WHERE id=?").bind(id).first();
      if(!item || Number(item.active)!==1) return {ok:false,status:409,conflict:true,message:"إحدى قطع الصيانة غير موجودة أو مؤرشفة؛ لم يُحفظ التعديل"};
      const before=Number(item.quantity||0), after=before+delta;
      if(after<0) return {ok:false,status:409,conflict:true,message:`الكمية المتاحة من ${item.name_ar} لا تكفي لتعديل سجل الصيانة`};
      changes.push({id:Number(id),name:item.name_ar,before,after,delta,minimum:Number(item.minimum_quantity||0)});
    }
    // Preserve the server-owned record key, creator and original event date; the logged-in user is the editor.
    proposed._entryKey=key;
    const owner=maintenanceRecordOwner(beforeEntry);
    const priorUpdatedMs=Date.parse(recordRow.updated_at||"");
    const editStamp=new Date(Math.max(Date.now(),Number.isFinite(priorUpdatedMs)?priorUpdatedMs+1:0)).toISOString();
    if(owner) proposed.createdBy=owner;
    else for(const field of ["createdBy","created_by","creator","employee","person"]) {
      if(Object.prototype.hasOwnProperty.call(beforeEntry,field)) proposed[field]=beforeEntry[field]; else delete proposed[field];
    }
    if(beforeEntry.createdAt!==undefined) proposed.createdAt=beforeEntry.createdAt;
    // 1.0.165: تاريخ ووقت العمل قابلان للتعديل (لصاحب السجل أو المشرف — تحقق الصلاحية أعلاه).
    // يُحفظ بالمللي ثانية مثل الإنشاء؛ وقت غير مقروء يُبقي القديم، ووقت في المستقبل يُرفض برسالة واضحة.
    const editedTs=maintenanceEventMillis(proposed.timestamp);
    if(editedTs!==null){
      if(editedTs>Date.now()+10*60*1000) return {ok:false,status:409,conflict:true,message:"وقت العمل في المستقبل؛ اختر وقتًا صحيحًا ثم أعد الحفظ"};
      proposed.timestamp=editedTs;
    } else if(beforeEntry.timestamp!==undefined) proposed.timestamp=beforeEntry.timestamp;
    else delete proposed.timestamp;
    proposed.updatedBy=actor;
    proposed.updatedAt=eventAt;
    const stored=JSON.stringify(storedMaintenanceData(proposed));
    const conditions=["EXISTS(SELECT 1 FROM maintenance_entries WHERE entry_key=? AND updated_at=?)"];
    const guardBinds=[key,expected];
    for(const change of changes){
      conditions.push("EXISTS(SELECT 1 FROM inventory_items WHERE id=? AND active=1 AND quantity=? AND quantity+?>=0)");
      guardBinds.push(change.id,change.before,change.delta);
    }
    const result={status:"success",type,eventAt,receivedAt,entryKey:key,updatedBy:actor,stockChanges:changes.length};
    const lowItems=changes.filter(x=>x.before>x.minimum && x.after<=x.minimum).map(x=>({id:x.id,name:x.name,quantity:x.after,minimum_quantity:x.minimum}));
    if(lowItems.length) result.pushLowStock=lowItems;
    pushInventoryEvents=changes.map(x=>inventoryChangeEvent("stock_changed",{id:x.id,name_ar:x.name,minimum_quantity:x.minimum},x.before,x.after,{source:"maintenance_part",workOrderId:key}));
    result.pushInventoryEvents=pushInventoryEvents;
    ledger(conditions.join(" AND "),guardBinds,result);
    for(const change of changes){
      stmts.push(env.DB.prepare("UPDATE inventory_items SET quantity=quantity+?,updated_at=? WHERE id=? AND active=1 AND quantity=?")
        .bind(change.delta,editStamp,change.id,change.before));
      stmts.push(env.DB.prepare(`INSERT INTO inventory_movements(item_id,item_name,delta,quantity_before,quantity_after,operation,user_name,note,event_at,operation_id)
        VALUES(?,?,?,?,?,'maintenance_adjustment',?,?,?,?)`)
        .bind(change.id,change.name,change.delta,change.before,change.after,actor,"maintenance edit:"+key,eventAt,operationId+":part:"+change.id));
      stmts.push(env.DB.prepare(`INSERT INTO inventory_log(item,old_qty,new_qty,operation,user,ts,date) VALUES(?,?,?,'maintenance_adjustment',?,?,?)`)
        .bind(change.name,change.before,change.after,actor,eventMs,eventAt.slice(0,10)));
    }
    stmts.push(env.DB.prepare("UPDATE maintenance_entries SET data=?,updated_at=? WHERE entry_key=? AND updated_at=?")
      .bind(stored,editStamp,key,expected));
  } else return {ok:false,status:400,message:"نوع عملية المزامنة غير مدعوم"};

  try { await env.DB.batch(stmts); }
  catch(e) {
    const again=await env.DB.prepare("SELECT actor,request_hash,result FROM offline_operations WHERE operation_id=?").bind(operationId).first();
    if(again && cleanName(again.actor)===actor && cleanName(again.request_hash)===requestHash){ let result={}; try{result=JSON.parse(again.result||"{}")}catch{}; return {ok:true,duplicate:true,...result}; }
    const msg=String(e?.message||e);
    const conflict=/NOT NULL|unique|constraint/i.test(msg);
    return {ok:false,status:conflict?409:500,conflict,message:conflict?await diagnoseConflict(env,type,payload):"تعذر تطبيق العملية؛ بقيت محفوظة محليًا ويمكن إعادة المحاولة"};
  }
  for (const event of pushInventoryEvents) {
    if (!Number(event.itemId)) {
      const row=await env.DB.prepare("SELECT id FROM inventory_items WHERE name_ar=? AND active=1").bind(event.itemName).first();
      if (row) event.itemId=Number(row.id);
    }
  }
  return {ok:true,duplicate:false,status:"success",type,eventAt,receivedAt,pushInventoryEvents};
}

function entryKey(item, i) {
  return String(item && (item._entryKey || item.id || item.timestamp || item.legacy_key) || ("row-" + i));
}
function maintenanceRecordOwner(item) {
  return cleanName(item && (item.createdBy || item.created_by || item.creator || item.employee || item.person));
}
function mayManageMaintenanceRecord(actor, item) {
  return !!(actor && actor.isAdmin) || !!(cleanName(actor && actor.userName) && maintenanceRecordOwner(item) === cleanName(actor.userName));
}
function storedMaintenanceData(item) {
  const data = { ...(item || {}) };
  for (const key of ["_entryKey", "_recordUpdatedAt", "_localPending", "_offlineOperationId"]) delete data[key];
  return data;
}
// تنفيذ الأوامر على دفعات (batch) بدل أمر واحد لكل صنف؛ عند فشل دفعة نعيد تنفيذها أمراً أمراً حتى لا يضيع الباقي.
async function runBatches(env, stmts, size = 80) {
  let failed = 0;
  for (let i = 0; i < stmts.length; i += size) {
    const chunk = stmts.slice(i, i + size);
    try { await env.DB.batch(chunk); }
    catch (e) {
      for (const st of chunk) { try { await st.run(); } catch (err) { failed++; console.warn("batch stmt failed:", err && err.message); } }
    }
  }
  return failed;
}

function pickNumber(item, keys) {
  for (const k of keys) { if (item[k] !== undefined && item[k] !== null && item[k] !== "") return Math.max(0, Math.floor(number(item[k], 0))); }
  return undefined;
}

async function syncInventoryTables(env, items, logs, userName, options = {}) {
  const stamp = nowIso();
  const user = cleanName(userName);
  const existingRows = (await env.DB.prepare("SELECT id,name_ar,name_en,barcode,quantity,minimum_quantity,image_url,active FROM inventory_items").all()).results || [];
  const byName = new Map(existingRows.map(r => [r.name_ar, r]));
  const stmts = [];
  const warnings = [];
  const inventoryEvents = [];
  // الباركود فريد: نحدد مالك كل باركود قبل الكتابة بدل ابتلاع خطأ UNIQUE بصمت.
  const barcodeOwner = new Map();
  for (const r of existingRows) if (r.barcode) barcodeOwner.set(r.barcode, r);
  const claim = (code, name) => {
    if (!code) return code;
    const owner = barcodeOwner.get(code);
    if (!owner || owner.name_ar === name) { barcodeOwner.set(code, { id: owner && owner.id, name_ar: name, active: 1 }); return code; }
    if (Number(owner.active) === 0) {
      if (owner.id) stmts.push(env.DB.prepare("UPDATE inventory_items SET barcode=NULL WHERE id=?").bind(owner.id));
      barcodeOwner.set(code, { name_ar: name, active: 1 });
      return code;
    }
    warnings.push({ item: name, barcode: code, heldBy: owner.name_ar });
    return undefined;
  };
  for (const item of items || []) {
    const name = cleanName(item.name_ar || item.name || item.item);
    if (!name) continue;
    const qty = Math.max(0, Math.floor(number(item.qty ?? item.quantity, 0)));
    const minIn = pickNumber(item, ["minimum_quantity", "min_qty", "minQty"]);
    const hasBarcode = item.barcode !== undefined || item.barCode !== undefined;
    const barcodeIn = cleanName(item.barcode || item.barCode) || null;
    const nameEn = cleanName(item.name_en || item.nameEn);
    const image = cleanName(item.imageUrl || item.image_url);
    const existing = byName.get(name);
    if (!existing) {
      const min = minIn === undefined ? 0 : minIn;
      const claimed = claim(barcodeIn, name);
      const newBarcode = claimed === undefined ? null : claimed;
      stmts.push(env.DB.prepare(`INSERT INTO inventory_items (name_ar,name_en,barcode,quantity,minimum_quantity,image_url,active,updated_at) VALUES (?,?,?,?,?,?,1,?)`)
        .bind(name, nameEn, newBarcode, qty, min, image, stamp));
      if (qty) stmts.push(env.DB.prepare(`INSERT INTO inventory_movements (item_id,item_name,delta,quantity_before,quantity_after,operation,user_name,note)
        SELECT id, name_ar, ?, 0, ?, 'add', ?, 'initial' FROM inventory_items WHERE name_ar=?`).bind(qty, qty, user, name));
      byName.set(name, { id: 0, name_ar: name, name_en: nameEn, barcode: newBarcode, quantity: qty, minimum_quantity: min, image_url: image, active: 1 });
      if (options.notifyInventoryChanges === true) inventoryEvents.push(inventoryChangeEvent("item_added",{name_ar:name,minimum_quantity:min},0,qty,{source:"inventory_sync"}));
      continue;
    }
    const before = Number(existing.quantity || 0);
    const min = minIn === undefined ? Number(existing.minimum_quantity || 0) : minIn;
    let barcode;
    if (!hasBarcode) barcode = existing.barcode || null;
    else { const c = claim(barcodeIn, name); barcode = c === undefined ? (existing.barcode || null) : c; }
    if (existing.barcode && existing.barcode !== barcode) barcodeOwner.delete(existing.barcode);
    const unchanged = Number(existing.active) === 1 && before === qty && Number(existing.minimum_quantity || 0) === min &&
      cleanName(existing.name_en) === nameEn && (existing.barcode || null) === barcode && cleanName(existing.image_url) === image;
    if (unchanged) continue; // لا كتابة بلا تغيير → أسرع وأوفر لعمليات D1
    stmts.push(env.DB.prepare("UPDATE inventory_items SET name_en=?, barcode=?, minimum_quantity=?, image_url=?, quantity=?, active=1, updated_at=? WHERE id=?")
      .bind(nameEn, barcode, min, image, qty, stamp, existing.id));
    if (options.notifyInventoryChanges === true && Number(existing.active) !== 1) {
      inventoryEvents.push(inventoryChangeEvent("item_added",{id:existing.id,name_ar:name,minimum_quantity:min},0,qty,{source:"inventory_sync_reactivated"}));
    } else if (options.notifyInventoryChanges === true && before !== qty) {
      inventoryEvents.push(inventoryChangeEvent("stock_changed",{id:existing.id,name_ar:name,minimum_quantity:min},before,qty,{source:"inventory_sync"}));
    }
    if (before !== qty) {
      const delta = qty - before;
      stmts.push(env.DB.prepare(`INSERT INTO inventory_movements (item_id,item_name,delta,quantity_before,quantity_after,operation,user_name,note) VALUES (?,?,?,?,?,?,?,?)`)
        .bind(existing.id, name, delta, before, qty, delta > 0 ? "increase" : "decrease", user, "مزامنة"));
    }
  }
  let failed = await runBatches(env, stmts);
  if (failed === 0 && options.notifyInventoryChanges === true && inventoryEvents.length) {
    const missingNames=[...new Set(inventoryEvents.filter(e=>!e.itemId).map(e=>e.itemName))];
    const idByName=new Map();
    for(let i=0;i<missingNames.length;i+=80){
      const names=missingNames.slice(i,i+80), marks=names.map(()=>"?").join(",");
      const rows=(await env.DB.prepare(`SELECT id,name_ar FROM inventory_items WHERE name_ar IN (${marks}) AND active=1`).bind(...names).all()).results||[];
      for(const row of rows) idByName.set(row.name_ar,Number(row.id));
    }
    for(const event of inventoryEvents){
      if(!event.itemId) event.itemId=idByName.get(event.itemName)||0;
      notifyInventoryEvent(env,options.ctx,event);
    }
  }
  if (options.notifyLowStock === true && failed === 0) {
    const eventNames=new Set(inventoryEvents.map(e=>e.itemName));
    const touchedNames = [...new Set((items || []).map(item => cleanName(item && (item.name_ar || item.name || item.item))).filter(name=>name&&!eventNames.has(name)))];
    for (let i=0; i<touchedNames.length; i+=80) {
      const batchNames=touchedNames.slice(i,i+80), marks=batchNames.map(()=>"?").join(",");
      const current=(await env.DB.prepare(`SELECT id,name_ar,quantity,minimum_quantity,active FROM inventory_items WHERE name_ar IN (${marks})`).bind(...batchNames).all()).results || [];
      for (const after of current) notifyLowStock(env, options.ctx, byName.get(after.name_ar), after);
    }
  }

  // السجلات: استعلام واحد لمعرفة المكرر بدل استعلام لكل سجل
  const incomingLogs = (logs || []).filter(l => l && cleanName(l.item) && number(l.timestamp || l.ts, 0));
  if (!incomingLogs.length) return { warnings, failed };
  const minTs = Math.min(...incomingLogs.map(l => number(l.timestamp || l.ts, 0)));
  const known = new Set(((await env.DB.prepare("SELECT item,ts,operation,user FROM inventory_log WHERE ts>=?").bind(minTs).all()).results || [])
    .map(r => `${r.item}|${r.ts}|${r.operation || ""}|${r.user || ""}`));
  const logStmts = [];
  for (const log of incomingLogs) {
    const ts = number(log.timestamp || log.ts, 0);
    const item = cleanName(log.item);
    const key = `${item}|${ts}|${cleanName(log.operation)}|${cleanName(log.user)}`;
    if (known.has(key)) continue;
    known.add(key);
    logStmts.push(env.DB.prepare("INSERT INTO inventory_log (item,old_qty,new_qty,operation,user,ts,date) VALUES (?,?,?,?,?,?,?)")
      .bind(item, number(log.old_qty, 0), number(log.new_qty, 0), cleanName(log.operation), cleanName(log.user), ts, cleanName(log.date)));
  }
  failed += await runBatches(env, logStmts);
  return { warnings, failed };
}

// حذف صريح + إعادة تسمية صريحة للأصناف (يأتيان من قسم المسؤول)
function namesFrom(list) {
  const out = [];
  for (const x of Array.isArray(list) ? list : []) {
    const n = cleanName(typeof x === "string" ? x : (x && (x.name_ar || x.name)));
    if (n && !out.includes(n)) out.push(n);
  }
  return out;
}
async function applyExplicitItemOps(env, data) {
  const stamp = nowIso();
  const renames = (Array.isArray(data.renamedItems) ? data.renamedItems : [])
    .map(r => ({ from: cleanName(r && r.from), to: cleanName(r && r.to) })).filter(r => r.from && r.to && r.from !== r.to);
  const submittedNames = new Set(
    (Array.isArray(data.inventory) ? data.inventory : [])
      .map(it => cleanName(it && (it.name_ar || it.name || it.item)))
      .filter(Boolean)
  );
  // وجود الصنف في القائمة المرسلة يعني أنه يجب أن يبقى، حتى لو كانت كميته 0.
  const deleted = namesFrom(data.deletedItems).filter(name => !submittedNames.has(name));
  if (!renames.length && !deleted.length) return { renamed: 0, deleted: 0 };
  const rows = (await env.DB.prepare("SELECT id,name_ar,active FROM inventory_items").all()).results || [];
  const byName = new Map(rows.map(r => [r.name_ar, r]));
  const stmts = [];
  let renamed = 0, removed = 0;
  for (const r of renames) {
    const src = byName.get(r.from);
    if (!src) continue;
    const dst = byName.get(r.to);
    if (dst && Number(dst.active) === 1) continue; // الاسم الجديد مستخدم لصنف آخر
    if (dst) { stmts.push(env.DB.prepare("DELETE FROM inventory_items WHERE id=? AND active=0").bind(dst.id)); byName.delete(r.to); }
    stmts.push(env.DB.prepare("UPDATE inventory_items SET name_ar=?, updated_at=? WHERE id=?").bind(r.to, stamp, src.id));
    byName.delete(r.from); byName.set(r.to, { id: src.id, name_ar: r.to, active: src.active });
    renamed++;
  }
  for (const name of deleted) {
    const row = byName.get(name);
    if (!row || Number(row.active) === 0) continue;
    stmts.push(env.DB.prepare("UPDATE inventory_items SET active=0, barcode=NULL, updated_at=? WHERE id=?").bind(stamp, row.id));
    removed++;
  }
  await runBatches(env, stmts);
  return { renamed, deleted: removed };
}

async function recoverInventory(env) {
  const live = await listItems(env);
  if (live.length) return live;
  const stored = await getStore(env, "inventory");
  const blobItems = stored.data && Array.isArray(stored.data.inventory) ? stored.data.inventory : [];
  if (blobItems.length) {
    await syncInventoryTables(env, blobItems, stored.data.inventoryLogs || [], "recover");
    return await listItems(env);
  }
  const backups = await env.DB.prepare("SELECT data FROM backups WHERE type=? ORDER BY id DESC LIMIT 20").bind("store:inventory").all();
  for (const row of backups.results || []) {
    try {
      const data = JSON.parse(row.data || "{}");
      if (Array.isArray(data.inventory) && data.inventory.length) {
        await syncInventoryTables(env, data.inventory, data.inventoryLogs || [], "backup");
        return await listItems(env);
      }
    } catch {}
  }
  return [];
}
async function readInventoryBundle(env) {
  const [itemsRes, logsRes, delRes] = await env.DB.batch([
    env.DB.prepare("SELECT * FROM inventory_items WHERE active=1 ORDER BY name_ar"),
    env.DB.prepare("SELECT item,old_qty,new_qty,operation,user,ts,date FROM inventory_log ORDER BY ts DESC LIMIT 2000"),
    env.DB.prepare("SELECT name_ar FROM inventory_items WHERE active=0 ORDER BY updated_at DESC LIMIT 500")
  ]);
  const items = (itemsRes.results || []).map(itemFromRow);
  const inventoryLogs = (logsRes.results || []).map(r => ({ item: r.item, old_qty: r.old_qty, new_qty: r.new_qty, operation: r.operation, user: r.user, timestamp: Number(r.ts || 0), date: r.date || "" }));
  const deleted = (delRes.results || []).map(r => r.name_ar);
  return { items, inventoryLogs, deleted };
}
// توقيع يتغير مع أي تغيير في الكميات/الأسماء/الصور حتى لا يُعاد 304 خاطئ يخفي تحديثات الأجهزة الأخرى
function inventorySignature(items) {
  let h = 5381;
  const str = items.map(it => `${it.name_ar}|${it.qty}|${it.minimum_quantity}|${it.barcode}|${it.imageUrl}|${it.name_en}`).join("\n");
  for (let i = 0; i < str.length; i++) h = ((h * 33) ^ str.charCodeAt(i)) >>> 0;
  return h.toString(36);
}
async function syncMaintenanceEntries(env, list) {
  const stamp = nowIso();
  const stmts = [];
  for (let i = 0; i < (list || []).length; i++) {
    const item = list[i] || {};
    const key = entryKey(item, i);
    const data = storedMaintenanceData(item);
    stmts.push(env.DB.prepare(`INSERT INTO maintenance_entries (entry_key,data,ts,updated_at) VALUES (?,?,?,?)
      ON CONFLICT(entry_key) DO UPDATE SET data=excluded.data, ts=excluded.ts, updated_at=excluded.updated_at
      WHERE maintenance_entries.data != excluded.data`)
      .bind(key, JSON.stringify(data), number(item.timestamp, 0), stamp));
  }
  await runBatches(env, stmts);
}
async function readMaintenanceEntries(env) {
  const { results } = await env.DB.prepare("SELECT entry_key,data,updated_at FROM maintenance_entries ORDER BY ts DESC LIMIT 5000").all();
  return (results || []).map(r => { try { const item=JSON.parse(r.data); item._entryKey=String(r.entry_key); item._recordUpdatedAt=String(r.updated_at||""); return item; } catch { return null; } }).filter(Boolean);
}

async function getStore(env, key) {
  const row = await env.DB.prepare("SELECT data, updated_at FROM store WHERE key=?").bind(key).first();
  if (!row) return { data: null, updated_at: null };
  try { return { data: JSON.parse(row.data), updated_at: row.updated_at }; } catch { return { data: null, updated_at: row.updated_at }; }
}


// Canonical shared history of pump-part installation/replacement timestamps.
// The maintenance config also contains a copy for older clients; merge both copies
// by event identity so a stale device cannot erase installation history.
function normalizePumpInstallationEvents(value) {
  if (!Array.isArray(value)) return [];
  return value.filter(e => e && typeof e === 'object' && !Array.isArray(e))
    .map(e => ({ ...e, pump: cleanName(e.pump), part: cleanName(e.part), position: cleanName(e.position), installedAt: e.installedAt }))
    .filter(e => e.pump && e.part && e.position && e.installedAt !== undefined && e.installedAt !== null && String(e.installedAt).trim() !== '');
}
function mergePumpInstallationEvents(...sources) {
  const map = new Map();
  for (const source of sources) for (const e of normalizePumpInstallationEvents(source)) {
    const key = [e.pump, e.part, e.position, String(e.installedAt)].join('\u001f');
    if (!map.has(key)) map.set(key, e);
  }
  const millis = value => {
    const numeric = Number(value);
    if (Number.isFinite(numeric)) return numeric;
    const parsed = Date.parse(String(value ?? ""));
    return Number.isFinite(parsed) ? parsed : 0;
  };
  return [...map.values()].sort((a,b) => millis(a.installedAt)-millis(b.installedAt));
}
function pumpInstallationEventsFromMaintenanceRows(rows, recordedBy = "") {
  const events = [];
  for (const row of Array.isArray(rows) ? rows : []) {
    if (!row || typeof row !== "object") continue;
    const pump = cleanName(row.pump || row.assetCode || row.asset_code);
    const replacements = Array.isArray(row.replacedPumpParts) ? row.replacedPumpParts : [];
    for (const event of replacements) {
      if (!event || typeof event !== "object") continue;
      events.push({
        ...event,
        pump,
        part: cleanName(event.part),
        position: cleanName(event.position),
        installedAt: event.installedAt ?? row.timestamp ?? row.createdAt ?? row.created_at,
        recordedBy: cleanName(recordedBy) || cleanName(event.recordedBy) || cleanName(row.createdBy || row.employee)
      });
    }
  }
  return normalizePumpInstallationEvents(events);
}

function maintenanceSignature(rows, installations = []) {
  let h = 5381;
  // Include every persisted field and shared install history so edits invalidate clients' cached ETag.
  const str = JSON.stringify({ rows: (rows || []).map(r => r || {}), pumpPartInstallations: normalizePumpInstallationEvents(installations) });
  for (let i = 0; i < str.length; i++) h = ((h * 33) ^ str.charCodeAt(i)) >>> 0;
  return h.toString(36);
}

function countOf(data, key) {
  return data && Array.isArray(data[key]) ? data[key].length : 0;
}

async function maybeBackup(env, type, oldData, newData) {
  if (!oldData) return;
  const payload = JSON.stringify(oldData);
  if (payload.length > 1900000) return;
  const last = await env.DB.prepare("SELECT updated_at FROM backups WHERE type=? ORDER BY id DESC LIMIT 1").bind(type).first();
  const age = last?.updated_at ? Date.now() - Date.parse(last.updated_at) : Infinity;
  const keys = ["inventory", "inventoryLogs", "maintenanceLog"];
  const dropped = keys.some(k => countOf(oldData, k) >= 5 && countOf(newData, k) < countOf(oldData, k));
  if (age < 30 * 60 * 1000 && !dropped) return;
  await env.DB.prepare("INSERT INTO backups(type,data,updated_at) VALUES(?,?,?)").bind(type, payload, nowIso()).run();
  await env.DB.prepare(`DELETE FROM backups WHERE type=? AND id NOT IN (
    SELECT id FROM backups WHERE type=? ORDER BY id DESC LIMIT 60)`).bind(type, type).run();
}

// صف D1 الواحد محدود (~2MB): إن كبرت النسخة نقلّص السجلات الأقدم فقط ونُبقي كل الأصناف سليمة
function fitBackup(data, limitBytes = 1800000) {
  const enc = new TextEncoder();
  const size = d => enc.encode(JSON.stringify(d)).length;
  if (size(data) <= limitBytes) return { data, trimmed: false };
  const copy = { ...data };
  if (Array.isArray(copy.inventoryLogs)) {
    copy.inventoryLogs = [...copy.inventoryLogs].sort((a, b) => number(b.timestamp || b.ts, 0) - number(a.timestamp || a.ts, 0));
    while (copy.inventoryLogs.length > 200 && size(copy) > limitBytes) copy.inventoryLogs = copy.inventoryLogs.slice(0, Math.floor(copy.inventoryLogs.length / 2));
  }
  if (size(copy) > limitBytes) copy.visitorLogs = Array.isArray(copy.visitorLogs) ? [] : {};
  if (size(copy) > limitBytes) copy.inventoryLogs = [];
  return { data: copy, trimmed: true };
}

async function setStore(env, key, data) {
  const prev = await getStore(env, key);
  await maybeBackup(env, "store:" + key, prev.data, data);
  const updated = nowIso();
  await env.DB.prepare(`INSERT INTO store(key,data,updated_at) VALUES(?,?,?)
    ON CONFLICT(key) DO UPDATE SET data=excluded.data, updated_at=excluded.updated_at`)
    .bind(key, JSON.stringify(data ?? {}), updated).run();
  return updated;
}


async function audit(env, entityType, entityId, action, actor, before, after, requestId='') {
  await env.DB.prepare(`INSERT INTO audit_log(entity_type,entity_id,action,actor,before_json,after_json,request_id)
    VALUES(?,?,?,?,?,?,?)`).bind(entityType, String(entityId), action, actor || '', before ? JSON.stringify(before) : null, after ? JSON.stringify(after) : null, requestId).run();
}

const ANNOUNCEMENT_CATEGORIES = new Set(["maintenance", "inventory", "general"]);
const ANNOUNCEMENT_RELATED_TYPES = new Set(["", "maintenance", "inventory"]);
const ANNOUNCEMENT_LINK_MODES = new Set(["preview", "direct", "external"]);
function normalizeShiftCode(value) {
  const v = cleanName(value ?? "").toUpperCase();
  if (!v) return "";
  return ["A", "B", "C", "D"].includes(v) ? v : null;
}
function announcementOptions(raw) {
  try { const o = JSON.parse(raw || "{}"); return o && typeof o === "object" && !Array.isArray(o) ? o : {}; } catch { return {}; }
}
function parseAnnouncementOptions(data, has) {
  const o = {};
  if (has("autoMode")) { const v = cleanName(data.autoMode) || "manual"; if (!["manual", "lastN", "last24h"].includes(v)) return { error: "وضع العرض التلقائي غير صالح" }; o.autoMode = v; }
  if (has("autoCount")) o.autoCount = Math.min(20, Math.max(1, Math.floor(number(data.autoCount, 3))));
  for (const k of ["tapOpenRecord", "pinned", "showNewBadge", "showDateSource"]) {
    if (has(k)) { const v = announcementBoolean(data[k], null); if (v === null) return { error: "إعداد الإعلان غير صالح" }; o[k] = v === 1; }
  }
  if (has("subtype")) { const v = cleanName(data.subtype); if (v.length > 30) return { error: "نوع الإعلان الفرعي غير صالح" }; o.subtype = v || "awareness"; }
  if (has("shortText")) { const v = cleanName(data.shortText); if (v.length > 400) return { error: "النص المختصر يتجاوز 400 حرف" }; o.shortText = v; }
  if (has("expiresAt")) { const v = cleanName(data.expiresAt); if (v.length > 40) return { error: "تاريخ انتهاء الإعلان غير صالح" }; o.expiresAt = v; }
  if (has("linkMode")) { const v = cleanName(data.linkMode) || "preview"; if (!ANNOUNCEMENT_LINK_MODES.has(v)) return { error: "طريقة عرض الرابط غير صالحة" }; o.linkMode = v; }
  return { options: o };
}
function decodeHtmlEntities(text) {
  return String(text || "").replace(/&(#x[0-9a-f]+|#\d+|amp|quot|apos|lt|gt|nbsp|#39);/gi, (m, e) => {
    const k = e.toLowerCase();
    if (k[0] === "#") { const code = k[1] === "x" ? parseInt(k.slice(2), 16) : parseInt(k.slice(1), 10); try { return String.fromCodePoint(code); } catch { return m; } }
    return { amp: "&", quot: '"', apos: "'", lt: "<", gt: ">", nbsp: " ", "#39": "'" }[k] ?? m;
  });
}
// 1.0.132: معاينة الموقع تُجلب مرة واحدة عند الحفظ (عنوان + صورة og) وتُخزَّن مع الإعلان؛ الهواتف لا تحمّل الموقع لعرض البطاقة.
async function fetchLinkPreview(link) {
  const empty = { linkTitle: "", linkImage: "" };
  if (!link) return empty;
  try {
    const ctrl = new AbortController();
    const timer = setTimeout(() => ctrl.abort(), 5000);
    const res = await fetch(link, { redirect: "follow", signal: ctrl.signal, headers: { "User-Agent": "Mozilla/5.0 (compatible; IntegratedSystemLinkPreview/1.0)", "Accept": "text/html,application/xhtml+xml" } });
    clearTimeout(timer);
    if (!res.ok || !/html/i.test(res.headers.get("content-type") || "")) return empty;
    let html = "";
    if (res.body && typeof res.body.getReader === "function") {
      const reader = res.body.getReader(), decoder = new TextDecoder();
      while (html.length < 200000) {
        const { done, value } = await reader.read();
        if (done) break;
        html += decoder.decode(value, { stream: true });
        if (/<\/head>/i.test(html)) break;
      }
      try { await reader.cancel(); } catch (_) {}
    } else html = (await res.text()).slice(0, 200000);
    const metas = {};
    for (const tag of html.match(/<meta\b[^>]*>/gi) || []) {
      const attrs = {};
      for (const a of tag.matchAll(/([a-zA-Z:_-]+)\s*=\s*(?:"([^"]*)"|'([^']*)'|([^\s>]+))/g)) attrs[a[1].toLowerCase()] = a[2] ?? a[3] ?? a[4] ?? "";
      const key = (attrs.property || attrs.name || "").toLowerCase();
      if (key && attrs.content && !(key in metas)) metas[key] = attrs.content;
    }
    const rawTitle = metas["og:title"] || metas["twitter:title"] || (html.match(/<title[^>]*>([\s\S]*?)<\/title>/i) || [])[1] || "";
    const linkTitle = decodeHtmlEntities(rawTitle).replace(/\s+/g, " ").trim().slice(0, 160);
    let linkImage = decodeHtmlEntities(metas["og:image"] || metas["og:image:url"] || metas["twitter:image"] || "").trim();
    if (linkImage) { try { linkImage = new URL(linkImage, res.url || link).href; } catch { linkImage = ""; } }
    if (!linkImage.startsWith("https://") || linkImage.length > 2048) linkImage = "";
    return { linkTitle, linkImage };
  } catch { return empty; }
}
function linkHost(link) { try { return new URL(link).hostname.replace(/^www\./, ""); } catch { return ""; } }
function announcementFromRow(row) {
  return {
    linkMode: "preview",
    ...announcementOptions(row.options_json),
    id: Number(row.id),
    title: row.title || "",
    message: row.message || "",
    imageUrl: row.image_url || "",
    link: row.link || "",
    category: row.category || "general",
    relatedType: row.related_type || "",
    relatedId: row.related_id || "",
    enabled: Number(row.enabled) === 1,
    notifyUsers: Number(row.notify_users) === 1,
    soundEnabled: Number(row.sound_enabled) === 1,
    sortOrder: Number(row.sort_order) || 0,
    createdBy: row.created_by || "",
    createdAt: row.created_at || "",
    updatedAt: row.updated_at || ""
  };
}
function announcementBoolean(value, fallback) {
  if (value === undefined) return fallback;
  if (value === true || value === 1 || value === "1" || value === "true") return 1;
  if (value === false || value === 0 || value === "0" || value === "false") return 0;
  return null;
}
function parseAnnouncementInput(source, partial = false) {
  const data = source && typeof source === "object" && !Array.isArray(source) ? source : {};
  const has = key => Object.prototype.hasOwnProperty.call(data, key);
  const out = {};
  const invalid = message => ({ error: message });
  if (!partial || has("title")) {
    const title = cleanName(data.title);
    if (title.length > 120) return invalid("عنوان الإعلان يتجاوز 120 حرفًا");
    out.title = title;
  }
  if (!partial || has("message")) {
    const message = cleanName(data.message);
    if (message.length > 2000) return invalid("نص الإعلان يتجاوز 2000 حرف");
    out.message = message;
  }
  if (!partial || has("imageUrl")) {
    const imageUrl = cleanName(data.imageUrl);
    if (imageUrl.length > 2048) return invalid("رابط الصورة طويل جدًا");
    if (imageUrl) {
      try { if (new URL(imageUrl).protocol !== "https:") return invalid("يجب أن يكون رابط الصورة آمنًا HTTPS"); }
      catch { return invalid("رابط الصورة غير صالح"); }
    }
    out.image_url = imageUrl;
  }
  if (!partial || has("link")) {
    const link = cleanName(data.link);
    if (link.length > 2048) return invalid("رابط الموقع طويل جدًا");
    if (link) {
      try { const proto=new URL(link).protocol; if (proto!=="https:" && proto!=="http:") return invalid("رابط الموقع غير صالح"); }
      catch { return invalid("رابط الموقع غير صالح"); }
    }
    out.link = link;
  }
  if (!partial || has("category")) {
    const category = cleanName(data.category || (partial ? "" : "general"));
    if (!ANNOUNCEMENT_CATEGORIES.has(category)) return invalid("نوع الإعلان غير صالح");
    out.category = category;
  }
  if (!partial || has("relatedType")) {
    const relatedType = cleanName(data.relatedType);
    if (!ANNOUNCEMENT_RELATED_TYPES.has(relatedType)) return invalid("نوع الارتباط غير صالح");
    out.related_type = relatedType;
  }
  if (!partial || has("relatedId")) {
    const relatedId = cleanName(data.relatedId);
    if (relatedId.length > 120) return invalid("معرّف الارتباط طويل جدًا");
    out.related_id = relatedId;
  }
  if (!partial && ![out.title, out.message, out.image_url, out.related_id, out.link].some(value => String(value || "").trim()))
    return invalid("أضف عنوانًا أو تفاصيل أو صورة أو رابط موقع، أو اربط الإعلان بسجل صيانة");
  if ((out.related_type && !out.related_id) || (!out.related_type && out.related_id))
    return invalid("يجب تحديد نوع ومعرّف السجل المرتبط معًا");
  if (!partial || has("sortOrder")) {
    const sortOrder=Math.floor(number(data.sortOrder,0));
    if(sortOrder<0||sortOrder>10000) return invalid("ترتيب الإعلان غير صالح");
    out.sort_order=sortOrder;
  }
  for (const [inputKey, column, fallback] of [
    ["enabled", "enabled", 1],
    ["notifyUsers", "notify_users", 0],
    ["soundEnabled", "sound_enabled", 0]
  ]) {
    if (!partial || has(inputKey)) {
      const value = announcementBoolean(data[inputKey], fallback);
      if (value === null) return invalid("إعداد الإعلان غير صالح");
      out[column] = value;
    }
  }
  const opt = parseAnnouncementOptions(data, has);
  if (opt.error) return invalid(opt.error);
  return { data: out, options: opt.options };
}

function legacyStatus(value) {
  const v=String(value||'').toLowerCase();
  if (v.includes('complete') || v.includes('مكتمل')) return 'closed';
  if (v.includes('follow') || v.includes('متابعة')) return 'follow_up';
  if (v.includes('progress') || v.includes('تنفيذ')) return 'in_progress';
  return 'open';
}
// The supplied app serializes its in-progress work-order state as "NeedsFollowUp".
function isMaintenanceInProgress(value) {
  const v=String(value||'').trim().toLowerCase().replace(/[_-]+/g,' ').replace(/\s+/g,' ');
  return v.includes('progress') || v.includes('تنفيذ') || v.includes('needsfollowup') || v.includes('needs follow up') || v==='follow up' || v==='followup' || v==='متابعة' || v==='يحتاج متابعة' || v==='تحتاج متابعة';
}
function isMaintenanceCompleted(value) {
  const v=String(value||'').trim().toLowerCase().replace(/[_-]+/g,' ').replace(/\s+/g,' ');
  return ['completed','complete','closed','done','مكتمل','مكتملة','منجز','منجزة','مغلق','مغلقة'].includes(v);
}

async function migrateLegacyMaintenance(env) {
  if (legacyMigrationChecked) return { migrated:false, already:true };
  const result = await migrateLegacyMaintenanceRun(env);
  legacyMigrationChecked = true;
  return result;
}
async function migrateLegacyMaintenanceRun(env) {
  const done=await env.DB.prepare("SELECT value FROM migration_state WHERE key='maintenance_v1'").first();
  if (done) return { migrated:false, already:true };
  const stored=await getStore(env,'maintenance');
  const data=stored.data;
  if (!data || typeof data !== 'object') {
    await env.DB.prepare("INSERT OR REPLACE INTO migration_state(key,value,updated_at) VALUES('maintenance_v1','empty',?)").bind(nowIso()).run();
    return { migrated:false, empty:true };
  }
  const pumps=Array.isArray(data.availablePumps)?data.availablePumps:[];
  for(const pump of pumps){
    const code=cleanName(pump.value||pump.code||pump.text||pump.name);
    const name=cleanName(pump.text||pump.name||pump.value);
    if(!code||!name) continue;
    await env.DB.prepare(`INSERT OR IGNORE INTO maintenance_assets(asset_code,name,asset_type,site,created_by)
      VALUES(?,?,?,?,?)`).bind(code,name,'equipment',cleanName(data.siteLocation),'migration').run();
  }
  const logs=Array.isArray(data.maintenanceLog)?data.maintenanceLog:[];
  let migrated=0;
  for(let i=0;i<logs.length;i++){
    const item=logs[i]||{};
    const legacyKey=`legacy-${String(item.id||item.timestamp||Date.now())}-${i}`;
    const exists=await env.DB.prepare('SELECT id FROM maintenance_work_orders WHERE legacy_key=?').bind(legacyKey).first();
    if(exists) continue;
    const code=cleanName(item.pump||item.assetCode);
    const asset=code?await env.DB.prepare('SELECT id,name FROM maintenance_assets WHERE asset_code=?').bind(code).first():null;
    const ts=item.timestamp?new Date(item.timestamp).toISOString():nowIso();
    const no=`ATH-LEGACY-${String(i+1).padStart(6,'0')}`;
    const result=await env.DB.prepare(`INSERT OR IGNORE INTO maintenance_work_orders
      (work_order_no,asset_id,asset_code,site,problem_type,priority,status,assigned_to,created_by,description,solution,started_at,completed_at,source,legacy_key,created_at,updated_at)
      VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,'legacy',?,?,?)`).bind(
      no,asset?.id||null,code,cleanName(item.siteLocation||data.siteLocation),cleanName(item.workType||item.problemType),
      'medium',legacyStatus(item.workStatus),cleanName(item.employee),cleanName(item.employee||'migration'),
      cleanName(item.workDetails||item.details),cleanName(item.solution||''),ts,legacyStatus(item.workStatus)==='closed'?ts:null,
      legacyKey,ts,ts).run();
    if(result.meta?.changes) migrated++;
    const row=await env.DB.prepare('SELECT id FROM maintenance_work_orders WHERE legacy_key=?').bind(legacyKey).first();
    if(row && Array.isArray(item.usedParts)) for(const part of item.usedParts){
      const pname=cleanName(part.name||part.itemName||part.partName||part.text); const qty=Math.max(1,Math.trunc(number(part.quantity||part.qty,1)));
      if(pname) await env.DB.prepare(`INSERT INTO maintenance_parts(work_order_id,item_name,quantity,status,created_by)
        VALUES(?,?,?,'legacy',?)`).bind(row.id,pname,qty,cleanName(item.employee||'migration')).run();
    }
    if(row) await audit(env,'maintenance_work_order',row.id,'migrated','migration',null,{work_order_no:no,legacy_key:legacyKey});
  }
  await env.DB.prepare("INSERT OR REPLACE INTO migration_state(key,value,updated_at) VALUES('maintenance_v1',?,?)").bind(JSON.stringify({migrated,at:nowIso()}),nowIso()).run();
  return { migrated:true, count:migrated };
}


async function issueMaintenancePart(env, request, workOrderId, payload, ctx) {
  const wo=await env.DB.prepare('SELECT * FROM maintenance_work_orders WHERE id=?').bind(workOrderId).first();
  if(!wo) throw new Error('أمر العمل غير موجود');
  const itemName=cleanName(payload.itemName||payload.name_ar||payload.name), itemId=number(payload.inventoryItemId||payload.itemId,0);
  const qty=Math.max(1,Math.trunc(number(payload.quantity||payload.qty,1))), op=cleanName(payload.operationId||payload.operation_id)||crypto.randomUUID();
  const prior=await env.DB.prepare("SELECT id,payload FROM sync_queue WHERE operation_id=?").bind(op).first();
  if(prior) return {duplicate:true,part:JSON.parse(prior.payload||'{}')};
  let item=itemId?await env.DB.prepare('SELECT * FROM inventory_items WHERE id=? AND active=1').bind(itemId).first():null;
  if(!item&&itemName)item=await env.DB.prepare('SELECT * FROM inventory_items WHERE name_ar=? AND active=1').bind(itemName).first();
  if(!item) throw new Error('قطعة الغيار غير موجودة في المخزون');
  const before=Number(item.quantity||0), after=before-qty; if(after<0) return {insufficient:true,available:before};
  const actor=cleanName(payload.userName)|| (await appIdentity(request,env)).userName || 'maintenance';
  const stamp=nowIso();
  const mv=await env.DB.prepare(`INSERT INTO inventory_movements(item_id,item_name,delta,quantity_before,quantity_after,operation,user_name,note) VALUES(?,?,?,?,?,?,?,?)`).bind(item.id,item.name_ar,-qty,before,after,'maintenance_use',actor,`work_order:${workOrderId}`).run();
  const partData={workOrderId:Number(workOrderId),itemId:item.id,itemName:item.name_ar,quantity:qty,operationId:op};
  await env.DB.batch([
    env.DB.prepare('UPDATE inventory_items SET quantity=?,updated_at=? WHERE id=?').bind(after,stamp,item.id),
    env.DB.prepare(`INSERT INTO inventory_log(item,old_qty,new_qty,operation,user,ts,date) VALUES(?,?,?,?,?,?,?)`).bind(item.name_ar,before,after,'maintenance_use',actor,Date.now(),stamp.slice(0,10)),
    env.DB.prepare(`INSERT INTO maintenance_parts(work_order_id,inventory_item_id,item_name,quantity,movement_id,status,created_by) VALUES(?,?,?,?,?,'issued',?)`).bind(workOrderId,item.id,item.name_ar,qty,mv.meta?.last_row_id,actor),
    env.DB.prepare(`INSERT INTO sync_queue(device_id,operation_id,entity_type,entity_id,payload,status,processed_at) VALUES(?,?,?,?,?,'processed',?)`).bind(payload.deviceId||'maintenance',op,'maintenance_part',String(workOrderId),JSON.stringify(partData),stamp),
    env.DB.prepare(`INSERT INTO audit_log(entity_type,entity_id,action,actor,after_json) VALUES(?,?,?,?,?)`).bind('maintenance_part',String(workOrderId),'issue',actor,JSON.stringify({...partData,quantity_before:before,quantity_after:after}))
  ]);
  notifyInventoryEvent(env,ctx,inventoryChangeEvent("stock_changed",item,before,after,{source:"maintenance_part",workOrderId:Number(workOrderId),operation:"maintenance_use"}));
  return {duplicate:false,part:{...partData,movementId:mv.meta?.last_row_id,quantity_before:before,quantity_after:after}};
}

function workOrderRow(row){
  if(!row) return null;
  return { ...row, id:Number(row.id), asset_id:row.asset_id==null?null:Number(row.asset_id) };
}

/* ===================== دخول سريع: طلب D1 واحد بدل 7 طلبات متتابعة ===================== */
// يجمع (حالة الحظر + الحسابات + الـ pepper) في batch واحد = رحلة واحدة إلى D1.
// التهيئة الثقيلة (ensureTables / الترحيل) تُؤجَّل لما بعد الرد عبر waitUntil.
async function warmUp(env) {
  try {
    await ensureTables(env);
    await Promise.all([getPepper(env), ensureLoginLimit(env), migrateLegacyMaintenance(env)]);
  } catch (e) { console.warn("[warm] فشل التسخين:", String(e && e.message || e)); }
}
// قائمة تجزئات الحسابات للفحص المحلي الفوري على الجهاز (تُجلب في الخلفية عند فتح التطبيق)
async function authSync(env) {
  const stmts = [env.DB.prepare("SELECT userName, secret, secret_hash, isAdmin, section FROM users")];
  const needPepper = !pepperCache && !cleanName(env.PEPPER);
  if (needPepper) stmts.push(env.DB.prepare("SELECT value FROM migration_state WHERE key='pepper'"));
  let res;
  try { res = await env.DB.batch(stmts); }
  catch (_) { await ensureTables(env); res = await env.DB.batch(stmts); }
  if (needPepper) { const v = (res[1].results || [])[0]; if (v && v.value) pepperCache = String(v.value); }
  const pepper = await getPepper(env);
  const users = [];
  for (const r of res[0].results || []) {
    const h = r.secret_hash || (r.secret ? await hashSecret(env, r.secret) : "");
    if (h) users.push({ userName: r.userName, h, isAdmin: Number(r.isAdmin) === 1, section: r.section || "both" });
  }
  return json({ status: "success", pepper, users, at: Date.now() });
}
async function fastLogin(request, body, env, ctx) {
  const t0 = Date.now();
  const bg = p => { const q = Promise.resolve(p).catch(() => {}); try { if (ctx && ctx.waitUntil) ctx.waitUntil(q); } catch (_) {} };
  const key = clientKey(request);
  const secret = cleanName(body.secret);
  const userName = cleanName(body.userName);
  if (!secret) return json({ status: "error", message: "الرقم السري غير صحيح" }, 401);

  const needPepper = !pepperCache && !cleanName(env.PEPPER);
  const stmts = [
    env.DB.prepare("SELECT fails, first_at, locked_until FROM login_attempts WHERE key=?").bind(key),
    userName
      ? env.DB.prepare("SELECT userName, secret, secret_hash, isAdmin, section, COALESCE(account_role,'member') AS account_role, COALESCE(perm_reports,1) AS perm_reports, COALESCE(perm_export,1) AS perm_export FROM users WHERE userName=?").bind(userName)
      : env.DB.prepare("SELECT userName, secret, secret_hash, isAdmin, section, COALESCE(account_role,'member') AS account_role, COALESCE(perm_reports,1) AS perm_reports, COALESCE(perm_export,1) AS perm_export FROM users")
  ];
  if (needPepper) stmts.push(env.DB.prepare("SELECT value FROM migration_state WHERE key='pepper'"));

  let res;
  try { res = await env.DB.batch(stmts); }
  catch (_) { // أول تشغيل: الجداول غير موجودة بعد → نهيّئ ثم نعيد المحاولة مرة واحدة
    await ensureTables(env); await ensureLoginLimit(env);
    res = await env.DB.batch(stmts);
  }

  const attempt = (res[0].results || [])[0] || null;
  if (attempt && Number(attempt.locked_until) > Date.now()) {
    const retryAfter = Math.ceil((Number(attempt.locked_until) - Date.now()) / 1000);
    return json({ status: "error", message: "محاولات كثيرة. حاول لاحقاً." }, 429, { "Retry-After": String(retryAfter) });
  }
  if (needPepper) { const v = (res[2].results || [])[0]; if (v && v.value) pepperCache = String(v.value); }

  const hash = await hashSecret(env, secret);
  const rows = res[1].results || [];
  let matches = [];
  if (userName) {
    if (rows[0] && await secretMatches(env, rows[0], secret)) matches = [rows[0]];
  } else {
    for (const row of rows) if (row.secret_hash ? safeEqual(row.secret_hash, hash) : safeEqual(String(row.secret || ""), secret)) matches.push(row);
  }

  if (matches.length !== 1) {
    // الفشل يُسجَّل قبل الرد (يبقى عدّاد الحظر دقيقاً)، وهو مسار نادر
    const now = Date.now();
    let fails = 1, first = now;
    if (attempt && now - Number(attempt.first_at) < FAIL_WINDOW_MS) { fails = Number(attempt.fails) + 1; first = Number(attempt.first_at); }
    const lockedUntil = fails >= MAX_FAILS ? now + LOCK_MS : 0;
    await env.DB.prepare("INSERT OR REPLACE INTO login_attempts(key, fails, first_at, locked_until) VALUES(?,?,?,?)").bind(key, fails, first, lockedUntil).run();
    return matches.length > 1
      ? json({ status: "error", message: "الرقم السري مكرر" }, 409)
      : json({ status: "error", message: "الرقم السري غير صحيح" }, 401);
  }

  // النجاح: التنظيف والتسخين في الخلفية بعد إرسال الرد
  if (attempt) bg(env.DB.prepare("DELETE FROM login_attempts WHERE key=?").bind(key).run());
  bg(warmUp(env));
  const u = matches[0];
  const ms = Date.now() - t0;
  if (ms > 1500) console.warn("[login] بطيء:", ms, "ms");
  // 1.0.105: رمز جلسة مع الدخول؛ الهاتف لا يحتفظ بكلمة المرور بعده.
  let session = null;
  try { session = await issueSession(env, u.userName, body.device); } catch (_) {}
  return json({ status: "success", user: identityJson(identityOf(u)), ...(session ? { session } : {}) }, 200, { "Server-Timing": "login;dur=" + ms });
}

// An archived asset stays visible in its old records but cannot be chosen for new work.
// `current` is the existing work order (PATCH): keeping the asset it already has is allowed.
async function archivedAssetFor(env, fields, current) {
  const id = Number(fields && fields.asset_id) > 0 ? Number(fields.asset_id) : 0;
  const code = cleanName(fields && fields.asset_code);
  const found = [];
  if (id) found.push(await env.DB.prepare("SELECT id,asset_code,status FROM maintenance_assets WHERE id=?").bind(id).first());
  if (code) found.push(await env.DB.prepare("SELECT id,asset_code,status FROM maintenance_assets WHERE asset_code=?").bind(code).first());
  return found.find(a => a && a.status === "archived" && !(current && (
    (Number(current.asset_id) > 0 && Number(current.asset_id) === Number(a.id)) ||
    (cleanName(current.asset_code) && cleanName(current.asset_code).toLowerCase() === cleanName(a.asset_code).toLowerCase())
  ))) || null;
}

async function handleImageUpload(request, env, who) {
        if (!who?.ok || !cleanName(who.userName)) return json({ status: "error", message: "تسجيل الدخول مطلوب" }, 401);
        const uploadKey = cleanName(env.IMGBB_API_KEY);
        if (!uploadKey) return json({ status: "error", message: "خدمة رفع الصور غير مهيأة على الخادم" }, 503);
        const maxImageBytes = 5 * 1024 * 1024;
        const contentLength = Number(request.headers.get("Content-Length") || 0);
        if (contentLength > maxImageBytes) return json({ status: "error", message: "حجم الصورة يتجاوز 5 ميغابايت" }, 413);
        const imageType = cleanName(request.headers.get("Content-Type")).split(";")[0].toLowerCase();
        if (!/^image\/[a-z0-9.+-]+$/.test(imageType)) return json({ status: "error", message: "الملف المحدد ليس صورة" }, 400);
        const reader = request.body?.getReader();
        if (!reader) return json({ status: "error", message: "ملف الصورة فارغ" }, 400);
        const chunks = [];
        let imageSize = 0;
        try {
          while (true) {
            const part = await reader.read();
            if (part.done) break;
            imageSize += part.value.byteLength;
            if (imageSize > maxImageBytes) {
              try { await reader.cancel(); } catch (_) {}
              return json({ status: "error", message: "حجم الصورة يتجاوز 5 ميغابايت" }, 413);
            }
            chunks.push(part.value);
          }
        } catch (_) { return json({ status: "error", message: "تعذر قراءة ملف الصورة" }, 400); }
        if (!imageSize) return json({ status: "error", message: "ملف الصورة فارغ" }, 400);
        try {
          const image = new Blob(chunks, { type: imageType });
          const uploadForm = new FormData();
          uploadForm.set("key", uploadKey);
          uploadForm.set("image", image, "upload");
          const upstream = await fetch("https://api.imgbb.com/1/upload", { method: "POST", body: uploadForm });
          let result = {};
          try { result = await upstream.json(); } catch (_) {}
          const imageUrl = cleanName(result?.data?.url);
          let parsedImageUrl = null;
          try { parsedImageUrl = new URL(imageUrl); } catch (_) {}
          if (!upstream.ok || result?.success !== true || !parsedImageUrl || parsedImageUrl.protocol !== "https:" || !(parsedImageUrl.hostname === "ibb.co" || parsedImageUrl.hostname.endsWith(".ibb.co"))) {
            return json({ status: "error", message: "تعذر رفع الصورة إلى خدمة الصور؛ أعد المحاولة" }, 502);
          }
          return json({ status: "success", url: imageUrl });
        } catch (_) {
          return json({ status: "error", message: "تعذر الاتصال بخدمة رفع الصور" }, 502);
        }
}

export default {
  // Cron Trigger (مثلاً كل 15 دقيقة): يفحص version.json ويرسل إشعار التحديث تلقائيًا عند ظهور إصدار أحدث.
  async scheduled(event, env, ctx) {
    ctx.waitUntil((async () => {
      try {
        await ensureTables(env);
        await announceAppUpdate(env, ctx, await fetchUpdateManifest(env));
      } catch (error) { console.warn("[app-update] cron skipped:", String(error?.message || "unknown").slice(0, 160)); }
      try {
        await ensureTables(env);
        await remindPendingHandovers(env, ctx);
        try { await ensureSessionsTable(env); await env.DB.prepare("DELETE FROM auth_sessions WHERE expires_at<?").bind(nowIso()).run(); } catch (_) {}
        try { await ensureErrorsTable(env); await env.DB.prepare("DELETE FROM app_errors WHERE last_seen<?").bind(new Date(Date.now() - ERROR_RETENTION_MS).toISOString()).run(); } catch (_) {}
        try { await ensureDeletionsTable(env); await env.DB.prepare("DELETE FROM sync_deletions WHERE deleted_at<?").bind(new Date(Date.now() - 2 * DELTA_MAX_AGE_MS).toISOString()).run(); } catch (_) {}
      } catch (error) { console.warn("[handover] reminder skipped:", String(error?.message || "unknown").slice(0, 160)); }
      try { await sendWeeklySummary(env); } catch (error) { console.warn("[weekly-summary] skipped:", String(error?.message || "unknown").slice(0, 160)); }
      try { await checkUsage(env); } catch (error) { console.warn("[usage] skipped:", String(error?.message || "unknown").slice(0, 160)); }
    })());
  },
  async fetch(request, env, ctx) {
    try {
      if (request.headers.get("Upgrade") === "websocket" && new URL(request.url).pathname.replace(/\/+$/, "") === "/sync") {
        const pair = new WebSocketPair();
        const client = pair[0];
        const server = pair[1];
        server.accept();
        server.send(JSON.stringify({ type: "status", db: !!env.DB, at: Date.now() }));
        server.addEventListener("message", () => { try { server.send(JSON.stringify({ type: "pong", at: Date.now() })); } catch (e) {} });
        return new Response(null, { status: 101, webSocket: client });
      }
      if (request.method === "OPTIONS") return new Response(null, { status: 204, headers: corsHeaders });
      const url = new URL(request.url);
      const path = url.pathname.replace(/\/+$/, "") || "/";
      // Preserve the multipart stream for the secure image proxy; JSON parsing consumes the body.
      const imageUploadRequest = path === "/images/upload" && request.method === "POST";
      const body = ["POST", "PUT", "PATCH", "DELETE"].includes(request.method) && !imageUploadRequest ? await bodyOf(request) : {};

      // /health لا يلمس D1 (رد فوري). مع ?warm=1 يبدأ التسخين في الخلفية أثناء شاشة البداية.
      if (path === "/" || path === "/health") {
        if (url.searchParams.get("warm") === "1" && ctx && ctx.waitUntil) ctx.waitUntil(warmUp(env));
        return json({ status: "success", message: "Athir service is running", version: "4.1.0", build: "1.0.176-usage-watch", schema: SCHEMA_VERSION });
      }
      if (path === "/auth-sync" && request.method === "GET") return await authSync(env);
      // الدخول قبل أي تهيئة ثقيلة
      if (path === "/login" && request.method === "POST") return await fastLogin(request, body, env, ctx);

      // مسار الصور السريع: لا يشغّل تهيئة الجداول أو ترحيل سجلات الصيانة لكل صورة.
      // يظل التحقق من بيانات الحساب الفعلية إلزامياً، ولا نقبل AUTH_MODE كبديل للمصادقة.
      if (imageUploadRequest) {
        const key = clientKey(request);
        try {
          const attempt = await env.DB.prepare("SELECT locked_until FROM login_attempts WHERE key=?").bind(key).first();
          if (attempt && Number(attempt.locked_until) > Date.now()) {
            return json({ status: "error", message: "محاولات كثيرة. حاول لاحقاً." }, 429,
              { "Retry-After": String(Math.ceil((Number(attempt.locked_until) - Date.now()) / 1000)) });
          }
        } catch (_) { /* first-use database: failed authentication below initializes the limiter */ }
        const appUser = cleanName(decode(request.headers.get("X-App-User")));
        const appSecret = cleanName(decode(request.headers.get("X-App-Secret")));
        const adminUser = cleanName(decode(request.headers.get("X-Admin-User")));
        const adminSecret = cleanName(decode(request.headers.get("X-Admin-Secret")));
        const userName = appUser || adminUser;
        const secret = appSecret || adminSecret;
        await ensureTables(env); // 1.0.172: أعمدة نوع الحساب مطلوبة لقراءة الهوية هنا أيضًا (المسار السريع استعلام واحد)
        const upToken = requestToken(request);
        const who = upToken ? await sessionWho(env, upToken) : (cleanName(env.LEGACY_AUTH) === "off" ? null : await verifyCredentials(env, userName, secret));
        if (upToken && !who) return json({ status: "error", code: "session_expired", message: "انتهت الجلسة، سجّل الدخول مرة أخرى" }, 401);
        if (!who || (!upToken && adminUser && !appUser && who.isAdmin !== true)) {
          if (userName && secret) await limitFail(env, key);
          return json({ status: "error", message: "تسجيل الدخول مطلوب أو انتهت صلاحيته" }, 401);
        }
        try { await env.DB.prepare("DELETE FROM login_attempts WHERE key=?").bind(key).run(); } catch (_) {}
        if (who.viewer === true) return json({ status: "error", code: "viewer_read_only", message: "حساب مراقبة: للعرض فقط، لا يمكنه رفع الصور" }, 403);
        return await handleImageUpload(request, env, { ok: true, ...who });
      }

      await ensureTables(env);
      await maybeScrub(env);
      await migrateLegacyMaintenance(env);


      // 🔒 بوابة المصادقة: كل ما بعد هذا السطر يتطلب هوية صحيحة (AUTH_MODE=monitor يوقف الإلزام مؤقتاً للتشخيص فقط)
      {
        const key = clientKey(request);
        const lim = await limitStatus(env, key);
        if (lim.blocked) return json({ status: "error", message: "محاولات كثيرة. حاول لاحقاً." }, 429, { "Retry-After": String(lim.retryAfter) });
        const who = await authenticate(request, body, env);
        if (!who.ok && who.sessionExpired) return json({ status: "error", code: "session_expired", message: "انتهت الجلسة، سجّل الدخول مرة أخرى" }, 401);
        if (!who.ok) {
          if (cleanName(env.AUTH_MODE) === "monitor") {
            console.warn("[auth-monitor] طلب بلا هوية صالحة:", request.method, path);
          } else {
            if (who.presented) await limitFail(env, key);
            return json({ status: "error", message: "غير مصرح: سجّل الدخول أولاً" }, 401);
          }
        }
        request.__who = who;
      }

      // 🔒 1.0.172: حساب المراقب للعرض فقط — نقطة منع واحدة لكل طلبات الكتابة (لا تعتمد على إخفاء الأزرار في التطبيق).
      if (request.__who?.viewer === true && request.method !== "GET" && !VIEWER_WRITE_PATHS.has(path))
        return json({ status: "error", code: "viewer_read_only", message: "حساب مراقبة: للعرض فقط، لا يمكنه الإضافة أو التعديل" }, 403);

      // 1.0.105: إصدار رمز جلسة (يستعمله الهاتف القديم مرة واحدة لتحويل كلمة المرور المحفوظة إلى رمز دون إعادة الدخول).
      if (path === "/auth/session" && request.method === "POST") {
        if (!request.__who?.ok) return json({ status: "error", message: "تسجيل الدخول مطلوب" }, 401);
        const s = await issueSession(env, request.__who.userName, body.device);
        return json({ status: "success", token: s.token, expiresAt: s.expiresAt, user: identityJson(request.__who) });
      }
      // 1.0.172: نوع الحساب وصلاحياته الحالية (يحدّث بها التطبيق نفسه دون خروج).
      if (path === "/auth/me" && request.method === "GET") return json({ status: "success", user: identityJson(request.__who) });
      if (path === "/auth/logout" && request.method === "POST") {
        const t = requestToken(request);
        if (t) { await ensureSessionsTable(env); await env.DB.prepare("DELETE FROM auth_sessions WHERE token_hash=?").bind(await sha256Hex(t)).run(); authCache.clear(); }
        return json({ status: "success" });
      }
      // 1.0.108: سجل الأعطال
      if (path === "/errors" && request.method === "POST") {
        if (!request.__who?.ok) return json({ status: "error", message: "تسجيل الدخول مطلوب" }, 401);
        const n = await recordAppErrors(env, body.reports, request.__who.userName, ctx);
        return json({ status: "success", accepted: Math.min(20, Array.isArray(body.reports) ? body.reports.length : 0), newIssues: n });
      }
      if (path === "/errors" && request.method === "GET") {
        if (!(request.__who?.isAdmin === true)) return json({ status: "error", message: "Unauthorized: Admin required" }, 403);
        await ensureErrorsTable(env);
        const rows = ((await env.DB.prepare("SELECT * FROM app_errors ORDER BY CASE status WHEN 'open' THEN 0 ELSE 1 END, last_seen DESC LIMIT 200").all()).results || []).map(r => ({
          fingerprint: r.fingerprint, kind: r.kind, section: r.section, message: r.message, stack: r.stack, firstSeen: r.first_seen, lastSeen: r.last_seen,
          count: Number(r.count || 0), users: parseJsonArray(r.users_json), devices: parseJsonArray(r.devices_json), versions: parseJsonArray(r.versions_json),
          status: r.status, fixedAt: r.fixed_at || "", reopened: Number(r.reopened) === 1 }));
        const dayAgo = new Date(Date.now() - 864e5).toISOString(), weekAgo = new Date(Date.now() - 7 * 864e5).toISOString();
        const open = rows.filter(r => r.status === "open");
        return json({ status: "success", errors: rows, summary: {
          open: open.length, today: open.filter(r => r.lastSeen > dayAgo).length, week: open.filter(r => r.lastSeen > weekAgo).length,
          top: open.slice().sort((a, b) => b.count - a.count)[0]?.fingerprint || "" } });
      }
      const errorAction = path.match(/^\/errors\/([0-9a-f]{16,64})\/(fixed|reopen|delete)$/);
      if (errorAction && request.method === "POST") {
        if (!(request.__who?.isAdmin === true)) return json({ status: "error", message: "Unauthorized: Admin required" }, 403);
        await ensureErrorsTable(env);
        const [, fp, act] = errorAction;
        if (act === "fixed") await env.DB.prepare("UPDATE app_errors SET status='fixed', fixed_at=?, reopened=0 WHERE fingerprint=?").bind(nowIso(), fp).run();
        else if (act === "reopen") await env.DB.prepare("UPDATE app_errors SET status='open', fixed_at=NULL WHERE fingerprint=?").bind(fp).run();
        else await env.DB.prepare("DELETE FROM app_errors WHERE fingerprint=?").bind(fp).run();
        return json({ status: "success" });
      }
      // المشرف: تسجيل خروج حساب من كل الأجهزة
      if (path === "/users/sessions/revoke" && request.method === "POST") {
        if (!(request.__who?.isAdmin === true)) return json({ status: "error", message: "Unauthorized: Admin required" }, 403);
        const name = cleanName(body.userName);
        if (!name) return json({ status: "error", message: "اسم الحساب مطلوب" }, 400);
        const n = await revokeSessions(env, name);
        await audit(env, "auth_sessions", name, "revoke_all", request.__who.userName || "admin", null, { sessions: n });
        return json({ status: "success", revoked: n });
      }


      if (path === "/admin/overview" && request.method === "GET") return await adminOverview(request, env);
      const checklistResponse = await handleChecklistRoute(request, env, path, url);
      if (checklistResponse) return checklistResponse;
      const handoverResponse = await handleHandoverRoute(request, env, ctx, path, url, body);
      if (handoverResponse) return handoverResponse;

      if (path === "/admin/scrub-secrets" && request.method === "POST") {
        if (!(request.__who && request.__who.isAdmin)) return json({ status: "error", message: "Unauthorized: Admin required" }, 403);
        await migrateSecretHashes(env); // يضمن وجود hash لكل حساب قبل مسح النص الصريح
        const r = await env.DB.prepare("UPDATE users SET secret='' WHERE secret_hash IS NOT NULL AND secret_hash!='' AND secret!=''").run();
        authCache.clear();
        return json({ status: "success", message: "تم مسح كلمات المرور النصية", cleared: r.meta?.changes ?? null });
      }

      if (path === "/notifications/devices" && request.method === "POST") {
        const owner=cleanName(request.__who?.userName);
        const token=cleanName(body.token);
        const platform=cleanName(body.platform || "android").toLowerCase();
        if (!request.__who?.ok || !owner) return json({status:"error",message:"تسجيل الدخول مطلوب"},401);
        if (!token || token.length>4096 || !["android"].includes(platform)) return json({status:"error",message:"رمز الجهاز أو النظام غير صالح"},400);
        await env.DB.prepare(`INSERT INTO push_devices(token,user_name,platform,created_at,updated_at) VALUES(?,?,?,?,?)
          ON CONFLICT(token) DO UPDATE SET user_name=excluded.user_name,platform=excluded.platform,updated_at=excluded.updated_at`)
          .bind(token,owner,platform,nowIso(),nowIso()).run();
        return json({status:"success",registered:true});
      }
      if (path === "/notifications/devices" && request.method === "DELETE") {
        const owner=cleanName(request.__who?.userName);
        const token=cleanName(body.token);
        if (!request.__who?.ok || !owner) return json({status:"error",message:"تسجيل الدخول مطلوب"},401);
        if (!token || token.length>4096) return json({status:"error",message:"رمز الجهاز غير صالح"},400);
        const result=await env.DB.prepare("DELETE FROM push_devices WHERE token=? AND user_name=?").bind(token,owner).run();
        return json({status:"success",removed:Number(result.meta?.changes||0)>0});
      }

      // إشعار تحديث التطبيق: للمسؤول فقط. بلا body يقرأ version.json؛ force=true يعيد الإرسال لنفس الإصدار.
      if (path === "/notifications/app-update" && request.method === "POST") {
        if (!(request.__who?.ok && request.__who.isAdmin === true)) return json({ status: "error", message: "للمسؤول فقط" }, 403);
        try {
          const manifest = await fetchUpdateManifest(env);
          const result = await announceAppUpdate(env, ctx, manifest, { force: body.force === true });
          await audit(env, "app_update", manifest.version, result.sent ? "notify" : "skip", request.__who.userName || "admin", null, { sent: result.sent });
          return json({ status: "success", ...result });
        } catch (error) {
          return json({ status: "error", message: String(error?.message || "تعذر إرسال إشعار التحديث").slice(0, 500), retryScheduled: true }, 502);
        }
      }

      if (path === "/users" && request.method === "GET") {
        const { results } = await env.DB.prepare("SELECT userName, section, isAdmin, COALESCE(job_title,'') AS job_title, COALESCE(shift_code,'') AS shift_code, COALESCE(account_role,'member') AS account_role, COALESCE(perm_reports,1) AS perm_reports, COALESCE(perm_export,1) AS perm_export, updated_at FROM users ORDER BY userName").all();
        const rows = results || [];
        if (request.__who?.isAdmin === true) {
          // للمشرف: عدد الأجهزة المسجّل دخولها لكل حساب
          try {
            await ensureSessionsTable(env);
            const counts = (await env.DB.prepare("SELECT lower(user_name) AS u, COUNT(*) AS n FROM auth_sessions WHERE expires_at>? GROUP BY lower(user_name)").bind(nowIso()).all()).results || [];
            const map = new Map(counts.map(c => [c.u, Number(c.n)]));
            rows.forEach(r => { r.sessions = map.get(String(r.userName).toLowerCase()) || 0; });
          } catch (_) {}
        }
        return json({ status: "success", users: rows });
      }
      if (path === "/users/add" && request.method === "POST") {
        if (!(request.__who?.isAdmin === true || await adminAuth(request, body, env))) return json({ status: "error", message: "Unauthorized: Admin required" }, 403);
        const u = body.user || {};
        const name = cleanName(u.userName);
        if (!name || !cleanName(u.secret) || ["admin", "مسؤول", "alhwas"].includes(name)) return json({ status: "error", message: "بيانات الحساب غير صالحة" }, 400);
        const sec = cleanName(u.secret);
        const hash = await hashSecret(env, sec);
        const jobTitle = cleanName(u.jobTitle || u.job_title || "").slice(0, 60);
        const shiftCode = normalizeShiftCode(u.shiftCode ?? u.shift_code);
        if (shiftCode === null) return json({ status: "error", message: "حرف الشفت يجب أن يكون A أو B أو C أو D" }, 400);
        const acct = accountFields(u, { account_role: "member", perm_reports: 1, perm_export: 1 });
        try { await env.DB.prepare("INSERT INTO users(userName,secret,secret_hash,section,isAdmin,job_title,shift_code,account_role,perm_reports,perm_export) VALUES(?,?,?,?,0,?,?,?,?,?)").bind(name, "", hash, u.section || "both", jobTitle, shiftCode, acct.role, acct.reports, acct.export).run(); }
        catch (e) { if (String(e).includes("UNIQUE")) return json({ status: "error", message: "Username already exists" }, 409); throw e; }
        return json({ status: "success", message: "User added" }, 201);
      }
      if (path === "/users/update" && request.method === "PUT") {
        if (!(request.__who?.isAdmin === true || await adminAuth(request, body, env))) return json({ status: "error", message: "Unauthorized: Admin required" }, 403);
        const oldName = cleanName(body.originalUserName), u = body.user || {}, name = cleanName(u.userName);
        if (!oldName || !name || oldName === "admin" && name !== "admin") return json({ status: "error", message: "بيانات الحساب غير صالحة" }, 400);
        const before = await env.DB.prepare("SELECT secret, secret_hash, COALESCE(job_title,'') AS job_title, COALESCE(shift_code,'') AS shift_code, COALESCE(account_role,'member') AS account_role, COALESCE(perm_reports,1) AS perm_reports, COALESCE(perm_export,1) AS perm_export FROM users WHERE userName=?").bind(oldName).first();
        if (!before) return json({ status: "error", message: "الحساب غير موجود" }, 404);
        // 1.0.113: كلمة المرور اختيارية عند التعديل؛ فارغة = تبقى كما هي.
        const sec = cleanName(u.secret);
        const passwordChanged = !!sec && !(await secretMatches(env, before, sec));
        const hash = sec ? await hashSecret(env, sec) : before.secret_hash;
        const legacySecret = sec ? "" : (before.secret || "");
        const jobTitle = (u.jobTitle !== undefined || u.job_title !== undefined) ? cleanName(u.jobTitle ?? u.job_title ?? "").slice(0, 60) : before.job_title;
        const shiftCode = (u.shiftCode !== undefined || u.shift_code !== undefined) ? normalizeShiftCode(u.shiftCode ?? u.shift_code) : before.shift_code;
        if (shiftCode === null) return json({ status: "error", message: "حرف الشفت يجب أن يكون A أو B أو C أو D" }, 400);
        const acct = accountFields(u, before);
        try { await env.DB.prepare("UPDATE users SET userName=?,secret=?,secret_hash=?,section=?,job_title=?,shift_code=?,account_role=?,perm_reports=?,perm_export=?,updated_at=? WHERE userName=?").bind(name, legacySecret, hash, u.section || "both", jobTitle, shiftCode, acct.role, acct.reports, acct.export, nowIso(), oldName).run(); }
        catch (e) { if (String(e).includes("UNIQUE")) return json({ status: "error", message: "New username already exists" }, 409); throw e; }
        await env.DB.prepare("UPDATE push_devices SET user_name=?,updated_at=? WHERE user_name=?").bind(name,nowIso(),oldName).run();
        await env.DB.prepare("UPDATE shift_handovers SET sender=? WHERE sender=?").bind(name,oldName).run();
        await env.DB.prepare("UPDATE shift_handovers SET receiver=? WHERE receiver=?").bind(name,oldName).run();
        // 1.0.105: تغيير كلمة المرور يُخرج الحساب من كل الأجهزة؛ تغيير الاسم فقط يُبقي الجلسات.
        let revoked = 0;
        if (passwordChanged) revoked = await revokeSessions(env, oldName);
        else { await ensureSessionsTable(env); await env.DB.prepare("UPDATE auth_sessions SET user_name=? WHERE lower(user_name)=lower(?)").bind(name, oldName).run(); }
        authCache.clear();
        return json({ status: "success", message: "User updated", sessionsRevoked: revoked });
      }
      if (path === "/users/delete" && request.method === "DELETE") {
        if (!(request.__who?.isAdmin === true || await adminAuth(request, body, env))) return json({ status: "error", message: "Unauthorized: Admin required" }, 403);
        const name = cleanName(body.userName); if (!name || name === "admin") return json({ status: "error", message: "Cannot delete admin account" }, 403);
        await env.DB.prepare("DELETE FROM push_devices WHERE user_name=?").bind(name).run();
        await env.DB.prepare("DELETE FROM users WHERE userName=?").bind(name).run();
        await revokeSessions(env, name);
        authCache.clear();
        return json({ status: "success", message: "User deleted" });
      }

      if (path === "/announcements/settings" && request.method === "GET") {
        const displayRow = await env.DB.prepare("SELECT setting_value FROM announcement_settings WHERE setting_key='display_count'").first();
        const rotateRow = await env.DB.prepare("SELECT setting_value FROM announcement_settings WHERE setting_key='auto_rotate'").first();
        const intervalRow = await env.DB.prepare("SELECT setting_value FROM announcement_settings WHERE setting_key='rotation_interval_seconds'").first();
        const rotateValue = String(rotateRow?.setting_value ?? "1").toLowerCase();
        const allowedIntervals = [5, 10, 15, 20, 25, 30];
        const configuredInterval = Math.floor(number(intervalRow?.setting_value, 10));
        return json({status:"success", settings:{
          displayCount:Math.min(5,Math.max(1,Math.floor(number(displayRow?.setting_value,3)))),
          autoRotate:["1","true","yes"].includes(rotateValue),
          rotationIntervalSeconds:allowedIntervals.includes(configuredInterval) ? configuredInterval : 10
        }});
      }
      if (path === "/announcements/settings" && request.method === "PUT") {
        if (!(request.__who && request.__who.isAdmin)) return json({ status: "error", message: "Unauthorized: Admin required" }, 403);
        const hasDisplayCount = Object.prototype.hasOwnProperty.call(body, "displayCount");
        const hasAutoRotate = Object.prototype.hasOwnProperty.call(body, "autoRotate");
        const hasRotationInterval = Object.prototype.hasOwnProperty.call(body, "rotationIntervalSeconds");
        if (!hasDisplayCount && !hasAutoRotate && !hasRotationInterval) return json({status:"error",message:"لم يتم تحديد إعداد للتحديث"},400);
        let count = null;
        if (hasDisplayCount) {
          count = Math.floor(number(body.displayCount,0));
          if(count<1||count>5) return json({status:"error",message:"عدد الإعلانات يجب أن يكون من 1 إلى 5"},400);
        }
        if (hasAutoRotate && typeof body.autoRotate !== "boolean") return json({status:"error",message:"قيمة التبديل التلقائي غير صحيحة"},400);
        const allowedIntervals = [5, 10, 15, 20, 25, 30];
        let interval = null;
        if (hasRotationInterval) {
          interval = Math.floor(number(body.rotationIntervalSeconds,0));
          if (!allowedIntervals.includes(interval)) return json({status:"error",message:"مدة عرض الإعلان يجب أن تكون من 5 إلى 30 ثانية بخطوات 5 ثوانٍ"},400);
        }
        const stamp=nowIso();
        if (hasDisplayCount) {
          await env.DB.prepare(`INSERT INTO announcement_settings(setting_key,setting_value,updated_at) VALUES('display_count',?,?) ON CONFLICT(setting_key) DO UPDATE SET setting_value=excluded.setting_value,updated_at=excluded.updated_at`).bind(String(count),stamp).run();
          await audit(env,"announcement_settings","display_count","update",request.__who.userName||"admin",null,{displayCount:count});
        }
        if (hasAutoRotate) {
          await env.DB.prepare(`INSERT INTO announcement_settings(setting_key,setting_value,updated_at) VALUES('auto_rotate',?,?) ON CONFLICT(setting_key) DO UPDATE SET setting_value=excluded.setting_value,updated_at=excluded.updated_at`).bind(body.autoRotate ? "1" : "0",stamp).run();
          await audit(env,"announcement_settings","auto_rotate","update",request.__who.userName||"admin",null,{autoRotate:body.autoRotate});
        }
        if (hasRotationInterval) {
          await env.DB.prepare(`INSERT INTO announcement_settings(setting_key,setting_value,updated_at) VALUES('rotation_interval_seconds',?,?) ON CONFLICT(setting_key) DO UPDATE SET setting_value=excluded.setting_value,updated_at=excluded.updated_at`).bind(String(interval),stamp).run();
          await audit(env,"announcement_settings","rotation_interval_seconds","update",request.__who.userName||"admin",null,{rotationIntervalSeconds:interval});
        }
        const displayRow = await env.DB.prepare("SELECT setting_value FROM announcement_settings WHERE setting_key='display_count'").first();
        const rotateRow = await env.DB.prepare("SELECT setting_value FROM announcement_settings WHERE setting_key='auto_rotate'").first();
        const intervalRow = await env.DB.prepare("SELECT setting_value FROM announcement_settings WHERE setting_key='rotation_interval_seconds'").first();
        const rotateValue = String(rotateRow?.setting_value ?? "1").toLowerCase();
        const configuredInterval = Math.floor(number(intervalRow?.setting_value, 10));
        return json({status:"success",settings:{
          displayCount:Math.min(5,Math.max(1,Math.floor(number(displayRow?.setting_value,3)))),
          autoRotate:["1","true","yes"].includes(rotateValue),
          rotationIntervalSeconds:allowedIntervals.includes(configuredInterval) ? configuredInterval : 10
        }});
      }
      if (path === "/announcements" && request.method === "GET") {
        const isAdmin = !!(request.__who && request.__who.isAdmin);
        const limit = Math.min(100, Math.max(1, number(url.searchParams.get("limit"), 50)));
        const where = isAdmin ? "" : "WHERE enabled=1";
        const { results } = await env.DB.prepare(`SELECT * FROM announcements ${where} ORDER BY sort_order ASC, updated_at DESC, id DESC LIMIT ?`).bind(limit).all();
        const rows = results || [];
        const etag = `\"ann:${isAdmin ? "admin" : "public"}:${rows.length}:${rows.map(r => `${r.id}:${r.updated_at}`).join("|")}\"`;
        if (request.headers.get("If-None-Match") === etag) {
          return new Response(null, { status: 304, headers: { ...corsHeaders, ETag: etag, "Cache-Control": "no-cache" } });
        }
        return json({ status: "success", announcements: rows.map(announcementFromRow), updated_at: rows[0]?.updated_at || null }, 200, {
          ETag: etag, "X-Updated-At": rows[0]?.updated_at || "", "Cache-Control": "no-cache"
        });
      }
      if (path === "/announcements" && request.method === "POST") {
        if (!(request.__who && request.__who.isAdmin)) return json({ status: "error", message: "Unauthorized: Admin required" }, 403);
        const input = parseAnnouncementInput(body.announcement || body.data || body);
        if (input.error) return json({ status: "error", message: input.error }, 400);
        const x = input.data, stamp = nowIso(), actor = request.__who.userName || "admin";
        const preview = x.link ? await fetchLinkPreview(x.link) : { linkTitle: "", linkImage: "" };
        const options = { linkMode: "preview", ...input.options, ...preview };
        if (!x.title && x.link) x.title = (preview.linkTitle || linkHost(x.link)).slice(0, 120);
        const result = await env.DB.prepare(`INSERT INTO announcements
          (title,message,image_url,link,options_json,category,related_type,related_id,enabled,notify_users,sound_enabled,sort_order,created_by,updated_at)
          VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?)`).bind(x.title,x.message,x.image_url,x.link||"",JSON.stringify(options),x.category,x.related_type,x.related_id,x.enabled,x.notify_users,x.sound_enabled,x.sort_order,actor,stamp).run();
        const row = await env.DB.prepare("SELECT * FROM announcements WHERE id=?").bind(result.meta?.last_row_id).first();
        await audit(env, "announcement", row.id, "create", actor, null, row);
        return json({ status: "success", announcement: announcementFromRow(row) }, 201);
      }
      if (path === "/announcements" && request.method === "PUT") {
        if (!(request.__who && request.__who.isAdmin)) return json({ status: "error", message: "Unauthorized: Admin required" }, 403);
        const source = body.announcement || body.data || body;
        const id = Math.floor(number(source.id, 0));
        if (id < 1) return json({ status: "error", message: "معرّف الإعلان مطلوب" }, 400);
        const before = await env.DB.prepare("SELECT * FROM announcements WHERE id=?").bind(id).first();
        if (!before) return json({ status: "error", message: "الإعلان غير موجود" }, 404);
        const input = parseAnnouncementInput(source, true);
        if (input.error) return json({ status: "error", message: input.error }, 400);
        const finalLink = input.data.link !== undefined ? input.data.link : (before.link || "");
        const mergedOptions = { linkMode: "preview", ...announcementOptions(before.options_json), ...input.options };
        if (input.data.link !== undefined && input.data.link !== (before.link || "")) Object.assign(mergedOptions, finalLink ? await fetchLinkPreview(finalLink) : { linkTitle: "", linkImage: "" });
        else if (finalLink && !mergedOptions.linkTitle && !mergedOptions.linkImage) Object.assign(mergedOptions, await fetchLinkPreview(finalLink));
        if (input.data.title === "" && finalLink) input.data.title = (mergedOptions.linkTitle || linkHost(finalLink)).slice(0, 120);
        if (JSON.stringify(mergedOptions) !== JSON.stringify(announcementOptions(before.options_json))) input.data.options_json = JSON.stringify(mergedOptions);
        const fields = Object.entries(input.data);
        if (!fields.length) return json({ status: "error", message: "لا توجد تغييرات للإعلان" }, 400);
        const sets = fields.map(([column]) => `${column}=?`);
        const values = fields.map(([, value]) => value);
        const stamp = nowIso(), actor = request.__who.userName || "admin";
        sets.push("updated_at=?"); values.push(stamp, id);
        await env.DB.prepare(`UPDATE announcements SET ${sets.join(",")} WHERE id=?`).bind(...values).run();
        const after = await env.DB.prepare("SELECT * FROM announcements WHERE id=?").bind(id).first();
        await audit(env, "announcement", id, "update", actor, before, after);
        return json({ status: "success", announcement: announcementFromRow(after) });
      }
      if (path === "/announcements" && request.method === "DELETE") {
        if (!(request.__who && request.__who.isAdmin)) return json({ status: "error", message: "Unauthorized: Admin required" }, 403);
        const source = body.announcement || body.data || body;
        const id = Math.floor(number(source.id, 0));
        if (id < 1) return json({ status: "error", message: "معرّف الإعلان مطلوب" }, 400);
        const before = await env.DB.prepare("SELECT * FROM announcements WHERE id=?").bind(id).first();
        if (!before) return json({ status: "error", message: "الإعلان غير موجود" }, 404);
        const actor = request.__who.userName || "admin";
        // 1.0.129: حذف حقيقي للصف (قبلها كان يُطفئ فقط). الصف مستقل ولا يحذف سجل الصيانة المرتبط به.
        await env.DB.prepare("DELETE FROM announcements WHERE id=?").bind(id).run();
        await audit(env, "announcement", id, "delete", actor, before, null);
        return json({ status: "success", deletedId: id });
      }

      if (path === "/offline/operations" && request.method === "POST" && /^handover_/.test(cleanName(body.type))) {
        return await handleOfflineHandover(env, ctx, request.__who || {}, body);
      }
      if (path === "/offline/operations" && request.method === "POST") {
        const actor=cleanName(request.__who && request.__who.userName);
        if(!actor) return json({status:"error",message:"هوية الحساب غير متاحة"},401);
        const result=await applyOfflineOperation(env,request.__who,body);
        if(result.ok && !result.duplicate && cleanName(body.type)==="maintenance_create"){
          const entry=body.payload?.entry && typeof body.payload.entry==="object" ? body.payload.entry : {};
          const events=pumpInstallationEventsFromMaintenanceRows([entry],request.__who.userName);
          if(events.length){
            const currentInstallations=await getStore(env,"pump_part_installations");
            const merged=mergePumpInstallationEvents(currentInstallations.data?.events,events);
            await setStore(env,"pump_part_installations",{events:merged});
          }
        }
        if(result.ok && !result.duplicate && Array.isArray(result.pushInventoryEvents)){
          for(const event of result.pushInventoryEvents) notifyInventoryEvent(env,ctx,event);
        }
        delete result.pushInventoryEvents;
        delete result.pushLowStock;
        return json(result,result.ok?200:(result.status||409));
      }
      if (path === "/inventory/items" && request.method === "GET") {
        const cursor = deltaCursor(), since = deltaSince(url);
        if (since) {
          // 1.0.107: الأصناف التي تغيّرت فقط؛ المؤرشفة تُرسل كأرقام للحذف من الهاتف
          const rows = (await env.DB.prepare("SELECT * FROM inventory_items WHERE replace(updated_at,' ','T') > ? ORDER BY name_ar").bind(since).all()).results || [];
          return json({ status: "success", delta: true, cursor, items: rows.filter(r => Number(r.active) === 1).map(itemFromRow), removedIds: rows.filter(r => Number(r.active) !== 1).map(r => r.id) });
        }
        return json({ status: "success", items: await listItems(env), cursor });
      }
      if (path === "/inventory/items" && request.method === "POST") {
        const input=body.item||body;
        const itemName=cleanName(input.name_ar||input.name||input.item);
        const beforeRow=itemName?await env.DB.prepare("SELECT id,active FROM inventory_items WHERE name_ar=?").bind(itemName).first():null;
        const id = await upsertItem(env, input, { recordInitialMovement: true, userName: body.userName });
        const row = await env.DB.prepare("SELECT * FROM inventory_items WHERE id=?").bind(id).first();
        if(!beforeRow || Number(beforeRow.active)!==1) notifyInventoryEvent(env,ctx,inventoryChangeEvent("item_added",row,0,Number(row?.quantity||0),{source:"inventory_item_create"}));
        return json({ status: "success", item: itemFromRow(row) }, 201);
      }
      if (path === "/inventory/items" && request.method === "PUT") {
        const input={ ...(body.item || body), qty: undefined };
        const itemName=cleanName(input.name_ar||input.name||input.item);
        const beforeRow=itemName?await env.DB.prepare("SELECT id,active FROM inventory_items WHERE name_ar=?").bind(itemName).first():null;
        const id = await upsertItem(env, input);
        const row = await env.DB.prepare("SELECT * FROM inventory_items WHERE id=?").bind(id).first();
        if(!beforeRow || Number(beforeRow.active)!==1) notifyInventoryEvent(env,ctx,inventoryChangeEvent("item_added",row,0,Number(row?.quantity||0),{source:"inventory_item_create"}));
        return json({ status: "success", item: itemFromRow(row) });
      }
      if (path === "/inventory/items" && request.method === "DELETE") {
        const id = number(body.itemId, 0); if (!id) return json({ status: "error", message: "itemId مطلوب" }, 400);
        await env.DB.prepare("UPDATE inventory_items SET active=0, barcode=NULL, updated_at=? WHERE id=?").bind(nowIso(), id).run();
        return json({ status: "success", message: "Item archived" });
      }
      if ((path === "/inventory/movements" || path === "/inventory/movement") && request.method === "POST") {
        const result = await applyMovement(env, body, request, ctx);
        return result.ok === false ? json(result, result.status || 409) : json({ status: "success", ...result });
      }
      if (path === "/inventory/movements" && request.method === "GET") {
        const limit = Math.min(500, Math.max(1, number(url.searchParams.get("limit"), 100)));
        const { results } = await env.DB.prepare("SELECT * FROM inventory_movements ORDER BY id DESC LIMIT ?").bind(limit).all();
        return json({ status: "success", movements: results || [] });
      }


      if (path === "/backup" && request.method === "GET") {
        if (!hasAdminRole(request)) return json({ status: "error", message: "Unauthorized: Admin required" }, 403);
        const stored = await getStore(env, "backup");
        if (stored.data && Array.isArray(stored.data.inventory) && stored.data.inventory.length) {
          return json({ status: "success", data: stored.data, updated_at: stored.updated_at || null });
        }
        const rows = await env.DB.prepare("SELECT data, updated_at FROM backups WHERE type IN ('store:inventory','store:backup') ORDER BY id DESC LIMIT 30").all();
        for (const row of rows.results || []) {
          try {
            const data = JSON.parse(row.data || "{}");
            if (Array.isArray(data.inventory) && data.inventory.length) return json({ status: "success", data, updated_at: row.updated_at || null, source: "backups-table" });
          } catch {}
        }
        const inventoryStore = await getStore(env, "inventory");
        const blob = inventoryStore.data || {};
        if (Array.isArray(blob.inventory) && blob.inventory.length) {
          return json({ status: "success", data: blob, updated_at: inventoryStore.updated_at || null, source: "inventory-store" });
        }
        const live = await listItems(env);
        if (live.length) return json({ status: "success", data: { inventory: live, inventoryTimestamp: Date.now() }, updated_at: inventoryStore.updated_at || null, source: "inventory-table" });
        return json({ status: "error", message: "لا توجد نسخة فيها أصناف" }, 404);
      }
      if (path === "/backup" && ["PUT", "POST"].includes(request.method)) {
        if (!hasAdminRole(request)) return json({ status: "error", message: "Unauthorized: Admin required" }, 403);
        const data = body.data || body;
        if (!Array.isArray(data.inventory) || !data.inventory.length) return json({ status: "error", message: "نسخة فارغة لم تُحفظ" }, 409);
        const fitted = fitBackup(data);
        const updated_at = await setStore(env, "backup", fitted.data);
        return json({ status: "success", message: "Backup saved", updated_at, items: fitted.data.inventory.length, trimmed: fitted.trimmed });
      }
      if (path === "/inventory" && request.method === "GET") {
        const stored = await getStore(env, "inventory");
        const blob = stored.data || {};
        let table = await readInventoryBundle(env);
        if (!table.items.length) table.items = await recoverInventory(env);
        const blobItems = Array.isArray(blob.inventory) ? blob.inventory : [];
        const have = new Set(table.items.map(it => it.name_ar));
        const deletedSet = new Set(table.deleted || []);
        const missing = blobItems.filter(it => it && (it.name_ar || it.name) && !have.has(cleanName(it.name_ar || it.name)) && !deletedSet.has(cleanName(it.name_ar || it.name)));
        if (missing.length) {
          await syncInventoryTables(env, missing, [], "keep-zero");
          table = await readInventoryBundle(env);
        }
        if (!table.items.length && Array.isArray(blob.inventory) && blob.inventory.length) {
          await syncInventoryTables(env, blob.inventory, blob.inventoryLogs || [], "migrate");
          table = await readInventoryBundle(env);
        }
        const payload = {
          inventory: table.items.length ? table.items : (Array.isArray(blob.inventory) ? blob.inventory : []),
          inventoryLogs: table.inventoryLogs.length ? table.inventoryLogs : (Array.isArray(blob.inventoryLogs) ? blob.inventoryLogs : []),
          users: Array.isArray(blob.users) ? blob.users : [],
          visitorLogs: blob.visitorLogs || [],
          inventoryTimestamp: blob.inventoryTimestamp || Date.now(),
          deletedItems: table.deleted || []
        };
        const etag = `"inv:${stored.updated_at || "empty"}:${payload.inventory.length}:${payload.inventoryLogs.length}:${inventorySignature(payload.inventory)}"`;
        if (request.headers.get("If-None-Match") === etag) return new Response(null, { status: 304, headers: { ...corsHeaders, ETag: etag, "Cache-Control": "no-cache" } });
        return json({ status: "success", data: payload, items: payload.inventory, updated_at: stored.updated_at || null }, 200, { ETag: etag, "X-Updated-At": stored.updated_at || "", "Cache-Control": "no-cache" });
      }
      if (path === "/inventory" && ["PUT", "POST"].includes(request.method)) {
        const data = body.data || body;
        const restoreMode = data.restore === true;
        if (restoreMode) {
          const who = await appIdentity(request, env);
          if (!who.isAdmin && !(await adminAuth(request, body, env))) {
            return json({ status: "error", message: "الاسترجاع يتطلب صلاحية المدير" }, 403);
          }
        }

        // 🔒 حماية المخزون:
        // الصنف الذي أصبحت كميته 0 يبقى صنفاً فعالاً ولا يُعامل كحذف.
        // لا نسمح باختفاء صنف من القائمة إلا إذا أُرسل اسمه ضمن deletedItems
        // وكان غائباً فعلاً من القائمة المرسلة. والأهم: نتحقق من ذلك قبل تنفيذ الحذف.
        const live = await listItems(env);
        const submittedItems = Array.isArray(data.inventory) ? data.inventory : null;
        const submittedNames = new Set(
          (submittedItems || [])
            .map(it => cleanName(it && (it.name_ar || it.name || it.item)))
            .filter(Boolean)
        );
        const requestedDeletes = namesFrom(data.deletedItems);
        // إذا كان الصنف موجوداً في القائمة المرسلة، فوجوده هو الدليل الأقوى على أنه ليس حذفاً.
        // حتى لو كان qty = 0، يجب أن يبقى active=1.
        const effectiveDeletes = requestedDeletes.filter(name => !submittedNames.has(name));
        const liveDeleteNames = new Set(
          effectiveDeletes.filter(name => live.some(it => it.name_ar === name))
        );
        const expectedLiveAfterExplicitDeletes = live.length - liveDeleteNames.size;

        if (!restoreMode && submittedItems && submittedItems.length < expectedLiveAfterExplicitDeletes) {
          return json({
            status: "error",
            message: "رُفض الحفظ لحماية المخزون: توجد أصناف مفقودة من القائمة. الصفر يُحفظ ككمية صفر ولا يُعتبر حذفاً.",
            items: live
          }, 409);
        }

        // تنفيذ الحذف/إعادة التسمية الصريحين فقط بعد نجاح فحص الحماية.
        // وتمرير قائمة محمية يمنع حذف صنف موجود فيها حتى لو وصل deletedItems بالخطأ.
        const safeOpsData = {
          ...data,
          deletedItems: effectiveDeletes
        };
        const ops = await applyExplicitItemOps(env, safeOpsData);

        const syncResult = submittedItems ? await syncInventoryTables(env, submittedItems, data.inventoryLogs || [], data.userName || "", {notifyLowStock:!restoreMode,notifyInventoryChanges:!restoreMode,ctx}) : null;
        // 3) الاسترجاع يستبدل: كل صنف غير موجود في النسخة يُؤرشف
        if (restoreMode && Array.isArray(data.inventory)) {
          const keep = new Set(data.inventory.map(it => cleanName(it && (it.name_ar || it.name || it.item))).filter(Boolean));
          const stamp = nowIso();
          const extra = (await listItems(env)).filter(it => !keep.has(it.name_ar));
          await runBatches(env, extra.map(it => env.DB.prepare("UPDATE inventory_items SET active=0, barcode=NULL, updated_at=? WHERE id=?").bind(stamp, it.id)));
        }
        let prevBlob = {};
        try { const prev = await getStore(env, "inventory"); prevBlob = (prev && prev.data) || {}; } catch (_) {}
        const slim = {
          users: Array.isArray(data.users) ? data.users : (Array.isArray(prevBlob.users) ? prevBlob.users : []),
          visitorLogs: data.visitorLogs !== undefined ? data.visitorLogs : (prevBlob.visitorLogs || []),
          inventoryTimestamp: data.inventoryTimestamp || Date.now()
        };
        const updated_at = await setStore(env, "inventory", slim);
        const bundle = await readInventoryBundle(env);
        return json({ status: "success", message: "Inventory saved", updated_at, items: bundle.items, deletedItems: bundle.deleted, ops, warnings: (syncResult && syncResult.warnings) || [], failed: (syncResult && syncResult.failed) || 0 });
      }

      if (path.startsWith("/maintenance/work-orders/") && path.endsWith("/parts") && request.method === "GET") {
        const id=Number(path.split('/')[3]); const {results}=await env.DB.prepare('SELECT * FROM maintenance_parts WHERE work_order_id=? ORDER BY id DESC').bind(id).all();
        return json({status:"success",parts:results||[]});
      }
      if (path.startsWith("/maintenance/work-orders/") && path.endsWith("/parts") && request.method === "POST") {
        const id=Number(path.split('/')[3]); const result=await issueMaintenancePart(env,request,id,body,ctx); if(result.insufficient)return json({status:"error",message:"الكمية غير متوفرة",available:result.available},409); return json({status:"success",...result},201);
      }
      if (path.startsWith("/maintenance/work-orders/") && path.endsWith("/comments") && request.method === "GET") {
        const id=Number(path.split('/')[3]); const {results}=await env.DB.prepare('SELECT * FROM maintenance_comments WHERE work_order_id=? ORDER BY id DESC').bind(id).all(); return json({status:"success",comments:results||[]});
      }
      if (path.startsWith("/maintenance/work-orders/") && path.endsWith("/comments") && request.method === "POST") {
        const id=Number(path.split('/')[3]), comment=cleanName(body.comment), actor=request.__who||{}, actorName=workOrderActorName(actor);
        if(!actor.ok||!actorName)return json({status:"error",message:"تسجيل الدخول مطلوب"},401);
        if(!id)return json({status:"error",message:"معرف غير صالح"},400);
        if(!comment)return json({status:"error",message:"التعليق مطلوب"},400);
        const order=await env.DB.prepare('SELECT id FROM maintenance_work_orders WHERE id=?').bind(id).first();
        if(!order)return json({status:"error",message:"أمر العمل غير موجود"},404);
        const r=await env.DB.prepare('INSERT INTO maintenance_comments(work_order_id,comment,user_name) VALUES(?,?,?)').bind(id,comment,actorName).run();
        await audit(env,'maintenance_work_order',id,'comment',actorName,null,{comment});
        return json({status:"success",id:r.meta?.last_row_id},201);
      }
      if (path === "/reports/maintenance/summary" && request.method === "GET") {
        const totals=await env.DB.prepare(`SELECT COUNT(*) total, SUM(CASE WHEN status='closed' THEN 1 ELSE 0 END) closed, SUM(CASE WHEN status!='closed' THEN 1 ELSE 0 END) open, SUM(CASE WHEN priority IN ('urgent','high') AND status!='closed' THEN 1 ELSE 0 END) urgent FROM maintenance_work_orders`).first();
        const byTech=await env.DB.prepare(`SELECT assigned_to,COUNT(*) total,SUM(CASE WHEN status='closed' THEN 1 ELSE 0 END) closed FROM maintenance_work_orders WHERE assigned_to!='' GROUP BY assigned_to ORDER BY closed DESC LIMIT 20`).all();
        const parts=await env.DB.prepare(`SELECT item_name,SUM(quantity) quantity FROM maintenance_parts WHERE status='issued' GROUP BY item_name ORDER BY quantity DESC LIMIT 20`).all();
        const assets=await env.DB.prepare(`SELECT asset_code,COUNT(*) total FROM maintenance_work_orders WHERE asset_code!='' GROUP BY asset_code ORDER BY total DESC LIMIT 20`).all();
        return json({status:"success",summary:{totals:totals||{},technicians:byTech.results||[],parts:parts.results||[],assets:assets.results||[]}});
      }

      if (path === "/maintenance/migrate" && ["GET", "POST"].includes(request.method)) {
        if (!(request.__who && request.__who.isAdmin) && cleanName(env.AUTH_MODE) !== "monitor") return json({ status: "error", message: "Unauthorized: Admin required" }, 403);
        return json({ status:"success", migration: await migrateLegacyMaintenance(env) });
      }
      if (path === "/maintenance/assets" && request.method === "GET") {
        const withArchived=url.searchParams.get('include_archived')==='1';
        const { results }=await env.DB.prepare(`SELECT * FROM maintenance_assets ${withArchived?'':"WHERE status!='archived'"} ORDER BY name`).all();
        return json({status:"success",assets:results||[]});
      }
      if (path === "/maintenance/assets" && request.method === "POST") {
        const x=body.asset||body; const code=cleanName(x.asset_code||x.code||x.name), name=cleanName(x.name||x.asset_name);
        if(!code||!name)return json({status:"error",message:"asset_code و name مطلوبان"},400);
        const r=await env.DB.prepare(`INSERT INTO maintenance_assets(asset_code,name,asset_type,site,serial_number,barcode,notes,created_by)
          VALUES(?,?,?,?,?,?,?,?)`).bind(code,name,x.asset_type||'equipment',x.site||'',x.serial_number||'',x.barcode||null,x.notes||'',x.created_by||'').run();
        await audit(env,'maintenance_asset',r.meta?.last_row_id,'create',x.created_by,null,x);
        return json({status:"success",id:r.meta?.last_row_id},201);
      }
      const assetRoute = path.match(/^\/maintenance\/assets\/(\d+)(?:\/(archive|restore))?$/);
      if (assetRoute && ["PATCH", "POST", "DELETE"].includes(request.method)) {
        const assetId=Number(assetRoute[1]), sub=assetRoute[2]||"";
        const actor=request.__who||{}, actorName=workOrderActorName(actor);
        if(!actorName)return json({status:"error",message:"تسجيل الدخول مطلوب"},401);
        if(!canManageAssets(actor))return json({status:"error",message:"غير مصرح: إدارة الأصول للمشرف فقط"},403);
        if(request.method==="DELETE")return json({status:"error",message:"حذف الأصول غير متاح؛ استخدم الأرشفة"},405,{Allow:"PATCH, POST"});
        const before=await env.DB.prepare('SELECT * FROM maintenance_assets WHERE id=?').bind(assetId).first();
        if(!before)return json({status:"error",message:"الأصل غير موجود"},404);
        if(!sub&&request.method==="PATCH"){
          if(before.status==="archived")return json({status:"error",message:"الأصل مؤرشف؛ استعده أولًا ثم عدّله",code:"asset_archived"},409);
          const x=body.asset||body;
          if(Object.prototype.hasOwnProperty.call(x,'asset_code')&&cleanName(x.asset_code)!==cleanName(before.asset_code))return json({status:"error",message:"رمز الأصل لا يتغيّر لأنه يربط أوامر العمل وسجلات الصيانة"},400);
          const sets=[],vals=[];
          for(const k of ASSET_EDITABLE_FIELDS)if(Object.prototype.hasOwnProperty.call(x,k)){
            let v=cleanName(x[k]);
            if(k==="name"&&!v)return json({status:"error",message:"اسم الأصل مطلوب"},400);
            if(k==="barcode")v=v||null;
            if(k==="asset_type")v=v||"equipment";
            sets.push(`${k}=?`);vals.push(v);
          }
          if(!sets.length)return json({status:"error",message:"لا توجد حقول للتعديل"},400);
          sets.push('updated_at=?');vals.push(nowIso(),assetId);
          try{await env.DB.prepare(`UPDATE maintenance_assets SET ${sets.join(',')} WHERE id=? AND status!='archived'`).bind(...vals).run();}
          catch(e){if(/UNIQUE/i.test(String(e&&e.message||e)))return json({status:"error",message:"الباركود مستخدم لأصل آخر"},409);throw e;}
          const after=await env.DB.prepare('SELECT * FROM maintenance_assets WHERE id=?').bind(assetId).first();
          await audit(env,'maintenance_asset',assetId,'update',actorName,before,after);
          return json({status:"success",asset:after});
        }
        if(sub==="archive"&&request.method==="POST"){
          if(before.status==="archived")return json({status:"success",asset:before,already:true});
          const stamp=nowIso();
          const r=await env.DB.prepare("UPDATE maintenance_assets SET status='archived',archived_at=?,archived_by=?,updated_at=? WHERE id=? AND status!='archived'").bind(stamp,actorName,stamp,assetId).run();
          const after=await env.DB.prepare('SELECT * FROM maintenance_assets WHERE id=?').bind(assetId).first();
          if(r.meta?.changes>0)await audit(env,'maintenance_asset',assetId,'archive',actorName,before,{...after,reason:cleanName(body.reason).slice(0,300)});
          return json({status:"success",asset:after});
        }
        if(sub==="restore"&&request.method==="POST"){
          if(before.status!=="archived")return json({status:"success",asset:before,already:true});
          const stamp=nowIso();
          const r=await env.DB.prepare("UPDATE maintenance_assets SET status='active',archived_at=NULL,archived_by='',updated_at=? WHERE id=? AND status='archived'").bind(stamp,assetId).run();
          const after=await env.DB.prepare('SELECT * FROM maintenance_assets WHERE id=?').bind(assetId).first();
          if(r.meta?.changes>0)await audit(env,'maintenance_asset',assetId,'restore',actorName,before,after);
          return json({status:"success",asset:after});
        }
      }
      if (path === "/maintenance/work-orders" && request.method === "GET") {
        const status=url.searchParams.get('status'), assignee=url.searchParams.get('assigned_to');
        let sql="SELECT * FROM maintenance_work_orders WHERE 1=1", binds=[];
        if(status){sql+=" AND status=?";binds.push(status);} if(assignee){sql+=" AND assigned_to=?";binds.push(assignee);}
        sql+=" ORDER BY CASE priority WHEN 'urgent' THEN 1 WHEN 'high' THEN 2 WHEN 'medium' THEN 3 ELSE 4 END, updated_at DESC LIMIT 1000";
        const {results}=await env.DB.prepare(sql).bind(...binds).all(); return json({status:"success",workOrders:(results||[]).map(workOrderRow)});
      }
      if (path === "/maintenance/work-orders" && request.method === "POST") {
        const actor=request.__who||{}, actorName=workOrderActorName(actor);
        if(!actor.ok||!actorName)return json({status:"error",message:"تسجيل الدخول مطلوب"},401);
        const x=body.workOrder||body; const no=cleanName(x.work_order_no)||`ATH-${Date.now()}`;
        if(!cleanName(x.description))return json({status:"error",message:"description مطلوب"},400);
        if(await archivedAssetFor(env,x,null))return json({status:"error",message:"الأصل مؤرشف ولا يمكن اختياره لأعمال جديدة",code:"asset_archived"},409);
        const r=await env.DB.prepare(`INSERT INTO maintenance_work_orders
          (work_order_no,asset_id,asset_code,site,problem_type,priority,status,assigned_to,created_by,description,root_cause,solution,started_at)
          VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?)`).bind(no,x.asset_id||null,x.asset_code||'',x.site||'',x.problem_type||'',x.priority||'medium',x.status||'open',x.assigned_to||'',actorName,x.description||'',x.root_cause||'',x.solution||'',x.started_at||null).run();
        const row=await env.DB.prepare('SELECT * FROM maintenance_work_orders WHERE id=?').bind(r.meta?.last_row_id).first();
        await audit(env,'maintenance_work_order',r.meta?.last_row_id,'create',actorName,null,row);
        // 1.0.154: العاجل للمناوب الآن (+ المسؤول + المشرفين)؛ غير العاجل للجميع كما كان.
        const urgentTo=cleanName(row?.priority).toLowerCase()==="urgent"?await urgentOrderRecipients(env,row):null;
        scheduleFcm(env,ctx,await withOpenRef(env,await maintenanceNotification(env,row,"maintenance.created",{title:x.notify_title,crew:x.notify_crew}),"work_order",row.id),urgentTo?{users:urgentTo}:{});
        return json({status:"success",workOrder:workOrderRow(row)},201);
      }
      if (path.startsWith("/maintenance/work-orders/") && request.method === "PATCH") {
        const id=Number(path.split('/').pop()); if(!id)return json({status:"error",message:"معرف غير صالح"},400);
        const actor=request.__who||{}, actorName=workOrderActorName(actor);
        if(!actor.ok||!actorName)return json({status:"error",message:"تسجيل الدخول مطلوب"},401);
        const before=await env.DB.prepare('SELECT * FROM maintenance_work_orders WHERE id=?').bind(id).first(); if(!before)return json({status:"error",message:"أمر العمل غير موجود"},404);
        if(!canManageWorkOrder(actor,before) && !(await ownsLinkedMaintenanceLog(env,actor,before)))return json({status:"error",message:"غير مصرح: أمر العمل ليس باسمك ولا سجل الصيانة المرتبط به"},403);
        const x=body.workOrder||body; const allowed=['asset_id','asset_code','site','problem_type','priority','status','assigned_to','description','root_cause','solution','started_at','completed_at','approved_by'];
        if((Object.prototype.hasOwnProperty.call(x,'asset_id')||Object.prototype.hasOwnProperty.call(x,'asset_code'))&&await archivedAssetFor(env,x,before))return json({status:"error",message:"الأصل مؤرشف ولا يمكن اختياره لأعمال جديدة",code:"asset_archived"},409);
        const completing=Object.prototype.hasOwnProperty.call(x,'status')&&isMaintenanceCompleted(x.status)&&!isMaintenanceCompleted(before.status);
        const completionAt=completing?(cleanName(x.completed_at)||nowIso()):"";
        const sets=[],vals=[];for(const k of allowed)if(Object.prototype.hasOwnProperty.call(x,k)){sets.push(`${k}=?`);vals.push(k==='completed_at'&&completing?completionAt:x[k]);}
        if(completing&&!Object.prototype.hasOwnProperty.call(x,'completed_at')){sets.push('completed_at=?');vals.push(completionAt);}
        sets.push('updated_at=?');vals.push(nowIso(),id);
        await env.DB.prepare(`UPDATE maintenance_work_orders SET ${sets.join(',')} WHERE id=?`).bind(...vals).run();
        const after=await env.DB.prepare('SELECT * FROM maintenance_work_orders WHERE id=?').bind(id).first(); await audit(env,'maintenance_work_order',id,'update',actorName,before,after);
        if(completing) {
          scheduleFcm(env,ctx,await withOpenRef(env,await maintenanceNotification(env,after,"maintenance.completed",{title:x.notify_title,crew:x.notify_crew}),"work_order",id));
        } else if (!isMaintenanceInProgress(before.status) && isMaintenanceInProgress(after.status)) {
          scheduleFcm(env,ctx,await withOpenRef(env,await maintenanceNotification(env,after,"maintenance.in_progress",{title:x.notify_title,crew:x.notify_crew}),"work_order",id));
        }
        return json({status:"success",workOrder:workOrderRow(after)});
      }
      if (path === "/maintenance/audit" && request.method === "GET") {
        const limit=Math.min(500,Math.max(1,number(url.searchParams.get('limit'),100))); const {results}=await env.DB.prepare('SELECT * FROM audit_log ORDER BY id DESC LIMIT ?').bind(limit).all(); return json({status:"success",audit:results||[]});
      }
      if (path === "/maintenance/sync-queue" && request.method === "POST") {
        const x=body; if(!cleanName(x.device_id)||!cleanName(x.operation_id)||!cleanName(x.entity_type))return json({status:"error",message:"بيانات المزامنة ناقصة"},400);
        await env.DB.prepare(`INSERT OR IGNORE INTO sync_queue(device_id,operation_id,entity_type,entity_id,payload) VALUES(?,?,?,?,?)`).bind(x.device_id,x.operation_id,x.entity_type,x.entity_id||'',JSON.stringify(x.payload||{})).run();
        return json({status:"success",message:"queued"},202);
      }

      if (path === "/maintenance" && request.method === "GET") {
        const stored = await getStore(env, "maintenance");
        const data = stored.data || { maintenanceTimestamp: Date.now() };
        delete data.registeredEmployees; // 1.0.104: لا تُرسل قائمة الموظفين القديمة (وأرقامها) لأي جهاز
        const cursor = deltaCursor(), since = deltaSince(url);
        if (since) {
          // 1.0.107: الإعدادات (صغيرة) كاملة + سجلات الصيانة التي تغيّرت فقط + مفاتيح المحذوف
          const { results } = await env.DB.prepare("SELECT entry_key,data,updated_at FROM maintenance_entries WHERE replace(updated_at,' ','T') > ? ORDER BY ts DESC LIMIT 5000").bind(since).all();
          const changed = (results || []).map(r => { try { const item = JSON.parse(r.data); item._entryKey = String(r.entry_key); item._recordUpdatedAt = String(r.updated_at || ""); return item; } catch { return null; } }).filter(Boolean);
          await ensureDeletionsTable(env);
          const deletedKeys = ((await env.DB.prepare("SELECT entity_key FROM sync_deletions WHERE entity='maintenance_entry' AND deleted_at > ?").bind(since).all()).results || []).map(r => r.entity_key);
          const installStore = await getStore(env, "pump_part_installations");
          data.pumpPartInstallations = mergePumpInstallationEvents(installStore.data?.events, data.pumpPartInstallations, pumpInstallationEventsFromMaintenanceRows(changed));
          data.maintenanceLog = changed;
          return json({ status: "success", delta: true, cursor, deletedKeys, data, updated_at: stored.updated_at || null }, 200, { "Cache-Control": "no-cache" });
        }
        let rows = await readMaintenanceEntries(env);
        if (!rows.length && Array.isArray(data.maintenanceLog) && data.maintenanceLog.length) {
          await syncMaintenanceEntries(env, data.maintenanceLog);
          rows = await readMaintenanceEntries(env);
          delete data.maintenanceLog;
          await setStore(env, "maintenance", data);
        }
        // Recover legacy config events and explicit replacements already stored on maintenance records.
        const installStore = await getStore(env, "pump_part_installations");
        const canonicalInstallations = mergePumpInstallationEvents(
          installStore.data?.events,
          data.pumpPartInstallations,
          pumpInstallationEventsFromMaintenanceRows(rows)
        );
        if (JSON.stringify(canonicalInstallations) !== JSON.stringify(installStore.data?.events || []))
          await setStore(env, "pump_part_installations", { events: canonicalInstallations });
        data.pumpPartInstallations = canonicalInstallations;
        data.maintenanceLog = rows;
        const maxTs = rows.reduce((m, r) => Math.max(m, Number(r?.timestamp || 0)), 0);
        const etag = `"mnt:${stored.updated_at || "empty"}:${rows.length}:${maxTs}:${maintenanceSignature(rows,canonicalInstallations)}"`;
        if (request.headers.get("If-None-Match") === etag) {
          return new Response(null, { status: 304, headers: { ...corsHeaders, ETag: etag, "Cache-Control": "no-cache" } });
        }
        return json({ status: "success", data, cursor, updated_at: stored.updated_at || null }, 200, {
          ETag: etag,
          "X-Updated-At": stored.updated_at || "",
          "Cache-Control": "no-cache"
        });
      }
      if (path === "/maintenance/entries" && request.method === "DELETE") {
        const actor=request.__who || {};
        const actorName=workOrderActorName(actor);
        const key=cleanName(body.entryKey);
        if(!actorName) return json({status:"error",message:"غير مصرح: هوية المستخدم غير متاحة"},401);
        if(!key) return json({status:"error",message:"مفتاح سجل الصيانة مطلوب"},400);
        const row=await env.DB.prepare("SELECT entry_key,data FROM maintenance_entries WHERE entry_key=?").bind(key).first();
        if(!row) return json({status:"error",message:"سجل الصيانة غير موجود"},404);
        let record={}; try { record=JSON.parse(row.data||"{}"); } catch {}
        if(!mayManageMaintenanceRecord(actor,record)) return json({status:"error",message:"غير مصرح: يمكنك إدارة سجلاتك فقط"},403);
        const deleted=await env.DB.prepare("DELETE FROM maintenance_entries WHERE entry_key=?").bind(key).run();
        if(!(deleted.meta?.changes>0)) return json({status:"error",message:"لم يُحذف سجل الصيانة؛ حدّث القائمة وحاول مجددًا"},409);
        await recordDeletion(env,"maintenance_entry",key); // 1.0.107: تصل للهواتف عبر المزامنة الجزئية
        await audit(env,"maintenance_entry",key,"delete",actorName,record,null);
        const stored=await getStore(env,"maintenance");
        const updated_at=await setStore(env,"maintenance",{...(stored.data||{}),maintenanceTimestamp:Date.now()});
        return json({status:"success",message:"تم حذف سجل الصيانة",entryKey:key,updated_at});
      }
      if (path === "/maintenance" && ["PUT", "POST"].includes(request.method)) {
        const data = body.data || body;
        const existingMaintenance = await getStore(env, "maintenance");
        const installStore = await getStore(env, "pump_part_installations");
        const current = await readMaintenanceEntries(env);
        const incoming = Array.isArray(data.maintenanceLog) ? data.maintenanceLog : null;
        let normalized=incoming;
        if(incoming){
          const actor=request.__who || {};
          const actorName=workOrderActorName(actor);
          if(!actorName) return json({status:"error",message:"غير مصرح: هوية المستخدم غير متاحة"},401);
          const currentByKey=new Map(current.map((item,i)=>[entryKey(item,i),item]));
          const incomingByKey=new Map();
          for(let i=0;i<incoming.length;i++){
            const candidate=incoming[i]&&typeof incoming[i]==="object"?{...incoming[i]}:{};
            const key=entryKey(candidate,i);
            if(incomingByKey.has(key)) return json({status:"error",message:"يوجد مفتاح مكرر لسجل صيانة"},400);
            const previous=currentByKey.get(key);
            if(previous){
              const owner=maintenanceRecordOwner(previous);
              const proposed=storedMaintenanceData(candidate);
              const before=storedMaintenanceData(previous);
              // Ownership is taken from the existing server row, never from a client-submitted edit.
              if(!mayManageMaintenanceRecord(actor,previous) && JSON.stringify(proposed)!==JSON.stringify(before))
                return json({status:"error",message:"غير مصرح: يمكنك تعديل سجلاتك فقط"},403);
              if(owner){
                proposed.createdBy=owner;
                candidate.createdBy=owner;
              } else {
                // Do not let a submitted unchanged legacy row acquire ownership from the editor.
                for(const field of ["createdBy","created_by","creator","employee","person"]){
                  if(Object.prototype.hasOwnProperty.call(previous,field)) candidate[field]=previous[field];
                  else delete candidate[field];
                }
              }
              candidate._entryKey=key;
            } else {
              candidate.createdBy=actorName;
              candidate._entryKey=key;
            }
            incomingByKey.set(key,candidate);
          }
          // Bulk PUT remains add/update-only; deleting records is exclusively the protected DELETE route.
          for(const key of currentByKey.keys()) if(!incomingByKey.has(key))
            return json({status:"error",message:"رُفض الحفظ: لا يمكن حذف سجل عبر الحفظ العام"},409);
          normalized=[...incomingByKey.values()];
        }
        if (normalized) await syncMaintenanceEntries(env, normalized);
        const canonicalInstallations = mergePumpInstallationEvents(
          installStore.data?.events,
          existingMaintenance.data?.pumpPartInstallations,
          data.pumpPartInstallations,
          pumpInstallationEventsFromMaintenanceRows(current),
          pumpInstallationEventsFromMaintenanceRows(normalized || [])
        );
        await setStore(env, "pump_part_installations", { events: canonicalInstallations });
        // Always return/store the canonical array, rather than allowing a stale client to replace it.
        data.pumpPartInstallations = canonicalInstallations;
        const slim = { ...data };
        delete slim.maintenanceLog;
        delete slim.registeredEmployees; // 1.0.104: نسخة قديمة في هاتف لا تستطيع إعادة القائمة القديمة
        // 1.0.176: نسخة تطبيق قديمة لا تعرف قوائم الفحص لا تمسحها عند حفظ الإعدادات — المفتاح الغائب يبقى كما في الخادم.
        for (const k of ["checklistCatalog", "checklistGroups", "checklistKinds", "checklistRoles", "checklistFaultReasons"])
          if (!Object.prototype.hasOwnProperty.call(slim, k) && existingMaintenance.data && Object.prototype.hasOwnProperty.call(existingMaintenance.data, k)) slim[k] = existingMaintenance.data[k];
        const updated_at = await setStore(env, "maintenance", slim);
        return json({ status: "success", message: "تم حفظ الصيانة", updated_at });
      }
      if (path === "/visits" && request.method === "POST") {
        const user = cleanName(body.userName || body.user_name || "unknown");
        const sid = cleanName(body.sessionId || body.session_id || crypto.randomUUID());
        const d = new Date();
        await env.DB.prepare(`INSERT OR IGNORE INTO app_visits(user_name,session_id,visited_at,visit_date,visit_hour) VALUES(?,?,?,?,?)`)
          .bind(user, sid, d.toISOString(), d.toISOString().slice(0, 10), d.getHours()).run();
        return json({ status: "success" });
      }
      return json({ status: "error", message: "المسار غير موجود" }, 404);
    } catch (err) {
      return json({ status: "error", message: String(err?.message || err) }, Number(err && err.status) >= 400 && Number(err.status) < 600 ? Number(err.status) : 500);
    }
  }
};
