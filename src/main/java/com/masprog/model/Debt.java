package com.masprog.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "debts")
public class Debt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String description;

    @Column(precision = 15, scale = 2, nullable = false)
    private BigDecimal totalAmount; // Descrição (ex.: "Empréstimo BAI")

    @Column(precision = 15, scale = 2, nullable = false)
    private BigDecimal monthlyPayment;  // Valor total do empréstimo (ex.: 9.230.000 Kz)

    @Column(precision = 5, scale = 2)
    private BigDecimal interestRate; // Pagamento mensal (ex.: 274.644 Kz)

    @Column(nullable = false)
    private LocalDate startDate;  // Data de início (ex.: 30/08/2025)

    @Column(nullable = false)
    private LocalDate endDate;  // Data de término prevista (ex.: 2030)

    @Column(precision = 15, scale = 2)
    private BigDecimal remainingBalance;  // saldo restante

    @ManyToOne
    @JoinColumn(name = "budget_id") // cria a coluna foreign key em Debt
    private Budget budget;

}
