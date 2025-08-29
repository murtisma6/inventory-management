package com.inventory.management.suppliermanagement.client;

import com.inventory.management.suppliermanagement.dto.ProductDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Feign Client for Product Catalog Service
 *
 * Provides communication with the Product Catalog Service to retrieve product information
 * for supplier product management and purchase order creation.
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
     * Get multiple products by IDs
     */
    @GetMapping("/products/batch")
    List<ProductDto> getProductsByIds(@RequestParam("ids") List<Long> ids);

    /**
     * Search products by name
     */
    @GetMapping("/products/search")
    List<ProductDto> searchProducts(@RequestParam("name") String name,
                                   @RequestParam(value = "categoryId", required = false) Long categoryId,
                                   @RequestParam(value = "limit", defaultValue = "50") Integer limit);

    /**
     * Check if product exists
     */
    @GetMapping("/products/{id}/exists")
    Boolean productExists(@PathVariable("id") Long id);

    /**
     * Get active products
     */
    @GetMapping("/products/active")
    List<ProductDto> getActiveProducts(@RequestParam(value = "limit", defaultValue = "100") Integer limit);

    /**
     * Get products by category
     */
    @GetMapping("/categories/{categoryId}/products")
    List<ProductDto> getProductsByCategory(@PathVariable("categoryId") Long categoryId,
                                          @RequestParam(value = "activeOnly", defaultValue = "true") Boolean activeOnly);
}