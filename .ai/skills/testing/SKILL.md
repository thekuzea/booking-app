
---
name: testing
description: Backend and frontend testing strategy, unit tests, integration tests, mocks, test fixtures and regression testing.
---

# Testing

## General Rules

- Tests must verify behavior, not implementation details.
- Prefer deterministic tests.
- Avoid unnecessary mocks.
- Reuse existing fixtures and test utilities.
- Never remove a failing test just to get a green build.

## Backend

- Inspect existing test framework and conventions.
- Test business logic independently.
- Use mocks only for appropriate external dependencies.
- Use integration tests for persistence and Spring configuration.
- Test MongoDB queries against the project's test infrastructure.
- Cover edge cases and invalid input.

## Frontend

- Follow existing Angular testing conventions.
- Test component behavior and user interactions.
- Mock HTTP requests using existing testing utilities.
- Test loading, success and error states.
- Avoid tests that depend on implementation-specific details.

## Test Execution

1. Run the smallest relevant test.
2. Fix implementation issues.
3. Run related module tests.
4. Run broader tests when practical.
5. Report tests that could not be executed.

## Booking Project Commands

- Backend unit tests: `./gradlew :booking-backend:test`.
- Backend contract tests: `./gradlew :booking-backend:contractTest`.
- Frontend tests: from `booking-frontend/client`, `npm test -- --watch=false`.
- Frontend production build: from `booking-frontend/client`, `npm run build`.
- Combined Angular packaging: `./gradlew :booking-frontend:buildAngular`.

When a change crosses module boundaries, run the smallest relevant backend and
frontend checks and then the broader module build when practical.
