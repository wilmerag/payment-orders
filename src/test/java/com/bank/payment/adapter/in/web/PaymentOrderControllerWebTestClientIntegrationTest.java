package com.bank.payment.adapter.in.web;

import com.bank.payment.adapter.in.web.dto.AccountDTO;
import com.bank.payment.adapter.in.web.dto.GetPaymentOrderResponseDTO;
import com.bank.payment.adapter.in.web.dto.GetPaymentOrderStatusResponseDTO;
import com.bank.payment.adapter.in.web.dto.InstructedAmountDTO;
import com.bank.payment.adapter.in.web.dto.SubmitPaymentOrderRequestDTO;
import com.bank.payment.adapter.in.web.dto.SubmitPaymentOrderResponseDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.EntityExchangeResult;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("PaymentOrderController WebTestClient Integration Tests")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@ActiveProfiles("test")
class PaymentOrderControllerWebTestClientIntegrationTest {

    private static final String BASE_PATH = "/payment-initiation/payment-orders";

    @Autowired
    private WebTestClient webTestClient;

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
        String idempotencyKey = "IDEMPOTENCY-" + UUID.randomUUID();
        SubmitPaymentOrderRequestDTO request = createValidRequest(externalRef);

        EntityExchangeResult<SubmitPaymentOrderResponseDTO> result = webTestClient.post()
                .uri(BASE_PATH)
                .header("Idempotency-Key", idempotencyKey)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(SubmitPaymentOrderResponseDTO.class)
                .returnResult();

        SubmitPaymentOrderResponseDTO response = result.getResponseBody();
        assertThat(response).isNotNull();
        assertThat(response.getId()).isNotBlank();
        assertThat(response.getStatus()).isEqualTo("PENDING");
        assertThat(response.getStatusDate()).isNotNull();
    }

    @Test
    @DisplayName("Should be idempotent for same key and payload")
    void testSubmitPaymentOrderIdempotent() {
        String externalRef = "REF-" + UUID.randomUUID();
        String idempotencyKey = "IDEMPOTENCY-" + UUID.randomUUID();
        SubmitPaymentOrderRequestDTO request = createValidRequest(externalRef);

        SubmitPaymentOrderResponseDTO response1 = webTestClient.post()
                .uri(BASE_PATH)
                .header("Idempotency-Key", idempotencyKey)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(SubmitPaymentOrderResponseDTO.class)
                .returnResult()
                .getResponseBody();

        SubmitPaymentOrderResponseDTO response2 = webTestClient.post()
                .uri(BASE_PATH)
                .header("Idempotency-Key", idempotencyKey)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(SubmitPaymentOrderResponseDTO.class)
                .returnResult()
                .getResponseBody();

        assertThat(response1).isNotNull();
        assertThat(response2).isNotNull();
        assertThat(response1.getId()).isEqualTo(response2.getId());
    }

    @Test
    @DisplayName("Should return 422 for idempotency conflict")
    void testSubmitPaymentOrderIdempotencyConflict() {
        String idempotencyKey = "IDEMPOTENCY-" + UUID.randomUUID();
        SubmitPaymentOrderRequestDTO request1 = createValidRequest("REF-" + UUID.randomUUID());
        SubmitPaymentOrderRequestDTO request2 = createValidRequest("REF-" + UUID.randomUUID());

        webTestClient.post()
                .uri(BASE_PATH)
                .header("Idempotency-Key", idempotencyKey)
                .bodyValue(request1)
                .exchange()
                .expectStatus().isCreated();

        webTestClient.post()
                .uri(BASE_PATH)
                .header("Idempotency-Key", idempotencyKey)
                .bodyValue(request2)
                .exchange()
                .expectStatus().isEqualTo(422);
    }

    @Test
    @DisplayName("Should retrieve payment order by id")
    void testGetPaymentOrderSuccess() {
        String externalRef = "REF-" + UUID.randomUUID();
        String idempotencyKey = "IDEMPOTENCY-" + UUID.randomUUID();
        SubmitPaymentOrderRequestDTO request = createValidRequest(externalRef);

        SubmitPaymentOrderResponseDTO created = webTestClient.post()
                .uri(BASE_PATH)
                .header("Idempotency-Key", idempotencyKey)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(SubmitPaymentOrderResponseDTO.class)
                .returnResult()
                .getResponseBody();

        assertThat(created).isNotNull();

        GetPaymentOrderResponseDTO fetched = webTestClient.get()
                .uri(BASE_PATH + "/{id}", created.getId())
                .exchange()
                .expectStatus().isOk()
                .expectBody(GetPaymentOrderResponseDTO.class)
                .returnResult()
                .getResponseBody();

        assertThat(fetched).isNotNull();
        assertThat(fetched.getId()).isEqualTo(created.getId());
        assertThat(fetched.getDebtorAccount().getIban()).isEqualTo("ES9121000418450200051332");
        assertThat(fetched.getCreditorAccount().getIban()).isEqualTo("ES9121000418450200051333");
        assertThat(fetched.getInstructedAmount().getAmount()).isEqualByComparingTo(new BigDecimal("150.50"));
    }

    @Test
    @DisplayName("Should retrieve payment order status")
    void testGetPaymentOrderStatusSuccess() {
        String externalRef = "REF-" + UUID.randomUUID();
        String idempotencyKey = "IDEMPOTENCY-" + UUID.randomUUID();
        SubmitPaymentOrderRequestDTO request = createValidRequest(externalRef);

        SubmitPaymentOrderResponseDTO created = webTestClient.post()
                .uri(BASE_PATH)
                .header("Idempotency-Key", idempotencyKey)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(SubmitPaymentOrderResponseDTO.class)
                .returnResult()
                .getResponseBody();

        assertThat(created).isNotNull();

        GetPaymentOrderStatusResponseDTO status = webTestClient.get()
                .uri(BASE_PATH + "/{id}/status", created.getId())
                .exchange()
                .expectStatus().isOk()
                .expectBody(GetPaymentOrderStatusResponseDTO.class)
                .returnResult()
                .getResponseBody();

        assertThat(status).isNotNull();
        assertThat(status.getPaymentOrderId()).isEqualTo(created.getId());
        assertThat(status.getStatus()).isEqualTo("PENDING");
        assertThat(status.getLastUpdate()).isNotNull();
    }

    @Test
    @DisplayName("Should return 400 for invalid idempotency key")
    void testInvalidIdempotencyKey() {
        SubmitPaymentOrderRequestDTO request = createValidRequest("REF-" + UUID.randomUUID());

        webTestClient.post()
                .uri(BASE_PATH)
                .header("Idempotency-Key", "INVALID KEY")
                .bodyValue(request)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    @DisplayName("Should return 400 for invalid request body")
    void testInvalidRequestBody() {
        SubmitPaymentOrderRequestDTO request = new SubmitPaymentOrderRequestDTO();

        webTestClient.post()
                .uri(BASE_PATH)
                .header("Idempotency-Key", "IDEMPOTENCY-" + UUID.randomUUID())
                .bodyValue(request)
                .exchange()
                .expectStatus().isBadRequest();
    }
}
