
---
name: angular-development
description: Angular frontend development including components, services, dependency injection, routing, forms, RxJS, HTTP communication and testing.
---

# Angular Development

## Before Coding

1. Inspect package.json.
2. Identify Angular version.
3. Inspect angular.json and tsconfig files.
4. Identify existing component architecture.
5. Inspect routing and state-management conventions.
6. Check existing UI component libraries.

## Components

- Follow existing component organization.
- Reuse existing components.
- Keep components focused.
- Avoid unnecessary component nesting.
- Keep business logic out of templates.
- Follow the project's standalone or NgModule approach.
- Follow existing change detection conventions.

## Services

- Use Angular dependency injection.
- Keep HTTP communication in services.
- Reuse existing services.
- Avoid duplicating API calls.
- Follow existing error-handling conventions.

## TypeScript

- Respect strict TypeScript settings.
- Avoid unnecessary any.
- Prefer explicit interfaces for API contracts.
- Handle null and undefined explicitly.
- Avoid unsafe type assertions.

## RxJS

- Follow existing Observable patterns.
- Avoid nested subscriptions.
- Unsubscribe where required.
- Use async pipe where appropriate.
- Be careful with switchMap, mergeMap, concatMap and exhaustMap.
- Avoid accidental duplicate HTTP requests.

## Forms

- Follow existing reactive or template-driven forms conventions.
- Reuse existing validators.
- Implement proper validation feedback.
- Do not duplicate validation rules unnecessarily.

## Routing

- Preserve existing route structure.
- Follow lazy-loading conventions.
- Check route guards before modifying protected routes.

## Verification

- Run the existing lint task.
- Run relevant frontend tests.
- Run the production build when practical.

## Booking Frontend Layout

- Work in `booking-frontend/client/src/app`.
- Angular routing is declared in `app.routing.ts`.
- Application providers and module declarations are in `app.module.ts`.
- Shared API contracts, services, guards, validators, and utilities live under
  `src/app/shared`.
- Feature areas include authentication, planes/trips, trip search, trip
  booking, and admin profile management.
- The API base URL comes from `src/environments/environment*.ts`.
- Preserve the HTTP interceptor that attaches JWT bearer tokens.
- The Angular build is packaged by `booking-frontend/build.gradle`.
