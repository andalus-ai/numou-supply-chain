package tech.kayys.numou.fulfillment.application;

import tech.kayys.numou.fulfillment.domain.FulfillmentOrder;
import tech.kayys.numou.fulfillment.domain.FulfillmentOrderId;
import java.util.List;
import java.util.Optional;

/**
 * Tenant-scoped persistence contract. Implementations atomically commit aggregate state,
 * command receipt and outbox events, using optimistic version checks and a unique
 * (tenant_id, command_key) constraint. Never rely on JVM locks for correctness.
 */
public interface FulfillmentRepository {
    Optional<FulfillmentOrder> find(String tenantId, FulfillmentOrderId orderId);
    Optional<FulfillmentCommandReceipt> findReceipt(String tenantId, FulfillmentCommandKey commandKey);

    /** expectedVersion=0 means create-only; matching concurrent replays return the stored receipt. */
    FulfillmentCommitResult commit(String tenantId, long expectedVersion, FulfillmentOrder candidate,
                                   FulfillmentCommandKey commandKey, String requestFingerprint,
                                   List<FulfillmentOutboxEvent> outboxEvents);
}
