package com.ticketflow.order.exception;

/**
 * Exception thrown when optimistic locking conflict occurs
 * Returns 409 Conflict to the client
 */
public class OptimisticLockingException extends RuntimeException {
    
    public OptimisticLockingException(String message) {
        super(message);
    }
    
    public OptimisticLockingException(String message, Throwable cause) {
        super(message, cause);
    }
}
