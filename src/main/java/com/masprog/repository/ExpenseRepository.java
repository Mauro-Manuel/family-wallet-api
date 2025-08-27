package com.masprog.repository;

import com.masprog.model.Expense;
import com.masprog.model.Income;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByBudgetId(Long budgetId);
    Page<Expense> findByBudgetId(Long budgetId, Pageable pageDetails);
}
