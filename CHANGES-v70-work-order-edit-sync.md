# v1.0.70 — keep generated work orders aligned with maintenance edits

- Editing a maintenance record that has a stable `workOrderNo` now finds the exact existing work order and PATCHes its asset, site, problem type, priority, assignee, description, and lifecycle status.
- Updates target the existing order ID returned for that exact stable number; edit sync never POSTs a replacement. A missing/unconfirmed match or update leaves the edit pending for retry instead of silently treating the two records as synchronized.
- Closing a work order continues to patch that same order by ID after its linked maintenance log is confirmed. Its generated maintenance entry carries `workOrderId` and `workOrderNo`, so the creation hook skips creating a duplicate order.
- The Worker API contract already supports PATCH-by-ID for the synchronized fields; the Worker was not changed or deployed.
- Status values map through the shared lifecycle mapping (`open`, `in_progress`, `pending`, `closed`). Existing completed timestamps are preserved when still closed, set when newly closed, and cleared when reopened.
