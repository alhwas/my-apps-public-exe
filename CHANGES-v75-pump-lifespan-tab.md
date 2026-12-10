# v1.0.75 — Pump lifespan section and settings layout

- Moved pump-part lifespan monitoring out of the maintenance log list and into its own Maintenance tab, visible alongside the existing tabs.
- The staff-facing panel shows one selected pump at a time and remains read-only. Replacement tracking remains in the add-maintenance-record flow only.
- Reworked admin maintenance settings into a compact two-column grid of color-coded option cards. Selecting a card opens that category's controls inline on the same page; no popup is used. Save remains in the fixed header.
- Admin-configured part lifespan hours have no assumed defaults; unset values stay unset.
- Worker files and payloads remain unchanged.
- Work-order editing now shows the order number and creator, hides Edit from non-owner employees, and checks ownership again before saving; admins retain access to any order. Employee work notes remain tied to the order and display the author supplied by the existing service.
- The existing Worker PATCH handler currently lacks an owner/admin authorization check, and its comment handler accepts the submitted userName. The app-side controls are a usability safeguard, not server-enforced security; the Worker was deliberately not changed.
