# Inventory-to-Product reference contract

## Ownership

The canonical Product bounded context owns product identity and product master
data. Commerce's Product Offering references that canonical product; an
offering is a channel/seller/validity-specific commercial representation, not
the product identity itself. POS-local product extensions remain POS-owned and
must not become the inventory integration key.

Inventory owns its stock item, operational SKU, stock policies, ledger, and
warehouse quantities. Inventory does not own a second copy of the Product
aggregate, product descriptions, channel offerings, prices, or POS-specific
attributes.

## Contract

- `ProductReference` is an opaque identifier issued by the Product-owning
  context. Supply Chain intentionally does not import the Product domain class
  or assume its identifier representation.
- `InventoryProductLink` associates one tenant's inventory item with one
  canonical product reference. The existing `InventoryItem.sku` remains an
  inventory operational identifier and is not silently reinterpreted as the
  canonical Product SKU.
- A canonical product may map to multiple inventory items where stockkeeping
  requires distinct variants, packaging, or handling configurations.
- The link is tenant-scoped. Persistence must enforce tenant isolation and
  uniqueness of `(tenantId, inventoryItemId)`; lookups must always include
  tenant identity.
- Replaying an identical link is idempotent. Replacing an existing link with a
  different product reference requires an explicit versioned update or
  conflict resolution; it must never be an implicit overwrite.

## Integration direction

Commerce/Product publishes or exposes the canonical product identifier.
An application adapter translates that identifier into
`ProductReference` and manages the link through
`InventoryProductLinkRepository`. Inventory does not call Commerce to fetch
product details during stock ledger operations. Product name, descriptions,
commercial offering state, and price are not copied into the inventory link.

## Deliberate non-goals

This slice adds the domain contract and persistence SPI only. It does not add a
database schema, adapter implementation, event subscription, product
synchronization, or migration of existing `InventoryItem.sku` values. Those
need an explicit adapter/storage rollout plan and must preserve existing
inventory data. No direct dependency on `numou-product-domain` or
`numou-commerce` is introduced into the inventory domain.
