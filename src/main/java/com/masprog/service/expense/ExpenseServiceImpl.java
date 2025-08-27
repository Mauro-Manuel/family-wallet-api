package com.masprog.service.expense;

import com.masprog.exceptions.APIException;
import com.masprog.exceptions.ResourceNotFoundException;
import com.masprog.model.Budget;
import com.masprog.model.Category;
import com.masprog.model.Expense;
import com.masprog.model.Income;
import com.masprog.model.enums.TypeExpense;
import com.masprog.payload.expense.ExpenseDTO;
import com.masprog.payload.expense.ExpenseResponseDTO;
import com.masprog.payload.expense.GetAllExpenseDTO;
import com.masprog.payload.income.GetAllIncomeDTO;
import com.masprog.payload.income.IncomeDTO;
import com.masprog.payload.income.IncomeResponseDTO;
import com.masprog.repository.BudgetRepository;
import com.masprog.repository.CategoryRepository;
import com.masprog.repository.ExpenseRepository;
import com.masprog.service.budget.BudgetService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ExpenseServiceImpl implements ExpenseService {

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private BudgetRepository budgetRepository;

    @Autowired
    private ModelMapper modelMapper;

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
        expense.setTypeExpense(expenseDTO.getTypeExpense());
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

    @Override
    public GetAllExpenseDTO getAllExpense(Integer pageNumber,
                                         Integer pageSize,
                                         String sortBy,
                                         String sortOrder) {
        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageDetails = PageRequest.of(pageNumber, pageSize, sortByAndOrder);
        Page<Expense> expensePage = expenseRepository.findAll(pageDetails);

        List<Expense> expenses = expensePage.getContent();
        if(expenses.isEmpty())
            throw new APIException("Nenhuma Dispesa criado até agora..");

        List<ExpenseResponseDTO> expenseDTOS = expenses.stream()
                .map(expense -> modelMapper.map(expense, ExpenseResponseDTO.class))
                .collect(Collectors.toList());

        GetAllExpenseDTO expenseResponse = new GetAllExpenseDTO();
        expenseResponse.setContent(expenseDTOS);
        expenseResponse.setPageNumber(expensePage.getNumber());
        expenseResponse.setPageSize(expensePage.getSize());
        expenseResponse.setTotalElements(expensePage.getTotalElements());
        expenseResponse.setTotalPages(expensePage.getTotalPages());

        return expenseResponse;
    }

    @Override
    public ExpenseResponseDTO getById(Long id) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", "id", id));
        return toResponseDTO(expense);
    }

    @Override
    public GetAllExpenseDTO getIncomesByBudgetId(Long budgetId,
                                                 Integer pageNumber,
                                                 Integer pageSize,
                                                 String sortBy,
                                                 String sortOrder) {

        Budget budget = budgetRepository.findById(budgetId)
                .orElseThrow(() -> new ResourceNotFoundException("Budget", "id", budgetId));

        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageDetails = PageRequest.of(pageNumber, pageSize, sortByAndOrder);
        Page<Expense> expensePage = expenseRepository.findByBudgetId(budgetId, pageDetails);

        List<Expense> expenses = expensePage.getContent();
        if (expenses.isEmpty()) {
            throw new APIException("Nenhuma dispesa encontrada para o orçamento com ID " + budgetId + ".");
        }

        List<ExpenseResponseDTO> expenseDTOs = expenses.stream()
                .map(expense -> modelMapper.map(expense, ExpenseResponseDTO.class))
                .collect(Collectors.toList());

        GetAllExpenseDTO expenseResponse = new GetAllExpenseDTO();
        expenseResponse.setContent(expenseDTOs);
        expenseResponse.setPageNumber(expensePage.getNumber());
        expenseResponse.setPageSize(expensePage.getSize());
        expenseResponse.setTotalElements(expensePage.getTotalElements());
        expenseResponse.setTotalPages(expensePage.getTotalPages());

        return expenseResponse;
    }

    @Override
    public ExpenseDTO deleteIncome(Long id) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", "id", id));

        expenseRepository.delete(expense);
        return modelMapper.map(expense, ExpenseDTO.class);
    }

    @Transactional
    @Override
    public ExpenseResponseDTO updateExpense(Long id, ExpenseDTO expenseDTO) {
        Optional<Expense> expenseOpt = expenseRepository.findById(id);
        if (expenseOpt.isEmpty()) {
            throw new APIException("Despesa com ID " + id + " não encontrada.");
        }

        Expense expense = expenseOpt.get();
        Budget oldBudget = expense.getBudget();

        if (expenseDTO.getDescription() != null && !expenseDTO.getDescription().isEmpty()) {
            expense.setDescription(expenseDTO.getDescription());
        }

        if (expenseDTO.getAmount() != null && expenseDTO.getAmount().compareTo(BigDecimal.ZERO) > 0) {
            expense.setAmount(expenseDTO.getAmount());
        }

        if (expenseDTO.getCategoryId() != null) {
            if (!categoryRepository.existsById(expenseDTO.getCategoryId())) {
                throw new APIException("Categoria com ID " + expenseDTO.getCategoryId() + " não encontrada.");
            }
            expense.setCategory(categoryRepository.findById(expenseDTO.getCategoryId()).get());
        }

        if (expenseDTO.getDate() != null) {
            expense.setDate(expenseDTO.getDate());
        }

        if (expenseDTO.getTypeExpense() != null) {
            try {
                TypeExpense type = TypeExpense.valueOf(String.valueOf(expenseDTO.getTypeExpense()));
                expense.setTypeExpense(type);
            } catch (IllegalArgumentException e) {
                throw new APIException("Tipo de despesa inválido: " + expenseDTO.getTypeExpense());
            }
        }

        if (expenseDTO.getBudgetId() != null) {
            Optional<Budget> budgetOpt = budgetRepository.findById(expenseDTO.getBudgetId());
            if (budgetOpt.isEmpty()) {
                throw new APIException("Orçamento com ID " + expenseDTO.getBudgetId() + " não encontrado.");
            }
            expense.setBudget(budgetOpt.get());
        }

        Expense updatedExpense = expenseRepository.save(expense);

        // Recalcula o Budget antigo (se ainda existe) e o novo Budget (se mudou)
        if (oldBudget != null && !oldBudget.equals(updatedExpense.getBudget())) {
            budgetService.recalculateTotals(oldBudget);
            budgetRepository.save(oldBudget);
        }
        budgetService.recalculateTotals(updatedExpense.getBudget());
        budgetRepository.save(updatedExpense.getBudget());

        return modelMapper.map(updatedExpense, ExpenseResponseDTO.class);
    }


    private ExpenseResponseDTO toResponseDTO(Expense expense) {
        ExpenseResponseDTO dto = new ExpenseResponseDTO();
        dto.setId(expense.getId());
        dto.setDescription(expense.getDescription());
        dto.setAmount(expense.getAmount());
        dto.setDate(expense.getDate());
        dto.setTypeExpense(expense.getTypeExpense());
        dto.setCategoryId(expense.getCategory().getId());
        dto.setBudgetId(expense.getBudget().getId());
        return dto;
    }

}

