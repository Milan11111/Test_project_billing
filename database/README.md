# Database
Schema is managed by Flyway in `backend/src/main/resources/db/migration`.
Do not edit an already-applied migration in a shared environment; create a new versioned migration.
Use UTC timestamps at the application boundary and persist consistent timestamps. Store currency amounts in DECIMAL(12,2) and tax rates in DECIMAL(7,4).
