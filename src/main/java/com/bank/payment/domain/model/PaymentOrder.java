package com.bank.payment.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * PaymentOrder Domain Model.
 * Represents a payment order in the business domain.
 * This is the core entity in the hexagonal architecture.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentOrder {
    
    private String paymentOrderId;
    private String externalId;
    private String debtorIban;
    private String creditorIban;
    private BigDecimal amount;
    private String currency;
    private String remittanceInfo;
    private LocalDate requestedExecutionDate;
    private PaymentOrderStatus status;
    private LocalDateTime lastUpdate;
    private LocalDateTime createdAt;

    /**
     * Creates a new payment order with initial status.
     */
    public static PaymentOrder createNew(
            String paymentOrderId,
            String externalId,
            String debtorIban,
            String creditorIban,
            BigDecimal amount,
            String currency,
            String remittanceInfo,
            LocalDate requestedExecutionDate) {
        
        LocalDateTime now = LocalDateTime.now();
        
        return PaymentOrder.builder()
                .paymentOrderId(paymentOrderId)
                .externalId(externalId)
                .debtorIban(debtorIban)
                .creditorIban(creditorIban)
                .amount(amount)
                .currency(currency)
                .remittanceInfo(remittanceInfo)
                .requestedExecutionDate(requestedExecutionDate)
                .status(PaymentOrderStatus.PENDING)
                .lastUpdate(now)
                .createdAt(now)
                .build();
    }

    /**
     * Updates the status of the payment order.
     */
    public void updateStatus(PaymentOrderStatus newStatus) {
        this.status = newStatus;
        this.lastUpdate = LocalDateTime.now();
    }
}
