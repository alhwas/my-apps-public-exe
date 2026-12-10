# v1.0.69 — Automatic maintenance-to-work-order link

- Every newly logged maintenance record receives a deterministic `MNT-…` work-order number based on its durable offline operation ID.
- After the Worker confirms the maintenance record, the app looks for that exact number and creates the corresponding work order only when absent. If a POST response is lost, the app reads the list again before deciding to retry; it never issues parts in this second step.
- Existing order-completion logs already carry a work-order ID, so they are not converted into another order. The work-order number on the maintenance record prevents order closure from generating a duplicate maintenance log.
- The unchanged Worker contract stores offline operations under a unique operation ID and returns the saved result for an exact replay; maintenance part deductions are batched with that record. Its work-order number column is UNIQUE, preventing duplicate rows even if separate creation attempts race. Duplicate-key POST can return an error; app recovery finds the existing order in the GET list before marking the operation synced.
- v1.0.68 already supported multiple maintenance images (gallery selection, camera, URL add/remove and legacy single-image fallback) and persistent highest-priority open/pending items in Home «المستجدات» until resolution. Those behaviors are preserved.

Verification: see `VERIFICATION-v69.md`. No Worker source was changed or deployed. No physical-phone or live Worker test is claimed.
