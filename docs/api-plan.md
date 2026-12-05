# API surface in this release

All API paths are under `/api`. Login is public; other endpoints require a signed bearer JWT. The token carries the selected branch and assigned role codes. Swagger UI exposes request/response schemas where available.

| Area | Implemented endpoints |
|---|---|
| Authentication | `POST /auth/login` |
| Branch/admin | `GET/POST /admin/branches`, `GET/POST /admin/users`, `POST /admin/users/{id}/branch-assignments`, `PATCH /admin/users/{id}/active` |
| Menu | `GET /menu/categories`, `GET /menu/items`, `POST /admin/menu/categories`, `POST /admin/menu/items`, `PATCH /admin/menu/items/{id}/availability` |
| Tables | `GET /tables`, `POST /admin/tables`, `PATCH /tables/{id}/status` |
| Orders | `GET/POST /orders`, `GET /orders/{id}`, `PATCH /kitchen/orders/{id}/status` |
| Kitchen | Branch-scoped order queue via `GET /orders`; status update endpoint; notification inbox via REST |
| Billing | `GET/PUT /billing/settings`, `POST /billing/orders/{id}/invoice`, `GET /billing/invoices` |
| Payments | `GET/POST /billing/payments` (multiple tender lines supported) |
| Customers | `GET/POST /customers`, `GET /customers/{id}/history` |
| Dashboard/reports | `GET /dashboard/summary`, `GET /reports/sales`, `GET /reports/top-items`, `GET /reports/staff-activity` |
| Inventory | `GET /inventory/ingredients`, `POST /admin/inventory/ingredients`, `POST /admin/inventory/ingredients/{id}/movements` |
| Notifications/audit | `GET /notifications`, `PATCH /notifications/{id}/read`, `GET /admin/audit` (audit population is not yet comprehensive) |

See `API_GUIDE.md` for payload examples. Future API work includes refresh/logout/password reset, WebSocket push, menu updates/image upload, reservations, order item modifications, PDF/email invoices, refunds, discounts/coupons, recipes, stock transfers and scheduled exports.
