---
name: e2e-testing
description: Create and maintain full browser end-to-end flows in booking-atf using Groovy, Cucumber/Gherkin, Playwright, and Gradle.
---

# End-to-End Testing

## Scope and stack

- Use `booking-atf` for browser flows that exercise the Angular UI and Spring
  Boot API together. Keep component and service unit tests in their existing
  frontend/backend modules.
- Write step definitions in Groovy under
  `booking-atf/src/test/groovy`; keep feature files under
  `booking-atf/src/test/resources/features`.
- Use Cucumber-JVM with Gherkin, Playwright Java APIs from Groovy, and the
  existing JUnit Platform suite runner. Follow the versions and Gradle
  configuration in `booking-atf/build.gradle`.
- The module uses Java 21 and Groovy 4.0.29. Keep normal `test` separate from
  browser scenarios; run browser scenarios with `e2eTest`.

## Before writing a flow

1. Read the relevant feature files and step definitions in `booking-atf`.
2. Trace the behavior through the Angular route, component, service, and API
   endpoint. Read existing backend behavior and request/response contracts
   rather than guessing selectors or payloads.
3. Check authentication, roles, validation, and required database data for the
   scenario. Prefer existing accessible labels, roles, and names in the UI.
4. Keep changes scoped to the requested flow and reuse shared test setup where
   it already exists.

## Scenario and step design

- Describe observable user behavior in Gherkin. Keep scenarios independent
  and focused on one user journey; use `Given` for state, `When` for actions,
  and `Then` for outcomes.
- Assert meaningful UI and API outcomes, not implementation details. Use
  Playwright role/label locators and explicit navigation or locator waits.
  Avoid fixed sleeps, brittle CSS selectors, and assertions that only prove a
  click occurred.
- Make data deterministic and isolated. Generate unique account identifiers
  when registration requires them, and avoid depending on shared mutable seed
  records. Run against a dedicated test database: some current flows create
  persistent records and the application may not expose cleanup operations.
- Keep each scenario's browser context and API request context isolated.
  Create them in Cucumber hooks, and close/dispose resources in `@After`,
  including when a setup step fails.
- Do not print passwords, access tokens, or other sensitive values in scenario
  output. Surface request failures and assertion failures; do not silently
  retry or convert errors into passing outcomes.
- Keep step definitions readable and typed where useful. Avoid placing
  business logic or large helper abstractions in step methods.

## Environment and execution

- The frontend and backend must already be running. `booking-atf` does not
  start services, provision MongoDB, or apply Liquibase changes.
- Defaults are frontend `http://localhost:8085` and backend
  `http://localhost:8080`. Configure URLs with Gradle properties
  `atfFrontendUrl` / `atfBackendUrl` or environment variables
  `ATF_FRONTEND_URL` / `ATF_BACKEND_URL`.
- The frontend's configured API URL must point to the selected backend. For
  non-default origins, configure backend CORS to allow the frontend origin.
- Install Chromium when needed with:

  ```shell
  ./gradlew :booking-atf:installBrowsers
  ```

- Run the browser scenarios with:

  ```shell
  ./gradlew :booking-atf:e2eTest
  ```

- Verify Groovy compilation and the ordinary module build with:

  ```shell
  ./gradlew :booking-atf:build
  ```

  The ordinary `test` task intentionally excludes the Cucumber suite. A
  Gradle test dry run can verify discovery without executing browser actions,
  but it does not replace a live E2E run.

## Verification and reporting

- Run the smallest relevant build/test task after changes. Run the live
  `e2eTest` only when the target app, test database, and browser are available.
- Report whether the scenario was executed against the live app or only
  compiled/discovered. Do not describe a dry run as a passing end-to-end flow.
- Do not run database migrations or destructive test-data cleanup without
  explicit approval.
