package com.masprog.service.budget;

import com.masprog.exceptions.APIException;
import com.masprog.exceptions.ResourceNotFoundException;
import com.masprog.model.*;
import com.masprog.payload.budget.BudgetDTO;
import com.masprog.payload.budget.BudgetGetAllDTO;
import com.masprog.payload.budget.BudgetResponseDTO;
import com.masprog.repository.*;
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
public class BudgetServiceImpl implements BudgetService {

    @Autowired
    private BudgetRepository budgetRepository;

    @Autowired
    private FamilyMemberRepository familyMemberRepository;

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private IncomeRepository incomeRepository;

    @Autowired
    private DebtRepository debtRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Transactional
    @Override
    public BudgetResponseDTO createBudget(BudgetDTO budgetDTO) {
        if (budgetDTO.getMonth() == null) {
            throw new IllegalArgumentException("Mês é obrigatório.");
        }
        if (budgetDTO.getFamilyMemberIds() == null || budgetDTO.getFamilyMemberIds().isEmpty()) {
            throw new IllegalArgumentException("Pelo menos um FamilyMember deve ser associado.");
        }

        Optional<Budget> existingBudget = budgetRepository.findByMonth(budgetDTO.getMonth());
        if (existingBudget.isPresent()) {
            throw new IllegalArgumentException("Budget já existe para este mês.");
        }

        Budget budget = new Budget();
        budget.setMonth(budgetDTO.getMonth());

        List<FamilyMember> members = familyMemberRepository.findAllById(budgetDTO.getFamilyMemberIds());
        if (members.size() != budgetDTO.getFamilyMemberIds().size()) {
            throw new IllegalArgumentException("Alguns FamilyMembers não encontrados.");
        }
        budget.setFamilyMembers(members);

        BigDecimal totalIncome = members.stream()
                .map(FamilyMember::getMonthlySalary)
                .filter(salary -> salary != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        budget.setTotalIncome(totalIncome);
        budget.setTotalExpenses(BigDecimal.ZERO);
        budget.setSurplus(totalIncome);

        Budget savedBudget = budgetRepository.save(budget);
        return toResponseDTO(savedBudget);
    }
    @Transactional
    @Override
    public void recalculateTotals(Budget budget) {
        // Usa consulta JPQL para buscar IDs dos FamilyMembers
        List<Long> familyMemberIds = budgetRepository.findFamilyMemberIdsByBudgetId(budget.getId());
        List<FamilyMember> familyMembers = familyMemberRepository.findAllById(familyMemberIds);

        BigDecimal totalIncome = familyMembers.stream()
                .map(FamilyMember::getMonthlySalary)
                .filter(salary -> salary != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        totalIncome = totalIncome.add(
                budget.getIncomes().stream()
                        .map(Income::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
        );

        BigDecimal totalExpenses = expenseRepository.findByBudgetId(budget.getId()).stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalDebtPayments = budget.getDebts().stream()
                .map(Debt::getMonthlyPayment)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        budget.setTotalIncome(totalIncome);
        budget.setTotalExpenses(totalExpenses.add(totalDebtPayments));
        budget.setSurplus(totalIncome.subtract(budget.getTotalExpenses()));
    }

    @Override
    public BudgetGetAllDTO getAllBudgets(Integer pageNumber,
                                         Integer pageSize,
                                         String sortBy,
                                         String sortOrder) {
        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageDetails = PageRequest.of(pageNumber, pageSize, sortByAndOrder);
        Page<Budget> budgetPage = budgetRepository.findAll(pageDetails);

        List<Budget> budgets = budgetPage.getContent();
        if(budgets.isEmpty())
            throw new APIException("Nenhum orçamento criado até agora..");

        List<BudgetResponseDTO> budgetDTOS = budgets.stream()
                .map(budget -> modelMapper.map(budget, BudgetResponseDTO.class))
                .collect(Collectors.toList());

        BudgetGetAllDTO budgetResponse = new BudgetGetAllDTO();
        budgetResponse.setContent(budgetDTOS);
        budgetResponse.setPageNumber(budgetPage.getNumber());
        budgetResponse.setPageSize(budgetPage.getSize());
        budgetResponse.setTotalElements(budgetPage.getTotalElements());
        budgetResponse.setTotalPages(budgetPage.getTotalPages());

        return budgetResponse;
    }

    @Transactional
    @Override
    public BudgetResponseDTO getById(Long id) {

        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Budget", "id", id));
        return toResponseDTO(budget);
    }

//    @Transactional
//    @Override
//    public void deleteBudget(Long id) {
//        Budget budget = budgetRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Budget", "id", id));
//
//        // Verifica se há Incomes associados
//        List<Income> incomes = incomeRepository.findByBudgetId(id);
//        if (!incomes.isEmpty()) {
//            throw new APIException("Não é possível deletar o orçamento com ID " + id + " pois possui Incomes associados.");
//        }
//
//        // Verifica se há Expenses associados
//        List<Expense> expenses = expenseRepository.findByBudgetId(id);
//        if (!expenses.isEmpty()) {
//            throw new APIException("Não é possível deletar o orçamento com ID " + id + " pois possui Expenses associados.");
//        }
//
//        // Verifica se há Debts associados
//        List<Debt> debts = debtRepository.findByBudgetId(id);
//        if (!debts.isEmpty()) {
//            throw new APIException("Não é possível deletar o orçamento com ID " + id + " pois possui Debts associados.");
//        }
//
//        // Deleta o Budget se não houver dependências
//        budgetRepository.delete(budget);
//    }

//    @Override
//    public BudgetResponseDTO updateBudget(Long id, BudgetDTO budgetDTO) {
//
//        Budget budget = budgetRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Budget", "id", id));
//
//        if (budgetDTO.getMonth() != null) {
//            Optional<Budget> existingBudget = budgetRepository.findByMonth(budgetDTO.getMonth());
//            if (existingBudget.isPresent() && !existingBudget.get().getId().equals(id)) {
//                throw new IllegalArgumentException("Já existe um orçamento para este mês.");
//            }
//            budget.setMonth(budgetDTO.getMonth());
//        }
//
//        if (budgetDTO.getFamilyMemberIds() != null && !budgetDTO.getFamilyMemberIds().isEmpty()) {
//            List<FamilyMember> members = familyMemberRepository.findAllById(budgetDTO.getFamilyMemberIds());
//            if (members.size() != budgetDTO.getFamilyMemberIds().size()) {
//                throw new IllegalArgumentException("Alguns FamilyMembers não encontrados.");
//            }
//            budget.setFamilyMembers(members);
//        }
//
//        recalculateTotals(budget);
//        Budget updatedBudget = budgetRepository.save(budget);
//        return toResponseDTO(updatedBudget);
//
//    }


    @Override
    public BudgetResponseDTO toResponseDTO(Budget budget) {
        BudgetResponseDTO dto = new BudgetResponseDTO();
        dto.setId(budget.getId());
        dto.setMonth(budget.getMonth());
        dto.setTotalIncome(budget.getTotalIncome());
        dto.setTotalExpenses(budget.getTotalExpenses());
        dto.setSurplus(budget.getSurplus());
        return dto;
    }
}