package tech.kayys.numou.inventory.spi;

import tech.kayys.numou.inventory.domain.catalog.InventoryProductLink;
import tech.kayys.numou.inventory.domain.catalog.ProductReference;
import tech.kayys.numou.inventory.domain.inventory.ItemId;

import java.util.List;
import java.util.Optional;

/**
 * Persistence port for tenant-scoped inventory-to-product identity links.
 *
 * <p>Implementations must enforce one canonical product link per
 * (tenantId, inventoryItemId), use optimistic/version checks when replacing
 * a link, and never assume product references are globally unique across
 * tenants. A product may resolve to multiple inventory items (for example,
 * separately stocked variants or pack configurations).</p>
 */
public interface InventoryProductLinkRepository {

    /**
     * Creates or updates a link. Repeating the exact same link must be
     * idempotent; attempting to silently replace a different product reference
     * for the same tenant/item must fail with a conflict.
     */
    InventoryProductLink save(InventoryProductLink link);

    /**
     * Explicitly changes the canonical product association using optimistic
     * concurrency. Implementations must compare expectedVersion atomically
     * and increment the persisted link version.
     */
    InventoryProductLink replace(
            String tenantId,
            ItemId inventoryItemId,
            int expectedVersion,
            ProductReference replacement
    );

    Optional<InventoryProductLink> findByInventoryItem(String tenantId, ItemId inventoryItemId);

    List<InventoryProductLink> findByProductReference(String tenantId, ProductReference productReference);
}
