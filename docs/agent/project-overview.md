# Project Exploration Report

## Verified facts

- Gradle is a multi-project build containing database, backend, frontend,
  browser-test, and performance-test modules.
- Gradle Wrapper is 8.14.8 and the Java toolchain for application modules is
  Java 21.
- The backend is Spring Boot 3.5.7 with Groovy, Spring Security, Spring Data
  MongoDB, Resilience4j, and JJWT.
- The backend entry point is
  `booking-backend/src/main/groovy/com/thekuzea/booking/AirBookingApplication.groovy`.
- Backend feature packages contain controllers, services, repositories,
  entities, DTOs, mappers, exceptions, and feature tests.
- MongoDB collections are `profiles`, `locations`, `planes`, and `trips`.
- Trips embed passenger seats and reference their plane with an object ID.
- Liquibase JSON changelogs seed European locations and an initial admin profile.
- The frontend is Angular 22.3 with NgModules, Angular Material, Bootstrap,
  RxJS, route guards, and an HTTP bearer-token interceptor.
- The frontend routes include login, registration, trip search/list, trip
  creation, plane creation, and admin profile management.
- The browser test module uses Cucumber and Playwright. Its regular `test`
  task excludes the Cucumber runner and `e2eTest` includes it.
- The performance module uses Gatling's Java DSL and compiles independently
  from backend startup.

## Module dependencies

- `booking-backend` is a standalone Spring Boot API module.
- `booking-db` has its own Liquibase runtime and applies the same MongoDB
  database outside Spring Boot startup.
- `booking-frontend` uses Gradle's Node plugin to install Node 22.22.3, build
  Angular, and package `dist/browser` into Spring static resources.
- `booking-atf` and `booking-ptf` are independent verification modules and do
  not start or migrate the application services.

## Reasonable assumptions

- The primary local workflow is MongoDB, backend, frontend, and optionally the
  database Liquibase update.
- The MongoDB database is separate from the Spring Boot process and must be
  available before application startup.
- The seeded admin profile is intended for local/test access; deployments
  should replace or remove development credentials as appropriate.

## Unknown information

- Production hosting, deployment, TLS, secrets management, and MongoDB
  operational configuration are not represented in the repository.
- The password for the existing seeded BCrypt hash is not documented by source
  files.
- There is no repository-wide CI workflow with additional environment-specific
  build requirements in the checked-out files.
