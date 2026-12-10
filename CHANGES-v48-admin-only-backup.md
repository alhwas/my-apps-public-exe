# v1.0.48 — admin-only inventory backup and module re-entry

- The inventory backup entry is shown in Settings only to an authenticated session identified as an administrator. The dialog, Home/Settings entry callbacks, and cloud/local save handlers also guard against non-admin access.
- Existing cloud `/backup` save behavior and local inventory JSON format/location are retained.
- When top-level navigation enters Inventory or Maintenance from Home or the other module, that module's main list scrolls to the top. Smart in-module Back continues to restore the earlier screen and saved scroll position.
- Worker source is unchanged; no deployment was attempted.
