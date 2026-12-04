# AI Working Journal

## Accepted

- Used the repository README and source structure to identify the UI, BFF, Claims Service, database, Redis, Kafka, and optional Debezium boundaries.
- Used domain classes and the status enum as the first unit-test target because they are deterministic and security/business-critical.
- Used Vitest for UI validation rules and JUnit for backend rules.
- Recorded defects rather than converting every concern into an assumption or mocking away application behavior.

## Challenged

- The README stated that unit/E2E coverage already existed. Source inspection showed no actual backend test sources or frontend test/config files, so the tests were created rather than assumed present.
- Broad component and visual coverage was not attempted; it would be shallow relative to the 2–3 hour goal.
- Full Testcontainers and Debezium execution were deferred. Unit and contract-oriented tests provide earlier, more actionable feedback.
- The `PENDING` status was not retained in the test CDC request because it is not present in `ClaimStatus`; this prevents the test utility from advertising an impossible domain state.

## Overrode

- Changed the test-only CDC payload from `after.id` to `after.claim_id`, matching the real Debezium/BFF contract.
- Limited mock CDC status values to the real `ClaimStatus` enum, including `UNDER_REVIEW` and `CLOSED`.
- Added dashboard cache eviction after successful create/status writes instead of relying on the 300-second TTL or a manual flush endpoint.

## Rationale

The implemented work prioritises defects that can change claim integrity, authorization outcomes, workflow state, or admin totals. It avoids high-volume tests that would not add proportionate confidence.
