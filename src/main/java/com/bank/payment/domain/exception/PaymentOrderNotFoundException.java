package com.bank.payment.domain.exception;

/**
 * Exception thrown when a payment order is not found.
 */
public class PaymentOrderNotFoundException extends RuntimeException {
    
    private final String paymentOrderId;

    public PaymentOrderNotFoundException(String paymentOrderId) {
        super(String.format("Payment order not found with id: %s", paymentOrderId));
        this.paymentOrderId = paymentOrderId;
    }

    public String getPaymentOrderId() {
        return paymentOrderId;
    }
}
