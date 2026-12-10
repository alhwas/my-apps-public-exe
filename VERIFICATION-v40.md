# v1.0.40 verification

- Built `assembleDebug` successfully from the retained v1.0.39 working project after wiring its existing Home display and admin-only Settings editor to `/announcements`.
- The signed-in client uses its existing `Api.request` authentication headers. Home reads the shared feed; only the admin UI can create/update announcements, while regular users have display-only UI. Admin updates include the record id both in the request and payload to match the supplied Worker handler.
- The app reads the feed again after create/update and reports success only when the announcement fields and uploaded `imageUrl` match the saved response. This verifies persistence on a future live run; no live service write was performed here.
- APK metadata: `com.athir.androidplus`, `versionName 1.0.40`, `versionCode 40`, minSdk 26, targetSdk 35. APK signature verified with Android APK Signature Scheme v2 (debug key); APK and source ZIP passed compressed-archive integrity checks.
- No phone/emulator or live Worker test was performed. The separate Worker source is not deployed by this work; shared announcements require that endpoint/schema to be deployed first.
- No FCM/web-push route exists in the supplied Worker contract, so the app does not promise closed-app push or global sound alerts. Announcements are shown in-app when the Home feed fetches them.
- Gradle reported existing deprecation/opt-in warnings but completed successfully.
