
---
name: mongodb-development
description: MongoDB document modeling, Spring Data MongoDB repositories, queries, indexes, aggregation pipelines, updates and schema evolution.
---

# MongoDB Development

## Before Changes

1. Inspect existing document classes.
2. Inspect repository interfaces and custom queries.
3. Identify collection names and document relationships.
4. Check existing indexes.
5. Inspect sample data or fixtures when available.

## Document Modeling

- Prefer document structures that match actual access patterns.
- Avoid introducing references when embedding is more appropriate.
- Avoid embedding unbounded collections.
- Consider document growth and MongoDB document size limits.
- Preserve existing field names and BSON types.
- Be careful with null, missing fields and default values.

## Queries

- Prefer targeted queries.
- Avoid loading entire collections unnecessarily.
- Check whether the query can use an existing index.
- Avoid unnecessary $lookup operations.
- Use projections when only a subset of fields is needed.

## Indexes

- Inspect existing indexes before creating new ones.
- Consider query filters, sorting and compound index field order.
- Avoid duplicate indexes.
- Consider the write overhead of additional indexes.
- Never remove production indexes without approval.

## Updates

- Understand the difference between replacing a document and updating selected fields.
- Avoid accidental overwriting of unrelated fields.
- Consider concurrent updates.
- Preserve backward compatibility with existing documents.

## Aggregation

- Inspect existing aggregation pipelines before modifying them.
- Verify stage ordering and field types.
- Consider the performance implications of $lookup, $unwind and $group.

## Verification

- Test repository queries.
- Cover missing fields, null values and unexpected document structures.
- Use the project's existing MongoDB test infrastructure.
