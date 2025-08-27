package com.masprog.service.income;

import com.masprog.exceptions.APIException;
import com.masprog.exceptions.ResourceNotFoundException;
import com.masprog.model.Budget;
import com.masprog.model.Category;
import com.masprog.model.FamilyMember;
import com.masprog.model.Income;
import com.masprog.payload.category.CategoryDTO;
import com.masprog.payload.income.GetAllIncomeDTO;
import com.masprog.payload.income.IncomeDTO;
import com.masprog.payload.income.IncomeResponseDTO;
import com.masprog.repository.BudgetRepository;
import com.masprog.repository.FamilyMemberRepository;
import com.masprog.repository.IncomeRepository;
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
public class IncomeServiceImpl implements IncomeService {

    @Autowired
    private IncomeRepository incomeRepository;

    @Autowired
    private BudgetRepository budgetRepository;

    @Autowired
    private ModelMapper modelMapper;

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

    @Override
    public GetAllIncomeDTO getAllIncomes(Integer pageNumber,
                                         Integer pageSize,
                                         String sortBy,
                                         String sortOrder) {
        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageDetails = PageRequest.of(pageNumber, pageSize, sortByAndOrder);
        Page<Income> incomePage = incomeRepository.findAll(pageDetails);

        List<Income> incomes = incomePage.getContent();
        if(incomes.isEmpty())
            throw new APIException("Nenhum Rendimento extra criado até agora..");

        List<IncomeResponseDTO> budgetDTOS = incomes.stream()
                .map(income -> modelMapper.map(income, IncomeResponseDTO.class))
                .collect(Collectors.toList());

        GetAllIncomeDTO incomeResponse = new GetAllIncomeDTO();
        incomeResponse.setContent(budgetDTOS);
        incomeResponse.setPageNumber(incomePage.getNumber());
        incomeResponse.setPageSize(incomePage.getSize());
        incomeResponse.setTotalElements(incomePage.getTotalElements());
        incomeResponse.setTotalPages(incomePage.getTotalPages());

        return incomeResponse;
    }

    @Override
    public IncomeResponseDTO getById(Long id) {
        Income income = incomeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Income", "id", id));
        return toResponseDTO(income);
    }

    @Override
    public GetAllIncomeDTO getIncomesByBudgetId(Long budgetId,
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
        Page<Income> incomePage = incomeRepository.findByBudgetId(budgetId, pageDetails);

        List<Income> incomes = incomePage.getContent();
        if (incomes.isEmpty()) {
            throw new APIException("Nenhum Rendimento extra encontrado para o orçamento com ID " + budgetId + ".");
        }

        List<IncomeResponseDTO> incomeDTOs = incomes.stream()
                .map(income -> modelMapper.map(income, IncomeResponseDTO.class))
                .collect(Collectors.toList());

        GetAllIncomeDTO incomeResponse = new GetAllIncomeDTO();
        incomeResponse.setContent(incomeDTOs);
        incomeResponse.setPageNumber(incomePage.getNumber());
        incomeResponse.setPageSize(incomePage.getSize());
        incomeResponse.setTotalElements(incomePage.getTotalElements());
        incomeResponse.setTotalPages(incomePage.getTotalPages());

        return incomeResponse;

    }

//    @Transactional
//    @Override
//    public void deleteIncome(Long id) {
//        Optional<Income> incomeOpt = incomeRepository.findById(id);
//        if (incomeOpt.isEmpty()) {
//            throw new APIException("Rendimento com ID " + id + " não encontrado.");
//        }
//
//        Income income = incomeOpt.get();
//        Budget budget = income.getBudget();
//        incomeRepository.delete(income);
//        budgetService.recalculateTotals(budget);
//        budgetRepository.save(budget);
//    }

    @Transactional
    @Override
    public IncomeDTO deleteIncome(Long id) {

        Income income = incomeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Income", "id", id));

        incomeRepository.delete(income);
        return modelMapper.map(income, IncomeDTO.class);
    }

    @Override
    public IncomeResponseDTO updateIncome(Long id, IncomeDTO incomeDTO) {
        Income income = incomeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Income", "id", id));

        if (incomeDTO.getDescription() != null && !incomeDTO.getDescription().isEmpty()) {
            income.setDescription(incomeDTO.getDescription());
        }

        if (incomeDTO.getAmount() != null && incomeDTO.getAmount().compareTo(BigDecimal.ZERO) > 0) {
            income.setAmount(incomeDTO.getAmount());
        }

        if (incomeDTO.getDate() != null) {
            income.setDate(incomeDTO.getDate());
        }

        if (incomeDTO.getFamilyMemberId() != null) {
            if (!familyMemberRepository.existsById(incomeDTO.getFamilyMemberId())) {
                throw new APIException("FamilyMember com ID " + incomeDTO.getFamilyMemberId() + " não encontrado.");
            }
            income.setFamilyMember(familyMemberRepository.findById(incomeDTO.getFamilyMemberId()).get());
        }

        if (incomeDTO.getBudgetId() != null) {
            Optional<Budget> budgetOpt = budgetRepository.findById(incomeDTO.getBudgetId());
            if (budgetOpt.isEmpty()) {
                throw new APIException("Orçamento com ID " + incomeDTO.getBudgetId() + " não encontrado.");
            }
            income.setBudget(budgetOpt.get());
        }

        Income updatedIncome = incomeRepository.save(income);
        budgetService.recalculateTotals(updatedIncome.getBudget());
        budgetRepository.save(updatedIncome.getBudget());

        return modelMapper.map(updatedIncome, IncomeResponseDTO.class);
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
