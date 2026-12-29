# Fulfillment Repository Extraction

## Decision

Fulfillment is an independent Numou bounded context and target repository: `andalus-ai/numou-fulfillment`.

The existing implementation in `numou-supply-chain/fulfillment` is the source of truth for the extraction. Do not create a competing implementation or delete the source module before the target repository has a verified build and a migration path.

## Scope

Fulfillment owns:
- Fulfillment demand requests and their lifecycle.
- Source selection and allocation orchestration.
- Coordination of inventory reservations.
- Partial fulfillment and outstanding demand/backorder coordination.
- Coordination of warehouse execution requests.
- Fulfillment exceptions, cancellation and recovery orchestration.
- Handover coordination and fulfillment-level progress.

Fulfillment does not own:
- Commercial orders, checkout, prices or customer-facing sales policy (Commerce / originating domain).
- Stock quantities, availability or reservation records (Inventory).
- Physical warehouse locations, tasks, picking/packing execution or stock movements (Warehouse / Inventory).
- Shipment, carrier, route, delivery and proof-of-delivery records (Logistics).
- Budget, accounting, invoices, refunds or payment execution (Finance).

## Current source modules

| Source path | Target responsibility |
|---|---|
| `fulfillment/fulfillment-domain` | Fulfillment domain |
| `fulfillment/fulfillment-spi` | Public outbound ports and integration contracts |
| `fulfillment/fulfillment-application` | Use cases, allocation orchestration and saga coordination |

The new SPI module separates application-owned ports/contracts from orchestration. Concrete adapters are intentionally not invented as part of this first extraction foundation.

## Required target repository structure

The standalone repository should preserve the same bounded-context separation and grow only when real adapters or runtime composition are implemented:

```
numou-fulfillment/
  AGENTS.md
  README.md
  pom.xml
  bom/
  docs/
    MODULE-CATALOG.md
    ARCHITECTURE.md
    INTEGRATION-CONTRACTS.md
    OPERATIONS.md
    ROADMAP.md
  fulfillment/
    fulfillment-domain/
    fulfillment-spi/
    fulfillment-application/
    fulfillment-adapter-inventory/
    fulfillment-adapter-warehouse/
    fulfillment-adapter-logistics/
    fulfillment-persistence-jdbc/
    fulfillment-runtime/
```

Do not create empty adapter modules merely to match this target diagram. Add each adapter when its contract, implementation and tests are ready.

## Migration sequence

1. Establish the SPI boundary in the source repository.
2. Validate the existing domain and application tests and Maven reactor.
3. Create `andalus-ai/numou-fulfillment` with the Numou repository policy, parent/BOM strategy and CI.
4. Move the fulfillment modules without changing domain behavior or Maven coordinates unnecessarily.
5. Verify the target reactor independently against the supported Numou Core artifacts.
6. Add contract tests for Inventory reservation, Warehouse execution and Logistics handover.
7. Update `numou-supply-chain` to consume the standalone Fulfillment contract/artifact rather than maintaining a second implementation.
8. Remove the source copy only after consumers have migrated and the target release is available.
9. Update the Numou catalog and cross-repository dependency map.

## Extraction gates

- No dependency from Fulfillment domain to Commerce, Inventory, Warehouse, Logistics or Finance implementation packages.
- No duplicate stock reservation, warehouse task or shipment source of truth.
- Tenant scope enforced at application and persistence boundaries.
- Aggregate, idempotency receipt and outbox committed atomically.
- Saga progress durable, optimistic-lock protected and recoverable after restart.
- Duplicate, stale, partial and concurrent command scenarios covered by tests.
- Database migrations and PostgreSQL concurrency behavior tested.
- Event schemas versioned and contract-tested.
- Demo and production profiles documented without domain branching.
- Full CI evidence recorded; no production-readiness claim based on unit tests alone.

## Known gaps before standalone production use

The current code is a foundation, not a finished platform. It still needs production persistence and migrations, durable outbox dispatch, inbound event handling, real Inventory/Warehouse/Logistics adapters, authorization integration, observability, operational recovery tooling, and broader tests for partial allocation, split sourcing, backorders, substitutions and cancellation races.

The current aggregate also needs a follow-up boundary review so physical warehouse execution and transportation status remain authoritative in Warehouse and Logistics respectively.
