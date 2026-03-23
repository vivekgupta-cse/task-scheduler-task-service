# Task Service (Task Scheduler)

Brief
-----
The Task Service is a focused Spring Boot microservice that provides REST APIs to manage user tasks. It is designed to be deployed behind an API Gateway and to integrate with a separate Auth Service for authentication and token issuance. This repository contains the service implementation, domain logic, persistence layer and tests — it intentionally does not include gateway or auth server code.

Goals
-----
- Provide a secure, testable service for task CRUD operations.
- Apply domain-level input sanitization before persisting user-provided text.
- Validate incoming requests using tokens issued by the Auth Service (introspection or local dev fallback).
- Provide production-ready hygiene: actuator endpoints, Flyway migrations, structured logs, and unit/integration tests.

Repository contents (high level)
--------------------------------
- Application code: `src/main/java/com/taskscheduler/taskservice` (controllers, services, configuration, security)
- Flyway migrations: `src/main/resources/db/migration`
- Configuration & logging: `src/main/resources` (application.yaml, logback)
- Tests: `src/test` (unit + integration tests)
- Build: `build.gradle.kts`
- License: `LICENSE.txt` (Apache License 2.0)

Architecture (concise)
----------------------
This microservice is intended to run as part of a small ecosystem:

- API Gateway (external):
  - Terminates TLS, performs per-client rate limiting, validates tokens at the edge (recommended), injects `X-Request-Id` for correlation, and routes requests to downstream services.

- Auth Service (external):
  - Central token issuer and user management. Supports JWKS for signed JWTs and an introspection endpoint for opaque tokens.

- Task Service (this repo):
  - Business logic, persistence, sanitization, and resource-level authorization/validation.

Security model
--------------
- Token issuance: Auth Service (not in this repo). Do not issue tokens from Task Service in production.
- Token validation: Task Service supports two modes:
  1. Introspection (recommended when tokens are opaque): configure `jwt.introspect-uri` to call the Auth Service introspection endpoint.
  2. Local HMAC validation (development only): configure `jwt.secret`. For production, prefer signed JWTs + JWKS.
- The Task Service also enforces request correlation: the API Gateway MUST inject an `X-Request-Id` header. The Task Service rejects requests that do not include this header (HTTP 400) to guarantee end-to-end traceability.

Quick start (developer)
-----------------------
Prerequisites
 - Java (compatible JDK, configured by Gradle toolchain)
 - PostgreSQL (or configure your datasource to a reachable DB)

Build and run tests

```bash
./gradlew test
```

Run the application locally

```bash
# Start using the default profile
./gradlew bootRun

# Or build JAR and run
./gradlew bootJar
java -jar build/libs/*.jar
```

Configuration
-------------
Sensitive configuration (datasource creds, secrets) should be provided via environment variables or an externalized configuration file such as an `application-local.yaml` (a sample file exists under `src/main/resources`). Typical environment variables:

```bash
export SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/task_db"
export SPRING_DATASOURCE_USERNAME="your_username"
export SPRING_DATASOURCE_PASSWORD="your_password"
export SERVER_PORT=8086   # optional
```

To enable token introspection, set:

```yaml
# application-local.yaml or environment variables
jwt:
  introspect-uri: https://auth.example.com/oauth2/introspect
```

Database migrations
-------------------
Flyway SQL migrations are located in `src/main/resources/db/migration` and are applied automatically on startup when Flyway is enabled.

HTTP API (core endpoints)
-------------------------
Base path: `/api/tasks`

- GET /api/tasks
  - List tasks. Supports paging and optional filters (title, completed).

- GET /api/tasks/{id}
  - Retrieve a task by id.

- POST /api/tasks
  - Create a task. Request body is sanitized (title, description) before validation and persistence.

- PUT /api/tasks/{id}
  - Update a task. Request values are sanitized before being applied.

- DELETE /api/tasks/{id}
  - Soft-delete a task (marks deleted flag and timestamp).

Examples
--------
Create a task (JSON):

```bash
curl -X POST http://localhost:8086/api/tasks \
  -H "Authorization: Bearer <token>" \
  -H "X-Request-Id: <uuid>" \
  -H "Content-Type: application/json" \
  -d '{"title":"Buy groceries","description":"Milk, eggs"}'
```

Security & sanitization details
-------------------------------
- The `SanitizationService` strips dangerous HTML/JavaScript from user-provided text using OWASP AntiSamy. Sanitization is applied in `TaskService` before validation and persistence.
- The service validates tokens via `JwtService`. For production, configure the gateway and auth service to issue signed JWTs (RS256/ES256) and provide a JWKS endpoint for local verification by services. If you must use opaque tokens, configure `jwt.introspect-uri`.

Observability
-------------
- Actuator endpoints available when enabled: `/actuator/health`, `/actuator/info`, `/actuator/prometheus` (for Prometheus scraping).
- Structured logging (MDC) uses the `X-Request-Id` value for request correlation. Ensure the Gateway injects this header.

Testing
-------
- Run unit and integration tests with Gradle:

```bash
./gradlew test
```

- Generate code coverage report:

```bash
./gradlew jacocoTestReport
# then open build/reports/jacoco/test/html/index.html
```

Project layout (relevant paths)
------------------------------

```
src/main/java/com/taskscheduler/taskservice/   # controllers, services, config, security, repository
src/main/resources/                           # application.yaml, logback, db/migration
src/test/                                     # unit and integration tests
build.gradle.kts                               # Gradle build
LICENSE.txt                                    # Apache License 2.0
README.md                                      # this file
```

Contributing
------------
- Fork the repository, create a feature branch, run tests locally, and open a pull request. Keep changes small and well-tested.

Author & License
----------------
- Author: Vivek Gupta — gvivek206@gmail.com
- License: Apache License, Version 2.0, January 2004 (see `LICENSE.txt`)

Support & contact
-----------------
- For issues, feature requests and questions: open an issue in this repository.

Next improvements (optional)
---------------------------
- Add a health indicator for sanitization policy loading (so that deployments can fail-fast if AntiSamy policy is missing).
- Provide an optional Dockerfile and minimal `docker-compose` for local development in a separate infra repo.
- Replace custom JWT validation with Spring Security resource-server + JWKS (recommended for production).

***

If you want me to implement any of the optional improvements above, tell me which one to start with and I will update the codebase and tests accordingly.


