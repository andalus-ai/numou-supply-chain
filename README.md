# Numou Supply Chain

Compatibility reactor and cross-domain integration workspace for applications that compose Inventory, Procurement, Warehouse, and Fulfillment. Each capability now has its own canonical repository and lifecycle; the local module trees remain temporarily for migration compatibility.

This repository is not the long-term source of truth for those bounded contexts, not a complete ERP, and not a mandatory runtime. Applications should depend on the canonical capability artifacts and compose only the modules they need in a modular monolith or deploy them behind service adapters when operational boundaries justify it.

## Current capabilities

| Capability | Canonical repository | Ownership |
|---|---|---|
| Inventory | [`numou-inventory`](https://github.com/andalus-ai/numou-inventory) | Stock identities, immutable movements, balances, reservations, availability and inventory policy |
| Procurement | [`numou-procurement`](https://github.com/andalus-ai/numou-procurement) | Requisitions, purchase orders, supplier commitments and procurement lifecycle |
| Warehouse | [`numou-warehouse`](https://github.com/andalus-ai/numou-warehouse) | Facilities, physical storage topology, warehouse work orders, execution, recovery and operational audit |
| Fulfillment | [`numou-fulfillment`](https://github.com/andalus-ai/numou-fulfillment) | Demand allocation, reservation coordination, fulfillment lifecycle and logistics handoff |

The authoritative module map and dependency rules live in [docs/MODULE-CATALOG.md](docs/MODULE-CATALOG.md). The staged extraction and compatibility policy is in [docs/EXTRACTION-STATUS.md](docs/EXTRACTION-STATUS.md). The staged roadmap is in [docs/ROADMAP.md](docs/ROADMAP.md).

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

This repository retains compatibility copies while capability ownership moves to the independent repositories above. Build metadata comes from the canonical `andalus-ai/numu` repository:

```bash
git clone https://github.com/andalus-ai/numu.git ../numu
mvn -N -f ../numu/core/parent/pom.xml install
mvn -N -f ../numu/core/pom.xml install
mvn verify
```

Run focused module tests while iterating, then run the full reactor before proposing a release. PostgreSQL/Testcontainers tests require the corresponding test runtime.

## Repository guidance

Read [AGENTS.md](AGENTS.md) before making changes. Keep it as a short policy index; put detailed architecture and ownership in the module catalog and focused documents.
