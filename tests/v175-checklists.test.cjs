// 1.0.175: قائمة الفحص — أنواع ← مواقع ← أجزاء، يعمل/معطل، PDF، وإرفاقه بالتسليم.
const test=require('node:test'),assert=require('node:assert/strict'),fs=require('node:fs'),path=require('node:path');
const root=path.join(__dirname,'..'),d=path.join(root,'app/src/main/java/com/athir/androidplus');const kt=f=>fs.readFileSync(path.join(d,f),'utf8');
const w=fs.readFileSync(path.join(root,'deployment/inventory-worker-v1.0.115-crew-roles.js'),'utf8');
test('version 1.0.176+',()=>{const g=fs.readFileSync(path.join(root,'app/build.gradle.kts'),'utf8');assert.match(g,/versionCode = 17[6-9]/);assert.match(g,/versionName = "1\.0\.17[6-9]"/)});
test('groups (mast & crown / BOP & Koomey / mud pumps): each location with its own parts; a part in ONE group only',()=>{
  const c=kt('Checklist.kt'),t=kt('ChecklistTemplates.kt');
  for(const x of ['الكراون بلوك','إنارات الكراون','كاميرات الكراون','سكندريات الكراون','كفرات الكراون','الترافلنق بلوك','بنزات الترافلنق','الهوك','إليفيتر BX','البيلات والإليفيتر','هيكل الماست','الشيفات المعلقة','الوينشات (الإير وينش)','البي أو بي','الكومي','مضخة الطين $n']) assert.ok(c.includes(`"${x}"`),x);
  assert.match(c,/ChecklistType\("mast_crown", "الماست والكراون"/);assert.match(c,/ChecklistType\("bop_koomey", "البي أو بي والكومي"/);assert.match(c,/ChecklistType\("mud_pumps", "مضخات الطين"/);
  assert.match(c,/fun combined\(groups: List<ChecklistType>, title: String/);
  assert.match(c,/put\("picks", JSONArray\(t\.picks\.filter \{ it in valid && taken\.add\(it\) \}\)\)/,'a part saved in one group only');
  assert.match(c,/return checklistCarryImages\(DefaultChecklistLibrary, old\)/,'old trial lists replaced, photos carried');
  assert.ok(!/checklistMergeDefaults|checklistPurpose|ChecklistProblemDialog|ChecklistTypePicker/.test(c+kt('ChecklistUi.kt')+t+kt('ChecklistPdf.kt')),'old layers removed');
  assert.match(t,/text\("المجموعات", "Groups"\) to 0, text\("المواقع والأجزاء", "Locations & parts"\) to 1, text\("الخيارات", "Options"\) to 2/);
  assert.match(t,/if \(t\.id == type\.id\) t\.copy\(picks = if \(on\) \(t\.picks \+ keys\)\.distinct\(\) else t\.picks - keys\.toSet\(\)\) else if \(on\) t\.copy\(picks = t\.picks - keys\.toSet\(\)\) else t/);
  assert.match(t,/checklistOptionsPut\(c, CHECKLIST_KINDS, kinds\); checklistOptionsPut\(c, CHECKLIST_ROLES, roles\); checklistOptionsPut\(c, CHECKLIST_REASONS, reasons\)/);
  assert.match(kt('ControlCenterUi.kt'),/\{ go\(onChecklistTemplates\) \}/);
  assert.match(kt('MainActivity.kt'),/"checklist_templates" -> if\(session\?\.admin==true && maintenanceConfig\.length\(\)==0\) MaintenanceConfigNotLoaded/);
});
test('start: check type (job name) + one or more groups merged + crew with job titles',()=>{
  const c=kt('Checklist.kt'),u=kt('ChecklistUi.kt');
  for(const x of ['فحص دوري','ماست داون','فحص أسبوعي','فحص أصوات']) assert.ok(c.includes(`ChecklistOption("${x}"`),x);
  for(const x of ['مساعد حفار','حفار','الكهربائي','الميكانيكي','فلور مان','رستبوت','مدستر']) assert.ok(c.includes(`ChecklistOption("${x}"`),x);
  assert.match(u,/enabled = chosenKind != null && picked\.isNotEmpty\(\)/);
  assert.match(u,/running = library\.combined\(st\.groups, st\.kind\.name, st\.kind\.nameEn\) to st/);
  assert.match(u,/\.put\("groups", JSONArray\(start\.groups\.map \{ it\.label\(\) \}\)\)/);
  assert.match(u,/\.put\("crew", JSONArray\(\)/);
  assert.match(kt('MainActivity.kt'),/CurrentSession\.people = maintenanceEmployeeOptions/);
});
test('faulty → reason required (admin options or typed) + severity; shown in details, PDF, handover card; worker keeps them',()=>{
  const u=kt('ChecklistUi.kt'),pdf=kt('ChecklistPdf.kt');
  assert.match(u,/"fault" -> reason\[k\]\.orEmpty\(\)\.isNotBlank\(\)/);
  assert.match(u,/put\("reason", reason\[k\]\.orEmpty\(\)\.trim\(\)\); put\("severity", severity\[k\] \?: "fix"\)/);
  assert.match(u,/text\("اذكر سبب العطل \(\$missingReason\)"/);
  assert.match(pdf,/sortedBy \{ \(_, p\) -> when \(sev\(p\)\) \{ "stop" -> 0; "fix" -> 1; else -> 2 \} \}/);
  assert.match(pdf,/kpi\(t\("إيقاف العمل", "Stop work"\)/);
  assert.match(pdf,/crew\.forEach \{ sb\.append\("<div>\$\{reportEsc\(it\.roleLabel\(english\)\)\}/);
  assert.match(w,/out\.reason = cleanName\(p && p\.reason\)\.slice\(0, 80\); out\.severity = sev === "low" \|\| sev === "stop" \? sev : "fix";/);
  assert.match(w,/return \{ sections, groups, crew \};/);
  assert.match(w,/groups: cleanName\(c && c\.groups\)\.slice\(0, 200\), stop:/);
  assert.match(w,/build: "1\.0\.176-usage-watch"/);
});
test('tab 7 in maintenance; locations collapsed with search; OK/Faulty boxes; fault → details + photos; draft',()=>{
  const m=kt('MaintenanceUi.kt'),u=kt('ChecklistUi.kt');
  assert.match(m,/\(7 to text\("قائمة الفحص","Checklists"\)\)/);assert.match(m,/7 -> ChecklistsTab\(config,username,isAdmin,text\)/);
  assert.match(u,/val open = q\.isNotBlank\(\) \|\| expanded\[s\.id\] == true/);
  assert.match(u,/ChecklistStatusBox\(st == "ok", Success/);assert.match(u,/ChecklistStatusBox\(st == "fault", Danger/);
  assert.match(u,/OutlinedTextField\(notes\[k\]\.orEmpty\(\)/);
  assert.match(u,/draftPrefs\.edit\(\)\.putString\(draftKey/);
  assert.match(u,/enabled = total > 0 && done == total/);
  assert.match(u,/checklistSearchText\(c\)\.contains\(query\.trim\(\), ignoreCase = true\)/);
});
test('saved through the same offline queue; PDF; attach to handover as a summary card',()=>{
  const c=kt('Checklist.kt'),h=kt('HandoverUi.kt');
  assert.match(c,/internal const val CHECKLIST_OP = "handover_checklist"/);
  assert.match(kt('ChecklistPdf.kt'),/fun buildChecklistHtml\(c: JSONObject, english: Boolean\)/);
  assert.match(h,/\.put\("checklists",JSONArray\(\)\.apply\{ attached\.forEach\{ put\(it\) \} \}\)/);
  assert.match(h,/HandoverSectionCard\(text\("الفحص المرفق","Attached check"\)/);
});
test('worker: checklists table, schema 6.3, offline op, routes, handover refs kept on edit',()=>{
  assert.match(w,/const SCHEMA_VERSION = "schema-6\.3-checklists"/);
  assert.match(w,/CREATE TABLE IF NOT EXISTS checklists/);assert.match(w,/ALTER TABLE shift_handovers ADD COLUMN checklists_json/);
  assert.match(w,/type === "handover_checklist"/);assert.match(w,/async function handleChecklistRoute/);
  assert.match(w,/const checklistRefs = body\.checklists === undefined \? cleanChecklistRefs\(parseJsonArray\(row\.checklists_json\)\)/);
});
test('templates: save uploads pending photos itself with the real error; image link option',()=>{
  const t=kt('ChecklistTemplates.kt');
  assert.match(t,/val url = uploadMaintenanceImageToImgBB\(ctx, file, session\)/);
  assert.match(t,/تعذر حفظ صورة: /);assert.doesNotMatch(t,/انتظر اكتمال رفع الصور ثم احفظ/);
  assert.match(t,/Icon\(SvgIcons\.Link, text\("رابط صورة", "Image link"\)/);
  assert.match(t,/Regex\("\^https:\/\/\\\\S\{6,2000\}\$"\)/);
});
test('location (title) photo: admin controls, shown in check/search/details/PDF, kept by the worker',()=>{
  const c=kt('Checklist.kt'),t=kt('ChecklistTemplates.kt'),u=kt('ChecklistUi.kt');
  assert.match(c,/val parts: List<ChecklistPart> = emptyList\(\), val image: String = ""\)/);
  assert.match(t,/target = "\$\{s\.id\}\|"; openGallery\(\)/);assert.match(t,/linkTarget = "\$\{s\.id\}\|"/);
  assert.match(t,/s\.parts\.map \{ it\.image \} \+ s\.image/,'الحفظ يرفع صور المواقع أيضًا');
  assert.match(t,/if \(open\) \{\s*IconButton/,'أزرار الترتيب والحذف تظهر عند الفتح فقط');
  assert.match(u,/if \(s\.image\.isNotBlank\(\)\) Box\(Modifier\.padding\(start = 8\.dp\)\) \{ ChecklistPartImage\(s\.image, 46\.dp\)/);
  assert.match(u,/\.put\("image", s\.image\)\.put\("parts"/);
  assert.match(w,/image: cleanPhotoList\(\[sec && sec\.image\]\)\[0\] \|\| ""/);
});
test('requests stay low: one list request per minute at most, no timers or reply-keyed effects hitting the server',()=>{
  const c=kt('Checklist.kt'),u=kt('ChecklistUi.kt');
  assert.match(c,/if \(!force && server\.isNotEmpty\(\) && now - lastRefreshMs < 60_000L\) return/);
  // الحلقة الوحيدة تقرأ الطابور المحلي فقط، وتطلب الخادم مرة واحدة ثم تخرج
  assert.match(u,/delay\(5000\)\s*if \(ChecklistStore\.pending\(ctx, username\)\.size < pendingCount\) \{ ChecklistStore\.refresh\(ctx, session, force = true\); break \}/);
  assert.doesNotMatch(u+c,/LaunchedEffect\([^)]*(serverReachableTick|revision|ChecklistStore\.server)/);
  assert.doesNotMatch(w.slice(w.indexOf('async function handleChecklistRoute'),w.indexOf('async function handleOfflineHandover')),/sendFcm|fetch\(/,'مسارات الفحص لا ترسل إشعارات ولا طلبات خارجية');
});
test('build fix: ChecklistLibrary has no template() — group part count via partCount; option list is a top-level composable',()=>{
  const all=['Checklist.kt','ChecklistUi.kt','ChecklistTemplates.kt','ChecklistPdf.kt'].map(kt).join('\n');
  assert.ok(!/\b(lib|library)\.templates?\(/.test(all),'no removed ChecklistLibrary.template() calls');
  assert.match(kt('ChecklistTemplates.kt'),/val n = lib\.partCount\(type\)/);
  assert.match(kt('ChecklistTemplates.kt'),/^@Composable internal fun ChecklistOptionList\(/m);
  assert.ok(!/@Composable fun optionList/.test(kt('ChecklistTemplates.kt')));
});
test('1.0.176: compact start (side sheet for type, popups for groups/crew), N/A box, no derrickman in crew, unified decorated photo viewer, SVG icons',()=>{
  const u=kt('ChecklistUi.kt'),c=kt('Checklist.kt'),sh=kt('ProjectSheets.kt'),im=kt('Images.kt');
  assert.match(sh,/AnimatedVisibility\(shown, Modifier\.align\(Alignment\.CenterStart\), enter = slideInHorizontally \{ if \(rtl\) it else -it \}/);
  assert.match(sh,/DetailHeaderDecor\(Modifier\.matchParentSize\(\)\)/);assert.match(sh,/DiamondPatternBackground\(dark = isDarkUi\(\)/);
  const sd=u.slice(u.indexOf('fun ChecklistStartDialog('),u.indexOf('fun ChecklistStep('));
  assert.ok(!/ProjectSideSheet\(|DetailDialogFrame\(icon = SvgIcons\.Layers|DetailDialogFrame\(icon = SvgIcons\.Users/.test(sd),'no dialogs stacked on the start dialog');
  assert.match(sd,/ChecklistStep\(1, StepKindColor,/);assert.match(sd,/ChecklistStep\(2, StepGroupsColor,/);assert.match(sd,/ChecklistStep\(3, StepCrewColor,/);
  assert.match(sd,/prefs\.getString\("last_start:\$\{me\.lowercase\(\)\}"/);
  assert.match(sd,/text\("ابدأ الفحص · \$parts جزء"/);
  assert.match(u,/ExtendedFloatingActionButton\([\s\S]{0,400}?expanded = listState\.firstVisibleItemIndex == 0, modifier = Modifier\.align\(Alignment\.BottomEnd\)/);
  assert.ok(!/Button\(onClick = \{ uiTick\(\); picking = true \}, Modifier\.fillMaxWidth\(\)\.height\(46\.dp\)/.test(u),'no full-width new-check button');
  assert.ok(!/FilterChip\(!otherKind/.test(u),'no horizontal type chips');
  assert.ok(!c.includes('ChecklistOption("درك مان"'),'derrickman is the one checking');
  assert.match(u,/filterNot \{ checklistSameName\(it\.name, "درك مان"\) \}/);
  assert.match(u,/fun isDone\(k: String\) = when \(status\[k\]\) \{ "ok", "na" -> true;/);
  assert.match(u,/ChecklistStatusBox\(st == "na", ChecklistNaColor, SvgIcons\.Block, text\("لا ينطبق", "N\/A"\)/);
  assert.match(kt('ChecklistPdf.kt'),/kpi\(t\("لا ينطبق", "N\/A"\)/);
  assert.match(w,/status === "ok" \|\| status === "fault" \|\| status === "na"/);
  assert.match(im,/internal fun PhotoViewerDialog\(.*\) = ProjectPhotoViewer\(urls, startIndex, text, SectionRecord, onDismiss\)/);
  assert.match(kt('HandoverUi.kt'),/fun HandoverPhotoViewer\(.*accent:Color=SectionHandovers.*\) = ProjectPhotoViewer\(/);
  assert.ok(!/background\(Color\.Black\)/.test(im.slice(im.indexOf('fun PhotoViewerFrame'), im.indexOf('fun downloadImageUrl'))),'no black viewer background');
  assert.match(im,/userScrollEnabled = !zoomed/);assert.match(im,/downloadImageUrl\(ctx, current,/);
  for(const f of ['Checklist.kt','ChecklistUi.kt','ChecklistTemplates.kt','ChecklistPdf.kt','ProjectSheets.kt']) assert.ok(!/Icons\.Default\./.test(kt(f)),f+' uses SvgIcons only');
  assert.ok(!/تشيك/.test(['Checklist.kt','ChecklistUi.kt','ChecklistTemplates.kt','ChecklistPdf.kt','HandoverUi.kt','MaintenanceUi.kt','HelpGuide.kt','SettingsUi.kt'].map(kt).join('')),'«فحص» everywhere');
});
test('1.0.176: external image links are verified and copied to the image service on save (show on every device)',()=>{
  const t=kt('ChecklistTemplates.kt'),im=kt('Images.kt');
  assert.match(t,/\.filter \{ it\.startsWith\(HANDOVER_LOCAL_PREFIX\) \|\| checklistExternalLink\(it\) \}/);
  assert.match(t,/ImageCache\.originalFile\(ref\) \?: throw IllegalStateException/);
  assert.match(t,/val ok = ImageCache\.load\(link, 256\) != null/);
  assert.match(t,/host != "ibb\.co" && !host\.endsWith\("\.ibb\.co"\)/);
  assert.match(im,/suspend fun originalFile\(raw: String\): File\?/);
});
test('1.0.176: config saves merge with the server copy — never send maintenanceLog (409), never wipe checklists',()=>{
  const c=kt('Checklist.kt'),m=kt('MainActivity.kt');
  assert.match(c,/\.apply \{ remove\("maintenanceLog"\) \}/);
  assert.match(c,/if \(checklistsOnly\) checklistCopyKeys\(local, fresh\) else checklistCopyKeys\(fresh, JSONObject\(local\.toString\(\)\)\.apply \{ remove\("maintenanceLog"\) \}\)/);
  assert.match(m,/maintenanceConfig=saveMaintenanceConfigMerged\(session!!,updated,checklistsOnly=true\)/);
  assert.match(m,/maintenanceConfig=saveMaintenanceConfigMerged\(session!!,updated,checklistsOnly=false\)/);
  assert.ok(!/Api\.request\("\/maintenance","PUT",JSONObject\(\)\.put\("data",updated\)/.test(m));
  assert.match(w,/if \(!Object\.prototype\.hasOwnProperty\.call\(slim, k\) && existingMaintenance\.data && Object\.prototype\.hasOwnProperty\.call\(existingMaintenance\.data, k\)\) slim\[k\] = existingMaintenance\.data\[k\];/);
});
test('1.0.176: saving checklists/settings stays on Settings (background refresh, no jump to Maintenance)',()=>{
  const m=kt('MainActivity.kt');
  assert.match(m,/"Checklists saved"\);loadPage\("maintenance",force=true,navigate=false\)/);
  assert.match(m,/"Settings saved"\);loadPage\("maintenance",force=true,navigate=false\)/);
});
test('control center: one admin row in Settings, tools moved (no duplicates), one request on open, worker /admin/overview admin-only',()=>{
  const cc=kt('ControlCenterUi.kt'),st=kt('SettingsUi.kt'),m=kt('MainActivity.kt');
  assert.ok(!/AdminDashboardScreen/.test(st+m),'old dashboard removed');
  for(const x of ['إعدادات الصيانة','الإعلانات والمستجدات','النسخة الاحتياطية','قوائم الفحص','سلة محذوفات التسليمات','سجل الأعطال']) assert.ok(!st.includes(`SettingsItem(`)||!new RegExp(`SettingsItem\\([^\\n]*text\\("${x}"`).test(st),x+' no longer duplicated in Settings');
  assert.match(m,/"admin_dashboard" -> ControlCenterScreen\(/);
  assert.match(cc,/LaunchedEffect\(Unit\) \{ refresh\(\) \}/);
  assert.match(cc,/Api\.request\(if \(usageNow\) "\/admin\/overview\?usage=refresh" else "\/admin\/overview", session = session\)/);
  assert.match(cc,/rows\.isEmpty\(\) -> ControlRow\(SvgIcons\.CheckCircle, Success, text\("كل شيء تمام"/);
  assert.match(cc,/if \(sheet == "tools"\) ProjectSideSheet\(/);
  assert.ok(!/Icons\.Default\./.test(cc),'SVG icons only');
  assert.match(w,/if \(path === "\/admin\/overview" && request\.method === "GET"\) return await adminOverview\(request, env\);/);
  assert.match(w,/if \(!hasAdminRole\(request\)\) return json\(\{ status: "error", message: "غير مصرح: للأدمن فقط" \}, 403\);/);
});
test('update dialog shows optional "notes" from version.json (old apps ignore it)',()=>{
  const up=kt('AppUpdates.kt'),dl=kt('UpdateDownload.kt');
  assert.match(up,/InventoryUpdateNotes\.ar = parseUpdateNotes\(json, "notes"\); InventoryUpdateNotes\.en = parseUpdateNotes\(json, "notes_en"\)/);
  assert.match(up,/\.take\(140\) \}\.take\(6\)/);
  assert.match(dl,/InventoryUpdateNotes\.lines\(english\)\.forEach \{ UpdateLine\(SvgIcons\.Check, it\) \}/);
});
test('usage watch: hourly read-only Cloudflare analytics, 50%/80% admin alerts once a day, shown in the control center',()=>{
  const cc=kt('ControlCenterUi.kt');
  assert.match(w,/if \(!env\.CF_API_TOKEN \|\| !env\.CF_ACCOUNT_ID\) return \{ enabled: false \};/);
  assert.match(w,/now - Date\.parse\(prev\.at \|\| 0\) < 55 \* 60000/);
  assert.match(w,/const USAGE_LIMITS = \{ requests: 100000, rowsRead: 5000000, rowsWritten: 100000 \};/);
  assert.match(w,/for \(const level of \[80, 50\]\)/);
  assert.match(w,/try \{ await checkUsage\(env\); \} catch/);
  assert.match(cc,/if \(usageMax >= 50\) rows \+= \{ ControlRow\(SvgIcons\.Alert, controlUsageColor\(usageMax\)/);
  assert.match(cc,/"\/admin\/overview\?usage=refresh"/);
  assert.match(kt('Notifications.kt'),/if\(data\["type"\]=="usage\.alert"\)/);
});
