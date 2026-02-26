package com.bank.payment.domain.port.out;

import com.bank.payment.domain.model.PaymentOrder;

/**
 * Output port for payment order persistence.
 * Interface to be implemented by the persistence adapter.
 */
public interface PaymentOrderPersistencePort {
    
    /**
     * Save a payment order.
     *
     * @param paymentOrder the payment order to save
     * @return the saved payment order
     */
    PaymentOrder save(PaymentOrder paymentOrder);

    /**
     * Find a payment order by id.
     *
     * @param paymentOrderId the payment order id
     * @return the payment order or null
     */
    PaymentOrder findById(String paymentOrderId);

    /**
     * Check if a payment order exists by external id.
     *
     * @param externalId the external id
     * @return true if exists, false otherwise
     */
    boolean existsByExternalId(String externalId);
}
