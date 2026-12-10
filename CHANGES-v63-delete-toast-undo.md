# v1.0.63 — unified deletion and feedback

- Unified destructive-action confirmation for inventory archive, account removal, announcement disable/removal, and maintenance-record deletion. The dialog names the affected item, explains the consequence, offers red Delete and calm Cancel, puts initial focus on Cancel, and follows the current Material theme with rounded corners and a short entrance animation.
- Confirmed deletion now waits five seconds and offers Undo. The app sends the delete request only after that window; it reports success only after the server accepts it and surfaces failed requests as errors. Inventory deletion remains the existing archive operation; announcement deletion retains its existing disable semantics.
- Added explicit SAVE, UPLOAD, DELETE, ERROR and INFO toast kinds with matching icons/colors and 2-second success / 3.5-second error durations. Toasts are queued and never classify errors by matching message text.
- Suppressed system notification duplication while the app is foregrounded. Background notices remain available.
- Preserved the packaged Grain vivo save and Rise upload sounds. Delete feedback is a 200 ms descending sine cue (523→392 Hz, 0.35 peak gain, soft envelope) with a subtle 24 ms haptic pulse when the existing sound toggle is enabled.
- Worker and live services were not modified.
