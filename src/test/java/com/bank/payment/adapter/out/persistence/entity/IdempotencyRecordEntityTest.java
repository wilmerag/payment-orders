package com.bank.payment.adapter.out.persistence.entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

/**
 * Unit tests for IdempotencyRecordEntity.
 * Tests Lombok-generated getters, setters, and builders.
 */
@DisplayName("IdempotencyRecordEntity Tests")
class IdempotencyRecordEntityTest {

    private static final String IDEMPOTENCY_KEY = "IDEM123456789";
    private static final String PAYMENT_ORDER_ID = "PO123456789";
    private static final String REQUEST_HASH = "4d967a2a6991c6e7b5e8d9c6b1a2f3e4d5c6b7a8";
    private static final LocalDateTime CREATED_AT = LocalDateTime.now();
    private static final LocalDateTime EXPIRES_AT = LocalDateTime.now().plusHours(24);

    @Test
    @DisplayName("Should create IdempotencyRecordEntity using builder")
    void shouldCreateEntityUsingBuilder() {
        IdempotencyRecordEntity entity = IdempotencyRecordEntity.builder()
                .idempotencyKey(IDEMPOTENCY_KEY)
                .paymentOrderId(PAYMENT_ORDER_ID)
                .requestHash(REQUEST_HASH)
                .createdAt(CREATED_AT)
                .expiresAt(EXPIRES_AT)
                .build();

        assertThat(entity)
                .isNotNull()
                .extracting(
                        IdempotencyRecordEntity::getIdempotencyKey,
                        IdempotencyRecordEntity::getPaymentOrderId,
                        IdempotencyRecordEntity::getRequestHash,
                        IdempotencyRecordEntity::getCreatedAt,
                        IdempotencyRecordEntity::getExpiresAt
                )
                .containsExactly(
                        IDEMPOTENCY_KEY,
                        PAYMENT_ORDER_ID,
                        REQUEST_HASH,
                        CREATED_AT,
                        EXPIRES_AT
                );
    }

    @Test
    @DisplayName("Should create empty IdempotencyRecordEntity using no-arg constructor")
    void shouldCreateEmptyEntity() {
        IdempotencyRecordEntity entity = new IdempotencyRecordEntity();

        assertThat(entity)
                .isNotNull()
                .satisfies(e -> assertThat(e.getIdempotencyKey()).isNull())
                .satisfies(e -> assertThat(e.getPaymentOrderId()).isNull())
                .satisfies(e -> assertThat(e.getRequestHash()).isNull());
    }

    @Test
    @DisplayName("Should create IdempotencyRecordEntity using all-arg constructor")
    void shouldCreateEntityUsingAllArgConstructor() {
        IdempotencyRecordEntity entity = new IdempotencyRecordEntity(
                IDEMPOTENCY_KEY,
                PAYMENT_ORDER_ID,
                REQUEST_HASH,
                CREATED_AT,
                EXPIRES_AT
        );

        assertThat(entity.getIdempotencyKey()).isEqualTo(IDEMPOTENCY_KEY);
        assertThat(entity.getPaymentOrderId()).isEqualTo(PAYMENT_ORDER_ID);
        assertThat(entity.getRequestHash()).isEqualTo(REQUEST_HASH);
        assertThat(entity.getCreatedAt()).isEqualTo(CREATED_AT);
        assertThat(entity.getExpiresAt()).isEqualTo(EXPIRES_AT);
    }

    @Test
    @DisplayName("Should set IdempotencyKey using setter")
    void shouldSetIdempotencyKey() {
        IdempotencyRecordEntity entity = new IdempotencyRecordEntity();
        entity.setIdempotencyKey(IDEMPOTENCY_KEY);

        assertThat(entity.getIdempotencyKey()).isEqualTo(IDEMPOTENCY_KEY);
    }

    @Test
    @DisplayName("Should set PaymentOrderId using setter")
    void shouldSetPaymentOrderId() {
        IdempotencyRecordEntity entity = new IdempotencyRecordEntity();
        entity.setPaymentOrderId(PAYMENT_ORDER_ID);

        assertThat(entity.getPaymentOrderId()).isEqualTo(PAYMENT_ORDER_ID);
    }

    @Test
    @DisplayName("Should set RequestHash using setter")
    void shouldSetRequestHash() {
        IdempotencyRecordEntity entity = new IdempotencyRecordEntity();
        entity.setRequestHash(REQUEST_HASH);

        assertThat(entity.getRequestHash()).isEqualTo(REQUEST_HASH);
    }

    @Test
    @DisplayName("Should set CreatedAt using setter")
    void shouldSetCreatedAt() {
        IdempotencyRecordEntity entity = new IdempotencyRecordEntity();
        entity.setCreatedAt(CREATED_AT);

        assertThat(entity.getCreatedAt()).isEqualTo(CREATED_AT);
    }

    @Test
    @DisplayName("Should set ExpiresAt using setter")
    void shouldSetExpiresAt() {
        IdempotencyRecordEntity entity = new IdempotencyRecordEntity();
        entity.setExpiresAt(EXPIRES_AT);

        assertThat(entity.getExpiresAt()).isEqualTo(EXPIRES_AT);
    }

    @Test
    @DisplayName("Should have equals method working correctly")
    void shouldHaveEqualsWorking() {
        IdempotencyRecordEntity entity1 = new IdempotencyRecordEntity();
        entity1.setIdempotencyKey(IDEMPOTENCY_KEY);
        entity1.setPaymentOrderId(PAYMENT_ORDER_ID);

        IdempotencyRecordEntity entity2 = new IdempotencyRecordEntity();
        entity2.setIdempotencyKey(IDEMPOTENCY_KEY);
        entity2.setPaymentOrderId(PAYMENT_ORDER_ID);

        assertThat(entity1).isEqualTo(entity2);
    }

    @Test
    @DisplayName("Should have different objects when values differ")
    void shouldHaveDifferentObjectsWhenValuesDiffer() {
        IdempotencyRecordEntity entity1 = new IdempotencyRecordEntity();
        entity1.setIdempotencyKey(IDEMPOTENCY_KEY);

        IdempotencyRecordEntity entity2 = new IdempotencyRecordEntity();
        entity2.setIdempotencyKey("DIFFERENT_KEY");

        assertThat(entity1).isNotEqualTo(entity2);
    }

    @Test
    @DisplayName("Should have toString method")
    void shouldHaveToString() {
        IdempotencyRecordEntity entity = IdempotencyRecordEntity.builder()
                .idempotencyKey(IDEMPOTENCY_KEY)
                .paymentOrderId(PAYMENT_ORDER_ID)
                .build();

        assertThat(entity.toString())
                .contains(IDEMPOTENCY_KEY)
                .contains(PAYMENT_ORDER_ID);
    }

    @Test
    @DisplayName("Should have consistent hashCode for equal objects")
    void shouldHaveConsistentHashCode() {
        IdempotencyRecordEntity entity1 = new IdempotencyRecordEntity();
        entity1.setIdempotencyKey(IDEMPOTENCY_KEY);

        IdempotencyRecordEntity entity2 = new IdempotencyRecordEntity();
        entity2.setIdempotencyKey(IDEMPOTENCY_KEY);

        assertThat(entity1.hashCode()).isEqualTo(entity2.hashCode());
    }

    @Test
    @DisplayName("Should handle null values in builder")
    void shouldHandleNullValuesInBuilder() {
        IdempotencyRecordEntity entity = IdempotencyRecordEntity.builder()
                .idempotencyKey(IDEMPOTENCY_KEY)
                .createdAt(null)
                .expiresAt(null)
                .build();

        assertThat(entity.getIdempotencyKey()).isEqualTo(IDEMPOTENCY_KEY);
        assertThat(entity.getCreatedAt()).isNull();
        assertThat(entity.getExpiresAt()).isNull();
    }

    @Test
    @DisplayName("Should support builder partial initialization")
    void shouldSupportBuilderPartialInitialization() {
        IdempotencyRecordEntity entity = IdempotencyRecordEntity.builder()
                .idempotencyKey(IDEMPOTENCY_KEY)
                .paymentOrderId(PAYMENT_ORDER_ID)
                .build();

        assertThat(entity.getIdempotencyKey()).isEqualTo(IDEMPOTENCY_KEY);
        assertThat(entity.getPaymentOrderId()).isEqualTo(PAYMENT_ORDER_ID);
        assertThat(entity.getRequestHash()).isNull();
        assertThat(entity.getCreatedAt()).isNull();
    }

    @Test
    @DisplayName("Should handle various idempotency key formats")
    void shouldHandleVariousIdempotencyKeyFormats() {
        IdempotencyRecordEntity entity = new IdempotencyRecordEntity();

        entity.setIdempotencyKey("UUID-12345678-1234-5678-1234-567812345678");
        assertThat(entity.getIdempotencyKey()).isEqualTo("UUID-12345678-1234-5678-1234-567812345678");

        entity.setIdempotencyKey("LONG_KEY_WITH_SPECIAL_CHARS_!@#$%");
        assertThat(entity.getIdempotencyKey()).isEqualTo("LONG_KEY_WITH_SPECIAL_CHARS_!@#$%");
    }

    @Test
    @DisplayName("Should handle various hash formats")
    void shouldHandleVariousHashFormats() {
        IdempotencyRecordEntity entity = new IdempotencyRecordEntity();

        entity.setRequestHash("SHA256HASH123456789ABCDEF");
        assertThat(entity.getRequestHash()).isEqualTo("SHA256HASH123456789ABCDEF");

        entity.setRequestHash("ANOTHERHASHFORMAT1234567890");
        assertThat(entity.getRequestHash()).isEqualTo("ANOTHERHASHFORMAT1234567890");
    }

    @Test
    @DisplayName("Should validate expiration logic")
    void shouldValidateExpirationLogic() {
        IdempotencyRecordEntity entity = new IdempotencyRecordEntity();
        LocalDateTime now = LocalDateTime.now();

        entity.setCreatedAt(now);
        entity.setExpiresAt(now.plusHours(24));

        assertThat(entity.getExpiresAt()).isAfter(entity.getCreatedAt());
    }

    @Test
    @DisplayName("Should handle expired records")
    void shouldHandleExpiredRecords() {
        IdempotencyRecordEntity entity = new IdempotencyRecordEntity();
        LocalDateTime pastTime = LocalDateTime.now().minusHours(25);

        entity.setCreatedAt(pastTime);
        entity.setExpiresAt(pastTime.plusHours(24));

        assertThat(entity.getExpiresAt()).isBefore(LocalDateTime.now());
    }

    @Test
    @DisplayName("Should support different payment order identifiers")
    void shouldSupportDifferentPaymentOrderIdentifiers() {
        IdempotencyRecordEntity entity = new IdempotencyRecordEntity();

        entity.setPaymentOrderId("PO-2024-001");
        assertThat(entity.getPaymentOrderId()).isEqualTo("PO-2024-001");

        entity.setPaymentOrderId("UUID-87654321-4321-8765-4321-876543218765");
        assertThat(entity.getPaymentOrderId()).isEqualTo("UUID-87654321-4321-8765-4321-876543218765");
    }

    @Test
    @DisplayName("Should maintain entity state through multiple operations")
    void shouldMaintainEntityStateThroughMultipleOperations() {
        IdempotencyRecordEntity entity = new IdempotencyRecordEntity();

        entity.setIdempotencyKey(IDEMPOTENCY_KEY);
        entity.setPaymentOrderId(PAYMENT_ORDER_ID);
        entity.setRequestHash(REQUEST_HASH);
        entity.setCreatedAt(CREATED_AT);
        entity.setExpiresAt(EXPIRES_AT);

        assertThat(entity.getIdempotencyKey()).isEqualTo(IDEMPOTENCY_KEY);
        assertThat(entity.getPaymentOrderId()).isEqualTo(PAYMENT_ORDER_ID);
        assertThat(entity.getRequestHash()).isEqualTo(REQUEST_HASH);

        // Update one field
        LocalDateTime newExpiry = EXPIRES_AT.plusHours(1);
        entity.setExpiresAt(newExpiry);

        // Verify all fields still maintain state
        assertThat(entity.getIdempotencyKey()).isEqualTo(IDEMPOTENCY_KEY);
        assertThat(entity.getPaymentOrderId()).isEqualTo(PAYMENT_ORDER_ID);
        assertThat(entity.getRequestHash()).isEqualTo(REQUEST_HASH);
        assertThat(entity.getExpiresAt()).isEqualTo(newExpiry);
    }
}
