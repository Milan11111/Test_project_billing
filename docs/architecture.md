# Architecture

## Runtime view

Browser/tablet -> Nginx -> Angular SPA
                         -> `/api/**` Spring Boot REST API
Spring Boot -> MySQL 8.4 (private Docker network)

REST notification inbox is available for polling. A WebSocket server is not implemented yet; the Nginx `/ws/` proxy is reserved for a future push channel.

## Backend package boundaries

- `controller`: REST endpoints, request validation and response mapping
- `service`: branch context and token support
- `config`: Spring Security, CORS, OpenAPI and first-run bootstrap
- `security`: signed JWT issuance and request authentication
- Flyway migrations own the schema. Current operational endpoints use `JdbcTemplate` SQL rather than JPA repositories; all query parameters are bound, and branch IDs come from verified token claims.

## Branch-aware data

One business owns multiple branches. User-to-branch-to-role assignment is stored in `user_branch_roles`. Login validates the selected branch assignment and embeds the branch ID and role codes in the signed token. Operational reads/writes include the authenticated branch ID in SQL. Continue adding integration tests for every endpoint and cross-branch foreign key path before production.

## Order lifecycle

`ORDER_RECEIVED -> IN_KITCHEN -> COOKING -> READY -> DELIVERED -> BILLABLE -> PAID -> CLOSED`

Transitions are validated in the API layer and recorded in `order_status_history`. The generic status endpoint does not permit setting PAID; payment completion performs that transition only when recorded successful tender totals cover the invoice amount. Cooks handle kitchen transitions; waiters handle service transitions; admins can supervise.

## Money and tax

Money is persisted as MySQL DECIMAL and handled using Java `BigDecimal`. Menu prices and tax rates are read server-side; order item snapshots preserve the item name, price and tax rate at order time. Basic tax settings support intra-state CGST/SGST split or inter-state IGST and configurable service charge. This is not a certified GST engine; accountant review is required.

## Production hardening still required

Refresh-token rotation/revocation, password reset, brute-force lockout, MFA, rate limiting, complete audit coverage for every mutation, WebSocket push, invoice PDF/email, payment gateway/idempotency/reconciliation, discounts/coupons, recipe inventory, complete tests, TLS, secret management, backups, restore drills, monitoring, load testing and independent security review.
