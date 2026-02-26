package com.bank.payment.application.service;

import com.bank.payment.domain.exception.IdempotencyConflictException;
import com.bank.payment.domain.exception.InvalidIdempotencyKeyException;
import com.bank.payment.domain.model.IdempotencyRecord;
import com.bank.payment.domain.port.out.IdempotencyPersistencePort;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/**
 * Service for managing idempotency of operations.
 * Ensures that duplicate requests with the same idempotency key
 * are handled safely.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "PersistencePort is a Spring-managed bean")
public class IdempotencyService {
    
    private final IdempotencyPersistencePort persistencePort;
    private static final int EXPIRATION_HOURS = 24;
    
    /**
     * Validates an idempotency key format.
     *
     * @param idempotencyKey the key to validate
     * @throws InvalidIdempotencyKeyException if the key is invalid
     */
    public void validateIdempotencyKey(String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.trim().isEmpty()) {
            throw new InvalidIdempotencyKeyException("Idempotency-Key header is required");
        }
        
        if (idempotencyKey.length() > 255) {
            throw new InvalidIdempotencyKeyException("Idempotency-Key must not exceed 255 characters");
        }
        
        // Check if key contains only allowed characters (alphanumeric, hyphen, underscore)
        if (!idempotencyKey.matches("^[a-zA-Z0-9_-]+$")) {
            throw new InvalidIdempotencyKeyException(
                    "Idempotency-Key must contain only alphanumeric characters, hyphens, and underscores");
        }
    }
    
    /**
     * Checks if a request with the given idempotency key already exists.
     * If it exists and the request hash matches, returns the existing payment order ID.
     * If it exists but the hash doesn't match, throws an exception.
     *
     * @param idempotencyKey the idempotency key
     * @param requestData the request data to hash
     * @return the existing payment order ID if found, null otherwise
     * @throws IdempotencyConflictException if the key exists with different data
     */
    public String checkIdempotency(String idempotencyKey, String requestData) {
        log.debug("Checking idempotency for key: {}", idempotencyKey);
        
        IdempotencyRecord existing = persistencePort.findByKey(idempotencyKey);
        
        if (existing == null) {
            log.debug("No existing idempotency record found for key: {}", idempotencyKey);
            return null;
        }
        
        // Check if record has expired
        if (existing.isExpired()) {
            log.info("Idempotency record expired for key: {}, deleting", idempotencyKey);
            persistencePort.deleteByKey(idempotencyKey);
            return null;
        }
        
        // Calculate hash of current request
        String currentHash = calculateHash(requestData);
        
        // Check if the request is the same
        if (existing.matchesRequestHash(currentHash)) {
            log.info("Idempotent request detected for key: {}, returning existing payment order: {}", 
                    idempotencyKey, existing.getPaymentOrderId());
            return existing.getPaymentOrderId();
        } else {
            log.error("Idempotency conflict for key: {}, request data differs", idempotencyKey);
            throw new IdempotencyConflictException(idempotencyKey);
        }
    }
    
    /**
     * Saves an idempotency record.
     *
     * @param idempotencyKey the idempotency key
     * @param paymentOrderId the payment order ID
     * @param requestData the request data to hash
     */
    public void saveIdempotencyRecord(String idempotencyKey, String paymentOrderId, String requestData) {
        log.debug("Saving idempotency record for key: {}, payment order: {}", 
                idempotencyKey, paymentOrderId);
        
        String requestHash = calculateHash(requestData);
        
        IdempotencyRecord record = IdempotencyRecord.create(
                idempotencyKey,
                paymentOrderId,
                requestHash,
                EXPIRATION_HOURS
        );
        
        persistencePort.save(record);
        log.info("Idempotency record saved for key: {}", idempotencyKey);
    }
    
    /**
     * Calculates SHA-256 hash of the request data.
     *
     * @param data the data to hash
     * @return base64-encoded hash
     */
    private String calculateHash(String data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            log.error("Error calculating hash", e);
            throw new RuntimeException("Error calculating request hash", e);
        }
    }
}
