# Backup Unit Test Results

These tests are retained as fast, Docker-independent backup coverage while Docker Desktop approval and installation are pending.

## Backend — JUnit 5

- Location: `code/claims-service/src/test/java`
- Runtime: Eclipse Temurin JDK 21
- Command: `mvn test`
- Result: **31 passed, 0 failures, 0 errors**

Test classes:

1. `com.example.demo.domain.claim.ClaimTest` — 4 tests
2. `com.example.demo.domain.claim.ClaimStatusTest` — 25 parameterized transition cases
3. `com.example.demo.application.usecases.GetClaimUseCaseTest` — 2 tests

## Frontend — Vitest

- Location: `code/demo-app-ui/src/features/claims/schemas/claim-schemas.test.ts`
- Command: `npm test -- --run src/features/claims/schemas/claim-schemas.test.ts`
- Result: **7 passed, 0 failures**

## Playwright — standalone coverage

The external UI/API suite is retained under `../../qa-playwright`. It requires the Docker Compose application stack to be running.

## Fresh verification — December 4, 2026

- JUnit: 31 tests passed, 0 failures, 0 errors.
- Vitest: 7 tests passed, 0 failures.
