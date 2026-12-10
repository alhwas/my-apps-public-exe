# AndroidPlus v1.0.54 — atomic offline maintenance edits

- Editing a maintenance record now enters the per-account durable outbox. The UI applies a local optimistic view, then the Worker synchronizes the record and its associated parts/stock changes as one database batch when connectivity returns.
- Worker validates the authenticated actor (admin or original record owner), record revision, current stock and parts; stale edits, unauthorized edits, and insufficient stock return conflicts rather than partially writing.
- The operation ledger and stable operation ID make replay idempotent. A transaction failure rolls back the record, stock movement and operation receipt together; retrying the same ID is safe.
- Existing inventory/barcode outbox behavior remains. No offline maintenance deletion or history-wide performance changes are included.
- Worker source is in `deployment/worker-2-announcements.js` and is also provided separately as `worker-inventory.js`. Publish that Worker before relying on cross-device synchronization for this endpoint.
