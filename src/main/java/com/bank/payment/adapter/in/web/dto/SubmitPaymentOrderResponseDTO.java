package com.bank.payment.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for payment order response.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubmitPaymentOrderResponseDTO {

    /** Payment order ID. */
    @JsonProperty("id")
    private String id;

    /** External payment order ID. */
    @JsonProperty("externalId")
    private String externalId;

    /** Payment order status. */
    @JsonProperty("status")
    private String status;

    /** Status date and time. */
    @JsonProperty("statusDate")
    private LocalDateTime statusDate;
}
