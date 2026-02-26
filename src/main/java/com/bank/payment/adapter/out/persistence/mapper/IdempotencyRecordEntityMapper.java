package com.bank.payment.adapter.out.persistence.mapper;

import com.bank.payment.adapter.out.persistence.entity.IdempotencyRecordEntity;
import com.bank.payment.domain.model.IdempotencyRecord;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting between IdempotencyRecord domain model and IdempotencyRecordEntity.
 * Handles the transformation between domain and persistence layers.
 */
@Component
public class IdempotencyRecordEntityMapper {

    /**
     * Convert domain model to entity.
     *
     * @param record the domain model
     * @return the entity
     */
    public IdempotencyRecordEntity toEntity(IdempotencyRecord record) {
        if (record == null) {
            return null;
        }

        return IdempotencyRecordEntity.builder()
                .idempotencyKey(record.getIdempotencyKey())
                .paymentOrderId(record.getPaymentOrderId())
                .requestHash(record.getRequestHash())
                .createdAt(record.getCreatedAt())
                .expiresAt(record.getExpiresAt())
                .build();
    }

    /**
     * Convert entity to domain model.
     *
     * @param entity the entity
     * @return the domain model
     */
    public IdempotencyRecord toDomain(IdempotencyRecordEntity entity) {
        if (entity == null) {
            return null;
        }

        return IdempotencyRecord.builder()
                .idempotencyKey(entity.getIdempotencyKey())
                .paymentOrderId(entity.getPaymentOrderId())
                .requestHash(entity.getRequestHash())
                .createdAt(entity.getCreatedAt())
                .expiresAt(entity.getExpiresAt())
                .build();
    }
}
