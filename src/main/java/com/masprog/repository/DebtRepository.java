package com.masprog.repository;

import com.masprog.model.Debt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DebtRepository extends JpaRepository<Debt, Long> {
    List<Debt> findByBudgetId(Long budgetId);
}
