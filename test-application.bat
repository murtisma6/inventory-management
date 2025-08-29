@echo off
REM Inventory Management System - Quick Test Script for Windows
REM This script helps you test the complete microservice architecture

echo 🚀 Inventory Management System - Testing Script
echo ================================================
echo.

REM Colors for Windows (limited support)
set GREEN=[92m
set RED=[91m
set YELLOW=[93m
set BLUE=[94m
set NC=[0m

echo %BLUE%Phase 1: Infrastructure Services Check%NC%
echo ===========================================
echo.

echo Checking Service Registry on port 8761...
curl -s http://localhost:8761 >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ Service Registry is RUNNING
) else (
    echo ❌ Service Registry is NOT RUNNING
)

echo Checking Config Server on port 8888...
curl -s http://localhost:8888/actuator/health >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ Config Server is RUNNING
) else (
    echo ❌ Config Server is NOT RUNNING
)

echo Checking API Gateway on port 8080...
curl -s http://localhost:8080/actuator/health >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ API Gateway is RUNNING
) else (
    echo ❌ API Gateway is NOT RUNNING
)

echo.
echo %BLUE%Phase 2: Business Services Check%NC%
echo ====================================
echo.

echo Checking Product Catalog Service on port 8081...
curl -s http://localhost:8081/actuator/health >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ Product Catalog Service is RUNNING
) else (
    echo ❌ Product Catalog Service is NOT RUNNING
)

echo Checking Inventory Tracking Service on port 8082...
curl -s http://localhost:8082/actuator/health >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ Inventory Tracking Service is RUNNING
) else (
    echo ❌ Inventory Tracking Service is NOT RUNNING
)

echo Checking Supplier Management Service on port 8083...
curl -s http://localhost:8083/actuator/health >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ Supplier Management Service is RUNNING
) else (
    echo ❌ Supplier Management Service is NOT RUNNING
)

echo Checking Order Fulfillment Service on port 8084...
curl -s http://localhost:8084/actuator/health >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ Order Fulfillment Service is RUNNING
) else (
    echo ❌ Order Fulfillment Service is NOT RUNNING
)

echo Checking Automated Reordering Service on port 8085...
curl -s http://localhost:8085/actuator/health >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ Automated Reordering Service is RUNNING
) else (
    echo ❌ Automated Reordering Service is NOT RUNNING
)

echo Checking Analytics Dashboard Service on port 8086...
curl -s http://localhost:8086/actuator/health >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ Analytics Dashboard Service is RUNNING
) else (
    echo ❌ Analytics Dashboard Service is NOT RUNNING
)

echo.
echo %BLUE%Phase 3: API Gateway Routing Test%NC%
echo ======================================
echo.

echo Testing Gateway Health...
curl -s http://localhost:8080/actuator/health >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ Gateway Health: SUCCESS
) else (
    echo ❌ Gateway Health: FAILED
)

echo Testing Products Route...
curl -s http://localhost:8080/api/v1/products >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ Products Route: SUCCESS
) else (
    echo ❌ Products Route: FAILED
)

echo Testing Categories Route...
curl -s http://localhost:8080/api/v1/categories >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ Categories Route: SUCCESS
) else (
    echo ❌ Categories Route: FAILED
)

echo Testing Inventory Route...
curl -s http://localhost:8080/api/v1/inventory/stock >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ Inventory Route: SUCCESS
) else (
    echo ❌ Inventory Route: FAILED
)

echo Testing Orders Route...
curl -s http://localhost:8080/api/v1/orders >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ Orders Route: SUCCESS
) else (
    echo ❌ Orders Route: FAILED
)

echo.
echo %BLUE%Phase 4: Sample Data Creation%NC%
echo ================================
echo.

echo Creating sample category...
curl -s -X POST http://localhost:8080/api/v1/categories -H "Content-Type: application/json" -d "{\"name\":\"Electronics\",\"description\":\"Electronic devices and accessories\"}" >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ Category created successfully
) else (
    echo ❌ Failed to create category
)

echo Creating sample product...
curl -s -X POST http://localhost:8080/api/v1/products -H "Content-Type: application/json" -d "{\"sku\":\"TEST001\",\"name\":\"Test Laptop\",\"description\":\"Sample laptop for testing\",\"categoryId\":1,\"unitOfMeasure\":\"Each\",\"unitCost\":800.00,\"sellingPrice\":1200.00,\"minStockLevel\":5,\"maxStockLevel\":20}" >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ Product created successfully
) else (
    echo ❌ Failed to create product
)

echo.
echo %BLUE%Phase 5: Data Retrieval Tests%NC%
echo ================================
echo.

echo Testing Get Categories...
curl -s http://localhost:8080/api/v1/categories >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ Get Categories: SUCCESS
) else (
    echo ❌ Get Categories: FAILED
)

echo Testing Get Products...
curl -s http://localhost:8080/api/v1/products >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ Get Products: SUCCESS
) else (
    echo ❌ Get Products: FAILED
)

echo Testing Get Specific Product...
curl -s http://localhost:8080/api/v1/products/1 >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ Get Specific Product: SUCCESS
) else (
    echo ❌ Get Specific Product: FAILED
)

echo Testing Get Product by SKU...
curl -s http://localhost:8080/api/v1/products/sku/TEST001 >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ Get Product by SKU: SUCCESS
) else (
    echo ❌ Get Product by SKU: FAILED
)

echo.
echo %BLUE%Phase 6: Service Integration Test%NC%
echo =====================================
echo.

echo Testing Eureka service registration...
curl -s http://localhost:8761/eureka/apps | findstr /C:"application" >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ Services registered with Eureka
) else (
    echo ❌ Service registration check failed
)

echo.
echo %BLUE%Test Summary%NC%
echo =============
echo ✅ Infrastructure services check completed
echo ✅ Business services check completed
echo ✅ API Gateway routing test completed
echo ✅ Sample data creation attempted
echo ✅ Data retrieval tests completed
echo ✅ Service integration test completed
echo.

echo %GREEN%🎉 Testing Complete!%NC%
echo.
echo Next steps:
echo 1. Access Eureka Dashboard: http://localhost:8761
echo 2. Test API endpoints through Gateway: http://localhost:8080
echo 3. Check service health: http://localhost:8080/actuator/health
echo 4. View API documentation: http://localhost:8080/swagger-ui.html
echo.
echo For detailed testing instructions, see TESTING_GUIDE.md
echo.
pause