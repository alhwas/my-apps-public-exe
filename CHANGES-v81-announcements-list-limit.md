# v1.0.81 — keep earlier announcements visible

The Worker accepts separate announcement creates, but an Android list read without a `limit` receives only one row: its default path converts a missing query parameter to zero, then clamps that to one. Android now requests `?limit=100` on every announcement-list refresh, using the Worker’s existing maximum. The Worker/API deployment is unchanged. The 1–5 setting still controls how many existing cards appear on Home; it does not create that many cards. Each new announcement remains a separate save.
