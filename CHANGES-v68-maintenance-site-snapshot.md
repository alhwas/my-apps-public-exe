# v1.0.68 — refresh maintenance location when editing

- Confirmed source behavior: new records take `siteLocationAtSave` from the current maintenance settings. Before this fix, editing a record copied its old saved value back into the edited record, so a changed site name could continue to appear as the old location.
- When a user edits an individual maintenance record, its saved location snapshot updates from the current `siteLocation` setting. If that setting is blank, the record’s existing location is preserved. Existing records are not rewritten in bulk; unedited records keep their historical location. No Worker or API migration change.
- Preserved the v1.0.67 lifecycle labels, persistent important unresolved cards in «المستجدات», multi-photo support and its old `imageUrl` compatibility.
- This release’s notes record the completed build and test outcomes.

Verification: all 21 Node tests passed; Android debug APK build succeeded; APK metadata confirmed versionCode 68 / versionName 1.0.68. No physical-phone or live Worker test was performed.
