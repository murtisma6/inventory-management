package com.inventory.management.productcatalog.repository;

import com.inventory.management.productcatalog.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Product Repository
 *
 * Provides data access operations for Product entities.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Find product by SKU
     */
    Optional<Product> findBySku(String sku);

    /**
     * Find products by category ID
     */
    List<Product> findByCategoryId(Long categoryId);

    /**
     * Find products by category ID with pagination
     */
    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);

    /**
     * Find active products
     */
    List<Product> findByIsActiveTrue();

    /**
     * Find active products with pagination
     */
    Page<Product> findByIsActiveTrue(Pageable pageable);

    /**
     * Find inactive products
     */
    List<Product> findByIsActiveFalse();

    /**
     * Find products by name containing (case-insensitive)
     */
    List<Product> findByNameContainingIgnoreCase(String namePart);

    /**
     * Find products by name containing with pagination
     */
    Page<Product> findByNameContainingIgnoreCase(String namePart, Pageable pageable);

    /**
     * Check if SKU exists (excluding current product for updates)
     */
    boolean existsBySkuAndIdNot(String sku, Long id);

    /**
     * Check if SKU exists
     */
    boolean existsBySku(String sku);

    /**
     * Find products by price range
     */
    List<Product> findBySellingPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);

    /**
     * Find products by price range with pagination
     */
    Page<Product> findBySellingPriceBetween(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);

    /**
     * Find products by category and active status
     */
    List<Product> findByCategoryIdAndIsActiveTrue(Long categoryId);

    /**
     * Find products by category and active status with pagination
     */
    Page<Product> findByCategoryIdAndIsActiveTrue(Long categoryId, Pageable pageable);

    /**
     * Search products by multiple criteria
     */
    @Query("SELECT p FROM Product p WHERE " +
           "(:name IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:sku IS NULL OR LOWER(p.sku) LIKE LOWER(CONCAT('%', :sku, '%'))) AND " +
           "(:categoryId IS NULL OR p.category.id = :categoryId) AND " +
           "(:minPrice IS NULL OR p.sellingPrice >= :minPrice) AND " +
           "(:maxPrice IS NULL OR p.sellingPrice <= :maxPrice) AND " +
           "(:isActive IS NULL OR p.isActive = :isActive)")
    Page<Product> searchProducts(@Param("name") String name,
                                @Param("sku") String sku,
                                @Param("categoryId") Long categoryId,
                                @Param("minPrice") BigDecimal minPrice,
                                @Param("maxPrice") BigDecimal maxPrice,
                                @Param("isActive") Boolean isActive,
                                Pageable pageable);

    /**
     * Find products with low stock (below minimum stock level)
     * Note: This would typically join with inventory data from another service
     */
    @Query("SELECT p FROM Product p WHERE p.minStockLevel > 0")
    List<Product> findProductsWithStockManagement();

    /**
     * Count products by category
     */
    Long countByCategoryId(Long categoryId);

    /**
     * Count active products
     */
    Long countByIsActiveTrue();

    /**
     * Find products created within date range
     */
    @Query("SELECT p FROM Product p WHERE DATE(p.createdAt) BETWEEN DATE(:startDate) AND DATE(:endDate)")
    List<Product> findByCreatedAtBetween(@Param("startDate") String startDate,
                                        @Param("endDate") String endDate);

    /**
     * Find products by unit of measure
     */
    List<Product> findByUnitOfMeasure(String unitOfMeasure);

    /**
     * Get average selling price by category
     */
    @Query("SELECT AVG(p.sellingPrice) FROM Product p WHERE p.category.id = :categoryId AND p.isActive = true")
    BigDecimal getAverageSellingPriceByCategory(@Param("categoryId") Long categoryId);

    /**
     * Get price statistics
     */
    @Query("SELECT MIN(p.sellingPrice), MAX(p.sellingPrice), AVG(p.sellingPrice) FROM Product p WHERE p.isActive = true")
    Object[] getPriceStatistics();

    /**
     * Find products ordered by creation date (most recent first)
     */
    List<Product> findAllByOrderByCreatedAtDesc();

    /**
     * Find products ordered by name
     */
    List<Product> findAllByOrderByNameAsc();
}