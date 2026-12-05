# Manual Acceptance Test Plan

Run this after Docker startup with the configured bootstrap admin. Use Swagger UI for endpoints not exposed by the compact Angular workspace.

## 1. Bootstrap and authentication
- [ ] MySQL, API and frontend containers become healthy.
- [ ] Sign in with configured admin credentials.
- [ ] Wrong password returns 401 and does not create a session.
- [ ] Token expires after configured lifetime; sign-in again.
- [ ] Create one waiter and one cook in `/api/admin/users`.
- [ ] Confirm roles are attached to the selected branch.

## 2. Menu and tables
- [ ] Create category (e.g. Starters).
- [ ] Create menu items with price and tax rate.
- [ ] Confirm item list shows category and price.
- [ ] Create table T01 and verify it appears in tables.
- [ ] Disable a menu item and confirm it cannot be ordered.

## 3. Customer and order flow
- [ ] Create customer.
- [ ] Create a dine-in order with two different menu items and customization notes.
- [ ] Confirm server-calculated subtotal matches database menu prices × quantities.
- [ ] Confirm table changes to OCCUPIED.
- [ ] Advance status in order: IN_KITCHEN, COOKING, READY, DELIVERED, BILLABLE.
- [ ] Try an invalid transition and confirm API rejects it.
- [ ] Confirm status history records each transition.

## 4. GST invoice and split payment
- [ ] Configure INTRA_STATE and a service charge of 0% for a simple baseline.
- [ ] Generate invoice for BILLABLE order; check CGST + SGST equals computed tax.
- [ ] Request invoice a second time; same invoice should be returned (no duplicate).
- [ ] Configure INTER_STATE for a separate test branch/order and confirm IGST is used.
- [ ] Record two partial tender lines; order must remain unpaid until full amount is covered.
- [ ] Record final tender; order should become PAID.
- [ ] Try overpayment and confirm API rejects it.
- [ ] Advance PAID order to CLOSED.

## 5. Inventory and reports
- [ ] Create ingredient with opening quantity and reorder level.
- [ ] Confirm low-stock flag appears when on-hand <= reorder level.
- [ ] Add a purchase movement and confirm quantity increases.
- [ ] Run sales, top-items and staff-activity reports for a range containing test data.

## 6. Authorization / branch isolation
- [ ] Cook can access kitchen status endpoint but cannot create menu items or manage users.
- [ ] Waiter cannot call admin endpoints.
- [ ] A user assigned to branch A cannot select branch B at login unless assigned there.
- [ ] Create a second branch and verify branch-scoped lists do not expose the first branch's menu/orders.
- [ ] Verify missing/invalid bearer token returns 401 for protected endpoints.

## 7. Operational checks
- [ ] Restart containers; database data remains.
- [ ] Check `/actuator/health` and Swagger.
- [ ] Review container logs for startup/migration errors.
- [ ] Back up and restore the MySQL volume/database before production use.

Record actual results, environment versions and any errors. The current release has not been independently build-tested in the generation environment.
