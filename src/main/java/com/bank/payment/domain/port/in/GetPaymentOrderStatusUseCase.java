package com.bank.payment.domain.port.in;

import com.bank.payment.domain.model.PaymentOrder;

/**
 * Use Case: Get payment order status.
 * Input port in hexagonal architecture.
 */
public interface GetPaymentOrderStatusUseCase {
    
    /**
     * Get the status of a payment order.
     *
     * @param paymentOrderId the payment order id
     * @return the payment order with status information
     */
    PaymentOrder getPaymentOrderStatus(String paymentOrderId);
}
