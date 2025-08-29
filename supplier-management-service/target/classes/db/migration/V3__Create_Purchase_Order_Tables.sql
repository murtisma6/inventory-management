-- Create purchase_orders table
CREATE TABLE purchase_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_number VARCHAR(50) NOT NULL UNIQUE,
    supplier_id BIGINT NOT NULL,
    status ENUM('DRAFT', 'PENDING_APPROVAL', 'APPROVED', 'ORDERED', 'PARTIALLY_RECEIVED', 'RECEIVED', 'CANCELLED', 'REJECTED') NOT NULL DEFAULT 'DRAFT',
    order_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expected_delivery_date TIMESTAMP,
    actual_delivery_date TIMESTAMP,
    shipping_address VARCHAR(500),
    payment_terms ENUM('NET_15', 'NET_30', 'NET_45', 'NET_60', 'COD', 'PREPAID'),
    payment_method VARCHAR(100),
    subtotal_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    tax_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    shipping_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    discount_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    total_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    notes VARCHAR(1000),
    created_by VARCHAR(100),
    approved_by VARCHAR(100),
    approved_at TIMESTAMP,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    -- Foreign key constraints
    CONSTRAINT fk_purchase_order_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(id),

    -- Check constraints
    CONSTRAINT chk_po_subtotal CHECK (subtotal_amount >= 0),
    CONSTRAINT chk_po_tax CHECK (tax_amount >= 0),
    CONSTRAINT chk_po_shipping CHECK (shipping_amount >= 0),
    CONSTRAINT chk_po_discount CHECK (discount_amount >= 0),
    CONSTRAINT chk_po_total CHECK (total_amount >= 0),

    -- Indexes for performance
    INDEX idx_po_supplier (supplier_id),
    INDEX idx_po_number (order_number),
    INDEX idx_po_status (status),
    INDEX idx_po_date (order_date),
    INDEX idx_po_due (expected_delivery_date),
    INDEX idx_po_created (created_at)
);

-- Create purchase_order_items table
CREATE TABLE purchase_order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    purchase_order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    product_name VARCHAR(255),
    product_sku VARCHAR(50),
    supplier_sku VARCHAR(100),
    quantity INT NOT NULL,
    quantity_received INT NOT NULL DEFAULT 0,
    unit_price DECIMAL(10,2) NOT NULL,
    total_amount DECIMAL(12,2),
    unit_of_measure VARCHAR(20),
    status ENUM('PENDING', 'PARTIALLY_RECEIVED', 'RECEIVED', 'CANCELLED', 'BACKORDERED') NOT NULL DEFAULT 'PENDING',
    expected_delivery_date TIMESTAMP,
    actual_delivery_date TIMESTAMP,
    notes VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    -- Foreign key constraints
    CONSTRAINT fk_poi_purchase_order FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders(id) ON DELETE CASCADE,

    -- Check constraints
    CONSTRAINT chk_poi_quantity CHECK (quantity > 0),
    CONSTRAINT chk_poi_quantity_received CHECK (quantity_received >= 0),
    CONSTRAINT chk_poi_unit_price CHECK (unit_price > 0),

    -- Indexes for performance
    INDEX idx_poi_order (purchase_order_id),
    INDEX idx_poi_product (product_id),
    INDEX idx_poi_status (status)
);

-- Insert sample purchase orders
INSERT INTO purchase_orders (order_number, supplier_id, status, order_date, expected_delivery_date, shipping_address, payment_terms, payment_method, subtotal_amount, tax_amount, shipping_amount, discount_amount, total_amount, notes, created_by, is_active) VALUES
('PO-2024-001', 1, 'RECEIVED', '2024-01-01 09:00:00', '2024-01-08 09:00:00', '123 Main St, City, State 12345', 'NET_30', 'Bank Transfer', 1500.00, 120.00, 50.00, 0.00, 1670.00, 'Initial electronics order', 'john.doe', TRUE),
('PO-2024-002', 2, 'PARTIALLY_RECEIVED', '2024-01-02 10:00:00', '2024-01-12 10:00:00', '456 Business Ave, City, State 12345', 'NET_45', 'Credit Card', 2500.00, 200.00, 75.00, 50.00, 2725.00, 'Clothing and apparel order', 'jane.smith', TRUE),
('PO-2024-003', 3, 'ORDERED', '2024-01-03 11:00:00', '2024-01-06 11:00:00', '789 Office Blvd, City, State 12345', 'NET_15', 'Check', 800.00, 64.00, 25.00, 0.00, 889.00, 'Office supplies order', 'bob.johnson', TRUE),
('PO-2024-004', 4, 'APPROVED', '2024-01-04 12:00:00', '2024-01-18 12:00:00', '321 Fashion St, City, State 12345', 'NET_30', 'Bank Transfer', 3200.00, 256.00, 100.00, 80.00, 3476.00, 'Fashion items bulk order', 'alice.wilson', TRUE),
('PO-2024-005', 5, 'DRAFT', '2024-01-05 13:00:00', '2024-01-10 13:00:00', '654 Garden Way, City, State 12345', 'NET_60', 'Cash on Delivery', 1200.00, 96.00, 40.00, 0.00, 1336.00, 'Home and garden supplies', 'tom.anderson', TRUE);

-- Insert sample purchase order items
INSERT INTO purchase_order_items (purchase_order_id, product_id, product_name, product_sku, supplier_sku, quantity, quantity_received, unit_price, total_amount, unit_of_measure, status, expected_delivery_date, actual_delivery_date, notes) VALUES
-- PO-2024-001 items
(1, 1, 'Wireless Headphones', 'WH-001', 'TC-WH-001', 20, 20, 35.00, 700.00, 'Each', 'RECEIVED', '2024-01-08 09:00:00', '2024-01-07 14:00:00', 'All items received in good condition'),
(1, 2, 'Charger', 'CH-002', 'TC-CH-002', 50, 50, 6.50, 325.00, 'Each', 'RECEIVED', '2024-01-08 09:00:00', '2024-01-07 14:00:00', 'All items received'),
(1, 3, 'LED Lamp', 'LP-003', 'TC-LP-003', 30, 30, 10.50, 315.00, 'Each', 'RECEIVED', '2024-01-08 09:00:00', '2024-01-07 14:00:00', 'All items received'),
(1, 4, 'Wireless Mouse', 'MS-004', 'TC-MS-004', 25, 25, 8.75, 218.75, 'Each', 'RECEIVED', '2024-01-08 09:00:00', '2024-01-07 14:00:00', 'All items received'),

-- PO-2024-002 items
(2, 5, 'Cotton T-Shirt', 'TS-005', 'GP-TS-005', 100, 80, 5.25, 525.00, 'Each', 'PARTIALLY_RECEIVED', '2024-01-12 10:00:00', NULL, '20 items backordered'),
(2, 6, 'Denim Jeans', 'JN-006', 'GP-JN-006', 40, 40, 18.00, 720.00, 'Each', 'RECEIVED', '2024-01-12 10:00:00', '2024-01-11 16:00:00', 'All items received'),
(2, 7, 'Winter Jacket', 'JK-007', 'GP-JK-007', 20, 20, 30.00, 600.00, 'Each', 'RECEIVED', '2024-01-12 10:00:00', '2024-01-11 16:00:00', 'All items received'),
(2, 8, 'Running Shoes', 'SH-008', 'GP-SH-008', 30, 30, 25.00, 750.00, 'Pair', 'RECEIVED', '2024-01-12 10:00:00', '2024-01-11 16:00:00', 'All items received'),

-- PO-2024-003 items
(3, 9, 'Garden Hose', 'HS-009', 'OE-HS-009', 15, 0, 12.50, 187.50, 'Each', 'PENDING', '2024-01-06 11:00:00', NULL, 'Order placed, awaiting delivery'),
(3, 10, 'Indoor Plant Pot', 'PT-010', 'OE-PT-010', 200, 0, 3.25, 650.00, 'Each', 'PENDING', '2024-01-06 11:00:00', NULL, 'Order placed, awaiting delivery'),
(3, 11, 'Tool Set', 'ST-011', 'OE-ST-011', 10, 0, 15.75, 157.50, 'Set', 'PENDING', '2024-01-06 11:00:00', NULL, 'Order placed, awaiting delivery'),

-- PO-2024-004 items
(4, 5, 'Cotton T-Shirt', 'TS-005', 'FF-TS-013', 150, 0, 6.00, 900.00, 'Each', 'PENDING', '2024-01-18 12:00:00', NULL, 'Bulk order for fashion line'),
(4, 6, 'Denim Jeans', 'JN-006', 'FF-JN-014', 80, 0, 22.50, 1800.00, 'Each', 'PENDING', '2024-01-18 12:00:00', NULL, 'Premium denim collection'),
(4, 7, 'Winter Jacket', 'JK-007', 'FF-JK-015', 25, 0, 38.00, 950.00, 'Each', 'PENDING', '2024-01-18 12:00:00', NULL, 'Designer winter collection'),

-- PO-2024-005 items
(5, 9, 'Garden Hose', 'HS-009', 'HG-HS-017', 25, 0, 11.00, 275.00, 'Each', 'PENDING', '2024-01-10 13:00:00', NULL, 'Draft order - needs approval'),
(5, 10, 'Indoor Plant Pot', 'PT-010', 'HG-PT-018', 150, 0, 4.50, 675.00, 'Each', 'PENDING', '2024-01-10 13:00:00', NULL, 'Draft order - needs approval'),
(5, 12, 'LED Light Bulbs', 'BL-012', 'HG-BL-020', 100, 0, 9.25, 925.00, 'Each', 'PENDING', '2024-01-10 13:00:00', NULL, 'Draft order - needs approval');