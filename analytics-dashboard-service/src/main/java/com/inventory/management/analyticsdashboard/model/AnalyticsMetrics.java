package com.inventory.management.analyticsdashboard.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Analytics Metrics Entity
 *
 * Stores aggregated analytics data and KPIs calculated from various
 * microservices. This data is used for dashboards, reports, and alerts.
 */
@Entity
@Table(name = "analytics_metrics", indexes = {
    @Index(name = "idx_metrics_date", columnList = "metric_date"),
    @Index(name = "idx_metrics_type", columnList = "metric_type"),
    @Index(name = "idx_metrics_category", columnList = "metric_category"),
    @Index(name = "idx_metrics_entity", columnList = "entity_id, entity_type"),
    @Index(name = "idx_metrics_created", columnList = "created_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsMetrics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "metric_date", nullable = false)
    private LocalDate metricDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "metric_type", nullable = false)
    private MetricType metricType;

    @Enumerated(EnumType.STRING)
    @Column(name = "metric_category", nullable = false)
    private MetricCategory metricCategory;

    @Column(name = "entity_id")
    private Long entityId;

    @Size(max = 50)
    @Column(name = "entity_type", length = 50)
    private String entityType;

    @Size(max = 100)
    @Column(name = "entity_name", length = 100)
    private String entityName;

    @Size(max = 100, message = "Metric name cannot exceed 100 characters")
    @Column(name = "metric_name", nullable = false, length = 100)
    private String metricName;

    @Size(max = 500, message = "Metric description cannot exceed 500 characters")
    @Column(name = "metric_description", length = 500)
    private String metricDescription;

    @Column(name = "metric_value", precision = 15, scale = 4)
    private BigDecimal metricValue;

    @Size(max = 20, message = "Value unit cannot exceed 20 characters")
    @Column(name = "value_unit", length = 20)
    private String valueUnit;

    @Column(name = "previous_value", precision = 15, scale = 4)
    private BigDecimal previousValue;

    @Column(name = "percentage_change", precision = 8, scale = 4)
    private BigDecimal percentageChange;

    @Enumerated(EnumType.STRING)
    @Column(name = "trend")
    private TrendDirection trend;

    @Column(name = "target_value", precision = 15, scale = 4)
    private BigDecimal targetValue;

    @Column(name = "threshold_min", precision = 15, scale = 4)
    private BigDecimal thresholdMin;

    @Column(name = "threshold_max", precision = 15, scale = 4)
    private BigDecimal thresholdMax;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    @Builder.Default
    private MetricStatus status = MetricStatus.NORMAL;

    @Column(name = "data_source", length = 100)
    private String dataSource;

    @Column(name = "calculation_method", length = 100)
    private String calculationMethod;

    @Column(name = "sample_size")
    private Integer sampleSize;

    @DecimalMin(value = "0.0", inclusive = true, message = "Confidence level cannot be negative")
    @DecimalMax(value = "1.0", inclusive = true, message = "Confidence level cannot exceed 1.0")
    @Column(name = "confidence_level", precision = 5, scale = 4)
    private BigDecimal confidenceLevel;

    @Column(name = "metadata", columnDefinition = "TEXT")
    private String metadata;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private java.time.LocalDateTime createdAt;

    /**
     * Metric type enumeration
     */
    public enum MetricType {
        COUNT("Count"),
        SUM("Sum"),
        AVERAGE("Average"),
        MINIMUM("Minimum"),
        MAXIMUM("Maximum"),
        PERCENTAGE("Percentage"),
        RATIO("Ratio"),
        RATE("Rate"),
        DURATION("Duration"),
        TREND("Trend");

        private final String description;

        MetricType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Metric category enumeration
     */
    public enum MetricCategory {
        INVENTORY("Inventory Management"),
        SALES("Sales & Orders"),
        SUPPLIERS("Supplier Performance"),
        PRODUCTS("Product Analytics"),
        OPERATIONS("Operational Efficiency"),
        FINANCE("Financial Metrics"),
        CUSTOMER("Customer Service"),
        SYSTEM("System Performance");

        private final String description;

        MetricCategory(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Trend direction enumeration
     */
    public enum TrendDirection {
        INCREASING("Increasing"),
        DECREASING("Decreasing"),
        STABLE("Stable"),
        VOLATILE("Volatile");

        private final String description;

        TrendDirection(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Metric status enumeration
     */
    public enum MetricStatus {
        EXCELLENT("Excellent"),
        GOOD("Good"),
        NORMAL("Normal"),
        WARNING("Warning"),
        CRITICAL("Critical"),
        UNKNOWN("Unknown");

        private final String description;

        MetricStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }

        public boolean isAlertStatus() {
            return this == WARNING || this == CRITICAL;
        }
    }

    /**
     * Calculate percentage change from previous value
     */
    public BigDecimal getPercentageChange() {
        if (percentageChange == null && previousValue != null && metricValue != null && !previousValue.equals(BigDecimal.ZERO)) {
            percentageChange = metricValue.subtract(previousValue)
                .divide(previousValue, 6, BigDecimal.ROUND_HALF_UP)
                .multiply(BigDecimal.valueOf(100));
        }
        return percentageChange;
    }

    /**
     * Determine trend direction based on percentage change
     */
    public TrendDirection getTrend() {
        if (trend == null && percentageChange != null) {
            double change = percentageChange.doubleValue();
            if (change > 10.0) {
                trend = TrendDirection.INCREASING;
            } else if (change < -10.0) {
                trend = TrendDirection.DECREASING;
            } else if (Math.abs(change) <= 2.0) {
                trend = TrendDirection.STABLE;
            } else {
                trend = TrendDirection.VOLATILE;
            }
        }
        return trend;
    }

    /**
     * Determine metric status based on thresholds
     */
    public MetricStatus getStatus() {
        if (status == MetricStatus.UNKNOWN && metricValue != null) {
            if (thresholdMin != null && metricValue.compareTo(thresholdMin) < 0) {
                status = MetricStatus.CRITICAL;
            } else if (thresholdMax != null && metricValue.compareTo(thresholdMax) > 0) {
                status = MetricStatus.CRITICAL;
            } else if (targetValue != null) {
                BigDecimal deviation = metricValue.subtract(targetValue).abs();
                BigDecimal tolerance = targetValue.multiply(BigDecimal.valueOf(0.1)); // 10% tolerance
                if (deviation.compareTo(tolerance) > 0) {
                    status = MetricStatus.WARNING;
                } else {
                    status = MetricStatus.GOOD;
                }
            } else {
                status = MetricStatus.NORMAL;
            }
        }
        return status;
    }

    /**
     * Check if metric is within acceptable range
     */
    public boolean isWithinRange() {
        if (metricValue == null) {
            return false;
        }

        if (thresholdMin != null && metricValue.compareTo(thresholdMin) < 0) {
            return false;
        }

        if (thresholdMax != null && metricValue.compareTo(thresholdMax) > 0) {
            return false;
        }

        return true;
    }

    /**
     * Get metric value formatted with unit
     */
    public String getFormattedValue() {
        if (metricValue == null) {
            return "N/A";
        }

        String formatted = metricValue.stripTrailingZeros().toPlainString();
        if (valueUnit != null && !valueUnit.trim().isEmpty()) {
            formatted += " " + valueUnit;
        }

        return formatted;
    }

    /**
     * Get metric summary for display
     */
    public String getMetricSummary() {
        return String.format("%s: %s (%s)",
            metricName,
            getFormattedValue(),
            getStatus().getDescription());
    }

    /**
     * Check if metric requires attention
     */
    public boolean requiresAttention() {
        return getStatus().isAlertStatus() || !isWithinRange();
    }

    /**
     * Get days since metric was recorded
     */
    public long getDaysSinceRecorded() {
        return java.time.temporal.ChronoUnit.DAYS.between(metricDate, java.time.LocalDate.now());
    }

    /**
     * Check if metric is recent (within last 7 days)
     */
    public boolean isRecent() {
        return getDaysSinceRecorded() <= 7;
    }

    /**
     * Validate metric data
     */
    @PrePersist
    @PreUpdate
    public void validate() {
        if (metricDate == null) {
            throw new IllegalArgumentException("Metric date is required");
        }

        if (metricName == null || metricName.trim().isEmpty()) {
            throw new IllegalArgumentException("Metric name is required");
        }

        if (confidenceLevel != null &&
            (confidenceLevel.compareTo(BigDecimal.ZERO) < 0 ||
             confidenceLevel.compareTo(BigDecimal.ONE) > 0)) {
            throw new IllegalArgumentException("Confidence level must be between 0.0 and 1.0");
        }
    }
}