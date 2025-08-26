package com.masprog.repository;

import com.masprog.model.Budget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BudgetRepository extends JpaRepository<Budget, Long> {
    Optional<Budget> findByMonth(LocalDate month);

    @Query("SELECT fm.id FROM Budget b JOIN b.familyMembers fm WHERE b.id = :budgetId")
    List<Long> findFamilyMemberIdsByBudgetId(@Param("budgetId") Long budgetId);
}
