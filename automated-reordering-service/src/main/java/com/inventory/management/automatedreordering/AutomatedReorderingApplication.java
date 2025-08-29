package com.inventory.management.automatedreordering;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Automated Reordering Service Application
 *
 * This microservice provides intelligent inventory replenishment capabilities:
 * - Automated reorder point calculations based on demand patterns
 * - Supplier lead time analysis and optimization
 * - Economic order quantity (EOQ) calculations
 * - Seasonal demand forecasting
 * - Automated purchase order generation
 * - Inventory optimization and cost management
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@EnableScheduling
public class AutomatedReorderingApplication {

    public static void main(String[] args) {
        SpringApplication.run(AutomatedReorderingApplication.class, args);
    }
}