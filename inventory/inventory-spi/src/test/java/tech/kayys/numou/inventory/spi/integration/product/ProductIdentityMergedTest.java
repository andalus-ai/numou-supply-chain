package tech.kayys.numou.inventory.spi.integration.product;

import org.junit.jupiter.api.Test;
import tech.kayys.numou.inventory.domain.catalog.ProductReference;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ProductIdentityMergedTest {
    @Test
    void createsVersionedIdentityOnlyEvent() {
        ProductIdentityMerged event = ProductIdentityMerged.of(
                "tenant-a", ProductReference.of("product-old"),
                ProductReference.of("product-canonical"), 7, "workflow-123", "command-456");

        assertNotNull(event.eventId());
        assertEquals("product.identity.merged", event.eventType());
        assertEquals(7, event.sourceVersion());
        assertEquals("tenant-a", event.tenantId());
        assertEquals("product-old", event.sourceProductReference().value());
        assertEquals("product-canonical", event.targetProductReference().value());
        assertEquals("workflow-123", event.correlationId());
        assertEquals("command-456", event.causationId());
    }

    @Test
    void rejectsSelfMergeAndInvalidVersions() {
        ProductReference same = ProductReference.of("same");
        assertThrows(IllegalArgumentException.class, () -> new ProductIdentityMerged(
                UUID.randomUUID(), Instant.parse("2026-01-01T00:00:00Z"), "tenant-a",
                same, same, 1, null, null));
        assertThrows(IllegalArgumentException.class, () -> ProductIdentityMerged.of(
                "tenant-a", ProductReference.of("old"), ProductReference.of("new"), 0, null, null));
    }

    @Test
    void rejectsBlankTenant() {
        assertThrows(IllegalArgumentException.class, () -> ProductIdentityMerged.of(
                " ", ProductReference.of("old"), ProductReference.of("new"), 1, null, null));
    }
}
