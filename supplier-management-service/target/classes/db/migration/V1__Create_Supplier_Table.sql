-- Create suppliers table
CREATE TABLE suppliers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    description VARCHAR(500),
    contact_person VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    phone VARCHAR(20),
    mobile VARCHAR(20),
    address VARCHAR(500),
    city VARCHAR(100),
    state VARCHAR(100),
    postal_code VARCHAR(20),
    country VARCHAR(100),
    website VARCHAR(100),
    tax_id VARCHAR(50),
    payment_terms ENUM('NET_15', 'NET_30', 'NET_45', 'NET_60', 'COD', 'PREPAID'),
    lead_time_days INT NOT NULL DEFAULT 0,
    minimum_order_value DECIMAL(12,2),
    rating DECIMAL(3,2) NOT NULL DEFAULT 3.0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    -- Indexes for performance
    INDEX idx_supplier_email (email),
    INDEX idx_supplier_active (is_active),
    INDEX idx_supplier_rating (rating),
    INDEX idx_supplier_created (created_at),

    -- Check constraints
    CONSTRAINT chk_supplier_rating CHECK (rating >= 0.0 AND rating <= 5.0),
    CONSTRAINT chk_supplier_lead_time CHECK (lead_time_days >= 0),
    CONSTRAINT chk_supplier_min_order CHECK (minimum_order_value >= 0)
);

-- Insert sample suppliers
INSERT INTO suppliers (name, description, contact_person, email, phone, mobile, address, city, state, postal_code, country, website, tax_id, payment_terms, lead_time_days, minimum_order_value, rating, is_active) VALUES
('TechCorp Supplies', 'Leading technology and electronics supplier', 'John Smith', 'john@techcorp.com', '+1-555-0101', '+1-555-0199', '123 Tech Street', 'San Francisco', 'CA', '94105', 'USA', 'www.techcorp.com', 'TC123456', 'NET_30', 7, 500.00, 4.5, TRUE),
('Global Parts Inc', 'Industrial and mechanical parts supplier', 'Sarah Johnson', 'sarah@globalparts.com', '+1-555-0102', '+1-555-0198', '456 Industrial Blvd', 'Chicago', 'IL', '60601', 'USA', 'www.globalparts.com', 'GP789012', 'NET_45', 10, 1000.00, 4.2, TRUE),
('Office Essentials Ltd', 'Office supplies and stationery', 'Mike Davis', 'mike@officeessentials.com', '+1-555-0103', '+1-555-0197', '789 Business Ave', 'New York', 'NY', '10001', 'USA', 'www.officeessentials.com', 'OE345678', 'NET_15', 3, 100.00, 4.8, TRUE),
('Fashion Forward', 'Clothing and apparel supplier', 'Emma Wilson', 'emma@fashionforward.com', '+1-555-0104', '+1-555-0196', '321 Fashion District', 'Los Angeles', 'CA', '90210', 'USA', 'www.fashionforward.com', 'FF901234', 'NET_30', 14, 750.00, 3.9, TRUE),
('Home & Garden Co', 'Home improvement and garden supplies', 'David Brown', 'david@homeandgarden.com', '+1-555-0105', '+1-555-0195', '654 Garden Way', 'Seattle', 'WA', '98101', 'USA', 'www.homeandgarden.com', 'HG567890', 'NET_60', 5, 200.00, 4.1, TRUE),
('Sports Gear Pro', 'Sports equipment and apparel', 'Lisa Garcia', 'lisa@sportsgearpro.com', '+1-555-0106', '+1-555-0194', '987 Sports Complex', 'Denver', 'CO', '80202', 'USA', 'www.sportsgearpro.com', 'SG123789', 'NET_30', 12, 300.00, 4.3, TRUE),
('Medical Supplies Plus', 'Medical and healthcare supplies', 'Dr. Robert Lee', 'robert@medsupplies.com', '+1-555-0107', '+1-555-0193', '147 Medical Center', 'Boston', 'MA', '02101', 'USA', 'www.medsupplies.com', 'MS456123', 'NET_15', 2, 1500.00, 4.7, TRUE),
('Auto Parts Direct', 'Automotive parts and accessories', 'Tom Anderson', 'tom@autopartsdirect.com', '+1-555-0108', '+1-555-0192', '258 Auto Mall', 'Detroit', 'MI', '48201', 'USA', 'www.autopartsdirect.com', 'AP789456', 'NET_45', 8, 400.00, 3.8, TRUE);