package com.bank.payment.domain.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for IdempotencyRecord domain model.
 */
class IdempotencyRecordTest {

    @Test
    void testCreate_WithValidParameters_ReturnsIdempotencyRecord() {
        // Arrange
        String idempotencyKey = "test-key-123";
        String paymentOrderId = "PO-123";
        String requestHash = "hash123";
        int expirationHours = 24;

        // Act
        IdempotencyRecord result = IdempotencyRecord.create(
                idempotencyKey,
                paymentOrderId,
                requestHash,
                expirationHours
        );

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getIdempotencyKey()).isEqualTo(idempotencyKey);
        assertThat(result.getPaymentOrderId()).isEqualTo(paymentOrderId);
        assertThat(result.getRequestHash()).isEqualTo(requestHash);
        assertThat(result.getCreatedAt()).isNotNull();
        assertThat(result.getExpiresAt()).isNotNull();
        assertThat(result.getExpiresAt()).isAfter(result.getCreatedAt());
    }

    @Test
    void testCreate_ExpiresAtIsCalculatedCorrectly() {
        // Arrange
        int expirationHours = 48;
        LocalDateTime before = LocalDateTime.now().plusHours(expirationHours);

        // Act
        IdempotencyRecord result = IdempotencyRecord.create(
                "key", "po-id", "hash", expirationHours
        );

        LocalDateTime after = LocalDateTime.now().plusHours(expirationHours);

        // Assert
        assertThat(result.getExpiresAt()).isAfterOrEqualTo(before.minusSeconds(1));
        assertThat(result.getExpiresAt()).isBeforeOrEqualTo(after.plusSeconds(1));
    }

    @Test
    void testIsExpired_WhenNotExpired_ReturnsFalse() {
        // Arrange
        IdempotencyRecord record = IdempotencyRecord.builder()
                .idempotencyKey("key")
                .paymentOrderId("po-id")
                .requestHash("hash")
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusHours(1))
                .build();

        // Act
        boolean result = record.isExpired();

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    void testIsExpired_WhenExpired_ReturnsTrue() {
        // Arrange
        IdempotencyRecord record = IdempotencyRecord.builder()
                .idempotencyKey("key")
                .paymentOrderId("po-id")
                .requestHash("hash")
                .createdAt(LocalDateTime.now().minusHours(25))
                .expiresAt(LocalDateTime.now().minusHours(1))
                .build();

        // Act
        boolean result = record.isExpired();

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    void testIsExpired_WhenExactlyAtExpiration_ReturnsTrue() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        IdempotencyRecord record = IdempotencyRecord.builder()
                .idempotencyKey("key")
                .paymentOrderId("po-id")
                .requestHash("hash")
                .createdAt(now.minusHours(24))
                .expiresAt(now.minusSeconds(1))
                .build();

        // Act
        boolean result = record.isExpired();

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    void testMatchesRequestHash_WhenMatches_ReturnsTrue() {
        // Arrange
        String hash = "abc123def456";
        IdempotencyRecord record = IdempotencyRecord.builder()
                .idempotencyKey("key")
                .paymentOrderId("po-id")
                .requestHash(hash)
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusHours(24))
                .build();

        // Act
        boolean result = record.matchesRequestHash(hash);

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    void testMatchesRequestHash_WhenDoesNotMatch_ReturnsFalse() {
        // Arrange
        IdempotencyRecord record = IdempotencyRecord.builder()
                .idempotencyKey("key")
                .paymentOrderId("po-id")
                .requestHash("hash1")
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusHours(24))
                .build();

        // Act
        boolean result = record.matchesRequestHash("hash2");

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    void testBuilder_WithAllFields_CreatesCompleteRecord() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = now.plusHours(24);

        // Act
        IdempotencyRecord result = IdempotencyRecord.builder()
                .idempotencyKey("key-789")
                .paymentOrderId("PO-789")
                .requestHash("hash789")
                .createdAt(now)
                .expiresAt(expiresAt)
                .build();

        // Assert
        assertThat(result.getIdempotencyKey()).isEqualTo("key-789");
        assertThat(result.getPaymentOrderId()).isEqualTo("PO-789");
        assertThat(result.getRequestHash()).isEqualTo("hash789");
        assertThat(result.getCreatedAt()).isEqualTo(now);
        assertThat(result.getExpiresAt()).isEqualTo(expiresAt);
    }

    @Test
    void testNoArgsConstructor_CreatesEmptyRecord() {
        // Act
        IdempotencyRecord result = new IdempotencyRecord();

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getIdempotencyKey()).isNull();
        assertThat(result.getPaymentOrderId()).isNull();
        assertThat(result.getRequestHash()).isNull();
    }

    @Test
    void testAllArgsConstructor_CreatesRecordWithAllFields() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = now.plusHours(24);

        // Act
        IdempotencyRecord result = new IdempotencyRecord(
                "key-999",
                "PO-999",
                "hash999",
                now,
                expiresAt
        );

        // Assert
        assertThat(result.getIdempotencyKey()).isEqualTo("key-999");
        assertThat(result.getPaymentOrderId()).isEqualTo("PO-999");
        assertThat(result.getRequestHash()).isEqualTo("hash999");
        assertThat(result.getCreatedAt()).isEqualTo(now);
        assertThat(result.getExpiresAt()).isEqualTo(expiresAt);
    }

    @Test
    void testGettersAndSetters() {
        // Arrange
        IdempotencyRecord record = new IdempotencyRecord();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = now.plusHours(12);

        // Act
        record.setIdempotencyKey("new-key");
        record.setPaymentOrderId("new-po-id");
        record.setRequestHash("new-hash");
        record.setCreatedAt(now);
        record.setExpiresAt(expiresAt);

        // Assert
        assertThat(record.getIdempotencyKey()).isEqualTo("new-key");
        assertThat(record.getPaymentOrderId()).isEqualTo("new-po-id");
        assertThat(record.getRequestHash()).isEqualTo("new-hash");
        assertThat(record.getCreatedAt()).isEqualTo(now);
        assertThat(record.getExpiresAt()).isEqualTo(expiresAt);
    }

    @Test
    void testEquals_WithSameValues_ReturnsTrue() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        IdempotencyRecord record1 = IdempotencyRecord.builder()
                .idempotencyKey("key")
                .paymentOrderId("po-id")
                .requestHash("hash")
                .createdAt(now)
                .expiresAt(now.plusHours(24))
                .build();

        IdempotencyRecord record2 = IdempotencyRecord.builder()
                .idempotencyKey("key")
                .paymentOrderId("po-id")
                .requestHash("hash")
                .createdAt(now)
                .expiresAt(now.plusHours(24))
                .build();

        // Act & Assert
        assertThat(record1).isEqualTo(record2);
        assertThat(record1.hashCode()).isEqualTo(record2.hashCode());
    }

    @Test
    void testEquals_WithDifferentValues_ReturnsFalse() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        IdempotencyRecord record1 = IdempotencyRecord.builder()
                .idempotencyKey("key1")
                .paymentOrderId("po-id")
                .requestHash("hash")
                .createdAt(now)
                .expiresAt(now.plusHours(24))
                .build();

        IdempotencyRecord record2 = IdempotencyRecord.builder()
                .idempotencyKey("key2")
                .paymentOrderId("po-id")
                .requestHash("hash")
                .createdAt(now)
                .expiresAt(now.plusHours(24))
                .build();

        // Act & Assert
        assertThat(record1).isNotEqualTo(record2);
    }

        @Test
        void testEquals_WithDifferentPaymentOrderId_ReturnsFalse() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        IdempotencyRecord record1 = IdempotencyRecord.builder()
            .idempotencyKey("key")
            .paymentOrderId("po-1")
            .requestHash("hash")
            .createdAt(now)
            .expiresAt(now.plusHours(1))
            .build();

        IdempotencyRecord record2 = IdempotencyRecord.builder()
            .idempotencyKey("key")
            .paymentOrderId("po-2")
            .requestHash("hash")
            .createdAt(now)
            .expiresAt(now.plusHours(1))
            .build();

        // Act & Assert
        assertThat(record1).isNotEqualTo(record2);
        }

        @Test
        void testEquals_WithDifferentRequestHash_ReturnsFalse() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        IdempotencyRecord record1 = IdempotencyRecord.builder()
            .idempotencyKey("key")
            .paymentOrderId("po-id")
            .requestHash("hash1")
            .createdAt(now)
            .expiresAt(now.plusHours(1))
            .build();

        IdempotencyRecord record2 = IdempotencyRecord.builder()
            .idempotencyKey("key")
            .paymentOrderId("po-id")
            .requestHash("hash2")
            .createdAt(now)
            .expiresAt(now.plusHours(1))
            .build();

        // Act & Assert
        assertThat(record1).isNotEqualTo(record2);
        }

        @Test
        void testEquals_WithDifferentCreatedAt_ReturnsFalse() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        IdempotencyRecord record1 = IdempotencyRecord.builder()
            .idempotencyKey("key")
            .paymentOrderId("po-id")
            .requestHash("hash")
            .createdAt(now)
            .expiresAt(now.plusHours(1))
            .build();

        IdempotencyRecord record2 = IdempotencyRecord.builder()
            .idempotencyKey("key")
            .paymentOrderId("po-id")
            .requestHash("hash")
            .createdAt(now.plusMinutes(1))
            .expiresAt(now.plusHours(1))
            .build();

        // Act & Assert
        assertThat(record1).isNotEqualTo(record2);
        }

        @Test
        void testEquals_WithDifferentExpiresAt_ReturnsFalse() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        IdempotencyRecord record1 = IdempotencyRecord.builder()
            .idempotencyKey("key")
            .paymentOrderId("po-id")
            .requestHash("hash")
            .createdAt(now)
            .expiresAt(now.plusHours(1))
            .build();

        IdempotencyRecord record2 = IdempotencyRecord.builder()
            .idempotencyKey("key")
            .paymentOrderId("po-id")
            .requestHash("hash")
            .createdAt(now)
            .expiresAt(now.plusHours(2))
            .build();

        // Act & Assert
        assertThat(record1).isNotEqualTo(record2);
        }

        @Test
        void testEquals_WithNull_ReturnsFalse() {
        // Arrange
        IdempotencyRecord record = IdempotencyRecord.builder()
            .idempotencyKey("key")
            .build();

        // Act & Assert
        assertThat(record).isNotEqualTo(null);
        }

        @Test
        void testEquals_WithSameInstance_ReturnsTrue() {
        // Arrange
        IdempotencyRecord record = IdempotencyRecord.builder()
            .idempotencyKey("key")
            .build();

        // Act & Assert
        assertThat(record).isEqualTo(record);
        }

        @Test
        void testEquals_WithDifferentClass_ReturnsFalse() {
        // Arrange
        IdempotencyRecord record = IdempotencyRecord.builder()
            .idempotencyKey("key")
            .build();

        // Act & Assert
        assertThat(record).isNotEqualTo("not-a-record");
        }

        @Test
        void testEquals_WithNullFields_ReturnsTrue() {
        // Arrange
        IdempotencyRecord record1 = new IdempotencyRecord(null, null, null, null, null);
        IdempotencyRecord record2 = new IdempotencyRecord(null, null, null, null, null);

        // Act & Assert
        assertThat(record1).isEqualTo(record2);
        assertThat(record1.hashCode()).isEqualTo(record2.hashCode());
        }

        @Test
        void testEquals_WithMixedNullFields_ReturnsFalse() {
        // Arrange
        IdempotencyRecord record1 = new IdempotencyRecord("key", null, null, null, null);
        IdempotencyRecord record2 = new IdempotencyRecord(null, "po-id", null, null, null);

        // Act & Assert
        assertThat(record1).isNotEqualTo(record2);
        }

        @Test
        void testHashCode_DifferentForDifferentObjects() {
        // Arrange
        IdempotencyRecord record1 = IdempotencyRecord.builder()
            .idempotencyKey("key-1")
            .build();
        IdempotencyRecord record2 = IdempotencyRecord.builder()
            .idempotencyKey("key-2")
            .build();

        // Act & Assert
        assertThat(record1.hashCode()).isNotEqualTo(record2.hashCode());
        }

    @Test
    void testToString_ContainsAllFields() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        IdempotencyRecord record = IdempotencyRecord.builder()
                .idempotencyKey("test-key")
                .paymentOrderId("PO-123")
                .requestHash("hash123")
                .createdAt(now)
                .expiresAt(now.plusHours(24))
                .build();

        // Act
        String result = record.toString();

        // Assert
        assertThat(result).contains("test-key");
        assertThat(result).contains("PO-123");
        assertThat(result).contains("hash123");
    }
}
