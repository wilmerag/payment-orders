package com.bank.payment.domain.port.in;

import com.bank.payment.domain.model.PaymentOrder;

/**
 * Use Case: Submit a new payment order.
 * Input port in hexagonal architecture.
 */
public interface SubmitPaymentOrderUseCase {
    
    /**
     * Submit a new payment order.
     *
     * @param paymentOrder the payment order to submit
     * @return the created payment order
     */
    PaymentOrder submitPaymentOrder(PaymentOrder paymentOrder);
}
