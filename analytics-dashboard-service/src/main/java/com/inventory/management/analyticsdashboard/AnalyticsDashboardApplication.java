package com.inventory.management.analyticsdashboard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Analytics Dashboard Service Application
 *
 * This microservice provides comprehensive business intelligence and analytics capabilities:
 * - Real-time dashboards and KPIs
 * - Historical trend analysis and forecasting
 * - Performance metrics and benchmarking
 * - Inventory optimization insights
 * - Supplier performance analytics
 * - Order fulfillment analytics
 * - Automated reporting and alerts
 * - Data aggregation from all microservices
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@EnableCaching
@EnableScheduling
public class AnalyticsDashboardApplication {

    public static void main(String[] args) {
        SpringApplication.run(AnalyticsDashboardApplication.class, args);
    }
}