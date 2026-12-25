package tech.kayys.numou.inventory.adapter.postgres;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import tech.kayys.numou.inventory.domain.catalog.InventoryProductLink;
import tech.kayys.numou.inventory.domain.catalog.ProductReference;
import tech.kayys.numou.inventory.domain.inventory.ItemId;
import tech.kayys.numou.inventory.domain.inventory.InventoryItem;
import tech.kayys.numou.inventory.domain.inventory.ValuationMethod;
import tech.kayys.numou.inventory.domain.inventory.TrackingMethod;

import javax.sql.DataSource;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers(disabledWithoutDocker = true)
class PostgresInventoryProductLinkRepositoryTest {
    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    private DataSource dataSource;
    private PostgresInventoryProductLinkRepository tenantA;
    private ItemId item;

    @BeforeEach
    void setUp() {
        PGSimpleDataSource ds = new PGSimpleDataSource();
        ds.setURL(POSTGRES.getJdbcUrl());
        ds.setUser(POSTGRES.getUsername());
        ds.setPassword(POSTGRES.getPassword());
        dataSource = ds;
        Flyway.configure().dataSource(ds).locations("classpath:db/migration").load().migrate();
        tenantA = new PostgresInventoryProductLinkRepository(ds, "tenant-a");
        item = ItemId.of("item-" + UUID.randomUUID());
        registerItem(ds, "tenant-a", item);
    }

    @Test
    void saveIsIdempotentAndDoesNotSilentlyReplaceAnExistingProduct() {
        InventoryProductLink first = link("tenant-a", item, "product-1");
        InventoryProductLink persisted = tenantA.save(first);
        InventoryProductLink replay = tenantA.save(link("tenant-a", item, "product-1"));

        assertEquals(persisted, replay);
        assertThrows(IllegalStateException.class, () -> tenantA.save(link("tenant-a", item, "product-2")));
        assertEquals("product-1", tenantA.findByInventoryItem("tenant-a", item).orElseThrow()
                .productReference().value());
    }

    @Test
    void replacementUsesOptimisticVersionAndIncrementsVersion() {
        tenantA.save(link("tenant-a", item, "product-1"));

        InventoryProductLink replaced = tenantA.replace(
                "tenant-a", item, 1, ProductReference.of("product-2"));

        assertEquals("product-2", replaced.productReference().value());
        assertEquals(2, replaced.version());
        assertThrows(IllegalStateException.class,
                () -> tenantA.replace("tenant-a", item, 1, ProductReference.of("product-3")));
    }

    @Test
    void queriesAndWritesAreTenantBound() {
        assertThrows(SecurityException.class,
                () -> tenantA.findByInventoryItem("tenant-b", item));
        assertThrows(SecurityException.class,
                () -> tenantA.save(link("tenant-b", item, "product-1")));

        PostgresInventoryProductLinkRepository tenantB =
                new PostgresInventoryProductLinkRepository(dataSource, "tenant-b");
        assertTrue(tenantB.findByInventoryItem("tenant-b", item).isEmpty());
        assertTrue(tenantB.findByProductReference("tenant-b", ProductReference.of("product-1")).isEmpty());
    }

    @Test
    void productReferenceCanResolveToMultipleInventoryItemsWithinTenant() {
        ItemId secondItem = ItemId.of("item-" + UUID.randomUUID());
        registerItem(dataSource, "tenant-a", secondItem);
        tenantA.save(link("tenant-a", item, "shared-product"));
        tenantA.save(link("tenant-a", secondItem, "shared-product"));

        assertEquals(2, tenantA.findByProductReference("tenant-a",
                ProductReference.of("shared-product")).size());
    }

    private InventoryProductLink link(String tenant, ItemId itemId, String product) {
        return InventoryProductLink.create(tenant, itemId, ProductReference.of(product), Instant.parse("2026-01-01T00:00:00Z"));
    }

    private void registerItem(DataSource ds, String tenant, ItemId itemId) {
        try (var connection = ds.getConnection();
             var statement = connection.prepareStatement("""
                     INSERT INTO inventory_items
                         (tenant_id, item_id, sku, name, valuation_method, tracking_method, uom)
                     VALUES (?, ?, ?, ?, 'FIFO', 'NONE', 'EA')
                     """)) {
            statement.setString(1, tenant);
            statement.setString(2, itemId.value());
            statement.setString(3, "SKU-" + itemId.value());
            statement.setString(4, "Test item");
            statement.executeUpdate();
        } catch (Exception failure) {
            throw new IllegalStateException(failure);
        }
    }
}
