# v1.0.51 — layered module Back and local snapshot labels

- Inventory and Maintenance now treat an active search/filter/transient selection as a Back layer; Back first clears that module state, then Back from the module root returns to integrated Home.
- Existing in-module navigation restoration, list scroll state and top-on-reentry behavior are retained; Settings and admin-only backup protections are unchanged.
- The local cache remains isolated by signed-in username. Inventory and Maintenance each store and display their own per-account local-copy save timestamp, separate from the shared maintenance record date.
- The Worker was not changed or deployed. Local timestamps are not a server-side concurrent-edit/conflict guard.
- Build/device testing status is recorded separately at delivery.
