package com.bank.payment.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO for submitting a payment order request.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@SuppressFBWarnings(
    value = {"EI_EXPOSE_REP", "EI_EXPOSE_REP2"},
    justification = "DTOs are designed to expose their internal"
        + " representation")
public class SubmitPaymentOrderRequestDTO {

    /** Maximum length for external reference. */
    private static final int MAX_EXTERNAL_REF_LENGTH = 100;
    /** Maximum length for remittance information. */
    private static final int MAX_REMITTANCE_INFO_LENGTH = 500;

    /** External reference for the payment order. */
    @NotBlank(message = "External reference is required")
    @Size(max = MAX_EXTERNAL_REF_LENGTH,
        message = "External reference must not exceed"
            + " 100 characters")
    @JsonProperty("externalReference")
    private String externalReference;

    /** Debtor account information. */
    @NotNull(message = "Debtor account is required")
    @Valid
    @JsonProperty("debtorAccount")
    private AccountDTO debtorAccount;

    /** Creditor account information. */
    @NotNull(message = "Creditor account is required")
    @Valid
    @JsonProperty("creditorAccount")
    private AccountDTO creditorAccount;

    /** Instructed amount information. */
    @NotNull(message = "Instructed amount is required")
    @Valid
    @JsonProperty("instructedAmount")
    private InstructedAmountDTO instructedAmount;

    /** Remittance information for the payment. */
    @Size(max = MAX_REMITTANCE_INFO_LENGTH,
        message = "Remittance information must not exceed"
            + " 500 characters")
    @JsonProperty("remittanceInformation")
    private String remittanceInformation;

    /** Requested execution date for the payment. */
    @NotNull(message = "Requested execution date is required")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @JsonProperty("requestedExecutionDate")
    private LocalDate requestedExecutionDate;
}
