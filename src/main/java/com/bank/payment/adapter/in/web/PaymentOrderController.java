package com.bank.payment.adapter.in.web;

import com.bank.payment.adapter.in.web.dto.GetPaymentOrderResponseDTO;
import com.bank.payment.adapter.in.web.dto.GetPaymentOrderStatusResponseDTO;
import com.bank.payment.adapter.in.web.dto.SubmitPaymentOrderRequestDTO;
import com.bank.payment.adapter.in.web.dto.SubmitPaymentOrderResponseDTO;
import com.bank.payment.adapter.in.web.mapper.PaymentOrderDTOMapper;
import com.bank.payment.application.service.PaymentOrderService;
import com.bank.payment.domain.port.in.GetPaymentOrderStatusUseCase;
import com.bank.payment.domain.port.in.GetPaymentOrderUseCase;
import com.bank.payment.domain.port.in.SubmitPaymentOrderUseCase;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for Payment Order operations.
 * This is the inbound adapter (web adapter) in hexagonal architecture.
 */
@Slf4j
@RestController
@RequestMapping("/payment-initiation/payment-orders")
@RequiredArgsConstructor
@SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "ObjectMapper is a Spring-managed bean")
public class PaymentOrderController {

    private final PaymentOrderService paymentOrderService;
    private final GetPaymentOrderUseCase getPaymentOrderUseCase;
    private final GetPaymentOrderStatusUseCase getPaymentOrderStatusUseCase;
    private final PaymentOrderDTOMapper mapper;
    private final ObjectMapper objectMapper;

    /**
     * Submit a new payment order with idempotency support.
     *
     * @param request the payment order request
     * @param idempotencyKey the idempotency key from header (required)
     * @return the created payment order
     */
    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseStatus(HttpStatus.CREATED)
    public SubmitPaymentOrderResponseDTO submitPaymentOrder(
            @Valid @RequestBody SubmitPaymentOrderRequestDTO request,
            @RequestHeader(value = "Idempotency-Key", required = true) String idempotencyKey) {
        
        log.info("Received submit payment order request with idempotency key: {}", idempotencyKey);
        
        try {
            // Convert request to JSON string for idempotency hash
            String requestData = objectMapper.writeValueAsString(request);
            
            // Map request to domain
            var domain = mapper.toDomain(request);
            
            // Submit with idempotency support
            var result = paymentOrderService.submitPaymentOrderWithIdempotency(
                    domain, 
                    idempotencyKey, 
                    requestData
            );
            
            var response = mapper.toSubmitResponseDTO(result);
            
            log.info("Payment order submitted successfully: {}", response.getId());
            
            return response;
            
        } catch (JsonProcessingException e) {
            log.error("Error serializing request for idempotency", e);
            throw new RuntimeException("Error processing request", e);
        }
    }

    /**
     * Get a payment order by id.
     *
     * @param id the payment order id
     * @return the payment order
     */
    @GetMapping(
            value = "/{id}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseStatus(HttpStatus.OK)
    public GetPaymentOrderResponseDTO getPaymentOrder(@PathVariable String id) {
        log.info("Received get payment order request for id: {}", id);
        
        var result = getPaymentOrderUseCase.getPaymentOrder(id);
        var response = mapper.toGetResponseDTO(result);
        
        log.info("Payment order retrieved successfully: {}", id);
        
        return response;
    }

    /**
     * Get payment order status.
     *
     * @param id the payment order id
     * @return the payment order status
     */
    @GetMapping(
            value = "/{id}/status",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseStatus(HttpStatus.OK)
    public GetPaymentOrderStatusResponseDTO getPaymentOrderStatus(@PathVariable String id) {
        log.info("Received get payment order status request for id: {}", id);
        
        var result = getPaymentOrderStatusUseCase.getPaymentOrderStatus(id);
        var response = mapper.toStatusResponseDTO(result);
        
        log.info("Payment order status retrieved successfully: {} - {}", id, response.getStatus());
        
        return response;
    }
}
