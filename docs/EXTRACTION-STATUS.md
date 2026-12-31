# Extraction status and compatibility policy

## Canonical ownership

| Capability | Canonical repository | Local compatibility tree |
|---|---|---|
| Inventory | [numou-inventory](https://github.com/andalus-ai/numou-inventory) | `inventory/` |
| Procurement | [numou-procurement](https://github.com/andalus-ai/numou-procurement) | `purchasing/` (legacy naming retained during transition) |
| Warehouse | [numou-warehouse](https://github.com/andalus-ai/numou-warehouse) | `warehouse/` |
| Fulfillment | [numou-fulfillment](https://github.com/andalus-ai/numou-fulfillment) | `fulfillment/` |

## Transitional rules

The independent repositories are the only place for new capability implementation. Local directories remain in this reactor temporarily so existing consumers and build pipelines are not broken by a premature deletion.

Do not remove or shrink a compatibility tree until all of the following are evidenced:

1. The canonical repository builds and its relevant unit, persistence, migration, concurrency, tenant-isolation, and idempotency tests pass.
2. Its public integration contract and production adapter are available to each known consumer.
3. Consumers have migrated to the canonical dependency and no longer import the legacy package or artifact.
4. Persistence ownership and schema migration have been reconciled per tenant, including rollback and replay behavior.
5. CI for this compatibility reactor and the canonical repositories verifies the transition.

## Boundary rules

- Inventory owns stock identity, movements, balances, reservations, and inventory policy. It keeps Warehouse/location identifiers opaque.
- Warehouse owns facilities, sites, physical topology, bins, picking/packing work, execution attempts, and operational recovery.
- Fulfillment owns demand allocation and the cross-capability fulfillment lifecycle. It coordinates reservations through Inventory's public contract.
- Procurement owns requisitions, purchase orders, and supplier commitments; it does not own Inventory stock balances or Finance payables.
- Logistics owns shipment, carrier, routing, dispatch, and transport lifecycle.

## Current migration gate

The Inventory, Warehouse, and Fulfillment adapters are being validated against their independent repositories. Until those builds and consumer checks pass, the local compatibility modules remain in the Maven reactor. This document does not declare the extraction complete.
