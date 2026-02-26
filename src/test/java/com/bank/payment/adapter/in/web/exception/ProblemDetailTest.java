package com.bank.payment.adapter.in.web.exception;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

/**
 * Unit tests for ProblemDetail RFC 7807 response object.
 * Tests RFC 7807 (application/problem+json) compliance.
 */
@DisplayName("ProblemDetail Tests")
class ProblemDetailTest {

    private static final String TYPE_URI = "https://api.bank.com/problems/payment-order-not-found";
    private static final String TITLE = "Payment Order Not Found";
    private static final Integer STATUS = 404;
    private static final String DETAIL = "Payment order with ID PO123456789 not found";
    private static final String INSTANCE = "/api/v1/payment-orders/PO123456789";
    private static final LocalDateTime TIMESTAMP = LocalDateTime.now();

    @Test
    @DisplayName("Should create ProblemDetail using builder")
    void shouldCreateProblemDetailUsingBuilder() {
        ProblemDetail problem = ProblemDetail.builder()
                .type(TYPE_URI)
                .title(TITLE)
                .status(STATUS)
                .detail(DETAIL)
                .instance(INSTANCE)
                .timestamp(TIMESTAMP)
                .build();

        assertThat(problem)
                .isNotNull()
                .extracting(
                        ProblemDetail::getType,
                        ProblemDetail::getTitle,
                        ProblemDetail::getStatus,
                        ProblemDetail::getDetail,
                        ProblemDetail::getInstance,
                        ProblemDetail::getTimestamp
                )
                .containsExactly(
                        TYPE_URI,
                        TITLE,
                        STATUS,
                        DETAIL,
                        INSTANCE,
                        TIMESTAMP
                );
    }

    @Test
    @DisplayName("Should create ProblemDetail with properties")
    void shouldCreateProblemDetailWithProperties() {
        Map<String, Object> properties = new HashMap<>();
        properties.put("paymentOrderId", "PO123456789");
        properties.put("errorCode", "ERR001");

        ProblemDetail problem = ProblemDetail.builder()
                .type(TYPE_URI)
                .title(TITLE)
                .status(STATUS)
                .properties(properties)
                .build();

        assertThat(problem.getProperties())
                .isNotNull()
                .containsEntry("paymentOrderId", "PO123456789")
                .containsEntry("errorCode", "ERR001");
    }

    @Test
    @DisplayName("Should return defensive copy of properties")
    void shouldReturnDefensiveCopyOfProperties() {
        Map<String, Object> originalProperties = new HashMap<>();
        originalProperties.put("key1", "value1");

        ProblemDetail problem = ProblemDetail.builder()
                .type(TYPE_URI)
                .properties(originalProperties)
                .build();

        Map<String, Object> retrievedProperties = problem.getProperties();

        assertThat(retrievedProperties)
                .isNotNull()
                .containsEntry("key1", "value1");

        // Modify retrieved properties
        retrievedProperties.put("key2", "value2");

        // Original properties mapping should not be affected
        assertThat(problem.getProperties())
                .doesNotContainKey("key2");
    }

    @Test
    @DisplayName("Should handle null properties correctly")
    void shouldHandleNullPropertiesCorrectly() {
        ProblemDetail problem = ProblemDetail.builder()
                .type(TYPE_URI)
                .properties(null)
                .build();

        assertThat(problem.getProperties()).isNull();
    }

    @Test
    @DisplayName("Should set properties with defensive copy")
    void shouldSetPropertiesWithDefensiveCopy() {
        ProblemDetail problem = ProblemDetail.builder().build();

        Map<String, Object> properties = new HashMap<>();
        properties.put("key1", "value1");

        problem.setProperties(properties);

        // Modify original map
        properties.put("key2", "value2");

        // Problem properties should not be affected
        assertThat(problem.getProperties())
                .containsEntry("key1", "value1")
                .doesNotContainKey("key2");
    }

    @Test
    @DisplayName("Should set properties to null")
    void shouldSetPropertiesToNull() {
        ProblemDetail problem = ProblemDetail.builder()
                .type(TYPE_URI)
                .properties(null)
                .build();

        problem.setProperties(null);

        assertThat(problem.getProperties()).isNull();
    }

    @Test
    @DisplayName("Should set type using setter")
    void shouldSetType() {
        ProblemDetail problem = ProblemDetail.builder().build();
        problem.setType(TYPE_URI);

        assertThat(problem.getType()).isEqualTo(TYPE_URI);
    }

    @Test
    @DisplayName("Should set title using setter")
    void shouldSetTitle() {
        ProblemDetail problem = ProblemDetail.builder().build();
        problem.setTitle(TITLE);

        assertThat(problem.getTitle()).isEqualTo(TITLE);
    }

    @Test
    @DisplayName("Should set status using setter")
    void shouldSetStatus() {
        ProblemDetail problem = ProblemDetail.builder().build();
        problem.setStatus(STATUS);

        assertThat(problem.getStatus()).isEqualTo(STATUS);
    }

    @Test
    @DisplayName("Should set detail using setter")
    void shouldSetDetail() {
        ProblemDetail problem = ProblemDetail.builder().build();
        problem.setDetail(DETAIL);

        assertThat(problem.getDetail()).isEqualTo(DETAIL);
    }

    @Test
    @DisplayName("Should set instance using setter")
    void shouldSetInstance() {
        ProblemDetail problem = ProblemDetail.builder().build();
        problem.setInstance(INSTANCE);

        assertThat(problem.getInstance()).isEqualTo(INSTANCE);
    }

    @Test
    @DisplayName("Should set timestamp using setter")
    void shouldSetTimestamp() {
        ProblemDetail problem = ProblemDetail.builder().build();
        problem.setTimestamp(TIMESTAMP);

        assertThat(problem.getTimestamp()).isEqualTo(TIMESTAMP);
    }

    @Test
    @DisplayName("Should support complete RFC 7807 structure")
    void shouldSupportCompleteRFC7807Structure() {
        Map<String, Object> properties = new HashMap<>();
        properties.put("paymentOrderId", "PO123456789");
        properties.put("requestId", "REQ-12345");

        ProblemDetail problem = ProblemDetail.builder()
                .type("https://api.bank.com/problems/duplicate-payment")
                .title("Duplicate Payment")
                .status(409)
                .detail("A payment with this external ID already exists")
                .instance("/api/v1/payment-orders")
                .timestamp(TIMESTAMP)
                .properties(properties)
                .build();

        assertThat(problem.getType()).isEqualTo("https://api.bank.com/problems/duplicate-payment");
        assertThat(problem.getTitle()).isEqualTo("Duplicate Payment");
        assertThat(problem.getStatus()).isEqualTo(409);
        assertThat(problem.getDetail()).isEqualTo("A payment with this external ID already exists");
        assertThat(problem.getInstance()).isEqualTo("/api/v1/payment-orders");
        assertThat(problem.getTimestamp()).isEqualTo(TIMESTAMP);
        assertThat(problem.getProperties())
                .containsEntry("paymentOrderId", "PO123456789")
                .containsEntry("requestId", "REQ-12345");
    }

    @Test
    @DisplayName("Should handle 404 Not Found status")
    void shouldHandle404NotFoundStatus() {
        ProblemDetail problem = ProblemDetail.builder()
                .status(404)
                .title("Not Found")
                .build();

        assertThat(problem.getStatus()).isEqualTo(404);
        assertThat(problem.getTitle()).isEqualTo("Not Found");
    }

    @Test
    @DisplayName("Should handle 409 Conflict status")
    void shouldHandle409ConflictStatus() {
        ProblemDetail problem = ProblemDetail.builder()
                .status(409)
                .title("Conflict")
                .build();

        assertThat(problem.getStatus()).isEqualTo(409);
    }

    @Test
    @DisplayName("Should handle 422 Unprocessable Entity status")
    void shouldHandle422UnprocessableEntityStatus() {
        ProblemDetail problem = ProblemDetail.builder()
                .status(422)
                .title("Unprocessable Entity")
                .build();

        assertThat(problem.getStatus()).isEqualTo(422);
    }

    @Test
    @DisplayName("Should handle 400 Bad Request status")
    void shouldHandle400BadRequestStatus() {
        ProblemDetail problem = ProblemDetail.builder()
                .status(400)
                .title("Bad Request")
                .build();

        assertThat(problem.getStatus()).isEqualTo(400);
    }

    @Test
    @DisplayName("Should handle 500 Internal Server Error status")
    void shouldHandle500InternalServerErrorStatus() {
        ProblemDetail problem = ProblemDetail.builder()
                .status(500)
                .title("Internal Server Error")
                .build();

        assertThat(problem.getStatus()).isEqualTo(500);
    }

    @Test
    @DisplayName("Should support multiple properties")
    void shouldSupportMultipleProperties() {
        Map<String, Object> properties = new HashMap<>();
        properties.put("field1", "value1");
        properties.put("field2", "value2");
        properties.put("field3", 123);
        properties.put("field4", true);

        ProblemDetail problem = ProblemDetail.builder()
                .type(TYPE_URI)
                .properties(properties)
                .build();

        assertThat(problem.getProperties())
                .containsEntry("field1", "value1")
                .containsEntry("field2", "value2")
                .containsEntry("field3", 123)
                .containsEntry("field4", true);
    }

    @Test
    @DisplayName("Should handle complex nested objects in properties")
    void shouldHandleComplexNestedObjectsInProperties() {
        Map<String, Object> nestedMap = new HashMap<>();
        nestedMap.put("nestedKey", "nestedValue");

        Map<String, Object> properties = new HashMap<>();
        properties.put("complex", nestedMap);

        ProblemDetail problem = ProblemDetail.builder()
                .type(TYPE_URI)
                .properties(properties)
                .build();

        assertThat(problem.getProperties())
                .containsKey("complex")
                .extracting("complex")
                .isInstanceOf(Map.class);
    }

    @Test
    @DisplayName("Should create problem for validation errors")
    void shouldCreateProblemForValidationErrors() {
        Map<String, Object> properties = new HashMap<>();
        Map<String, String> validationErrors = new HashMap<>();
        validationErrors.put("amount", "Amount must be positive");
        validationErrors.put("iban", "Invalid IBAN format");
        properties.put("validationErrors", validationErrors);

        ProblemDetail problem = ProblemDetail.builder()
                .type("https://api.bank.com/problems/validation-error")
                .title("Validation Error")
                .status(400)
                .detail("One or more validation errors occurred")
                .properties(properties)
                .build();

        assertThat(problem.getProperties())
                .containsKey("validationErrors");
    }

    @Test
    @DisplayName("Should create problem with additional extension members")
    void shouldCreateProblemWithAdditionalExtensionMembers() {
        Map<String, Object> properties = new HashMap<>();
        properties.put("errorCode", "PAY_001");
        properties.put("retryable", true);
        properties.put("retryAfterSeconds", 60);

        ProblemDetail problem = ProblemDetail.builder()
                .type(TYPE_URI)
                .title(TITLE)
                .status(STATUS)
                .properties(properties)
                .build();

        Map<String, Object> props = problem.getProperties();
        assertThat(props)
                .containsEntry("errorCode", "PAY_001")
                .containsEntry("retryable", true)
                .containsEntry("retryAfterSeconds", 60);
    }

    @Test
    @DisplayName("Should handle empty properties map")
    void shouldHandleEmptyPropertiesMap() {
        Map<String, Object> emptyProperties = new HashMap<>();

        ProblemDetail problem = ProblemDetail.builder()
                .type(TYPE_URI)
                .properties(emptyProperties)
                .build();

        assertThat(problem.getProperties()).isEmpty();
    }

    @Test
    @DisplayName("Should support minimal RFC 7807 object")
    void shouldSupportMinimalRFC7807Object() {
        ProblemDetail problem = ProblemDetail.builder()
                .type(TYPE_URI)
                .status(STATUS)
                .build();

        assertThat(problem)
                .isNotNull()
                .extracting(ProblemDetail::getType, ProblemDetail::getStatus)
                .containsExactly(TYPE_URI, STATUS);

        assertThat(problem.getTitle()).isNull();
        assertThat(problem.getDetail()).isNull();
    }

    @Test
    @DisplayName("Should support optional fields")
    void shouldSupportOptionalFields() {
        ProblemDetail problem = ProblemDetail.builder()
                .type(TYPE_URI)
                .status(STATUS)
                .detail(null)
                .timestamp(null)
                .properties(null)
                .build();

        assertThat(problem.getType()).isEqualTo(TYPE_URI);
        assertThat(problem.getStatus()).isEqualTo(STATUS);
        assertThat(problem.getDetail()).isNull();
        assertThat(problem.getTimestamp()).isNull();
        assertThat(problem.getProperties()).isNull();
    }
}
