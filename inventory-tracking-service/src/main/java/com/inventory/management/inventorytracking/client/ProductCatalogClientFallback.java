package com.inventory.management.inventorytracking.client;

import com.inventory.management.inventorytracking.dto.ProductDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Fallback implementation for Product Catalog Service
 *
 * Provides fallback behavior when the Product Catalog Service is unavailable.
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
    public Boolean productExists(Long id) {
        log.warn("Product Catalog Service is unavailable. Assuming product exists for ID: {}", id);
        return true; // Assume product exists to avoid blocking operations
    }
}