package tech.kayys.numou.inventory.domain;

import org.junit.jupiter.api.Test;
import tech.kayys.numou.foundation.domain.valueobject.Money;
import tech.kayys.numou.foundation.domain.valueobject.Quantity;
import tech.kayys.numou.foundation.domain.valueobject.Unit;
import tech.kayys.numou.inventory.domain.inventory.*;
import tech.kayys.numou.inventory.domain.reservation.*;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InventoryFoundationValueObjectCompatibilityTest {

    @Test
    void itemExposesItsBaseUnitUsingFoundationPrimitive() {
        InventoryItem item = new InventoryItem(
                ItemId.of("item-1"), "SKU-1", "Widget",
                ValuationMethod.FIFO, TrackingMethod.NONE, "pcs");

        assertEquals(Unit.of("pcs"), item.measurementUnit());
    }

    @Test
    void itemRejectsBlankBaseUnit() {
        assertThrows(IllegalArgumentException.class, () -> new InventoryItem(
                ItemId.of("item-1"), "SKU-1", "Widget",
                ValuationMethod.FIFO, TrackingMethod.NONE, "  "));
    }

    @Test
    void reservationExposesPositiveQuantityUsingFoundationPrimitive() {
        InventoryReservation reservation = InventoryReservation.create(
                "tenant-a", ItemId.of("item-1"), WarehouseId.of("warehouse-1"),
                new BigDecimal("2.50"), "kg", "PO-1", null);

        assertEquals(Quantity.of(new BigDecimal("2.50"), Unit.of("kg")),
                reservation.reservedQuantity());
    }

    @Test
    void movementExposesUnitCostUsingSharedMoneyPrimitive() {
        InventoryMovement movement = new InventoryMovement(
                MovementId.generate(), ItemId.of("item-1"), WarehouseId.of("warehouse-1"),
                MovementType.RECEIPT, new BigDecimal("2"), new BigDecimal("12.50"),
                "idr", "GRN-1", Instant.now());

        assertEquals(Money.of(new BigDecimal("12.50"), "IDR"), movement.unitCostMoney());
    }
}
