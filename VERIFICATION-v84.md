# Verification — AndroidPlus v1.0.84

- Version: `com.athir.androidplus`, versionCode 84, versionName `1.0.84`.
- Automated checks: 38 JavaScript/CJS test files passed (38/38), including the authenticated image-upload proxy tests.
- Android build: `assembleDebug` completed successfully.
- APK signature: verified with APK Signature Scheme v2; debug certificate.
- APK SHA-256: `629de7a76562fdb8d69e26179c1cbf03d9b0a94461a3ed2c855a3a47fbe44a0a`.
- The Android app no longer contains the ImgBB API key or uploads directly to ImgBB. It posts the image to `/images/upload`; the Worker reads `IMGBB_API_KEY` from its Cloudflare Secret.
- Local tests/build only: this release has not been tested on a physical phone or against the live Cloudflare Worker/ImgBB service.
- To use this path, deploy the matching Worker and install v1.0.84. Older APKs still use the previous direct-upload path; revoke any previously exposed ImgBB key after those clients have migrated.
