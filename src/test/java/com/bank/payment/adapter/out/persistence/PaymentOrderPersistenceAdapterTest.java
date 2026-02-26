package com.bank.payment.adapter.out.persistence;

import com.bank.payment.adapter.out.persistence.entity.PaymentOrderEntity;
import com.bank.payment.adapter.out.persistence.mapper.PaymentOrderEntityMapper;
import com.bank.payment.domain.model.PaymentOrder;
import com.bank.payment.domain.model.PaymentOrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for PaymentOrderPersistenceAdapter.
 */
@ExtendWith(MockitoExtension.class)
class PaymentOrderPersistenceAdapterTest {

    @Mock
    private PaymentOrderR2dbcRepository repository;

    @Mock
    private PaymentOrderEntityMapper mapper;

    @InjectMocks
    private PaymentOrderPersistenceAdapter adapter;

    private PaymentOrder domainPaymentOrder;
    private PaymentOrderEntity entity;

    @BeforeEach
    void setUp() {
        LocalDateTime now = LocalDateTime.now();
        LocalDate today = LocalDate.now();
        
        domainPaymentOrder = PaymentOrder.builder()
                .paymentOrderId("PO-123")
                .externalId("EXT-123")
                .debtorIban("ES9121012345671234567890")
                .creditorIban("ES9121012345671234567891")
                .amount(BigDecimal.valueOf(100.00))
                .currency("EUR")
                .remittanceInfo("Test payment")
                .requestedExecutionDate(today)
                .status(PaymentOrderStatus.PENDING)
                .lastUpdate(now)
                .createdAt(now)
                .build();

        entity = PaymentOrderEntity.builder()
                .paymentOrderId("PO-123")
                .externalId("EXT-123")
                .debtorIban("ES9121012345671234567890")
                .creditorIban("ES9121012345671234567891")
                .amount(BigDecimal.valueOf(100.00))
                .currency("EUR")
                .remittanceInfo("Test payment")
                .requestedExecutionDate(today)
                .status("PENDING")
                .lastUpdate(now)
                .createdAt(now)
                .build();
    }

    @Test
    void testSave_WithValidPaymentOrder_ReturnsSavedPaymentOrder() {
        // Arrange
        when(mapper.toEntity(domainPaymentOrder)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDomain(entity)).thenReturn(domainPaymentOrder);

        // Act
        PaymentOrder result = adapter.save(domainPaymentOrder);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getPaymentOrderId()).isEqualTo("PO-123");
        assertThat(result.getExternalId()).isEqualTo("EXT-123");
        assertThat(result.getAmount()).isEqualByComparingTo(BigDecimal.valueOf(100.00));
        
        verify(mapper).toEntity(domainPaymentOrder);
        verify(repository).save(entity);
        verify(mapper).toDomain(entity);
    }

    @Test
    void testSave_CallsRepositorySave() {
        // Arrange
        when(mapper.toEntity(any())).thenReturn(entity);
        when(repository.save(any())).thenReturn(entity);
        when(mapper.toDomain(any())).thenReturn(domainPaymentOrder);

        // Act
        adapter.save(domainPaymentOrder);

        // Assert
        verify(repository, times(1)).save(entity);
    }

    @Test
    void testFindById_WhenPaymentOrderExists_ReturnsPaymentOrder() {
        // Arrange
        String paymentOrderId = "PO-123";
        when(repository.findById(paymentOrderId)).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(domainPaymentOrder);

        // Act
        PaymentOrder result = adapter.findById(paymentOrderId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getPaymentOrderId()).isEqualTo(paymentOrderId);
        
        verify(repository).findById(paymentOrderId);
        verify(mapper).toDomain(entity);
    }

    @Test
    void testFindById_WhenPaymentOrderDoesNotExist_ReturnsNull() {
        // Arrange
        String paymentOrderId = "non-existent-id";
        when(repository.findById(paymentOrderId)).thenReturn(Optional.empty());

        // Act
        PaymentOrder result = adapter.findById(paymentOrderId);

        // Assert
        assertThat(result).isNull();
        
        verify(repository).findById(paymentOrderId);
        verify(mapper, never()).toDomain(any());
    }

    @Test
    void testExistsByExternalId_WhenExists_ReturnsTrue() {
        // Arrange
        String externalId = "EXT-123";
        when(repository.existsByExternalId(externalId)).thenReturn(true);

        // Act
        boolean result = adapter.existsByExternalId(externalId);

        // Assert
        assertThat(result).isTrue();
        verify(repository).existsByExternalId(externalId);
    }

    @Test
    void testExistsByExternalId_WhenDoesNotExist_ReturnsFalse() {
        // Arrange
        String externalId = "non-existent-id";
        when(repository.existsByExternalId(externalId)).thenReturn(false);

        // Act
        boolean result = adapter.existsByExternalId(externalId);

        // Assert
        assertThat(result).isFalse();
        verify(repository).existsByExternalId(externalId);
    }

    @Test
    void testSave_WithDifferentPaymentOrders() {
        // Arrange
        PaymentOrder order1 = PaymentOrder.builder()
                .paymentOrderId("PO-1")
                .externalId("EXT-1")
                .debtorIban("ES9121012345671234567890")
                .creditorIban("ES9121012345671234567891")
                .amount(BigDecimal.valueOf(100.00))
                .currency("EUR")
                .remittanceInfo("Payment 1")
                .requestedExecutionDate(LocalDate.now())
                .status(PaymentOrderStatus.PENDING)
                .lastUpdate(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .build();

        PaymentOrder order2 = PaymentOrder.builder()
                .paymentOrderId("PO-2")
                .externalId("EXT-2")
                .debtorIban("ES9121012345671234567892")
                .creditorIban("ES9121012345671234567893")
                .amount(BigDecimal.valueOf(200.00))
                .currency("USD")
                .remittanceInfo("Payment 2")
                .requestedExecutionDate(LocalDate.now())
                .status(PaymentOrderStatus.PROCESSING)
                .lastUpdate(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .build();

        PaymentOrderEntity entity1 = PaymentOrderEntity.builder()
                .paymentOrderId("PO-1")
                .externalId("EXT-1")
                .debtorIban("ES9121012345671234567890")
                .creditorIban("ES9121012345671234567891")
                .amount(BigDecimal.valueOf(100.00))
                .currency("EUR")
                .remittanceInfo("Payment 1")
                .requestedExecutionDate(LocalDate.now())
                .status("PENDING")
                .lastUpdate(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .build();

        PaymentOrderEntity entity2 = PaymentOrderEntity.builder()
                .paymentOrderId("PO-2")
                .externalId("EXT-2")
                .debtorIban("ES9121012345671234567892")
                .creditorIban("ES9121012345671234567893")
                .amount(BigDecimal.valueOf(200.00))
                .currency("USD")
                .remittanceInfo("Payment 2")
                .requestedExecutionDate(LocalDate.now())
                .status("PROCESSING")
                .lastUpdate(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .build();

        when(mapper.toEntity(order1)).thenReturn(entity1);
        when(repository.save(entity1)).thenReturn(entity1);
        when(mapper.toDomain(entity1)).thenReturn(order1);

        when(mapper.toEntity(order2)).thenReturn(entity2);
        when(repository.save(entity2)).thenReturn(entity2);
        when(mapper.toDomain(entity2)).thenReturn(order2);

        // Act
        PaymentOrder result1 = adapter.save(order1);
        PaymentOrder result2 = adapter.save(order2);

        // Assert
        assertThat(result1.getPaymentOrderId()).isEqualTo("PO-1");
        assertThat(result2.getPaymentOrderId()).isEqualTo("PO-2");
        
        verify(repository, times(2)).save(any());
    }

    @Test
    void testFindById_MultipleCalls() {
        // Arrange
        when(repository.findById("PO-1")).thenReturn(Optional.of(entity));
        when(repository.findById("PO-2")).thenReturn(Optional.empty());
        when(mapper.toDomain(entity)).thenReturn(domainPaymentOrder);

        // Act
        PaymentOrder result1 = adapter.findById("PO-1");
        PaymentOrder result2 = adapter.findById("PO-2");

        // Assert
        assertThat(result1).isNotNull();
        assertThat(result2).isNull();
        
        verify(repository).findById("PO-1");
        verify(repository).findById("PO-2");
    }

    @Test
    void testExistsByExternalId_MultipleCalls() {
        // Arrange
        when(repository.existsByExternalId("EXT-1")).thenReturn(true);
        when(repository.existsByExternalId("EXT-2")).thenReturn(false);

        // Act
        boolean result1 = adapter.existsByExternalId("EXT-1");
        boolean result2 = adapter.existsByExternalId("EXT-2");

        // Assert
        assertThat(result1).isTrue();
        assertThat(result2).isFalse();
        
        verify(repository).existsByExternalId("EXT-1");
        verify(repository).existsByExternalId("EXT-2");
    }

    @Test
    void testSave_VerifiesMapperInteractions() {
        // Arrange
        when(mapper.toEntity(domainPaymentOrder)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDomain(entity)).thenReturn(domainPaymentOrder);

        // Act
        adapter.save(domainPaymentOrder);

        // Assert
        verify(mapper, times(1)).toEntity(domainPaymentOrder);
        verify(mapper, times(1)).toDomain(entity);
    }
}
