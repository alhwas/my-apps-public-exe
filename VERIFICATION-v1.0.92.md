# Verification — Inventory 1.0.92 maintenance notification update

- Baseline: the supplied full Inventory 1.0.91 source archive A932022.
- Changed only the Android maintenance-notification presentation/path and app version to 1.0.92; source Worker bytes match the supplied 1.0.91 Worker. No live service was edited or deployed.
- `:app:assembleDebug` completed successfully.
- `:app:testDebugUnitTest` completed successfully.
- 12 focused Node source tests passed, covering the 1.0.92 version, maintenance notification fields/no visible order number, existing Worker payload, and unchanged SVG/tap behavior.
- No Android device or emulator test was performed.

## Payload limitation

The included Worker currently emits maintenance-created and maintenance-in-progress events, but no maintenance-completed event. Its payload has the equipment name, not a separate equipment-type field, and does not supply the maintenance event/completion timestamp. The app therefore only displays «تم عمل صيانة»/«مكتمل» when the received payload actually marks an event completed; for current new/in-progress events it shows their real status. If an equipment type is absent, the UI labels the supplied name «المعدة». The displayed timestamp is explicitly the FCM notification send time, not a claimed maintenance-completion time. The exact completed-work notification requested requires those fields/event to be sent by a later Worker change; none were fabricated here.

The Debug APK is for testing and does not establish behavior on the owner's phone or replace a production-signed installation.
