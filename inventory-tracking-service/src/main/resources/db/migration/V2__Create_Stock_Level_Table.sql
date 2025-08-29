-- Create stock_levels table
CREATE TABLE stock_levels (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    location_id BIGINT NOT NULL,
    quantity_on_hand INT NOT NULL DEFAULT 0,
    quantity_reserved INT NOT NULL DEFAULT 0,
    quantity_available INT NOT NULL DEFAULT 0,
    unit_cost DECIMAL(10,2),
    last_updated TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    -- Foreign key constraints
    CONSTRAINT fk_stock_level_location FOREIGN KEY (location_id) REFERENCES locations(id),

    -- Check constraints
    CONSTRAINT chk_stock_quantity_on_hand CHECK (quantity_on_hand >= 0),
    CONSTRAINT chk_stock_quantity_reserved CHECK (quantity_reserved >= 0),
    CONSTRAINT chk_stock_quantity_available CHECK (quantity_available >= 0),

    -- Indexes for performance
    INDEX idx_stock_product (product_id),
    INDEX idx_stock_location (location_id),
    INDEX idx_stock_product_location (product_id, location_id),
    INDEX idx_stock_available (quantity_available),
    INDEX idx_stock_updated (last_updated),

    -- Unique constraint to ensure one stock level per product per location
    UNIQUE KEY uk_stock_product_location (product_id, location_id)
);

-- Insert sample stock levels (assuming product IDs from product catalog service)
-- Note: These product IDs should match those in the product catalog service
INSERT INTO stock_levels (product_id, location_id, quantity_on_hand, quantity_reserved, quantity_available, unit_cost, last_updated) VALUES
-- Main Warehouse stock
(1, 1, 150, 0, 150, 40.00, NOW()),  -- Wireless Headphones
(2, 1, 300, 0, 300, 7.50, NOW()),   -- Charger
(3, 1, 200, 0, 200, 12.00, NOW()),  -- LED Lamp
(4, 1, 250, 0, 250, 10.00, NOW()),  -- Wireless Mouse

-- Downtown Store stock
(1, 2, 25, 0, 25, 42.00, NOW()),    -- Wireless Headphones
(2, 2, 50, 0, 50, 8.00, NOW()),     -- Charger
(3, 2, 30, 0, 30, 13.00, NOW()),    -- LED Lamp
(4, 2, 40, 0, 40, 11.00, NOW()),    -- Wireless Mouse

-- Clothing items in Main Warehouse
(5, 1, 100, 0, 100, 6.00, NOW()),   -- Cotton T-Shirt
(6, 1, 75, 0, 75, 20.00, NOW()),    -- Denim Jeans
(7, 1, 50, 0, 50, 35.00, NOW()),    -- Winter Jacket
(8, 1, 80, 0, 80, 30.00, NOW()),    -- Running Shoes

-- Home & Garden items
(9, 1, 60, 0, 60, 15.00, NOW()),    -- Garden Hose
(10, 1, 200, 0, 200, 4.00, NOW()),  -- Indoor Plant Pot
(11, 1, 45, 0, 45, 18.00, NOW()),   -- Tool Set
(12, 1, 150, 0, 150, 10.00, NOW()), -- LED Light Bulbs

-- Sports & Outdoors
(13, 1, 80, 0, 80, 12.00, NOW()),   -- Yoga Mat
(14, 1, 30, 0, 30, 40.00, NOW()),   -- Dumbbell Set
(15, 1, 20, 0, 20, 50.00, NOW()),   -- Camping Tent
(16, 1, 100, 0, 100, 10.00, NOW()); -- Water Bottle