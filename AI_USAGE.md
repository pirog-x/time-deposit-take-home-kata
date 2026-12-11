# AI-assisted development

## Tools and agent setup

I used OpenAI Codex to discuss implementation options and trade-offs, implement
agreed decisions, prepare test scenarios and fixtures, and verify the Kotlin
solution. One agent worked with me throughout the implementation, inspecting the
repository, editing files, and running Maven and Docker commands. I defined the
scope, directed architectural decisions, and reviewed the changes.

| Item | Use |
| --- | --- |
| OpenAI Codex | Design options and trade-offs, implementation, TDD support, test-data generation, code review, and verification. |
| GPT-6 model family | Model behind the Codex session; the exact variant and reasoning settings were not recorded. |
| Maven and ktlint | Build verification and consistent Kotlin formatting. |
| Docker and PostgreSQL Testcontainers | Local database startup and isolated persistence/HTTP integration tests. |
| PostgreSQL MCP server | Added to the Codex setup so the agent can query and inspect the local PostgreSQL database. |
| OpenAPI Generator and Swagger UI | Generate the API interface and DTOs from the maintained contract and expose interactive documentation. |

The project instructions for future Codex work are in [AGENTS.md](AGENTS.md).
Domain and implementation assumptions are recorded in
[ASSUMPTIONS.md](ASSUMPTIONS.md).

## Requirements, scope, and implementation

The work was developed through small iterations rather than one request for a
complete application. Requirements and architecture discussions covered domain
boundaries, application ports, API contracts, and persistence responsibilities.
Scope was refined as each piece
was reviewed: calculation rules, application services, persistence, the update
endpoint, and finally the retrieval endpoint.

I asked the agent to follow the project's naming, method ordering, test structure,
and comment style.

The agreed development practices are:

- Ask concrete questions about unclear requirements and acceptance criteria.
- Discuss the task's boundaries and appropriate level of complexity before
  implementing it. Reuse decisions already made in the conversation.
- Keep changes small enough to understand and review independently.
- When meaningful alternatives exist, ask AI to propose options, explain their
  trade-offs, and recommend an approach. I set the overall direction and make the
  final design decisions.
- Use AI to implement agreed decisions, generate test cases and test data,
  support TDD, and review changes. I retain ownership of final review.
- Review file changes and the diff before committing, and use small commits for
  individual logical changes. The developer controlled commits; the agent did
  not commit or push changes during this session.
- Use TDD for new behavior: a failing test, the smallest passing implementation,
  then refactoring. Preserve the existing characterization tests during changes
  to the calculator.

Development followed strict TDD for new behavior: write a failing test, implement
the smallest change that passes it, then refactor while keeping the tests green.
Before refactoring existing behavior, run the relevant characterization tests and
preserve their expected results. This workflow is also required by
[AGENTS.md](AGENTS.md).

## What was AI-assisted

Codex implemented and reviewed changes to interest strategies, application ports
and services, JPA adapters and mappers, Flyway migrations, the OpenAPI contract,
controllers, Docker Compose configuration, build setup, and tests under my direction.
It generated SQL seed data and test fixtures covering plan eligibility boundaries,
withdrawal grouping, nullable dates, and persisted calculation results.

My requests shaped the implementation, including:

- Keeping age eligibility in the interest abstraction and preserving calculator
  results, rounding, and interest application dates.
- Keeping the calculator in its original package for potential existing callers.
- Using the existing hexagonal package structure and constructor-injected ports.
- Implementing the update and retrieval flows in separate increments.
- Preparing deterministic test data for plan boundaries and persistence scenarios.
- Generating API interfaces and DTOs from OpenAPI and keeping descriptions concise.
- Naming integration tests with an `IT` suffix and marking every test with
  Arrange, Act, and Assert comments.
- Running ktlint as part of every `mvn clean install`.

Validation included unit tests, real HTTP requests against a Spring Boot server
with PostgreSQL Testcontainers, checks of persisted balances and dates, Swagger UI
and contract availability, and complete `mvn clean install` builds. Application
startup was also checked separately against PostgreSQL started with Docker Compose.

## Cost and usage

Cost was not tracked separately for this exercise. The agent did not have access
to account billing, subscription charges, project-specific API spend, or token
totals, so no numerical cost or token estimate is claimed.

## Continuing the workflow

Open the repository in Codex and use [AGENTS.md](AGENTS.md) as the project working
agreement. From `kotlin/`, use `mvn test` for unit tests and `mvn clean install` for
the complete formatting, generation, unit-test, and integration-test workflow.
Docker must be running for integration tests.
