package com.inventory.management.analyticsdashboard.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Dashboard Entity
 *
 * Represents a customizable dashboard configuration with widgets and KPIs.
 * Users can create personalized dashboards with different analytics views.
 */
@Entity
@Table(name = "dashboards", indexes = {
    @Index(name = "idx_dashboard_user", columnList = "user_id"),
    @Index(name = "idx_dashboard_name", columnList = "name"),
    @Index(name = "idx_dashboard_active", columnList = "is_active"),
    @Index(name = "idx_dashboard_created", columnList = "created_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Dashboard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Dashboard name is required")
    @Size(max = 100, message = "Dashboard name cannot exceed 100 characters")
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "user_id")
    private Long userId;

    @Size(max = 100, message = "User name cannot exceed 100 characters")
    @Column(name = "user_name", length = 100)
    private String userName;

    @Enumerated(EnumType.STRING)
    @Column(name = "dashboard_type")
    @Builder.Default
    private DashboardType dashboardType = DashboardType.PERSONAL;

    @Column(name = "layout_config", columnDefinition = "TEXT")
    private String layoutConfig;

    @Column(name = "filter_config", columnDefinition = "TEXT")
    private String filterConfig;

    @Builder.Default
    @Column(name = "is_default", nullable = false)
    private Boolean isDefault = false;

    @Builder.Default
    @Column(name = "is_public", nullable = false)
    private Boolean isPublic = false;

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

    @OneToMany(mappedBy = "dashboard", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<DashboardWidget> widgets = new ArrayList<>();

    /**
     * Dashboard type enumeration
     */
    public enum DashboardType {
        SYSTEM("System Dashboard"),
        PERSONAL("Personal Dashboard"),
        TEAM("Team Dashboard"),
        DEPARTMENT("Department Dashboard"),
        EXECUTIVE("Executive Dashboard");

        private final String description;

        DashboardType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Get active widgets
     */
    public List<DashboardWidget> getActiveWidgets() {
        return widgets.stream()
            .filter(DashboardWidget::getIsActive)
            .toList();
    }

    /**
     * Get widgets by type
     */
    public List<DashboardWidget> getWidgetsByType(DashboardWidget.WidgetType widgetType) {
        return widgets.stream()
            .filter(widget -> widget.getWidgetType() == widgetType && widget.getIsActive())
            .toList();
    }

    /**
     * Check if dashboard is accessible by user
     */
    public boolean isAccessibleBy(Long userId) {
        if (isPublic) {
            return true;
        }
        return this.userId != null && this.userId.equals(userId);
    }

    /**
     * Get dashboard age in days
     */
    public long getDashboardAgeInDays() {
        return java.time.temporal.ChronoUnit.DAYS.between(createdAt, LocalDateTime.now());
    }

    /**
     * Check if dashboard is recently created
     */
    public boolean isRecentlyCreated() {
        return getDashboardAgeInDays() <= 7;
    }

    /**
     * Get dashboard summary
     */
    public String getDashboardSummary() {
        return String.format("%s (%s) - %d widgets",
            name,
            dashboardType.getDescription(),
            widgets.size());
    }
}