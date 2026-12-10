# v1.0.49 — server-side admin-only inventory backup

- Protected the Worker `/backup` GET and PUT routes (and its existing POST alias) with the authenticated `request.__who.isAdmin` role check; the Worker health version is advanced from 4.0.0 to 4.0.1. Non-admin and unauthenticated/monitor-mode requests receive 403 before backup data is read or written; the authenticated administrator path is retained.
- Kept the existing backup retrieval/recovery and payload trimming/storage behavior unchanged for administrators.
- Retained v1.0.48's app-side admin-only backup UI/handlers, and the navigation rule: entering Inventory or Maintenance from a top-level destination starts at the top, while internal Back restores the prior screen and scroll position.
- Worker source is included for the owner to deploy; no Cloudflare deployment was attempted.
