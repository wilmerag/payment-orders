package com.bank.payment.adapter.in.web.exception;

import com.bank.payment.domain.exception.DuplicatePaymentOrderException;
import com.bank.payment.domain.exception.IdempotencyConflictException;
import com.bank.payment.domain.exception.InvalidIdempotencyKeyException;
import com.bank.payment.domain.exception.PaymentOrderNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebExchange;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Global Exception Handler for REST controllers.
 * Implements RFC 7807 (application/problem+json) for error responses.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String PROBLEM_BASE_URI = "https://api.bank.com/problems/";

    /**
     * Handle PaymentOrderNotFoundException.
     */
    @ExceptionHandler(PaymentOrderNotFoundException.class)
    public ResponseEntity<ProblemDetail> handlePaymentOrderNotFoundException(
            PaymentOrderNotFoundException ex,
            ServerWebExchange exchange) {
        
        log.error("Payment order not found: {}", ex.getMessage());

        ProblemDetail problem = ProblemDetail.builder()
                .type(PROBLEM_BASE_URI + "payment-order-not-found")
                .title("Payment Order Not Found")
                .status(HttpStatus.NOT_FOUND.value())
                .detail(ex.getMessage())
                .instance(exchange.getRequest().getPath().value())
                .timestamp(LocalDateTime.now())
                .properties(Map.of("paymentOrderId", ex.getPaymentOrderId()))
                .build();

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .header("Content-Type", "application/problem+json")
                .body(problem);
    }

    /**
     * Handle DuplicatePaymentOrderException.
     */
    @ExceptionHandler(DuplicatePaymentOrderException.class)
    public ResponseEntity<ProblemDetail> handleDuplicatePaymentOrderException(
            DuplicatePaymentOrderException ex,
            ServerWebExchange exchange) {
        
        log.error("Duplicate payment order: {}", ex.getMessage());

        ProblemDetail problem = ProblemDetail.builder()
                .type(PROBLEM_BASE_URI + "duplicate-payment-order")
                .title("Duplicate Payment Order")
                .status(HttpStatus.CONFLICT.value())
                .detail(ex.getMessage())
                .instance(exchange.getRequest().getPath().value())
                .timestamp(LocalDateTime.now())
                .properties(Map.of("externalId", ex.getExternalId()))
                .build();

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .header("Content-Type", "application/problem+json")
                .body(problem);
    }

    /**
     * Handle IdempotencyConflictException.
     */
    @ExceptionHandler(IdempotencyConflictException.class)
    public ResponseEntity<ProblemDetail> handleIdempotencyConflictException(
            IdempotencyConflictException ex,
            ServerWebExchange exchange) {
        
        log.error("Idempotency conflict: {}", ex.getMessage());

        ProblemDetail problem = ProblemDetail.builder()
                .type(PROBLEM_BASE_URI + "idempotency-conflict")
                .title("Idempotency Conflict")
                .status(HttpStatus.UNPROCESSABLE_ENTITY.value())
                .detail(ex.getMessage())
                .instance(exchange.getRequest().getPath().value())
                .timestamp(LocalDateTime.now())
                .properties(Map.of("idempotencyKey", ex.getIdempotencyKey()))
                .build();

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .header("Content-Type", "application/problem+json")
                .body(problem);
    }

    /**
     * Handle InvalidIdempotencyKeyException.
     */
    @ExceptionHandler(InvalidIdempotencyKeyException.class)
    public ResponseEntity<ProblemDetail> handleInvalidIdempotencyKeyException(
            InvalidIdempotencyKeyException ex,
            ServerWebExchange exchange) {
        
        log.error("Invalid idempotency key: {}", ex.getMessage());

        ProblemDetail problem = ProblemDetail.builder()
                .type(PROBLEM_BASE_URI + "invalid-idempotency-key")
                .title("Invalid Idempotency Key")
                .status(HttpStatus.BAD_REQUEST.value())
                .detail(ex.getMessage())
                .instance(exchange.getRequest().getPath().value())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .header("Content-Type", "application/problem+json")
                .body(problem);
    }

    /**
     * Handle validation errors (WebExchangeBindException).
     */
    @ExceptionHandler(WebExchangeBindException.class)
    public ResponseEntity<ProblemDetail> handleValidationException(
            WebExchangeBindException ex,
            ServerWebExchange exchange) {
        
        log.error("Validation error: {}", ex.getMessage());

        Map<String, String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        error -> error.getDefaultMessage() != null ? error.getDefaultMessage() : "Invalid value",
                        (existing, replacement) -> existing
                ));

        Map<String, Object> properties = new HashMap<>();
        properties.put("validationErrors", errors);

        ProblemDetail problem = ProblemDetail.builder()
                .type(PROBLEM_BASE_URI + "validation-error")
                .title("Validation Error")
                .status(HttpStatus.BAD_REQUEST.value())
                .detail("One or more validation errors occurred")
                .instance(exchange.getRequest().getPath().value())
                .timestamp(LocalDateTime.now())
                .properties(properties)
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .header("Content-Type", "application/problem+json")
                .body(problem);
    }

    /**
     * Handle generic exceptions.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleGenericException(
            Exception ex,
            ServerWebExchange exchange) {
        
        log.error("Unexpected error: {}", ex.getMessage(), ex);

        ProblemDetail problem = ProblemDetail.builder()
                .type(PROBLEM_BASE_URI + "internal-server-error")
                .title("Internal Server Error")
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .detail("An unexpected error occurred")
                .instance(exchange.getRequest().getPath().value())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .header("Content-Type", "application/problem+json")
                .body(problem);
    }
}
