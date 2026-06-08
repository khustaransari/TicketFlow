package com.ticketflow.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Order Service Application
 * Microservice for order management with optimistic locking and Kafka integration
 */
@SpringBootApplication
@EnableAsync // Enable async processing for Kafka events
public class OrderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}
