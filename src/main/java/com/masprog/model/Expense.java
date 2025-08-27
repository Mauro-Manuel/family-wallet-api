package com.masprog.model;

import com.masprog.model.enums.TypeExpense;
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
@Table(name = "expenses")
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String description;

    @Column(precision = 15, scale = 2, nullable = false)
    private BigDecimal amount;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column
    private LocalDate date;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TypeExpense typeExpense;

    @ManyToOne
    @JoinColumn(name = "budget_id") // cria a coluna foreign key em Expense
    private Budget budget;


}
