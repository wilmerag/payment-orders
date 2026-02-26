package com.bank.payment.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Idempotency Record Domain Model.
 * Stores information about idempotent requests to ensure safe retries.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IdempotencyRecord {
    
    /**
     * The idempotency key provided by the client.
     */
    private String idempotencyKey;
    
    /**
     * The payment order ID associated with this idempotent request.
     */
    private String paymentOrderId;
    
    /**
     * Hash of the request body to detect conflicting requests.
     */
    private String requestHash;
    
    /**
     * Timestamp when this record was created.
     */
    private LocalDateTime createdAt;
    
    /**
     * Timestamp when this record expires.
     * Idempotency records should be kept for a limited time (e.g., 24 hours).
     */
    private LocalDateTime expiresAt;
    
    /**
     * Creates a new idempotency record.
     */
    public static IdempotencyRecord create(
            String idempotencyKey,
            String paymentOrderId,
            String requestHash,
            int expirationHours) {
        
        LocalDateTime now = LocalDateTime.now();
        
        return IdempotencyRecord.builder()
                .idempotencyKey(idempotencyKey)
                .paymentOrderId(paymentOrderId)
                .requestHash(requestHash)
                .createdAt(now)
                .expiresAt(now.plusHours(expirationHours))
                .build();
    }
    
    /**
     * Checks if this record has expired.
     */
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }
    
    /**
     * Checks if the request hash matches.
     */
    public boolean matchesRequestHash(String hash) {
        return this.requestHash.equals(hash);
    }
}
