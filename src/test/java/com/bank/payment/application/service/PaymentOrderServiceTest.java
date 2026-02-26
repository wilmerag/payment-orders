package com.bank.payment.application.service;

import com.bank.payment.domain.exception.DuplicatePaymentOrderException;
import com.bank.payment.domain.exception.IdempotencyConflictException;
import com.bank.payment.domain.exception.InvalidIdempotencyKeyException;
import com.bank.payment.domain.exception.PaymentOrderNotFoundException;
import com.bank.payment.domain.model.PaymentOrder;
import com.bank.payment.domain.model.PaymentOrderStatus;
import com.bank.payment.domain.port.out.PaymentOrderPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentOrderServiceTest {

    @Mock
    private PaymentOrderPersistencePort persistencePort;

    @Mock
    private IdempotencyService idempotencyService;

    private PaymentOrderService paymentOrderService;

    @BeforeEach
    void setUp() {
        paymentOrderService = new PaymentOrderService(persistencePort, idempotencyService);
    }

    @Test
    void testSubmitPaymentOrder_WithValidOrder_Success() {
        // Arrange
        PaymentOrder paymentOrder = createPaymentOrder();
        paymentOrder.setExternalId("EXT-001");
        
        when(persistencePort.existsByExternalId("EXT-001")).thenReturn(false);
        when(persistencePort.save(paymentOrder)).thenReturn(paymentOrder);

        // Act
        PaymentOrder result = paymentOrderService.submitPaymentOrder(paymentOrder);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getPaymentOrderId()).isEqualTo(paymentOrder.getPaymentOrderId());
        verify(persistencePort).existsByExternalId("EXT-001");
        verify(persistencePort).save(paymentOrder);
    }

    @Test
    void testSubmitPaymentOrder_WithDuplicateExternalId_ThrowsException() {
        // Arrange
        PaymentOrder paymentOrder = createPaymentOrder();
        paymentOrder.setExternalId("EXT-001");
        
        when(persistencePort.existsByExternalId("EXT-001")).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> paymentOrderService.submitPaymentOrder(paymentOrder))
                .isInstanceOf(DuplicatePaymentOrderException.class)
                .hasMessageContaining("EXT-001");
    }

    @Test
    void testSubmitPaymentOrderWithIdempotency_WithNewRequest_Success() {
        // Arrange
        PaymentOrder paymentOrder = createPaymentOrder();
        paymentOrder.setExternalId("EXT-002");
        String idempotencyKey = "key-001";
        String requestData = "request data";

        when(idempotencyService.checkIdempotency(idempotencyKey, requestData)).thenReturn(null);
        when(persistencePort.existsByExternalId("EXT-002")).thenReturn(false);
        when(persistencePort.save(paymentOrder)).thenReturn(paymentOrder);

        // Act
        PaymentOrder result = paymentOrderService.submitPaymentOrderWithIdempotency(
                paymentOrder, idempotencyKey, requestData
        );

        // Assert
        assertThat(result).isNotNull();
        verify(idempotencyService).validateIdempotencyKey(idempotencyKey);
        verify(idempotencyService).checkIdempotency(idempotencyKey, requestData);
        verify(idempotencyService).saveIdempotencyRecord(idempotencyKey, paymentOrder.getPaymentOrderId(), requestData);
    }

    @Test
    void testSubmitPaymentOrderWithIdempotency_WithInvalidKey_ThrowsException() {
        // Arrange
        PaymentOrder paymentOrder = createPaymentOrder();
        String invalidKey = "";
        String requestData = "request data";

        doThrow(new InvalidIdempotencyKeyException("Invalid"))
                .when(idempotencyService).validateIdempotencyKey(invalidKey);

        // Act & Assert
        assertThatThrownBy(() -> paymentOrderService.submitPaymentOrderWithIdempotency(
                paymentOrder, invalidKey, requestData
        )).isInstanceOf(InvalidIdempotencyKeyException.class);
    }

    @Test
    void testSubmitPaymentOrderWithIdempotency_WithExistingRequest_ReturnsPrevious() {
        // Arrange
        PaymentOrder newPaymentOrder = createPaymentOrder();
        newPaymentOrder.setPaymentOrderId("PO-002");
        
        PaymentOrder existingPaymentOrder = createPaymentOrder();
        existingPaymentOrder.setPaymentOrderId("PO-001");
        
        String idempotencyKey = "key-001";
        String requestData = "request data";

        when(idempotencyService.checkIdempotency(idempotencyKey, requestData)).thenReturn("PO-001");
        when(persistencePort.findById("PO-001")).thenReturn(existingPaymentOrder);

        // Act
        PaymentOrder result = paymentOrderService.submitPaymentOrderWithIdempotency(
                newPaymentOrder, idempotencyKey, requestData
        );

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getPaymentOrderId()).isEqualTo("PO-001");
        verify(idempotencyService).checkIdempotency(idempotencyKey, requestData);
        verify(persistencePort, never()).save(any());
    }

    @Test
    void testSubmitPaymentOrderWithIdempotency_WithConflictingHash_ThrowsException() {
        // Arrange
        PaymentOrder paymentOrder = createPaymentOrder();
        String idempotencyKey = "key-001";
        String requestData = "request data";

        doThrow(new IdempotencyConflictException(idempotencyKey))
                .when(idempotencyService).checkIdempotency(idempotencyKey, requestData);

        // Act & Assert
        assertThatThrownBy(() -> paymentOrderService.submitPaymentOrderWithIdempotency(
                paymentOrder, idempotencyKey, requestData
        )).isInstanceOf(IdempotencyConflictException.class);
    }

    @Test
    void testGetPaymentOrder_WithValidId_ReturnsOrder() {
        // Arrange
        PaymentOrder paymentOrder = createPaymentOrder();
        when(persistencePort.findById("PO-001")).thenReturn(paymentOrder);

        // Act
        PaymentOrder result = paymentOrderService.getPaymentOrder("PO-001");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getPaymentOrderId()).isEqualTo("PO-001");
        verify(persistencePort).findById("PO-001");
    }

    @Test
    void testGetPaymentOrder_WithInvalidId_ThrowsException() {
        // Arrange
        when(persistencePort.findById("PO-999")).thenReturn(null);

        // Act & Assert
        assertThatThrownBy(() -> paymentOrderService.getPaymentOrder("PO-999"))
                .isInstanceOf(PaymentOrderNotFoundException.class)
                .hasMessageContaining("PO-999");
    }

    @Test
    void testGetPaymentOrderStatus_WithValidId_ReturnsOrder() {
        // Arrange
        PaymentOrder paymentOrder = createPaymentOrder();
        paymentOrder.setStatus(PaymentOrderStatus.SETTLED);
        when(persistencePort.findById("PO-001")).thenReturn(paymentOrder);

        // Act
        PaymentOrder result = paymentOrderService.getPaymentOrderStatus("PO-001");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isEqualTo(PaymentOrderStatus.SETTLED);
        verify(persistencePort).findById("PO-001");
    }

    @Test
    void testGetPaymentOrderStatus_WithInvalidId_ThrowsException() {
        // Arrange
        when(persistencePort.findById("PO-999")).thenReturn(null);

        // Act & Assert
        assertThatThrownBy(() -> paymentOrderService.getPaymentOrderStatus("PO-999"))
                .isInstanceOf(PaymentOrderNotFoundException.class);
    }

    @Test
    void testSubmitPaymentOrderWithIdempotency_WithDuplicateExternalId_ThrowsException() {
        // Arrange
        PaymentOrder paymentOrder = createPaymentOrder();
        paymentOrder.setExternalId("EXT-003");
        String idempotencyKey = "key-002";
        String requestData = "request data";

        when(idempotencyService.checkIdempotency(idempotencyKey, requestData)).thenReturn(null);
        when(persistencePort.existsByExternalId("EXT-003")).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> paymentOrderService.submitPaymentOrderWithIdempotency(
                paymentOrder, idempotencyKey, requestData
        )).isInstanceOf(DuplicatePaymentOrderException.class);
    }

    // Helper method
    private PaymentOrder createPaymentOrder() {
        return PaymentOrder.builder()
                .paymentOrderId("PO-001")
                .externalId("EXT-001")
                .debtorIban("ES9121012345671234567890")
                .creditorIban("ES9121012345671234567891")
                .amount(BigDecimal.valueOf(100.00))
                .currency("EUR")
                .remittanceInfo("Payment test")
                .requestedExecutionDate(LocalDate.now().plusDays(1))
                .status(PaymentOrderStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .lastUpdate(LocalDateTime.now())
                .build();
    }
}
