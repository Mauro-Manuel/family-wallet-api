package com.masprog.payload.debt;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DebtResponseDTO {
    private Long id;
    private String description;
    private BigDecimal totalAmount;
    private BigDecimal monthlyPayment;
    private BigDecimal interestRate;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal remainingBalance;
    private Long budgetId;
}
