package com.inventory.management.apigateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * API Gateway Application
 *
 * This application serves as the API Gateway for the microservice architecture.
 * It provides a single entry point for all client requests and routes them to appropriate microservices.
 * Features include:
 * - Request routing and filtering
 * - Load balancing
 * - Circuit breaker pattern
 * - Rate limiting
 * - Authentication and authorization
 */
@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}