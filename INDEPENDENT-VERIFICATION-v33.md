# Independent verification — v33

- Built `assembleDebug` successfully with Java 17, Gradle 8.9, Android SDK/build tools 35.0.0; Kotlin compilation completed. The build emitted deprecation/opt-in warnings, not errors.
- Verified the produced APK is `com.athir.androidplus`, version `1.0.33` / versionCode 33, minSdk 26, targetSdk 35.
- `apksigner verify --verbose` passed with APK Signature Scheme v2. `unzip -t` reported no compressed-data errors.
- Manifest includes INTERNET, ACCESS_NETWORK_STATE, CAMERA and POST_NOTIFICATIONS; no broad storage permission is declared by the app.
- Code review found the v33 implementations for CameraX + bundled ML Kit barcode scanning (with runtime camera permission and manual-entry fallback); inventory report image preloading and progress notifications; MediaStore/DownloadManager downloads; immediate inventory-to-maintenance navigation using non-suspending scroll requests; parallel maintenance requests/background JSON and cache work; and grouped maintenance settings.
- No Android device or emulator was attached, so camera scanning, notification display, download visibility, visual layout, rotation, and runtime performance were not exercised on-device. No live Worker/API behavior was tested.
- Security: an image-upload service key remains embedded in the app source and therefore extractable from an APK. Do not publish or distribute this package publicly until the key is rotated and moved behind a secure server-side flow. No key or credential value is reproduced here.
- Worker/API source was not changed.
