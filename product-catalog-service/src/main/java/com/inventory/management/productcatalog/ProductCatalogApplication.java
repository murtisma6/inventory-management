package com.inventory.management.productcatalog;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Product Catalog Service Application
 *
 * This microservice manages the product catalog including:
 * - Product CRUD operations
 * - Category management
 * - Product search and filtering
 * - Product pricing and attributes
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class ProductCatalogApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductCatalogApplication.class, args);
    }
}