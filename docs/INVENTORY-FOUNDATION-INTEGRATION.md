# Inventory integration with Numou Foundation

This document records the dependency and ownership decisions from the inventory
foundation audit.

## Reuse foundation primitives

The inventory domain depends on `numou-foundation` for shared, framework-free
value objects:

- `Unit` is the shared representation of a unit code. Inventory owns the
  governed unit-of-measure catalog, conversion rules, rounding, and item-specific
  unit policies.
- `Quantity` is used for positive reservation quantities. Inventory ledger
  movements remain signed deltas, so their existing signed `BigDecimal`
  representation is intentionally retained; a non-negative `Quantity` must not
  be used to represent an issue or reversal delta.
- `Money` represents a unit cost with an explicit currency. Existing
  `BigDecimal` and currency accessors remain available for persistence and
  source compatibility. Inventory valuation policy (FIFO, weighted average,
  standard cost) remains owned by inventory; accounting postings remain owned
  by Numou Finance.

The domain exposes typed bridge methods (`measurementUnit()`,
`reservedQuantity()`, and `unitCostMoney()`) without changing record
components or serialized field shapes.

## Ownership boundaries

- Inventory owns stock item identity, stock ledger, balances, reservations,
  warehouse stock coordinates, and UOM conversion policy.
- A stock item is not the commerce product master. Its SKU/name fields are
  inventory-side identifying data; cross-context product references should be
  explicit contracts rather than a second product catalog.
- Warehouse execution owns picking, packing, work execution, and operational
  recovery. Inventory remains authoritative for on-hand and reserved stock.
- Numou Logistics owns carriers, shipments, routing, and fleet/transport
  execution. Inventory must not introduce those models.
- Numou Finance owns accounting, payables, and financial posting. Inventory
  provides valuation facts and references; it does not implement accounting
  ledgers or payables.

## Tenant identity migration is intentionally deferred

The foundation `TenantId` is UUID-backed, while the current inventory
reservation contract and tenant-scoped facade accept non-empty strings and
existing adapters expose string-based tenant context. Converting this contract
in place would reject existing tenant identifiers that are not UUIDs and could
break persisted data and public callers.

Do not add a parallel inventory-specific tenant identifier. Before adopting
foundation `TenantId`, inventory needs a coordinated compatibility/migration
plan covering persisted tenant values, authenticated tenant context, adapter
routing, idempotency uniqueness, and API contracts. Regardless of identifier
type, every persistence read/write and idempotency key must remain tenant-bound.

## Follow-up audit items

1. Confirm the shared foundation artifact is available in the same Maven
   reactor/build profile used by this repository.
2. Inventory the product-reference contract already used by Commerce and
   select a stable external reference; do not infer or duplicate its catalog.
3. Add a governed UOM catalog and conversion policy only where the current
   inventory capability requires it; the foundation `Unit` is deliberately
   only a code primitive.
4. Plan tenant identifier migration separately from this non-breaking value
   object integration.
