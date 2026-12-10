# Inventory 1.0.91 — clearer maintenance notifications

- Replaced the generic maintenance alert text with a concise human summary: asset, work description, and location when available.
- Android notification expansion now uses `BigTextStyle` to display the work, asset, location, status, priority and assignee when supplied. Work-order numbers are omitted from both collapsed and expanded content.
- Maintenance FCM is data-only so the app can construct the expanded Android notification style consistently; inventory and app-update delivery retain their existing notification path.
- Tapping a maintenance notification opens a readable in-app work-details dialog. Its path-based SVG wrench has a clearly visible repeating motion and expanding ring; the app's Reduce Motion setting disables animation.
- System tray icon remains static by Android design.
- No live Worker was deployed. Test/build/device status is recorded in `VERIFICATION-v91.md`.
