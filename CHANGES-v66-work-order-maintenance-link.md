# v1.0.66 — coordinate work-order completion with maintenance log

- Closing a work order now creates (or reuses) one linked maintenance-log record before marking the order complete. The generated record uses a stable per-order offline operation ID and checks the log by work-order ID/number, so retries do not create duplicate records.
- Parts issued from the work order are carried into the linked log as read-only `workOrderIssuedParts`; the log's `usedParts` remains empty so the Worker does not deduct stock a second time. The generated log is protected from separate edits/deletion in the app.
- If the server has not confirmed the linked log, the order stays open and the app shows a retry message. Existing legacy-migrated orders reuse their already-existing maintenance record instead of adding another.
- Work-order completion uses the shared “مكتمل / Completed” status label. New work orders select an existing asset and send its numeric `asset_id` plus matching `asset_code`, rather than sending free text into an integer ID field.
- Android project only; the Cloudflare Worker is unchanged.

Checks: focused Node regression test and full Node test suite; Android debug build. This does not substitute for testing completion/stock totals against the deployed Worker and a production phone.
