# Inventory 1.0.93 — completed maintenance notification

- Updated only the Android maintenance notification path and its local Worker source to support a genuine completed-maintenance event.
- On the first transition of a maintenance record to a completed/closed status, the Worker records a completion timestamp if one was not supplied and sends a `maintenance.completed` data-only FCM event.
- The Worker reads the asset's stored `asset_type` and sends it with the actual completion timestamp. It no longer includes the work-order identifier or asset code in the maintenance notification payload.
- Android renders completed notices as “تم عمل صيانة”, “نوع المعدة: …”, “مكتمل”, and “التاريخ والوقت: …”, using the completion timestamp. It does not fall back to the notification-send time as a completion time or use the equipment name as a fabricated type.
- For non-completed maintenance events, existing status-aware notification behavior remains; work-order IDs/codes are not included in the maintenance notification text or payload.
- SVG animation, tap-through behavior, and unrelated app/Worker functionality are retained. No live Worker or service was deployed or changed.
