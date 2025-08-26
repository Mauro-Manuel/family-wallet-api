package com.masprog.payload.debt;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class DebtDTO {
    private String description; // ex.: "Empréstimo BAI"
    private BigDecimal totalAmount; // ex.: 9230000
    private BigDecimal monthlyPayment; // ex.: 274644
    private BigDecimal interestRate; // ex.: 5.00
    private LocalDate startDate; // ex.: 2025-08-30
    private LocalDate endDate; // ex.: 2030-08-30
    private BigDecimal remainingBalance; // ex.: 9230000
    private Long budgetId; // ex.: 1
}
