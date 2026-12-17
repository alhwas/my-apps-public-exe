// نسخة الكمبيوتر: محمولة حقيقية + أسماء ملفات بالإصدار + نشر في Releases.
const test=require('node:test');const assert=require('node:assert');const fs=require('fs');const path=require('path');
const root=path.join(__dirname,'..');const r=f=>fs.readFileSync(path.join(root,f),'utf8');
test('portable keeps data next to the exe',()=>{const s=r('desktop/src/main/kotlin/com/athir/desktop/DesktopRuntime.kt');
  assert.match(s,/File\(it, "portable"\)\.isFile/);assert.match(s,/File\(it, "data"\)/);assert.match(s,/windowsPortableLink/)});
test('portable updates from zip, installer from msi',()=>{const s=r('desktop/src/main/kotlin/com/athir/androidplus/DesktopUpdates.kt');
  assert.match(s,/Expand-Archive/);assert.match(s,/msiexec/);assert.match(s,/0x50, 0x4B, 0x03, 0x04/)});
test('workflow: versioned names, portable marker, release',()=>{const w=r('.github/workflows/build-windows.yml');
  assert.match(w,/AthirSystem-setup-\$v\.msi/);assert.match(w,/AthirSystem-portable-\$v\.zip/);assert.match(w,/AthirSystem\/portable/);
  assert.match(w,/gh release create "\$tag"/);assert.match(w,/contents: write/);assert.match(w,/push:/)});
test('gradle replacements use runtime update kind',()=>{const g=r('desktop/build.gradle.kts');
  assert.match(g,/DesktopRuntime\.updateLinkKey/);assert.match(g,/DesktopRuntime\.updateExt/);assert.match(g,/DesktopRuntime\.updateFileName/)});
