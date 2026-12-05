# Restaurant Management System — Feature-rich starter

A branch-aware restaurant POS and operations starter built around Angular 20, Java 21 / Spring Boot 3.5, MySQL 8.4 and Docker Compose. It implements a useful end-to-end core for manual evaluation; it is **not certified production-ready software**.

## Included capabilities

- Angular responsive workspace: sign-in, dashboard, orders/POS, kitchen queue, menu, tables, customers, billing/invoices, inventory, reports and settings navigation.
- JWT bearer authentication, BCrypt passwords, role assignments (Admin / Waiter / Cook), branch claim in token and route authorization.
- Branch-scoped APIs for menu categories/items, tables, customers, orders, kitchen status transitions, payments, invoice creation, inventory, staff administration and reports.
- Server-calculated order totals using current database menu prices and `BigDecimal`; item price snapshots are stored on order lines.
- Configurable branch GST mode (intra-state CGST/SGST split or inter-state IGST), service-charge rate and invoice prefix/sequence.
- Mixed/split payment recording; an order is marked PAID only when successful tender entries cover the invoice total.
- Flyway MySQL migrations, OpenAPI/Swagger, Docker Compose, Nginx reverse proxy and health endpoint.

## Prerequisites

- JDK 21
- Maven 3.9+
- Node.js 22 LTS and npm
- Docker Desktop / Docker Engine with Compose plugin (recommended)

## Quick start with Docker

1. Copy `.env.example` to `.env`.
2. Replace `MYSQL_PASSWORD`, `MYSQL_ROOT_PASSWORD`, `JWT_SECRET` (at least 32 random bytes), and `ADMIN_PASSWORD` with unique strong values. Do not commit `.env`.
3. From the project root run:

```bash
docker compose up --build -d
```

4. Open `http://localhost` for the UI and `http://localhost/swagger-ui/index.html` for API docs.
5. Sign in with the `ADMIN_USERNAME` and `ADMIN_PASSWORD` values you set in `.env`. On first boot the application creates a business, branch and administrator. Keep the credentials private and change the bootstrap password before use.

The first startup runs Flyway migrations and may take a minute. MySQL data persists in the `mysql_data` volume. To stop: `docker compose down`. To permanently remove the local DB volume: `docker compose down -v` (destructive).

## Local development

Start MySQL first (or configure an existing MySQL 8.4 instance), then run backend:

```powershell
cd backend
mvn spring-boot:run
```

In another terminal:

```powershell
cd frontend
npm.cmd install
npm.cmd start
```

Angular dev server uses `proxy.conf.json` to forward `/api` to `http://localhost:8080`. API: `http://localhost:8080`; Swagger: `http://localhost:8080/swagger-ui/index.html`.

## First-run defaults and data

Bootstrap settings are environment variables: `BUSINESS_NAME`, `BRANCH_NAME`, `BRANCH_CODE`, `ADMIN_USERNAME`, `ADMIN_EMAIL`, `ADMIN_PASSWORD`. The bootstrap account is created only if that username does not already exist. The default `.env.example` password is a placeholder; replace it before starting.

The login API returns a 30-minute access token by default. The selected branch is embedded in signed token claims; branch-owned data endpoints use that claim rather than accepting a client-supplied branch ID.

## Main workflow

1. Admin creates menu categories using `POST /api/admin/menu/categories`.
2. Admin creates menu items using `POST /api/admin/menu/items` (category ID must belong to the selected branch).
3. Admin creates tables and staff; waiter creates customers and orders.
4. Order creation reads item prices/tax rates from MySQL and stores immutable item snapshots.
5. Kitchen advances `ORDER_RECEIVED → IN_KITCHEN → COOKING → READY`; waiter advances `READY → DELIVERED → BILLABLE`.
6. Admin configures tax settings at `/api/billing/settings`; create an invoice with `POST /api/billing/orders/{orderId}/invoice`.
7. Record one or more tenders at `POST /api/billing/payments`. Supported method codes: `CASH`, `CARD`, `UPI`, `WALLET`, `OTHER`. The order changes to PAID only after full payment.
8. Close a paid order through the kitchen status endpoint with `CLOSED` (only after PAID).

See `docs/API_GUIDE.md` and `docs/MANUAL_TEST_PLAN.md` for examples.

## Project layout

- `frontend/` Angular standalone application
- `backend/` Spring Boot REST API
- `backend/src/main/resources/db/migration/` Flyway migrations
- `database/` database notes
- `deployment/` Docker Compose and Nginx configuration
- `docs/` architecture, ERD, API and manual test documentation

## Important gaps before real production use

This release deliberately does not claim every requested enterprise feature is complete. Refresh-token rotation/revocation, password reset, brute-force lockout enforcement, full WebSocket push, invoice PDF/email, payment gateway integration, coupon/discount management UI, recipe-driven stock deduction, complete customer visit analytics, scheduled report exports, comprehensive automated tests and independent security review remain to be implemented. The `ws` reverse-proxy location is reserved; it does not mean a live WebSocket server is implemented.

GST is configurable but the application is not a tax-compliance engine. Confirm GSTIN, tax rates, place-of-supply, inclusive/exclusive pricing, rounding, invoice numbering/series, HSN/SAC and service-charge treatment with your accountant before issuing legal invoices. The included invoice number sequence is branch-specific but does not yet implement a financial-year series rollover or concurrency-tested numbering service.

Before production: configure TLS, secret management, DB least privilege, backups and restore drills, monitoring/alerting, rate limiting, account lockout, privacy/retention policies, load tests, payment reconciliation and a security review. Review all branch and role permissions against your actual business workflow.

## Verification status

Source was generated in this environment, but Maven and Docker were not installed, and the frontend dependency installation/build was not completed. Therefore the ZIP is **not build-verified**. Run the commands above and the manual test plan in your environment; report any errors and I can help fix them.
