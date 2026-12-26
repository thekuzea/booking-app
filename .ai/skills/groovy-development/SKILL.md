
---
name: groovy-development
description: Groovy language development conventions, syntax, object-oriented programming, collections, closures, and interoperability with Java. Use when creating or modifying Groovy source files.
---

# Groovy Development

## Before Coding

1. Inspect the Groovy version used by the project.
2. Inspect nearby Groovy classes.
3. Follow existing coding conventions.
4. Check whether the project uses Groovy-specific compiler settings.

## Language Conventions

- Prefer readable and maintainable Groovy code.
- Follow the project's existing use of static and dynamic typing.
- Use @CompileStatic where the project convention requires it.
- Avoid unnecessary metaprogramming.
- Avoid excessive use of closures when a simple method is clearer.
- Be careful with Groovy truthiness and null handling.
- Understand the difference between == and Java's identity comparison.
- Pay attention to collection behavior and implicit type conversions.

## Java Interoperability

- Check Java method signatures before calling Java APIs.
- Respect Java nullability and generic types.
- Avoid relying on implicit conversions when they reduce readability.
- Preserve compatibility with existing Java libraries.

## Error Handling

- Do not swallow exceptions.
- Follow existing exception-handling conventions.
- Prefer specific exception types over generic Exception.

## Verification

- Compile the affected module.
- Run relevant unit tests.
- Check for unintended changes to Java/Groovy interoperability.

## Booking Project Conventions

- Backend source is under `booking-backend/src/main/groovy`.
- Database changelogs in `booking-db` use JSON and Gradle configuration, but are
  not application Groovy source.
- Inspect neighboring services and tests before introducing static typing,
  closures, or collection transformations.
