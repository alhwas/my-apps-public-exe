# v1.0.40 — shared announcements through the separate Worker

- Home reads the signed-in user's `/announcements` feed. The Worker filters ordinary users to enabled announcements and returns all announcements to administrators; the app presents the feed read-only on Home.
- The administrator-only Home Settings editor creates or updates an announcement linked to a real maintenance record through `/announcements`, rather than storing configuration in the maintenance backup object. Uploaded image URLs use the existing maintenance image uploader. The announcement title/message/image and enabled state are verified by reading the feed again after save.
- The Home feature uses a real uploaded/linked maintenance image when available and keeps the existing real-record/image or bundled illustrative fallback when no announcement image is set. Announcement image URLs join the existing image cache prefetch.
- The existing Worker does not provide a push-notification delivery path. This version does not claim that an announcement wakes the app while closed and does not expose fake broadcast-sound/push controls. Display happens in the app's Home feed when the app fetches the service.
- The separate Worker source contains the corresponding `/announcements` routes and D1 schema; it must be deployed independently before the new Android editor/feed works across accounts. This Android project does not include or deploy the Worker.
- No live service writes or cross-account test were run from this build. Device behavior remains to be tested on a phone.
