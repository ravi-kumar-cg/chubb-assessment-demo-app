# QA Assessment — Test Strategy

## Scope and application understanding

The application is a three-tier claims platform:

- Next.js UI on port 3001
- Spring Boot BFF on port 8090
- Spring Boot Claims Service on port 8080
- Keycloak for identity and roles
- PostgreSQL, Redis, Kafka, WebSocket, and optional Debezium CDC

A claim moves through UI validation, BFF/API routing, domain construction, persistence, cache updates, Kafka/WebSocket notification, and optional CDC. The main business trust boundary is the Claims Service: UI and BFF validation must not be the only protection.

## Highest-risk areas

1. **Claim lifecycle and domain validation** — affects claim integrity and data quality. Tested independently of the UI.
2. **Authorization and ownership** — claimant/admin separation is security-critical. Direct API access must enforce the same rules as the UI.
3. **Status transitions** — invalid transitions could corrupt workflow state or produce incorrect notifications.
4. **Dashboard caching** — stale statistics can mislead administrators. Create/status operations must invalidate the cache.
5. **Messaging and realtime delivery** — an incorrect envelope or targeting can leak events or show false status updates.
6. **Multi-layer data conversion** — claim amounts, IDs, dates, and statuses cross UI, BFF, domain, database, and Kafka boundaries.

## Selected coverage

### Playwright UI tests

- Valid and invalid claimant/admin login.
- Protected-route redirect for unauthenticated users.
- Claim wizard boundary validation and successful three-step submission.

### Playwright API integration tests

- Invalid and valid authentication.
- Claimant access to admin endpoints is forbidden.
- Claim submission boundaries: future date, amount limits, and description length.
- Claim ownership and claimant claim listing.
- Complete 25-pair status transition matrix through the admin API.
- Dashboard API access for authenticated admin users.

These scenarios run externally against the Docker Compose stack. They cover user-visible behavior and the BFF/Claims integration, rather than in-process Java implementation details.

## Defects found and addressed

- **CDC test utility mismatch:** the mock event used `after.id`, but the BFF and real Debezium payload use `after.claim_id`. It could not target the real claim. The mock was corrected.
- **Invalid CDC status values:** the test request allowed `PENDING`, which is not a domain status, and omitted `UNDER_REVIEW` and `CLOSED`. The contract was corrected.
- **Dashboard stale cache:** claim creation/status updates populated or changed data without evicting `dashboard:stats`; the cache could remain stale for up to five minutes. Eviction was added after successful writes.

## Deliberately excluded in this sprint

- Exhaustive component/page coverage.
- Full Debezium/CDC infrastructure execution.
- Load/performance testing.
- Visual regression testing.
- Mutation testing.
- Complete Testcontainers/PostgreSQL/Kafka suite.

These are lower-value first steps than validating the core lifecycle and authorization rules within the sprint.

## Next priority

1. Extend the Playwright suite with admin claim-management UI journeys.
2. Add realtime/WebSocket assertions for claim status updates.
3. Add CDC create/update payload assertions for direct and Debezium modes.
4. Add contract validation against the BFF OpenAPI specification.
5. Add load tests for claim creation and dashboard reads.

## Run instructions

```bash
cd demo-app
./start-infra.sh
./start-app.sh

cd ../qa-playwright
npm install
npx playwright install chromium
npm test
```

UI and API suites can be run separately:

```bash
npm run test:ui
npm run test:api
npm run report
```

## Validation performed

- Playwright project dependencies installed with zero npm vulnerabilities.
- Playwright TypeScript compilation passed with `npx tsc --noEmit`.
- Runtime execution requires the Docker Compose application stack to be running.
