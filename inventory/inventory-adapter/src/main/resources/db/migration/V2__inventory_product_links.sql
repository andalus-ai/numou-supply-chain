-- Product identity is owned by the Product context; Inventory stores only an opaque reference.
-- Tenant + inventory item is the association identity. A product may map to multiple stock items.
CREATE TABLE IF NOT EXISTS inventory_product_links (
    tenant_id VARCHAR(80) NOT NULL,
    inventory_item_id VARCHAR(200) NOT NULL,
    product_reference VARCHAR(300) NOT NULL,
    linked_at TIMESTAMPTZ NOT NULL,
    version INTEGER NOT NULL CHECK (version >= 1),
    PRIMARY KEY (tenant_id, inventory_item_id),
    FOREIGN KEY (tenant_id, inventory_item_id)
        REFERENCES inventory_items (tenant_id, item_id)
        ON DELETE RESTRICT
);

CREATE INDEX IF NOT EXISTS ix_inventory_product_links_product
    ON inventory_product_links (tenant_id, product_reference, inventory_item_id);
