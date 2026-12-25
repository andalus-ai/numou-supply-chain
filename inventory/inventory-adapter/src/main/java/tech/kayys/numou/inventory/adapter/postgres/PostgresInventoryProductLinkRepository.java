package tech.kayys.numou.inventory.adapter.postgres;

import tech.kayys.numou.inventory.domain.catalog.InventoryProductLink;
import tech.kayys.numou.inventory.domain.catalog.ProductReference;
import tech.kayys.numou.inventory.domain.inventory.ItemId;
import tech.kayys.numou.inventory.spi.InventoryProductLinkRepository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * PostgreSQL persistence adapter for tenant-scoped product identity links.
 * The tenant is fixed at construction and is included in every statement.
 */
public final class PostgresInventoryProductLinkRepository implements InventoryProductLinkRepository {
    private final DataSource dataSource;
    private final String tenantId;

    public PostgresInventoryProductLinkRepository(DataSource dataSource, String tenantId) {
        this.dataSource = Objects.requireNonNull(dataSource, "DataSource is required");
        Objects.requireNonNull(tenantId, "Tenant is required");
        this.tenantId = tenantId.trim();
        if (this.tenantId.isBlank() || this.tenantId.length() > 80) {
            throw new IllegalArgumentException("Tenant must contain 1..80 characters");
        }
    }

    @Override
    public InventoryProductLink save(InventoryProductLink link) {
        Objects.requireNonNull(link, "link");
        requireTenant(link.tenantId());
        return transaction(connection -> {
            try (PreparedStatement insert = connection.prepareStatement("""
                    INSERT INTO inventory_product_links
                        (tenant_id, inventory_item_id, product_reference, linked_at, version)
                    VALUES (?, ?, ?, ?, ?)
                    ON CONFLICT (tenant_id, inventory_item_id) DO NOTHING
                    """)) {
                insert.setString(1, tenantId);
                insert.setString(2, link.inventoryItemId().value());
                insert.setString(3, link.productReference().value());
                insert.setTimestamp(4, Timestamp.from(link.linkedAt()));
                insert.setInt(5, link.version());
                int inserted = insert.executeUpdate();
                if (inserted == 1 && link.version() != 1) {
                    throw new IllegalArgumentException("New inventory product links must start at version 1");
                }
            }

            InventoryProductLink persisted = selectByItem(connection, link.inventoryItemId(), true)
                    .orElseThrow(() -> new IllegalStateException("Inventory product link was not persisted"));
            if (!persisted.productReference().equals(link.productReference())) {
                throw new IllegalStateException("Inventory item is already linked to a different product; use replace");
            }
            return persisted;
        });
    }

    @Override
    public InventoryProductLink replace(
            String requestedTenantId,
            ItemId inventoryItemId,
            int expectedVersion,
            ProductReference replacement
    ) {
        requireTenant(requestedTenantId);
        Objects.requireNonNull(inventoryItemId, "inventoryItemId");
        Objects.requireNonNull(replacement, "replacement");
        if (expectedVersion < 1) {
            throw new IllegalArgumentException("expectedVersion must be at least 1");
        }
        return transaction(connection -> {
            try (PreparedStatement update = connection.prepareStatement("""
                    UPDATE inventory_product_links
                       SET product_reference = ?, linked_at = CURRENT_TIMESTAMP, version = version + 1
                     WHERE tenant_id = ? AND inventory_item_id = ? AND version = ?
                    RETURNING tenant_id, inventory_item_id, product_reference, linked_at, version
                    """)) {
                update.setString(1, replacement.value());
                update.setString(2, tenantId);
                update.setString(3, inventoryItemId.value());
                update.setInt(4, expectedVersion);
                try (ResultSet result = update.executeQuery()) {
                    if (!result.next()) {
                        throw new IllegalStateException("Inventory product link is missing or its version has changed");
                    }
                    return read(result);
                }
            }
        });
    }

    @Override
    public Optional<InventoryProductLink> findByInventoryItem(String requestedTenantId, ItemId inventoryItemId) {
        requireTenant(requestedTenantId);
        Objects.requireNonNull(inventoryItemId, "inventoryItemId");
        return transaction(connection -> selectByItem(connection, inventoryItemId, false));
    }

    @Override
    public List<InventoryProductLink> findByProductReference(
            String requestedTenantId,
            ProductReference productReference
    ) {
        requireTenant(requestedTenantId);
        Objects.requireNonNull(productReference, "productReference");
        return transaction(connection -> {
            List<InventoryProductLink> links = new ArrayList<>();
            try (PreparedStatement query = connection.prepareStatement("""
                    SELECT tenant_id, inventory_item_id, product_reference, linked_at, version
                      FROM inventory_product_links
                     WHERE tenant_id = ? AND product_reference = ?
                     ORDER BY inventory_item_id
                    """)) {
                query.setString(1, tenantId);
                query.setString(2, productReference.value());
                try (ResultSet result = query.executeQuery()) {
                    while (result.next()) {
                        links.add(read(result));
                    }
                }
            }
            return List.copyOf(links);
        });
    }

    private Optional<InventoryProductLink> selectByItem(
            Connection connection,
            ItemId itemId,
            boolean forUpdate
    ) throws SQLException {
        String sql = """
                SELECT tenant_id, inventory_item_id, product_reference, linked_at, version
                  FROM inventory_product_links
                 WHERE tenant_id = ? AND inventory_item_id = ?
                """ + (forUpdate ? " FOR UPDATE" : "");
        try (PreparedStatement query = connection.prepareStatement(sql)) {
            query.setString(1, tenantId);
            query.setString(2, itemId.value());
            try (ResultSet result = query.executeQuery()) {
                return result.next() ? Optional.of(read(result)) : Optional.empty();
            }
        }
    }

    private InventoryProductLink read(ResultSet result) throws SQLException {
        return new InventoryProductLink(
                result.getString("tenant_id"),
                ItemId.of(result.getString("inventory_item_id")),
                ProductReference.of(result.getString("product_reference")),
                result.getTimestamp("linked_at").toInstant(),
                result.getInt("version")
        );
    }

    private void requireTenant(String requestedTenantId) {
        Objects.requireNonNull(requestedTenantId, "Tenant is required");
        if (!tenantId.equals(requestedTenantId.trim())) {
            throw new SecurityException("Repository tenant does not match requested tenant");
        }
    }

    private <T> T transaction(SqlWork<T> work) {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try {
                T result = work.execute(connection);
                connection.commit();
                return result;
            } catch (RuntimeException | SQLException failure) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackFailure) {
                    failure.addSuppressed(rollbackFailure);
                }
                if (failure instanceof RuntimeException runtime) {
                    throw runtime;
                }
                throw new IllegalStateException("Inventory product link persistence failed", failure);
            }
        } catch (SQLException failure) {
            throw new IllegalStateException("Unable to access inventory product link storage", failure);
        }
    }

    @FunctionalInterface
    private interface SqlWork<T> {
        T execute(Connection connection) throws SQLException;
    }
}
