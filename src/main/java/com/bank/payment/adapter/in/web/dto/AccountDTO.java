package com.bank.payment.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for account information.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@SuppressFBWarnings(
    value = {"EI_EXPOSE_REP", "EI_EXPOSE_REP2"},
    justification = "DTOs are designed to expose their internal"
        + " representation")
public class AccountDTO {

    /** Maximum length for IBAN. */
    private static final int MAX_IBAN_LENGTH = 34;

    /** IBAN of the account. */
    @NotBlank(message = "IBAN is required")
    @Size(max = MAX_IBAN_LENGTH,
        message = "IBAN must not exceed 34 characters")
    @JsonProperty("iban")
    private String iban;
}
