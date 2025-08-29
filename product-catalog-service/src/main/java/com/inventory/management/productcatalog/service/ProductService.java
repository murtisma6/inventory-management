package com.inventory.management.productcatalog.service;

import com.inventory.management.productcatalog.dto.ProductDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

/**
 * Product Service Interface
 *
 * Defines business operations for product management.
 */
public interface ProductService {

    /**
     * Create a new product
     */
    ProductDto createProduct(ProductDto.CreateProductDto createProductDto);

    /**
     * Update an existing product
     */
    ProductDto updateProduct(Long id, ProductDto.UpdateProductDto updateProductDto);

    /**
     * Delete a product by ID
     */
    void deleteProduct(Long id);

    /**
     * Get product by ID
     */
    ProductDto getProductById(Long id);

    /**
     * Get product by SKU
     */
    ProductDto getProductBySku(String sku);

    /**
     * Get all products
     */
    List<ProductDto> getAllProducts();

    /**
     * Get products with pagination
     */
    Page<ProductDto> getProducts(Pageable pageable);

    /**
     * Get active products
     */
    List<ProductDto> getActiveProducts();

    /**
     * Get active products with pagination
     */
    Page<ProductDto> getActiveProducts(Pageable pageable);

    /**
     * Get products by category
     */
    List<ProductDto> getProductsByCategory(Long categoryId);

    /**
     * Get products by category with pagination
     */
    Page<ProductDto> getProductsByCategory(Long categoryId, Pageable pageable);

    /**
     * Search products by multiple criteria
     */
    Page<ProductDto> searchProducts(String name, String sku, Long categoryId,
                                   BigDecimal minPrice, BigDecimal maxPrice,
                                   Boolean isActive, Pageable pageable);

    /**
     * Search products by name
     */
    List<ProductDto> searchProductsByName(String name);

    /**
     * Get products by price range
     */
    List<ProductDto> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice);

    /**
     * Get products by price range with pagination
     */
    Page<ProductDto> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);

    /**
     * Activate/deactivate product
     */
    ProductDto toggleProductStatus(Long id);

    /**
     * Check if product exists by ID
     */
    boolean existsById(Long id);

    /**
     * Check if product exists by SKU
     */
    boolean existsBySku(String sku);

    /**
     * Update product pricing
     */
    ProductDto updateProductPricing(Long id, BigDecimal unitCost, BigDecimal sellingPrice);

    /**
     * Update product stock levels
     */
    ProductDto updateProductStockLevels(Long id, Integer minStockLevel, Integer maxStockLevel);

    /**
     * Get products with low stock indicators
     */
    List<ProductDto> getProductsWithStockManagement();

    /**
     * Get product statistics
     */
    ProductStatistics getProductStatistics();

    /**
     * Bulk update product status
     */
    void bulkUpdateProductStatus(List<Long> productIds, Boolean isActive);

    /**
     * Get recently added products
     */
    List<ProductDto> getRecentlyAddedProducts(int limit);

    /**
     * Get products by unit of measure
     */
    List<ProductDto> getProductsByUnitOfMeasure(String unitOfMeasure);

    /**
     * Validate product data
     */
    void validateProductData(ProductDto.CreateProductDto productDto);

    /**
     * Product Statistics DTO
     */
    interface ProductStatistics {
        Long getTotalProducts();
        Long getActiveProducts();
        Long getInactiveProducts();
        BigDecimal getAverageSellingPrice();
        BigDecimal getMinSellingPrice();
        BigDecimal getMaxSellingPrice();
    }
}