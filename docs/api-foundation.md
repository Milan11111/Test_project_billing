# API foundation

Base path: `/api/v1`

| Method | Path | Purpose | Planned authorization |
|---|---|---|---|
| GET | `/status` | API status | Public |
| POST | `/auth/login` | Authenticate user | Public, rate limited |
| POST | `/auth/refresh` | Rotate refresh token | Refresh token |
| POST | `/auth/logout` | Revoke refresh token | Authenticated |
| GET | `/branches` | List user's assigned branches | Authenticated |
| GET | `/menu-items` | Branch menu | Branch member |
| POST | `/orders` | Create order | Waiter/Admin |
| GET | `/orders` | Search branch orders | Branch member |
| PATCH | `/orders/{id}/status` | Advance valid order state | Waiter/Cook/Admin |
| POST | `/orders/{id}/invoices` | Issue invoice | Waiter/Admin |
| POST | `/orders/{id}/payments` | Record payment | Waiter/Admin |

All endpoints except `/status` must remain unavailable until authentication and branch membership checks are implemented. Request/response DTOs, validation and error contracts will be added per module.
