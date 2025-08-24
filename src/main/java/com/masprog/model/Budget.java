package com.masprog.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "budgets")
public class Budget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate month;  // Mês do orçamento (ex.: primeiro dia do mês)

    @Column(precision = 15, scale = 2)
    private BigDecimal totalIncome;    // Rendimento total esperado

    @Column(precision = 15, scale = 2)
    private BigDecimal totalExpenses;  // Despesas totais planejadas

    @Column(precision = 15, scale = 2)
    private BigDecimal surplus;  // Excedente (sobras)

    @OneToMany(mappedBy = "budget", cascade = CascadeType.ALL)
    private List<Expense> expenses;

    @OneToMany(mappedBy = "budget", cascade = CascadeType.ALL)
    private List<Income> incomes;

    @OneToMany(mappedBy = "budget", cascade = CascadeType.ALL)
    private List<Debt> debts;

}
