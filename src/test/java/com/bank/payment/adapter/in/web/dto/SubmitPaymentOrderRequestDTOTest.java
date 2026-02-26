package com.bank.payment.adapter.in.web.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

@DisplayName("SubmitPaymentOrderRequestDTO Tests")
class SubmitPaymentOrderRequestDTOTest {

    @Test
    @DisplayName("Should create SubmitPaymentOrderRequestDTO with no-args constructor")
    void testNoArgsConstructor() {
        SubmitPaymentOrderRequestDTO dto = new SubmitPaymentOrderRequestDTO();
        
        assertThat(dto).isNotNull();
        assertThat(dto.getExternalReference()).isNull();
        assertThat(dto.getDebtorAccount()).isNull();
        assertThat(dto.getCreditorAccount()).isNull();
        assertThat(dto.getInstructedAmount()).isNull();
        assertThat(dto.getRemittanceInformation()).isNull();
        assertThat(dto.getRequestedExecutionDate()).isNull();
    }

    @Test
    @DisplayName("Should create SubmitPaymentOrderRequestDTO with all-args constructor")
    void testAllArgsConstructor() {
        String externalRef = "REF001";
        AccountDTO debtor = new AccountDTO("ES9121000418450200051332");
        AccountDTO creditor = new AccountDTO("ES9121000418450200051333");
        InstructedAmountDTO amount = new InstructedAmountDTO(new BigDecimal("150.50"), "EUR");
        String remittance = "Payment for services";
        LocalDate execDate = LocalDate.of(2026, 3, 1);
        
        SubmitPaymentOrderRequestDTO dto = new SubmitPaymentOrderRequestDTO(
                externalRef, debtor, creditor, amount, remittance, execDate);
        
        assertThat(dto).isNotNull();
        assertThat(dto.getExternalReference()).isEqualTo(externalRef);
        assertThat(dto.getDebtorAccount()).isEqualTo(debtor);
        assertThat(dto.getCreditorAccount()).isEqualTo(creditor);
        assertThat(dto.getInstructedAmount()).isEqualTo(amount);
        assertThat(dto.getRemittanceInformation()).isEqualTo(remittance);
        assertThat(dto.getRequestedExecutionDate()).isEqualTo(execDate);
    }

    @Test
    @DisplayName("Should create SubmitPaymentOrderRequestDTO using builder")
    void testBuilder() {
        String externalRef = "REF001";
        AccountDTO debtor = new AccountDTO("ES9121000418450200051332");
        AccountDTO creditor = new AccountDTO("ES9121000418450200051333");
        InstructedAmountDTO amount = new InstructedAmountDTO(new BigDecimal("150.50"), "EUR");
        String remittance = "Payment for services";
        LocalDate execDate = LocalDate.of(2026, 3, 1);
        
        SubmitPaymentOrderRequestDTO dto = SubmitPaymentOrderRequestDTO.builder()
                .externalReference(externalRef)
                .debtorAccount(debtor)
                .creditorAccount(creditor)
                .instructedAmount(amount)
                .remittanceInformation(remittance)
                .requestedExecutionDate(execDate)
                .build();
        
        assertThat(dto).isNotNull();
        assertThat(dto.getExternalReference()).isEqualTo(externalRef);
        assertThat(dto.getDebtorAccount()).isEqualTo(debtor);
        assertThat(dto.getCreditorAccount()).isEqualTo(creditor);
        assertThat(dto.getInstructedAmount()).isEqualTo(amount);
        assertThat(dto.getRemittanceInformation()).isEqualTo(remittance);
        assertThat(dto.getRequestedExecutionDate()).isEqualTo(execDate);
    }

    @Test
    @DisplayName("Should set and get external reference")
    void testSetGetExternalReference() {
        String externalRef = "REF001";
        SubmitPaymentOrderRequestDTO dto = new SubmitPaymentOrderRequestDTO();
        
        dto.setExternalReference(externalRef);
        
        assertThat(dto.getExternalReference()).isEqualTo(externalRef);
    }

    @Test
    @DisplayName("Should set and get debtor account")
    void testSetGetDebtorAccount() {
        AccountDTO debtor = new AccountDTO("ES9121000418450200051332");
        SubmitPaymentOrderRequestDTO dto = new SubmitPaymentOrderRequestDTO();
        
        dto.setDebtorAccount(debtor);
        
        assertThat(dto.getDebtorAccount()).isEqualTo(debtor);
    }

    @Test
    @DisplayName("Should set and get creditor account")
    void testSetGetCreditorAccount() {
        AccountDTO creditor = new AccountDTO("ES9121000418450200051333");
        SubmitPaymentOrderRequestDTO dto = new SubmitPaymentOrderRequestDTO();
        
        dto.setCreditorAccount(creditor);
        
        assertThat(dto.getCreditorAccount()).isEqualTo(creditor);
    }

    @Test
    @DisplayName("Should set and get instructed amount")
    void testSetGetInstructedAmount() {
        InstructedAmountDTO amount = new InstructedAmountDTO(new BigDecimal("150.50"), "EUR");
        SubmitPaymentOrderRequestDTO dto = new SubmitPaymentOrderRequestDTO();
        
        dto.setInstructedAmount(amount);
        
        assertThat(dto.getInstructedAmount()).isEqualTo(amount);
    }

    @Test
    @DisplayName("Should set and get remittance information")
    void testSetGetRemittanceInformation() {
        String remittance = "Payment for services";
        SubmitPaymentOrderRequestDTO dto = new SubmitPaymentOrderRequestDTO();
        
        dto.setRemittanceInformation(remittance);
        
        assertThat(dto.getRemittanceInformation()).isEqualTo(remittance);
    }

    @Test
    @DisplayName("Should set and get requested execution date")
    void testSetGetRequestedExecutionDate() {
        LocalDate execDate = LocalDate.of(2026, 3, 1);
        SubmitPaymentOrderRequestDTO dto = new SubmitPaymentOrderRequestDTO();
        
        dto.setRequestedExecutionDate(execDate);
        
        assertThat(dto.getRequestedExecutionDate()).isEqualTo(execDate);
    }

    @Test
    @DisplayName("Should test equals method")
    void testEquals() {
        String externalRef = "REF001";
        AccountDTO debtor = new AccountDTO("ES9121000418450200051332");
        AccountDTO creditor = new AccountDTO("ES9121000418450200051333");
        InstructedAmountDTO amount = new InstructedAmountDTO(new BigDecimal("150.50"), "EUR");
        LocalDate execDate = LocalDate.of(2026, 3, 1);
        
        SubmitPaymentOrderRequestDTO dto1 = new SubmitPaymentOrderRequestDTO(
                externalRef, debtor, creditor, amount, "Payment", execDate);
        SubmitPaymentOrderRequestDTO dto2 = new SubmitPaymentOrderRequestDTO(
                externalRef, debtor, creditor, amount, "Payment", execDate);
        SubmitPaymentOrderRequestDTO dto3 = new SubmitPaymentOrderRequestDTO(
                "REF002", debtor, creditor, amount, "Payment", execDate);
        
        assertThat(dto1)
                .isEqualTo(dto2)
                .isNotEqualTo(dto3)
                .isNotEqualTo(null)
                .isNotEqualTo("not a dto");
    }

    @Test
    @DisplayName("Should test hashCode consistency")
    void testHashCode() {
        String externalRef = "REF001";
        AccountDTO debtor = new AccountDTO("ES9121000418450200051332");
        AccountDTO creditor = new AccountDTO("ES9121000418450200051333");
        InstructedAmountDTO amount = new InstructedAmountDTO(new BigDecimal("150.50"), "EUR");
        LocalDate execDate = LocalDate.of(2026, 3, 1);
        
        SubmitPaymentOrderRequestDTO dto1 = new SubmitPaymentOrderRequestDTO(
                externalRef, debtor, creditor, amount, "Payment", execDate);
        SubmitPaymentOrderRequestDTO dto2 = new SubmitPaymentOrderRequestDTO(
                externalRef, debtor, creditor, amount, "Payment", execDate);
        
        assertThat(dto1.hashCode()).isEqualTo(dto2.hashCode());
    }

    @Test
    @DisplayName("Should generate toString representation")
    void testToString() {
        SubmitPaymentOrderRequestDTO dto = SubmitPaymentOrderRequestDTO.builder()
                .externalReference("REF001")
                .build();
        
        String toString = dto.toString();
        
        assertThat(toString)
                .isNotNull()
                .contains("SubmitPaymentOrderRequestDTO");
    }

    @Test
    @DisplayName("Should support builder with partial values")
    void testBuilderWithPartialValues() {
        AccountDTO debtor = new AccountDTO("ES9121000418450200051332");
        
        SubmitPaymentOrderRequestDTO dto = SubmitPaymentOrderRequestDTO.builder()
                .externalReference("REF001")
                .debtorAccount(debtor)
                .build();
        
        assertThat(dto.getExternalReference()).isEqualTo("REF001");
        assertThat(dto.getDebtorAccount()).isEqualTo(debtor);
        assertThat(dto.getCreditorAccount()).isNull();
        assertThat(dto.getInstructedAmount()).isNull();
    }
    
    @Test
    @DisplayName("Should test equals with different debtorAccount")
    void testEquals_DifferentDebtorAccount() {
    AccountDTO debtor1 = new AccountDTO("ES9121000418450200051332");
    AccountDTO debtor2 = new AccountDTO("ES9121000418450200051333");
    AccountDTO creditor = new AccountDTO("ES9121000418450200051334");
    InstructedAmountDTO amount = new InstructedAmountDTO(new BigDecimal("150.50"), "EUR");
    LocalDate execDate = LocalDate.of(2026, 3, 1);
        
    SubmitPaymentOrderRequestDTO dto1 = new SubmitPaymentOrderRequestDTO(
        "REF001", debtor1, creditor, amount, "Payment", execDate);
    SubmitPaymentOrderRequestDTO dto2 = new SubmitPaymentOrderRequestDTO(
        "REF001", debtor2, creditor, amount, "Payment", execDate);
        
    assertThat(dto1).isNotEqualTo(dto2);
    }

    @Test
    @DisplayName("Should test equals with different creditorAccount")
    void testEquals_DifferentCreditorAccount() {
    AccountDTO debtor = new AccountDTO("ES9121000418450200051332");
    AccountDTO creditor1 = new AccountDTO("ES9121000418450200051333");
    AccountDTO creditor2 = new AccountDTO("ES9121000418450200051334");
    InstructedAmountDTO amount = new InstructedAmountDTO(new BigDecimal("150.50"), "EUR");
    LocalDate execDate = LocalDate.of(2026, 3, 1);
        
    SubmitPaymentOrderRequestDTO dto1 = new SubmitPaymentOrderRequestDTO(
        "REF001", debtor, creditor1, amount, "Payment", execDate);
    SubmitPaymentOrderRequestDTO dto2 = new SubmitPaymentOrderRequestDTO(
        "REF001", debtor, creditor2, amount, "Payment", execDate);
        
    assertThat(dto1).isNotEqualTo(dto2);
    }

    @Test
    @DisplayName("Should test equals with different instructedAmount")
    void testEquals_DifferentInstructedAmount() {
    AccountDTO debtor = new AccountDTO("ES9121000418450200051332");
    AccountDTO creditor = new AccountDTO("ES9121000418450200051333");
    InstructedAmountDTO amount1 = new InstructedAmountDTO(new BigDecimal("150.50"), "EUR");
    InstructedAmountDTO amount2 = new InstructedAmountDTO(new BigDecimal("200.00"), "EUR");
    LocalDate execDate = LocalDate.of(2026, 3, 1);
        
    SubmitPaymentOrderRequestDTO dto1 = new SubmitPaymentOrderRequestDTO(
        "REF001", debtor, creditor, amount1, "Payment", execDate);
    SubmitPaymentOrderRequestDTO dto2 = new SubmitPaymentOrderRequestDTO(
        "REF001", debtor, creditor, amount2, "Payment", execDate);
        
    assertThat(dto1).isNotEqualTo(dto2);
    }

    @Test
    @DisplayName("Should test equals with different remittanceInformation")
    void testEquals_DifferentRemittanceInformation() {
    AccountDTO debtor = new AccountDTO("ES9121000418450200051332");
    AccountDTO creditor = new AccountDTO("ES9121000418450200051333");
    InstructedAmountDTO amount = new InstructedAmountDTO(new BigDecimal("150.50"), "EUR");
    LocalDate execDate = LocalDate.of(2026, 3, 1);
        
    SubmitPaymentOrderRequestDTO dto1 = new SubmitPaymentOrderRequestDTO(
        "REF001", debtor, creditor, amount, "Payment 1", execDate);
    SubmitPaymentOrderRequestDTO dto2 = new SubmitPaymentOrderRequestDTO(
        "REF001", debtor, creditor, amount, "Payment 2", execDate);
        
    assertThat(dto1).isNotEqualTo(dto2);
    }

    @Test
    @DisplayName("Should test equals with different requestedExecutionDate")
    void testEquals_DifferentRequestedExecutionDate() {
    AccountDTO debtor = new AccountDTO("ES9121000418450200051332");
    AccountDTO creditor = new AccountDTO("ES9121000418450200051333");
    InstructedAmountDTO amount = new InstructedAmountDTO(new BigDecimal("150.50"), "EUR");
    LocalDate execDate1 = LocalDate.of(2026, 3, 1);
    LocalDate execDate2 = LocalDate.of(2026, 3, 2);
        
    SubmitPaymentOrderRequestDTO dto1 = new SubmitPaymentOrderRequestDTO(
        "REF001", debtor, creditor, amount, "Payment", execDate1);
    SubmitPaymentOrderRequestDTO dto2 = new SubmitPaymentOrderRequestDTO(
        "REF001", debtor, creditor, amount, "Payment", execDate2);
        
    assertThat(dto1).isNotEqualTo(dto2);
    }

    @Test
    @DisplayName("Should test equals with same instance")
    void testEquals_SameInstance() {
    SubmitPaymentOrderRequestDTO dto = new SubmitPaymentOrderRequestDTO(
        "REF001", null, null, null, "Payment", LocalDate.now());
        
    assertThat(dto).isEqualTo(dto);
    }

    @Test
    @DisplayName("Should test equals with all null fields")
    void testEquals_AllNullFields() {
    SubmitPaymentOrderRequestDTO dto1 = new SubmitPaymentOrderRequestDTO(null, null, null, null, null, null);
    SubmitPaymentOrderRequestDTO dto2 = new SubmitPaymentOrderRequestDTO(null, null, null, null, null, null);
        
    assertThat(dto1).isEqualTo(dto2);
    assertThat(dto1.hashCode()).isEqualTo(dto2.hashCode());
    }

    @Test
    @DisplayName("Should test equals with one field null vs non-null")
    void testEquals_OneFieldNullVsNonNull() {
    AccountDTO debtor = new AccountDTO("ES9121000418450200051332");
        
    SubmitPaymentOrderRequestDTO dto1 = new SubmitPaymentOrderRequestDTO(
        "REF001", null, null, null, null, null);
    SubmitPaymentOrderRequestDTO dto2 = new SubmitPaymentOrderRequestDTO(
        "REF001", debtor, null, null, null, null);
        
    assertThat(dto1).isNotEqualTo(dto2);
    }

    @Test
    @DisplayName("Should test equals with nested null debtorAccount")
    void testEquals_NestedNullDebtorAccount() {
    AccountDTO debtor = new AccountDTO("ES9121000418450200051332");
        
    SubmitPaymentOrderRequestDTO dto1 = new SubmitPaymentOrderRequestDTO(
        "REF001", null, null, null, "Payment", LocalDate.now());
    SubmitPaymentOrderRequestDTO dto2 = new SubmitPaymentOrderRequestDTO(
        "REF001", debtor, null, null, "Payment", LocalDate.now());
        
    assertThat(dto1).isNotEqualTo(dto2);
    }

    @Test
    @DisplayName("Should test equals with nested null creditorAccount")
    void testEquals_NestedNullCreditorAccount() {
    AccountDTO creditor = new AccountDTO("ES9121000418450200051332");
        
    SubmitPaymentOrderRequestDTO dto1 = new SubmitPaymentOrderRequestDTO(
        "REF001", null, null, null, "Payment", LocalDate.now());
    SubmitPaymentOrderRequestDTO dto2 = new SubmitPaymentOrderRequestDTO(
        "REF001", null, creditor, null, "Payment", LocalDate.now());
        
    assertThat(dto1).isNotEqualTo(dto2);
    }

    @Test
    @DisplayName("Should test equals with nested null instructedAmount")
    void testEquals_NestedNullInstructedAmount() {
    InstructedAmountDTO amount = new InstructedAmountDTO(new BigDecimal("100.00"), "EUR");
        
    SubmitPaymentOrderRequestDTO dto1 = new SubmitPaymentOrderRequestDTO(
        "REF001", null, null, null, "Payment", LocalDate.now());
    SubmitPaymentOrderRequestDTO dto2 = new SubmitPaymentOrderRequestDTO(
        "REF001", null, null, amount, "Payment", LocalDate.now());
        
    assertThat(dto1).isNotEqualTo(dto2);
    }

    @Test
    @DisplayName("Should test hashCode with different values")
    void testHashCode_DifferentValues() {
    AccountDTO debtor1 = new AccountDTO("ES9121000418450200051332");
    AccountDTO debtor2 = new AccountDTO("ES9121000418450200051333");
    LocalDate execDate = LocalDate.of(2026, 3, 1);
        
    SubmitPaymentOrderRequestDTO dto1 = new SubmitPaymentOrderRequestDTO(
        "REF001", debtor1, null, null, "Payment 1", execDate);
    SubmitPaymentOrderRequestDTO dto2 = new SubmitPaymentOrderRequestDTO(
        "REF002", debtor2, null, null, "Payment 2", execDate);
        
    assertThat(dto1.hashCode()).isNotEqualTo(dto2.hashCode());
    }

    @Test
    @DisplayName("Should test hashCode with null fields")
    void testHashCode_WithNullFields() {
    SubmitPaymentOrderRequestDTO dto = new SubmitPaymentOrderRequestDTO(null, null, null, null, null, null);
        
    assertThat(dto.hashCode()).isNotNull();
    }

    @Test
    @DisplayName("Should test toString with null fields")
    void testToString_WithNullFields() {
    SubmitPaymentOrderRequestDTO dto = new SubmitPaymentOrderRequestDTO(null, null, null, null, null, null);
        
    String toString = dto.toString();
        
    assertThat(toString).isNotNull().contains("SubmitPaymentOrderRequestDTO");
    }
}
