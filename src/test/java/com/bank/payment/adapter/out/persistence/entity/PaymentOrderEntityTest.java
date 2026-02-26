package com.bank.payment.adapter.out.persistence.entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

/**
 * Unit tests for PaymentOrderEntity.
 * Tests Lombok-generated getters, setters, and builders.
 */
@DisplayName("PaymentOrderEntity Tests")
class PaymentOrderEntityTest {

    private static final String PAYMENT_ORDER_ID = "PO123456789";
    private static final String EXTERNAL_ID = "EXT123456";
    private static final String DEBTOR_IBAN = "ES9121000418450200051332";
    private static final String CREDITOR_IBAN = "ES9121000418450200051333";
    private static final BigDecimal AMOUNT = BigDecimal.valueOf(100.50);
    private static final String CURRENCY = "EUR";
    private static final String REMITTANCE_INFO = "Invoice #123";
    private static final String STATUS = "PENDING";
    private static final LocalDate REQUESTED_EXECUTION_DATE = LocalDate.now().plusDays(1);
    private static final LocalDateTime CREATED_AT = LocalDateTime.now();
    private static final LocalDateTime LAST_UPDATE = LocalDateTime.now();

    @Test
    @DisplayName("Should create PaymentOrderEntity using builder")
    void shouldCreateEntityUsingBuilder() {
        PaymentOrderEntity entity = PaymentOrderEntity.builder()
                .paymentOrderId(PAYMENT_ORDER_ID)
                .externalId(EXTERNAL_ID)
                .debtorIban(DEBTOR_IBAN)
                .creditorIban(CREDITOR_IBAN)
                .amount(AMOUNT)
                .currency(CURRENCY)
                .remittanceInfo(REMITTANCE_INFO)
                .status(STATUS)
                .requestedExecutionDate(REQUESTED_EXECUTION_DATE)
                .createdAt(CREATED_AT)
                .lastUpdate(LAST_UPDATE)
                .build();

        assertThat(entity)
                .isNotNull()
                .extracting(
                        PaymentOrderEntity::getPaymentOrderId,
                        PaymentOrderEntity::getExternalId,
                        PaymentOrderEntity::getDebtorIban,
                        PaymentOrderEntity::getCreditorIban,
                        PaymentOrderEntity::getAmount,
                        PaymentOrderEntity::getCurrency,
                        PaymentOrderEntity::getRemittanceInfo,
                        PaymentOrderEntity::getStatus,
                        PaymentOrderEntity::getRequestedExecutionDate,
                        PaymentOrderEntity::getCreatedAt,
                        PaymentOrderEntity::getLastUpdate
                )
                .containsExactly(
                        PAYMENT_ORDER_ID,
                        EXTERNAL_ID,
                        DEBTOR_IBAN,
                        CREDITOR_IBAN,
                        AMOUNT,
                        CURRENCY,
                        REMITTANCE_INFO,
                        STATUS,
                        REQUESTED_EXECUTION_DATE,
                        CREATED_AT,
                        LAST_UPDATE
                );
    }

    @Test
    @DisplayName("Should create empty PaymentOrderEntity using no-arg constructor")
    void shouldCreateEmptyEntity() {
        PaymentOrderEntity entity = new PaymentOrderEntity();

        assertThat(entity)
                .isNotNull()
                .satisfies(e -> assertThat(e.getPaymentOrderId()).isNull())
                .satisfies(e -> assertThat(e.getExternalId()).isNull())
                .satisfies(e -> assertThat(e.getDebtorIban()).isNull());
    }

    @Test
    @DisplayName("Should create PaymentOrderEntity using all-arg constructor")
    void shouldCreateEntityUsingAllArgConstructor() {
        PaymentOrderEntity entity = new PaymentOrderEntity(
                PAYMENT_ORDER_ID,
                EXTERNAL_ID,
                DEBTOR_IBAN,
                CREDITOR_IBAN,
                AMOUNT,
                CURRENCY,
                REMITTANCE_INFO,
                REQUESTED_EXECUTION_DATE,
                STATUS,
                LAST_UPDATE,
                CREATED_AT
        );

        assertThat(entity.getPaymentOrderId()).isEqualTo(PAYMENT_ORDER_ID);
        assertThat(entity.getExternalId()).isEqualTo(EXTERNAL_ID);
        assertThat(entity.getDebtorIban()).isEqualTo(DEBTOR_IBAN);
        assertThat(entity.getCreditorIban()).isEqualTo(CREDITOR_IBAN);
        assertThat(entity.getAmount()).isEqualTo(AMOUNT);
        assertThat(entity.getCurrency()).isEqualTo(CURRENCY);
        assertThat(entity.getRemittanceInfo()).isEqualTo(REMITTANCE_INFO);
        assertThat(entity.getStatus()).isEqualTo(STATUS);
    }

    @Test
    @DisplayName("Should set PaymentOrderId using setter")
    void shouldSetPaymentOrderId() {
        PaymentOrderEntity entity = new PaymentOrderEntity();
        entity.setPaymentOrderId(PAYMENT_ORDER_ID);

        assertThat(entity.getPaymentOrderId()).isEqualTo(PAYMENT_ORDER_ID);
    }

    @Test
    @DisplayName("Should set ExternalId using setter")
    void shouldSetExternalId() {
        PaymentOrderEntity entity = new PaymentOrderEntity();
        entity.setExternalId(EXTERNAL_ID);

        assertThat(entity.getExternalId()).isEqualTo(EXTERNAL_ID);
    }

    @Test
    @DisplayName("Should set DebtorIban using setter")
    void shouldSetDebtorIban() {
        PaymentOrderEntity entity = new PaymentOrderEntity();
        entity.setDebtorIban(DEBTOR_IBAN);

        assertThat(entity.getDebtorIban()).isEqualTo(DEBTOR_IBAN);
    }

    @Test
    @DisplayName("Should set CreditorIban using setter")
    void shouldSetCreditorIban() {
        PaymentOrderEntity entity = new PaymentOrderEntity();
        entity.setCreditorIban(CREDITOR_IBAN);

        assertThat(entity.getCreditorIban()).isEqualTo(CREDITOR_IBAN);
    }

    @Test
    @DisplayName("Should set Amount using setter")
    void shouldSetAmount() {
        PaymentOrderEntity entity = new PaymentOrderEntity();
        entity.setAmount(AMOUNT);

        assertThat(entity.getAmount()).isEqualTo(AMOUNT);
    }

    @Test
    @DisplayName("Should set Currency using setter")
    void shouldSetCurrency() {
        PaymentOrderEntity entity = new PaymentOrderEntity();
        entity.setCurrency(CURRENCY);

        assertThat(entity.getCurrency()).isEqualTo(CURRENCY);
    }

    @Test
    @DisplayName("Should set RemittanceInfo using setter")
    void shouldSetRemittanceInfo() {
        PaymentOrderEntity entity = new PaymentOrderEntity();
        entity.setRemittanceInfo(REMITTANCE_INFO);

        assertThat(entity.getRemittanceInfo()).isEqualTo(REMITTANCE_INFO);
    }

    @Test
    @DisplayName("Should set RequestedExecutionDate using setter")
    void shouldSetRequestedExecutionDate() {
        PaymentOrderEntity entity = new PaymentOrderEntity();
        entity.setRequestedExecutionDate(REQUESTED_EXECUTION_DATE);

        assertThat(entity.getRequestedExecutionDate()).isEqualTo(REQUESTED_EXECUTION_DATE);
    }

    @Test
    @DisplayName("Should set Status using setter")
    void shouldSetStatus() {
        PaymentOrderEntity entity = new PaymentOrderEntity();
        entity.setStatus(STATUS);

        assertThat(entity.getStatus()).isEqualTo(STATUS);
    }

    @Test
    @DisplayName("Should set LastUpdate using setter")
    void shouldSetLastUpdate() {
        PaymentOrderEntity entity = new PaymentOrderEntity();
        entity.setLastUpdate(LAST_UPDATE);

        assertThat(entity.getLastUpdate()).isEqualTo(LAST_UPDATE);
    }

    @Test
    @DisplayName("Should set CreatedAt using setter")
    void shouldSetCreatedAt() {
        PaymentOrderEntity entity = new PaymentOrderEntity();
        entity.setCreatedAt(CREATED_AT);

        assertThat(entity.getCreatedAt()).isEqualTo(CREATED_AT);
    }

    @Test
    @DisplayName("Should have equals method working correctly")
    void shouldHaveEqualsWorking() {
        PaymentOrderEntity entity1 = new PaymentOrderEntity();
        entity1.setPaymentOrderId(PAYMENT_ORDER_ID);
        entity1.setExternalId(EXTERNAL_ID);

        PaymentOrderEntity entity2 = new PaymentOrderEntity();
        entity2.setPaymentOrderId(PAYMENT_ORDER_ID);
        entity2.setExternalId(EXTERNAL_ID);

        assertThat(entity1).isEqualTo(entity2);
    }

    @Test
    @DisplayName("Should have different objects when values differ")
    void shouldHaveDifferentObjectsWhenValuesDiffer() {
        PaymentOrderEntity entity1 = new PaymentOrderEntity();
        entity1.setPaymentOrderId(PAYMENT_ORDER_ID);

        PaymentOrderEntity entity2 = new PaymentOrderEntity();
        entity2.setPaymentOrderId("DIFFERENT_ID");

        assertThat(entity1).isNotEqualTo(entity2);
    }

    @Test
    @DisplayName("Should have toString method")
    void shouldHaveToString() {
        PaymentOrderEntity entity = PaymentOrderEntity.builder()
                .paymentOrderId(PAYMENT_ORDER_ID)
                .externalId(EXTERNAL_ID)
                .build();

        assertThat(entity.toString())
                .contains(PAYMENT_ORDER_ID)
                .contains(EXTERNAL_ID);
    }

    @Test
    @DisplayName("Should have consistent hashCode for equal objects")
    void shouldHaveConsistentHashCode() {
        PaymentOrderEntity entity1 = new PaymentOrderEntity();
        entity1.setPaymentOrderId(PAYMENT_ORDER_ID);

        PaymentOrderEntity entity2 = new PaymentOrderEntity();
        entity2.setPaymentOrderId(PAYMENT_ORDER_ID);

        assertThat(entity1.hashCode()).isEqualTo(entity2.hashCode());
    }

    @Test
    @DisplayName("Should handle null values in builder")
    void shouldHandleNullValuesInBuilder() {
        PaymentOrderEntity entity = PaymentOrderEntity.builder()
                .paymentOrderId(PAYMENT_ORDER_ID)
                .remittanceInfo(null)
                .lastUpdate(null)
                .build();

        assertThat(entity.getPaymentOrderId()).isEqualTo(PAYMENT_ORDER_ID);
        assertThat(entity.getRemittanceInfo()).isNull();
        assertThat(entity.getLastUpdate()).isNull();
    }

    @Test
    @DisplayName("Should support builder partial initialization")
    void shouldSupportBuilderPartialInitialization() {
        PaymentOrderEntity entity = PaymentOrderEntity.builder()
                .paymentOrderId(PAYMENT_ORDER_ID)
                .externalId(EXTERNAL_ID)
                .build();

        assertThat(entity.getPaymentOrderId()).isEqualTo(PAYMENT_ORDER_ID);
        assertThat(entity.getExternalId()).isEqualTo(EXTERNAL_ID);
        assertThat(entity.getDebtorIban()).isNull();
        assertThat(entity.getAmount()).isNull();
    }

    @Test
    @DisplayName("Should handle large amounts correctly")
    void shouldHandleLargeAmounts() {
        BigDecimal largeAmount = BigDecimal.valueOf(999999999.99);
        PaymentOrderEntity entity = new PaymentOrderEntity();
        entity.setAmount(largeAmount);

        assertThat(entity.getAmount()).isEqualTo(largeAmount);
    }

    @Test
    @DisplayName("Should handle zero amount")
    void shouldHandleZeroAmount() {
        BigDecimal zeroAmount = BigDecimal.ZERO;
        PaymentOrderEntity entity = new PaymentOrderEntity();
        entity.setAmount(zeroAmount);

        assertThat(entity.getAmount()).isEqualTo(zeroAmount);
    }

    @Test
    @DisplayName("Should handle various ISO IBAN formats")
    void shouldHandleVariousIbanFormats() {
        PaymentOrderEntity entity = new PaymentOrderEntity();

        entity.setDebtorIban("DE89370400440532013000");
        assertThat(entity.getDebtorIban()).isEqualTo("DE89370400440532013000");

        entity.setCreditorIban("FR1420041010050500013M02606");
        assertThat(entity.getCreditorIban()).isEqualTo("FR1420041010050500013M02606");
    }

    @Test
    @DisplayName("Should handle different currency codes")
    void shouldHandleDifferentCurrencyCodes() {
        PaymentOrderEntity entity = new PaymentOrderEntity();

        entity.setCurrency("EUR");
        assertThat(entity.getCurrency()).isEqualTo("EUR");

        entity.setCurrency("USD");
        assertThat(entity.getCurrency()).isEqualTo("USD");

        entity.setCurrency("GBP");
        assertThat(entity.getCurrency()).isEqualTo("GBP");
    }

    @Test
    @DisplayName("Should handle status updates")
    void shouldHandleStatusUpdates() {
        PaymentOrderEntity entity = new PaymentOrderEntity();

        entity.setStatus("PENDING");
        assertThat(entity.getStatus()).isEqualTo("PENDING");

        entity.setStatus("CONFIRMED");
        assertThat(entity.getStatus()).isEqualTo("CONFIRMED");

        entity.setStatus("FAILED");
        assertThat(entity.getStatus()).isEqualTo("FAILED");
    }

    @Test
    @DisplayName("Should handle timestamp updates")
    void shouldHandleTimestampUpdates() {
        PaymentOrderEntity entity = new PaymentOrderEntity();
        LocalDateTime now = LocalDateTime.now();

        entity.setCreatedAt(now);
        entity.setLastUpdate(now.plusHours(1));

        assertThat(entity.getCreatedAt()).isEqualTo(now);
        assertThat(entity.getLastUpdate()).isEqualTo(now.plusHours(1));
    }
}
