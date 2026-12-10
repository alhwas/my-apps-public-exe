const fs = require('node:fs');
const assert = require('node:assert/strict');
const app = require('./_app_source.cjs')();
const gradle = fs.readFileSync('app/build.gradle.kts', 'utf8');
assert.match(gradle, /versionCode = (?:69|70|71|72|73|74|75|76|77|78|79|80|81|82|83|84|85|86)/);
assert.ok(gradle.includes('versionName = "1.0.69"') || gradle.includes('versionName = "1.0.70"') || gradle.includes('versionName = "1.0.72"') || gradle.includes('versionName = "1.0.73"') || gradle.includes('versionName = "1.0.74"') || gradle.includes('versionName = "1.0.75"') || gradle.includes('versionName = "1.0.76"') || gradle.includes('versionName = "1.0.77"') || gradle.includes('versionName = "1.0.78"') || gradle.includes('versionName = "1.0.79"') || gradle.includes('versionName = "1.0.80"') || gradle.includes('versionName = "1.0.81"') || gradle.includes('versionName = "1.0.82"') || gradle.includes('versionName = "1.0.83"') || gradle.includes('versionName = "1.0.84"') || gradle.includes('versionName = "1.0.85"') || gradle.includes('versionName = "1.0.86"'));
for (const fragment of [
  'CompactToast(event=toastEvents.firstOrNull(), accent=sectionAccent(page)',
  'initialOffsetX = { -it }',
  'targetOffsetX = { -it }',
  'WindowInsets.statusBars.asPaddingValues().calculateTopPadding()',
  'widthIn(max = 340.dp)',
  '"upload" -> R.raw.rise',
  'if (stillQueued) announce("save"',
  'else if (directDone) announce("upload"',
  'if (uploadNoticeCount > 0)',
  'showToast(message, ToastKind.UPLOAD)',
]) assert.ok(app.includes(fragment), `missing contract: ${fragment}`);
console.log('PASS v1.0.62 compact themed top-left toast, leftward slide/fade, truthful upload confirmation, and preserved sound cues');
