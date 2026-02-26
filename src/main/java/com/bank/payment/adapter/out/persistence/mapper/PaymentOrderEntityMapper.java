package com.bank.payment.adapter.out.persistence.mapper;

import com.bank.payment.adapter.out.persistence.entity.PaymentOrderEntity;
import com.bank.payment.domain.model.PaymentOrder;
import com.bank.payment.domain.model.PaymentOrderStatus;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting between PaymentOrder domain model and PaymentOrderEntity.
 * Handles the transformation between domain and persistence layers.
 */
@Component
public class PaymentOrderEntityMapper {

    /**
     * Convert domain model to entity.
     *
     * @param paymentOrder the domain model
     * @return the entity
     */
    public PaymentOrderEntity toEntity(PaymentOrder paymentOrder) {
        if (paymentOrder == null) {
            return null;
        }

        return PaymentOrderEntity.builder()
                .paymentOrderId(paymentOrder.getPaymentOrderId())
                .externalId(paymentOrder.getExternalId())
                .debtorIban(paymentOrder.getDebtorIban())
                .creditorIban(paymentOrder.getCreditorIban())
                .amount(paymentOrder.getAmount())
                .currency(paymentOrder.getCurrency())
                .remittanceInfo(paymentOrder.getRemittanceInfo())
                .requestedExecutionDate(paymentOrder.getRequestedExecutionDate())
                .status(paymentOrder.getStatus() != null ? paymentOrder.getStatus().name() : null)
                .lastUpdate(paymentOrder.getLastUpdate())
                .createdAt(paymentOrder.getCreatedAt())
                .build();
    }

    /**
     * Convert entity to domain model.
     *
     * @param entity the entity
     * @return the domain model
     */
    public PaymentOrder toDomain(PaymentOrderEntity entity) {
        if (entity == null) {
            return null;
        }

        return PaymentOrder.builder()
                .paymentOrderId(entity.getPaymentOrderId())
                .externalId(entity.getExternalId())
                .debtorIban(entity.getDebtorIban())
                .creditorIban(entity.getCreditorIban())
                .amount(entity.getAmount())
                .currency(entity.getCurrency())
                .remittanceInfo(entity.getRemittanceInfo())
                .requestedExecutionDate(entity.getRequestedExecutionDate())
                .status(entity.getStatus() != null ? PaymentOrderStatus.valueOf(entity.getStatus()) : null)
                .lastUpdate(entity.getLastUpdate())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
