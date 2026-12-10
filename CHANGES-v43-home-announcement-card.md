# AndroidPlus v1.0.43 — home announcement card refinement

- Restored the home-screen visual hierarchy from the supplied reference: compact profile/header, green Maintenance and orange Inventory tiles, then a medium-width standalone announcement card directly on the patterned home background.
- Removed the oversized blue dashboard wrapper, dashboard counters and extra summary header surrounding announcements.
- The announcement remains a full-bleed photo card with restrained blue overlay, Arabic category/title, concise details, maintenance status/date/employee where available, and a compact details affordance. Multiple enabled announcements still honor the admin-selected 1–5 display count and are browsable in a compact pager.
- Added a tiny tappable red/yellow low-stock badge at the bottom-left of the same card: red is quantity 0–1 and yellow 2–3; it opens inventory filtered to those quantities. Green (4+) is not counted as low stock.
- Preserved the admin-only, compact announcement-management entry in Settings and its existing standalone/maintenance-linked publishing, work picker, preview, saved list, and visibility/count controls. Existing user-facing announcement behavior remains on Home entry only.
- Worker/API unchanged and not deployed. No physical-device test.
