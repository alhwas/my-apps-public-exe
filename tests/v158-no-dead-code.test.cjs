// 1.0.158: حارس ضد الكود الميت — كل تعريف علوي يجب أن يُستخدم (عدا ما يُشار إليه من AndroidManifest).
const test=require('node:test');const assert=require('node:assert');const fs=require('fs');const path=require('path');
const d=path.join(__dirname,'..','app/src/main/java/com/athir/androidplus');
const src=fs.readdirSync(d).filter(f=>f.endsWith('.kt')).map(f=>fs.readFileSync(path.join(d,f),'utf8')).join('\n');
const manifest=fs.readFileSync(path.join(__dirname,'..','app/src/main/AndroidManifest.xml'),'utf8');
test('no unused top-level declarations',()=>{
  const names=new Set();
  for(const re of [/^(?:@Composable\s+)?(?:internal |private )?(?:inline )?fun (?:[A-Za-z<>?,. ]+\.)?([A-Za-z_]\w*)\s*\(/gm,/^(?:internal |private )?(?:val|var) ([A-Za-z_]\w*)\b/gm,/^(?:internal |private )?(?:data |enum |sealed )?(?:class|object) ([A-Za-z_]\w*)/gm])
    for(const m of src.matchAll(re)) names.add(m[1]);
  const dead=[...names].filter(n=>(src.match(new RegExp('\\b'+n+'\\b','g'))||[]).length<=1 && !manifest.includes('.'+n+'"'));
  assert.deepEqual(dead,[]);});
test('alert tick updated on the main thread',()=>{assert.match(fs.readFileSync(path.join(d,'AgendaUi.kt'),'utf8'),/Handler\(android\.os\.Looper\.getMainLooper\(\)\)\.post \{ localAlertsTick\.intValue\+\+ \}/)});
test('version 1.0.158',()=>{assert.match(fs.readFileSync(path.join(__dirname,'..','app/build.gradle.kts'),'utf8'),/versionName = "1\.0\.1(?:5[8-9]|[6-9][0-9])"/)});
