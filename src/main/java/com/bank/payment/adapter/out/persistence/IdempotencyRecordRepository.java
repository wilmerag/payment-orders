package com.bank.payment.adapter.out.persistence;

import com.bank.payment.adapter.out.persistence.entity.IdempotencyRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

/**
 * JPA Repository for IdempotencyRecordEntity.
 * Provides database operations for idempotency records.
 */
@Repository
public interface IdempotencyRecordRepository extends JpaRepository<IdempotencyRecordEntity, String> {

    /**
     * Delete all idempotency records that have expired.
     *
     * @param now the current timestamp
     */
    @Modifying
    @Query("DELETE FROM IdempotencyRecordEntity i WHERE i.expiresAt < :now")
    void deleteByExpiresAtBefore(LocalDateTime now);
}
