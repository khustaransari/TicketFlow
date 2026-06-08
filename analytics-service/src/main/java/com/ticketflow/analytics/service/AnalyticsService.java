package com.ticketflow.analytics.service;

import com.ticketflow.analytics.entity.OrderMetrics;
import com.ticketflow.analytics.repository.OrderMetricsRepository;
import com.ticketflow.common.event.OrderEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Analytics Service - Consumer 2
 * Listens to order events and aggregates metrics
 * Stores analytics data per minute window in MySQL
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AnalyticsService {

    private final OrderMetricsRepository metricsRepository;
    private static final DateTimeFormatter MINUTE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /**
     * Listen to order-events topic and aggregate metrics
     */
    @KafkaListener(topics = "${kafka.topic.order-events}", groupId = "${spring.kafka.consumer.group-id}")
    @Transactional
    public void consumeOrderEvent(OrderEvent event) {
        log.info("=================================================================");
        log.info("📊 ANALYTICS SERVICE - Received Order Event");
        log.info("=================================================================");
        log.info("Event Type: {}", event.getEventType());
        log.info("Order ID: {}", event.getOrderId());
        log.info("Amount: ${}", event.getTotalAmount());
        log.info("Status: {}", event.getStatus());
        log.info("=================================================================");

        try {
            if (event.getEventType() == OrderEvent.EventType.ORDER_CREATED) {
                aggregateMetrics(event);
                log.info("✅ Metrics aggregated successfully for Order ID: {}", event.getOrderId());
            } else {
                log.info("ℹ️  Event type {} - No aggregation needed", event.getEventType());
            }
        } catch (Exception e) {
            log.error("❌ Failed to aggregate metrics for Order ID: {}", event.getOrderId(), e);
        }
    }

    /**
     * Aggregate order metrics per minute window
     */
    private void aggregateMetrics(OrderEvent event) {
        LocalDateTime timestamp = event.getTimestamp();
        String minuteWindow = timestamp.format(MINUTE_FORMATTER);

        OrderMetrics metrics = metricsRepository.findByMinuteWindow(minuteWindow)
                .orElse(OrderMetrics.builder()
                        .minuteWindow(minuteWindow)
                        .totalOrders(0L)
                        .totalRevenue(BigDecimal.ZERO)
                        .avgOrderValue(BigDecimal.ZERO)
                        .pendingCount(0L)
                        .confirmedCount(0L)
                        .processingCount(0L)
                        .shippedCount(0L)
                        .deliveredCount(0L)
                        .cancelledCount(0L)
                        .timestamp(timestamp)
                        .build());

        // Update metrics
        metrics.setTotalOrders(metrics.getTotalOrders() + 1);
        metrics.setTotalRevenue(metrics.getTotalRevenue().add(event.getTotalAmount()));
        
        // Calculate average order value
        BigDecimal avgValue = metrics.getTotalRevenue()
                .divide(BigDecimal.valueOf(metrics.getTotalOrders()), 2, RoundingMode.HALF_UP);
        metrics.setAvgOrderValue(avgValue);

        // Update status counts
        updateStatusCounts(metrics, event.getStatus());

        // Save metrics
        OrderMetrics savedMetrics = metricsRepository.save(metrics);

        log.info("📈 ANALYTICS UPDATE:");
        log.info("   Minute Window: {}", savedMetrics.getMinuteWindow());
        log.info("   Total Orders: {}", savedMetrics.getTotalOrders());
        log.info("   Total Revenue: ${}", savedMetrics.getTotalRevenue());
        log.info("   Avg Order Value: ${}", savedMetrics.getAvgOrderValue());
        log.info("   Status Distribution - PENDING: {}, CONFIRMED: {}, PROCESSING: {}, SHIPPED: {}, DELIVERED: {}, CANCELLED: {}",
                savedMetrics.getPendingCount(),
                savedMetrics.getConfirmedCount(),
                savedMetrics.getProcessingCount(),
                savedMetrics.getShippedCount(),
                savedMetrics.getDeliveredCount(),
                savedMetrics.getCancelledCount());
    }

    /**
     * Update status-based counters
     */
    private void updateStatusCounts(OrderMetrics metrics, String status) {
        switch (status.toUpperCase()) {
            case "PENDING":
                metrics.setPendingCount(metrics.getPendingCount() + 1);
                break;
            case "CONFIRMED":
                metrics.setConfirmedCount(metrics.getConfirmedCount() + 1);
                break;
            case "PROCESSING":
                metrics.setProcessingCount(metrics.getProcessingCount() + 1);
                break;
            case "SHIPPED":
                metrics.setShippedCount(metrics.getShippedCount() + 1);
                break;
            case "DELIVERED":
                metrics.setDeliveredCount(metrics.getDeliveredCount() + 1);
                break;
            case "CANCELLED":
                metrics.setCancelledCount(metrics.getCancelledCount() + 1);
                break;
            default:
                log.warn("Unknown status: {}", status);
        }
    }
}
