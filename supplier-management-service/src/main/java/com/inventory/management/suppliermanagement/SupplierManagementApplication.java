package com.inventory.management.suppliermanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Supplier Management Service Application
 *
 * This microservice manages supplier relationships, procurement workflows, and supplier performance tracking.
 * It handles:
 * - Supplier information and contact management
 * - Supplier performance metrics and reliability tracking
 * - Procurement workflows and purchase order management
 * - Supplier product catalog and pricing
 * - Supplier evaluation and rating systems
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class SupplierManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(SupplierManagementApplication.class, args);
    }
}