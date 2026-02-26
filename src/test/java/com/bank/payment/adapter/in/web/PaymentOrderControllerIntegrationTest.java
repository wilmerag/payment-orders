package com.bank.payment.adapter.in.web;

import com.bank.payment.adapter.in.web.dto.*;
import com.bank.payment.application.service.PaymentOrderService;
import com.bank.payment.domain.model.PaymentOrder;
import com.bank.payment.domain.model.PaymentOrderStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@DisplayName("PaymentOrderController Integration Tests")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class PaymentOrderControllerIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private PaymentOrderService paymentOrderService;

    private SubmitPaymentOrderRequestDTO createValidRequest(String externalRef) {
        return SubmitPaymentOrderRequestDTO.builder()
                .externalReference(externalRef)
                .debtorAccount(new AccountDTO("ES9121000418450200051332"))
                .creditorAccount(new AccountDTO("ES9121000418450200051333"))
                .instructedAmount(new InstructedAmountDTO(new BigDecimal("150.50"), "EUR"))
                .remittanceInformation("Payment for services")
                .requestedExecutionDate(LocalDate.of(2026, 3, 1))
                .build();
    }

    @Test
    @DisplayName("Should submit payment order successfully")
    void testSubmitPaymentOrderSuccess() {
        String externalRef = "REF-" + UUID.randomUUID();
        SubmitPaymentOrderRequestDTO request = createValidRequest(externalRef);

        ResponseEntity<SubmitPaymentOrderResponseDTO> response = restTemplate.postForEntity(
                "/payment-orders",
                request,
                SubmitPaymentOrderResponseDTO.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo("PENDING");
        assertThat(response.getBody().getStatusDate()).isNotNull();
    }

    @Test
    @DisplayName("Should handle duplicate payment order with idempotency key")
    void testSubmitPaymentOrderIdempotency() {
        String externalRef = "REF-" + UUID.randomUUID();
        SubmitPaymentOrderRequestDTO request = createValidRequest(externalRef);
        String idempotencyKey = "IDEMPOTENCY-KEY-" + UUID.randomUUID();

        ResponseEntity<SubmitPaymentOrderResponseDTO> response1 = restTemplate.postForEntity(
                "/payment-orders?idempotencyKey=" + idempotencyKey,
                request,
                SubmitPaymentOrderResponseDTO.class);

        ResponseEntity<SubmitPaymentOrderResponseDTO> response2 = restTemplate.postForEntity(
                "/payment-orders?idempotencyKey=" + idempotencyKey,
                request,
                SubmitPaymentOrderResponseDTO.class);

        assertThat(response1.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response2.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response1.getBody().getId()).isEqualTo(response2.getBody().getId());
    }

    @Test
    @DisplayName("Should retrieve payment order by id")
    void testGetPaymentOrderSuccess() {
        String externalRef = "REF-" + UUID.randomUUID();
        SubmitPaymentOrderRequestDTO request = createValidRequest(externalRef);

        ResponseEntity<SubmitPaymentOrderResponseDTO> submitResponse = restTemplate.postForEntity(
                "/payment-orders",
                request,
                SubmitPaymentOrderResponseDTO.class);

        assertThat(submitResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        String paymentOrderId = submitResponse.getBody().getId();

        ResponseEntity<GetPaymentOrderResponseDTO> getResponse = restTemplate.getForEntity(
                "/payment-orders/{id}",
                GetPaymentOrderResponseDTO.class,
                paymentOrderId);

        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResponse.getBody()).isNotNull();
        assertThat(getResponse.getBody().getId()).isEqualTo(paymentOrderId);
        assertThat(getResponse.getBody().getDebtorAccount().getIban())
                .isEqualTo("ES9121000418450200051332");
        assertThat(getResponse.getBody().getCreditorAccount().getIban())
                .isEqualTo("ES9121000418450200051333");
        assertThat(getResponse.getBody().getInstructedAmount().getAmount())
                .isEqualByComparingTo(new BigDecimal("150.50"));
    }

    @Test
    @DisplayName("Should get payment order status")
    void testGetPaymentOrderStatusSuccess() {
        String externalRef = "REF-" + UUID.randomUUID();
        SubmitPaymentOrderRequestDTO request = createValidRequest(externalRef);

        ResponseEntity<SubmitPaymentOrderResponseDTO> submitResponse = restTemplate.postForEntity(
                "/payment-orders",
                request,
                SubmitPaymentOrderResponseDTO.class);

        assertThat(submitResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        String paymentOrderId = submitResponse.getBody().getId();

        ResponseEntity<GetPaymentOrderStatusResponseDTO> statusResponse = restTemplate.getForEntity(
                "/payment-orders/{id}/status",
                GetPaymentOrderStatusResponseDTO.class,
                paymentOrderId);

        assertThat(statusResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(statusResponse.getBody()).isNotNull();
        assertThat(statusResponse.getBody().getPaymentOrderId()).isEqualTo(paymentOrderId);
        assertThat(statusResponse.getBody().getStatus()).isEqualTo("PENDING");
        assertThat(statusResponse.getBody().getLastUpdate()).isNotNull();
    }

    @Test
    @DisplayName("Should return 404 when payment order not found")
    void testGetPaymentOrderNotFound() {
        String nonExistentId = UUID.randomUUID().toString();

        ResponseEntity<String> response = restTemplate.getForEntity(
                "/payment-orders/{id}",
                String.class,
                nonExistentId);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("Should return 404 when payment order status not found")
    void testGetPaymentOrderStatusNotFound() {
        String nonExistentId = UUID.randomUUID().toString();

        ResponseEntity<String> response = restTemplate.getForEntity(
                "/payment-orders/{id}/status",
                String.class,
                nonExistentId);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("Should return 400 for invalid request body")
    void testSubmitPaymentOrderInvalidRequest() {
        SubmitPaymentOrderRequestDTO invalidRequest = new SubmitPaymentOrderRequestDTO();

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/payment-orders",
                invalidRequest,
                String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    @DisplayName("Should handle multiple payment orders independently")
    void testMultiplePaymentOrders() {
        String externalRef1 = "REF-" + UUID.randomUUID();
        String externalRef2 = "REF-" + UUID.randomUUID();

        SubmitPaymentOrderRequestDTO request1 = createValidRequest(externalRef1);
        SubmitPaymentOrderRequestDTO request2 = createValidRequest(externalRef2);

        ResponseEntity<SubmitPaymentOrderResponseDTO> response1 = restTemplate.postForEntity(
                "/payment-orders",
                request1,
                SubmitPaymentOrderResponseDTO.class);

        ResponseEntity<SubmitPaymentOrderResponseDTO> response2 = restTemplate.postForEntity(
                "/payment-orders",
                request2,
                SubmitPaymentOrderResponseDTO.class);

        assertThat(response1.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response2.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response1.getBody().getId()).isNotEqualTo(response2.getBody().getId());
    }

    @Test
    @DisplayName("Should validate IBAN format")
    void testInvalidIbanValidation() {
        SubmitPaymentOrderRequestDTO request = SubmitPaymentOrderRequestDTO.builder()
                .externalReference("REF-001")
                .debtorAccount(new AccountDTO(""))  // Invalid empty IBAN
                .creditorAccount(new AccountDTO("ES9121000418450200051333"))
                .instructedAmount(new InstructedAmountDTO(new BigDecimal("150.50"), "EUR"))
                .requestedExecutionDate(LocalDate.of(2026, 3, 1))
                .build();

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/payment-orders",
                request,
                String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    @DisplayName("Should validate currency format")
    void testInvalidCurrencyValidation() {
        SubmitPaymentOrderRequestDTO request = SubmitPaymentOrderRequestDTO.builder()
                .externalReference("REF-001")
                .debtorAccount(new AccountDTO("ES9121000418450200051332"))
                .creditorAccount(new AccountDTO("ES9121000418450200051333"))
                .instructedAmount(new InstructedAmountDTO(new BigDecimal("150.50"), "EUROS"))  // Invalid
                .requestedExecutionDate(LocalDate.of(2026, 3, 1))
                .build();

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/payment-orders",
                request,
                String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    @DisplayName("Should validate amount is positive")
    void testNegativeAmountValidation() {
        SubmitPaymentOrderRequestDTO request = SubmitPaymentOrderRequestDTO.builder()
                .externalReference("REF-001")
                .debtorAccount(new AccountDTO("ES9121000418450200051332"))
                .creditorAccount(new AccountDTO("ES9121000418450200051333"))
                .instructedAmount(new InstructedAmountDTO(new BigDecimal("-150.50"), "EUR"))
                .requestedExecutionDate(LocalDate.of(2026, 3, 1))
                .build();

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/payment-orders",
                request,
                String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
