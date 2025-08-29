# Inventory Management System - Testing Guide

## 🎯 Testing Overview

This guide provides comprehensive testing instructions for the Inventory Management System microservice architecture. The system includes 6 business services and 3 infrastructure services, all designed to work together seamlessly.

## 📋 System Architecture

### Infrastructure Services
- **Service Registry** (Port 8761) - Eureka server for service discovery
- **Config Server** (Port 8888) - Centralized configuration management
- **API Gateway** (Port 8080) - Request routing and load balancing

### Business Services
- **Product Catalog Service** (Port 8081) - Product and category management
- **Inventory Tracking Service** (Port 8082) - Stock level monitoring
- **Supplier Management Service** (Port 8083) - Supplier relationship management
- **Order Fulfillment Service** (Port 8084) - Order processing and fulfillment
- **Automated Reordering Service** (Port 8085) - Intelligent replenishment
- **Analytics Dashboard Service** (Port 8086) - Business intelligence and reporting

## 🚀 Quick Start Testing

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- Docker and Docker Compose
- MySQL 8.0+
- Git

### 1. Environment Setup

```bash
# Clone the repository
git clone <repository-url>
cd inventory-management-system

# Build all services
mvn clean install -DskipTests

# Start infrastructure services
docker-compose up -d

# Wait for services to be healthy
docker-compose ps
```

### 2. Service Startup Order

```bash
# 1. Start Service Registry
cd service-registry
mvn spring-boot:run

# 2. Start Config Server (new terminal)
cd config-server
mvn spring-boot:run

# 3. Start API Gateway (new terminal)
cd api-gateway
mvn spring-boot:run

# 4. Start Business Services (in any order)
cd product-catalog-service && mvn spring-boot:run &
cd inventory-tracking-service && mvn spring-boot:run &
cd supplier-management-service && mvn spring-boot:run &
cd order-fulfillment-service && mvn spring-boot:run &
cd automated-reordering-service && mvn spring-boot:run &
cd analytics-dashboard-service && mvn spring-boot:run &
```

## 🧪 Testing Scenarios

### Phase 1: Infrastructure Testing

#### 1.1 Service Registry Test
```bash
# Check if Eureka server is running
curl http://localhost:8761/eureka/apps

# Expected: XML response with registered applications
```

#### 1.2 Config Server Test
```bash
# Check config server health
curl http://localhost:8888/actuator/health

# Get configuration for a service
curl http://localhost:8888/product-catalog-service/default

# Expected: JSON configuration properties
```

#### 1.3 API Gateway Test
```bash
# Check gateway health
curl http://localhost:8080/actuator/health

# Test routing (should return 404 initially - no services registered yet)
curl http://localhost:8080/api/v1/products

# Expected: 404 Not Found (services not started yet)
```

### Phase 2: Business Services Testing

#### 2.1 Product Catalog Service Test

**Create Categories:**
```bash
# Create Electronics category
curl -X POST http://localhost:8080/api/v1/categories \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Electronics",
    "description": "Electronic devices and accessories"
  }'

# Create Smartphones subcategory
curl -X POST http://localhost:8080/api/v1/categories \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Smartphones",
    "description": "Mobile phones and smartphones",
    "parentCategoryId": 1
  }'
```

**Create Products:**
```bash
# Create iPhone product
curl -X POST http://localhost:8080/api/v1/products \
  -H "Content-Type: application/json" \
  -d '{
    "sku": "IPHONE15-128",
    "name": "iPhone 15 Pro",
    "description": "Latest iPhone with advanced features",
    "categoryId": 2,
    "unitOfMeasure": "Each",
    "unitCost": 999.00,
    "sellingPrice": 1199.00,
    "minStockLevel": 5,
    "maxStockLevel": 50
  }'

# Get all products
curl http://localhost:8080/api/v1/products

# Get product by SKU
curl http://localhost:8080/api/v1/products/sku/IPHONE15-128
```

#### 2.2 Inventory Tracking Service Test

**Add Inventory:**
```bash
# Add stock for iPhone
curl -X POST http://localhost:8080/api/v1/inventory/stock \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 1,
    "locationId": 1,
    "quantity": 25,
    "batchNumber": "BATCH001",
    "expiryDate": "2025-12-31"
  }'

# Get current stock levels
curl http://localhost:8080/api/v1/inventory/stock

# Check low stock alerts
curl http://localhost:8080/api/v1/inventory/low-stock
```

#### 2.3 Supplier Management Service Test

**Create Supplier:**
```bash
# Create Apple supplier
curl -X POST http://localhost:8080/api/v1/suppliers \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Apple Inc.",
    "contactPerson": "Tim Cook",
    "email": "procurement@apple.com",
    "phone": "+1-408-996-1010",
    "paymentTerms": "Net 30",
    "leadTimeDays": 7
  }'

# Add supplier product
curl -X POST http://localhost:8080/api/v1/suppliers/1/products \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 1,
    "supplierSku": "IP15P-128",
    "supplierPrice": 950.00,
    "minimumOrderQuantity": 10
  }'
```

#### 2.4 Order Fulfillment Service Test

**Create Order:**
```bash
# Create customer order
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "customerName": "John Doe",
    "customerEmail": "john.doe@email.com",
    "orderItems": [
      {
        "productId": 1,
        "quantity": 2,
        "unitPrice": 1199.00
      }
    ],
    "shippingAddress": {
      "recipientName": "John Doe",
      "streetAddress": "123 Main St",
      "city": "New York",
      "state": "NY",
      "postalCode": "10001",
      "country": "USA",
      "phone": "+1-555-0123"
    }
  }'

# Get order details
curl http://localhost:8080/api/v1/orders/1

# Update order status
curl -X PUT http://localhost:8080/api/v1/orders/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "PROCESSING"}'
```

#### 2.5 Automated Reordering Service Test

**Create Reorder Rule:**
```bash
# Create reorder rule for iPhone
curl -X POST http://localhost:8080/api/v1/reordering/rules \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 1,
    "preferredSupplierId": 1,
    "calculationMethod": "DEMAND_BASED",
    "reorderPoint": 10,
    "safetyStock": 5,
    "reorderQuantity": 20,
    "leadTimeDays": 7,
    "autoApprove": true,
    "autoApproveThreshold": 5000.00
  }'

# Get reorder suggestions
curl http://localhost:8080/api/v1/reordering/suggestions

# Approve reorder suggestion
curl -X PUT http://localhost:8080/api/v1/reordering/suggestions/1/approve \
  -H "Content-Type: application/json" \
  -d '{"approvedBy": "System"}'
```

#### 2.6 Analytics Dashboard Service Test

**Create Dashboard:**
```bash
# Create executive dashboard
curl -X POST http://localhost:8080/api/v1/analytics/dashboards \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Executive Dashboard",
    "description": "High-level business metrics",
    "dashboardType": "EXECUTIVE",
    "isPublic": true
  }'

# Add KPI widget
curl -X POST http://localhost:8080/api/v1/analytics/dashboards/1/widgets \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Total Inventory Value",
    "widgetType": "KPI",
    "dataSource": "inventory-service",
    "positionX": 0,
    "positionY": 0,
    "width": 4,
    "height": 2
  }'

# Get dashboard data
curl http://localhost:8080/api/v1/analytics/dashboards/1

# Get analytics metrics
curl http://localhost:8080/api/v1/analytics/metrics?category=INVENTORY&date=2024-01-01
```

## 🔍 Advanced Testing Scenarios

### 3.1 Load Testing

**Using Apache JMeter or similar tool:**

1. **Product Catalog Load Test:**
   - 100 concurrent users
   - Ramp-up period: 30 seconds
   - Loop count: 10
   - Target: `/api/v1/products`

2. **Order Processing Load Test:**
   - 50 concurrent users
   - Ramp-up period: 20 seconds
   - Loop count: 5
   - Target: `/api/v1/orders`

### 3.2 Integration Testing

**End-to-End Order Flow:**
```bash
# 1. Create product
PRODUCT_ID=$(curl -X POST http://localhost:8080/api/v1/products \
  -H "Content-Type: application/json" \
  -d '{"sku":"TEST001","name":"Test Product","categoryId":1,"unitOfMeasure":"Each","sellingPrice":100.00}' \
  | jq -r '.id')

# 2. Add inventory
curl -X POST http://localhost:8080/api/v1/inventory/stock \
  -H "Content-Type: application/json" \
  -d "{\"productId\":$PRODUCT_ID,\"quantity\":50}"

# 3. Create order
ORDER_ID=$(curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -d "{\"customerId\":1,\"orderItems\":[{\"productId\":$PRODUCT_ID,\"quantity\":5,\"unitPrice\":100.00}]}" \
  | jq -r '.id')

# 4. Check inventory reduction
curl http://localhost:8080/api/v1/inventory/stock?productId=$PRODUCT_ID

# 5. Verify order status
curl http://localhost:8080/api/v1/orders/$ORDER_ID
```

### 3.3 Performance Testing

**Key Metrics to Monitor:**
- Response time: < 200ms for simple queries
- Throughput: > 1000 requests/minute
- Error rate: < 0.1%
- Memory usage: < 80% heap utilization
- Database connection pool: < 90% utilization

### 3.4 Security Testing

**Authentication & Authorization:**
```bash
# Test without authentication (should fail)
curl http://localhost:8080/api/v1/products

# Test with invalid token (should fail)
curl -H "Authorization: Bearer invalid-token" \
  http://localhost:8080/api/v1/products

# Test with valid token (should succeed)
curl -H "Authorization: Bearer valid-jwt-token" \
  http://localhost:8080/api/v1/products
```

## 🐛 Troubleshooting

### Common Issues

#### 1. Service Not Starting
```bash
# Check service logs
docker-compose logs service-registry
docker-compose logs config-server

# Check port conflicts
netstat -tulpn | grep :8761
netstat -tulpn | grep :8888
```

#### 2. Service Discovery Issues
```bash
# Check Eureka dashboard
open http://localhost:8761

# Check service registration
curl http://localhost:8761/eureka/apps
```

#### 3. Database Connection Issues
```bash
# Check MySQL container
docker-compose ps mysql

# Check database logs
docker-compose logs product-catalog-db

# Test database connection
docker exec -it inventory-management-system_product-catalog-db_1 mysql -u inventory_user -p
```

#### 4. API Gateway Routing Issues
```bash
# Check gateway routes
curl http://localhost:8080/actuator/gateway/routes

# Test direct service access
curl http://localhost:8081/products
```

### Health Checks

```bash
# Check all service health
curl http://localhost:8080/actuator/health
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
curl http://localhost:8083/actuator/health
curl http://localhost:8084/actuator/health
curl http://localhost:8085/actuator/health
curl http://localhost:8086/actuator/health
```

## 📊 Monitoring & Observability

### Application Metrics
```bash
# JVM metrics
curl http://localhost:8081/actuator/metrics/jvm.memory.used

# HTTP request metrics
curl http://localhost:8081/actuator/metrics/http.server.requests

# Database metrics
curl http://localhost:8081/actuator/metrics/r2dbc.pool.active
```

### Service Dependencies
```bash
# Check service dependencies
curl http://localhost:8081/actuator/dependencies

# Check configuration properties
curl http://localhost:8081/actuator/configprops
```

## 🎯 Success Criteria

### Functional Testing
- ✅ All services start successfully
- ✅ Service discovery works (Eureka)
- ✅ Configuration loading works (Config Server)
- ✅ API Gateway routes correctly
- ✅ CRUD operations work for all entities
- ✅ Business logic executes correctly
- ✅ Data flows between services properly

### Performance Testing
- ✅ Response time < 200ms (95th percentile)
- ✅ Throughput > 1000 requests/minute
- ✅ Error rate < 0.1%
- ✅ Memory usage < 80%
- ✅ Database connections < 90% utilization

### Integration Testing
- ✅ End-to-end order flow works
- ✅ Inventory updates correctly
- ✅ Reorder suggestions generate
- ✅ Analytics data aggregates
- ✅ Notifications send properly

## 📝 Test Data Setup

### Sample Data Creation Script
```bash
#!/bin/bash

# Create categories
curl -X POST http://localhost:8080/api/v1/categories \
  -H "Content-Type: application/json" \
  -d '{"name":"Electronics","description":"Electronic devices"}'

curl -X POST http://localhost:8080/api/v1/categories \
  -H "Content-Type: application/json" \
  -d '{"name":"Clothing","description":"Apparel and accessories"}'

# Create products
curl -X POST http://localhost:8080/api/v1/products \
  -H "Content-Type: application/json" \
  -d '{
    "sku":"LAPTOP001",
    "name":"Gaming Laptop",
    "categoryId":1,
    "unitOfMeasure":"Each",
    "unitCost":800.00,
    "sellingPrice":1200.00,
    "minStockLevel":5,
    "maxStockLevel":20
  }'

# Add inventory
curl -X POST http://localhost:8080/api/v1/inventory/stock \
  -H "Content-Type: application/json" \
  -d '{
    "productId":1,
    "quantity":15,
    "locationId":1
  }'

echo "Test data setup complete!"
```

## 🚀 Production Readiness Checklist

- [ ] All services build successfully
- [ ] Docker containers run without errors
- [ ] Service discovery works correctly
- [ ] API Gateway routes all requests
- [ ] Database migrations run successfully
- [ ] Health checks pass for all services
- [ ] Basic CRUD operations work
- [ ] Integration tests pass
- [ ] Performance benchmarks met
- [ ] Security configurations applied
- [ ] Monitoring and logging configured
- [ ] Documentation updated

## 📞 Support

For testing issues or questions:
1. Check the troubleshooting section above
2. Review service logs: `docker-compose logs`
3. Verify network connectivity between services
4. Check database connectivity
5. Validate configuration properties
6. Test individual services before integration

---

**Happy Testing! 🧪**