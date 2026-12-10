# Inventory 1.0.92 — maintenance notification content

- Updated Android's maintenance notification and in-app notification detail text only.
- Removed the generic «أمر صيانة جديد» wording and kept work-order identifiers out of the visible notification content; the identifier is retained only internally to keep notifications stable.
- Displays an equipment type only when the payload supplies `assetType`; otherwise shows the supplied equipment name as «المعدة» rather than claiming it is a type.
- Displays the status provided by the payload truthfully. «تم عمل صيانة» / «مكتمل» is used only if an actual completed status/event is received; new and in-progress events remain labeled accordingly.
- Shows the FCM message send timestamp as «تاريخ ووقت الإشعار», not as the unprovided maintenance completion timestamp.
- The current supplied Worker remains byte-for-byte unchanged. It sends `maintenance.created` and `maintenance.in_progress`, does not send a completion event, and does not include an explicit equipment-type or maintenance-event timestamp field. Therefore this app-only update cannot produce a truthful completed-maintenance notification or event date/time until those data are included in the payload. No values were invented.
- SVG animation and tap-through behavior were left unchanged. No live service was deployed or edited.
