# v1.0.64 — vibration controls and activation confirmation

- Added Settings control to enable or disable vibration and adjust its 10–100% strength.
- The strength slider gives an immediate haptic sample at the selected level. Haptics check device support; amplitude is scaled on supported hardware, with duration scaling as the fallback.
- Added light haptics for confirmed saves, confirmed uploads, delete feedback, cancellation and undo. Haptics follow the vibration setting, independently of sound.
- Verified the app manifest already declares Android's normal `VIBRATE` permission; no runtime permission prompt is needed.
- Enabling sound now saves the preference before showing “تم التفعيل” and playing a distinct rising confirmation cue. Existing Grain vivo save and Rise upload sounds remain unchanged.
- Verification: all 18 Node regression tests passed; Gradle `testDebugUnitTest assembleDebug` completed successfully (the Android unit-test task had no test sources). The APK manifest reports versionCode 64, versionName 1.0.64, and `android.permission.VIBRATE`. No physical-device test was performed. Worker unchanged.
