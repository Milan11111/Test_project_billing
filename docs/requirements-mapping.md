# Requirements mapping — current release

| Requested capability | Current implementation | Status / limitation |
|---|---|---|
| Angular SPA, Material, RxJS, routing, forms | Angular 20 standalone shell, Material components, RxJS HttpClient, guarded routes, workspace forms | Partial; responsive starter UI, not a fully designed screen for every workflow |
| Java 21 / Spring Boot / REST / validation | Spring Boot 3.5, REST controllers, Bean Validation, JDBC persistence | Implemented core; JPA dependency remains but operational code uses JdbcTemplate |
| MySQL, foreign keys, indexes | Flyway V1 schema plus V2 branch settings | Core schema implemented; verify on MySQL 8.4 |
| JWT, BCrypt, RBAC | Signed JWT access tokens, BCrypt, branch claim, ADMIN/WAITER/COOK checks | Partial; no refresh token, revocation, password reset, MFA or enforced lockout |
| Multi-branch business | Branch CRUD, user branch roles, branch selected in login, scoped operational queries | Core support; requires broader cross-branch security tests |
| Menu categories/items/images | Category/item APIs, availability, image URL field | Images stored as URL only; no upload/media storage |
| Tables and reservations | Table create/list/status, occupied on order, released on close/cancel | Reservation calendar/booking flow not implemented |
| Order lifecycle and custom notes | Create orders, server price snapshots, notes, transition validation/history | Core flow implemented; discounts/modifiers/void workflow limited |
| Kitchen notifications | Notification rows created for cook/waiter roles; REST inbox API | Polling only; WebSocket push not implemented |
| GST/service charge/invoices | Configurable intra/inter-state mode, CGST/SGST/IGST split, service charge, branch sequence, invoice history | Basic calculation only; accountant review and FY series/rounding tests required |
| Discounts/coupons | Schema foundation | CRUD/application logic not implemented |
| Split/mixed payments | Multiple payment lines per order, overpayment guard, paid state after full amount | Manual payment recording only; no gateway or reconciliation |
| PDF/print/email invoice | Invoice data API | PDF/email/print template not implemented |
| Inventory and low stock | Ingredient CRUD, purchase/adjustment movement, low-stock query | No recipe consumption, transfers or procurement |
| Customer history | Customer CRUD and order history endpoint | Loyalty/frequent-item analytics not implemented |
| Dashboard/reports | Daily dashboard counters and date-bounded sales/top-item/staff APIs | Weekly/monthly/yearly exports and charts not implemented |
| Swagger, Docker, monitoring | OpenAPI, Docker Compose, Nginx, Actuator health | Deployment and startup still require user-side verification |
| Tests | JWT unit tests | Full API/database/UI/e2e/load suite not implemented |

The source brief does not specify exact GST rates, tax rounding rules, invoice numbering policy, payment provider, email provider or hosting provider. These must be confirmed rather than assumed.
