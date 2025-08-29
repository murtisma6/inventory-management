-- Create stock_movements table
CREATE TABLE stock_movements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    location_id BIGINT NOT NULL,
    movement_type ENUM('STOCK_IN', 'STOCK_OUT', 'ADJUSTMENT', 'TRANSFER_IN', 'TRANSFER_OUT', 'RETURN', 'DAMAGE', 'RESERVATION', 'RELEASE_RESERVATION') NOT NULL,
    quantity INT NOT NULL,
    unit_cost DECIMAL(10,2),
    total_value DECIMAL(12,2),
    reference_number VARCHAR(50),
    reference_type VARCHAR(20),
    notes VARCHAR(500),
    performed_by VARCHAR(100),
    movement_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Foreign key constraints
    CONSTRAINT fk_stock_movement_location FOREIGN KEY (location_id) REFERENCES locations(id),

    -- Check constraints
    CONSTRAINT chk_movement_quantity CHECK (quantity > 0),

    -- Indexes for performance
    INDEX idx_movement_product (product_id),
    INDEX idx_movement_location (location_id),
    INDEX idx_movement_type (movement_type),
    INDEX idx_movement_reference (reference_number),
    INDEX idx_movement_date (movement_date),
    INDEX idx_movement_created (created_at)
);

-- Insert sample stock movements
INSERT INTO stock_movements (product_id, location_id, movement_type, quantity, unit_cost, total_value, reference_number, reference_type, notes, performed_by, movement_date) VALUES
-- Initial stock receipts
(1, 1, 'STOCK_IN', 150, 40.00, 6000.00, 'PO-001', 'PURCHASE_ORDER', 'Initial stock receipt from supplier', 'system', '2024-01-01 09:00:00'),
(2, 1, 'STOCK_IN', 300, 7.50, 2250.00, 'PO-002', 'PURCHASE_ORDER', 'Initial stock receipt from supplier', 'system', '2024-01-01 09:15:00'),
(3, 1, 'STOCK_IN', 200, 12.00, 2400.00, 'PO-003', 'PURCHASE_ORDER', 'Initial stock receipt from supplier', 'system', '2024-01-01 09:30:00'),
(4, 1, 'STOCK_IN', 250, 10.00, 2500.00, 'PO-004', 'PURCHASE_ORDER', 'Initial stock receipt from supplier', 'system', '2024-01-01 09:45:00'),

-- Stock transfers to store
(1, 1, 'TRANSFER_OUT', 25, 40.00, 1000.00, 'TRF-001', 'TRANSFER', 'Transfer to Downtown Store', 'john.smith', '2024-01-02 10:00:00'),
(1, 2, 'TRANSFER_IN', 25, 40.00, 1000.00, 'TRF-001', 'TRANSFER', 'Transfer from Main Warehouse', 'john.smith', '2024-01-02 10:30:00'),
(2, 1, 'TRANSFER_OUT', 50, 7.50, 375.00, 'TRF-002', 'TRANSFER', 'Transfer to Downtown Store', 'john.smith', '2024-01-02 11:00:00'),
(2, 2, 'TRANSFER_IN', 50, 7.50, 375.00, 'TRF-002', 'TRANSFER', 'Transfer from Main Warehouse', 'john.smith', '2024-01-02 11:30:00'),

-- Stock adjustments
(3, 1, 'ADJUSTMENT', 10, 12.00, 120.00, 'ADJ-001', 'ADJUSTMENT', 'Inventory count adjustment', 'jane.doe', '2024-01-03 14:00:00'),
(4, 1, 'DAMAGE', 5, 10.00, 50.00, 'DMG-001', 'DAMAGE', 'Damaged during handling', 'bob.johnson', '2024-01-04 16:00:00'),

-- Customer returns
(1, 2, 'RETURN', 2, 42.00, 84.00, 'RTN-001', 'RETURN', 'Customer return - defective product', 'alice.wilson', '2024-01-05 12:00:00'),
(2, 2, 'RETURN', 1, 8.00, 8.00, 'RTN-002', 'RETURN', 'Customer return - wrong item', 'alice.wilson', '2024-01-05 13:00:00'),

-- Stock reservations (for pending orders)
(1, 2, 'RESERVATION', 3, 42.00, 126.00, 'ORD-001', 'ORDER', 'Reservation for order #12345', 'system', '2024-01-06 09:00:00'),
(3, 2, 'RESERVATION', 2, 13.00, 26.00, 'ORD-002', 'ORDER', 'Reservation for order #12346', 'system', '2024-01-06 09:15:00'),

-- Release reservations (when orders are fulfilled)
(1, 2, 'RELEASE_RESERVATION', 3, 42.00, 126.00, 'ORD-001', 'ORDER', 'Order fulfilled - release reservation', 'system', '2024-01-07 10:00:00'),
(3, 2, 'RELEASE_RESERVATION', 2, 13.00, 26.00, 'ORD-002', 'ORDER', 'Order fulfilled - release reservation', 'system', '2024-01-07 10:15:00'),

-- Stock outs (sales)
(1, 2, 'STOCK_OUT', 3, 42.00, 126.00, 'ORD-001', 'ORDER', 'Sale to customer', 'system', '2024-01-07 10:00:00'),
(3, 2, 'STOCK_OUT', 2, 13.00, 26.00, 'ORD-002', 'ORDER', 'Sale to customer', 'system', '2024-01-07 10:15:00');