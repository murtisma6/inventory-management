# Inventory Management System - Microservice Architecture

A comprehensive Inventory Management System built with Java Spring Boot microservices, designed for scalability, maintainability, and high performance.

## 🏗️ Architecture Overview

This system implements a microservice architecture with the following components:

- **Service Registry (Eureka)**: Service discovery and registration
- **Config Server**: Centralized configuration management
- **API Gateway**: Request routing and load balancing
- **Product Catalog Service**: Product management and categorization
- **Inventory Tracking Service**: Stock level monitoring and movements
- **Supplier Management Service**: Supplier relationship management
- **Order Fulfillment Service**: Order processing and fulfillment
- **Automated Reordering Service**: Intelligent reorder point management
- **Analytics Dashboard Service**: Business intelligence and reporting
- **Notification Service**: Alert and notification management

## 🚀 Quick Start

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- Docker and Docker Compose
- MySQL 8.0+ (for local development)

### Local Development Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd inventory-management-system
   ```

2. **Start infrastructure services**
   ```bash
   docker-compose up -d
   ```

3. **Build the project**
   ```bash
   mvn clean install
   ```

4. **Start individual services**
   ```bash
   # Start Service Registry
   mvn spring-boot:run -pl service-registry

   # Start Config Server
   mvn spring-boot:run -pl config-server

   # Start API Gateway
   mvn spring-boot:run -pl api-gateway
   ```

5. **Verify the setup**
   - Service Registry: http://localhost:8761
   - Config Server: http://localhost:8888
   - API Gateway: http://localhost:8080

## 📁 Project Structure

```
inventory-management-system/
├── service-registry/              # Eureka Service Registry
├── config-server/                 # Spring Cloud Config Server
├── api-gateway/                   # API Gateway Service
├── product-catalog-service/       # Product Management
├── inventory-tracking-service/    # Inventory Tracking
├── supplier-management-service/   # Supplier Management
├── order-fulfillment-service/     # Order Processing
├── automated-reordering-service/  # Automated Reordering
├── analytics-dashboard-service/   # Analytics & Reporting
├── notification-service/          # Notifications & Alerts
├── pom.xml                        # Parent POM
├── docker-compose.yml             # Docker Compose Configuration
└── README.md                      # This file
```

## 🛠️ Technology Stack

### Core Framework
- **Java 17**: LTS version with modern language features
- **Spring Boot 3.1+**: Latest stable version with Spring Cloud support
- **Spring Cloud 2022.0+**: Microservice patterns and tools

### Infrastructure
- **Eureka**: Service discovery and registration
- **Spring Cloud Config**: Centralized configuration
- **Spring Cloud Gateway**: API Gateway and routing
- **MySQL 8.0+**: Primary database
- **Docker**: Containerization
- **Docker Compose**: Local development environment

### Development Tools
- **Maven**: Build and dependency management
- **JUnit 5**: Unit testing
- **Mockito**: Mocking framework
- **Testcontainers**: Integration testing

## 🔧 Configuration

### Application Profiles

The system supports multiple profiles:

- `default`: Local development
- `docker`: Docker container environment
- `production`: Production environment

### Database Configuration

Each microservice uses its own MySQL database:

- Product Catalog: `product_catalog`
- Inventory Tracking: `inventory_tracking`
- Supplier Management: `supplier_management`
- Order Fulfillment: `order_fulfillment`
- Analytics: `analytics`

### Environment Variables

```bash
# Database Configuration
MYSQL_HOST=localhost
MYSQL_PORT=3306
MYSQL_USERNAME=inventory_user
MYSQL_PASSWORD=inventory_pass

# Eureka Configuration
EUREKA_HOST=localhost
EUREKA_PORT=8761

# Config Server
CONFIG_SERVER_HOST=localhost
CONFIG_SERVER_PORT=8888
```

## 🚀 API Endpoints

### API Gateway Routes

All requests are routed through the API Gateway at `http://localhost:8080`:

- **Products**: `/api/v1/products/**`
- **Inventory**: `/api/v1/inventory/**`
- **Suppliers**: `/api/v1/suppliers/**`
- **Orders**: `/api/v1/orders/**`
- **Analytics**: `/api/v1/analytics/**`
- **Notifications**: `/api/v1/notifications/**`

### Service Discovery

Services are automatically discovered via Eureka. Service URLs:
- Service Registry: http://localhost:8761/eureka/
- Config Server: http://localhost:8888

## 🧪 Testing

### Unit Tests
```bash
mvn test
```

### Integration Tests
```bash
mvn verify -Dspring.profiles.active=test
```

### Test Coverage
```bash
mvn test jacoco:report
```

## 📊 Monitoring

### Health Checks
- Service health: `/actuator/health`
- Metrics: `/actuator/metrics`
- Info: `/actuator/info`

### Logging
- Structured logging with correlation IDs
- Configurable log levels per service
- Centralized log aggregation support

## 🐳 Docker Deployment

### Build Images
```bash
# Build all services
mvn clean package -DskipTests

# Build Docker images
docker-compose build
```

### Run with Docker Compose
```bash
# Start all services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop services
docker-compose down
```

## 🔒 Security

### Authentication & Authorization
- JWT-based authentication
- Role-based access control (RBAC)
- API Gateway security filters

### Data Protection
- Database encryption at rest
- HTTPS communication
- Secure configuration management

## 📈 Performance

### Optimization Features
- Database connection pooling
- Caching with Redis (future enhancement)
- Circuit breaker pattern
- Rate limiting
- Horizontal scaling support

### Monitoring Metrics
- Response times
- Error rates
- Throughput
- Resource utilization

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Ensure all tests pass
6. Submit a pull request

## 📝 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 📞 Support

For support and questions:
- Create an issue in the repository
- Contact the development team
- Check the documentation for common solutions

## 🗺️ Roadmap

### Phase 1 (Current): Foundation ✅
- [x] Project structure setup
- [x] Service registry implementation
- [x] Config server setup
- [x] API Gateway configuration
- [x] Docker infrastructure

### Phase 2: Core Services 🔄
- [ ] Product Catalog Service
- [ ] Inventory Tracking Service
- [ ] Supplier Management Service
- [ ] Order Fulfillment Service

### Phase 3: Advanced Features 📋
- [ ] Automated Reordering Service
- [ ] Analytics Dashboard Service
- [ ] Notification Service
- [ ] Advanced reporting

### Phase 4: Production Ready 🚀
- [ ] Security implementation
- [ ] Performance optimization
- [ ] Comprehensive testing
- [ ] Deployment automation

---

**Happy Coding! 🎉**