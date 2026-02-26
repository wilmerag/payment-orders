package com.bank.payment.adapter.out.persistence;

import com.bank.payment.adapter.out.persistence.entity.IdempotencyRecordEntity;
import com.bank.payment.adapter.out.persistence.mapper.IdempotencyRecordEntityMapper;
import com.bank.payment.domain.model.IdempotencyRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for IdempotencyPersistenceAdapter.
 */
@ExtendWith(MockitoExtension.class)
class IdempotencyPersistenceAdapterTest {

    @Mock
    private IdempotencyRecordRepository repository;

    @Mock
    private IdempotencyRecordEntityMapper mapper;

    @InjectMocks
    private IdempotencyPersistenceAdapter adapter;

    private IdempotencyRecord domainRecord;
    private IdempotencyRecordEntity entity;

    @BeforeEach
    void setUp() {
        LocalDateTime now = LocalDateTime.now();
        
        domainRecord = IdempotencyRecord.builder()
                .idempotencyKey("test-key")
                .paymentOrderId("PO-123")
                .requestHash("hash123")
                .createdAt(now)
                .expiresAt(now.plusHours(24))
                .build();

        entity = IdempotencyRecordEntity.builder()
                .idempotencyKey("test-key")
                .paymentOrderId("PO-123")
                .requestHash("hash123")
                .createdAt(now)
                .expiresAt(now.plusHours(24))
                .build();
    }

    @Test
    void testSave_WithValidRecord_ReturnsSavedRecord() {
        // Arrange
        when(mapper.toEntity(domainRecord)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDomain(entity)).thenReturn(domainRecord);

        // Act
        IdempotencyRecord result = adapter.save(domainRecord);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getIdempotencyKey()).isEqualTo("test-key");
        assertThat(result.getPaymentOrderId()).isEqualTo("PO-123");
        
        verify(mapper).toEntity(domainRecord);
        verify(repository).save(entity);
        verify(mapper).toDomain(entity);
    }

    @Test
    void testSave_CallsRepositorySave() {
        // Arrange
        when(mapper.toEntity(any())).thenReturn(entity);
        when(repository.save(any())).thenReturn(entity);
        when(mapper.toDomain(any())).thenReturn(domainRecord);

        // Act
        adapter.save(domainRecord);

        // Assert
        verify(repository, times(1)).save(entity);
    }

    @Test
    void testFindByKey_WhenRecordExists_ReturnsRecord() {
        // Arrange
        String key = "test-key";
        when(repository.findById(key)).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domainRecord);

        // Act
        IdempotencyRecord result = adapter.findByKey(key);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getIdempotencyKey()).isEqualTo(key);
        
        verify(repository).findById(key);
        verify(mapper).toDomain(entity);
    }

    @Test
    void testFindByKey_WhenRecordDoesNotExist_ReturnsNull() {
        // Arrange
        String key = "non-existent-key";
        when(repository.findById(key)).thenReturn(Optional.empty());

        // Act
        IdempotencyRecord result = adapter.findByKey(key);

        // Assert
        assertThat(result).isNull();
        
        verify(repository).findById(key);
        verify(mapper, never()).toDomain(any());
    }

    @Test
    void testDeleteByKey_CallsRepositoryDelete() {
        // Arrange
        String key = "test-key";
        doNothing().when(repository).deleteById(key);

        // Act
        adapter.deleteByKey(key);

        // Assert
        verify(repository, times(1)).deleteById(key);
    }

    @Test
    void testDeleteByKey_WithDifferentKeys() {
        // Arrange
        String key1 = "key-1";
        String key2 = "key-2";

        // Act
        adapter.deleteByKey(key1);
        adapter.deleteByKey(key2);

        // Assert
        verify(repository).deleteById(key1);
        verify(repository).deleteById(key2);
    }

    @Test
    void testDeleteExpired_CallsRepositoryDeleteByExpiresAtBefore() {
        // Arrange
        doNothing().when(repository).deleteByExpiresAtBefore(any(LocalDateTime.class));

        // Act
        adapter.deleteExpired();

        // Assert
        verify(repository, times(1)).deleteByExpiresAtBefore(any(LocalDateTime.class));
    }

    @Test
    void testDeleteExpired_PassesCurrentTime() {
        // Arrange
        LocalDateTime before = LocalDateTime.now();
        
        doNothing().when(repository).deleteByExpiresAtBefore(any(LocalDateTime.class));

        // Act
        adapter.deleteExpired();

        LocalDateTime after = LocalDateTime.now();

        // Assert
        verify(repository).deleteByExpiresAtBefore(argThat(time -> 
            !time.isBefore(before) && !time.isAfter(after.plusSeconds(1))
        ));
    }

    @Test
    void testSave_WithDifferentRecords() {
        // Arrange
        IdempotencyRecord record1 = IdempotencyRecord.builder()
                .idempotencyKey("key1")
                .paymentOrderId("PO-1")
                .requestHash("hash1")
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusHours(24))
                .build();

        IdempotencyRecord record2 = IdempotencyRecord.builder()
                .idempotencyKey("key2")
                .paymentOrderId("PO-2")
                .requestHash("hash2")
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusHours(24))
                .build();

        IdempotencyRecordEntity entity1 = IdempotencyRecordEntity.builder()
                .idempotencyKey("key1")
                .paymentOrderId("PO-1")
                .requestHash("hash1")
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusHours(24))
                .build();

        IdempotencyRecordEntity entity2 = IdempotencyRecordEntity.builder()
                .idempotencyKey("key2")
                .paymentOrderId("PO-2")
                .requestHash("hash2")
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusHours(24))
                .build();

        when(mapper.toEntity(record1)).thenReturn(entity1);
        when(repository.save(entity1)).thenReturn(entity1);
        when(mapper.toDomain(entity1)).thenReturn(record1);

        when(mapper.toEntity(record2)).thenReturn(entity2);
        when(repository.save(entity2)).thenReturn(entity2);
        when(mapper.toDomain(entity2)).thenReturn(record2);

        // Act
        IdempotencyRecord result1 = adapter.save(record1);
        IdempotencyRecord result2 = adapter.save(record2);

        // Assert
        assertThat(result1.getIdempotencyKey()).isEqualTo("key1");
        assertThat(result2.getIdempotencyKey()).isEqualTo("key2");
        
        verify(repository, times(2)).save(any());
    }

    @Test
    void testFindByKey_MultipleCalls() {
        // Arrange
        when(repository.findById("key1")).thenReturn(Optional.of(entity));
        when(repository.findById("key2")).thenReturn(Optional.empty());
        when(mapper.toDomain(entity)).thenReturn(domainRecord);

        // Act
        IdempotencyRecord result1 = adapter.findByKey("key1");
        IdempotencyRecord result2 = adapter.findByKey("key2");

        // Assert
        assertThat(result1).isNotNull();
        assertThat(result2).isNull();
        
        verify(repository).findById("key1");
        verify(repository).findById("key2");
    }
}
