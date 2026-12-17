// 1.0.168: دليل استخدام واضح بخطوات مرقّمة، في مكانه الصحيح لكل قسم، وبلا ذكر للإدارة في مواضيع المستخدمين.
const test=require('node:test');const assert=require('node:assert');const fs=require('fs');const path=require('path');
const root=path.join(__dirname,'..');const kt=(f)=>fs.readFileSync(path.join(root,'app/src/main/java/com/athir/androidplus',f),'utf8');
const hg=kt('HelpGuide.kt'),sk=kt('SettingsKit.kt'),su=kt('SettingsUi.kt'),ho=kt('HomeUi.kt'),iv=kt('InventoryUi.kt'),mu=kt('MaintenanceUi.kt'),ag=kt('AgendaUi.kt'),th=kt('Theme.kt');
test('every section has a topic with what / numbered steps / tip in AR and EN',()=>{
  for(const id of ["home","inventory","record","handovers","orders","assets","reports","insights","partlife","agenda","appearance","alerts","motion","admin","data"]) assert.ok(hg.includes(`HelpGuideTopic("${id}"`),'missing topic '+id);
  for(const k of ['"ماذا يفعل؟"','"كيف تستخدمه؟"','"نصيحة"','"What is it?"','"How to use it"','"Tip"']) assert.ok(hg.includes(k),k);
  const steps=hg.match(/" to "/g)||[];assert.ok(steps.length>=55,'steps '+steps.length)});
test('no admin wording in the guide; admin topic shown only to admins',()=>{
  assert.doesNotMatch(hg,/مشرف|للمسؤول|لوحة المسؤول|admins? only|admin dashboard/i);
  assert.match(hg,/Color\(0xFF7652B5\), SvgIcons\.Sliders, adminOnly = true\)/);
  assert.match(hg,/HelpGuideTopics\.filter \{ isAdmin \|\| !it\.adminOnly \}/);assert.ok(su.includes('HelpGuideScreen(isAdmin = isAdmin, onDismiss = close)'));
  assert.doesNotMatch(fs.readFileSync(path.join(root,'USER-GUIDE-AR.md'),'utf8'),/مشرف|الإدارة/)});
test('guide button placed in the right spot for each screen',()=>{
  assert.ok(ho.includes('GuideInfoButton("home"'));
  assert.match(iv,/CacheStampWithGuide\(localSaveMillis,"inventory",text\)/);assert.doesNotMatch(iv,/GuideInfoButton\("inventory"\)/);
  assert.match(mu,/CacheStampWithGuide\(localSaveMillis,maintenanceGuideTopic\(tab\),text\)/);
  assert.match(hg,/fun maintenanceGuideTopic\(tab: Int\): String = when \(tab\) \{ 1 -> "orders"; 2 -> "assets"; 3 -> "reports"; 4 -> "insights"; 5 -> "partlife"; 6 -> "handovers";(?: 7 -> "checklists";)? else -> "record" \}/);
  assert.ok((ag+kt('ScheduleUi.kt')).includes('GuideInfoButton("agenda"'));
  for(const [t,id] of [['Appearance & language','appearance'],['Notifications & sound','alerts'],['Motion & navigation','motion'],['Administration','admin'],['Data & app','data']]) assert.ok(su.includes(`"${t}"), `)&&new RegExp(`"${t.replace(/[&]/g,'\\&')}"\\), \\w+, "${id}"\\)`).test(su),t);
  assert.match(sk,/guideTopicId/)});
test('nicer guide icon: gradient circle with the Guide SVG',()=>{assert.match(th,/val Guide by lazy \{ icon\("guide",/);assert.match(hg,/Icon\(SvgIcons\.Guide,/);assert.match(hg,/Brush\.linearGradient\(listOf\(lerp\(topic\.accent, Color\.White, \.18f\), topic\.accent\)\)/);assert.match(hg,/DetailDialogFrame\(/);assert.doesNotMatch(hg,/AlertDialog\(/)});
