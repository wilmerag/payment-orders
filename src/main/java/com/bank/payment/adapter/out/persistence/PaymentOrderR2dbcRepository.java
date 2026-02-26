package com.bank.payment.adapter.out.persistence;

import com.bank.payment.adapter.out.persistence.entity.PaymentOrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * JPA Repository for PaymentOrderEntity.
 * Provides database operations.
 */
@Repository
public interface PaymentOrderR2dbcRepository extends JpaRepository<PaymentOrderEntity, String> {

    /**
     * Check if a payment order exists by external id.
     *
     * @param externalId the external id
     * @return true if exists, false otherwise
     */
    boolean existsByExternalId(String externalId);
}
