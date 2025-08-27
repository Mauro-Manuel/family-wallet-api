package com.masprog.service.income;

import com.masprog.payload.budget.BudgetGetAllDTO;
import com.masprog.payload.income.GetAllIncomeDTO;
import com.masprog.payload.income.IncomeDTO;
import com.masprog.payload.income.IncomeResponseDTO;

public interface IncomeService {
    IncomeResponseDTO addIncome(IncomeDTO incomeDTO);
    GetAllIncomeDTO getAllIncomes(Integer pageNumber,
                                  Integer pageSize,
                                  String sortBy,
                                  String sortOrder);

    IncomeResponseDTO getById(Long id);

    GetAllIncomeDTO getIncomesByBudgetId(Long budgetId,
                                         Integer pageNumber,
                                         Integer pageSize,
                                         String sortBy,
                                         String sortOrder);

   IncomeDTO deleteIncome(Long id);
    IncomeResponseDTO updateIncome(Long id, IncomeDTO incomeDTO);
    //void deleteIncome(Long id);
}
