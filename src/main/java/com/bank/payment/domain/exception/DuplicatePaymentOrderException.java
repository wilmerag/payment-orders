package com.bank.payment.domain.exception;

/**
 * Exception thrown when a payment order already exists.
 */
public class DuplicatePaymentOrderException extends RuntimeException {
    
    private final String externalId;

    public DuplicatePaymentOrderException(String externalId) {
        super(String.format("Payment order already exists with external id: %s", externalId));
        this.externalId = externalId;
    }

    public String getExternalId() {
        return externalId;
    }
}
