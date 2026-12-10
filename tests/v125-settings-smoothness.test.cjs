// 1.0.125: سلاسة الضبط — فحص الخطوط مرة واحدة، والحجم يُطبَّق عند رفع الإصبع، وشريط الإشعارات بلون قسم الصيانة.
const test=require('node:test');const assert=require('node:assert');const fs=require('fs');const path=require('path');
const root=path.resolve(__dirname,'..');const src=p=>fs.readFileSync(path.join(root,'app/src/main/java/com/athir/androidplus',p),'utf8');
test('version 1.0.125',()=>{assert.match(fs.readFileSync(path.join(root,'app/build.gradle.kts'),'utf8'),/versionCode = (?:12[56789]|1[3-9][0-9])/)});
test('font scan and families are cached',()=>{const t=src('Theme.kt');assert.match(t,/cachedFontOptions \?: scanFontOptions\(ctx\)\.also \{ cachedFontOptions = it \}/);assert.match(t,/fontFamilyCache\[key\]\?\.let \{ return it \}/)});
test('text size applied on release, preview follows the drag',()=>{const s=src('SettingsUi.kt');assert.match(s,/onValueChange = \{ draftScale = Math\.round\(it \* 20\) \/ 20f \}, onValueChangeFinished = \{ if \(draftScale != textScale\) onTextScale\(draftScale\) \}/)});
test('status bar follows maintenance section colour',()=>{assert.match(src('MainActivity.kt'),/if\(page=="maintenance"\) maintenanceSectionColor\(maintenanceTab\) else sectionAccent\(page\)/)});
test('system status bar stays transparent so the section-coloured strip shows',()=>{const m=src('MainActivity.kt');assert.doesNotMatch(m,/window\.statusBarColor = accent\.toArgb\(\)/);assert.equal((m.match(/window\.statusBarColor = android\.graphics\.Color\.TRANSPARENT/g)||[]).length,2)});
