# v1.0.46 — Maintenance search calendar markers

- Replaced the plain date picker in the maintenance log filter with an in-app calendar using the maintenance records already loaded by the app.
- Days with valid recorded maintenance dates show a teal marker and the number of records; selecting a date highlights it and Apply filters the log list to that date. Clear date removes the filter.
- Calendar markers are computed only from loaded records; no dates are inferred or fabricated. The existing Insights calendar continues to work and now uses the same marked-day treatment.
- Worker/API were not changed.
