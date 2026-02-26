package com.bank.payment.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class PaymentOrderStatusTest {

    @Test
    void testPaymentOrderStatusValues() {
        // Assert that all status values exist and are accessible
        assertThat(PaymentOrderStatus.PENDING).isNotNull();
        assertThat(PaymentOrderStatus.PROCESSING).isNotNull();
        assertThat(PaymentOrderStatus.SETTLED).isNotNull();
        assertThat(PaymentOrderStatus.FAILED).isNotNull();
        assertThat(PaymentOrderStatus.CANCELLED).isNotNull();
    }

    @Test
    void testPaymentOrderStatusNames() {
        // Assert status names
        assertThat(PaymentOrderStatus.PENDING.name()).isEqualTo("PENDING");
        assertThat(PaymentOrderStatus.PROCESSING.name()).isEqualTo("PROCESSING");
        assertThat(PaymentOrderStatus.SETTLED.name()).isEqualTo("SETTLED");
        assertThat(PaymentOrderStatus.FAILED.name()).isEqualTo("FAILED");
        assertThat(PaymentOrderStatus.CANCELLED.name()).isEqualTo("CANCELLED");
    }

    @Test
    void testPaymentOrderStatusComparison() {
        // Assert that statuses can be compared
        PaymentOrderStatus status1 = PaymentOrderStatus.PENDING;
        PaymentOrderStatus status2 = PaymentOrderStatus.PENDING;
        PaymentOrderStatus status3 = PaymentOrderStatus.PROCESSING;

        assertThat(status1).isEqualTo(status2);
        assertThat(status1).isNotEqualTo(status3);
    }
}
