# AndroidPlus v1.0.83 — refresh prompt for safe edits

- Added a compact Arabic/English dialog to maintenance and inventory edit saves when the app needs a fresh server version before it can safely submit the edit.
- The dialog offers a direct list refresh, preserves the current edit, and reports whether the refresh succeeded. If the record changed or cannot be matched safely, it tells the user to reopen and review it instead of submitting a stale edit.
- A failed refresh reports the reason and offers retry. Existing list-refresh and offline data paths are retained.
- The Worker/API was not changed.

Version:         versionCode = 83         versionName = "1.0.83" 
