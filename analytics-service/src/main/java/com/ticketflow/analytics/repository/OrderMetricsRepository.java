package com.ticketflow.analytics.repository;

import com.ticketflow.analytics.entity.OrderMetrics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for OrderMetrics operations
 */
@Repository
public interface OrderMetricsRepository extends JpaRepository<OrderMetrics, Long> {

    /**
     * Find metrics by minute window
     */
    Optional<OrderMetrics> findByMinuteWindow(String minuteWindow);
}
