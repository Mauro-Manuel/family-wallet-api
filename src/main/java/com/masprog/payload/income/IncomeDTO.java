package com.masprog.payload.income;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IncomeDTO {
    private String description; // ex.: "Bônus de vendas"
    private BigDecimal amount; // ex.: 500000
    private LocalDate date; // ex.: "2025-09-15"
    private Long budgetId; // ex.: 1
    private Long familyMemberId; // ex.: 1 (Esposa, opcional)
}
