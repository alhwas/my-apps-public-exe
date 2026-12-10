# v1.0.85 — Faster and lighter image uploads

- Compress selected/captured photos on-device to JPEG, max 1600 px, quality 80 (70 fallback), with EXIF orientation preserved.
- Uploads declare their exact byte length with fixed-length streaming.
- Maintenance multi-photo selection uploads two at a time and reports each failure reason while preserving selected order.
- Worker image route authenticates directly, preserves IP lockout behavior, and bypasses unrelated schema setup, secret scrubbing, and legacy maintenance migration on each upload.
- Inventory image URL input is compact; maintenance rating stars use tighter hit targets without large TextButton padding.
- Shared uploader applies to inventory, maintenance, and announcement images.
