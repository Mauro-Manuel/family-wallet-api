package com.masprog.repository;

import com.masprog.model.Income;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IncomeRepository extends JpaRepository<Income, Long> {
    Page<Income> findByBudgetId(Long budgetId, Pageable pageDetails);
    List<Income> findByBudgetId(Long budgetId);

}
