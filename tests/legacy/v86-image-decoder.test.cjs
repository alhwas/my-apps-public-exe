const assert = require('node:assert/strict');
const fs = require('node:fs');
const app = require('./_app_source.cjs')();
const gradle = fs.readFileSync('app/build.gradle.kts', 'utf8');
assert.match(gradle, /versionCode = 86/);
assert.match(gradle, /versionName = "1\.0\.86"/);
assert.match(app, /ImageDecoder\.createSource\(context\.contentResolver, uri\)/);
assert.match(app, /ImageDecoder\.decodeBitmap\(source\)/);
assert.match(app, /decoder\.setTargetSize/);
assert.match(app, /BitmapFactory\.decodeStream/); // legacy Android fallback
assert.match(app, /ImageDecoder applies the image's encoded orientation itself/);
console.log('PASS v1.0.86 image decoder handles modern gallery formats with bounded decode size and legacy fallback');
