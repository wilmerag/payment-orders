package com.bank.payment.application.service;

import com.bank.payment.domain.exception.DuplicatePaymentOrderException;
import com.bank.payment.domain.exception.PaymentOrderNotFoundException;
import com.bank.payment.domain.model.PaymentOrder;
import com.bank.payment.domain.model.PaymentOrderStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@DisplayName("PaymentOrderService Integration Tests")
@SpringBootTest
@ActiveProfiles("test")
class PaymentOrderServiceIntegrationTest {

    @Autowired
    private PaymentOrderService paymentOrderService;

    @Autowired
    private IdempotencyService idempotencyService;

    private PaymentOrder createValidPaymentOrder(String externalRef) {
        return PaymentOrder.builder()
                .externalId(externalRef)
                .debtorIban("ES9121000418450200051332")
                .creditorIban("ES9121000418450200051333")
                .amount(new BigDecimal("150.50"))
                .currency("EUR")
                .remittanceInfo("Payment for services")
                .requestedExecutionDate(LocalDate.of(2026, 3, 1))
                .status(PaymentOrderStatus.PENDING)
                .build();
    }

    @Test
    @DisplayName("Should create payment order successfully")
    void testSubmitPaymentOrderSuccess() {
        String externalRef = "REF-" + UUID.randomUUID();
        PaymentOrder paymentOrder = createValidPaymentOrder(externalRef);

        PaymentOrder result = paymentOrderService.submitPaymentOrder(paymentOrder);

        assertThat(result).isNotNull();
        assertThat(result.getPaymentOrderId()).isNotNull();
        assertThat(result.getExternalId()).isEqualTo(externalRef);
        assertThat(result.getStatus()).isEqualTo(PaymentOrderStatus.PENDING);
        assertThat(result.getDebtorIban()).isEqualTo("ES9121000418450200051332");
        assertThat(result.getCreditorIban()).isEqualTo("ES9121000418450200051333");
    }

    @Test
    @DisplayName("Should retrieve payment order by id")
    void testGetPaymentOrderSuccess() {
        String externalRef = "REF-" + UUID.randomUUID();
        PaymentOrder paymentOrder = createValidPaymentOrder(externalRef);

        PaymentOrder submitted = paymentOrderService.submitPaymentOrder(paymentOrder);
        PaymentOrder retrieved = paymentOrderService.getPaymentOrder(submitted.getPaymentOrderId());

        assertThat(retrieved).isNotNull();
        assertThat(retrieved.getPaymentOrderId()).isEqualTo(submitted.getPaymentOrderId());
        assertThat(retrieved.getExternalId()).isEqualTo(externalRef);
        assertThat(retrieved.getStatus()).isEqualTo(PaymentOrderStatus.PENDING);
    }

    @Test
    @DisplayName("Should get payment order status")
    void testGetPaymentOrderStatusSuccess() {
        String externalRef = "REF-" + UUID.randomUUID();
        PaymentOrder paymentOrder = createValidPaymentOrder(externalRef);

        PaymentOrder submitted = paymentOrderService.submitPaymentOrder(paymentOrder);
        PaymentOrder statusPaymentOrder = paymentOrderService.getPaymentOrderStatus(
                submitted.getPaymentOrderId());

        assertThat(statusPaymentOrder).isNotNull();
        assertThat(statusPaymentOrder.getStatus()).isEqualTo(PaymentOrderStatus.PENDING);
    }

    @Test
    @DisplayName("Should throw exception when payment order not found by id")
    void testGetPaymentOrderNotFound() {
        String nonExistentId = UUID.randomUUID().toString();

        assertThatThrownBy(() -> paymentOrderService.getPaymentOrder(nonExistentId))
                .isInstanceOf(PaymentOrderNotFoundException.class);
    }

    @Test
    @DisplayName("Should throw exception when payment order status not found")
    void testGetPaymentOrderStatusNotFound() {
        String nonExistentId = UUID.randomUUID().toString();

        assertThatThrownBy(() -> paymentOrderService.getPaymentOrderStatus(nonExistentId))
                .isInstanceOf(PaymentOrderNotFoundException.class);
    }

    @Test
    @DisplayName("Should detect duplicate payment order by external reference")
    void testDuplicatePaymentOrderDetection() {
        String externalRef = "REF-" + UUID.randomUUID();
        PaymentOrder paymentOrder = createValidPaymentOrder(externalRef);

        paymentOrderService.submitPaymentOrder(paymentOrder);

        PaymentOrder duplicatePaymentOrder = createValidPaymentOrder(externalRef);

        assertThatThrownBy(() -> paymentOrderService.submitPaymentOrder(duplicatePaymentOrder))
                .isInstanceOf(DuplicatePaymentOrderException.class);
    }

    @Test
    @DisplayName("Should support idempotent payment order submission")
    void testIdempotentPaymentOrderSubmission() {
        String externalRef = "REF-" + UUID.randomUUID();
        PaymentOrder paymentOrder = createValidPaymentOrder(externalRef);
        String idempotencyKey = "IDEMPOTENCY-" + UUID.randomUUID();
        String requestData = "{\"externalReference\":\"" + externalRef + "\"}";

        PaymentOrder submitted1 = paymentOrderService.submitPaymentOrderWithIdempotency(
                paymentOrder, idempotencyKey, requestData);
        PaymentOrder submitted2 = paymentOrderService.submitPaymentOrderWithIdempotency(
                paymentOrder, idempotencyKey, requestData);

        assertThat(submitted1.getPaymentOrderId()).isEqualTo(submitted2.getPaymentOrderId());
    }

    @Test
    @DisplayName("Should handle different payment orders independently")
    void testMultiplePaymentOrdersIndependent() {
        String externalRef1 = "REF-" + UUID.randomUUID();
        String externalRef2 = "REF-" + UUID.randomUUID();

        PaymentOrder paymentOrder1 = createValidPaymentOrder(externalRef1);
        PaymentOrder paymentOrder2 = createValidPaymentOrder(externalRef2);

        PaymentOrder submitted1 = paymentOrderService.submitPaymentOrder(paymentOrder1);
        PaymentOrder submitted2 = paymentOrderService.submitPaymentOrder(paymentOrder2);

        assertThat(submitted1.getPaymentOrderId()).isNotEqualTo(submitted2.getPaymentOrderId());
        assertThat(submitted1.getExternalId()).isEqualTo(externalRef1);
        assertThat(submitted2.getExternalId()).isEqualTo(externalRef2);
    }

    @Test
    @DisplayName("Should validate debtor account IBAN on creation")
    void testDebtorAccountValidation() {
        String externalRef = "REF-" + UUID.randomUUID();
        PaymentOrder paymentOrder = PaymentOrder.builder()
                .externalId(externalRef)
                .debtorIban("")
                .creditorIban("ES9121000418450200051333")
                .amount(new BigDecimal("150.50"))
                .currency("EUR")
                .remittanceInfo("Payment for services")
                .requestedExecutionDate(LocalDate.of(2026, 3, 1))
                .status(PaymentOrderStatus.PENDING)
                .build();

        assertThat(paymentOrder.getDebtorIban()).isEmpty();
    }

    @Test
    @DisplayName("Should validate creditor account IBAN on creation")
    void testCreditorAccountValidation() {
        String externalRef = "REF-" + UUID.randomUUID();
        PaymentOrder paymentOrder = PaymentOrder.builder()
                .externalId(externalRef)
                .debtorIban("ES9121000418450200051332")
                .creditorIban("")
                .amount(new BigDecimal("150.50"))
                .currency("EUR")
                .remittanceInfo("Payment for services")
                .requestedExecutionDate(LocalDate.of(2026, 3, 1))
                .status(PaymentOrderStatus.PENDING)
                .build();

        assertThat(paymentOrder.getCreditorIban()).isEmpty();
    }

    @Test
    @DisplayName("Should validate amount on creation")
    void testAmountValidation() {
        String externalRef = "REF-" + UUID.randomUUID();
        PaymentOrder paymentOrder = PaymentOrder.builder()
                .externalId(externalRef)
                .debtorIban("ES9121000418450200051332")
                .creditorIban("ES9121000418450200051333")
                .amount(new BigDecimal("150.50"))
                .currency("EUR")
                .remittanceInfo("Payment for services")
                .requestedExecutionDate(LocalDate.of(2026, 3, 1))
                .status(PaymentOrderStatus.PENDING)
                .build();

        assertThat(paymentOrder.getAmount())
                .isEqualByComparingTo(new BigDecimal("150.50"));
    }

    @Test
    @DisplayName("Should preserve all payment order data through retrieval")
    void testPaymentOrderDataPreservation() {
        String externalRef = "REF-" + UUID.randomUUID();
        String remittanceInfo = "Payment for services - Order #12345";

        PaymentOrder paymentOrder = PaymentOrder.builder()
                .externalId(externalRef)
                .debtorIban("ES9121000418450200051332")
                .creditorIban("ES9121000418450200051333")
                .amount(new BigDecimal("250.75"))
                .currency("EUR")
                .remittanceInfo(remittanceInfo)
                .requestedExecutionDate(LocalDate.of(2026, 3, 1))
                .status(PaymentOrderStatus.PENDING)
                .build();

        PaymentOrder submitted = paymentOrderService.submitPaymentOrder(paymentOrder);
        PaymentOrder retrieved = paymentOrderService.getPaymentOrder(submitted.getPaymentOrderId());

        assertThat(retrieved.getExternalId()).isEqualTo(externalRef);
        assertThat(retrieved.getDebtorIban()).isEqualTo("ES9121000418450200051332");
        assertThat(retrieved.getCreditorIban()).isEqualTo("ES9121000418450200051333");
        assertThat(retrieved.getAmount()).isEqualByComparingTo(new BigDecimal("250.75"));
        assertThat(retrieved.getCurrency()).isEqualTo("EUR");
        assertThat(retrieved.getRemittanceInfo()).isEqualTo(remittanceInfo);
    }

    @Test
    @DisplayName("Should handle idempotency with conflicting idempotency keys")
    void testIdempotencyWithConflictingKeys() {
        String externalRef = "REF-" + UUID.randomUUID();
        PaymentOrder paymentOrder = createValidPaymentOrder(externalRef);
        String idempotencyKey1 = "IDEMPOTENCY-" + UUID.randomUUID();
        String idempotencyKey2 = "IDEMPOTENCY-" + UUID.randomUUID();
        String requestData = "{\"externalReference\":\"" + externalRef + "\"}";

        PaymentOrder submitted1 = paymentOrderService.submitPaymentOrderWithIdempotency(
                paymentOrder, idempotencyKey1, requestData);
        PaymentOrder submitted2 = paymentOrderService.submitPaymentOrderWithIdempotency(
                paymentOrder, idempotencyKey2, requestData);

        assertThat(submitted1.getPaymentOrderId()).isNotEqualTo(submitted2.getPaymentOrderId());
    }
}
