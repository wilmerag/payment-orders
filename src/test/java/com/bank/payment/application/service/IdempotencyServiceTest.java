package com.bank.payment.application.service;

import com.bank.payment.domain.exception.IdempotencyConflictException;
import com.bank.payment.domain.exception.InvalidIdempotencyKeyException;
import com.bank.payment.domain.model.IdempotencyRecord;
import com.bank.payment.domain.port.out.IdempotencyPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IdempotencyServiceTest {

    @Mock
    private IdempotencyPersistencePort persistencePort;

    private IdempotencyService idempotencyService;

    @BeforeEach
    void setUp() {
        idempotencyService = new IdempotencyService(persistencePort);
    }

    @Test
    void testValidateIdempotencyKey_WithValidKey_Success() {
        // Act & Assert - No exception should be thrown
        assertThatNoException().isThrownBy(() -> 
            idempotencyService.validateIdempotencyKey("valid-key-12345")
        );
    }

    @Test
    void testValidateIdempotencyKey_WithNullKey_ThrowsException() {
        // Act & Assert
        assertThatThrownBy(() -> idempotencyService.validateIdempotencyKey(null))
                .isInstanceOf(InvalidIdempotencyKeyException.class)
                .hasMessageContaining("required");
    }

    @Test
    void testValidateIdempotencyKey_WithEmptyKey_ThrowsException() {
        // Act & Assert
        assertThatThrownBy(() -> idempotencyService.validateIdempotencyKey(""))
                .isInstanceOf(InvalidIdempotencyKeyException.class)
                .hasMessageContaining("required");
    }

    @Test
    void testValidateIdempotencyKey_WithWhitespaceKey_ThrowsException() {
        // Act & Assert
        assertThatThrownBy(() -> idempotencyService.validateIdempotencyKey("   "))
                .isInstanceOf(InvalidIdempotencyKeyException.class)
                .hasMessageContaining("required");
    }

    @Test
    void testValidateIdempotencyKey_ExceedsMaxLength_ThrowsException() {
        // Arrange
        String longKey = "a".repeat(256);

        // Act & Assert
        assertThatThrownBy(() -> idempotencyService.validateIdempotencyKey(longKey))
                .isInstanceOf(InvalidIdempotencyKeyException.class)
                .hasMessageContaining("must not exceed 255 characters");
    }

    @Test
    void testValidateIdempotencyKey_WithInvalidCharacters_ThrowsException() {
        // Act & Assert
        assertThatThrownBy(() -> idempotencyService.validateIdempotencyKey("invalid@key!"))
                .isInstanceOf(InvalidIdempotencyKeyException.class)
                .hasMessageContaining("alphanumeric");
    }

    @Test
    void testCheckIdempotency_WithNoExistingRecord_ReturnsNull() {
        // Arrange
        String idempotencyKey = "test-key-001";
        String requestData = "test data";
        when(persistencePort.findByKey(idempotencyKey)).thenReturn(null);

        // Act
        String result = idempotencyService.checkIdempotency(idempotencyKey, requestData);

        // Assert
        assertThat(result).isNull();
        verify(persistencePort).findByKey(idempotencyKey);
    }

    @Test
    void testCheckIdempotency_WithExpiredRecord_DeletesAndReturnsNull() {
        // Arrange
        String idempotencyKey = "test-key-001";
        String requestData = "test data";
        IdempotencyRecord expiredRecord = mock(IdempotencyRecord.class);
        when(expiredRecord.isExpired()).thenReturn(true);
        when(persistencePort.findByKey(idempotencyKey)).thenReturn(expiredRecord);

        // Act
        String result = idempotencyService.checkIdempotency(idempotencyKey, requestData);

        // Assert
        assertThat(result).isNull();
        verify(persistencePort).deleteByKey(idempotencyKey);
    }

    @Test
    void testCheckIdempotency_WithMatchingHash_ReturnsPaymentOrderId() {
        // Arrange
        String idempotencyKey = "test-key-001";
        String requestData = "test data";
        String expectedPaymentOrderId = "PO-001";
        
        IdempotencyRecord existingRecord = mock(IdempotencyRecord.class);
        when(existingRecord.isExpired()).thenReturn(false);
        when(existingRecord.matchesRequestHash(anyString())).thenReturn(true);
        when(existingRecord.getPaymentOrderId()).thenReturn(expectedPaymentOrderId);
        
        when(persistencePort.findByKey(idempotencyKey)).thenReturn(existingRecord);

        // Act
        String result = idempotencyService.checkIdempotency(idempotencyKey, requestData);

        // Assert
        assertThat(result).isEqualTo(expectedPaymentOrderId);
    }

    @Test
    void testCheckIdempotency_WithDifferentHash_ThrowsConflict() {
        // Arrange
        String idempotencyKey = "test-key-001";
        String requestData = "test data";
        
        IdempotencyRecord existingRecord = mock(IdempotencyRecord.class);
        when(existingRecord.isExpired()).thenReturn(false);
        when(existingRecord.matchesRequestHash(anyString())).thenReturn(false);
        
        when(persistencePort.findByKey(idempotencyKey)).thenReturn(existingRecord);

        // Act & Assert
        assertThatThrownBy(() -> idempotencyService.checkIdempotency(idempotencyKey, requestData))
                .isInstanceOf(IdempotencyConflictException.class);
    }

    @Test
    void testSaveIdempotencyRecord_WithValidData_SavesRecord() {
        // Arrange
        String idempotencyKey = "test-key-001";
        String paymentOrderId = "PO-001";
        String requestData = "test data";

        // Act
        idempotencyService.saveIdempotencyRecord(idempotencyKey, paymentOrderId, requestData);

        // Assert
        verify(persistencePort).save(any(IdempotencyRecord.class));
    }

    @Test
    void testValidateIdempotencyKey_WithUnderscoreAndHyphen_Success() {
        // Act & Assert - Should not throw
        assertThatNoException().isThrownBy(() ->
            idempotencyService.validateIdempotencyKey("valid_key-123")
        );
    }

    @Test
    void testValidateIdempotencyKey_MaxLengthAllowed_Success() {
        // Arrange
        String maxKey = "a".repeat(255);

        // Act & Assert - Should not throw
        assertThatNoException().isThrownBy(() ->
            idempotencyService.validateIdempotencyKey(maxKey)
        );
    }
}
