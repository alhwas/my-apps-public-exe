# v1.0.52 — offline Inventory and Maintenance sync

- New Inventory items/edits (including barcode), quantity movements, and new Maintenance records with used parts are durably queued per signed-in account.
- WorkManager retries the same operation after connectivity returns. Pending actions remain local; other users only see them after the Worker confirms the write.
- Worker records the authenticated actor, original event time, and separate server receipt time. Stable operation IDs make uncertain retries idempotent, including stock deductions.
- Worker rejects stale item edits and changed quantities as explicit conflicts instead of silently overwriting server state. The app keeps the conflicting operation and displays its error.
- Barcode is carried from the item form/scanner through local cache/outbox, Worker storage, Worker item responses, and Android search. Another device can find it after the item sync succeeds and it refreshes its inventory list.
- Existing Worker schema migrates on its next run; Worker health version is 4.1.0. Deployment is not included.

## Checks and limitations

The app build and source-contract tests cover outbox scheduling, account isolation and retained barcode. A local SQLite runtime harness executes the exact Worker operation handler against a D1-like transactional adapter to cover item/barcode round-trip, authenticated attribution, timestamps, duplicate retries, conflicts, and maintenance parts. This is not a live Cloudflare D1 test. APK was not installed on a physical device, Worker was not deployed, and online multi-device visibility awaits deployment of this Worker file. Conflicts are retained and surfaced; resolving a conflict still requires a person to reconcile the change.
