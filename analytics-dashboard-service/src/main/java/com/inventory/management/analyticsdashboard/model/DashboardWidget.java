package com.inventory.management.analyticsdashboard.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Dashboard Widget Entity
 *
 * Represents an individual widget within a dashboard, containing specific
 * analytics data, charts, or KPIs with configurable display options.
 */
@Entity
@Table(name = "dashboard_widgets", indexes = {
    @Index(name = "idx_widget_dashboard", columnList = "dashboard_id"),
    @Index(name = "idx_widget_type", columnList = "widget_type"),
    @Index(name = "idx_widget_active", columnList = "is_active"),
    @Index(name = "idx_widget_position", columnList = "position_x, position_y")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardWidget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dashboard_id", nullable = false)
    private Dashboard dashboard;

    @NotBlank(message = "Widget title is required")
    @Size(max = 100, message = "Widget title cannot exceed 100 characters")
    @Column(name = "title", nullable = false, length = 100)
    private String title;

    @Size(max = 500, message = "Widget description cannot exceed 500 characters")
    @Column(name = "description", length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "widget_type", nullable = false)
    private WidgetType widgetType;

    @Enumerated(EnumType.STRING)
    @Column(name = "chart_type")
    private ChartType chartType;

    @Column(name = "data_source", length = 500)
    private String dataSource;

    @Column(name = "query_config", columnDefinition = "TEXT")
    private String queryConfig;

    @Column(name = "filter_config", columnDefinition = "TEXT")
    private String filterConfig;

    @Column(name = "display_config", columnDefinition = "TEXT")
    private String displayConfig;

    @Min(value = 0, message = "Position X cannot be negative")
    @Column(name = "position_x")
    @Builder.Default
    private Integer positionX = 0;

    @Min(value = 0, message = "Position Y cannot be negative")
    @Column(name = "position_y")
    @Builder.Default
    private Integer positionY = 0;

    @Min(value = 1, message = "Width must be at least 1")
    @Column(name = "width")
    @Builder.Default
    private Integer width = 4;

    @Min(value = 1, message = "Height must be at least 1")
    @Column(name = "height")
    @Builder.Default
    private Integer height = 3;

    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Size(max = 100, message = "Created by cannot exceed 100 characters")
    @Column(name = "created_by", length = 100)
    private String createdBy;

    @Size(max = 100, message = "Updated by cannot exceed 100 characters")
    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Widget type enumeration
     */
    public enum WidgetType {
        KPI("Key Performance Indicator"),
        CHART("Chart/Graph"),
        TABLE("Data Table"),
        METRIC("Single Metric"),
        GAUGE("Gauge/Progress"),
        TREND("Trend Analysis"),
        COMPARISON("Comparison View"),
        HEATMAP("Heat Map"),
        CUSTOM("Custom Widget");

        private final String description;

        WidgetType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Chart type enumeration
     */
    public enum ChartType {
        LINE("Line Chart"),
        BAR("Bar Chart"),
        PIE("Pie Chart"),
        AREA("Area Chart"),
        SCATTER("Scatter Plot"),
        HISTOGRAM("Histogram"),
        BOX_PLOT("Box Plot"),
        HEATMAP("Heat Map"),
        GAUGE("Gauge Chart"),
        RADAR("Radar Chart");

        private final String description;

        ChartType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Get widget area (width * height)
     */
    public int getWidgetArea() {
        return width * height;
    }

    /**
     * Check if widget overlaps with another widget
     */
    public boolean overlapsWith(DashboardWidget other) {
        if (this.equals(other)) {
            return false;
        }

        return !(this.positionX + this.width <= other.positionX ||
                 other.positionX + other.width <= this.positionX ||
                 this.positionY + this.height <= other.positionY ||
                 other.positionY + other.height <= this.positionY);
    }

    /**
     * Get widget position as string
     */
    public String getPositionString() {
        return String.format("(%d,%d) %dx%d", positionX, positionY, width, height);
    }

    /**
     * Check if widget is a KPI type
     */
    public boolean isKpiWidget() {
        return widgetType == WidgetType.KPI || widgetType == WidgetType.METRIC;
    }

    /**
     * Check if widget is a chart type
     */
    public boolean isChartWidget() {
        return widgetType == WidgetType.CHART || chartType != null;
    }

    /**
     * Get widget summary
     */
    public String getWidgetSummary() {
        return String.format("%s (%s) - %s",
            title,
            widgetType.getDescription(),
            getPositionString());
    }

    /**
     * Validate widget configuration
     */
    @PrePersist
    @PreUpdate
    public void validate() {
        if (widgetType == WidgetType.CHART && chartType == null) {
            throw new IllegalArgumentException("Chart type is required for chart widgets");
        }

        if (positionX < 0 || positionY < 0) {
            throw new IllegalArgumentException("Widget position cannot be negative");
        }

        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Widget dimensions must be positive");
        }
    }
}