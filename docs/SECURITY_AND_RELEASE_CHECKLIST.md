# Security and Release Checklist

This project is a starter and requires a release-hardening pass before live use.

- Replace every sample credential and use a cryptographically random JWT secret (>=32 bytes); store secrets outside source control.
- Configure TLS at a trusted reverse proxy; restrict backend and MySQL network exposure.
- Use a least-privilege database account and rotate credentials.
- Add refresh-token rotation/revocation, password reset, login throttling/lockout, MFA for admins, session revocation and security notifications.
- Review CORS origin, CSP, HSTS, cookie/token storage strategy, dependency vulnerabilities and OWASP API risks.
- Complete branch-scoped authorization tests for every read/write endpoint and all cross-branch foreign key paths.
- Add append-only audit event creation for every sensitive mutation; protect logs from tampering.
- Add idempotency keys and reconciliation for external payments; never mark a gateway payment successful based only on a browser request.
- Test concurrent invoice sequence generation and financial-year numbering; define cancellation/refund/credit-note rules.
- Confirm GST, HSN/SAC, tax-inclusive pricing, place-of-supply, discounts, rounding and invoice fields with a qualified accountant.
- Add automated unit/integration/e2e tests, load tests (100+ concurrent sessions), backups, restore drills, metrics, tracing, alerts and disaster recovery.
- Implement WebSocket push with authenticated branch/role subscriptions; until then use REST polling/refresh.
- Implement invoice PDF/email, recipe-based inventory consumption, stock transfers, discounts/coupons, exports and customer loyalty according to approved business rules.
