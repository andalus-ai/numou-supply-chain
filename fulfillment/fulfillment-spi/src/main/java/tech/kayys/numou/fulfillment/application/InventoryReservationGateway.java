package tech.kayys.numou.fulfillment.application;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

/** Anti-corruption port to Inventory; never writes stock movements directly. */
public interface InventoryReservationGateway {
    String reserve(String tenantId, String itemReference, String warehouseReference,
                   BigDecimal quantity, String uom, String sourceReference,
                   Instant expiresAt, String idempotencyKey);
    Optional<String> findReservationIdByCommandKey(String tenantId, String idempotencyKey);
    void release(String tenantId, String reservationId, String idempotencyKey);
}
