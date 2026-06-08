package com.ticketflow.order.repository;

import com.ticketflow.order.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for Order entity operations
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Find orders by customer email
     */
    List<Order> findByCustomerEmail(String customerEmail);

    /**
     * Find orders by status
     */
    List<Order> findByStatus(String status);

    /**
     * Find orders created after a specific timestamp
     */
    List<Order> findByCreatedAtAfter(LocalDateTime timestamp);

    /**
     * Count orders by status
     */
    long countByStatus(String status);

    /**
     * Find recent orders (useful for analytics)
     */
    @Query("SELECT o FROM Order o WHERE o.createdAt >= :startTime ORDER BY o.createdAt DESC")
    List<Order> findRecentOrders(LocalDateTime startTime);
}
