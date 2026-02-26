package com.bank.payment.adapter.in.web.exception;

import com.bank.payment.domain.exception.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.core.MethodParameter;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebExchange;

import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for GlobalExceptionHandler.
 * Tests RFC 7807 (application/problem+json) exception handling.
 */
@DisplayName("GlobalExceptionHandler Tests")
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    @DisplayName("Should handle PaymentOrderNotFoundException")
    void shouldHandlePaymentOrderNotFoundException() {
        // Arrange
        String paymentOrderId = "PO123456789";
        PaymentOrderNotFoundException exception = new PaymentOrderNotFoundException(paymentOrderId);
        
        ServerWebExchange exchange = createExchange("/api/v1/payment-orders/" + paymentOrderId);

        // Act
        ResponseEntity<ProblemDetail> response = handler.handlePaymentOrderNotFoundException(exception, exchange);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getHeaders().getFirst("Content-Type")).isEqualTo("application/problem+json");
        
        ProblemDetail problem = response.getBody();
        assertThat(problem)
                .isNotNull()
                .extracting(
                        ProblemDetail::getType,
                        ProblemDetail::getTitle,
                        ProblemDetail::getStatus,
                        ProblemDetail::getInstance
                )
                .contains(
                        "https://api.bank.com/problems/payment-order-not-found",
                        "Payment Order Not Found",
                        404,
                        "/api/v1/payment-orders/" + paymentOrderId
                );

        assertThat(problem.getProperties())
                .containsEntry("paymentOrderId", paymentOrderId);
    }

    @Test
    @DisplayName("Should handle DuplicatePaymentOrderException")
    void shouldHandleDuplicatePaymentOrderException() {
        // Arrange
        String externalId = "EXT123456";
        DuplicatePaymentOrderException exception = new DuplicatePaymentOrderException(externalId);
        
        ServerWebExchange exchange = createExchange("/api/v1/payment-orders");

        // Act
        ResponseEntity<ProblemDetail> response = handler.handleDuplicatePaymentOrderException(exception, exchange);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getHeaders().getFirst("Content-Type")).isEqualTo("application/problem+json");
        
        ProblemDetail problem = response.getBody();
        assertThat(problem)
                .isNotNull()
                .extracting(
                        ProblemDetail::getTitle,
                        ProblemDetail::getStatus
                )
                .contains("Duplicate Payment Order", 409);

        assertThat(problem.getProperties())
                .containsEntry("externalId", externalId);
    }

    @Test
    @DisplayName("Should handle IdempotencyConflictException")
    void shouldHandleIdempotencyConflictException() {
        // Arrange
        String idempotencyKey = "IDEM123456789";
        IdempotencyConflictException exception = new IdempotencyConflictException(idempotencyKey);
        
        ServerWebExchange exchange = createExchange("/api/v1/payment-orders");

        // Act
        ResponseEntity<ProblemDetail> response = handler.handleIdempotencyConflictException(exception, exchange);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        assertThat(response.getHeaders().getFirst("Content-Type")).isEqualTo("application/problem+json");
        
        ProblemDetail problem = response.getBody();
        assertThat(problem)
                .isNotNull()
                .extracting(
                        ProblemDetail::getTitle,
                        ProblemDetail::getStatus
                )
                .contains("Idempotency Conflict", 422);

        assertThat(problem.getProperties())
                .containsEntry("idempotencyKey", idempotencyKey);
    }

    @Test
    @DisplayName("Should handle InvalidIdempotencyKeyException")
    void shouldHandleInvalidIdempotencyKeyException() {
        // Arrange
        String errorMessage = "Invalid idempotency key format";
        InvalidIdempotencyKeyException exception = new InvalidIdempotencyKeyException(errorMessage);
        
        ServerWebExchange exchange = createExchange("/api/v1/payment-orders");

        // Act
        ResponseEntity<ProblemDetail> response = handler.handleInvalidIdempotencyKeyException(exception, exchange);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getHeaders().getFirst("Content-Type")).isEqualTo("application/problem+json");
        
        ProblemDetail problem = response.getBody();
        assertThat(problem)
                .isNotNull()
                .extracting(
                        ProblemDetail::getTitle,
                        ProblemDetail::getStatus
                )
                .contains("Invalid Idempotency Key", 400);
    }

    @Test
    @DisplayName("Should handle WebExchangeBindException with validation errors")
    void shouldHandleWebExchangeBindException() {
        // Arrange
        FieldError fieldError1 = new FieldError("PaymentOrder", "amount", "Amount must be positive");
        FieldError fieldError2 = new FieldError("PaymentOrder", "iban", "Invalid IBAN format");
        
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.getFieldErrors()).thenReturn(Arrays.asList(fieldError1, fieldError2));
        
        WebExchangeBindException exception = new WebExchangeBindException(createMethodParameter(), bindingResult);
        
        ServerWebExchange exchange = createExchange("/api/v1/payment-orders");

        // Act
        ResponseEntity<ProblemDetail> response = handler.handleValidationException(exception, exchange);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        
        ProblemDetail problem = response.getBody();
        assertThat(problem)
                .isNotNull()
                .extracting(
                        ProblemDetail::getTitle,
                        ProblemDetail::getStatus
                )
                .contains("Validation Error", 400);

        Map<String, Object> properties = problem.getProperties();
        assertThat(properties)
                .isNotNull()
                .containsKey("validationErrors");
        
        @SuppressWarnings("unchecked")
        Map<String, String> validationErrors = (Map<String, String>) properties.get("validationErrors");
        assertThat(validationErrors)
                .containsEntry("amount", "Amount must be positive")
                .containsEntry("iban", "Invalid IBAN format");
    }

    @Test
    @DisplayName("Should handle generic Exception")
    void shouldHandleGenericException() {
        // Arrange
        Exception exception = new RuntimeException("Unexpected error occurred");
        
        ServerWebExchange exchange = createExchange("/api/v1/payment-orders");

        // Act
        ResponseEntity<ProblemDetail> response = handler.handleGenericException(exception, exchange);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getHeaders().getFirst("Content-Type")).isEqualTo("application/problem+json");
        
        ProblemDetail problem = response.getBody();
        assertThat(problem)
                .isNotNull()
                .extracting(
                        ProblemDetail::getTitle,
                        ProblemDetail::getStatus
                )
                .contains("Internal Server Error", 500);
    }

    @Test
    @DisplayName("Should include timestamp in ProblemDetail response")
    void shouldIncludeTimestampInResponse() {
        // Arrange
        PaymentOrderNotFoundException exception = new PaymentOrderNotFoundException("PO123");
        ServerWebExchange exchange = createExchange("/api/v1/payment-orders/PO123");
        LocalDateTime beforeCall = LocalDateTime.now();

        // Act
        ResponseEntity<ProblemDetail> response = handler.handlePaymentOrderNotFoundException(exception, exchange);
        LocalDateTime afterCall = LocalDateTime.now();

        // Assert
        ProblemDetail problem = response.getBody();
        assertThat(problem.getTimestamp())
                .isNotNull()
                .isAfterOrEqualTo(beforeCall)
                .isBeforeOrEqualTo(afterCall);
    }

    @Test
    @DisplayName("Should set correct Content-Type header for 404")
    void shouldSetContentTypeHeaderFor404() {
        // Arrange
        PaymentOrderNotFoundException exception = new PaymentOrderNotFoundException("PO123");
        ServerWebExchange exchange = createExchange("/api/v1/payment-orders/PO123");

        // Act
        ResponseEntity<ProblemDetail> response = handler.handlePaymentOrderNotFoundException(exception, exchange);

        // Assert
        assertThat(response.getHeaders().get("Content-Type"))
                .isNotNull()
                .contains("application/problem+json");
    }

    @Test
    @DisplayName("Should set correct Content-Type header for 409")
    void shouldSetContentTypeHeaderFor409() {
        // Arrange
        DuplicatePaymentOrderException exception = new DuplicatePaymentOrderException("EXT123");
        ServerWebExchange exchange = createExchange("/api/v1/payment-orders");

        // Act
        ResponseEntity<ProblemDetail> response = handler.handleDuplicatePaymentOrderException(exception, exchange);

        // Assert
        assertThat(response.getHeaders().get("Content-Type"))
                .isNotNull()
                .contains("application/problem+json");
    }

    @Test
    @DisplayName("Should set correct Content-Type header for 422")
    void shouldSetContentTypeHeaderFor422() {
        // Arrange
        IdempotencyConflictException exception = new IdempotencyConflictException("IDEM123");
        ServerWebExchange exchange = createExchange("/api/v1/payment-orders");

        // Act
        ResponseEntity<ProblemDetail> response = handler.handleIdempotencyConflictException(exception, exchange);

        // Assert
        assertThat(response.getHeaders().get("Content-Type"))
                .isNotNull()
                .contains("application/problem+json");
    }

    @Test
    @DisplayName("Should set correct Content-Type header for 400")
    void shouldSetContentTypeHeaderFor400() {
        // Arrange
        InvalidIdempotencyKeyException exception = new InvalidIdempotencyKeyException("Invalid key");
                ServerWebExchange exchange = createExchange("/api/v1/payment-orders");

        // Act
                ResponseEntity<ProblemDetail> response = handler.handleInvalidIdempotencyKeyException(exception, exchange);

        // Assert
        assertThat(response.getHeaders().get("Content-Type"))
                .isNotNull()
                .contains("application/problem+json");
    }

    @Test
    @DisplayName("Should set correct Content-Type header for 500")
    void shouldSetContentTypeHeaderFor500() {
        // Arrange
        Exception exception = new RuntimeException("Server error");
                ServerWebExchange exchange = createExchange("/api/v1/payment-orders");

        // Act
                ResponseEntity<ProblemDetail> response = handler.handleGenericException(exception, exchange);

        // Assert
        assertThat(response.getHeaders().get("Content-Type"))
                .isNotNull()
                .contains("application/problem+json");
    }

    @Test
    @DisplayName("Should include instance URI in response")
    void shouldIncludeInstanceUri() {
        // Arrange
        String instancePath = "/api/v1/payment-orders/PO123/status";
        PaymentOrderNotFoundException exception = new PaymentOrderNotFoundException("PO123");
        ServerWebExchange exchange = createExchange(instancePath);

        // Act
        ResponseEntity<ProblemDetail> response = handler.handlePaymentOrderNotFoundException(exception, exchange);

        // Assert
        ProblemDetail problem = response.getBody();
        assertThat(problem.getInstance()).isEqualTo(instancePath);
    }

    @Test
    @DisplayName("Should include type URI following conventions")
    void shouldIncludeTypeUri() {
        // Arrange
        PaymentOrderNotFoundException exception = new PaymentOrderNotFoundException("PO123");
        ServerWebExchange exchange = createExchange("/api/v1/payment-orders/PO123");

        // Act
        ResponseEntity<ProblemDetail> response = handler.handlePaymentOrderNotFoundException(exception, exchange);

        // Assert
        ProblemDetail problem = response.getBody();
        assertThat(problem.getType())
                .isNotNull()
                .startsWith("https://api.bank.com/problems/");
    }

    @Test
    @DisplayName("Should handle validation error with single field")
    void shouldHandleValidationErrorWithSingleField() {
        // Arrange
        FieldError fieldError = new FieldError("PaymentOrder", "amount", "Amount is required");
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.getFieldErrors()).thenReturn(Collections.singletonList(fieldError));
        
        WebExchangeBindException exception = new WebExchangeBindException(createMethodParameter(), bindingResult);
        ServerWebExchange exchange = createExchange("/api/v1/payment-orders");

        // Act
        ResponseEntity<ProblemDetail> response = handler.handleValidationException(exception, exchange);

        // Assert
        ProblemDetail problem = response.getBody();
        assertThat(problem.getStatus()).isEqualTo(400);
        
        @SuppressWarnings("unchecked")
        Map<String, String> validationErrors = (Map<String, String>) problem.getProperties().get("validationErrors");
        assertThat(validationErrors)
                .hasSize(1)
                .containsEntry("amount", "Amount is required");
    }

    @Test
    @DisplayName("Should handle validation error with multiple fields")
    void shouldHandleValidationErrorWithMultipleFields() {
        // Arrange
        List<FieldError> fieldErrors = Arrays.asList(
                new FieldError("PaymentOrder", "debtorIban", "Invalid IBAN"),
                new FieldError("PaymentOrder", "creditorIban", "Invalid IBAN"),
                new FieldError("PaymentOrder", "amount", "Must be positive"),
                new FieldError("PaymentOrder", "currency", "Unsupported currency")
        );
        
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.getFieldErrors()).thenReturn(fieldErrors);
        
        WebExchangeBindException exception = new WebExchangeBindException(createMethodParameter(), bindingResult);
        ServerWebExchange exchange = createExchange("/api/v1/payment-orders");

        // Act
        ResponseEntity<ProblemDetail> response = handler.handleValidationException(exception, exchange);

        // Assert
        ProblemDetail problem = response.getBody();
        
        @SuppressWarnings("unchecked")
        Map<String, String> validationErrors = (Map<String, String>) problem.getProperties().get("validationErrors");
        assertThat(validationErrors).hasSize(4);
    }

    @Test
    @DisplayName("Should use detail message from domain exception")
    void shouldUseDetailMessageFromDomainException() {
        // Arrange
        String paymentOrderId = "PO123";
        PaymentOrderNotFoundException exception = new PaymentOrderNotFoundException(paymentOrderId);
        ServerWebExchange exchange = createExchange("/api/v1/payment-orders/PO123");

        // Act
        ResponseEntity<ProblemDetail> response = handler.handlePaymentOrderNotFoundException(exception, exchange);

        // Assert
        ProblemDetail problem = response.getBody();
        assertThat(problem.getDetail()).contains(paymentOrderId);
    }

    @Test
    @DisplayName("Should handle payment order not found with specific ID")
    void shouldHandlePaymentOrderNotFoundWithSpecificId() {
        // Arrange
        String paymentOrderId = "PO999888777";
        PaymentOrderNotFoundException exception = new PaymentOrderNotFoundException(paymentOrderId);
        ServerWebExchange exchange = createExchange("/api/v1/payment-orders/" + paymentOrderId);

        // Act
        ResponseEntity<ProblemDetail> response = handler.handlePaymentOrderNotFoundException(exception, exchange);

        // Assert
        ProblemDetail problem = response.getBody();
        assertThat(problem.getProperties())
                .containsEntry("paymentOrderId", paymentOrderId);
    }

    @Test
    @DisplayName("Should handle duplicate payment order with specific external ID")
    void shouldHandleDuplicatePaymentOrderWithSpecificExternalId() {
        // Arrange
        String externalId = "EXT999888777";
        DuplicatePaymentOrderException exception = new DuplicatePaymentOrderException(externalId);
        ServerWebExchange exchange = createExchange("/api/v1/payment-orders");

        // Act
        ResponseEntity<ProblemDetail> response = handler.handleDuplicatePaymentOrderException(exception, exchange);

        // Assert
        ProblemDetail problem = response.getBody();
        assertThat(problem.getProperties())
                .containsEntry("externalId", externalId);
    }

    @Test
    @DisplayName("Should handle idempotency conflict with specific key")
    void shouldHandleIdempotencyConflictWithSpecificKey() {
        // Arrange
        String idempotencyKey = "IDEM999888777";
        IdempotencyConflictException exception = new IdempotencyConflictException(idempotencyKey);
        ServerWebExchange exchange = createExchange("/api/v1/payment-orders");

        // Act
        ResponseEntity<ProblemDetail> response = handler.handleIdempotencyConflictException(exception, exchange);

        // Assert
        ProblemDetail problem = response.getBody();
        assertThat(problem.getProperties())
                .containsEntry("idempotencyKey", idempotencyKey);
    }

    private ServerWebExchange createExchange(String path) {
        return MockServerWebExchange.from(MockServerHttpRequest.get(path).build());
    }

    private MethodParameter createMethodParameter() {
        try {
            return new MethodParameter(GlobalExceptionHandlerTest.class.getDeclaredMethod("dummyMethod", String.class), 0);
        } catch (NoSuchMethodException ex) {
            throw new IllegalStateException("Failed to create MethodParameter", ex);
        }
    }

    @SuppressWarnings("unused")
    private void dummyMethod(String value) {
        // Used only to create a MethodParameter for WebExchangeBindException.
    }
}
