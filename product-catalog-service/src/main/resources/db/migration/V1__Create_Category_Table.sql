-- Create categories table
CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500),
    parent_category_id BIGINT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    -- Foreign key constraint for parent category
    CONSTRAINT fk_category_parent FOREIGN KEY (parent_category_id) REFERENCES categories(id),

    -- Indexes for performance
    INDEX idx_category_name (name),
    INDEX idx_category_active (is_active),
    INDEX idx_category_parent (parent_category_id)
);

-- Insert some default categories
INSERT INTO categories (name, description, is_active) VALUES
('Electronics', 'Electronic devices and accessories', TRUE),
('Clothing', 'Apparel and fashion items', TRUE),
('Home & Garden', 'Home improvement and garden supplies', TRUE),
('Sports & Outdoors', 'Sports equipment and outdoor gear', TRUE),
('Books & Media', 'Books, movies, music and digital media', TRUE),
('Health & Beauty', 'Health, beauty and personal care products', TRUE),
('Automotive', 'Automotive parts and accessories', TRUE),
('Office Supplies', 'Office and stationery supplies', TRUE);