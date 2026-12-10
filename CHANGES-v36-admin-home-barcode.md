# v36 scoped UI update

- The unified-account management shortcut is now shown only to an authenticated administrator. Non-admin navigation to the accounts route is rejected, the accounts screen returns no content for non-admin sessions, and account add/edit dialogs plus account-activity details are admin-gated. Existing admin operations and account records are unchanged.
- Home inventory and maintenance cards are more compact (reduced minimum height, padding, icon and arrow dimensions); heading and body font sizes remain unchanged for readability.
- Removed only the Home "مشاركة ملخص الرئيسية" action; backup controls and other sharing actions remain.
- Added a camera/barcode scan button at the left of the barcode field in the add/edit item form. It uses the existing scanner and camera-permission flow; a scan fills the form's barcode value, while manual editing and the existing save operation remain available.
- Worker/API and account data were not modified.
