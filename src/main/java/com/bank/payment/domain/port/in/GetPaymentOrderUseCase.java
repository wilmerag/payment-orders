package com.bank.payment.domain.port.in;

import com.bank.payment.domain.model.PaymentOrder;

/**
 * Use Case: Get a payment order by id.
 * Input port in hexagonal architecture.
 */
public interface GetPaymentOrderUseCase {
    
    /**
     * Get a payment order by its id.
     *
     * @param paymentOrderId the payment order id
     * @return the payment order
     */
    PaymentOrder getPaymentOrder(String paymentOrderId);
}
