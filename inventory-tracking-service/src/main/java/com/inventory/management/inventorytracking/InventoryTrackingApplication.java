package com.inventory.management.inventorytracking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Inventory Tracking Service Application
 *
 * This microservice manages inventory levels, stock movements, and warehouse locations.
 * It tracks:
 * - Stock levels for products across different locations
 * - Inventory movements (in/out/adjustments)
 * - Warehouse and store locations
 * - Stock alerts and low inventory warnings
 * - Inventory valuation and reporting
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class InventoryTrackingApplication {

    public static void main(String[] args) {
        SpringApplication.run(InventoryTrackingApplication.class, args);
    }
}