
---
name: project-exploration
description: Explore an unfamiliar codebase, identify modules, dependencies, architecture, application entry points, component relationships and testing infrastructure.
---

# Project Exploration

## Objective

Understand the existing project without modifying source code.

## Module Map

Identify the part of the three-module Gradle build that owns the change:

- `booking-backend`: Spring Boot/Groovy API and tests.
- `booking-db`: Liquibase MongoDB changelogs and seed data.
- `booking-frontend`: Angular UI and Gradle/npm packaging.

Inspect `settings.gradle` and module build files before drawing module
dependencies. The frontend is packaged as static resources by
`booking-frontend` and communicates with the backend over the API base URL.

## Backend Exploration

Identify:

- Gradle modules.
- Spring Boot application entry points.
- Controllers.
- Services.
- Repositories.
- MongoDB document classes.
- Configuration classes.
- External integrations.
- Exception handling.
- Tests.

## Frontend Exploration

Identify:

- Angular application entry points.
- Components.
- Services.
- Routing.
- Guards.
- Interceptors.
- Models and interfaces.
- State management.
- UI libraries.
- Tests.

## Architecture Analysis

Determine:

- How frontend communicates with backend.
- How backend components depend on each other.
- Where business logic resides.
- How persistence is organized.
- How errors are propagated.
- How authentication and authorization work.

## Output

Save findings under docs/agent/.

Separate:

- Verified facts.
- Reasonable assumptions.
- Unknown information.

Do not modify application source code during exploration.
