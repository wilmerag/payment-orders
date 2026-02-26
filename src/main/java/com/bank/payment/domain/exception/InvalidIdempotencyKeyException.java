package com.bank.payment.domain.exception;

/**
 * Exception thrown when an idempotency key is missing or invalid.
 */
public class InvalidIdempotencyKeyException extends RuntimeException {
    
    public InvalidIdempotencyKeyException(String message) {
        super(message);
    }
}
