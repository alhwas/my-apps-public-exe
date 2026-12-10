# v1.0.76 — Work-order server authorization

- Work-order creators are now recorded from the authenticated session, not from a submitted `created_by` field.
- Work-order PATCH checks the persisted row owner and authenticated actor: only that creator or an authenticated admin can edit. Requests with no verified actor are rejected; client-supplied actor names do not set audit attribution.
- Work-order comments are stored and audited under the authenticated account. A submitted `userName` is ignored; comments also require an existing work order.
- Mirrored the authorization changes in the bundled Worker sources. No Cloudflare Worker was deployed or published.
- Existing Android UI changes remain: separate pump lifespan tab, colored inline admin settings, creator/admin edit controls, and work comments under the order. The add-work-order flow is unchanged.
