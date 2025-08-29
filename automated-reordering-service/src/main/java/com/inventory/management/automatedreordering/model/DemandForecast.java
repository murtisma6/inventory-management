package com.inventory.management.automatedreordering.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;

/**
 * Demand Forecast Entity
 *
 * Stores historical demand data and forecasting information for products.
 * Used for calculating reorder points, safety stock, and optimal order quantities.
 */
@Entity
@Table(name = "demand_forecasts", indexes = {
    @Index(name = "idx_demand_forecast_product", columnList = "product_id"),
    @Index(name = "idx_demand_forecast_date", columnList = "forecast_date"),
    @Index(name = "idx_demand_forecast_type", columnList = "forecast_type"),
    @Index(name = "idx_demand_forecast_period", columnList = "forecast_period_start, forecast_period_end")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DemandForecast {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Size(max = 255, message = "Product name cannot exceed 255 characters")
    @Column(name = "product_name", length = 255)
    private String productName;

    @Size(max = 50, message = "Product SKU cannot exceed 50 characters")
    @Column(name = "product_sku", length = 50)
    private String productSku;

    @Enumerated(EnumType.STRING)
    @Column(name = "forecast_type", nullable = false)
    private ForecastType forecastType;

    @Column(name = "forecast_date", nullable = false)
    private LocalDate forecastDate;

    @Column(name = "forecast_period_start", nullable = false)
    private LocalDate forecastPeriodStart;

    @Column(name = "forecast_period_end", nullable = false)
    private LocalDate forecastPeriodEnd;

    @DecimalMin(value = "0.0", inclusive = true, message = "Historical demand cannot be negative")
    @Column(name = "historical_demand", precision = 10, scale = 2)
    private Double historicalDemand;

    @DecimalMin(value = "0.0", inclusive = true, message = "Forecasted demand cannot be negative")
    @Column(name = "forecasted_demand", precision = 10, scale = 2)
    private Double forecastedDemand;

    @DecimalMin(value = "0.0", inclusive = true, message = "Demand variance cannot be negative")
    @Column(name = "demand_variance", precision = 10, scale = 2)
    private Double demandVariance;

    @DecimalMin(value = "0.0", inclusive = true, message = "Standard deviation cannot be negative")
    @Column(name = "standard_deviation", precision = 10, scale = 2)
    private Double standardDeviation;

    @DecimalMin(value = "0.0", inclusive = true, message = "Confidence level cannot be negative")
    @DecimalMax(value = "1.0", inclusive = true, message = "Confidence level cannot exceed 1.0")
    @Column(name = "confidence_level", precision = 3, scale = 2)
    @Builder.Default
    private Double confidenceLevel = 0.95;

    @DecimalMin(value = "0.0", inclusive = true, message = "Seasonal factor cannot be negative")
    @Column(name = "seasonal_factor", precision = 5, scale = 3)
    @Builder.Default
    private Double seasonalFactor = 1.0;

    @Size(max = 50, message = "Forecast method cannot exceed 50 characters")
    @Column(name = "forecast_method", length = 50)
    private String forecastMethod;

    @Column(name = "forecast_accuracy")
    private Double forecastAccuracy;

    @Size(max = 1000, message = "Notes cannot exceed 1000 characters")
    @Column(name = "notes", length = 1000)
    private String notes;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private java.time.LocalDateTime createdAt;

    /**
     * Forecast type enumeration
     */
    public enum ForecastType {
        HISTORICAL("Historical"),
        DAILY("Daily"),
        WEEKLY("Weekly"),
        MONTHLY("Monthly"),
        QUARTERLY("Quarterly"),
        YEARLY("Yearly"),
        SEASONAL("Seasonal");

        private final String description;

        ForecastType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Calculate forecast error
     */
    public Double getForecastError() {
        if (historicalDemand == null || forecastedDemand == null || historicalDemand == 0) {
            return null;
        }
        return Math.abs(historicalDemand - forecastedDemand) / historicalDemand;
    }

    /**
     * Calculate forecast accuracy percentage
     */
    public Double getForecastAccuracy() {
        if (forecastAccuracy == null) {
            Double error = getForecastError();
            if (error != null) {
                forecastAccuracy = (1.0 - error) * 100.0;
            }
        }
        return forecastAccuracy;
    }

    /**
     * Get adjusted forecast with seasonal factor
     */
    public Double getAdjustedForecast() {
        if (forecastedDemand == null) {
            return null;
        }
        return forecastedDemand * seasonalFactor;
    }

    /**
     * Calculate safety stock based on forecast
     */
    public Double calculateSafetyStock(double serviceLevel) {
        if (standardDeviation == null) {
            return 0.0;
        }

        // Using normal distribution for service level
        double zScore = getZScoreForServiceLevel(serviceLevel);
        return zScore * standardDeviation * Math.sqrt(getForecastPeriodDays());
    }

    /**
     * Calculate reorder point
     */
    public Double calculateReorderPoint(double leadTimeDemand, double safetyStock) {
        if (forecastedDemand == null) {
            return 0.0;
        }
        return leadTimeDemand + safetyStock;
    }

    /**
     * Get the number of days in the forecast period
     */
    public long getForecastPeriodDays() {
        return java.time.temporal.ChronoUnit.DAYS.between(forecastPeriodStart, forecastPeriodEnd);
    }

    /**
     * Get average daily demand
     */
    public Double getAverageDailyDemand() {
        if (forecastedDemand == null) {
            return null;
        }
        long days = getForecastPeriodDays();
        return days > 0 ? forecastedDemand / days : forecastedDemand;
    }

    /**
     * Check if forecast is recent (within last 7 days)
     */
    public boolean isRecent() {
        return forecastDate.isAfter(java.time.LocalDate.now().minusDays(7));
    }

    /**
     * Check if forecast is for future period
     */
    public boolean isFutureForecast() {
        return forecastDate.isAfter(java.time.LocalDate.now());
    }

    /**
     * Get Z-score for service level (simplified implementation)
     */
    private double getZScoreForServiceLevel(double serviceLevel) {
        // Simplified Z-score calculation for common service levels
        if (serviceLevel >= 0.99) return 2.33;
        if (serviceLevel >= 0.95) return 1.65;
        if (serviceLevel >= 0.90) return 1.28;
        if (serviceLevel >= 0.85) return 1.04;
        return 0.84; // 80% service level
    }

    /**
     * Validate forecast data
     */
    @PrePersist
    @PreUpdate
    public void validate() {
        if (forecastPeriodStart.isAfter(forecastPeriodEnd)) {
            throw new IllegalArgumentException("Forecast period start cannot be after end date");
        }

        if (forecastDate.isBefore(forecastPeriodStart)) {
            throw new IllegalArgumentException("Forecast date cannot be before forecast period start");
        }

        if (historicalDemand != null && historicalDemand < 0) {
            throw new IllegalArgumentException("Historical demand cannot be negative");
        }

        if (forecastedDemand != null && forecastedDemand < 0) {
            throw new IllegalArgumentException("Forecasted demand cannot be negative");
        }

        if (confidenceLevel != null && (confidenceLevel < 0.0 || confidenceLevel > 1.0)) {
            throw new IllegalArgumentException("Confidence level must be between 0.0 and 1.0");
        }

        if (seasonalFactor != null && seasonalFactor < 0.0) {
            throw new IllegalArgumentException("Seasonal factor cannot be negative");
        }
    }
}