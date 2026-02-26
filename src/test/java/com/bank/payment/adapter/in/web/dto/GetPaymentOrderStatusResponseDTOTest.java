package com.bank.payment.adapter.in.web.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

@DisplayName("GetPaymentOrderStatusResponseDTO Tests")
class GetPaymentOrderStatusResponseDTOTest {

    @Test
    @DisplayName("Should create GetPaymentOrderStatusResponseDTO with no-args constructor")
    void testNoArgsConstructor() {
        GetPaymentOrderStatusResponseDTO dto = new GetPaymentOrderStatusResponseDTO();
        
        assertThat(dto).isNotNull();
        assertThat(dto.getPaymentOrderId()).isNull();
        assertThat(dto.getStatus()).isNull();
        assertThat(dto.getLastUpdate()).isNull();
    }

    @Test
    @DisplayName("Should create GetPaymentOrderStatusResponseDTO with all-args constructor")
    void testAllArgsConstructor() {
        String paymentOrderId = "PAY-001";
        String status = "SETTLED";
        LocalDateTime lastUpdate = LocalDateTime.of(2026, 2, 25, 10, 30, 0);
        
        GetPaymentOrderStatusResponseDTO dto = new GetPaymentOrderStatusResponseDTO(
                paymentOrderId, status, lastUpdate);
        
        assertThat(dto).isNotNull();
        assertThat(dto.getPaymentOrderId()).isEqualTo(paymentOrderId);
        assertThat(dto.getStatus()).isEqualTo(status);
        assertThat(dto.getLastUpdate()).isEqualTo(lastUpdate);
    }

    @Test
    @DisplayName("Should create GetPaymentOrderStatusResponseDTO using builder")
    void testBuilder() {
        String paymentOrderId = "PAY-001";
        String status = "SETTLED";
        LocalDateTime lastUpdate = LocalDateTime.of(2026, 2, 25, 10, 30, 0);
        
        GetPaymentOrderStatusResponseDTO dto = GetPaymentOrderStatusResponseDTO.builder()
                .paymentOrderId(paymentOrderId)
                .status(status)
                .lastUpdate(lastUpdate)
                .build();
        
        assertThat(dto).isNotNull();
        assertThat(dto.getPaymentOrderId()).isEqualTo(paymentOrderId);
        assertThat(dto.getStatus()).isEqualTo(status);
        assertThat(dto.getLastUpdate()).isEqualTo(lastUpdate);
    }

    @Test
    @DisplayName("Should set and get payment order id")
    void testSetGetPaymentOrderId() {
        String paymentOrderId = "PAY-001";
        GetPaymentOrderStatusResponseDTO dto = new GetPaymentOrderStatusResponseDTO();
        
        dto.setPaymentOrderId(paymentOrderId);
        
        assertThat(dto.getPaymentOrderId()).isEqualTo(paymentOrderId);
    }

    @Test
    @DisplayName("Should set and get status")
    void testSetGetStatus() {
        String status = "SETTLED";
        GetPaymentOrderStatusResponseDTO dto = new GetPaymentOrderStatusResponseDTO();
        
        dto.setStatus(status);
        
        assertThat(dto.getStatus()).isEqualTo(status);
    }

    @Test
    @DisplayName("Should set and get last update")
    void testSetGetLastUpdate() {
        LocalDateTime lastUpdate = LocalDateTime.of(2026, 2, 25, 10, 30, 0);
        GetPaymentOrderStatusResponseDTO dto = new GetPaymentOrderStatusResponseDTO();
        
        dto.setLastUpdate(lastUpdate);
        
        assertThat(dto.getLastUpdate()).isEqualTo(lastUpdate);
    }

    @Test
    @DisplayName("Should test equals method")
    void testEquals() {
        String paymentOrderId = "PAY-001";
        String status = "SETTLED";
        LocalDateTime lastUpdate = LocalDateTime.of(2026, 2, 25, 10, 30, 0);
        
        GetPaymentOrderStatusResponseDTO dto1 = new GetPaymentOrderStatusResponseDTO(
                paymentOrderId, status, lastUpdate);
        GetPaymentOrderStatusResponseDTO dto2 = new GetPaymentOrderStatusResponseDTO(
                paymentOrderId, status, lastUpdate);
        GetPaymentOrderStatusResponseDTO dto3 = new GetPaymentOrderStatusResponseDTO(
                "PAY-002", status, lastUpdate);
        
        assertThat(dto1)
                .isEqualTo(dto2)
                .isNotEqualTo(dto3)
                .isNotEqualTo(null)
                .isNotEqualTo("not a dto");
    }

    @Test
    @DisplayName("Should test hashCode consistency")
    void testHashCode() {
        String paymentOrderId = "PAY-001";
        String status = "SETTLED";
        LocalDateTime lastUpdate = LocalDateTime.of(2026, 2, 25, 10, 30, 0);
        
        GetPaymentOrderStatusResponseDTO dto1 = new GetPaymentOrderStatusResponseDTO(
                paymentOrderId, status, lastUpdate);
        GetPaymentOrderStatusResponseDTO dto2 = new GetPaymentOrderStatusResponseDTO(
                paymentOrderId, status, lastUpdate);
        
        assertThat(dto1.hashCode()).isEqualTo(dto2.hashCode());
    }

    @Test
    @DisplayName("Should generate toString representation")
    void testToString() {
        String paymentOrderId = "PAY-001";
        GetPaymentOrderStatusResponseDTO dto = new GetPaymentOrderStatusResponseDTO(
                paymentOrderId, "SETTLED", LocalDateTime.now());
        
        String toString = dto.toString();
        
        assertThat(toString)
                .isNotNull()
                .contains("GetPaymentOrderStatusResponseDTO")
                .contains(paymentOrderId);
    }

    @Test
    @DisplayName("Should support builder with null values")
    void testBuilderWithNullValues() {
        GetPaymentOrderStatusResponseDTO dto = GetPaymentOrderStatusResponseDTO.builder().build();
        
        assertThat(dto).isNotNull();
        assertThat(dto.getPaymentOrderId()).isNull();
        assertThat(dto.getStatus()).isNull();
        assertThat(dto.getLastUpdate()).isNull();
    }

    @Test
    @DisplayName("Should support builder with partial values")
    void testBuilderWithPartialValues() {
        String paymentOrderId = "PAY-001";
        
        GetPaymentOrderStatusResponseDTO dto = GetPaymentOrderStatusResponseDTO.builder()
                .paymentOrderId(paymentOrderId)
                .status("PENDING")
                .build();
        
        assertThat(dto.getPaymentOrderId()).isEqualTo(paymentOrderId);
        assertThat(dto.getStatus()).isEqualTo("PENDING");
        assertThat(dto.getLastUpdate()).isNull();
    }

    @Test
    @DisplayName("Should handle different status values")
    void testDifferentStatusValues() {
        String paymentOrderId = "PAY-001";
        LocalDateTime lastUpdate = LocalDateTime.now();
        
        String[] statuses = {"PENDING", "PROCESSING", "SETTLED", "FAILED", "CANCELLED"};
        
        for (String status : statuses) {
            GetPaymentOrderStatusResponseDTO dto = GetPaymentOrderStatusResponseDTO.builder()
                    .paymentOrderId(paymentOrderId)
                    .status(status)
                    .lastUpdate(lastUpdate)
                    .build();
            
            assertThat(dto.getStatus()).isEqualTo(status);
        }
    }

    @Test
    @DisplayName("Should handle LocalDateTime edge cases")
    void testLocalDateTimeEdgeCases() {
        String paymentOrderId = "PAY-001";
        String status = "SETTLED";
        
        LocalDateTime midnight = LocalDateTime.of(2026, 2, 25, 0, 0, 0);
        LocalDateTime endOfDay = LocalDateTime.of(2026, 2, 25, 23, 59, 59);
        
        GetPaymentOrderStatusResponseDTO dto1 = GetPaymentOrderStatusResponseDTO.builder()
                .paymentOrderId(paymentOrderId)
                .status(status)
                .lastUpdate(midnight)
                .build();
        
        GetPaymentOrderStatusResponseDTO dto2 = GetPaymentOrderStatusResponseDTO.builder()
                .paymentOrderId(paymentOrderId)
                .status(status)
                .lastUpdate(endOfDay)
                .build();
        
        assertThat(dto1.getLastUpdate()).isEqualTo(midnight);
        assertThat(dto2.getLastUpdate()).isEqualTo(endOfDay);
        assertThat(dto1).isNotEqualTo(dto2);
    }
}
