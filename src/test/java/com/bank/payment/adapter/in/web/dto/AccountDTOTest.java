package com.bank.payment.adapter.in.web.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

@DisplayName("AccountDTO Tests")
class AccountDTOTest {

    @Test
    @DisplayName("Should create AccountDTO with no-args constructor")
    void testNoArgsConstructor() {
        AccountDTO dto = new AccountDTO();
        
        assertThat(dto).isNotNull();
        assertThat(dto.getIban()).isNull();
    }

    @Test
    @DisplayName("Should create AccountDTO with all-args constructor")
    void testAllArgsConstructor() {
        String iban = "ES9121000418450200051332";
        
        AccountDTO dto = new AccountDTO(iban);
        
        assertThat(dto).isNotNull();
        assertThat(dto.getIban()).isEqualTo(iban);
    }

    @Test
    @DisplayName("Should create AccountDTO using builder")
    void testBuilder() {
        String iban = "ES9121000418450200051332";
        
        AccountDTO dto = AccountDTO.builder()
                .iban(iban)
                .build();
        
        assertThat(dto).isNotNull();
        assertThat(dto.getIban()).isEqualTo(iban);
    }

    @Test
    @DisplayName("Should set and get IBAN")
    void testSetGetIban() {
        String iban = "ES9121000418450200051332";
        AccountDTO dto = new AccountDTO();
        
        dto.setIban(iban);
        
        assertThat(dto.getIban()).isEqualTo(iban);
    }

    @Test
    @DisplayName("Should test equals method")
    void testEquals() {
        String iban = "ES9121000418450200051332";
        AccountDTO dto1 = new AccountDTO(iban);
        AccountDTO dto2 = new AccountDTO(iban);
        AccountDTO dto3 = new AccountDTO("ES9121000418450200051333");
        
        assertThat(dto1)
                .isEqualTo(dto2)
                .isNotEqualTo(dto3)
                .isNotEqualTo(null)
                .isNotEqualTo("not a dto");
    }

    @Test
    @DisplayName("Should test hashCode consistency")
    void testHashCode() {
        String iban = "ES9121000418450200051332";
        AccountDTO dto1 = new AccountDTO(iban);
        AccountDTO dto2 = new AccountDTO(iban);
        
        assertThat(dto1.hashCode()).isEqualTo(dto2.hashCode());
    }

    @Test
    @DisplayName("Should generate toString representation")
    void testToString() {
        String iban = "ES9121000418450200051332";
        AccountDTO dto = new AccountDTO(iban);
        
        String toString = dto.toString();
        
        assertThat(toString)
                .isNotNull()
                .contains("AccountDTO")
                .contains(iban);
    }

    @Test
    @DisplayName("Should support builder with null values")
    void testBuilderWithNullValues() {
        AccountDTO dto = AccountDTO.builder().build();
        
        assertThat(dto).isNotNull();
        assertThat(dto.getIban()).isNull();
    }
}
