
---
name: code-review
description: Review code changes for correctness, regressions, security, performance, maintainability and consistency with project architecture.
---

# Code Review

## Review Process

1. Inspect the complete Git diff.
2. Understand the purpose of each change.
3. Inspect related existing code.
4. Check tests and build results.
5. Look for regressions.

## Backend Review

Check:

- Incorrect dependency injection.
- Incorrect transaction boundaries.
- MongoDB query performance.
- Missing indexes.
- Null handling.
- API compatibility.
- Exception handling.
- Concurrency issues.
- Security vulnerabilities.

## Frontend Review

Check:

- Incorrect Observable handling.
- Memory leaks.
- Duplicate HTTP requests.
- Incorrect component lifecycle usage.
- Type safety.
- Missing error states.
- API contract mismatches.
- Accessibility regressions.

## Output Format

For every finding provide:

- Severity: Critical / High / Medium / Low.
- File and line.
- Problem description.
- Why it matters.
- Suggested correction.

Do not report speculative issues as confirmed bugs.

## Booking Project Cross-Module Review

For a frontend/API change, verify request shapes, response types, auth guards,
interceptor behavior, and HTTP error handling in both modules.

For a persistence change, verify MongoDB entity/repository compatibility,
Liquibase changelog coverage, seed-data compatibility, and backend tests.

For a build change, verify the Gradle task graph and whether npm/Angular output
paths still match `booking-frontend/build.gradle`.
