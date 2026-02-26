package com.bank.payment.application.service;

import com.bank.payment.domain.exception.DuplicatePaymentOrderException;
import com.bank.payment.domain.exception.PaymentOrderNotFoundException;
import com.bank.payment.domain.model.PaymentOrder;
import com.bank.payment.domain.port.in.GetPaymentOrderStatusUseCase;
import com.bank.payment.domain.port.in.GetPaymentOrderUseCase;
import com.bank.payment.domain.port.in.SubmitPaymentOrderUseCase;
import com.bank.payment.domain.port.out.PaymentOrderPersistencePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Payment Order Service.
 * Implements all use cases for payment order operations.
 * This is the application layer in hexagonal architecture.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentOrderService implements 
        SubmitPaymentOrderUseCase, 
        GetPaymentOrderUseCase,
        GetPaymentOrderStatusUseCase {

    private final PaymentOrderPersistencePort persistencePort;
    private final IdempotencyService idempotencyService;

    @Override
    public PaymentOrder submitPaymentOrder(PaymentOrder paymentOrder) {
        log.info("Submitting payment order with external id: {}", paymentOrder.getExternalId());
        
        if (persistencePort.existsByExternalId(paymentOrder.getExternalId())) {
            log.warn("Payment order already exists with external id: {}", 
                    paymentOrder.getExternalId());
            throw new DuplicatePaymentOrderException(paymentOrder.getExternalId());
        }
        
        var saved = persistencePort.save(paymentOrder);
        log.info("Payment order created successfully with id: {}", saved.getPaymentOrderId());
        
        return saved;
    }
    
    /**
     * Submit a payment order with idempotency support.
     * 
     * @param paymentOrder the payment order to submit
     * @param idempotencyKey the idempotency key from the request header
     * @param requestData the serialized request data for hash comparison
     * @return the created or existing payment order
     */
    public PaymentOrder submitPaymentOrderWithIdempotency(
            PaymentOrder paymentOrder, 
            String idempotencyKey, 
            String requestData) {
        
        log.info("Submitting payment order with idempotency key: {}", idempotencyKey);
        
        // Validate idempotency key format
        idempotencyService.validateIdempotencyKey(idempotencyKey);
        
        // Check if this is a duplicate idempotent request
        String existingPaymentOrderId = idempotencyService.checkIdempotency(idempotencyKey, requestData);
        
        if (existingPaymentOrderId != null) {
            // Return the existing payment order for this idempotency key
            log.info("Returning existing payment order for idempotency key: {}", idempotencyKey);
            return getPaymentOrder(existingPaymentOrderId);
        }
        
        // This is a new request, check for duplicate external ID
        if (persistencePort.existsByExternalId(paymentOrder.getExternalId())) {
            log.warn("Payment order already exists with external id: {}", 
                    paymentOrder.getExternalId());
            throw new DuplicatePaymentOrderException(paymentOrder.getExternalId());
        }
        
        // Save the payment order
        var saved = persistencePort.save(paymentOrder);
        log.info("Payment order created successfully with id: {}", saved.getPaymentOrderId());
        
        // Save idempotency record
        idempotencyService.saveIdempotencyRecord(
                idempotencyKey, 
                saved.getPaymentOrderId(), 
                requestData
        );
        
        return saved;
    }

    @Override
    public PaymentOrder getPaymentOrder(String paymentOrderId) {
        log.info("Getting payment order with id: {}", paymentOrderId);
        
        var order = persistencePort.findById(paymentOrderId);
        
        if (order == null) {
            log.error("Payment order not found: {}", paymentOrderId);
            throw new PaymentOrderNotFoundException(paymentOrderId);
        }
        
        log.info("Payment order found: {}", paymentOrderId);
        return order;
    }

    @Override
    public PaymentOrder getPaymentOrderStatus(String paymentOrderId) {
        log.info("Getting payment order status for id: {}", paymentOrderId);
        
        var order = persistencePort.findById(paymentOrderId);
        
        if (order == null) {
            log.error("Payment order not found: {}", paymentOrderId);
            throw new PaymentOrderNotFoundException(paymentOrderId);
        }
        
        log.info("Payment order status retrieved: {} - {}", paymentOrderId, order.getStatus());
        return order;
    }
}
