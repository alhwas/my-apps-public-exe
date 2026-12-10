# v1.0.87 — GitHub update flow

- Added a polished bilingual Inventory update card under app settings.
- Checks `https://raw.githubusercontent.com/alhwas/app-updates/main/inventory/version.json`, compares numeric version segments, and validates that the APK link is an HTTPS GitHub Releases APK.
- Downloads with Android DownloadManager and opens Android’s package installer for the user’s confirmation; it never installs silently. Android’s per-app unknown-source permission remains under the user’s control.
- Kept the application ID, Firebase project configuration, Firebase Messaging setup, and other app features unchanged.
- Bumped versionCode to 87 and versionName to 1.0.87 so this updater build can supersede v1.0.86.
