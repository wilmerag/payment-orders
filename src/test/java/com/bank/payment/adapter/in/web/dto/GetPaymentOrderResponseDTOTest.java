package com.bank.payment.adapter.in.web.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

@DisplayName("GetPaymentOrderResponseDTO Tests")
class GetPaymentOrderResponseDTOTest {

    @Test
    @DisplayName("Should create GetPaymentOrderResponseDTO with no-args constructor")
    void testNoArgsConstructor() {
        GetPaymentOrderResponseDTO dto = new GetPaymentOrderResponseDTO();
        
        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isNull();
        assertThat(dto.getExternalId()).isNull();
        assertThat(dto.getDebtorAccount()).isNull();
        assertThat(dto.getCreditorAccount()).isNull();
        assertThat(dto.getInstructedAmount()).isNull();
        assertThat(dto.getDescription()).isNull();
        assertThat(dto.getStatus()).isNull();
        assertThat(dto.getStatusDate()).isNull();
    }

    @Test
    @DisplayName("Should create GetPaymentOrderResponseDTO with all-args constructor")
    void testAllArgsConstructor() {
        String id = "PAY-001";
        String externalId = "EXT-001";
        AccountDTO debtor = new AccountDTO("ES9121000418450200051332");
        AccountDTO creditor = new AccountDTO("ES9121000418450200051333");
        InstructedAmountDTO amount = new InstructedAmountDTO(new BigDecimal("150.50"), "EUR");
        String description = "Payment description";
        String status = "SETTLED";
        LocalDateTime statusDate = LocalDateTime.of(2026, 2, 25, 10, 30, 0);
        
        GetPaymentOrderResponseDTO dto = new GetPaymentOrderResponseDTO(
                id, externalId, debtor, creditor, amount, description, status, statusDate);
        
        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(id);
        assertThat(dto.getExternalId()).isEqualTo(externalId);
        assertThat(dto.getDebtorAccount()).isEqualTo(debtor);
        assertThat(dto.getCreditorAccount()).isEqualTo(creditor);
        assertThat(dto.getInstructedAmount()).isEqualTo(amount);
        assertThat(dto.getDescription()).isEqualTo(description);
        assertThat(dto.getStatus()).isEqualTo(status);
        assertThat(dto.getStatusDate()).isEqualTo(statusDate);
    }

    @Test
    @DisplayName("Should create GetPaymentOrderResponseDTO using builder")
    void testBuilder() {
        String id = "PAY-001";
        String externalId = "EXT-001";
        AccountDTO debtor = new AccountDTO("ES9121000418450200051332");
        AccountDTO creditor = new AccountDTO("ES9121000418450200051333");
        InstructedAmountDTO amount = new InstructedAmountDTO(new BigDecimal("150.50"), "EUR");
        String description = "Payment description";
        String status = "SETTLED";
        LocalDateTime statusDate = LocalDateTime.of(2026, 2, 25, 10, 30, 0);
        
        GetPaymentOrderResponseDTO dto = GetPaymentOrderResponseDTO.builder()
                .id(id)
                .externalId(externalId)
                .debtorAccount(debtor)
                .creditorAccount(creditor)
                .instructedAmount(amount)
                .description(description)
                .status(status)
                .statusDate(statusDate)
                .build();
        
        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(id);
        assertThat(dto.getExternalId()).isEqualTo(externalId);
        assertThat(dto.getDebtorAccount()).isEqualTo(debtor);
        assertThat(dto.getCreditorAccount()).isEqualTo(creditor);
        assertThat(dto.getInstructedAmount()).isEqualTo(amount);
        assertThat(dto.getDescription()).isEqualTo(description);
        assertThat(dto.getStatus()).isEqualTo(status);
        assertThat(dto.getStatusDate()).isEqualTo(statusDate);
    }

    @Test
    @DisplayName("Should set and get id")
    void testSetGetId() {
        String id = "PAY-001";
        GetPaymentOrderResponseDTO dto = new GetPaymentOrderResponseDTO();
        
        dto.setId(id);
        
        assertThat(dto.getId()).isEqualTo(id);
    }

    @Test
    @DisplayName("Should set and get external id")
    void testSetGetExternalId() {
        String externalId = "EXT-001";
        GetPaymentOrderResponseDTO dto = new GetPaymentOrderResponseDTO();
        
        dto.setExternalId(externalId);
        
        assertThat(dto.getExternalId()).isEqualTo(externalId);
    }

    @Test
    @DisplayName("Should set and get debtor account")
    void testSetGetDebtorAccount() {
        AccountDTO debtor = new AccountDTO("ES9121000418450200051332");
        GetPaymentOrderResponseDTO dto = new GetPaymentOrderResponseDTO();
        
        dto.setDebtorAccount(debtor);
        
        assertThat(dto.getDebtorAccount()).isEqualTo(debtor);
    }

    @Test
    @DisplayName("Should set and get creditor account")
    void testSetGetCreditorAccount() {
        AccountDTO creditor = new AccountDTO("ES9121000418450200051333");
        GetPaymentOrderResponseDTO dto = new GetPaymentOrderResponseDTO();
        
        dto.setCreditorAccount(creditor);
        
        assertThat(dto.getCreditorAccount()).isEqualTo(creditor);
    }

    @Test
    @DisplayName("Should set and get instructed amount")
    void testSetGetInstructedAmount() {
        InstructedAmountDTO amount = new InstructedAmountDTO(new BigDecimal("150.50"), "EUR");
        GetPaymentOrderResponseDTO dto = new GetPaymentOrderResponseDTO();
        
        dto.setInstructedAmount(amount);
        
        assertThat(dto.getInstructedAmount()).isEqualTo(amount);
    }

    @Test
    @DisplayName("Should set and get description")
    void testSetGetDescription() {
        String description = "Payment description";
        GetPaymentOrderResponseDTO dto = new GetPaymentOrderResponseDTO();
        
        dto.setDescription(description);
        
        assertThat(dto.getDescription()).isEqualTo(description);
    }

    @Test
    @DisplayName("Should set and get status")
    void testSetGetStatus() {
        String status = "SETTLED";
        GetPaymentOrderResponseDTO dto = new GetPaymentOrderResponseDTO();
        
        dto.setStatus(status);
        
        assertThat(dto.getStatus()).isEqualTo(status);
    }

    @Test
    @DisplayName("Should set and get status date")
    void testSetGetStatusDate() {
        LocalDateTime statusDate = LocalDateTime.of(2026, 2, 25, 10, 30, 0);
        GetPaymentOrderResponseDTO dto = new GetPaymentOrderResponseDTO();
        
        dto.setStatusDate(statusDate);
        
        assertThat(dto.getStatusDate()).isEqualTo(statusDate);
    }

    @Test
    @DisplayName("Should test equals method")
    void testEquals() {
        String id = "PAY-001";
        String externalId = "EXT-001";
        GetPaymentOrderResponseDTO dto1 = new GetPaymentOrderResponseDTO(
                id, externalId, null, null, null, "Desc", "SETTLED", LocalDateTime.now());
        GetPaymentOrderResponseDTO dto2 = new GetPaymentOrderResponseDTO(
                id, externalId, null, null, null, "Desc", "SETTLED", dto1.getStatusDate());
        GetPaymentOrderResponseDTO dto3 = new GetPaymentOrderResponseDTO(
                "PAY-002", externalId, null, null, null, "Desc", "SETTLED", LocalDateTime.now());
        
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
        LocalDateTime statusDate = LocalDateTime.of(2026, 2, 25, 10, 30, 0);
        
        GetPaymentOrderResponseDTO dto1 = new GetPaymentOrderResponseDTO(
                id, externalId, null, null, null, "Desc", "SETTLED", statusDate);
        GetPaymentOrderResponseDTO dto2 = new GetPaymentOrderResponseDTO(
                id, externalId, null, null, null, "Desc", "SETTLED", statusDate);
        
        assertThat(dto1.hashCode()).isEqualTo(dto2.hashCode());
    }

    @Test
    @DisplayName("Should generate toString representation")
    void testToString() {
        String id = "PAY-001";
        GetPaymentOrderResponseDTO dto = new GetPaymentOrderResponseDTO(
                id, "EXT-001", null, null, null, "Description", "SETTLED", LocalDateTime.now());
        
        String toString = dto.toString();
        
        assertThat(toString)
                .isNotNull()
                .contains("GetPaymentOrderResponseDTO")
                .contains(id);
    }

    @Test
    @DisplayName("Should support builder with partial values")
    void testBuilderWithPartialValues() {
        String id = "PAY-001";
        AccountDTO debtor = new AccountDTO("ES9121000418450200051332");
        
        GetPaymentOrderResponseDTO dto = GetPaymentOrderResponseDTO.builder()
                .id(id)
                .debtorAccount(debtor)
                .build();
        
        assertThat(dto.getId()).isEqualTo(id);
        assertThat(dto.getDebtorAccount()).isEqualTo(debtor);
        assertThat(dto.getExternalId()).isNull();
        assertThat(dto.getCreditorAccount()).isNull();
    }

    @Test
    @DisplayName("Should handle complex nested DTOs")
    void testComplexNestedDTOs() {
        AccountDTO debtor = new AccountDTO("ES9121000418450200051332");
        AccountDTO creditor = new AccountDTO("ES9121000418450200051333");
        InstructedAmountDTO amount = new InstructedAmountDTO(new BigDecimal("999.99"), "EUR");
        
        GetPaymentOrderResponseDTO dto = GetPaymentOrderResponseDTO.builder()
                .id("PAY-001")
                .debtorAccount(debtor)
                .creditorAccount(creditor)
                .instructedAmount(amount)
                .build();
        
        assertThat(dto.getDebtorAccount().getIban()).isEqualTo("ES9121000418450200051332");
        assertThat(dto.getCreditorAccount().getIban()).isEqualTo("ES9121000418450200051333");
        assertThat(dto.getInstructedAmount().getAmount()).isEqualByComparingTo(new BigDecimal("999.99"));
        assertThat(dto.getInstructedAmount().getCurrency()).isEqualTo("EUR");
    }
    
    @Test
    @DisplayName("Should test equals with different externalId")
    void testEquals_DifferentExternalId() {
        LocalDateTime now = LocalDateTime.now();
        GetPaymentOrderResponseDTO dto1 = new GetPaymentOrderResponseDTO(
                "PAY-001", "EXT-001", null, null, null, null, null, now);
        GetPaymentOrderResponseDTO dto2 = new GetPaymentOrderResponseDTO(
                "PAY-001", "EXT-002", null, null, null, null, null, now);
        
        assertThat(dto1).isNotEqualTo(dto2);
    }

    @Test
    @DisplayName("Should test equals with different debtorAccount")
    void testEquals_DifferentDebtorAccount() {
        AccountDTO debtor1 = new AccountDTO("ES9121000418450200051332");
        AccountDTO debtor2 = new AccountDTO("ES9121000418450200051333");
        LocalDateTime now = LocalDateTime.now();
        
        GetPaymentOrderResponseDTO dto1 = new GetPaymentOrderResponseDTO(
                "PAY-001", "EXT-001", debtor1, null, null, null, null, now);
        GetPaymentOrderResponseDTO dto2 = new GetPaymentOrderResponseDTO(
                "PAY-001", "EXT-001", debtor2, null, null, null, null, now);
        
        assertThat(dto1).isNotEqualTo(dto2);
    }

    @Test
    @DisplayName("Should test equals with different creditorAccount")
    void testEquals_DifferentCreditorAccount() {
        AccountDTO creditor1 = new AccountDTO("ES9121000418450200051332");
        AccountDTO creditor2 = new AccountDTO("ES9121000418450200051333");
        LocalDateTime now = LocalDateTime.now();
        
        GetPaymentOrderResponseDTO dto1 = new GetPaymentOrderResponseDTO(
                "PAY-001", "EXT-001", null, creditor1, null, null, null, now);
        GetPaymentOrderResponseDTO dto2 = new GetPaymentOrderResponseDTO(
                "PAY-001", "EXT-001", null, creditor2, null, null, null, now);
        
        assertThat(dto1).isNotEqualTo(dto2);
    }

    @Test
    @DisplayName("Should test equals with different instructedAmount")
    void testEquals_DifferentInstructedAmount() {
        InstructedAmountDTO amount1 = new InstructedAmountDTO(new BigDecimal("100.00"), "EUR");
        InstructedAmountDTO amount2 = new InstructedAmountDTO(new BigDecimal("200.00"), "EUR");
        LocalDateTime now = LocalDateTime.now();
        
        GetPaymentOrderResponseDTO dto1 = new GetPaymentOrderResponseDTO(
                "PAY-001", "EXT-001", null, null, amount1, null, null, now);
        GetPaymentOrderResponseDTO dto2 = new GetPaymentOrderResponseDTO(
                "PAY-001", "EXT-001", null, null, amount2, null, null, now);
        
        assertThat(dto1).isNotEqualTo(dto2);
    }

    @Test
    @DisplayName("Should test equals with different description")
    void testEquals_DifferentDescription() {
        LocalDateTime now = LocalDateTime.now();
        GetPaymentOrderResponseDTO dto1 = new GetPaymentOrderResponseDTO(
                "PAY-001", "EXT-001", null, null, null, "Description 1", null, now);
        GetPaymentOrderResponseDTO dto2 = new GetPaymentOrderResponseDTO(
                "PAY-001", "EXT-001", null, null, null, "Description 2", null, now);
        
        assertThat(dto1).isNotEqualTo(dto2);
    }

    @Test
    @DisplayName("Should test equals with different statusDate")
    void testEquals_DifferentStatusDate() {
        LocalDateTime now1 = LocalDateTime.of(2026, 1, 1, 10, 0);
        LocalDateTime now2 = LocalDateTime.of(2026, 1, 2, 10, 0);
        
        GetPaymentOrderResponseDTO dto1 = new GetPaymentOrderResponseDTO(
                "PAY-001", "EXT-001", null, null, null, null, null, now1);
        GetPaymentOrderResponseDTO dto2 = new GetPaymentOrderResponseDTO(
                "PAY-001", "EXT-001", null, null, null, null, null, now2);
        
        assertThat(dto1).isNotEqualTo(dto2);
    }

    @Test
    @DisplayName("Should test equals with same instance")
    void testEquals_SameInstance() {
        GetPaymentOrderResponseDTO dto = new GetPaymentOrderResponseDTO(
                "PAY-001", "EXT-001", null, null, null, null, null, LocalDateTime.now());
        
        assertThat(dto).isEqualTo(dto);
    }

    @Test
    @DisplayName("Should test equals with all null fields")
    void testEquals_AllNullFields() {
        GetPaymentOrderResponseDTO dto1 = new GetPaymentOrderResponseDTO(null, null, null, null, null, null, null, null);
        GetPaymentOrderResponseDTO dto2 = new GetPaymentOrderResponseDTO(null, null, null, null, null, null, null, null);
        
        assertThat(dto1).isEqualTo(dto2);
        assertThat(dto1.hashCode()).isEqualTo(dto2.hashCode());
    }

    @Test
    @DisplayName("Should test equals with one field null vs non-null")
    void testEquals_OneFieldNullVsNonNull() {
        LocalDateTime now = LocalDateTime.now();
        GetPaymentOrderResponseDTO dto1 = new GetPaymentOrderResponseDTO(
                "PAY-001", null, null, null, null, null, null, now);
        GetPaymentOrderResponseDTO dto2 = new GetPaymentOrderResponseDTO(
                "PAY-001", "EXT-001", null, null, null, null, null, now);
        
        assertThat(dto1).isNotEqualTo(dto2);
    }

    @Test
    @DisplayName("Should test equals with nested null debtorAccount")
    void testEquals_NestedNullDebtorAccount() {
        LocalDateTime now = LocalDateTime.now();
        GetPaymentOrderResponseDTO dto1 = new GetPaymentOrderResponseDTO(
                "PAY-001", "EXT-001", null, null, null, null, null, now);
        GetPaymentOrderResponseDTO dto2 = new GetPaymentOrderResponseDTO(
                "PAY-001", "EXT-001", new AccountDTO("ES9121000418450200051332"), null, null, null, null, now);
        
        assertThat(dto1).isNotEqualTo(dto2);
    }

    @Test
    @DisplayName("Should test equals with nested null creditorAccount")
    void testEquals_NestedNullCreditorAccount() {
        LocalDateTime now = LocalDateTime.now();
        GetPaymentOrderResponseDTO dto1 = new GetPaymentOrderResponseDTO(
                "PAY-001", "EXT-001", null, null, null, null, null, now);
        GetPaymentOrderResponseDTO dto2 = new GetPaymentOrderResponseDTO(
                "PAY-001", "EXT-001", null, new AccountDTO("ES9121000418450200051332"), null, null, null, now);
        
        assertThat(dto1).isNotEqualTo(dto2);
    }

    @Test
    @DisplayName("Should test equals with nested null instructedAmount")
    void testEquals_NestedNullInstructedAmount() {
        LocalDateTime now = LocalDateTime.now();
        GetPaymentOrderResponseDTO dto1 = new GetPaymentOrderResponseDTO(
                "PAY-001", "EXT-001", null, null, null, null, null, now);
        GetPaymentOrderResponseDTO dto2 = new GetPaymentOrderResponseDTO(
                "PAY-001", "EXT-001", null, null, new InstructedAmountDTO(new BigDecimal("100.00"), "EUR"), null, null, now);
        
        assertThat(dto1).isNotEqualTo(dto2);
    }

    @Test
    @DisplayName("Should test hashCode with different values")
    void testHashCode_DifferentValues() {
        LocalDateTime now = LocalDateTime.now();
        GetPaymentOrderResponseDTO dto1 = new GetPaymentOrderResponseDTO(
                "PAY-001", "EXT-001", null, null, null, "Desc1", "PENDING", now);
        GetPaymentOrderResponseDTO dto2 = new GetPaymentOrderResponseDTO(
                "PAY-002", "EXT-002", null, null, null, "Desc2", "COMPLETED", now);
        
        assertThat(dto1.hashCode()).isNotEqualTo(dto2.hashCode());
    }

    @Test
    @DisplayName("Should test hashCode with null fields")
    void testHashCode_WithNullFields() {
        GetPaymentOrderResponseDTO dto = new GetPaymentOrderResponseDTO(null, null, null, null, null, null, null, null);
        
        assertThat(dto.hashCode()).isNotNull();
    }

    @Test
    @DisplayName("Should test toString with null fields")
    void testToString_WithNullFields() {
        GetPaymentOrderResponseDTO dto = new GetPaymentOrderResponseDTO(null, null, null, null, null, null, null, null);
        
        String toString = dto.toString();
        
        assertThat(toString).isNotNull().contains("GetPaymentOrderResponseDTO");
    }
}
