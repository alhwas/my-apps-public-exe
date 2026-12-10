# v1.0.80 verification

- Added an explicit replacement selector to the pump-parts section in both new and edited maintenance records.
- Editing a record now restores its already-recorded replacement markers and preserves its historical replacement events.
- Newly marked replacements are saved with the record's selected timestamp and are scoped to the currently selected pump; changing the pump does not carry replacement events across equipment.
- Ordinary part selection remains maintenance-only and does not reset the lifespan counter.
- Worker remains the supplied v1.0.79 merged Worker; its existing D1 canonical installation-event persistence and offline maintenance event capture are retained.
- All 34 Node regression test files passed, including v1.0.79 Worker runtime tests and the new v1.0.80 edit-mode replacement test.
- `assembleDebug` could not be run in this environment: Gradle 8.9 was not cached and the wrapper download was blocked by unavailable network DNS (`UnknownHostException: services.gradle.org`). No APK was generated here. Open the project in Android Studio with Gradle 8.9 available and build the debug APK there.
- No live Cloudflare D1 or physical Android device test was performed.
