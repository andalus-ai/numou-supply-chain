# Supply Chain Module Catalog

This catalog is the ownership reference for modules in this repository. It describes the current repository shape, not a claim that every roadmap capability is implemented.

## Repository boundary

Numou Supply Chain is the transitional integration and compatibility repository for supply-chain capabilities. Inventory, Procurement, Warehouse, and Fulfillment now have independent canonical repositories and lifecycles. The local module trees remain temporarily to preserve source/build compatibility while downstream consumers and CI are migrated; they are not the long-term source of truth.

## Current modules

| Module | Responsibility and source of truth | Must not own |
|---|---|---|
| `inventory/**` (compatibility mirror) | Transitional copy of the Inventory implementation; canonical ownership is [numou-inventory](https://github.com/andalus-ai/numou-inventory) | New Inventory features, stock-ledger policy divergence, Warehouse master data or physical topology |
| `inventory/inventory-spi` | Persistence/provider ports for inventory use cases | Database implementation or framework bootstrapping |
| `inventory/inventory-application` | Inventory use cases and tenant-scoped orchestration | HTTP controllers, SQL, tenant authentication |
| `inventory/inventory-adapter` | In-memory and PostgreSQL inventory persistence and migrations | Business policy or alternate stock truth |
| `purchasing/numou-purchasing-domain` | Requisitions, purchase orders, procurement lifecycle events, contract references, and purchasing value objects | Supplier/party master, general contract lifecycle, accounts payable, budget ownership |
| `purchasing/numou-purchasing-spi` | Purchasing repository and unit-of-work ports | Persistence implementation |
| `purchasing/numou-purchasing-application` | Requisition and purchase-order orchestration | Workflow engine internals, HTTP, database access |
| `fulfillment/**` (compatibility mirror) | Transitional copy of Fulfillment; canonical ownership is [numou-fulfillment](https://github.com/andalus-ai/numou-fulfillment) | New Fulfillment features, commercial order ownership, inventory balances, shipment tracking |
| `fulfillment/fulfillment-spi` | Legacy Fulfillment SPI copy pending consumer migration | Concrete database, messaging, HTTP, or provider implementations |\n| `fulfillment/fulfillment-application` | Legacy Fulfillment application copy pending consumer migration | Stock ledger, warehouse task execution, carrier routing, financial settlement |
| `warehouse/**` (compatibility mirror) | Transitional copy of Warehouse; canonical ownership is [numou-warehouse](https://github.com/andalus-ai/numou-warehouse) | New Warehouse features, Inventory quantity ledger or transport shipment lifecycle |
| `warehouse/warehouse-application` | Legacy Warehouse application copy pending consumer migration | Inventory movement persistence, carrier/fleet management, general-purpose job platform |
| `warehouse/warehouse-persistence-jdbc` | JDBC persistence, outbox, migrations, and recovery records | Domain decisions |
| `warehouse/warehouse-artifact-filesystem` | Filesystem adapter for recovery audit artifacts | Audit authorization or business policy |

The Maven aggregator and BOM coordinate modules; they must not become business-logic packages.

## Extraction and compatibility policy

- Canonical Inventory implementation: `andalus-ai/numou-inventory`.
- Canonical Procurement implementation: `andalus-ai/numou-procurement`.
- Canonical Warehouse implementation: `andalus-ai/numou-warehouse`.
- Canonical Fulfillment implementation: `andalus-ai/numou-fulfillment`.
- The corresponding local directories are frozen compatibility copies: do not add features or create new public contracts there.
- Keep local modules in the Maven reactor until the independent repository's build, persistence/migration path, integration adapters, and downstream consumers are verified.
- Remove each local module only in a separate expand/migrate/observe/contract change after consumer search, data/schema ownership review, CI evidence, and rollback planning.
- Cross-capability integration must use public SPI/application contracts and adapters. Do not share persistence tables or import another capability's internal packages.

## Adjacent capability ownership

Use the owning Numou capability through a public contract instead of copying its model:

| Concern | Ownership rule |
|---|---|
| Tenant, identity, organization, authorization, audit primitives, observability, reliability, and workflow | Reuse Numou Core/shared capabilities where available |
| Product, catalog, SKU metadata, and commercial assortment | Reuse the product/catalog capability; inventory stores stable references and stock-specific attributes only |
| Supplier/party identity and shared contacts | Reuse the identity/party capability; purchasing owns procurement relationships and commitments |
| Budget planning, allocations, balances, and controls | Numou Budget owns these. Purchasing may request/consume budget authorization outcomes but must not maintain a parallel budget |
| Accounts payable, accounting entries, tax, and financial settlement | Numou Finance owns these. Purchasing emits facts/references needed for integration; it does not post its own accounting ledger |
| Customer/commercial orders, checkout, pricing, and sales channels | Commerce owns commercial order intent; fulfillment consumes an agreed demand contract |
| Carrier, shipment, routing, dispatch, fleet, and proof-of-delivery lifecycle | Numou Logistics owns transportation and logistics. Warehouse exposes dispatch handoff facts, not a second TMS |
| Industry-specific workflows such as construction or manufacturing | The respective domain capability owns its industry rules and composes supply-chain contracts |

If a shared capability is not yet available in the workspace, define a narrow local port or stable reference. Do not copy a second domain model and later create a synchronization problem.

## Dependency direction

Preferred dependency flow:

```text
Domain
  ↑
Application → SPI (ports)
                  ↑
              Adapters

Composition / runtime modules wire implementations together.
Sibling capabilities communicate through public contracts, events, or adapters.
```

- Domain modules depend only on approved shared primitives and other domain concepts that are genuinely part of their model.
- Application modules depend on their domain and outbound ports; they do not depend on concrete persistence adapters.
- Adapters implement ports and own technology-specific details.
- One bounded context must not reach into another context's tables, repositories, or internal packages.
- Cross-context workflows use explicit command/query contracts and durable event delivery. Consumers must be idempotent and support replay/reconciliation.
- Avoid a shared mega-module that accumulates unrelated supply-chain business rules.

## Naming and extraction

Keep the existing Maven coordinates stable while boundaries are being verified. Do not rename artifacts or move packages solely for cosmetic consistency. Any future extraction (for example, logistics) must preserve public contracts, migration ownership, and a documented compatibility path.

## Gaps to verify before adding new capabilities

1. Confirm purchasing's relationship to any standalone purchasing/commerce capability and remove duplicate ownership only after checking consumers.
2. Review whether warehouse's large recovery/audit surface is cohesive; keep operational recovery here only where it is specific to warehouse execution.
3. Define the fulfillment demand contract with Commerce without importing Commerce internals.
4. Define the inventory product/UOM reference contracts against the canonical Numou shared models.
5. Keep transportation scope in Numou Logistics; expose a clear warehouse dispatch handoff contract.
6. Add architecture tests for module dependency direction and forbidden cross-context persistence access.
