# AI-Chat-bot

Backend service for an **OpenAI-powered chat application for users**.

This repository contains the backend for a chat product that is being built with Kotlin and Ktor. The long-term goal is to provide a secure, test-driven, production-ready backend where users can authenticate, send chat messages, store conversation history, and later interact with OpenAI-powered features such as contextual responses and memory retrieval.

## What this project is about

- User authentication with JWT
- Chat message submission and history retrieval
- Admin-only user management endpoints
- Strong request validation and structured error responses
- Test-first development with coverage reporting

At the moment, the project is in the backend-foundation stage:

- core auth, chat, and admin flows are implemented
- request validation and defensive input handling are in place
- tests cover the main feature slices
- AI completion and vector memory are planned next and are not yet active runtime features

## Tech stack

- Kotlin
- Ktor
- Koin
- JWT
- kotlinx.serialization
- PostgreSQL driver
- H2 for test/dev scaffolding
- JaCoCo for coverage reporting

## Project structure

The codebase follows a clean-architecture-style layout under `src/main/kotlin/com/codeturtle/`:

```text
app/
presentation/
  plugins/
  routing/
  dto/
application/
  usecase/
  service/
domain/
  model/
  repository/
infrastructure/
  database/
  repository/
  security/
```

This separation helps keep HTTP handling, business rules, domain models, and infrastructure concerns isolated.

## Current capabilities

### Authentication
- Register user
- Login user
- JWT issuance
- Validation for missing or invalid credentials

### Chat
- Auth-protected send-message endpoint
- Auth-protected chat history endpoint
- Validation for missing or malformed user input

### Admin
- Admin-only user listing
- Admin-only user deletion
- Role-based access checks

### Quality / Safety
- TDD-based test suite
- Coverage reporting via JaCoCo
- Structured error responses for invalid input and missing resources

## Current API surface

The backend currently exposes the following kinds of routes:

### Utility
- `GET /`
- `GET /json/kotlinx-serialization`

### Auth
- `POST /auth/register`
- `POST /auth/login`

### Chat
- `POST /chat/{userId?}`
- `GET /chat/history`
- `GET /chat/{userId}/history`

### Admin
- `GET /admin/users`
- `DELETE /admin/users/{id}`

## Input validation behavior

All user-facing input is handled defensively.

- Missing or blank required values return `400 Bad Request`
- Malformed payloads return structured error responses
- Invalid credentials return `401`
- Unauthorized admin access returns `403`
- Missing records return `404` where appropriate

Example error shape:

```json
{
  "message": "Missing userId"
}
```

## Current state of persistence and AI

- Some currently implemented feature flows still use in-memory repository behavior for the active slice logic.
- Database bootstrap exists and will be expanded in later phases.
- OpenAI completion and vector-memory features are planned but not yet integrated into the runtime chat flow.

## Running the project

Use the Gradle wrapper from the project root.

### Windows PowerShell

```powershell
.\gradlew.bat run
```

### Build

```powershell
.\gradlew.bat build
```

## Testing and coverage

Run the full test suite:

```powershell
.\gradlew.bat test
```

Generate coverage report:

```powershell
.\gradlew.bat test jacocoTestReport
```

Coverage report output:

- HTML: `build/reports/jacoco/test/html/index.html`
- XML: `build/reports/jacoco/test/jacocoTestReport.xml`

## Development approach

- Test-driven development first
- Add new dependencies through `gradle/libs.versions.toml`
- Validate all request inputs before business logic execution
- Keep feature work aligned with the chat-backend goal of the project

## Current test coverage areas

- Auth routes and auth use cases
- Chat routes and chat use cases
- Admin routes
- JWT behavior
- Rate limiting
- In-memory repository behavior

## Notes

- This repository is no longer a starter-template project; it is being actively shaped into a chat backend.
- Some implementation details still reflect incremental phase-based development and will continue to be refined.

## Next planned work

- JWT hardening via environment-backed config
- Centralized `StatusPages` exception mapping
- Reusable role-guard middleware
- OpenAI integration
- Vector memory retrieval
- production readiness improvements

