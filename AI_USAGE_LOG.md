# AI Usage Log

This project was completed using a mix of AI-assisted generation and manual implementation/review.

## Contribution Split

- AI-assisted work: `65%`
- Manual work: `35%`

## How The Split Was Estimated

- `65% AI-assisted`: scaffolding, CRUD/report boilerplate, DTO/repository/service/controller structure, Angular pages, Jest/JUnit test generation, MySQL migration edits, and documentation drafts.
- `35% manual`: domain conversion from employee to transaction, role-access decisions, append-only comment design, enum choices, API alignment, frontend cleanup, validation adjustments, runtime/CORS/port debugging, and final review of docs and behavior.

## AI Usage Entries

| Date | AI Tool | Prompt / Question | AI Output | Manual Modifications Made | Learnings |
|------|---------|-------------------|-----------|----------------------------|-----------|
| 2026-08-20 | Cursor Agent | Generate full-stack starter app from the assessment document using Angular, Spring Boot, and H2 | Initial backend and frontend structure with auth, CRUD, reports, and exports | Reworked the domain from employee management to transaction management and validated each layer manually | AI is effective for scaffolding, but business-domain accuracy still needs human review |
| 2026-08-20 | Cursor Agent | Create Spring Boot authentication, JWT flow, route protection, and seed data | Auth controller, security config, JWT filter/service, password encoding, and initial seed setup | Adjusted app behavior, verified startup, updated data setup, and tested integration with the rest of the backend | Security scaffolding can be generated quickly, but secret handling and app wiring must be checked carefully |
| 2026-08-20 | Cursor Agent | Build transaction CRUD APIs with search, pagination, report filters, and export endpoints | Repository queries, service methods, report exports, and response/request DTOs | Converted string fields to enums, corrected report structure, aligned API names, and tested compile/runtime behavior | AI helps with repetitive CRUD/report code, but enums and filtering rules need deliberate manual design |
| 2026-08-20 | Cursor Agent | Refactor Angular employee screens into transaction screens and connect them to new APIs | Transaction list, dialog form, report page, model/service updates, and route changes | Manually corrected labels, renamed components, moved folders, fixed standalone imports, handled build budget issues, and checked the running UI paths | Frontend refactors need manual pass-through for naming consistency and framework-specific build issues |
| 2026-08-20 | Cursor Agent | Allow USER to append comments and export reports; keep full transaction modification for ADMIN | Comments PATCH endpoint, role UI updates, export access for all authenticated users | Verified role behavior in UI, confirmed ADMIN-only create/update/delete, and updated README access rules | Role requirements are easy to misstate; keep backend authorization and frontend visibility in sync |
| 2026-08-20 | Cursor Agent | Convert comments to a collection and append instead of overwrite; add transaction filters and calendar date/time UI | ElementCollection comments, append-only service logic, status/type/date filters, Material date/time form controls | Reviewed persistence ordering, checked filter query params, and validated date/time payload formatting | Append-only history is better modeled as a collection than a mutable string field |
| 2026-08-20 | Cursor Agent | Convert H2 to MySQL for the running application | MySQL driver dependency, datasource properties, Docker MySQL instructions, README updates | Started MySQL via Docker, confirmed backend connectivity, kept H2 only for tests | Separate runtime DB from test DB to keep CI/local tests simple |
| 2026-08-20 | Cursor Agent | Add backend tests for all classes | Service, controller, security, repository, exception, entity, and application tests | Fixed Java 24/Byte Buddy Surefire config and corrected one repository assertion | Generated tests need a verification pass, especially across JVM/tooling versions |
| 2026-08-20 | Cursor Agent | Add frontend tests using Jest | Jest preset config plus service, guard, interceptor, and component specs | Chose Angular 19-compatible `jest-preset-angular` version and fixed a few mock/assertion failures | Match Jest preset versions to the Angular major version to avoid peer dependency conflicts |
| 2026-08-20 | Cursor Agent | Update README and AI usage documentation for the final state | Refreshed docs covering MySQL, roles, comments, filters, and test commands | Reviewed docs against the implemented code and removed outdated/duplicated sections | Docs drift quickly; update them after each major feature change |

## Manual Work Summary

The following tasks were primarily manual:

- changing the domain model from employee to transaction
- selecting enum values for `TransactionStatus` and `TransactionType`
- defining role rules (ADMIN modifies transactions; USER appends comments and exports)
- deciding append-only comment history instead of overwrite
- validating backend and frontend compile/test results
- debugging CORS, ports, and MySQL/Docker startup issues
- cleaning leftover employee naming from components and routes
- updating the final README and usage log to reflect the real implementation

## Current Verification Snapshot

- Backend: `mvn test` (JUnit/Mockito; H2 for tests)
- Frontend: `npm test` (Jest)
- Runtime database: MySQL 8
