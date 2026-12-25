# Numou Supply Chain

Reusable supply-chain capabilities for applications that need to manage stock, procurement, warehouse work, and fulfillment.

This repository is a domain capability, not a complete ERP and not a mandatory runtime. Applications may compose only the modules they need in a modular monolith or deploy them behind service adapters when operational boundaries justify it.

## Current capabilities

| Capability | Module | Owns |
|---|---|---|
| Inventory | `inventory` | Stock movements, balances, reservations, availability, and inventory locations |
| Purchasing | `purchasing` | Requisitions, purchase orders, supplier commitments, and goods-receipt contracts |
| Warehouse execution | `warehouse` | Warehouse work orders, execution attempts, recovery, and operational audit |
| Fulfillment | `fulfillment` | Allocation and fulfillment coordination, including inventory reservation handoff |

The authoritative module map and dependency rules live in [docs/MODULE-CATALOG.md](docs/MODULE-CATALOG.md). The staged roadmap is in [docs/ROADMAP.md](docs/ROADMAP.md).

## Architectural rules

- Inventory is the authority for stock quantities and stock movements. Warehouse execution must not maintain a competing stock ledger.
- Purchasing records procurement commitments; it does not own supplier identity, finance payables, or general contract management.
- Fulfillment coordinates demand execution and reservation handoff. It does not become the owner of commercial sales orders.
- Transportation, carrier management, routing, and fleet operations belong in the logistics capability, not in warehouse execution.
- Reuse Numou Core and sibling capability contracts for tenant context, identity, money, units, audit, workflow, and integration concerns. Do not introduce local duplicates.
- Keep domain modules independent of Quarkus, HTTP, database vendors, and deployment topology. Put infrastructure behind adapters and SPI contracts.
- Cross-module workflows use explicit ports, durable events/outbox, idempotent commands, and reconciliation. Do not introduce distributed transactions as a default.
- Tenant identity and authorization must be enforced at application and persistence boundaries; never trust caller-supplied tenant identifiers without the established Numou context.
- Roadmap items are not implemented capabilities. Do not describe a capability as production-ready until its persistence, concurrency, security, recovery, and deployment behavior has evidence.

## Build

This is a Maven reactor that inherits the Numou framework parent from the sibling core checkout. From a workspace where the expected sibling repository is available:

```bash
mvn -pl numou-supply -am verify
```

Run focused module tests while iterating, then run the full reactor before proposing a release. PostgreSQL/Testcontainers tests require the corresponding test runtime.

## Repository guidance

Read [AGENTS.md](AGENTS.md) before making changes. Keep it as a short policy index; put detailed architecture and ownership in the module catalog and focused documents.
