package com.bank.payment.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

class PaymentOrderTest {

    @Test
    void testCreateNew_WithValidParameters_ReturnsPaymentOrder() {
        // Arrange
        String paymentOrderId = "PO-001";
        String externalId = "EXT-001";
        String debtorIban = "ES9121012345671234567890";
        String creditorIban = "ES9121012345671234567891";
        BigDecimal amount = BigDecimal.valueOf(100.00);
        String currency = "EUR";
        String remittanceInfo = "Payment test";
        LocalDate executionDate = LocalDate.now().plusDays(1);

        // Act
        PaymentOrder result = PaymentOrder.createNew(
                paymentOrderId,
                externalId,
                debtorIban,
                creditorIban,
                amount,
                currency,
                remittanceInfo,
                executionDate
        );

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getPaymentOrderId()).isEqualTo(paymentOrderId);
        assertThat(result.getExternalId()).isEqualTo(externalId);
        assertThat(result.getDebtorIban()).isEqualTo(debtorIban);
        assertThat(result.getCreditorIban()).isEqualTo(creditorIban);
        assertThat(result.getAmount()).isEqualByComparingTo(amount);
        assertThat(result.getCurrency()).isEqualTo(currency);
        assertThat(result.getRemittanceInfo()).isEqualTo(remittanceInfo);
        assertThat(result.getRequestedExecutionDate()).isEqualTo(executionDate);
        assertThat(result.getStatus()).isEqualTo(PaymentOrderStatus.PENDING);
        assertThat(result.getCreatedAt()).isNotNull();
        assertThat(result.getLastUpdate()).isNotNull();
    }

    @Test
    void testPaymentOrderBuilder_WithAllFields_ReturnsCompletePaymentOrder() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        
        // Act
        PaymentOrder result = PaymentOrder.builder()
                .paymentOrderId("PO-002")
                .externalId("EXT-002")
                .debtorIban("ES9121012345671234567892")
                .creditorIban("ES9121012345671234567893")
                .amount(BigDecimal.valueOf(250.50))
                .currency("GBP")
                .remittanceInfo("Test payment")
                .requestedExecutionDate(LocalDate.now())
                .status(PaymentOrderStatus.PROCESSING)
                .lastUpdate(now)
                .createdAt(now)
                .build();

        // Assert
        assertThat(result.getPaymentOrderId()).isEqualTo("PO-002");
        assertThat(result.getExternalId()).isEqualTo("EXT-002");
        assertThat(result.getStatus()).isEqualTo(PaymentOrderStatus.PROCESSING);
    }

    @Test
    void testPaymentOrderGettersAndSetters() {
        // Arrange
        PaymentOrder paymentOrder = new PaymentOrder();
        LocalDateTime now = LocalDateTime.now();
        LocalDate now_date = LocalDate.now();

        // Act
        paymentOrder.setPaymentOrderId("PO-003");
        paymentOrder.setExternalId("EXT-003");
        paymentOrder.setDebtorIban("ES9121012345671234567894");
        paymentOrder.setCreditorIban("ES9121012345671234567895");
        paymentOrder.setAmount(BigDecimal.valueOf(500.00));
        paymentOrder.setCurrency("CHF");
        paymentOrder.setRemittanceInfo("Setter test");
        paymentOrder.setRequestedExecutionDate(now_date);
        paymentOrder.setStatus(PaymentOrderStatus.SETTLED);
        paymentOrder.setLastUpdate(now);
        paymentOrder.setCreatedAt(now);

        // Assert
        assertThat(paymentOrder.getPaymentOrderId()).isEqualTo("PO-003");
        assertThat(paymentOrder.getExternalId()).isEqualTo("EXT-003");
        assertThat(paymentOrder.getDebtorIban()).isEqualTo("ES9121012345671234567894");
        assertThat(paymentOrder.getCreditorIban()).isEqualTo("ES9121012345671234567895");
        assertThat(paymentOrder.getAmount()).isEqualByComparingTo(BigDecimal.valueOf(500.00));
        assertThat(paymentOrder.getCurrency()).isEqualTo("CHF");
        assertThat(paymentOrder.getRemittanceInfo()).isEqualTo("Setter test");
        assertThat(paymentOrder.getRequestedExecutionDate()).isEqualTo(now_date);
        assertThat(paymentOrder.getStatus()).isEqualTo(PaymentOrderStatus.SETTLED);
        assertThat(paymentOrder.getLastUpdate()).isEqualTo(now);
        assertThat(paymentOrder.getCreatedAt()).isEqualTo(now);
    }

    @Test
    void testPaymentOrderNoArgsConstructor() {
        // Act
        PaymentOrder result = new PaymentOrder();

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getPaymentOrderId()).isNull();
        assertThat(result.getExternalId()).isNull();
    }

    @Test
    void testPaymentOrderAllArgsConstructor() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        LocalDate now_date = LocalDate.now();

        // Act
        PaymentOrder result = new PaymentOrder(
                "PO-004",
                "EXT-004",
                "ES9121012345671234567896",
                "ES9121012345671234567897",
                BigDecimal.valueOf(1000.00),
                "USD",
                "Constructor test",
                now_date,
                PaymentOrderStatus.FAILED,
                now,
                now
        );

        // Assert
        assertThat(result.getPaymentOrderId()).isEqualTo("PO-004");
        assertThat(result.getExternalId()).isEqualTo("EXT-004");
        assertThat(result.getStatus()).isEqualTo(PaymentOrderStatus.FAILED);
    }

    @Test
    void testPaymentOrderMultipleStatusTransitions() {
        // Arrange
        PaymentOrder paymentOrder = PaymentOrder.builder()
                .paymentOrderId("PO-005")
                .status(PaymentOrderStatus.PENDING)
                .build();

        // Act & Assert
        assertThat(paymentOrder.getStatus()).isEqualTo(PaymentOrderStatus.PENDING);
        
        paymentOrder.setStatus(PaymentOrderStatus.PROCESSING);
        assertThat(paymentOrder.getStatus()).isEqualTo(PaymentOrderStatus.PROCESSING);
        
        paymentOrder.setStatus(PaymentOrderStatus.SETTLED);
        assertThat(paymentOrder.getStatus()).isEqualTo(PaymentOrderStatus.SETTLED);
    }

    @Test
    void testEquals_WithSameValues_ReturnsTrue() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        LocalDate today = LocalDate.now();
        
        PaymentOrder order1 = PaymentOrder.builder()
                .paymentOrderId("PO-100")
                .externalId("EXT-100")
                .debtorIban("ES9121012345671234567890")
                .creditorIban("ES9121012345671234567891")
                .amount(BigDecimal.valueOf(100.00))
                .currency("EUR")
                .remittanceInfo("Test")
                .requestedExecutionDate(today)
                .status(PaymentOrderStatus.PENDING)
                .lastUpdate(now)
                .createdAt(now)
                .build();

        PaymentOrder order2 = PaymentOrder.builder()
                .paymentOrderId("PO-100")
                .externalId("EXT-100")
                .debtorIban("ES9121012345671234567890")
                .creditorIban("ES9121012345671234567891")
                .amount(BigDecimal.valueOf(100.00))
                .currency("EUR")
                .remittanceInfo("Test")
                .requestedExecutionDate(today)
                .status(PaymentOrderStatus.PENDING)
                .lastUpdate(now)
                .createdAt(now)
                .build();

        // Act & Assert
        assertThat(order1).isEqualTo(order2);
        assertThat(order1.hashCode()).isEqualTo(order2.hashCode());
    }

    @Test
    void testEquals_WithDifferentId_ReturnsFalse() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        LocalDate today = LocalDate.now();
        
        PaymentOrder order1 = PaymentOrder.builder()
                .paymentOrderId("PO-101")
                .externalId("EXT-100")
                .debtorIban("ES9121012345671234567890")
                .amount(BigDecimal.valueOf(100.00))
                .currency("EUR")
                .requestedExecutionDate(today)
                .status(PaymentOrderStatus.PENDING)
                .createdAt(now)
                .build();

        PaymentOrder order2 = PaymentOrder.builder()
                .paymentOrderId("PO-102")
                .externalId("EXT-100")
                .debtorIban("ES9121012345671234567890")
                .amount(BigDecimal.valueOf(100.00))
                .currency("EUR")
                .requestedExecutionDate(today)
                .status(PaymentOrderStatus.PENDING)
                .createdAt(now)
                .build();

        // Act & Assert
        assertThat(order1).isNotEqualTo(order2);
    }

    @Test
    void testEquals_WithDifferentAmount_ReturnsFalse() {
        // Arrange
        PaymentOrder order1 = PaymentOrder.builder()
                .paymentOrderId("PO-100")
                .amount(BigDecimal.valueOf(100.00))
                .build();

        PaymentOrder order2 = PaymentOrder.builder()
                .paymentOrderId("PO-100")
                .amount(BigDecimal.valueOf(200.00))
                .build();

        // Act & Assert
        assertThat(order1).isNotEqualTo(order2);
    }

    @Test
    void testEquals_WithNull_ReturnsFalse() {
        // Arrange
        PaymentOrder order = PaymentOrder.builder()
                .paymentOrderId("PO-100")
                .build();

        // Act & Assert
        assertThat(order).isNotEqualTo(null);
    }

    @Test
    void testEquals_WithSameInstance_ReturnsTrue() {
        // Arrange
        PaymentOrder order = PaymentOrder.builder()
                .paymentOrderId("PO-100")
                .build();

        // Act & Assert
        assertThat(order).isEqualTo(order);
    }

    @Test
    void testEquals_WithDifferentClass_ReturnsFalse() {
        // Arrange
        PaymentOrder order = PaymentOrder.builder()
                .paymentOrderId("PO-100")
                .build();

        // Act & Assert
        assertThat(order).isNotEqualTo("Not a PaymentOrder");
    }

    @Test
    void testHashCode_ConsistentWithEquals() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        PaymentOrder order1 = PaymentOrder.builder()
                .paymentOrderId("PO-100")
                .externalId("EXT-100")
                .amount(BigDecimal.valueOf(100.00))
                .createdAt(now)
                .build();

        PaymentOrder order2 = PaymentOrder.builder()
                .paymentOrderId("PO-100")
                .externalId("EXT-100")
                .amount(BigDecimal.valueOf(100.00))
                .createdAt(now)
                .build();

        // Act & Assert
        assertThat(order1.hashCode()).isEqualTo(order2.hashCode());
    }

    @Test
    void testHashCode_DifferentForDifferentObjects() {
        // Arrange
        PaymentOrder order1 = PaymentOrder.builder()
                .paymentOrderId("PO-101")
                .build();

        PaymentOrder order2 = PaymentOrder.builder()
                .paymentOrderId("PO-102")
                .build();

        // Act & Assert
        assertThat(order1.hashCode()).isNotEqualTo(order2.hashCode());
    }

    @Test
    void testToString_ContainsAllFields() {
        // Arrange
        PaymentOrder order = PaymentOrder.builder()
                .paymentOrderId("PO-100")
                .externalId("EXT-100")
                .debtorIban("ES9121012345671234567890")
                .creditorIban("ES9121012345671234567891")
                .amount(BigDecimal.valueOf(100.00))
                .currency("EUR")
                .remittanceInfo("Test payment")
                .status(PaymentOrderStatus.PENDING)
                .build();

        // Act
        String result = order.toString();

        // Assert
        assertThat(result).contains("PO-100");
        assertThat(result).contains("EXT-100");
        assertThat(result).contains("ES9121012345671234567890");
        assertThat(result).contains("EUR");
        assertThat(result).contains("PENDING");
    }

    @Test
    void testEquals_WithNullFields() {
        // Arrange
        PaymentOrder order1 = PaymentOrder.builder()
                .paymentOrderId("PO-100")
                .externalId(null)
                .remittanceInfo(null)
                .build();

        PaymentOrder order2 = PaymentOrder.builder()
                .paymentOrderId("PO-100")
                .externalId(null)
                .remittanceInfo(null)
                .build();

        // Act & Assert
        assertThat(order1).isEqualTo(order2);
    }

    @Test
    void testEquals_WithMixedNullFields_ReturnsFalse() {
        // Arrange
        PaymentOrder order1 = PaymentOrder.builder()
                .paymentOrderId("PO-100")
                .externalId("EXT-100")
                .build();

        PaymentOrder order2 = PaymentOrder.builder()
                .paymentOrderId("PO-100")
                .externalId(null)
                .build();

        // Act & Assert
        assertThat(order1).isNotEqualTo(order2);
    }

    @Test
    void testEquals_WithDifferentExternalId_ReturnsFalse() {
        // Arrange
        PaymentOrder order1 = PaymentOrder.builder()
                .paymentOrderId("PO-200")
                .externalId("EXT-200")
                .build();

        PaymentOrder order2 = PaymentOrder.builder()
                .paymentOrderId("PO-200")
                .externalId("EXT-201")
                .build();

        // Act & Assert
        assertThat(order1).isNotEqualTo(order2);
    }

    @Test
    void testEquals_WithDifferentDebtorIban_ReturnsFalse() {
        // Arrange
        PaymentOrder order1 = PaymentOrder.builder()
                .paymentOrderId("PO-201")
                .debtorIban("ES9121012345671234567890")
                .build();

        PaymentOrder order2 = PaymentOrder.builder()
                .paymentOrderId("PO-201")
                .debtorIban("ES9121012345671234567891")
                .build();

        // Act & Assert
        assertThat(order1).isNotEqualTo(order2);
    }

    @Test
    void testEquals_WithDifferentCreditorIban_ReturnsFalse() {
        // Arrange
        PaymentOrder order1 = PaymentOrder.builder()
                .paymentOrderId("PO-202")
                .creditorIban("ES9121012345671234567890")
                .build();

        PaymentOrder order2 = PaymentOrder.builder()
                .paymentOrderId("PO-202")
                .creditorIban("ES9121012345671234567891")
                .build();

        // Act & Assert
        assertThat(order1).isNotEqualTo(order2);
    }

    @Test
    void testEquals_WithDifferentCurrency_ReturnsFalse() {
        // Arrange
        PaymentOrder order1 = PaymentOrder.builder()
                .paymentOrderId("PO-203")
                .currency("EUR")
                .build();

        PaymentOrder order2 = PaymentOrder.builder()
                .paymentOrderId("PO-203")
                .currency("USD")
                .build();

        // Act & Assert
        assertThat(order1).isNotEqualTo(order2);
    }

    @Test
    void testEquals_WithDifferentRequestedExecutionDate_ReturnsFalse() {
        // Arrange
        PaymentOrder order1 = PaymentOrder.builder()
                .paymentOrderId("PO-204")
                .requestedExecutionDate(LocalDate.of(2026, 2, 25))
                .build();

        PaymentOrder order2 = PaymentOrder.builder()
                .paymentOrderId("PO-204")
                .requestedExecutionDate(LocalDate.of(2026, 2, 26))
                .build();

        // Act & Assert
        assertThat(order1).isNotEqualTo(order2);
    }

    @Test
    void testEquals_WithDifferentStatus_ReturnsFalse() {
        // Arrange
        PaymentOrder order1 = PaymentOrder.builder()
                .paymentOrderId("PO-205")
                .status(PaymentOrderStatus.PENDING)
                .build();

        PaymentOrder order2 = PaymentOrder.builder()
                .paymentOrderId("PO-205")
                .status(PaymentOrderStatus.SETTLED)
                .build();

        // Act & Assert
        assertThat(order1).isNotEqualTo(order2);
    }

    @Test
    void testUpdateStatus_UpdatesStatusAndLastUpdate() {
        // Arrange
        LocalDateTime before = LocalDateTime.now();
        PaymentOrder order = PaymentOrder.builder()
                .paymentOrderId("PO-100")
                .status(PaymentOrderStatus.PENDING)
                .lastUpdate(before)
                .build();

        // Act
        order.updateStatus(PaymentOrderStatus.PROCESSING);

        // Assert
        assertThat(order.getStatus()).isEqualTo(PaymentOrderStatus.PROCESSING);
        assertThat(order.getLastUpdate()).isAfterOrEqualTo(before);
    }

    @Test
    void testUpdateStatus_MultipleUpdates() {
        // Arrange
        PaymentOrder order = PaymentOrder.builder()
                .paymentOrderId("PO-100")
                .status(PaymentOrderStatus.PENDING)
                .lastUpdate(LocalDateTime.now().minusHours(1))
                .build();

        LocalDateTime firstUpdate = LocalDateTime.now();

        // Act
        order.updateStatus(PaymentOrderStatus.PROCESSING);
        LocalDateTime afterFirst = order.getLastUpdate();

        order.updateStatus(PaymentOrderStatus.SETTLED);
        LocalDateTime afterSecond = order.getLastUpdate();

        // Assert
        assertThat(order.getStatus()).isEqualTo(PaymentOrderStatus.SETTLED);
        assertThat(afterFirst).isAfterOrEqualTo(firstUpdate);
        assertThat(afterSecond).isAfterOrEqualTo(afterFirst);
    }
}
