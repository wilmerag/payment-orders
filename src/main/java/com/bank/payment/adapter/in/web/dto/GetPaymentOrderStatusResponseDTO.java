package com.bank.payment.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for payment order status response.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetPaymentOrderStatusResponseDTO {

    /** Payment order ID. */
    @JsonProperty("paymentOrderId")
    private String paymentOrderId;

    /** Payment order status. */
    @JsonProperty("status")
    private String status;

    /** Last update date and time. */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
    @JsonProperty("lastUpdate")
    private LocalDateTime lastUpdate;
}
