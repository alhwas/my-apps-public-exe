// 1.0.111: نسخة Release تخرج بدون توقيع عمدًا؛ التوقيع يتم خارج Gradle بمفتاح خاص.
const test=require('node:test');const assert=require('node:assert');const fs=require('fs');const path=require('path');
const gradle=fs.readFileSync(path.resolve(__dirname,'..','app/build.gradle.kts'),'utf8');
test('version 1.0.111',()=>{assert.match(gradle,/versionCode = (?:11[1-9]|(?:12[0-9]|1[3-9][0-9]))/);assert.match(gradle,/versionName = "1\.0\.(?:11[1-9]|(?:12[0-9]|1[3-9][0-9]))"/)});
