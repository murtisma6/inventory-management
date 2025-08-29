package com.inventory.management.suppliermanagement.client;

import com.inventory.management.suppliermanagement.dto.ProductDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * Fallback implementation for Product Catalog Service
 *
 * Provides fallback behavior when the Product Catalog Service is unavailable.
 * This ensures supplier management operations can continue with limited functionality.
 */
@Component
@Slf4j
public class ProductCatalogClientFallback implements ProductCatalogClient {

    @Override
    public ProductDto getProductById(Long id) {
        log.warn("Product Catalog Service is unavailable. Returning null for product ID: {}", id);
        return null;
    }

    @Override
    public ProductDto getProductBySku(String sku) {
        log.warn("Product Catalog Service is unavailable. Returning null for product SKU: {}", sku);
        return null;
    }

    @Override
    public List<ProductDto> getProductsByIds(List<Long> ids) {
        log.warn("Product Catalog Service is unavailable. Returning empty list for product IDs: {}", ids);
        return Collections.emptyList();
    }

    @Override
    public List<ProductDto> searchProducts(String name, Long categoryId, Integer limit) {
        log.warn("Product Catalog Service is unavailable. Returning empty list for product search: {}", name);
        return Collections.emptyList();
    }

    @Override
    public Boolean productExists(Long id) {
        log.warn("Product Catalog Service is unavailable. Assuming product exists for ID: {}", id);
        return true; // Assume product exists to avoid blocking operations
    }

    @Override
    public List<ProductDto> getActiveProducts(Integer limit) {
        log.warn("Product Catalog Service is unavailable. Returning empty list for active products");
        return Collections.emptyList();
    }

    @Override
    public List<ProductDto> getProductsByCategory(Long categoryId, Boolean activeOnly) {
        log.warn("Product Catalog Service is unavailable. Returning empty list for category products: {}", categoryId);
        return Collections.emptyList();
    }
}