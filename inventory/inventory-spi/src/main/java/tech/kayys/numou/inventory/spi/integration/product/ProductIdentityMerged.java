package tech.kayys.numou.inventory.spi.integration.product;

import tech.kayys.numou.foundation.domain.event.DomainEvent;
import tech.kayys.numou.inventory.domain.catalog.ProductReference;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Versioned identity-only event emitted when Product permanently merges one identity into another. */
public record ProductIdentityMerged(
        UUID eventId,
        Instant occurredAt,
        String tenantId,
        ProductReference sourceProductReference,
        ProductReference targetProductReference,
        long sourceVersion,
        String correlationId,
        String causationId
) implements DomainEvent {

    public ProductIdentityMerged {
        Objects.requireNonNull(eventId, "eventId is required");
        Objects.requireNonNull(occurredAt, "occurredAt is required");
        Objects.requireNonNull(tenantId, "tenantId is required");
        if (tenantId.isBlank()) throw new IllegalArgumentException("tenantId must not be blank");
        Objects.requireNonNull(sourceProductReference, "sourceProductReference is required");
        Objects.requireNonNull(targetProductReference, "targetProductReference is required");
        if (sourceProductReference.equals(targetProductReference)) {
            throw new IllegalArgumentException("source and target product references must differ");
        }
        if (sourceVersion < 1) throw new IllegalArgumentException("sourceVersion must be at least 1");
    }

    public static ProductIdentityMerged of(
            String tenantId,
            ProductReference source,
            ProductReference target,
            long sourceVersion,
            String correlationId,
            String causationId
    ) {
        return new ProductIdentityMerged(UUID.randomUUID(), Instant.now(), tenantId, source, target,
                sourceVersion, correlationId, causationId);
    }

    @Override
    public String eventType() {
        return "product.identity.merged";
    }
}
