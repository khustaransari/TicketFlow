package com.ticketflow.analytics.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity for storing aggregated order metrics
 * Tracks orders per minute, total revenue, and other analytics
 */
@Entity
@Table(name = "order_metrics", indexes = {
    @Index(name = "idx_timestamp", columnList = "timestamp"),
    @Index(name = "idx_minute_window", columnList = "minute_window")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderMetrics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "minute_window", nullable = false)
    private String minuteWindow; // Format: "yyyy-MM-dd HH:mm"

    @Column(name = "total_orders", nullable = false)
    private Long totalOrders;

    @Column(name = "total_revenue", precision = 15, scale = 2)
    private BigDecimal totalRevenue;

    @Column(name = "avg_order_value", precision = 12, scale = 2)
    private BigDecimal avgOrderValue;

    @Column(name = "pending_count")
    private Long pendingCount;

    @Column(name = "confirmed_count")
    private Long confirmedCount;

    @Column(name = "processing_count")
    private Long processingCount;

    @Column(name = "shipped_count")
    private Long shippedCount;

    @Column(name = "delivered_count")
    private Long deliveredCount;

    @Column(name = "cancelled_count")
    private Long cancelledCount;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
