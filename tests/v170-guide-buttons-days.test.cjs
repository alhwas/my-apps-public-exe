// 1.0.170: أزرار الدليل في الرئيسية والأقسام تختفي بعد 10 أيام استخدام؛ أزرار الإعدادات تبقى؛ إظهار/إخفاء من الإعدادات.
const test=require('node:test');const assert=require('node:assert');const fs=require('fs');const path=require('path');
const root=path.join(__dirname,'..');const kt=(f)=>fs.readFileSync(path.join(root,'app/src/main/java/com/athir/androidplus',f),'utf8');
const hg=kt('HelpGuide.kt'),sk=kt('SettingsKit.kt'),su=kt('SettingsUi.kt'),ma=kt('MainActivity.kt');
test('usage days counted once per day of use, 10 days',()=>{assert.match(hg,/internal object GuideButtons \{\s*const val DAYS = 10/);assert.match(hg,/if \(last != day\) \{ if \(last != null\) left = \(left - 1\)\.coerceAtLeast\(0\)/);assert.match(ma,/override fun onResume\(\) \{ super\.onResume\(\); setupSystemBars\(\); GuideButtons\.recordUse\(applicationContext\)/)});
test('screen buttons hide, settings buttons always show',()=>{assert.match(hg,/if \(!alwaysShow && !GuideButtons\.visible\) return/);assert.match(sk,/GuideInfoButton\(guideTopicId, alwaysShow = true\)/);
  for(const f of ['HomeUi.kt','AgendaUi.kt','HelpGuide.kt']) assert.doesNotMatch(kt(f).replace(/fun GuideInfoButton[^\n]*/,''),/GuideInfoButton\([^)]*alwaysShow = true/,f)});
test('settings toggle hides now or shows again; guide page stays',()=>{assert.match(su,/GuideButtons\.hideNow\(guideCtx\)/);assert.match(su,/GuideButtons\.showAgain\(guideCtx\)/);assert.ok(su.includes('{ popup = "guide" }'));assert.ok(hg.includes('«أزرار الدليل في الشاشات»'))});
