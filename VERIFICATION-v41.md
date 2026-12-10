# Verification v1.0.41

- Base: user-provided AndroidPlus v1.0.40 Android Studio project ZIP; project version is 1.0.41 / versionCode 41.
- Kotlin/Android build: `assembleDebug` completed successfully after fixing the `startNew` callback; standard deprecation/annotation warnings remain.
- APK package/version/signature/container: see final verification from build tools.
- Worker: separate user-supplied Worker was extended only for shared announcement records/settings/order. Existing admin-only writes and public enabled-only reads remain. First request after deploying the supplied Worker runs its schema setup/migration for the announcements/settings table and sort-order column. No deployment was performed.
- Runtime: no Android device/emulator test and no live Worker/D1 test. No Firebase/Push/OS notification delivery is included; users see enabled cards on Home when they enter the app.
