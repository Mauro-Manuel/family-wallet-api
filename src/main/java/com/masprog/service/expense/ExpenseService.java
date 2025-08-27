package com.masprog.service.expense;

import com.masprog.payload.expense.ExpenseDTO;
import com.masprog.payload.expense.ExpenseResponseDTO;
import com.masprog.payload.expense.GetAllExpenseDTO;
import com.masprog.payload.income.GetAllIncomeDTO;

public interface ExpenseService {
    ExpenseResponseDTO addExpense(ExpenseDTO expenseDTO);
    GetAllExpenseDTO getAllExpense(Integer pageNumber,
                                   Integer pageSize,
                                   String sortBy,
                                   String sortOrder);

    ExpenseResponseDTO getById(Long id);

    GetAllExpenseDTO getIncomesByBudgetId(Long budgetId,
                                          Integer pageNumber,
                                          Integer pageSize,
                                          String sortBy,
                                          String sortOrder);

    ExpenseDTO deleteIncome(Long id);

    ExpenseResponseDTO updateExpense(Long id, ExpenseDTO expenseDTO);
}
