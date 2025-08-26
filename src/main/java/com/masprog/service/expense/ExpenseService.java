package com.masprog.service.expense;

import com.masprog.payload.expense.ExpenseDTO;
import com.masprog.payload.expense.ExpenseResponseDTO;

public interface ExpenseService {
    ExpenseResponseDTO addExpense(ExpenseDTO expenseDTO);
}
