# Verification — Inventory v1.0.87 updater

- Android debug APK build completed successfully. The focused release/updater tests passed (3/3).
- The wider legacy Node suite still has failures: some assertions expect versions only through v1.0.86, and one expects the Worker to be bundled with the app source.
- APK metadata: application ID `com.athir.androidplus`, versionName `1.0.87`, versionCode `87`. The APK uses a debug/test signing key; compatibility with the production signing key is not established. Do not assume it can install as an in-place update over the live app.
- The installer flow and UI were not tested on a physical phone.
- Firebase configuration was retained from the supplied source (`inventory-1285a`).
- No GitHub/Cloudflare files were changed or published, and the existing release APK was not downloaded or inspected. The GitHub manifest currently advertises v1.0.86, so publishing v1.0.87 requires the owner to update the manifest and release asset.
