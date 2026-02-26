package com.bank.payment.domain.exception;

/**
 * Exception thrown when an idempotency key is reused with different request data.
 * This indicates a conflict where the same idempotency key is being used
 * for a different operation.
 */
public class IdempotencyConflictException extends RuntimeException {
    
    private final String idempotencyKey;

    public IdempotencyConflictException(String idempotencyKey) {
        super(String.format("Idempotency conflict detected for key: %s. " +
                "The same idempotency key was used with different request data.", idempotencyKey));
        this.idempotencyKey = idempotencyKey;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }
}
