package com.bank.payment.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for GET payment order response with detailed information.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@SuppressFBWarnings(
    value = {"EI_EXPOSE_REP", "EI_EXPOSE_REP2"},
    justification = "DTOs are designed to expose their internal"
        + " representation")
public class GetPaymentOrderResponseDTO {

    /** Payment order ID. */
    @JsonProperty("id")
    private String id;

    /** External payment order ID. */
    @JsonProperty("externalId")
    private String externalId;

    /** Debtor account information. */
    @JsonProperty("debtorAccount")
    private AccountDTO debtorAccount;

    /** Creditor account information. */
    @JsonProperty("creditorAccount")
    private AccountDTO creditorAccount;

    /** Instructed amount information. */
    @JsonProperty("instructedAmount")
    private InstructedAmountDTO instructedAmount;

    /** Payment description. */
    @JsonProperty("description")
    private String description;

    /** Payment order status. */
    @JsonProperty("status")
    private String status;

    /** Status date and time. */
    @JsonProperty("statusDate")
    private LocalDateTime statusDate;
}
