package com.bank.payment.domain.port.out;

import com.bank.payment.domain.model.IdempotencyRecord;

/**
 * Output port for idempotency record persistence.
 * Interface to be implemented by the persistence adapter.
 */
public interface IdempotencyPersistencePort {
    
    /**
     * Save an idempotency record.
     *
     * @param record the idempotency record to save
     * @return the saved record
     */
    IdempotencyRecord save(IdempotencyRecord record);
    
    /**
     * Find an idempotency record by key.
     *
     * @param idempotencyKey the idempotency key
     * @return the idempotency record or null if not found
     */
    IdempotencyRecord findByKey(String idempotencyKey);
    
    /**
     * Delete an idempotency record.
     *
     * @param idempotencyKey the idempotency key
     */
    void deleteByKey(String idempotencyKey);
    
    /**
     * Delete all expired idempotency records.
     */
    void deleteExpired();
}
