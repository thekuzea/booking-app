
---
name: gradle-build
description: Gradle project structure, dependency management, plugins, build tasks, multi-module builds and troubleshooting.
---

# Gradle Build

## Before Changes

1. Inspect settings.gradle or settings.gradle.kts.
2. Inspect build.gradle or build.gradle.kts.
3. Identify Gradle Wrapper version.
4. Identify applied plugins.
5. Identify project modules.
6. Inspect dependency configurations.

## Dependency Management

- Use existing dependency versions and conventions.
- Check whether dependencies are centrally managed.
- Avoid adding duplicate dependencies.
- Do not upgrade framework versions without explicit justification.
- Prefer existing plugins and build conventions.

## Build Execution

- Use ./gradlew instead of a locally installed Gradle.
- Identify the correct module before executing tasks.
- Prefer targeted tasks.

Examples:

- ./gradlew tasks
- ./gradlew build
- ./gradlew test
- ./gradlew :module-name:test

Do not assume every project has identical task names.

## Booking Project Modules

- `:booking-backend`: Spring Boot API, unit tests, and contract tests.
- `:booking-db`: Liquibase MongoDB changelogs. Its build depends on an update,
  so inspect the configured Liquibase URI before running module builds.
- `:booking-frontend`: Gradle/Node integration that installs npm dependencies,
  builds Angular, and packages `dist/browser` into Spring resources.

Common targeted commands:

- `./gradlew :booking-backend:test`
- `./gradlew :booking-backend:contractTest`
- `./gradlew :booking-db:update`
- `./gradlew :booking-frontend:buildAngular`

## Build Changes

- Preserve existing plugin configuration.
- Avoid unnecessary changes to repositories.
- Do not modify Gradle Wrapper files unless required.
- Explain why a build configuration change is necessary.

## Verification

- Run the affected module's tests.
- Run compilation.
- Check dependency resolution.
- Report build failures separately from test failures.
