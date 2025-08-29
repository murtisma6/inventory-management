-- Create locations table
CREATE TABLE locations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    type ENUM('WAREHOUSE', 'STORE', 'DISTRIBUTION_CENTER', 'SUPPLIER', 'TRANSIT') NOT NULL,
    address VARCHAR(500),
    contact_person VARCHAR(100),
    phone VARCHAR(20),
    email VARCHAR(100),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    -- Indexes for performance
    INDEX idx_location_type (type),
    INDEX idx_location_active (is_active)
);

-- Insert sample locations
INSERT INTO locations (name, type, address, contact_person, phone, email, is_active) VALUES
('Main Warehouse', 'WAREHOUSE', '123 Industrial Ave, City, State 12345', 'John Smith', '+1-555-0101', 'john.warehouse@company.com', TRUE),
('Downtown Store', 'STORE', '456 Main St, City, State 12345', 'Jane Doe', '+1-555-0102', 'jane.store@company.com', TRUE),
('North Distribution Center', 'DISTRIBUTION_CENTER', '789 Logistics Blvd, City, State 12345', 'Bob Johnson', '+1-555-0103', 'bob.distribution@company.com', TRUE),
('Supplier Hub', 'SUPPLIER', '321 Supplier Rd, City, State 12345', 'Alice Wilson', '+1-555-0104', 'alice.supplier@company.com', TRUE);