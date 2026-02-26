package com.bank.payment.adapter.out.persistence.mapper;

import com.bank.payment.adapter.out.persistence.entity.IdempotencyRecordEntity;
import com.bank.payment.domain.model.IdempotencyRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

/**
 * Unit tests for IdempotencyRecordEntityMapper.
 * Tests bidirectional conversion between domain model and persistence entity.
 */
@DisplayName("IdempotencyRecordEntityMapper Tests")
class IdempotencyRecordEntityMapperTest {

    private IdempotencyRecordEntityMapper mapper;

    private static final String IDEMPOTENCY_KEY = "IDEM123456789";
    private static final String PAYMENT_ORDER_ID = "PO123456789";
    private static final String REQUEST_HASH = "4d967a2a6991c6e7b5e8d9c6b1a2f3e4d5c6b7a8";
    private static final LocalDateTime CREATED_AT = LocalDateTime.now();
    private static final LocalDateTime EXPIRES_AT = LocalDateTime.now().plusHours(24);

    @BeforeEach
    void setUp() {
        mapper = new IdempotencyRecordEntityMapper();
    }

    @Test
    @DisplayName("Should convert IdempotencyRecord domain model to IdempotencyRecordEntity")
    void shouldConvertDomainToEntity() {
        IdempotencyRecord domain = IdempotencyRecord.builder()
                .idempotencyKey(IDEMPOTENCY_KEY)
                .paymentOrderId(PAYMENT_ORDER_ID)
                .requestHash(REQUEST_HASH)
                .createdAt(CREATED_AT)
                .expiresAt(EXPIRES_AT)
                .build();

        IdempotencyRecordEntity entity = mapper.toEntity(domain);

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
    @DisplayName("Should convert IdempotencyRecordEntity to IdempotencyRecord domain model")
    void shouldConvertEntityToDomain() {
        IdempotencyRecordEntity entity = IdempotencyRecordEntity.builder()
                .idempotencyKey(IDEMPOTENCY_KEY)
                .paymentOrderId(PAYMENT_ORDER_ID)
                .requestHash(REQUEST_HASH)
                .createdAt(CREATED_AT)
                .expiresAt(EXPIRES_AT)
                .build();

        IdempotencyRecord domain = mapper.toDomain(entity);

        assertThat(domain)
                .isNotNull()
                .extracting(
                        IdempotencyRecord::getIdempotencyKey,
                        IdempotencyRecord::getPaymentOrderId,
                        IdempotencyRecord::getRequestHash,
                        IdempotencyRecord::getCreatedAt,
                        IdempotencyRecord::getExpiresAt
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
    @DisplayName("Should handle null IdempotencyRecord in toEntity")
    void shouldHandleNullIdempotencyRecordInToEntity() {
        IdempotencyRecordEntity entity = mapper.toEntity(null);

        assertThat(entity).isNull();
    }

    @Test
    @DisplayName("Should handle null IdempotencyRecordEntity in toDomain")
    void shouldHandleNullIdempotencyRecordEntityInToDomain() {
        IdempotencyRecord domain = mapper.toDomain(null);

        assertThat(domain).isNull();
    }

    @Test
    @DisplayName("Should preserve all fields in round-trip conversion domain->entity->domain")
    void shouldPreserveAllFieldsInRoundTripDomainToEntity() {
        IdempotencyRecord originalDomain = IdempotencyRecord.builder()
                .idempotencyKey(IDEMPOTENCY_KEY)
                .paymentOrderId(PAYMENT_ORDER_ID)
                .requestHash(REQUEST_HASH)
                .createdAt(CREATED_AT)
                .expiresAt(EXPIRES_AT)
                .build();

        IdempotencyRecordEntity entity = mapper.toEntity(originalDomain);
        IdempotencyRecord convertedBack = mapper.toDomain(entity);

        assertThat(convertedBack)
                .usingRecursiveComparison()
                .isEqualTo(originalDomain);
    }

    @Test
    @DisplayName("Should preserve all fields in round-trip conversion entity->domain->entity")
    void shouldPreserveAllFieldsInRoundTripEntityToDomain() {
        IdempotencyRecordEntity originalEntity = IdempotencyRecordEntity.builder()
                .idempotencyKey(IDEMPOTENCY_KEY)
                .paymentOrderId(PAYMENT_ORDER_ID)
                .requestHash(REQUEST_HASH)
                .createdAt(CREATED_AT)
                .expiresAt(EXPIRES_AT)
                .build();

        IdempotencyRecord domain = mapper.toDomain(originalEntity);
        IdempotencyRecordEntity convertedBack = mapper.toEntity(domain);

        assertThat(convertedBack)
                .usingRecursiveComparison()
                .isEqualTo(originalEntity);
    }

    @Test
    @DisplayName("Should handle idempotency records with minimal fields")
    void shouldHandleIdempotencyRecordsWithMinimalFields() {
        IdempotencyRecord minimalDomain = IdempotencyRecord.builder()
                .idempotencyKey(IDEMPOTENCY_KEY)
                .build();

        IdempotencyRecordEntity entity = mapper.toEntity(minimalDomain);

        assertThat(entity.getIdempotencyKey()).isEqualTo(IDEMPOTENCY_KEY);
        assertThat(entity.getPaymentOrderId()).isNull();
        assertThat(entity.getRequestHash()).isNull();
        assertThat(entity.getCreatedAt()).isNull();
        assertThat(entity.getExpiresAt()).isNull();
    }

    @Test
    @DisplayName("Should handle idempotency records with optional fields as null")
    void shouldHandleIdempotencyRecordsWithOptionalFieldsAsNull() {
        IdempotencyRecord domainWithNulls = IdempotencyRecord.builder()
                .idempotencyKey(IDEMPOTENCY_KEY)
                .paymentOrderId(PAYMENT_ORDER_ID)
                .createdAt(null)
                .expiresAt(null)
                .build();

        IdempotencyRecordEntity entity = mapper.toEntity(domainWithNulls);

        assertThat(entity.getIdempotencyKey()).isEqualTo(IDEMPOTENCY_KEY);
        assertThat(entity.getPaymentOrderId()).isEqualTo(PAYMENT_ORDER_ID);
        assertThat(entity.getCreatedAt()).isNull();
        assertThat(entity.getExpiresAt()).isNull();
    }

    @Test
    @DisplayName("Should handle various idempotency key formats")
    void shouldHandleVariousIdempotencyKeyFormats() {
        String[] keys = {
                "UUID-12345678-1234-5678-1234-567812345678",
                "IDEM_LONG_KEY_FORMAT",
                "simple-key",
                "KEY_WITH_NUMBERS_123_456"
        };

        for (String key : keys) {
            IdempotencyRecord domain = IdempotencyRecord.builder()
                    .idempotencyKey(key)
                    .build();

            IdempotencyRecordEntity entity = mapper.toEntity(domain);
            IdempotencyRecord convertedBack = mapper.toDomain(entity);

            assertThat(convertedBack.getIdempotencyKey()).isEqualTo(key);
        }
    }

    @Test
    @DisplayName("Should handle various hash formats")
    void shouldHandleVariousHashFormats() {
        String[] hashes = {
                "sha256:abcdef1234567890",
                "4d967a2a6991c6e7b5e8d9c6b1a2f3e4d5c6b7a8",
                "ANOTHERHASHFORMAT1234567890",
                "hash_with_underscores_123"
        };

        for (String hash : hashes) {
            IdempotencyRecord domain = IdempotencyRecord.builder()
                    .idempotencyKey(IDEMPOTENCY_KEY)
                    .requestHash(hash)
                    .build();

            IdempotencyRecordEntity entity = mapper.toEntity(domain);
            IdempotencyRecord convertedBack = mapper.toDomain(entity);

            assertThat(convertedBack.getRequestHash()).isEqualTo(hash);
        }
    }

    @Test
    @DisplayName("Should correctly map expiration timestamps")
    void shouldCorrectlyMapExpirationTimestamps() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresIn24Hours = now.plusHours(24);

        IdempotencyRecord domain = IdempotencyRecord.builder()
                .idempotencyKey(IDEMPOTENCY_KEY)
                .createdAt(now)
                .expiresAt(expiresIn24Hours)
                .build();

        IdempotencyRecordEntity entity = mapper.toEntity(domain);
        IdempotencyRecord convertedBack = mapper.toDomain(entity);

        assertThat(convertedBack.getCreatedAt()).isEqualTo(now);
        assertThat(convertedBack.getExpiresAt()).isEqualTo(expiresIn24Hours);
    }

    @Test
    @DisplayName("Should handle expired records")
    void shouldHandleExpiredRecords() {
        LocalDateTime pastTime = LocalDateTime.now().minusHours(25);
        LocalDateTime expiredTime = pastTime.plusHours(24);

        IdempotencyRecord domain = IdempotencyRecord.builder()
                .idempotencyKey(IDEMPOTENCY_KEY)
                .createdAt(pastTime)
                .expiresAt(expiredTime)
                .build();

        IdempotencyRecordEntity entity = mapper.toEntity(domain);
        IdempotencyRecord convertedBack = mapper.toDomain(entity);

        assertThat(convertedBack.getExpiresAt()).isBefore(LocalDateTime.now());
    }

    @Test
    @DisplayName("Should handle future expiration records")
    void shouldHandleFutureExpirationRecords() {
        LocalDateTime futureTime = LocalDateTime.now().plusHours(24);
        LocalDateTime futureExpiry = futureTime.plusHours(24);

        IdempotencyRecord domain = IdempotencyRecord.builder()
                .idempotencyKey(IDEMPOTENCY_KEY)
                .createdAt(futureTime)
                .expiresAt(futureExpiry)
                .build();

        IdempotencyRecordEntity entity = mapper.toEntity(domain);
        IdempotencyRecord convertedBack = mapper.toDomain(entity);

        assertThat(convertedBack.getCreatedAt()).isAfter(LocalDateTime.now());
        assertThat(convertedBack.getExpiresAt()).isAfter(convertedBack.getCreatedAt());
    }

    @Test
    @DisplayName("Should support different payment order identifier formats")
    void shouldSupportDifferentPaymentOrderIdentifierFormats() {
        String[] paymentOrderIds = {
                "PO-2024-001",
                "UUID-87654321-4321-8765-4321-876543218765",
                "SIMPLE_ID",
                "id_with_123_numbers"
        };

        for (String paymentOrderId : paymentOrderIds) {
            IdempotencyRecord domain = IdempotencyRecord.builder()
                    .idempotencyKey(IDEMPOTENCY_KEY)
                    .paymentOrderId(paymentOrderId)
                    .build();

            IdempotencyRecordEntity entity = mapper.toEntity(domain);
            IdempotencyRecord convertedBack = mapper.toDomain(entity);

            assertThat(convertedBack.getPaymentOrderId()).isEqualTo(paymentOrderId);
        }
    }

    @Test
    @DisplayName("Should be idempotent for multiple conversions")
    void shouldBeIdempotentForMultipleConversions() {
        IdempotencyRecord original = IdempotencyRecord.builder()
                .idempotencyKey(IDEMPOTENCY_KEY)
                .paymentOrderId(PAYMENT_ORDER_ID)
                .requestHash(REQUEST_HASH)
                .createdAt(CREATED_AT)
                .expiresAt(EXPIRES_AT)
                .build();

        IdempotencyRecordEntity entity1 = mapper.toEntity(original);
        IdempotencyRecordEntity entity2 = mapper.toEntity(mapper.toDomain(entity1));
        IdempotencyRecordEntity entity3 = mapper.toEntity(mapper.toDomain(entity2));

        assertThat(entity1).isEqualTo(entity2);
        assertThat(entity2).isEqualTo(entity3);
    }

    @Test
    @DisplayName("Should handle timestamps with nanosecond precision")
    void shouldHandleTimestampsWithNanosecondPrecision() {
        LocalDateTime preciseTime = LocalDateTime.now();
        IdempotencyRecord domain = IdempotencyRecord.builder()
                .idempotencyKey(IDEMPOTENCY_KEY)
                .createdAt(preciseTime)
                .expiresAt(preciseTime.plusHours(24))
                .build();

        IdempotencyRecordEntity entity = mapper.toEntity(domain);
        IdempotencyRecord convertedBack = mapper.toDomain(entity);

        assertThat(convertedBack.getCreatedAt()).isEqualTo(preciseTime);
        assertThat(convertedBack.getExpiresAt()).isEqualTo(preciseTime.plusHours(24));
    }

    @Test
    @DisplayName("Should validate expiration duration")
    void shouldValidateExpirationDuration() {
        IdempotencyRecord domain = IdempotencyRecord.builder()
                .idempotencyKey(IDEMPOTENCY_KEY)
                .createdAt(CREATED_AT)
                .expiresAt(CREATED_AT.plusHours(24))
                .build();

        IdempotencyRecordEntity entity = mapper.toEntity(domain);
        IdempotencyRecord convertedBack = mapper.toDomain(entity);

        assertThat(convertedBack.getExpiresAt()).isAfter(convertedBack.getCreatedAt());
    }
}
