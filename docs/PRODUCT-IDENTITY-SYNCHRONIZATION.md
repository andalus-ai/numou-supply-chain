# Product Identity Synchronization

## Ownership

- The Product bounded context owns canonical product identity and decides whether an identity is merged or retired.
- Inventory owns stock items, operational SKUs, quantities, reservations, valuation, and the local association from an inventory item to a canonical product reference.
- Commerce offerings, POS catalog entries, and channel-specific descriptions are not product identity and must not be synchronized into this contract.
- This integration carries opaque references only. It does not replicate Product master data into Inventory.

## Contract: product.identity.merged

The Inventory SPI defines ProductIdentityMerged, a versioned integration event emitted by Product when a source identity is permanently merged into a surviving target identity.

Required metadata:
- eventId: stable UUID for delivery deduplication.
- occurredAt: source occurrence timestamp.
- tenantId: tenant boundary; never process a reference across tenants.
- sourceProductReference: identity being retired.
- targetProductReference: surviving identity.
- sourceVersion: monotonically increasing version of the source identity aggregate.
- correlationId and causationId: optional workflow trace metadata.

The event type is product.identity.merged. It is not a product-created/updated event and intentionally contains no name, SKU, price, description, category, or image fields.

## Consumer requirements

1. Use Numou Core Reliability's InboxProcessor and InboxStorePort for durable event-ID deduplication and claim fencing. Do not create a supply-chain-specific inbox or outbox implementation.
2. Validate tenant context before resolving inventory links. Product references are tenant-scoped, not globally unique.
3. Apply source-version ordering per tenant and source product identity. A consumer must not apply an older merge after a newer merge; retain/reconcile the latest source version before mutating links.
4. Update only links that still reference the source identity. Use each link's current version with InventoryProductLinkRepository.replace; this preserves optimistic concurrency and makes retries safe after partial progress.
5. Treat missing links as a valid no-op. A product may have no inventory representation.
6. Retry transient failures through the Reliability inbox policy and send poison/permanent failures to the platform's configured diagnostic/dead-letter workflow. Preserve the original event ID and metadata for replay.
7. Reconciliation must be possible from Product's authoritative identity-merge history or a versioned snapshot/query API. Do not infer Product master data from Inventory's local SKU.

## Transaction boundary and rollout

The event contract is additive, but a production consumer is intentionally not wired yet. The current repository port exposes individual link operations and does not provide a transaction that atomically commits all affected link changes with Reliability inbox completion and the source-version checkpoint. A naive listener would create a dual-write or out-of-order processing window.

Before enabling a production listener, provide a PostgreSQL application adapter that coordinates:
- inbox claim/completion using the shared Reliability capability,
- per-tenant/source identity version checkpoint,
- all affected inventory link replacements,
- retry-safe transaction/replay behavior.

The adapter should use the existing Numou Core Reliability implementation rather than introducing local messaging infrastructure. Until that transaction boundary exists, producers may publish the contract in an integration test or non-mutating observer, but Inventory must not claim that automatic product merge synchronization is active.
