package com.bank.payment.adapter.out.persistence.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * PaymentOrder Entity for JPA persistence.
 * Represents the payment_orders table in the database.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "payment_orders")
public class PaymentOrderEntity {

    @Id
    @Column(name = "payment_order_id")
    private String paymentOrderId;

    @Column(name = "external_id", nullable = false, unique = true)
    private String externalId;

    @Column(name = "debtor_iban", nullable = false)
    private String debtorIban;

    @Column(name = "creditor_iban", nullable = false)
    private String creditorIban;

    @Column(name = "amount", nullable = false)
    private BigDecimal amount;

    @Column(name = "currency", nullable = false)
    private String currency;

    @Column(name = "remittance_info")
    private String remittanceInfo;

    @Column(name = "requested_execution_date", nullable = false)
    private LocalDate requestedExecutionDate;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "last_update")
    private LocalDateTime lastUpdate;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
