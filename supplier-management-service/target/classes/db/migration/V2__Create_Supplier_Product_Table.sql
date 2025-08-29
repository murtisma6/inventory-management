-- Create supplier_products table
CREATE TABLE supplier_products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    supplier_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    supplier_sku VARCHAR(50),
    supplier_price DECIMAL(10,2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'USD',
    minimum_order_quantity INT NOT NULL DEFAULT 1,
    lead_time_days INT NOT NULL DEFAULT 0,
    discount_percentage DECIMAL(5,2) DEFAULT 0.00,
    unit_of_measure VARCHAR(50),
    notes VARCHAR(500),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    -- Foreign key constraints
    CONSTRAINT fk_supplier_product_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(id),

    -- Check constraints
    CONSTRAINT chk_supplier_price CHECK (supplier_price > 0),
    CONSTRAINT chk_min_order_qty CHECK (minimum_order_quantity > 0),
    CONSTRAINT chk_lead_time CHECK (lead_time_days >= 0),
    CONSTRAINT chk_discount_pct CHECK (discount_percentage >= 0 AND discount_percentage <= 100),

    -- Indexes for performance
    INDEX idx_supplier_product_supplier (supplier_id),
    INDEX idx_supplier_product_product (product_id),
    INDEX idx_supplier_product_sku (supplier_sku),
    INDEX idx_supplier_product_price (supplier_price),
    INDEX idx_supplier_product_active (is_active),

    -- Unique constraint to ensure one supplier product per supplier-product combination
    UNIQUE KEY uk_supplier_product (supplier_id, product_id)
);

-- Insert sample supplier products (assuming product IDs from product catalog service)
INSERT INTO supplier_products (supplier_id, product_id, supplier_sku, supplier_price, currency, minimum_order_quantity, lead_time_days, discount_percentage, unit_of_measure, notes, is_active) VALUES
-- TechCorp Supplies (supplier_id = 1)
(1, 1, 'TC-WH-001', 35.00, 'USD', 10, 7, 5.00, 'Each', 'Bulk discount available for orders over 50 units', TRUE),
(1, 2, 'TC-CH-002', 6.50, 'USD', 25, 5, 3.00, 'Each', 'Standard charger model', TRUE),
(1, 3, 'TC-LP-003', 10.50, 'USD', 20, 4, 2.00, 'Each', 'Energy efficient LED lamp', TRUE),
(1, 4, 'TC-MS-004', 8.75, 'USD', 15, 3, 4.00, 'Each', 'Wireless optical mouse', TRUE),

-- Global Parts Inc (supplier_id = 2)
(2, 5, 'GP-TS-005', 5.25, 'USD', 50, 10, 7.50, 'Each', 'Cotton blend t-shirt', TRUE),
(2, 6, 'GP-JN-006', 18.00, 'USD', 20, 12, 5.00, 'Each', 'Denim jeans - various sizes', TRUE),
(2, 7, 'GP-JK-007', 30.00, 'USD', 10, 15, 8.00, 'Each', 'Winter jacket with insulation', TRUE),
(2, 8, 'GP-SH-008', 25.00, 'USD', 15, 8, 6.00, 'Pair', 'Running shoes - athletic grade', TRUE),

-- Office Essentials Ltd (supplier_id = 3)
(3, 9, 'OE-HS-009', 12.50, 'USD', 10, 3, 10.00, 'Each', 'Heavy duty garden hose', TRUE),
(3, 10, 'OE-PT-010', 3.25, 'USD', 100, 2, 15.00, 'Each', 'Ceramic plant pot', TRUE),
(3, 11, 'OE-ST-011', 15.75, 'USD', 5, 4, 5.00, 'Set', 'Basic tool set with case', TRUE),
(3, 12, 'OE-BL-012', 8.50, 'USD', 50, 2, 12.00, 'Each', 'LED light bulb - warm white', TRUE),

-- Fashion Forward (supplier_id = 4)
(4, 5, 'FF-TS-013', 6.00, 'USD', 30, 14, 4.00, 'Each', 'Designer cotton t-shirt', TRUE),
(4, 6, 'FF-JN-014', 22.50, 'USD', 15, 16, 3.00, 'Each', 'Premium denim jeans', TRUE),
(4, 7, 'FF-JK-015', 38.00, 'USD', 8, 18, 6.00, 'Each', 'Fashion winter jacket', TRUE),
(4, 8, 'FF-SH-016', 32.00, 'USD', 12, 10, 5.00, 'Pair', 'Designer running shoes', TRUE),

-- Home & Garden Co (supplier_id = 5)
(5, 9, 'HG-HS-017', 11.00, 'USD', 15, 5, 8.00, 'Each', 'Premium garden hose', TRUE),
(5, 10, 'HG-PT-018', 4.50, 'USD', 75, 3, 10.00, 'Each', 'Decorative plant pot', TRUE),
(5, 11, 'HG-ST-019', 18.00, 'USD', 8, 6, 4.00, 'Set', 'Professional tool set', TRUE),
(5, 12, 'HG-BL-020', 9.25, 'USD', 40, 2, 8.00, 'Each', 'Smart LED bulb', TRUE),

-- Sports Gear Pro (supplier_id = 6)
(6, 13, 'SG-MT-021', 10.50, 'USD', 20, 12, 6.00, 'Each', 'Non-slip yoga mat', TRUE),
(6, 14, 'SG-DB-022', 35.00, 'USD', 5, 14, 7.00, 'Set', 'Adjustable dumbbell set', TRUE),
(6, 15, 'SG-TT-023', 45.00, 'USD', 3, 16, 5.00, 'Each', '4-person camping tent', TRUE),
(6, 16, 'SG-BT-024', 8.75, 'USD', 25, 8, 4.00, 'Each', 'Insulated water bottle', TRUE),

-- Medical Supplies Plus (supplier_id = 7)
(7, 1, 'MS-WH-025', 45.00, 'USD', 5, 2, 2.00, 'Each', 'Medical grade wireless headphones', TRUE),
(7, 2, 'MS-CH-026', 9.00, 'USD', 10, 1, 3.00, 'Each', 'Medical device charger', TRUE),
(7, 3, 'MS-LP-027', 14.00, 'USD', 8, 2, 4.00, 'Each', 'Medical examination lamp', TRUE),
(7, 4, 'MS-MS-028', 12.00, 'USD', 12, 1, 5.00, 'Each', 'Medical grade mouse', TRUE),

-- Auto Parts Direct (supplier_id = 8)
(8, 11, 'AP-ST-029', 22.00, 'USD', 3, 8, 6.00, 'Set', 'Automotive tool set', TRUE),
(8, 12, 'AP-BL-030', 6.50, 'USD', 30, 5, 8.00, 'Each', 'Automotive LED bulb', TRUE),
(8, 13, 'AP-MT-031', 7.25, 'USD', 15, 6, 9.00, 'Each', 'Car floor mat', TRUE),
(8, 14, 'AP-DB-032', 28.00, 'USD', 4, 10, 7.00, 'Set', 'Car emergency tool set', TRUE);