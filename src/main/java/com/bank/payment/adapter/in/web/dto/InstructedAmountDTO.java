package com.bank.payment.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO for instructed amount information.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@SuppressFBWarnings(
    value = {"EI_EXPOSE_REP", "EI_EXPOSE_REP2"},
    justification = "DTOs are designed to expose their internal"
        + " representation")
public class InstructedAmountDTO {

    /** Maximum integer digits for amount. */
    private static final int MAX_AMOUNT_INTEGER_DIGITS = 13;
    /** Maximum fraction digits for amount. */
    private static final int MAX_AMOUNT_FRACTION_DIGITS = 2;
    /** ISO currency code length. */
    private static final int CURRENCY_CODE_LENGTH = 3;

    /** Payment amount. */
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01",
        message = "Amount must be greater than 0")
    @Digits(integer = MAX_AMOUNT_INTEGER_DIGITS,
        fraction = MAX_AMOUNT_FRACTION_DIGITS,
        message = "Amount must have at most 13 integer digits"
            + " and 2 decimal places")
    @JsonProperty("amount")
    private BigDecimal amount;

    /** ISO currency code. */
    @NotBlank(message = "Currency is required")
    @Size(min = CURRENCY_CODE_LENGTH, max = CURRENCY_CODE_LENGTH,
        message = "Currency must be 3 characters")
    @JsonProperty("currency")
    private String currency;
}
