package tech.kayys.numou.fulfillment.application;

import java.time.Instant;
import java.util.Optional;

/** Durable saga store with tenant/workflow uniqueness and optimistic version checks. */
public interface FulfillmentAllocationSagaRepository {
    FulfillmentAllocationSaga beginOrLoad(String tenantId, String workflowKey, String orderId, Instant reservationExpiresAt);
    Optional<FulfillmentAllocationSaga> find(String tenantId, String workflowKey);
    FulfillmentAllocationSaga save(FulfillmentAllocationSaga candidate, long expectedVersion);
}
