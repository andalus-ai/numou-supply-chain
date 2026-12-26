package tech.kayys.numou.inventory.spi.integration.product;

import java.util.Objects;

/**
 * Atomic application boundary for Product identity merge events.
 *
 * <p>An implementation must commit event replay protection, the per-tenant/source
 * version checkpoint, and all affected inventory product-link changes in one
 * local database transaction. This is an application idempotency ledger, not a
 * replacement for Numou Core Reliability's inbox.</p>
 */
public interface ProductIdentityMergeApplicationPort {

    /**
     * Applies a merge once, preserving source-version ordering.
     *
     * <p>For a given (tenantId, sourceProductReference), only a sourceVersion
     * greater than the committed checkpoint may change links. Equal or lower
     * versions are stale/replayed and must not mutate links. Event-ID replay
     * must also be a no-op. Links are changed only when they still point to the
     * event's source reference.</p>
     *
     * <p>The implementation must atomically persist the event ID, advance the
     * version checkpoint, and update all matching links. It must not return
     * successfully if only a subset of those effects committed.</p>
     */
    ProductIdentityMergeApplicationResult applyAtomically(ProductIdentityMerged event);

    enum Outcome {
        APPLIED,
        DUPLICATE_EVENT,
        STALE_SOURCE_VERSION
    }

    record ProductIdentityMergeApplicationResult(Outcome outcome, int updatedLinks) {
        public ProductIdentityMergeApplicationResult {
            Objects.requireNonNull(outcome, "outcome is required");
            if (updatedLinks < 0) {
                throw new IllegalArgumentException("updatedLinks must not be negative");
            }
            if (outcome != Outcome.APPLIED && updatedLinks != 0) {
                throw new IllegalArgumentException("non-applied outcomes cannot update links");
            }
        }

        public static ProductIdentityMergeApplicationResult applied(int updatedLinks) {
            return new ProductIdentityMergeApplicationResult(Outcome.APPLIED, updatedLinks);
        }

        public static ProductIdentityMergeApplicationResult duplicateEvent() {
            return new ProductIdentityMergeApplicationResult(Outcome.DUPLICATE_EVENT, 0);
        }

        public static ProductIdentityMergeApplicationResult staleSourceVersion() {
            return new ProductIdentityMergeApplicationResult(Outcome.STALE_SOURCE_VERSION, 0);
        }
    }
}
