package tech.kayys.numou.inventory.domain.catalog;

import org.junit.jupiter.api.Test;
import tech.kayys.numou.inventory.domain.inventory.ItemId;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class InventoryProductLinkTest {

    @Test
    void createsTenantScopedOpaqueProductLink() {
        var linkedAt = Instant.parse("2026-12-25T08:00:00Z");
        var link = InventoryProductLink.create(
                "tenant-a", ItemId.of("stock-item-1"),
                ProductReference.of("product:9c3a"), linkedAt);

        assertEquals("tenant-a", link.tenantId());
        assertEquals(ItemId.of("stock-item-1"), link.inventoryItemId());
        assertEquals(ProductReference.of("product:9c3a"), link.productReference());
        assertEquals(linkedAt, link.linkedAt());
        assertEquals(1, link.version());
    }

    @Test
    void trimsOpaqueProductReferenceAndRejectsBlankValue() {
        assertEquals("product-1", ProductReference.of(" product-1 ").value());
        assertThrows(IllegalArgumentException.class, () -> ProductReference.of("  "));
    }

    @Test
    void rejectsMissingTenantAndInvalidVersion() {
        assertThrows(IllegalArgumentException.class, () -> new InventoryProductLink(
                " ", ItemId.of("stock-item-1"), ProductReference.of("product-1"),
                Instant.now(), 1));
        assertThrows(IllegalArgumentException.class, () -> new InventoryProductLink(
                "tenant-a", ItemId.of("stock-item-1"), ProductReference.of("product-1"),
                Instant.now(), 0));
    }
}
