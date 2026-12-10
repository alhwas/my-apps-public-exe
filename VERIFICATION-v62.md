# v1.0.62 verification

- Regression test confirms the maintenance-list query selects `updated_at` and that its value is returned as `_recordUpdatedAt`, the revision required by Android's safe edit path.
- The application still rejects genuinely stale edits at Worker revision checks; this fix supplies the missing revision rather than removing conflict protection.
- Android version: 1.0.62 (versionCode 62).
- Worker source change is local in this project only; it has not been deployed to Cloudflare. No handset/live-service test was performed.
