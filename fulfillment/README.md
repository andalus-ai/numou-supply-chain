# Numou Fulfillment

Industry-neutral fulfillment demand and execution coordination.

Fulfillment coordinates the work required to satisfy a demand. It consumes a demand contract from an owning business capability and coordinates Inventory, Warehouse, and Logistics through explicit ports and versioned events.

It is not a sales-order module, inventory ledger, warehouse management system, or transportation management system.

## Ownership

| Concern | Owner |
|---|---|
| Commercial order, checkout, pricing, customer promise | Commerce or the originating business domain |
| Fulfillment request, source selection, allocation orchestration, partial fulfillment, backorder and exception coordination | Fulfillment |
| Stock balance, availability and reservation records | Inventory |
| Physical receiving, putaway, picking, packing, staging and dispatch execution | Warehouse |
| Shipment, carrier, route, transport status and proof of delivery | Logistics |
| Payables, refunds, accounting entries and financial settlement | Finance |

Fulfillment may retain stable external references and projections needed to coordinate these contexts. It must not become a second source of truth for their records.

## Current module structure

- `fulfillment-domain`: fulfillment order and line invariants.
- `fulfillment-spi`: persistence, inventory reservation, saga-store and event contracts.
- `fulfillment-application`: command handling, allocation coordination and saga orchestration.

The SPI is intentionally independent of concrete persistence, HTTP, messaging and framework implementations. Runtime composition supplies adapters.

## Integration rules

- Consume demand through a versioned contract; do not import Commerce internals.
- Request reservations through Inventory's public contract. Inventory owns reservation identity and state.
- Request physical work from Warehouse; Warehouse owns task execution and physical quantities.
- Hand over transport work through Logistics contracts. Logistics owns shipment and delivery lifecycle.
- Persist aggregate changes, command receipts and outbox records in one local transaction.
- Use tenant-scoped idempotency keys, optimistic concurrency and durable saga progress.
- Use compensating actions and reconciliation across contexts; do not use distributed transactions as the default.
- Do not share databases or reach into sibling repositories' persistence tables.

## Extraction status

This module is currently hosted inside `numou-supply-chain`. The SPI boundary is being established before repository extraction. The target is `andalus-ai/numou-fulfillment`; repository creation and the complete source-history-preserving migration must happen before removing the source module.

Do not claim standalone production readiness yet. The current implementation has domain/application tests and in-memory test doubles, but still needs production persistence, migrations, outbox dispatch, inbound event adapters, authorization integration, contract tests and operational runbooks.
