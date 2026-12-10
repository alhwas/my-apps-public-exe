// 1.0.118: كان يخفي شريطي النظام. استُبدل في 1.0.120 بإبقاء الشريطين ظاهرين مع مساحة لكل منهما (انظر v120).
const test=require('node:test');const assert=require('node:assert');const fs=require('fs');const path=require('path');
test('version 118+',()=>{const g=fs.readFileSync(path.resolve(__dirname,'..','app/build.gradle.kts'),'utf8');assert.match(g,/versionCode = (?:11[89]|(?:12[0-9]|1[3-9][0-9]))/)});
