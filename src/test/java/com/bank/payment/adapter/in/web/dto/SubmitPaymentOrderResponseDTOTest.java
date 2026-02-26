package com.bank.payment.adapter.in.web.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

@DisplayName("SubmitPaymentOrderResponseDTO Tests")
class SubmitPaymentOrderResponseDTOTest {

    @Test
    @DisplayName("Should create SubmitPaymentOrderResponseDTO with no-args constructor")
    void testNoArgsConstructor() {
        SubmitPaymentOrderResponseDTO dto = new SubmitPaymentOrderResponseDTO();
        
        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isNull();
        assertThat(dto.getExternalId()).isNull();
        assertThat(dto.getStatus()).isNull();
        assertThat(dto.getStatusDate()).isNull();
    }

    @Test
    @DisplayName("Should create SubmitPaymentOrderResponseDTO with all-args constructor")
    void testAllArgsConstructor() {
        String id = "PAY-001";
        String externalId = "EXT-001";
        String status = "PENDING";
        LocalDateTime statusDate = LocalDateTime.of(2026, 2, 25, 10, 30, 0);
        
        SubmitPaymentOrderResponseDTO dto = new SubmitPaymentOrderResponseDTO(
                id, externalId, status, statusDate);
        
        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(id);
        assertThat(dto.getExternalId()).isEqualTo(externalId);
        assertThat(dto.getStatus()).isEqualTo(status);
        assertThat(dto.getStatusDate()).isEqualTo(statusDate);
    }

    @Test
    @DisplayName("Should create SubmitPaymentOrderResponseDTO using builder")
    void testBuilder() {
        String id = "PAY-001";
        String externalId = "EXT-001";
        String status = "PENDING";
        LocalDateTime statusDate = LocalDateTime.of(2026, 2, 25, 10, 30, 0);
        
        SubmitPaymentOrderResponseDTO dto = SubmitPaymentOrderResponseDTO.builder()
                .id(id)
                .externalId(externalId)
                .status(status)
                .statusDate(statusDate)
                .build();
        
        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(id);
        assertThat(dto.getExternalId()).isEqualTo(externalId);
        assertThat(dto.getStatus()).isEqualTo(status);
        assertThat(dto.getStatusDate()).isEqualTo(statusDate);
    }

    @Test
    @DisplayName("Should set and get id")
    void testSetGetId() {
        String id = "PAY-001";
        SubmitPaymentOrderResponseDTO dto = new SubmitPaymentOrderResponseDTO();
        
        dto.setId(id);
        
        assertThat(dto.getId()).isEqualTo(id);
    }

    @Test
    @DisplayName("Should set and get external id")
    void testSetGetExternalId() {
        String externalId = "EXT-001";
        SubmitPaymentOrderResponseDTO dto = new SubmitPaymentOrderResponseDTO();
        
        dto.setExternalId(externalId);
        
        assertThat(dto.getExternalId()).isEqualTo(externalId);
    }

    @Test
    @DisplayName("Should set and get status")
    void testSetGetStatus() {
        String status = "PENDING";
        SubmitPaymentOrderResponseDTO dto = new SubmitPaymentOrderResponseDTO();
        
        dto.setStatus(status);
        
        assertThat(dto.getStatus()).isEqualTo(status);
    }

    @Test
    @DisplayName("Should set and get status date")
    void testSetGetStatusDate() {
        LocalDateTime statusDate = LocalDateTime.of(2026, 2, 25, 10, 30, 0);
        SubmitPaymentOrderResponseDTO dto = new SubmitPaymentOrderResponseDTO();
        
        dto.setStatusDate(statusDate);
        
        assertThat(dto.getStatusDate()).isEqualTo(statusDate);
    }

    @Test
    @DisplayName("Should test equals method")
    void testEquals() {
        String id = "PAY-001";
        String externalId = "EXT-001";
        String status = "PENDING";
        LocalDateTime statusDate = LocalDateTime.of(2026, 2, 25, 10, 30, 0);
        
        SubmitPaymentOrderResponseDTO dto1 = new SubmitPaymentOrderResponseDTO(
                id, externalId, status, statusDate);
        SubmitPaymentOrderResponseDTO dto2 = new SubmitPaymentOrderResponseDTO(
                id, externalId, status, statusDate);
        SubmitPaymentOrderResponseDTO dto3 = new SubmitPaymentOrderResponseDTO(
                "PAY-002", externalId, status, statusDate);
        
        assertThat(dto1)
                .isEqualTo(dto2)
                .isNotEqualTo(dto3)
                .isNotEqualTo(null)
                .isNotEqualTo("not a dto");
    }

    @Test
    @DisplayName("Should test hashCode consistency")
    void testHashCode() {
        String id = "PAY-001";
        String externalId = "EXT-001";
        String status = "PENDING";
        LocalDateTime statusDate = LocalDateTime.of(2026, 2, 25, 10, 30, 0);
        
        SubmitPaymentOrderResponseDTO dto1 = new SubmitPaymentOrderResponseDTO(
                id, externalId, status, statusDate);
        SubmitPaymentOrderResponseDTO dto2 = new SubmitPaymentOrderResponseDTO(
                id, externalId, status, statusDate);
        
        assertThat(dto1.hashCode()).isEqualTo(dto2.hashCode());
    }

    @Test
    @DisplayName("Should generate toString representation")
    void testToString() {
        String id = "PAY-001";
        SubmitPaymentOrderResponseDTO dto = new SubmitPaymentOrderResponseDTO(
                id, "EXT-001", "PENDING", LocalDateTime.now());
        
        String toString = dto.toString();
        
        assertThat(toString)
                .isNotNull()
                .contains("SubmitPaymentOrderResponseDTO")
                .contains(id);
    }

    @Test
    @DisplayName("Should support builder with null values")
    void testBuilderWithNullValues() {
        SubmitPaymentOrderResponseDTO dto = SubmitPaymentOrderResponseDTO.builder().build();
        
        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isNull();
        assertThat(dto.getExternalId()).isNull();
        assertThat(dto.getStatus()).isNull();
        assertThat(dto.getStatusDate()).isNull();
    }

    @Test
    @DisplayName("Should handle LocalDateTime correctly")
    void testLocalDateTime() {
        LocalDateTime dateTime = LocalDateTime.of(2026, 2, 25, 14, 45, 30);
        SubmitPaymentOrderResponseDTO dto = SubmitPaymentOrderResponseDTO.builder()
                .statusDate(dateTime)
                .build();
        
        assertThat(dto.getStatusDate())
                .isNotNull()
                .isEqualTo(dateTime);
    }
    
    @Test
    @DisplayName("Should test equals with different externalId")
    void testEquals_DifferentExternalId() {
    LocalDateTime dateTime = LocalDateTime.now();
    SubmitPaymentOrderResponseDTO dto1 = new SubmitPaymentOrderResponseDTO(
        "PAY-001", "EXT-001", "PENDING", dateTime);
    SubmitPaymentOrderResponseDTO dto2 = new SubmitPaymentOrderResponseDTO(
        "PAY-001", "EXT-002", "PENDING", dateTime);
        
    assertThat(dto1).isNotEqualTo(dto2);
    }

    @Test
    @DisplayName("Should test equals with different status")
    void testEquals_DifferentStatus() {
    LocalDateTime dateTime = LocalDateTime.now();
    SubmitPaymentOrderResponseDTO dto1 = new SubmitPaymentOrderResponseDTO(
        "PAY-001", "EXT-001", "PENDING", dateTime);
    SubmitPaymentOrderResponseDTO dto2 = new SubmitPaymentOrderResponseDTO(
        "PAY-001", "EXT-001", "COMPLETED", dateTime);
        
    assertThat(dto1).isNotEqualTo(dto2);
    }

    @Test
    @DisplayName("Should test equals with different statusDate")
    void testEquals_DifferentStatusDate() {
    LocalDateTime dateTime1 = LocalDateTime.of(2026, 1, 1, 10, 0);
    LocalDateTime dateTime2 = LocalDateTime.of(2026, 1, 2, 10, 0);
        
    SubmitPaymentOrderResponseDTO dto1 = new SubmitPaymentOrderResponseDTO(
        "PAY-001", "EXT-001", "PENDING", dateTime1);
    SubmitPaymentOrderResponseDTO dto2 = new SubmitPaymentOrderResponseDTO(
        "PAY-001", "EXT-001", "PENDING", dateTime2);
        
    assertThat(dto1).isNotEqualTo(dto2);
    }

    @Test
    @DisplayName("Should test equals with same instance")
    void testEquals_SameInstance() {
    SubmitPaymentOrderResponseDTO dto = new SubmitPaymentOrderResponseDTO(
        "PAY-001", "EXT-001", "PENDING", LocalDateTime.now());
        
    assertThat(dto).isEqualTo(dto);
    }

    @Test
    @DisplayName("Should test equals with all null fields")
    void testEquals_AllNullFields() {
    SubmitPaymentOrderResponseDTO dto1 = new SubmitPaymentOrderResponseDTO(null, null, null, null);
    SubmitPaymentOrderResponseDTO dto2 = new SubmitPaymentOrderResponseDTO(null, null, null, null);
        
    assertThat(dto1).isEqualTo(dto2);
    assertThat(dto1.hashCode()).isEqualTo(dto2.hashCode());
    }

    @Test
    @DisplayName("Should test equals with one field null vs non-null for id")
    void testEquals_OneFieldNullVsNonNull_Id() {
    LocalDateTime dateTime = LocalDateTime.now();
    SubmitPaymentOrderResponseDTO dto1 = new SubmitPaymentOrderResponseDTO(
        null, "EXT-001", "PENDING", dateTime);
    SubmitPaymentOrderResponseDTO dto2 = new SubmitPaymentOrderResponseDTO(
        "PAY-001", "EXT-001", "PENDING", dateTime);
        
    assertThat(dto1).isNotEqualTo(dto2);
    }

    @Test
    @DisplayName("Should test equals with one field null vs non-null for externalId")
    void testEquals_OneFieldNullVsNonNull_ExternalId() {
    LocalDateTime dateTime = LocalDateTime.now();
    SubmitPaymentOrderResponseDTO dto1 = new SubmitPaymentOrderResponseDTO(
        "PAY-001", null, "PENDING", dateTime);
    SubmitPaymentOrderResponseDTO dto2 = new SubmitPaymentOrderResponseDTO(
        "PAY-001", "EXT-001", "PENDING", dateTime);
        
    assertThat(dto1).isNotEqualTo(dto2);
    }

    @Test
    @DisplayName("Should test equals with one field null vs non-null for status")
    void testEquals_OneFieldNullVsNonNull_Status() {
    LocalDateTime dateTime = LocalDateTime.now();
    SubmitPaymentOrderResponseDTO dto1 = new SubmitPaymentOrderResponseDTO(
        "PAY-001", "EXT-001", null, dateTime);
    SubmitPaymentOrderResponseDTO dto2 = new SubmitPaymentOrderResponseDTO(
        "PAY-001", "EXT-001", "PENDING", dateTime);
        
    assertThat(dto1).isNotEqualTo(dto2);
    }

    @Test
    @DisplayName("Should test equals with one field null vs non-null for statusDate")
    void testEquals_OneFieldNullVsNonNull_StatusDate() {
    SubmitPaymentOrderResponseDTO dto1 = new SubmitPaymentOrderResponseDTO(
        "PAY-001", "EXT-001", "PENDING", null);
    SubmitPaymentOrderResponseDTO dto2 = new SubmitPaymentOrderResponseDTO(
        "PAY-001", "EXT-001", "PENDING", LocalDateTime.now());
        
    assertThat(dto1).isNotEqualTo(dto2);
    }

    @Test
    @DisplayName("Should test hashCode with different values")
    void testHashCode_DifferentValues() {
    LocalDateTime dateTime = LocalDateTime.now();
    SubmitPaymentOrderResponseDTO dto1 = new SubmitPaymentOrderResponseDTO(
        "PAY-001", "EXT-001", "PENDING", dateTime);
    SubmitPaymentOrderResponseDTO dto2 = new SubmitPaymentOrderResponseDTO(
        "PAY-002", "EXT-002", "COMPLETED", dateTime);
        
    assertThat(dto1.hashCode()).isNotEqualTo(dto2.hashCode());
    }

    @Test
    @DisplayName("Should test hashCode with null fields")
    void testHashCode_WithNullFields() {
    SubmitPaymentOrderResponseDTO dto = new SubmitPaymentOrderResponseDTO(null, null, null, null);
        
    assertThat(dto.hashCode()).isNotNull();
    }

    @Test
    @DisplayName("Should test toString with null fields")
    void testToString_WithNullFields() {
    SubmitPaymentOrderResponseDTO dto = new SubmitPaymentOrderResponseDTO(null, null, null, null);
        
    String toString = dto.toString();
        
    assertThat(toString).isNotNull().contains("SubmitPaymentOrderResponseDTO");
    }

    @Test
    @DisplayName("Should test toString contains all non-null fields")
    void testToString_ContainsAllFields() {
    String id = "PAY-001";
    String externalId = "EXT-001";
    String status = "PENDING";
        
    SubmitPaymentOrderResponseDTO dto = new SubmitPaymentOrderResponseDTO(
        id, externalId, status, LocalDateTime.now());
        
    String toString = dto.toString();
        
    assertThat(toString)
        .contains(id)
        .contains(externalId)
        .contains(status);
    }
}
