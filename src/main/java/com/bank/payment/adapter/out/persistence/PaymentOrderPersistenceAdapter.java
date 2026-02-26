package com.bank.payment.adapter.out.persistence;

import com.bank.payment.adapter.out.persistence.mapper.PaymentOrderEntityMapper;
import com.bank.payment.domain.model.PaymentOrder;
import com.bank.payment.domain.port.out.PaymentOrderPersistencePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Persistence Adapter for PaymentOrder.
 * Implements the output port for persistence operations.
 * This is the outbound adapter in hexagonal architecture.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentOrderPersistenceAdapter implements PaymentOrderPersistencePort {

    private final PaymentOrderR2dbcRepository repository;
    private final PaymentOrderEntityMapper mapper;

    @Override
    public PaymentOrder save(PaymentOrder paymentOrder) {
        log.debug("Saving payment order: {}", paymentOrder.getPaymentOrderId());
        
        var entity = mapper.toEntity(paymentOrder);
        var savedEntity = repository.save(entity);
        var saved = mapper.toDomain(savedEntity);
        
        log.debug("Payment order saved successfully: {}", saved.getPaymentOrderId());
        return saved;
    }

    @Override
    public PaymentOrder findById(String paymentOrderId) {
        log.debug("Finding payment order by id: {}", paymentOrderId);
        
        var found = repository.findById(paymentOrderId)
                .map(mapper::toDomain)
                .orElse(null);
        
        if (found != null) {
            log.debug("Payment order found: {}", paymentOrderId);
        } else {
            log.debug("Payment order not found: {}", paymentOrderId);
        }
        
        return found;
    }

    @Override
    public boolean existsByExternalId(String externalId) {
        log.debug("Checking if payment order exists by external id: {}", externalId);
        
        var exists = repository.existsByExternalId(externalId);
        log.debug("Payment order exists with external id {}: {}", externalId, exists);
        
        return exists;
    }
}
