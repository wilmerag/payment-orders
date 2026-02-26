package com.bank.payment.adapter.in.web.mapper;

import com.bank.payment.adapter.in.web.dto.AccountDTO;
import com.bank.payment.adapter.in.web.dto.GetPaymentOrderResponseDTO;
import com.bank.payment.adapter.in.web.dto.GetPaymentOrderStatusResponseDTO;
import com.bank.payment.adapter.in.web.dto.InstructedAmountDTO;
import com.bank.payment.adapter.in.web.dto.SubmitPaymentOrderRequestDTO;
import com.bank.payment.adapter.in.web.dto.SubmitPaymentOrderResponseDTO;
import com.bank.payment.domain.model.PaymentOrder;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Mapper for converting between PaymentOrder domain model and DTOs.
 * Handles the transformation between web and domain layers.
 */
@Component
public class PaymentOrderDTOMapper {

    /**
     * Convert SubmitPaymentOrderRequestDTO to domain model.
     *
     * @param dto the request DTO
     * @return the domain model
     */
    public PaymentOrder toDomain(SubmitPaymentOrderRequestDTO dto) {
        if (dto == null) {
            return null;
        }

        String paymentOrderId = generatePaymentOrderId();

        return PaymentOrder.createNew(
                paymentOrderId,
                dto.getExternalReference(),
                dto.getDebtorAccount().getIban(),
                dto.getCreditorAccount().getIban(),
                dto.getInstructedAmount().getAmount(),
                dto.getInstructedAmount().getCurrency(),
                dto.getRemittanceInformation(),
                dto.getRequestedExecutionDate()
        );
    }

    /**
     * Convert domain model to SubmitPaymentOrderResponseDTO.
     *
     * @param paymentOrder the domain model
     * @return the response DTO
     */
    public SubmitPaymentOrderResponseDTO toSubmitResponseDTO(PaymentOrder paymentOrder) {
        if (paymentOrder == null) {
            return null;
        }

        return SubmitPaymentOrderResponseDTO.builder()
                .id(paymentOrder.getPaymentOrderId())
                .externalId(paymentOrder.getExternalId())
                .status(paymentOrder.getStatus() != null ? paymentOrder.getStatus().name() : null)
                .statusDate(paymentOrder.getLastUpdate())
                .build();
    }

    /**
     * Convert domain model to GetPaymentOrderResponseDTO.
     *
     * @param paymentOrder the domain model
     * @return the get response DTO with detailed information
     */
    public GetPaymentOrderResponseDTO toGetResponseDTO(PaymentOrder paymentOrder) {
        if (paymentOrder == null) {
            return null;
        }

        return GetPaymentOrderResponseDTO.builder()
            .id(paymentOrder.getPaymentOrderId())
            .externalId(paymentOrder.getExternalId())
            .debtorAccount(AccountDTO.builder()
                .iban(paymentOrder.getDebtorIban())
                .build())
            .creditorAccount(AccountDTO.builder()
                .iban(paymentOrder.getCreditorIban())
                .build())
            .instructedAmount(InstructedAmountDTO.builder()
                .amount(paymentOrder.getAmount())
                .currency(paymentOrder.getCurrency())
                .build())
            .description(paymentOrder.getRemittanceInfo())
            .status(paymentOrder.getStatus() != null ? paymentOrder.getStatus().name() : null)
            .statusDate(paymentOrder.getLastUpdate())
            .build();
    }

    /**
     * Convert domain model to GetPaymentOrderStatusResponseDTO.
     *
     * @param paymentOrder the domain model
     * @return the status response DTO
     */
    public GetPaymentOrderStatusResponseDTO toStatusResponseDTO(PaymentOrder paymentOrder) {
        if (paymentOrder == null) {
            return null;
        }

        return GetPaymentOrderStatusResponseDTO.builder()
                .paymentOrderId(paymentOrder.getPaymentOrderId())
                .status(paymentOrder.getStatus() != null ? paymentOrder.getStatus().name() : null)
                .lastUpdate(paymentOrder.getLastUpdate())
                .build();
    }

    /**
     * Generate a unique payment order ID.
     *
     * @return the generated ID
     */
    private String generatePaymentOrderId() {
        return "PO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(java.util.Locale.ROOT);
    }
}
