package com.bank.payment.domain.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class DuplicatePaymentOrderExceptionTest {

    @Test
    void testDuplicatePaymentOrderException_WithExternalId() {
        // Arrange
        String externalId = "EXT-001";

        // Act & Assert
        assertThatThrownBy(() -> {
            throw new DuplicatePaymentOrderException(externalId);
        })
        .isInstanceOf(DuplicatePaymentOrderException.class);
    }

    @Test
    void testDuplicatePaymentOrderException_GetExternalId() {
        // Arrange
        String externalId = "EXT-002";
        DuplicatePaymentOrderException exception = new DuplicatePaymentOrderException(externalId);

        // Act & Assert
        assertThat(exception.getExternalId()).isEqualTo(externalId);
    }
}

class PaymentOrderNotFoundExceptionTest {

    @Test
    void testPaymentOrderNotFoundException_WithPaymentOrderId() {
        // Arrange
        String paymentOrderId = "PO-001";

        // Act & Assert
        assertThatThrownBy(() -> {
            throw new PaymentOrderNotFoundException(paymentOrderId);
        })
        .isInstanceOf(PaymentOrderNotFoundException.class);
    }

    @Test
    void testPaymentOrderNotFoundException_GetPaymentOrderId() {
        // Arrange
        String paymentOrderId = "PO-002";
        PaymentOrderNotFoundException exception = new PaymentOrderNotFoundException(paymentOrderId);

        // Act & Assert
        assertThat(exception.getPaymentOrderId()).isEqualTo(paymentOrderId);
    }
}

class IdempotencyConflictExceptionTest {

    @Test
    void testIdempotencyConflictException_WithIdempotencyKey() {
        // Arrange
        String idempotencyKey = "key-001";

        // Act & Assert
        assertThatThrownBy(() -> {
            throw new IdempotencyConflictException(idempotencyKey);
        })
        .isInstanceOf(IdempotencyConflictException.class);
    }

    @Test
    void testIdempotencyConflictException_GetIdempotencyKey() {
        // Arrange
        String idempotencyKey = "key-002";
        IdempotencyConflictException exception = new IdempotencyConflictException(idempotencyKey);

        // Act & Assert
        assertThat(exception.getIdempotencyKey()).isEqualTo(idempotencyKey);
    }
}

class InvalidIdempotencyKeyExceptionTest {

    @Test
    void testInvalidIdempotencyKeyException_WithMessage() {
        // Arrange
        String message = "Invalid key format";

        // Act & Assert
        assertThatThrownBy(() -> {
            throw new InvalidIdempotencyKeyException(message);
        })
        .isInstanceOf(InvalidIdempotencyKeyException.class)
        .hasMessageContaining(message);
    }
}
