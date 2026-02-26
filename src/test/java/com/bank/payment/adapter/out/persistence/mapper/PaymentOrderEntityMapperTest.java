package com.bank.payment.adapter.out.persistence.mapper;

import com.bank.payment.adapter.out.persistence.entity.PaymentOrderEntity;
import com.bank.payment.domain.model.PaymentOrder;
import com.bank.payment.domain.model.PaymentOrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

/**
 * Unit tests for PaymentOrderEntityMapper.
 * Tests bidirectional conversion between domain model and persistence entity.
 */
@DisplayName("PaymentOrderEntityMapper Tests")
class PaymentOrderEntityMapperTest {

    private PaymentOrderEntityMapper mapper;

    private static final String PAYMENT_ORDER_ID = "PO123456789";
    private static final String EXTERNAL_ID = "EXT123456";
    private static final String DEBTOR_IBAN = "ES9121000418450200051332";
    private static final String CREDITOR_IBAN = "ES9121000418450200051333";
    private static final BigDecimal AMOUNT = BigDecimal.valueOf(100.50);
    private static final String CURRENCY = "EUR";
    private static final String REMITTANCE_INFO = "Invoice #123";
    private static final PaymentOrderStatus STATUS = PaymentOrderStatus.PENDING;
    private static final LocalDate REQUESTED_EXECUTION_DATE = LocalDate.now().plusDays(1);
    private static final LocalDateTime CREATED_AT = LocalDateTime.now();
    private static final LocalDateTime LAST_UPDATE = LocalDateTime.now();

    @BeforeEach
    void setUp() {
        mapper = new PaymentOrderEntityMapper();
    }

    @Test
    @DisplayName("Should convert PaymentOrder domain model to PaymentOrderEntity")
    void shouldConvertDomainToEntity() {
        PaymentOrder domain = PaymentOrder.builder()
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

        PaymentOrderEntity entity = mapper.toEntity(domain);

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
                        STATUS.name(),
                        REQUESTED_EXECUTION_DATE,
                        CREATED_AT,
                        LAST_UPDATE
                );
    }

    @Test
    @DisplayName("Should convert PaymentOrderEntity to PaymentOrder domain model")
    void shouldConvertEntityToDomain() {
        PaymentOrderEntity entity = PaymentOrderEntity.builder()
                .paymentOrderId(PAYMENT_ORDER_ID)
                .externalId(EXTERNAL_ID)
                .debtorIban(DEBTOR_IBAN)
                .creditorIban(CREDITOR_IBAN)
                .amount(AMOUNT)
                .currency(CURRENCY)
                .remittanceInfo(REMITTANCE_INFO)
                .status(STATUS.name())
                .requestedExecutionDate(REQUESTED_EXECUTION_DATE)
                .createdAt(CREATED_AT)
                .lastUpdate(LAST_UPDATE)
                .build();

        PaymentOrder domain = mapper.toDomain(entity);

        assertThat(domain)
                .isNotNull()
                .extracting(
                        PaymentOrder::getPaymentOrderId,
                        PaymentOrder::getExternalId,
                        PaymentOrder::getDebtorIban,
                        PaymentOrder::getCreditorIban,
                        PaymentOrder::getAmount,
                        PaymentOrder::getCurrency,
                        PaymentOrder::getRemittanceInfo,
                        PaymentOrder::getStatus,
                        PaymentOrder::getRequestedExecutionDate,
                        PaymentOrder::getCreatedAt,
                        PaymentOrder::getLastUpdate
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
    @DisplayName("Should handle null PaymentOrder in toEntity")
    void shouldHandleNullPaymentOrderInToEntity() {
        PaymentOrderEntity entity = mapper.toEntity(null);

        assertThat(entity).isNull();
    }

    @Test
    @DisplayName("Should handle null PaymentOrderEntity in toDomain")
    void shouldHandleNullPaymentOrderEntityInToDomain() {
        PaymentOrder domain = mapper.toDomain(null);

        assertThat(domain).isNull();
    }

    @Test
    @DisplayName("Should handle null status in toEntity")
    void shouldHandleNullStatusInToEntity() {
        PaymentOrder domain = PaymentOrder.builder()
                .paymentOrderId(PAYMENT_ORDER_ID)
                .status(null)
                .build();

        PaymentOrderEntity entity = mapper.toEntity(domain);

        assertThat(entity.getStatus()).isNull();
    }

    @Test
    @DisplayName("Should handle null status in toDomain")
    void shouldHandleNullStatusInToDomain() {
        PaymentOrderEntity entity = PaymentOrderEntity.builder()
                .paymentOrderId(PAYMENT_ORDER_ID)
                .status(null)
                .build();

        PaymentOrder domain = mapper.toDomain(entity);

        assertThat(domain.getStatus()).isNull();
    }

    @Test
    @DisplayName("Should handle different status values correctly")
    void shouldHandleDifferentStatusValuesCorrectly() {
        for (PaymentOrderStatus status : PaymentOrderStatus.values()) {
            PaymentOrder domain = PaymentOrder.builder()
                    .paymentOrderId(PAYMENT_ORDER_ID)
                    .status(status)
                    .build();

            PaymentOrderEntity entity = mapper.toEntity(domain);
            PaymentOrder convertedBack = mapper.toDomain(entity);

            assertThat(convertedBack.getStatus()).isEqualTo(status);
        }
    }

    @Test
    @DisplayName("Should preserve all fields in round-trip conversion domain->entity->domain")
    void shouldPreserveAllFieldsInRoundTripDomainToEntity() {
        PaymentOrder originalDomain = PaymentOrder.builder()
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

        PaymentOrderEntity entity = mapper.toEntity(originalDomain);
        PaymentOrder convertedBack = mapper.toDomain(entity);

        assertThat(convertedBack)
                .usingRecursiveComparison()
                .isEqualTo(originalDomain);
    }

    @Test
    @DisplayName("Should preserve all fields in round-trip conversion entity->domain->entity")
    void shouldPreserveAllFieldsInRoundTripEntityToDomain() {
        PaymentOrderEntity originalEntity = PaymentOrderEntity.builder()
                .paymentOrderId(PAYMENT_ORDER_ID)
                .externalId(EXTERNAL_ID)
                .debtorIban(DEBTOR_IBAN)
                .creditorIban(CREDITOR_IBAN)
                .amount(AMOUNT)
                .currency(CURRENCY)
                .remittanceInfo(REMITTANCE_INFO)
                .status(STATUS.name())
                .requestedExecutionDate(REQUESTED_EXECUTION_DATE)
                .createdAt(CREATED_AT)
                .lastUpdate(LAST_UPDATE)
                .build();

        PaymentOrder domain = mapper.toDomain(originalEntity);
        PaymentOrderEntity convertedBack = mapper.toEntity(domain);

        assertThat(convertedBack)
                .usingRecursiveComparison()
                .isEqualTo(originalEntity);
    }

    @Test
    @DisplayName("Should handle payment orders with minimal fields")
    void shouldHandlePaymentOrdersWithMinimalFields() {
        PaymentOrder minimalDomain = PaymentOrder.builder()
                .paymentOrderId(PAYMENT_ORDER_ID)
                .build();

        PaymentOrderEntity entity = mapper.toEntity(minimalDomain);

        assertThat(entity.getPaymentOrderId()).isEqualTo(PAYMENT_ORDER_ID);
        assertThat(entity.getExternalId()).isNull();
        assertThat(entity.getDebtorIban()).isNull();
        assertThat(entity.getAmount()).isNull();
        assertThat(entity.getStatus()).isNull();
    }

    @Test
    @DisplayName("Should handle payment orders with optional fields as null")
    void shouldHandlePaymentOrdersWithOptionalFieldsAsNull() {
        PaymentOrder domainWithNulls = PaymentOrder.builder()
                .paymentOrderId(PAYMENT_ORDER_ID)
                .externalId(EXTERNAL_ID)
                .remittanceInfo(null)
                .lastUpdate(null)
                .build();

        PaymentOrderEntity entity = mapper.toEntity(domainWithNulls);

        assertThat(entity.getPaymentOrderId()).isEqualTo(PAYMENT_ORDER_ID);
        assertThat(entity.getExternalId()).isEqualTo(EXTERNAL_ID);
        assertThat(entity.getRemittanceInfo()).isNull();
        assertThat(entity.getLastUpdate()).isNull();
    }

    @Test
    @DisplayName("Should handle large amounts correctly")
    void shouldHandleLargeAmountsCorrectly() {
        BigDecimal largeAmount = BigDecimal.valueOf(999999999.99);
        PaymentOrder domain = PaymentOrder.builder()
                .paymentOrderId(PAYMENT_ORDER_ID)
                .amount(largeAmount)
                .build();

        PaymentOrderEntity entity = mapper.toEntity(domain);
        PaymentOrder convertedBack = mapper.toDomain(entity);

        assertThat(convertedBack.getAmount()).isEqualTo(largeAmount);
    }

    @Test
    @DisplayName("Should handle zero amount correctly")
    void shouldHandleZeroAmountCorrectly() {
        BigDecimal zeroAmount = BigDecimal.ZERO;
        PaymentOrder domain = PaymentOrder.builder()
                .paymentOrderId(PAYMENT_ORDER_ID)
                .amount(zeroAmount)
                .build();

        PaymentOrderEntity entity = mapper.toEntity(domain);
        PaymentOrder convertedBack = mapper.toDomain(entity);

        assertThat(convertedBack.getAmount()).isEqualTo(zeroAmount);
    }

    @Test
    @DisplayName("Should handle various currency codes")
    void shouldHandleVariousCurrencyCodes() {
        String[] currencies = {"EUR", "USD", "GBP", "JPY", "CHF"};

        for (String currency : currencies) {
            PaymentOrder domain = PaymentOrder.builder()
                    .paymentOrderId(PAYMENT_ORDER_ID)
                    .currency(currency)
                    .build();

            PaymentOrderEntity entity = mapper.toEntity(domain);
            PaymentOrder convertedBack = mapper.toDomain(entity);

            assertThat(convertedBack.getCurrency()).isEqualTo(currency);
        }
    }

    @Test
    @DisplayName("Should handle dates at boundaries")
    void shouldHandleDatesAtBoundaries() {
        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);
        LocalDate inAYear = today.plusYears(1);

        PaymentOrder domain = PaymentOrder.builder()
                .paymentOrderId(PAYMENT_ORDER_ID)
                .requestedExecutionDate(inAYear)
                .build();

        PaymentOrderEntity entity = mapper.toEntity(domain);
        PaymentOrder convertedBack = mapper.toDomain(entity);

        assertThat(convertedBack.getRequestedExecutionDate()).isEqualTo(inAYear);
    }

    @Test
        @DisplayName("Should correctly map PROCESSING status")
        void shouldCorrectlyMapProcessingStatus() {
        PaymentOrder domain = PaymentOrder.builder()
                .paymentOrderId(PAYMENT_ORDER_ID)
                                .status(PaymentOrderStatus.PROCESSING)
                .build();

        PaymentOrderEntity entity = mapper.toEntity(domain);

        assertThat(entity.getStatus()).isEqualTo("PROCESSING");

        PaymentOrder convertedBack = mapper.toDomain(entity);

                assertThat(convertedBack.getStatus()).isEqualTo(PaymentOrderStatus.PROCESSING);
    }

    @Test
        @DisplayName("Should correctly map SETTLED status")
        void shouldCorrectlyMapSettledStatus() {
        PaymentOrder domain = PaymentOrder.builder()
                .paymentOrderId(PAYMENT_ORDER_ID)
                                .status(PaymentOrderStatus.SETTLED)
                .build();

        PaymentOrderEntity entity = mapper.toEntity(domain);

        assertThat(entity.getStatus()).isEqualTo("SETTLED");

        PaymentOrder convertedBack = mapper.toDomain(entity);

                assertThat(convertedBack.getStatus()).isEqualTo(PaymentOrderStatus.SETTLED);
    }

    @Test
    @DisplayName("Should correctly map FAILED status")
    void shouldCorrectlyMapFailedStatus() {
        PaymentOrder domain = PaymentOrder.builder()
                .paymentOrderId(PAYMENT_ORDER_ID)
                .status(PaymentOrderStatus.FAILED)
                .build();

        PaymentOrderEntity entity = mapper.toEntity(domain);

        assertThat(entity.getStatus()).isEqualTo("FAILED");

        PaymentOrder convertedBack = mapper.toDomain(entity);

        assertThat(convertedBack.getStatus()).isEqualTo(PaymentOrderStatus.FAILED);
    }

    @Test
    @DisplayName("Should handle timestamps with microsecond precision")
    void shouldHandleTimestampsWithMicrosecondPrecision() {
        LocalDateTime preciseTime = LocalDateTime.now();
        PaymentOrder domain = PaymentOrder.builder()
                .paymentOrderId(PAYMENT_ORDER_ID)
                .createdAt(preciseTime)
                .lastUpdate(preciseTime.plusHours(1))
                .build();

        PaymentOrderEntity entity = mapper.toEntity(domain);
        PaymentOrder convertedBack = mapper.toDomain(entity);

        assertThat(convertedBack.getCreatedAt()).isEqualTo(preciseTime);
        assertThat(convertedBack.getLastUpdate()).isEqualTo(preciseTime.plusHours(1));
    }

    @Test
    @DisplayName("Should be idempotent for multiple conversions")
    void shouldBeIdempotentForMultipleConversions() {
        PaymentOrder original = PaymentOrder.builder()
                .paymentOrderId(PAYMENT_ORDER_ID)
                .externalId(EXTERNAL_ID)
                .status(STATUS)
                .amount(AMOUNT)
                .build();

        PaymentOrderEntity entity1 = mapper.toEntity(original);
        PaymentOrderEntity entity2 = mapper.toEntity(mapper.toDomain(entity1));
        PaymentOrderEntity entity3 = mapper.toEntity(mapper.toDomain(entity2));

        assertThat(entity1).isEqualTo(entity2);
        assertThat(entity2).isEqualTo(entity3);
    }
}
