package com.masprog.service.income;

import com.masprog.model.Budget;
import com.masprog.model.FamilyMember;
import com.masprog.model.Income;
import com.masprog.payload.income.IncomeDTO;
import com.masprog.payload.income.IncomeResponseDTO;
import com.masprog.repository.BudgetRepository;
import com.masprog.repository.FamilyMemberRepository;
import com.masprog.repository.IncomeRepository;
import com.masprog.service.budget.BudgetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class IncomeServiceImpl implements IncomeService {

    @Autowired
    private IncomeRepository incomeRepository;

    @Autowired
    private BudgetRepository budgetRepository;

    @Autowired
    private FamilyMemberRepository familyMemberRepository;

    @Autowired
    private BudgetService budgetService;

    @Transactional
    @Override
    public IncomeResponseDTO addIncome(IncomeDTO incomeDTO) {
        // Validações
        if (incomeDTO.getDescription() == null || incomeDTO.getDescription().isEmpty()) {
            throw new IllegalArgumentException("Descrição é obrigatória.");
        }
        if (incomeDTO.getAmount() == null || incomeDTO.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor do rendimento deve ser positivo.");
        }
        if (incomeDTO.getBudgetId() == null) {
            throw new IllegalArgumentException("Budget é obrigatório.");
        }

        // Busca Budget
        Optional<Budget> budgetOpt = budgetRepository.findById(incomeDTO.getBudgetId());
        if (budgetOpt.isEmpty()) {
            throw new IllegalArgumentException("Budget não encontrado.");
        }
        Budget budget = budgetOpt.get();

        // Busca FamilyMember (opcional)
        Optional<FamilyMember> familyMemberOpt = Optional.empty();
        if (incomeDTO.getFamilyMemberId() != null) {
            familyMemberOpt = familyMemberRepository.findById(incomeDTO.getFamilyMemberId());
            if (familyMemberOpt.isEmpty()) {
                throw new IllegalArgumentException("FamilyMember não encontrado.");
            }
        }

        // Cria entidade Income
        Income income = new Income();
        income.setDescription(incomeDTO.getDescription());
        income.setAmount(incomeDTO.getAmount());
        income.setDate(incomeDTO.getDate());
        income.setBudget(budget);
        income.setFamilyMember(familyMemberOpt.orElse(null));

        // Salva Income
        Income savedIncome = incomeRepository.save(income);

        // Recalcula totais do Budget
        budgetService.recalculateTotals(budget);
        budgetRepository.save(budget);

        // Converte para IncomeResponseDTO
        return toResponseDTO(savedIncome);
    }

    private IncomeResponseDTO toResponseDTO(Income income) {
        IncomeResponseDTO dto = new IncomeResponseDTO();
        dto.setId(income.getId());
        dto.setDescription(income.getDescription());
        dto.setAmount(income.getAmount());
        dto.setDate(income.getDate());
        dto.setBudgetId(income.getBudget().getId());
        dto.setFamilyMemberId(income.getFamilyMember() != null ? income.getFamilyMember().getId() : null);
        return dto;
    }
}