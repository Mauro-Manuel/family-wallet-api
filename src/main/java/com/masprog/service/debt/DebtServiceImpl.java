package com.masprog.service.debt;

import com.masprog.model.Budget;
import com.masprog.model.Debt;
import com.masprog.payload.debt.DebtDTO;
import com.masprog.payload.debt.DebtResponseDTO;
import com.masprog.repository.BudgetRepository;
import com.masprog.repository.DebtRepository;
import com.masprog.service.budget.BudgetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DebtServiceImpl implements DebtService {

    @Autowired
    private DebtRepository debtRepository;

    @Autowired
    private BudgetRepository budgetRepository;

    @Autowired
    private BudgetService budgetService;

    @Transactional
    @Override
    public DebtResponseDTO addDebt(DebtDTO debtDTO) {
        // Validações
        if (debtDTO.getDescription() == null || debtDTO.getDescription().isEmpty()) {
            throw new IllegalArgumentException("Descrição é obrigatória.");
        }
        if (debtDTO.getTotalAmount() == null || debtDTO.getTotalAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor total da dívida deve ser positivo.");
        }
        if (debtDTO.getMonthlyPayment() == null || debtDTO.getMonthlyPayment().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O pagamento mensal deve ser positivo.");
        }
        if (debtDTO.getStartDate() == null) {
            throw new IllegalArgumentException("Data de início é obrigatória.");
        }
        if (debtDTO.getEndDate() == null) {
            throw new IllegalArgumentException("Data de término é obrigatória.");
        }
        if (debtDTO.getRemainingBalance() == null || debtDTO.getRemainingBalance().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("O saldo restante deve ser não negativo.");
        }
        if (debtDTO.getBudgetId() == null) {
            throw new IllegalArgumentException("Budget é obrigatório.");
        }

        // Busca Budget
        Optional<Budget> budgetOpt = budgetRepository.findById(debtDTO.getBudgetId());
        if (budgetOpt.isEmpty()) {
            throw new IllegalArgumentException("Budget não encontrado.");
        }
        Budget budget = budgetOpt.get();

        // Calcula remainingBalance com base no mês do Budget
        BigDecimal calculatedRemainingBalance = calculateRemainingBalance(
                debtDTO.getTotalAmount(),
                debtDTO.getMonthlyPayment(),
                debtDTO.getStartDate(),
                budget.getMonth()
        );

        // Cria entidade Debt
        Debt debt = new Debt();
        debt.setDescription(debtDTO.getDescription());
        debt.setTotalAmount(debtDTO.getTotalAmount());
        debt.setMonthlyPayment(debtDTO.getMonthlyPayment());
        debt.setInterestRate(debtDTO.getInterestRate());
        debt.setStartDate(debtDTO.getStartDate());
        debt.setEndDate(debtDTO.getEndDate());
        debt.setRemainingBalance(calculatedRemainingBalance);
        debt.setBudget(budget);

        // Salva Debt
        Debt savedDebt = debtRepository.save(debt);

        // Recalcula totais do Budget
        budgetService.recalculateTotals(budget);
        budgetRepository.save(budget);

        // Converte para DebtResponseDTO
        return toResponseDTO(savedDebt);
    }


    private DebtResponseDTO toResponseDTO(Debt debt) {
        DebtResponseDTO dto = new DebtResponseDTO();
        dto.setId(debt.getId());
        dto.setDescription(debt.getDescription());
        dto.setTotalAmount(debt.getTotalAmount());
        dto.setMonthlyPayment(debt.getMonthlyPayment());
        dto.setInterestRate(debt.getInterestRate());
        dto.setStartDate(debt.getStartDate());
        dto.setEndDate(debt.getEndDate());
        dto.setRemainingBalance(debt.getRemainingBalance());
        dto.setBudgetId(debt.getBudget().getId());
        return dto;
    }

    private BigDecimal calculateRemainingBalance(BigDecimal totalAmount, BigDecimal monthlyPayment,
                                                 LocalDate startDate, LocalDate budgetMonth) {
        // Calcula meses decorridos desde startDate até budgetMonth
        long monthsElapsed = ChronoUnit.MONTHS.between(
                startDate.withDayOfMonth(1),
                budgetMonth.withDayOfMonth(1)
        );
        // Calcula saldo restante: totalAmount - (monthlyPayment * meses decorridos)
        BigDecimal totalPaid = monthlyPayment.multiply(BigDecimal.valueOf(monthsElapsed));
        BigDecimal remainingBalance = totalAmount.subtract(totalPaid);

        // Garante que o saldo não seja negativo
        return remainingBalance.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : remainingBalance;
    }
}