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

The SPI now defines `ProductIdentityMergeApplicationPort.applyAtomically` as the required application boundary. Its adapter must commit these effects in one local transaction:

- an application-level event-ID replay record (not a second inbox implementation),
- the latest source version checkpoint keyed by tenant and source product reference,
- every inventory product-link update still pointing at the source reference.

A replay of the same event ID returns `DUPLICATE_EVENT`. An event whose source version is equal to or below the committed checkpoint returns `STALE_SOURCE_VERSION`. A newer event returns `APPLIED`, including when no inventory links match. Only links still pointing at the source reference are eligible for replacement. The adapter must not partially commit link updates or advance the checkpoint separately.

The shared Numou Core Reliability `InboxProcessor` / `InboxStorePort` remains responsible for delivery claims, retry policy, and inbox completion. The application transaction intentionally does not duplicate those capabilities. If the process crashes after the application transaction commits but before Reliability marks the inbox entry handled, redelivery is safe: the application event-ID record returns `DUPLICATE_EVENT`, after which the inbox handler can complete.

This SPI contract does not itself provide a PostgreSQL implementation or make automatic synchronization active. The next implementation step is an adapter that uses one database transaction for the application ledger, source-version checkpoint, and link updates, then an integration test proving replay, stale-event rejection, and rollback behavior. Do not claim production synchronization until that adapter is deployed and tested.
