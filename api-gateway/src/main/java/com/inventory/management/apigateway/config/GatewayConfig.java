package com.inventory.management.apigateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Gateway Configuration
 *
 * This class defines the routing rules for the API Gateway.
 * It routes incoming requests to appropriate microservices based on the request path.
 */
@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
            // Product Catalog Service Routes
            .route("product-catalog-service", r -> r
                .path("/api/v1/products/**", "/api/v1/categories/**")
                .filters(f -> f
                    .circuitBreaker(config -> config
                        .setName("product-catalog-circuit-breaker")
                        .setFallbackUri("forward:/fallback/product-catalog"))
                    .rewritePath("/api/v1/(?<segment>.*)", "/${segment}"))
                .uri("lb://product-catalog-service"))

            // Inventory Tracking Service Routes
            .route("inventory-tracking-service", r -> r
                .path("/api/v1/inventory/**")
                .filters(f -> f
                    .circuitBreaker(config -> config
                        .setName("inventory-circuit-breaker")
                        .setFallbackUri("forward:/fallback/inventory"))
                    .rewritePath("/api/v1/(?<segment>.*)", "/${segment}"))
                .uri("lb://inventory-tracking-service"))

            // Supplier Management Service Routes
            .route("supplier-management-service", r -> r
                .path("/api/v1/suppliers/**")
                .filters(f -> f
                    .circuitBreaker(config -> config
                        .setName("supplier-circuit-breaker")
                        .setFallbackUri("forward:/fallback/supplier"))
                    .rewritePath("/api/v1/(?<segment>.*)", "/${segment}"))
                .uri("lb://supplier-management-service"))

            // Order Fulfillment Service Routes
            .route("order-fulfillment-service", r -> r
                .path("/api/v1/orders/**")
                .filters(f -> f
                    .circuitBreaker(config -> config
                        .setName("order-circuit-breaker")
                        .setFallbackUri("forward:/fallback/order"))
                    .rewritePath("/api/v1/(?<segment>.*)", "/${segment}"))
                .uri("lb://order-fulfillment-service"))

            // Automated Reordering Service Routes
            .route("automated-reordering-service", r -> r
                .path("/api/v1/reordering/**")
                .filters(f -> f
                    .circuitBreaker(config -> config
                        .setName("reordering-circuit-breaker")
                        .setFallbackUri("forward:/fallback/reordering"))
                    .rewritePath("/api/v1/(?<segment>.*)", "/${segment}"))
                .uri("lb://automated-reordering-service"))

            // Analytics Dashboard Service Routes
            .route("analytics-dashboard-service", r -> r
                .path("/api/v1/analytics/**", "/api/v1/dashboard/**")
                .filters(f -> f
                    .circuitBreaker(config -> config
                        .setName("analytics-circuit-breaker")
                        .setFallbackUri("forward:/fallback/analytics"))
                    .rewritePath("/api/v1/(?<segment>.*)", "/${segment}"))
                .uri("lb://analytics-dashboard-service"))

            // Supplier Management Service Routes
            .route("supplier-management-service", r -> r
                .path("/api/v1/suppliers/**", "/api/v1/purchase-orders/**")
                .filters(f -> f
                    .circuitBreaker(config -> config
                        .setName("supplier-circuit-breaker")
                        .setFallbackUri("forward:/fallback/supplier"))
                    .rewritePath("/api/v1/(?<segment>.*)", "/${segment}"))
                .uri("lb://supplier-management-service"))

            // Notification Service Routes
            .route("notification-service", r -> r
                .path("/api/v1/notifications/**")
                .filters(f -> f
                    .circuitBreaker(config -> config
                        .setName("notification-circuit-breaker")
                        .setFallbackUri("forward:/fallback/notification"))
                    .rewritePath("/api/v1/(?<segment>.*)", "/${segment}"))
                .uri("lb://notification-service"))

            .build();
    }
}