# Time Deposit Service

Kotlin / Spring Boot service with PostgreSQL: retrieve deposits with withdrawal
history and apply one month of interest.

[Assignment](../README.md) · [Assumptions](../ASSUMPTIONS.md) ·
[Development rules](../AGENTS.md) · [AI usage](../AI_USAGE.md)

## Run locally

Requires JDK 17+, Maven 3.9+, and Docker with Compose. Run commands from `kotlin/`.

```sh
docker compose up -d --wait
mvn spring-boot:run
```

The application runs on port `8080`; PostgreSQL uses `5432`. Flyway creates the
schema and seeds sample data on first startup; Hibernate validates the schema.

- [Swagger UI](http://localhost:8080/swagger-ui.html)
- [OpenAPI contract](http://localhost:8080/openapi.yaml)

Stop the application with `Ctrl+C` and the database with `docker compose down`.
The database volume is retained.

## Health check

Spring Boot Actuator reports service health, including the PostgreSQL connection.

```sh
curl -i http://localhost:8080/actuator/health
```

A healthy service returns `200 OK` with `{"status":"UP"}`. The health check is
an operational endpoint and does not count toward the two business endpoints.

## API

| Method | Path | Result |
| --- | --- | --- |
| `GET` | `/time-deposits` | `200 OK`, deposits with withdrawal history. |
| `POST` | `/time-deposits/balances` | Applies interest; `204 No Content`. |

In Swagger UI, expand an operation, click **Try it out**, then **Execute**.
For POST, optionally set `asOfDate` (`YYYY-MM-DD`); it defaults to today.

```sh
curl http://localhost:8080/time-deposits
curl -i -X POST 'http://localhost:8080/time-deposits/balances?asOfDate=2026-12-10'
```

Seed data covers eligibility boundaries on `2026-12-10`. Each POST applies another
month of interest, even for the same date. Withdrawals are history and do not
change the calculation.

## Build and checks

| Command | Purpose |
| --- | --- |
| `mvn test` | Unit tests and formatting check. |
| `mvn verify` | Unit and integration tests; requires Docker. |
| `mvn clean install` | Clean build, API generation, all tests, and JAR installation. |
| `mvn ktlint:format` | Apply formatting fixes. |

Integration tests use isolated PostgreSQL Testcontainers; Compose is not required.
ktlint runs automatically during Maven's `validate` phase.

Run the built JAR with the database running:

```sh
java -jar target/time-deposit-kata-kotlin-1.0-SNAPSHOT.jar
```

## Configuration

Defaults match [docker-compose.yml](docker-compose.yml): database, username, and
password are `timedeposits`; port is `5432`. Export `DB_NAME`, `DB_USERNAME`,
`DB_PASSWORD`, or `DB_PORT` to override them. `DB_URL` overrides the application's
complete JDBC URL. See [application.yml](src/main/resources/application.yml).

## Structure

Hexagonal architecture: domain models and interest rules, application use cases
and repository ports, HTTP and JPA adapters. Application services define
transaction boundaries. `TimeDeposit` and `TimeDepositCalculator` retain their
original `org.ikigaidigital` package for compatibility.

For API changes, edit [openapi.yaml](src/main/resources/static/openapi.yaml) and run
`mvn generate-sources`. Generated interfaces and DTOs live under `target/`.
Database schema and seed data live in [Flyway migrations](src/main/resources/db/migration).
