package com.bank.payment.domain.model;

/**
 * Payment Order Status enumeration.
 * Represents the possible states of a payment order.
 */
public enum PaymentOrderStatus {
    PENDING,
    PROCESSING,
    SETTLED,
    FAILED,
    CANCELLED
}
