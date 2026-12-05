# API Guide

All business endpoints require `Authorization: Bearer <accessToken>`. `POST /api/auth/login` is public. The authenticated branch is selected at login and is read from the signed JWT claim; do not pass a branch ID to operational endpoints.

## Authentication

`POST /api/auth/login`

```json
{"username":"admin","password":"your-bootstrap-password"}
```

Response includes `accessToken`, `tokenType`, `expiresIn`, and user identity/role/branch. Access token lifetime defaults to 30 minutes. Refresh-token rotation is not implemented in this release.

## Menu

- `GET /api/menu/categories`
- `GET /api/menu/items`
- `POST /api/admin/menu/categories` (Admin): `{"name":"Starters","sortOrder":1}`
- `POST /api/admin/menu/items` (Admin): `{"categoryId":1,"name":"Paneer Tikka","description":"...","price":220.00,"taxRate":5.0,"available":true}`
- `PATCH /api/admin/menu/items/{id}/availability?available=false` (Admin)

## Tables and customers

- `GET /api/tables`
- `POST /api/admin/tables` (Admin): `{"tableCode":"T01","capacity":4,"status":"AVAILABLE"}`
- `GET /api/customers`
- `POST /api/customers`: `{"name":"Customer","phone":"9999999999","email":"","notes":"Window seat"}`

## Orders and kitchen

`POST /api/orders`

```json
{"customerId":1,"tableId":1,"orderType":"DINE_IN","notes":"Birthday","items":[{"menuItemId":1,"quantity":2,"notes":"No onion, less spicy"}]}
```

- `GET /api/orders?limit=100`
- `GET /api/orders/{id}`
- `PATCH /api/kitchen/orders/{id}/status` with `{"status":"IN_KITCHEN","note":"Accepted by kitchen"}`

Allowed transitions: `ORDER_RECEIVED → IN_KITCHEN → COOKING → READY → DELIVERED → BILLABLE → PAID → CLOSED`. `CANCELLED` is currently allowed from `ORDER_RECEIVED` and `IN_KITCHEN`. The server rejects other transitions.

## GST and invoices

- `GET /api/billing/settings`
- `PUT /api/billing/settings` (Admin): `{"gstMode":"INTRA_STATE","gstin":"","serviceChargeRate":0,"invoicePrefix":"INV"}`. `gstMode` is `INTRA_STATE` or `INTER_STATE`.
- `POST /api/billing/orders/{orderId}/invoice`
- `GET /api/billing/invoices`

Tax is computed from stored order-line tax-rate snapshots. For intra-state tax the amount is split equally into CGST/SGST; inter-state tax is IGST. This simple split and invoice logic must be reviewed by an accountant before real use.

## Payments

`POST /api/billing/payments`

```json
{"orderId":1,"payments":[{"method":"CASH","amount":200.00},{"method":"UPI","amount":250.00,"reference":"UPI-REF"}]}
```

Tender entries are recorded separately. The API rejects totals exceeding the order grand total. The order becomes PAID when cumulative successful tenders equal the total. Gateway verification/reconciliation is not included; use this endpoint only for recording payments verified by your staff.

## Inventory

- `GET /api/inventory/ingredients`
- `POST /api/admin/inventory/ingredients` (Admin): `{"name":"Paneer","unit":"kg","quantity":10,"reorderLevel":2}`
- `POST /api/admin/inventory/ingredients/{id}/movements` (Admin): `{"quantity":5,"movementType":"PURCHASE"}`. Supported movement types in this release: `PURCHASE`, `ADJUSTMENT` (both increase quantity; negative adjustments are intentionally not supported by this endpoint).

## Administration and reports

- `GET /api/admin/users`, `POST /api/admin/users`, `PATCH /api/admin/users/{id}/active?value=false`
- `GET /api/admin/audit` (returns available audit rows; automatic audit event population is not yet wired across all mutations)
- `GET /api/reports/sales?from=2026-11-01&to=2026-11-30`
- `GET /api/reports/top-items?from=2026-11-01&to=2026-11-30`
- `GET /api/reports/staff-activity?from=2026-11-01&to=2026-11-30`
- `GET /api/dashboard/summary`

Swagger UI is available at `/swagger-ui/index.html`.

## Error shape

Validation/business errors use HTTP 400 with `{ "error": "..." }`; invalid credentials return 401; missing branch assignment returns 403. Do not expose stack traces to end users.

Additional endpoints: `PATCH /api/tables/{id}/status?status=RESERVED`, `GET /api/customers/{id}/history`, and `GET /api/billing/payments`.

## Notifications

- `GET /api/notifications` returns the signed-in user's branch inbox.
- `PATCH /api/notifications/{id}/read` marks an inbox item read.

Order creation emits `ORDER_RECEIVED` inbox rows to cooks assigned to the branch; a `READY` transition emits `ORDER_READY` rows to waiters. The current implementation supports REST polling, not push/WebSocket delivery.

## Branch administration

- `GET /api/admin/branches` lists branches for the current business.
- `POST /api/admin/branches` creates a branch and assigns the current admin to it: `{"code":"SURAT-02","name":"Surat West","city":"Surat","state":"Gujarat"}`.
- Login accepts optional `branchId`; the user must have an assignment for that branch. The login form exposes an optional Branch ID field.
- `POST /api/admin/users/{userId}/branch-assignments` assigns a user to another branch in the same business: `{"branchId":"2","role":"ROLE_WAITER"}`. The role must be one of `ROLE_ADMIN`, `ROLE_WAITER`, `ROLE_COOK`.
- `PUT /api/admin/menu/items/{id}` updates a menu item's category, description, image URL, price, tax rate and availability. Existing order line snapshots are not changed.

## Reservations

- `GET /api/reservations`
- `POST /api/reservations` (Admin/Waiter): `{"tableId":1,"customerId":1,"customerName":"Guest","customerPhone":"9999999999","reservedFor":"2026-12-01T19:30:00","partySize":4,"notes":"Window table"}`. A two-hour conflict window is checked for the same table.
- `PATCH /api/reservations/{id}/status` (Admin/Waiter): `{"status":"SEATED"}`, `CANCELLED`, or `NO_SHOW`.
