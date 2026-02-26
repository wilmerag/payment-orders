package com.bank.payment.adapter.in.web.mapper;

import com.bank.payment.adapter.in.web.dto.*;
import com.bank.payment.domain.model.PaymentOrder;
import com.bank.payment.domain.model.PaymentOrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

class PaymentOrderDTOMapperTest {

    private PaymentOrderDTOMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new PaymentOrderDTOMapper();
    }

    @Test
    void testToDomain_WithValidRequest_ReturnsPaymentOrder() {
        // Arrange
        SubmitPaymentOrderRequestDTO request = SubmitPaymentOrderRequestDTO.builder()
                .externalReference("EXT-001")
                .debtorAccount(AccountDTO.builder()
                        .iban("ES9121012345671234567890")
                        .build())
                .creditorAccount(AccountDTO.builder()
                        .iban("ES9121012345671234567891")
                        .build())
                .instructedAmount(InstructedAmountDTO.builder()
                        .amount(BigDecimal.valueOf(100.00))
                        .currency("EUR")
                        .build())
                .remittanceInformation("Payment for order")
                .requestedExecutionDate(LocalDate.now().plusDays(1))
                .build();

        // Act
        PaymentOrder result = mapper.toDomain(request);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getExternalId()).isEqualTo("EXT-001");
        assertThat(result.getDebtorIban()).isEqualTo("ES9121012345671234567890");
        assertThat(result.getCreditorIban()).isEqualTo("ES9121012345671234567891");
        assertThat(result.getAmount()).isEqualByComparingTo(BigDecimal.valueOf(100.00));
        assertThat(result.getCurrency()).isEqualTo("EUR");
        assertThat(result.getRemittanceInfo()).isEqualTo("Payment for order");
        assertThat(result.getPaymentOrderId()).isNotNull();
        assertThat(result.getStatus()).isEqualTo(PaymentOrderStatus.PENDING);
    }

    @Test
    void testToDomain_WithNullRequest_ReturnsNull() {
        // Act & Assert
        assertThat(mapper.toDomain(null)).isNull();
    }

    @Test
    void testToSubmitResponseDTO_WithValidPaymentOrder_ReturnsDTO() {
        // Arrange
        PaymentOrder paymentOrder = PaymentOrder.builder()
                .paymentOrderId("PO-001")
                .externalId("EXT-001")
                .status(PaymentOrderStatus.PENDING)
                .lastUpdate(LocalDateTime.now())
                .build();

        // Act
        SubmitPaymentOrderResponseDTO result = mapper.toSubmitResponseDTO(paymentOrder);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("PO-001");
        assertThat(result.getExternalId()).isEqualTo("EXT-001");
        assertThat(result.getStatus()).isEqualTo("PENDING");
        assertThat(result.getStatusDate()).isNotNull();
    }

    @Test
    void testToSubmitResponseDTO_WithNullPaymentOrder_ReturnsNull() {
        // Act & Assert
        assertThat(mapper.toSubmitResponseDTO(null)).isNull();
    }

    @Test
    void testToSubmitResponseDTO_WithNullStatus_ReturnsNullStatus() {
        // Arrange
        PaymentOrder paymentOrder = PaymentOrder.builder()
                .paymentOrderId("PO-001")
                .externalId("EXT-001")
                .status(null)
                .lastUpdate(LocalDateTime.now())
                .build();

        // Act
        SubmitPaymentOrderResponseDTO result = mapper.toSubmitResponseDTO(paymentOrder);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isNull();
    }

    @Test
    void testToGetResponseDTO_WithValidPaymentOrder_ReturnsFullDTO() {
        // Arrange
        PaymentOrder paymentOrder = PaymentOrder.builder()
                .paymentOrderId("PO-001")
                .externalId("EXT-001")
                .debtorIban("ES9121012345671234567890")
                .creditorIban("ES9121012345671234567891")
                .amount(BigDecimal.valueOf(100.00))
                .currency("EUR")
                .remittanceInfo("Payment for order")
                .status(PaymentOrderStatus.SETTLED)
                .lastUpdate(LocalDateTime.now())
                .build();

        // Act
        GetPaymentOrderResponseDTO result = mapper.toGetResponseDTO(paymentOrder);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("PO-001");
        assertThat(result.getExternalId()).isEqualTo("EXT-001");
        assertThat(result.getDebtorAccount()).isNotNull();
        assertThat(result.getDebtorAccount().getIban()).isEqualTo("ES9121012345671234567890");
        assertThat(result.getCreditorAccount()).isNotNull();
        assertThat(result.getCreditorAccount().getIban()).isEqualTo("ES9121012345671234567891");
        assertThat(result.getInstructedAmount()).isNotNull();
        assertThat(result.getInstructedAmount().getAmount()).isEqualByComparingTo(BigDecimal.valueOf(100.00));
        assertThat(result.getInstructedAmount().getCurrency()).isEqualTo("EUR");
        assertThat(result.getDescription()).isEqualTo("Payment for order");
        assertThat(result.getStatus()).isEqualTo("SETTLED");
    }

    @Test
    void testToGetResponseDTO_WithNullPaymentOrder_ReturnsNull() {
        // Act & Assert
        assertThat(mapper.toGetResponseDTO(null)).isNull();
    }

    @Test
    void testToGetResponseDTO_WithNullStatus_ReturnsNullStatus() {
        // Arrange
        PaymentOrder paymentOrder = PaymentOrder.builder()
                .paymentOrderId("PO-001")
                .externalId("EXT-001")
                .status(null)
                .lastUpdate(LocalDateTime.now())
                .build();

        // Act
        GetPaymentOrderResponseDTO result = mapper.toGetResponseDTO(paymentOrder);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isNull();
    }

    @Test
    void testToStatusResponseDTO_WithValidPaymentOrder_ReturnsDTO() {
        // Arrange
        PaymentOrder paymentOrder = PaymentOrder.builder()
                .paymentOrderId("PO-001")
                .status(PaymentOrderStatus.PROCESSING)
                .lastUpdate(LocalDateTime.now())
                .build();

        // Act
        GetPaymentOrderStatusResponseDTO result = mapper.toStatusResponseDTO(paymentOrder);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getPaymentOrderId()).isEqualTo("PO-001");
        assertThat(result.getStatus()).isEqualTo("PROCESSING");
        assertThat(result.getLastUpdate()).isNotNull();
    }

    @Test
    void testToStatusResponseDTO_WithNullPaymentOrder_ReturnsNull() {
        // Act & Assert
        assertThat(mapper.toStatusResponseDTO(null)).isNull();
    }
}
