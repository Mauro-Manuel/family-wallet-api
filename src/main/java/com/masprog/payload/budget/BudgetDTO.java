package com.masprog.payload.budget;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BudgetDTO {
    private LocalDate month; // ex.: 2025-09-01 para setembro
    private List<Long> familyMemberIds; // IDs dos FamilyMembers (ex.: [1, 2] para esposa e esposo)
}
