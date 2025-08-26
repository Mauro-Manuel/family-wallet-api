package com.masprog.payload.budget;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BudgetResponseDTO {

    private Long id;
    private LocalDate month;
    private BigDecimal totalIncome; // ex.: 2.350.000 Kz
    private BigDecimal totalExpenses; // ex.: 1.555.644 Kz
    private BigDecimal surplus; // ex.: 794.356 Kz
}
