---
name: liquibase-mongodb-development
description: MongoDB Liquibase changelogs, JSON changesets, seed data and safe database updates for the booking-db module.
---

# Liquibase MongoDB Development

## Before Changes

1. Inspect `booking-db/src/main/resources/db/changelog.json`.
2. Inspect existing changesets under
   `booking-db/src/main/resources/db/changelog`.
3. Confirm the target MongoDB database and replica-set configuration.
4. Inspect backend document classes that consume seeded or persisted data.

## Changesets

- Preserve Liquibase changeSet IDs and keep them unique.
- Use the project's JSON changeset format.
- Prefer additive collection/document changes for backward compatibility.
- Keep seed values and field names aligned with backend entities and mappers.
- Do not include credentials or secrets in source changesets.
- Add a changeSet for a migration rather than rewriting an applied changeSet.

## Verification

- Inspect the resolved Liquibase URL before running updates.
- Use `./gradlew :booking-db:update` only when the target database is intended.
- Review MongoDB document output and backend tests after a seed or schema change.
