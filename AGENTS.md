# Project rules for Codex

## Collaboration and decisions

- The developer sets the scope and overall direction and makes final design decisions.
- When meaningful alternatives exist, proactively propose options, explain their
  trade-offs, and recommend an approach before implementing the agreed decision.

## Hexagonal architecture

- Use hexagonal architecture: domain, application ports and services, and adapters.
- Keep dependencies directed toward the application and domain.
- Keep business rules in the domain, independent of Spring, HTTP, and JPA.
- Define use-case interfaces and repository ports in the application layer.
- Controllers call inbound ports; persistence adapters implement outbound ports.
- Keep JPA entities inside the persistence adapter and API DTOs inside the web adapter.

## Test-driven development

- Use TDD for behavior changes: write a failing test, implement the smallest
  passing solution, then refactor while keeping tests green.
- Preserve existing calculator behavior and characterization tests.
- Assert literal expected results instead of repeating production calculations
  inside tests.

## Test structure

- Preserve the established test organization and naming conventions.
- Mark every test method with `// Arrange`, `// Act`, and `// Assert` comments.
- Keep unit tests independent of Spring and the database.
- End integration test class names and filenames with `IT` and use isolated
  PostgreSQL Testcontainers for persistence and HTTP tests.

## Git ownership

- Do not create commits or push changes. The developer handles commits and pushes.
- Leave changes in the working tree for review and preserve unrelated work.
- Review the diff, run relevant checks, and report the changes and verification
  results to the developer.
