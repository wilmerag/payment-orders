package com.bank.payment.adapter.in.web;

import com.bank.payment.adapter.in.web.dto.AccountDTO;
import com.bank.payment.adapter.in.web.dto.GetPaymentOrderResponseDTO;
import com.bank.payment.adapter.in.web.dto.InstructedAmountDTO;
import com.bank.payment.adapter.in.web.dto.SubmitPaymentOrderRequestDTO;
import com.bank.payment.adapter.in.web.dto.SubmitPaymentOrderResponseDTO;
import com.bank.payment.adapter.in.web.mapper.PaymentOrderDTOMapper;
import com.bank.payment.application.service.PaymentOrderService;
import com.bank.payment.domain.exception.PaymentOrderNotFoundException;
import com.bank.payment.domain.model.PaymentOrder;
import com.bank.payment.domain.model.PaymentOrderStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentOrderControllerTest {

    @Mock
    private PaymentOrderService paymentOrderService;

    @Mock
    private PaymentOrderDTOMapper mapper;

    private PaymentOrderController controller;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        controller = new PaymentOrderController(
                paymentOrderService,
                paymentOrderService,
                paymentOrderService,
                mapper,
                objectMapper
        );
    }

    @Test
    void testSubmitPaymentOrder_WithValidRequest_ReturnsCreatedResponse() {
        // Arrange
        LocalDate executionDate = LocalDate.now().plusDays(1);
        SubmitPaymentOrderRequestDTO request = SubmitPaymentOrderRequestDTO.builder()
                .externalReference("EXT-001")
                .debtorAccount(AccountDTO.builder().iban("ES9121012345671234567890").build())
                .creditorAccount(AccountDTO.builder().iban("ES9121012345671234567891").build())
                .instructedAmount(InstructedAmountDTO.builder()
                        .amount(BigDecimal.valueOf(100.00))
                        .currency("EUR")
                        .build())
                .remittanceInformation("Payment test")
                .requestedExecutionDate(executionDate)
                .build();

        PaymentOrder domainOrder = createPaymentOrder();
        SubmitPaymentOrderResponseDTO expectedResponse = SubmitPaymentOrderResponseDTO.builder()
                .id("PO-001")
                .externalId("EXT-001")
                .status("PENDING")
                .statusDate(LocalDateTime.now())
                .build();

        when(mapper.toDomain(request)).thenReturn(domainOrder);
        when(paymentOrderService.submitPaymentOrderWithIdempotency(
                any(PaymentOrder.class), eq("test-key"), anyString()))
                .thenReturn(domainOrder);
        when(mapper.toSubmitResponseDTO(domainOrder)).thenReturn(expectedResponse);

        // Act
        SubmitPaymentOrderResponseDTO result = controller.submitPaymentOrder(request, "test-key");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("PO-001");
        assertThat(result.getExternalId()).isEqualTo("EXT-001");
        verify(mapper).toDomain(request);
        verify(paymentOrderService).submitPaymentOrderWithIdempotency(
                any(PaymentOrder.class), eq("test-key"), anyString());
    }

    @Test
    void testSubmitPaymentOrder_WithValidRequest_CallsMapperCorrectly() throws Exception {
        // Arrange
        SubmitPaymentOrderRequestDTO request = createValidRequest();
        PaymentOrder domainOrder = createPaymentOrder();
        SubmitPaymentOrderResponseDTO response = createResponseDTO();

        when(mapper.toDomain(request)).thenReturn(domainOrder);
        when(paymentOrderService.submitPaymentOrderWithIdempotency(
                any(PaymentOrder.class), anyString(), anyString()))
                .thenReturn(domainOrder);
        when(mapper.toSubmitResponseDTO(domainOrder)).thenReturn(response);

        // Act
        SubmitPaymentOrderResponseDTO result = controller.submitPaymentOrder(request, "idempotency-key");

        // Assert
        assertThat(result).isNotNull();
        verify(paymentOrderService).submitPaymentOrderWithIdempotency(
                any(PaymentOrder.class), eq("idempotency-key"), anyString());
    }

    @Test
    void testGetPaymentOrder_WithValidId_ReturnsOrderDetails() {
        // Arrange
        PaymentOrder paymentOrder = createPaymentOrder();
        GetPaymentOrderResponseDTO expectedResponse = createGetResponseDTO();

        when(paymentOrderService.getPaymentOrder("PO-001")).thenReturn(paymentOrder);
        when(mapper.toGetResponseDTO(paymentOrder)).thenReturn(expectedResponse);

        // Act
        GetPaymentOrderResponseDTO result = controller.getPaymentOrder("PO-001");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("PO-001");
        verify(paymentOrderService).getPaymentOrder("PO-001");
        verify(mapper).toGetResponseDTO(paymentOrder);
    }

    @Test
    void testGetPaymentOrder_WithInvalidId_ThrowsException() {
        // Arrange
        when(paymentOrderService.getPaymentOrder("PO-999"))
                .thenThrow(new PaymentOrderNotFoundException("PO-999"));

        // Act & Assert
        assertThatThrownBy(() -> controller.getPaymentOrder("PO-999"))
                .isInstanceOf(PaymentOrderNotFoundException.class);
    }

    @Test
    void testGetPaymentOrderStatus_WithValidId_ReturnsStatus() {
        // Arrange
        PaymentOrder paymentOrder = createPaymentOrder();
        paymentOrder.setStatus(PaymentOrderStatus.SETTLED);

        when(paymentOrderService.getPaymentOrderStatus("PO-001")).thenReturn(paymentOrder);
        when(mapper.toStatusResponseDTO(paymentOrder))
                .thenReturn(createStatusResponseDTO());

        // Act
        var result = controller.getPaymentOrderStatus("PO-001");

        // Assert
        assertThat(result).isNotNull();
        verify(paymentOrderService).getPaymentOrderStatus("PO-001");
        verify(mapper).toStatusResponseDTO(paymentOrder);
    }

    @Test
    void testGetPaymentOrderStatus_WithInvalidId_ThrowsException() {
        // Arrange
        when(paymentOrderService.getPaymentOrderStatus("PO-999"))
                .thenThrow(new PaymentOrderNotFoundException("PO-999"));

        // Act & Assert
        assertThatThrownBy(() -> controller.getPaymentOrderStatus("PO-999"))
                .isInstanceOf(PaymentOrderNotFoundException.class);
    }

    @Test
    void testSubmitPaymentOrder_WithMultipleCalls_InvokesServiceEachTime() {
        // Arrange
        SubmitPaymentOrderRequestDTO request = createValidRequest();
        PaymentOrder domainOrder = createPaymentOrder();
        SubmitPaymentOrderResponseDTO response = createResponseDTO();

        when(mapper.toDomain(request)).thenReturn(domainOrder);
        when(paymentOrderService.submitPaymentOrderWithIdempotency(
                any(PaymentOrder.class), anyString(), anyString()))
                .thenReturn(domainOrder);
        when(mapper.toSubmitResponseDTO(domainOrder)).thenReturn(response);

        // Act
        controller.submitPaymentOrder(request, "key1");
        controller.submitPaymentOrder(request, "key2");

        // Assert
        verify(paymentOrderService, times(2)).submitPaymentOrderWithIdempotency(
                any(PaymentOrder.class), anyString(), anyString());
    }

    // Helper methods
    private PaymentOrder createPaymentOrder() {
        return PaymentOrder.builder()
                .paymentOrderId("PO-001")
                .externalId("EXT-001")
                .debtorIban("ES9121012345671234567890")
                .creditorIban("ES9121012345671234567891")
                .amount(BigDecimal.valueOf(100.00))
                .currency("EUR")
                .remittanceInfo("Payment test")
                .status(PaymentOrderStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .lastUpdate(LocalDateTime.now())
                .build();
    }

    private SubmitPaymentOrderRequestDTO createValidRequest() {
        LocalDate executionDate = LocalDate.now().plusDays(1);
        return SubmitPaymentOrderRequestDTO.builder()
                .externalReference("EXT-001")
                .debtorAccount(AccountDTO.builder().iban("ES9121012345671234567890").build())
                .creditorAccount(AccountDTO.builder().iban("ES9121012345671234567891").build())
                .instructedAmount(InstructedAmountDTO.builder()
                        .amount(BigDecimal.valueOf(100.00))
                        .currency("EUR")
                        .build())
                .remittanceInformation("Payment test")
                .requestedExecutionDate(executionDate)
                .build();
    }

    private SubmitPaymentOrderResponseDTO createResponseDTO() {
        return SubmitPaymentOrderResponseDTO.builder()
                .id("PO-001")
                .externalId("EXT-001")
                .status("PENDING")
                .statusDate(LocalDateTime.now())
                .build();
    }

    private GetPaymentOrderResponseDTO createGetResponseDTO() {
        return GetPaymentOrderResponseDTO.builder()
                .id("PO-001")
                .externalId("EXT-001")
                .debtorAccount(AccountDTO.builder().iban("ES9121012345671234567890").build())
                .creditorAccount(AccountDTO.builder().iban("ES9121012345671234567891").build())
                .instructedAmount(InstructedAmountDTO.builder()
                        .amount(BigDecimal.valueOf(100.00))
                        .currency("EUR")
                        .build())
                .description("Payment test")
                .status("PENDING")
                .statusDate(LocalDateTime.now())
                .build();
    }

    private com.bank.payment.adapter.in.web.dto.GetPaymentOrderStatusResponseDTO createStatusResponseDTO() {
        return com.bank.payment.adapter.in.web.dto.GetPaymentOrderStatusResponseDTO.builder()
                .paymentOrderId("PO-001")
                .status("PENDING")
                .lastUpdate(LocalDateTime.now())
                .build();
    }
}
