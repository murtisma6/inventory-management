package com.inventory.management.inventorytracking.client;

import com.inventory.management.inventorytracking.dto.ProductDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Feign Client for Product Catalog Service
 *
 * Provides communication with the Product Catalog Service to retrieve product information.
 */
@FeignClient(name = "product-catalog-service", fallback = ProductCatalogClientFallback.class)
public interface ProductCatalogClient {

    /**
     * Get product by ID
     */
    @GetMapping("/products/{id}")
    ProductDto getProductById(@PathVariable("id") Long id);

    /**
     * Get product by SKU
     */
    @GetMapping("/products/sku/{sku}")
    ProductDto getProductBySku(@PathVariable("sku") String sku);

    /**
     * Check if product exists
     */
    @GetMapping("/products/{id}/exists")
    Boolean productExists(@PathVariable("id") Long id);
}