package com.masprog.payload.expense;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseDTO {
    private String description; // ex.: "Taxa de condomínio"
    private BigDecimal amount; // ex.: 15000
    private LocalDate date; // ex.: "2025-09-01"
    private boolean isRecurring; // ex.: true
    private Long categoryId; // ex.: 1 (Habitação e Utilidades)
    private Long budgetId; // ex.: 1 (Budget de setembro/2025)
}
