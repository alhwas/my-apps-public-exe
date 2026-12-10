# v1.0.50 — Settings scroll reset on re-entry

- Settings now uses an explicit scroll state and resets to the top when opened as a destination after leaving it for another section.
- Internal Back navigation continues to use the existing saved screen state; Inventory and Maintenance entry/reset behavior is unchanged.
- Preserved the admin-only backup UI and Worker guards from v1.0.49. No Worker source, endpoint, or deployment was changed.
