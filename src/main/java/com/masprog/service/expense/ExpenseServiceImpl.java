package com.masprog.service.expense;

import com.masprog.exceptions.ResourceNotFoundException;
import com.masprog.model.Budget;
import com.masprog.model.Category;
import com.masprog.model.Expense;
import com.masprog.payload.expense.ExpenseDTO;
import com.masprog.payload.expense.ExpenseResponseDTO;
import com.masprog.repository.BudgetRepository;
import com.masprog.repository.CategoryRepository;
import com.masprog.repository.ExpenseRepository;
import com.masprog.service.budget.BudgetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class ExpenseServiceImpl implements ExpenseService {

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private BudgetRepository budgetRepository;

    @Autowired
    private BudgetService budgetService; // Para recalcular totais do Budget

    @Transactional
    @Override
    public ExpenseResponseDTO addExpense(ExpenseDTO expenseDTO) {
        // Validações
        if (expenseDTO.getDescription() == null || expenseDTO.getDescription().isEmpty()) {
            throw new IllegalArgumentException("Descrição é obrigatória.");
        }
        if (expenseDTO.getAmount() == null || expenseDTO.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor da despesa deve ser positivo.");
        }
        if (expenseDTO.getCategoryId() == null) {
            throw new IllegalArgumentException("Categoria é obrigatória.");
        }
        if (expenseDTO.getBudgetId() == null) {
            throw new IllegalArgumentException("Budget é obrigatório.");
        }

        // Busca Category
        Optional<Category> categoryOpt = categoryRepository.findById(expenseDTO.getCategoryId());
        if (categoryOpt.isEmpty()) {
            throw new IllegalArgumentException("Categoria não encontrada.");
        }

        // Busca Budget
        Optional<Budget> budgetOpt = budgetRepository.findById(expenseDTO.getBudgetId());
        if (budgetOpt.isEmpty()) {
            throw new IllegalArgumentException("Budget não encontrado.");
        }
        Budget budget = budgetOpt.get();

        // Cria entidade Expense
        Expense expense = new Expense();
        expense.setDescription(expenseDTO.getDescription());
        expense.setAmount(expenseDTO.getAmount());
        expense.setDate(expenseDTO.getDate());
        expense.setRecurring(expenseDTO.isRecurring());
        expense.setCategory(categoryOpt.get());
        expense.setBudget(budget); // Vincula ao Budget

        // Salva Expense
        Expense savedExpense = expenseRepository.save(expense);

        // Não precisa adicionar manualmente a budget.getExpenses(), o JPA gerencia o relacionamento
        // Recalcula totais do Budget
        budgetService.recalculateTotals(budget);
        budgetRepository.save(budget);

        // Converte para ExpenseResponseDTO
        return toResponseDTO(savedExpense);
    }

    private ExpenseResponseDTO toResponseDTO(Expense expense) {
        ExpenseResponseDTO dto = new ExpenseResponseDTO();
        dto.setId(expense.getId());
        dto.setDescription(expense.getDescription());
        dto.setAmount(expense.getAmount());
        dto.setDate(expense.getDate());
        dto.setRecurring(expense.isRecurring());
        dto.setCategoryId(expense.getCategory().getId());
        dto.setBudgetId(expense.getBudget().getId());
        return dto;
    }

}

