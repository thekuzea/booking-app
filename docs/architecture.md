# Architecture

## System overview

Air Booking is a three-part application build with separate data, API, and
browser modules:

```text
Angular browser client
        |
        | HTTP + bearer JWT
        v
Spring Boot REST API
        |
        | Spring Data MongoDB
        v
MongoDB (replica set)
```

`booking-db` applies Liquibase MongoDB changesets and seed data independently
of application startup.

## Module map

| Module | Contents |
| --- | --- |
| `booking-backend` | Spring Boot application, REST controllers, application services, MongoDB repositories, JWT security, DTOs, mappers, and unit/contract tests. |
| `booking-db` | Liquibase MongoDB changelogs and seed documents. |
| `booking-frontend` | Angular 22 browser application and static-resource packaging. |
| `booking-atf` | Playwright/Cucumber browser end-to-end tests. |
| `booking-ptf` | Gatling Java DSL performance scenarios. |

## Backend layering

The backend is organized by feature (`location`, `plane`, `trip`, and `user`):

```text
Controller -> Service interface -> Service implementation -> Repository
     |                                  |
     +--- DTO / validation / mapping <-- MongoDB document
```

- Controllers own HTTP routes and authorization annotations.
- Services implement registration, authentication, inventory, search, booking,
  and role-management rules.
- Repositories provide Spring Data access and custom trip search logic.
- DTOs and ModelMapper mappers keep API data separate from MongoDB documents.
- `BookingAppExceptionHandler` converts application and validation failures
  into structured API errors.

Cross-feature trip operations use small lookup ports and adapters so trip
services do not depend directly on unrelated service implementations.

## Persistence model

The MongoDB collections and relationships are:

| Collection | Model | Notes |
| --- | --- | --- |
| `profiles` | `Profile` | Username is the document ID; password is BCrypt-encoded. |
| `locations` | `Location` | Country, city, and IANA timezone. |
| `planes` | `Plane` | Name plus row and column layout. |
| `trips` | `Trip` | Route, timestamps, class, plane ID, and embedded passenger seats. |

Creating a trip initializes passenger seats from the plane's layout. Booking
mutates an embedded seat and optionally records a profile username. MongoDB
transactions are enabled by configuration; a replica set is required for
transactional operation.

## Security

- `/profiles/registration` and `/tokens/generate-token` are public.
- Every other route requires a JWT-bearing authenticated request.
- Spring method security protects admin operations with `ROLE_ADMIN`.
- BCrypt is used for passwords.
- JWT claims contain the username and role and expire after five hours.
- The JWT filter is stateless and reads `Authorization: Bearer <token>`.
- Resilience4j rate limiters are applied to API route groups.

The backend currently permits CORS for `http://localhost:8085`. Non-default
frontend origins require matching CORS configuration and frontend API settings.

## Frontend

The Angular client uses an NgModule application structure:

- `app.routing.ts` defines public, authenticated, and admin routes.
- Shared services perform HTTP calls and expose API models.
- `app.interceptor.ts` attaches the bearer token.
- Auth and admin guards enforce browser navigation behavior.
- Route protection is a usability layer; backend authorization remains the
  source of truth.

The development API URL is `http://localhost:8080` in
`booking-frontend/client/src/environments/environment.ts`. Production builds
replace environment values through the Angular configuration.

## Test structure

| Area | Framework | Location |
| --- | --- | --- |
| Backend unit tests | JUnit 5 / Groovy | `booking-backend/src/test` |
| Backend API contracts | Spring Cloud Contract | `booking-backend/src/contractTest/resources/contracts` |
| Frontend unit tests | Vitest/Jasmine/Karma-era Angular setup | `booking-frontend/client/src/**/*.spec.ts` |
| Browser flows | Cucumber, JUnit Platform, Playwright | `booking-atf` |
| Performance | Gatling Java DSL | `booking-ptf/src/gatling/java` |
