# AI Chat Backend Refactor Plan

## Objective
Refactor the current backend into a clean, test-first, multi-user Ktor service with:

- clean architecture boundaries
- proper dependency injection
- modular package structure
- role-based auth (admin + user)
- persistent chat + vector memory
- production-ready security, logging, and rate limiting

## Execution Strategy

We will execute in small, test-driven slices. Each slice starts with failing tests, then implementation, then refactor.

## Target Architecture

### Layers

1. **presentation**
   - Ktor routes, request/response DTOs, auth guards, error mapping
2. **application**
   - use cases (register user, login, create session, send message, admin actions)
3. **domain**
   - entities, value objects, domain errors, repository interfaces
4. **infrastructure**
   - database adapters (Exposed), OpenAI adapter, JWT service, password service, rate limiter, config

### Dependency Rule

- `presentation` depends on `application`
- `application` depends on `domain`
- `infrastructure` implements interfaces from `domain`/`application`
- domain has no framework dependencies

## Proposed Package Structure

```text
src/main/kotlin/com/codeturtle/
  app/
    ApplicationModule.kt
    KoinModules.kt
  presentation/
    routing/
      AuthRoutes.kt
      AdminRoutes.kt
      ChatRoutes.kt
      HealthRoutes.kt
    dto/
      auth/
      admin/
      chat/
    mapper/
    error/
  application/
    usecase/
      auth/
      admin/
      chat/
    service/
  domain/
    model/
    repository/
    error/
  infrastructure/
    persistence/
      table/
      repository/
      DatabaseFactory.kt
    ai/
      OpenAiClient.kt
      EmbeddingStore.kt
    security/
      JwtTokenProvider.kt
      PasswordHasher.kt
    observability/
      LoggingConfig.kt
      RateLimitPlugin.kt
    config/
      AppConfig.kt
```

## Dependency Injection Plan

Use **Koin** as DI container.

### DI responsibilities

- app config singleton
- DB factory singleton
- repositories as singletons
- use cases as factories/singletons as appropriate
- OpenAI and security adapters as singletons
- route modules resolve dependencies from Koin

## TDD Plan (Test-First)

### Test layers

1. **Unit tests**
   - domain rules
   - use case behavior with mocked repositories
2. **Integration tests**
   - repository tests with H2/PostgreSQL test container profile
   - JWT/auth filter behavior
3. **API tests**
   - route-level tests per feature area

### Test file strategy

Replace single `ServerTest.kt` with feature-focused suites:

- `AuthRoutesTest.kt`
- `AdminRoutesTest.kt`
- `ChatRoutesTest.kt`
- `RateLimitTest.kt`
- `JwtAuthTest.kt`
- `UserRepositoryTest.kt`
- `ChatRepositoryTest.kt`
- `SendMessageUseCaseTest.kt`

## Migration Plan

### Phase 1 - Stabilize and Organize

- create package structure
- move current code into target layers without behavior changes
- split large route file into feature route files
- preserve current passing behavior

### Phase 2 - Introduce DI

- add Koin dependencies and module definitions
- remove manual object wiring from app entry
- inject services/use cases into routes

### Phase 3 - Expand Test Coverage

- add failing tests per feature
- implement/refactor until green
- remove legacy monolithic test file

### Phase 4 - Harden Security and Validation

- centralized request validation
- auth/role policy tests
- stricter error contract and status mapping

### Phase 5 - Vector Memory Retrieval

- store embeddings in persistent storage
- add retrieval use case (top-k relevant memory)
- include retrieval context in chat completion flow

### Phase 6 - Production Readiness

- pagination and filtering for admin endpoints
- structured logging fields (request id, user id, path, latency)
- migration scripts and environment profiles

## Acceptance Criteria

- no god files (routes/services split by feature)
- dependency flow respects clean architecture
- DI container manages object graph
- each API area has dedicated tests
- chat, auth, admin, and memory persistence all covered by tests
- CI command `./gradlew test` passes

## Delivery Workflow

For each phase:

1. define test cases
2. commit failing tests
3. implement minimal code
4. refactor
5. run tests and document progress

## First Implementation Slice (next coding step)

1. introduce package folders and move route code into feature files
2. add Koin and wire app module
3. split `ServerTest.kt` into `AuthRoutesTest.kt` and `ChatRoutesTest.kt`
4. keep behavior stable and ensure tests pass

