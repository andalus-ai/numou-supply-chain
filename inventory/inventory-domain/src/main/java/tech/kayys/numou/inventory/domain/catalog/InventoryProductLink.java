package tech.kayys.numou.inventory.domain.catalog;

import tech.kayys.numou.inventory.domain.inventory.ItemId;

import java.time.Instant;
import java.util.Objects;

/**
 * Tenant-scoped association between an inventory stock item and a canonical
 * product identity owned by the Product bounded context.
 *
 * <p>SKU, description, commercial offering, and product lifecycle remain
 * outside this association. Inventory keeps its own operational SKU on
 * {@code InventoryItem}; this link provides identity correlation only.</p>
 */
public record InventoryProductLink(
        String tenantId,
        ItemId inventoryItemId,
        ProductReference productReference,
        Instant linkedAt,
        int version
) {
    public InventoryProductLink {
        Objects.requireNonNull(tenantId, "tenantId cannot be null");
        if (tenantId.isBlank()) {
            throw new IllegalArgumentException("tenantId cannot be blank");
        }
        Objects.requireNonNull(inventoryItemId, "inventoryItemId cannot be null");
        Objects.requireNonNull(productReference, "productReference cannot be null");
        Objects.requireNonNull(linkedAt, "linkedAt cannot be null");
        if (version < 1) {
            throw new IllegalArgumentException("version must be at least 1");
        }
    }

    public static InventoryProductLink create(
            String tenantId,
            ItemId inventoryItemId,
            ProductReference productReference,
            Instant linkedAt
    ) {
        return new InventoryProductLink(tenantId, inventoryItemId, productReference, linkedAt, 1);
    }
}
