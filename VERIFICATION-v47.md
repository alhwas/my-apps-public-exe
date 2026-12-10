# Verification v1.0.47

- `./gradlew assembleDebug` completed successfully (Android SDK 35, debug variant).
- Native Kotlin compile, APK packaging and debug signing validation passed.
- Calendar marks are calculated from dates in the loaded saved maintenance records; successful record save triggers a forced maintenance reload, so the marked-date set refreshes. No manual pin/confirmation step added.
- Worker source was not modified and no Cloudflare deployment was attempted.
- No on-device or live-service test was performed.
