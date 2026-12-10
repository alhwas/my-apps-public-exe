# v1.0.47 — smart in-session navigation

- Back now unwinds maintenance-section tabs in reverse visit order before leaving Maintenance.
- Maintenance and Inventory keep independent Compose saveable screen state, including their current filters/search and scroll position, while switching modules.
- Module navigation now uses the in-memory back stack and returns through visited screens to Home before the app's exit confirmation.
- No persistent navigation/path history was added. Existing maintenance calendar markers remain derived from saved maintenance records; no manual date pin step was introduced.
- Worker unchanged.
