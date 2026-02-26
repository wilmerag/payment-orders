package com.bank.payment.adapter.in.web.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

@DisplayName("InstructedAmountDTO Tests")
class InstructedAmountDTOTest {

    @Test
    @DisplayName("Should create InstructedAmountDTO with no-args constructor")
    void testNoArgsConstructor() {
        InstructedAmountDTO dto = new InstructedAmountDTO();
        
        assertThat(dto).isNotNull();
        assertThat(dto.getAmount()).isNull();
        assertThat(dto.getCurrency()).isNull();
    }

    @Test
    @DisplayName("Should create InstructedAmountDTO with all-args constructor")
    void testAllArgsConstructor() {
        BigDecimal amount = new BigDecimal("150.50");
        String currency = "EUR";
        
        InstructedAmountDTO dto = new InstructedAmountDTO(amount, currency);
        
        assertThat(dto).isNotNull();
        assertThat(dto.getAmount()).isEqualTo(amount);
        assertThat(dto.getCurrency()).isEqualTo(currency);
    }

    @Test
    @DisplayName("Should create InstructedAmountDTO using builder")
    void testBuilder() {
        BigDecimal amount = new BigDecimal("150.50");
        String currency = "EUR";
        
        InstructedAmountDTO dto = InstructedAmountDTO.builder()
                .amount(amount)
                .currency(currency)
                .build();
        
        assertThat(dto).isNotNull();
        assertThat(dto.getAmount()).isEqualTo(amount);
        assertThat(dto.getCurrency()).isEqualTo(currency);
    }

    @Test
    @DisplayName("Should set and get amount")
    void testSetGetAmount() {
        BigDecimal amount = new BigDecimal("250.75");
        InstructedAmountDTO dto = new InstructedAmountDTO();
        
        dto.setAmount(amount);
        
        assertThat(dto.getAmount()).isEqualTo(amount);
    }

    @Test
    @DisplayName("Should set and get currency")
    void testSetGetCurrency() {
        String currency = "USD";
        InstructedAmountDTO dto = new InstructedAmountDTO();
        
        dto.setCurrency(currency);
        
        assertThat(dto.getCurrency()).isEqualTo(currency);
    }

    @Test
    @DisplayName("Should test equals method")
    void testEquals() {
        BigDecimal amount = new BigDecimal("150.50");
        String currency = "EUR";
        InstructedAmountDTO dto1 = new InstructedAmountDTO(amount, currency);
        InstructedAmountDTO dto2 = new InstructedAmountDTO(amount, currency);
        InstructedAmountDTO dto3 = new InstructedAmountDTO(new BigDecimal("200.00"), currency);
        
        assertThat(dto1)
                .isEqualTo(dto2)
                .isNotEqualTo(dto3)
                .isNotEqualTo(null)
                .isNotEqualTo("not a dto");
    }

    @Test
    @DisplayName("Should test hashCode consistency")
    void testHashCode() {
        BigDecimal amount = new BigDecimal("150.50");
        String currency = "EUR";
        InstructedAmountDTO dto1 = new InstructedAmountDTO(amount, currency);
        InstructedAmountDTO dto2 = new InstructedAmountDTO(amount, currency);
        
        assertThat(dto1.hashCode()).isEqualTo(dto2.hashCode());
    }

    @Test
    @DisplayName("Should generate toString representation")
    void testToString() {
        BigDecimal amount = new BigDecimal("150.50");
        String currency = "EUR";
        InstructedAmountDTO dto = new InstructedAmountDTO(amount, currency);
        
        String toString = dto.toString();
        
        assertThat(toString)
                .isNotNull()
                .contains("InstructedAmountDTO")
                .contains("150")
                .contains(currency);
    }

    @Test
    @DisplayName("Should handle BigDecimal with different scales")
    void testBigDecimalDifferentScales() {
        BigDecimal amount1 = new BigDecimal("100.50");
        BigDecimal amount2 = new BigDecimal("100.5");
        String currency = "EUR";
        
        InstructedAmountDTO dto1 = new InstructedAmountDTO(amount1, currency);
        InstructedAmountDTO dto2 = new InstructedAmountDTO(amount2, currency);
        
        assertThat(dto1.getAmount()).isEqualByComparingTo(dto2.getAmount());
    }

    @Test
    @DisplayName("Should support builder with null values")
    void testBuilderWithNullValues() {
        InstructedAmountDTO dto = InstructedAmountDTO.builder().build();
        
        assertThat(dto).isNotNull();
        assertThat(dto.getAmount()).isNull();
        assertThat(dto.getCurrency()).isNull();
    }
}
