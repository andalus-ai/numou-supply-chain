package tech.kayys.numou.inventory.domain.catalog;

import java.util.Objects;

/**
 * Opaque reference to a product owned by the canonical Numou Product context.
 *
 * <p>Inventory deliberately does not depend on Commerce's product classes or
 * copy the product aggregate. The value is the stable identifier supplied by
 * the product-owning context and is treated as opaque here.</p>
 */
public record ProductReference(String value) {
    public ProductReference {
        Objects.requireNonNull(value, "Product reference cannot be null");
        value = value.trim();
        if (value.isBlank()) {
            throw new IllegalArgumentException("Product reference cannot be blank");
        }
    }

    public static ProductReference of(String value) {
        return new ProductReference(value);
    }
}
