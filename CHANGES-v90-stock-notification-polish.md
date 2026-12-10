# Inventory 1.0.90 — stock notification polish

- Android FCM now keeps stock event fields (item name/id, before/after quantities, minimum, low-stock flag, source and work-order id) and opens a focused in-app stock alert when the notification is tapped.
- The in-app alert highlights low stock, shows available quantity and maintenance context, and offers a direct jump to the item through the inventory search.
- Added a gentle animated Compose vector pulse in the in-app alert; it respects Reduce Motion. Android's notification-tray small icon remains static by platform design.
- Added expanded notification text styling. No Cloudflare/Firebase/GitHub changes or live/device delivery test were performed.
- The current merged Worker is included under `deployment/worker-v1.0.89-stock-notifications.js`; the older bundled Worker source was removed to avoid shipping an outdated copy.
