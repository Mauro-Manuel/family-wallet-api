package com.masprog.service.budget;

import com.masprog.model.Budget;
import com.masprog.payload.budget.BudgetDTO;
import com.masprog.payload.budget.BudgetGetAllDTO;
import com.masprog.payload.budget.BudgetResponseDTO;
import com.masprog.payload.category.CategoryDTO;

public interface BudgetService {

    BudgetResponseDTO createBudget(BudgetDTO budgetDTO);
    void recalculateTotals(Budget budget);

    BudgetResponseDTO toResponseDTO(Budget budget);

    BudgetGetAllDTO getAllBudgets(Integer pageNumber,
                                  Integer pageSize,
                                  String sortBy,
                                  String sortOrder);

    BudgetResponseDTO getById(Long id);
//    BudgetResponseDTO updateBudget (Long id, BudgetDTO budgetDTO);
//    void deleteBudget(Long id);
}
