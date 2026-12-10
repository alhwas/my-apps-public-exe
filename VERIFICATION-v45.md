# v1.0.45 — maintenance permissions verification

## Requested authorization behavior

- Admin: may edit or delete any maintenance record.
- Employee: may edit or delete only records owned by that exact authenticated username.
- The Android UI uses the same exact, case-sensitive owner comparison as the Worker; administrative access is separately enabled by the authenticated admin session.
- The Worker is not deployed by this deliverable.

## Changes in this package

- `app/src/main/java/com/athir/androidplus/MainActivity.kt`: maintenance cards and detail actions gate edit/delete on admin or record owner; deletion requires an explicit in-app confirmation and calls the dedicated `DELETE /maintenance/entries` route. New maintenance records carry the username in `createdBy` (the Worker overwrites it with the authenticated identity). Existing ownership metadata is preserved during edits.
- `deployment/worker-2-announcements.js`: the authenticated DELETE route reads the canonical record and enforces the same admin-or-owner rule before deleting and auditing it. General `PUT /maintenance` cannot delete by omission, rejects unauthorized changes, and preserves server-side ownership. New record attribution is taken from the authenticated Worker actor. Legacy owner fallback uses stored creator/employee/person metadata; if no owner metadata exists, an employee cannot claim it by submitting the row unchanged.
- All unrelated Worker endpoints remain in place.

## Automated checks performed

- `node --check deployment/worker-2-announcements.js`: passed.
- `node --check tests/v45-maintenance-permissions.test.js`: passed.
- `node tests/v45-maintenance-permissions.test.js`: passed. It executes ownership helpers extracted verbatim from the Worker and checks admin access, owner access, other-employee denial, exact-case identity, legacy attribution, missing-actor denial, immutable creator precedence, record key behavior, authentication-before-routes, the protected DELETE flow, bulk-PUT omission rejection, and the Android UI authorization wiring.
- `./gradlew --no-daemon assembleDebug`: passed; final task `:app:assembleDebug` succeeded (35 tasks, 4 executed, 31 up-to-date).
- APK checks: `aapt dump badging` confirms `com.athir.androidplus`, versionName `1.0.45`, versionCode `45`, minSdk 26, targetSdk 35; `apksigner verify` passed with APK Signature Scheme v2; `zipalign -c 4` passed; `unzip -t` reported no errors. APK size is 44,482,493 bytes.
- Project source ZIP: created with Android Studio source, Gradle wrapper, Worker source, test script, change notes, and this verification report; machine-specific `local.properties`, Gradle cache and generated build outputs are excluded. ZIP integrity is checked with `unzip -t`. APK supplied separately.

## Limitations

SHA-256: APK `b0736985be69a2eed7744a99b6fe5c1fa9a0b44269c135c645cbbad230912422`; Worker `e06c130e79b442eb706ff61ca0e1b30e70b23de2aca5efb8cca700aa0da0ea8d`.

These are source-level route/permission regression tests, not a live Cloudflare or D1 integration test. Worker deployment was intentionally not performed. No Android device/emulator test was performed; this APK is a debug build. Legacy records with no creator/employee/person identity can be managed only by admin. The app's earlier source includes an ImgBB key that remains extractable from an APK; treat the package as personal-use, not for public distribution.
