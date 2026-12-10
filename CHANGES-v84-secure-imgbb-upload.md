# v1.0.84 — Secure image upload proxy

- Android sends selected maintenance, announcement, and inventory photos to the authenticated Cloudflare Worker instead of calling ImgBB directly.
- The Worker reads `IMGBB_API_KEY` from its Cloudflare Secret, validates the uploaded image and 5 MiB limit, forwards it to ImgBB, and returns the resulting HTTPS image URL.
- The ImgBB API key is removed from the Android source and APK. The Worker must be deployed with the `IMGBB_API_KEY` Secret, and clients must install this APK for the new path to work.
- Worker authentication uses the existing app-session headers; Worker/D1 data schemas are unchanged.
