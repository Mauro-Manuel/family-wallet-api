package com.masprog.service.income;

import com.masprog.payload.income.IncomeDTO;
import com.masprog.payload.income.IncomeResponseDTO;

public interface IncomeService {
    IncomeResponseDTO addIncome(IncomeDTO incomeDTO);
}
