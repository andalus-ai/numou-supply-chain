package tech.kayys.numou.inventory.domain.inventory;

import tech.kayys.numou.foundation.domain.valueobject.Unit;

import java.util.Objects;

/**
 * Root definition of an inventory catalog item.
 */
public record InventoryItem(
        ItemId id,
        String sku,
        String name,
        ValuationMethod valuationMethod,
        TrackingMethod trackingMethod,
        String uom
) {
    public InventoryItem {
        Objects.requireNonNull(id);
        Objects.requireNonNull(sku);
        Objects.requireNonNull(name);
        Objects.requireNonNull(valuationMethod);
        Objects.requireNonNull(trackingMethod);
        Objects.requireNonNull(uom);
        if (uom.isBlank()) throw new IllegalArgumentException("uom must not be blank");
    }

    /**
     * Shared foundation representation of this item's base stock unit.
     * Unit conversion and the governed UOM catalog remain inventory capabilities.
     */
    public Unit measurementUnit() {
        return Unit.of(uom);
    }
}
