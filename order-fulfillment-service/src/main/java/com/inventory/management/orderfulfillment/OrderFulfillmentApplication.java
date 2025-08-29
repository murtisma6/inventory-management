package com.inventory.management.orderfulfillment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Order Fulfillment Service Application
 *
 * This microservice manages the complete order lifecycle from placement to delivery.
 * It handles:
 * - Order creation and validation
 * - Inventory availability checking
 * - Order status management and tracking
 * - Shipping and delivery coordination
 * - Order history and analytics
 * - Integration with inventory and product services
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class OrderFulfillmentApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderFulfillmentApplication.class, args);
    }
}