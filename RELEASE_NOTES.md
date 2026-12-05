# Release notes — Feature-rich starter

This archive consolidates the existing foundation with the maximum set of core workflows implemented in this development pass.

## Added in this release

- JWT sign-in and BCrypt password storage; branch selection during login.
- Admin staff management, branch creation and branch role assignments.
- Menu category/item APIs and responsive menu workspace.
- Dining tables and reservation creation/status workflow.
- Customer records and customer order history.
- Waiter order creation with server-verified menu prices and customization notes.
- Cook/waiter status workflow, status history and REST notification inbox.
- GST settings, invoice creation/history and split/mixed manual payment recording.
- Ingredient stock movement and low-stock visibility.
- Dashboard and date-filtered sales/top-item/staff activity APIs.
- API guide, manual acceptance test plan, architecture and release security checklist.

## Verification performed

- TypeScript files passed TypeScript transpile syntax checks.
- Maven POM, Angular/package/status JSON and Docker Compose YAML parsed successfully.
- Java compiler syntax scan reported no Java parse errors; external Spring/JJWT dependencies were unavailable to `javac`.

## Not verified

- Maven compile/test/package: Maven is not installed in the generation environment.
- Angular production build: `npm install` timed out, so Angular dependencies were not installed.
- Docker image build and container startup: Docker is not installed in the generation environment.

Treat this as a feature-rich starter/MVP pending full local build, runtime, functional, security and accounting validation.
