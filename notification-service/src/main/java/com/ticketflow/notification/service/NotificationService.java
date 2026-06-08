package com.ticketflow.notification.service;

import com.ticketflow.common.event.OrderEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

/**
 * Notification Service - Consumer 1
 * Listens to order events and sends notifications
 * Simulates email/SMS notifications (placeholder)
 */
@Service
@Slf4j
public class NotificationService {

    /**
     * Listen to order-events topic and process notifications
     */
    @KafkaListener(topics = "${kafka.topic.order-events}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeOrderEvent(OrderEvent event) {
        log.info("=================================================================");
        log.info("📧 NOTIFICATION SERVICE - Received Order Event");
        log.info("=================================================================");
        log.info("Event Type: {}", event.getEventType());
        log.info("Order ID: {}", event.getOrderId());
        log.info("Customer: {} ({})", event.getCustomerName(), event.getCustomerEmail());
        log.info("Product: {}", event.getProductName());
        log.info("Quantity: {}", event.getQuantity());
        log.info("Amount: ${}", event.getTotalAmount());
        log.info("Status: {}", event.getStatus());
        log.info("Timestamp: {}", event.getTimestamp());
        log.info("=================================================================");

        try {
            // Simulate notification processing
            sendNotification(event);
            log.info("✅ Notification sent successfully for Order ID: {}", event.getOrderId());
        } catch (Exception e) {
            log.error("❌ Failed to send notification for Order ID: {}", event.getOrderId(), e);
        }
    }

    /**
     * Simulate sending email/SMS notification
     * In production, this would integrate with services like:
     * - SendGrid, AWS SES for emails
     * - Twilio, SNS for SMS
     * - Push notification services
     */
    private void sendNotification(OrderEvent event) {
        switch (event.getEventType()) {
            case ORDER_CREATED:
                sendOrderCreatedNotification(event);
                break;
            case ORDER_UPDATED:
                sendOrderUpdatedNotification(event);
                break;
            case ORDER_DELETED:
                sendOrderDeletedNotification(event);
                break;
            default:
                log.warn("Unknown event type: {}", event.getEventType());
        }
    }

    private void sendOrderCreatedNotification(OrderEvent event) {
        log.info("📨 Sending 'Order Confirmation' email to: {}", event.getCustomerEmail());
        log.info("   Subject: Your Order #{} has been received!", event.getOrderId());
        log.info("   Body: Thank you for your order of {} x {}. Total: ${}", 
                event.getQuantity(), event.getProductName(), event.getTotalAmount());
        
        // Placeholder: In production, call email service API
        // emailService.send(event.getCustomerEmail(), subject, body);
    }

    private void sendOrderUpdatedNotification(OrderEvent event) {
        log.info("📨 Sending 'Order Update' email to: {}", event.getCustomerEmail());
        log.info("   Subject: Your Order #{} has been updated", event.getOrderId());
        log.info("   Body: Order status updated to: {}", event.getStatus());
        
        // Placeholder: In production, call email service API
    }

    private void sendOrderDeletedNotification(OrderEvent event) {
        log.info("📨 Sending 'Order Cancellation' email to: {}", event.getCustomerEmail());
        log.info("   Subject: Your Order #{} has been cancelled", event.getOrderId());
        log.info("   Body: Your order has been cancelled. Refund will be processed.");
        
        // Placeholder: In production, call email service API
    }
}
