
---
name: spring-boot-development
description: Spring Boot backend development including dependency injection, REST controllers, services, repositories, configuration, validation, transactions and exception handling.
---

# Spring Boot Development

## Architecture

Follow the architecture already established in the project.

Typical responsibilities:

- Controller: HTTP request handling.
- Service: business logic.
- Repository: data access.
- Configuration: application configuration and bean definitions.
- DTO: API request and response models.

Do not introduce additional architectural layers without a reason.

## Dependency Injection

- Prefer constructor injection.
- Reuse existing Spring beans.
- Do not instantiate Spring-managed components manually.
- Avoid circular dependencies.
- Do not introduce @Lazy to hide architectural problems.

## REST API

- Follow existing URL and HTTP method conventions.
- Use appropriate HTTP status codes.
- Keep API DTOs separate from MongoDB documents when the project does so.
- Preserve existing API contracts.
- Follow existing validation and error-response formats.

## Transactions

- Inspect the existing transaction configuration before changing transactional behavior.
- Understand the project's MongoDB transaction setup.
- Do not assume relational database transaction semantics.
- Avoid external side effects inside transactions unless the existing design explicitly supports them.

## Configuration

- Use existing configuration properties patterns.
- Do not hardcode credentials or environment-specific values.
- Preserve profile-specific configuration.

## Verification

- Test service logic independently where possible.
- Test controller behavior using the project's existing approach.
- Verify application context startup when configuration changes.

## Booking Backend Layout

- API entry point: `booking-backend/src/main/groovy/com/thekuzea/booking/AirBookingApplication.groovy`.
- Controllers delegate to interface implementations in `service/impl`.
- DTOs and ModelMapper-based mappers keep API contracts separate from MongoDB
  entities.
- JWT configuration and filters live under `config/jwt`.
- MongoDB transaction configuration and security rules live under `config`.
- Contract tests live in `src/contractTest/resources/contracts`.
- Use `./gradlew :booking-backend:test` and
  `./gradlew :booking-backend:contractTest` for verification.
