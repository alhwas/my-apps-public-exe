# v1.0.38 — geometric section backgrounds and status summary

- Applied the supplied understated double-diamond motif behind the app's native screens, using a subtle per-section tint and an intentionally darker, lower-contrast pattern in dark mode.
- Kept section identity distinct: blue inventory, teal maintenance, violet settings/admin, amber inventory insights, and blue status dashboard; status-bar color follows the active section.
- Replaced the duplicate maintenance-history carousel on Home with a live-count summary of open work orders and low-stock items. Each count opens its own section; no maintenance log entries are repeated on Home.
- Kept the existing backup control and actions in Settings. No Worker/API changes.
- If an existing maintenance record, work order, or inventory item has an image URL, the Home status card displays that actual image with its related record/item name; with no linked photo it remains a compact text-and-count summary. No placeholder artwork is presented as real content.
