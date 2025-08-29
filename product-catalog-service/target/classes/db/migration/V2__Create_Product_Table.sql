-- Create products table
CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sku VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(2000),
    category_id BIGINT NOT NULL,
    unit_of_measure VARCHAR(20) NOT NULL,
    unit_cost DECIMAL(10,2),
    selling_price DECIMAL(10,2),
    min_stock_level INT NOT NULL DEFAULT 0,
    max_stock_level INT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    -- Foreign key constraint for category
    CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES categories(id),

    -- Check constraints
    CONSTRAINT chk_product_unit_cost CHECK (unit_cost > 0),
    CONSTRAINT chk_product_selling_price CHECK (selling_price > 0),
    CONSTRAINT chk_product_min_stock CHECK (min_stock_level >= 0),
    CONSTRAINT chk_product_max_stock CHECK (max_stock_level IS NULL OR max_stock_level > min_stock_level),

    -- Indexes for performance
    INDEX idx_product_sku (sku),
    INDEX idx_product_name (name),
    INDEX idx_product_category (category_id),
    INDEX idx_product_active (is_active),
    INDEX idx_product_created (created_at)
);

-- Insert sample products for Electronics category
INSERT INTO products (sku, name, description, category_id, unit_of_measure, unit_cost, selling_price, min_stock_level, max_stock_level, is_active) VALUES
('ELE-001', 'Wireless Bluetooth Headphones', 'High-quality wireless headphones with noise cancellation', 1, 'PIECE', 45.00, 89.99, 10, 100, TRUE),
('ELE-002', 'Smartphone Charger', 'Fast charging USB-C cable for smartphones', 1, 'PIECE', 8.50, 19.99, 25, 200, TRUE),
('ELE-003', 'LED Desk Lamp', 'Adjustable LED desk lamp with USB charging port', 1, 'PIECE', 15.00, 34.99, 15, 80, TRUE),
('ELE-004', 'Wireless Mouse', 'Ergonomic wireless optical mouse', 1, 'PIECE', 12.00, 29.99, 20, 150, TRUE);

-- Insert sample products for Clothing category
INSERT INTO products (sku, name, description, category_id, unit_of_measure, unit_cost, selling_price, min_stock_level, max_stock_level, is_active) VALUES
('CLT-001', 'Cotton T-Shirt', 'Comfortable 100% cotton t-shirt in various colors', 2, 'PIECE', 8.00, 19.99, 30, 200, TRUE),
('CLT-002', 'Denim Jeans', 'Classic fit denim jeans', 2, 'PIECE', 25.00, 59.99, 20, 100, TRUE),
('CLT-003', 'Winter Jacket', 'Warm waterproof winter jacket', 2, 'PIECE', 40.00, 99.99, 15, 75, TRUE),
('CLT-004', 'Running Shoes', 'Lightweight running shoes for athletes', 2, 'PAIR', 35.00, 79.99, 25, 120, TRUE);

-- Insert sample products for Home & Garden category
INSERT INTO products (sku, name, description, category_id, unit_of_measure, unit_cost, selling_price, min_stock_level, max_stock_level, is_active) VALUES
('HAG-001', 'Garden Hose', '50ft expandable garden hose with spray nozzle', 3, 'PIECE', 18.00, 39.99, 12, 60, TRUE),
('HAG-002', 'Indoor Plant Pot', 'Ceramic indoor plant pot, 6-inch diameter', 3, 'PIECE', 6.00, 14.99, 40, 300, TRUE),
('HAG-003', 'Tool Set', '24-piece household tool set', 3, 'SET', 22.00, 49.99, 18, 90, TRUE),
('HAG-004', 'LED Light Bulbs', 'Energy-efficient LED light bulbs, pack of 4', 3, 'PACK', 12.00, 24.99, 35, 200, TRUE);

-- Insert sample products for Sports & Outdoors category
INSERT INTO products (sku, name, description, category_id, unit_of_measure, unit_cost, selling_price, min_stock_level, max_stock_level, is_active) VALUES
('SPO-001', 'Yoga Mat', 'Non-slip yoga mat, 6mm thick', 4, 'PIECE', 14.00, 29.99, 20, 100, TRUE),
('SPO-002', 'Dumbbell Set', 'Adjustable dumbbell set 5-25 lbs', 4, 'SET', 45.00, 99.99, 10, 50, TRUE),
('SPO-003', 'Camping Tent', '4-person waterproof camping tent', 4, 'PIECE', 55.00, 129.99, 8, 40, TRUE),
('SPO-004', 'Water Bottle', 'Insulated stainless steel water bottle', 4, 'PIECE', 12.00, 24.99, 30, 150, TRUE);

-- Insert sample products for Books & Media category
INSERT INTO products (sku, name, description, category_id, unit_of_measure, unit_cost, selling_price, min_stock_level, max_stock_level, is_active) VALUES
('BKM-001', 'Programming Guide', 'Comprehensive programming tutorial book', 5, 'PIECE', 25.00, 49.99, 15, 80, TRUE),
('BKM-002', 'Cookbook', 'Healthy recipes cookbook', 5, 'PIECE', 18.00, 34.99, 20, 100, TRUE),
('BKM-003', 'DVD Movie Collection', 'Classic movies DVD collection', 5, 'SET', 30.00, 69.99, 12, 60, TRUE),
('BKM-004', 'Music CD', 'Popular music album CD', 5, 'PIECE', 8.00, 16.99, 25, 150, TRUE);