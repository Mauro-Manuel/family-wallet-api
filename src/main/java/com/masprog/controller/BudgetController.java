package com.masprog.controller;


import com.masprog.config.AppConstants;
import com.masprog.controller.docs.BudgetControllerDocs;
import com.masprog.model.Budget;
import com.masprog.payload.budget.BudgetDTO;
import com.masprog.payload.budget.BudgetGetAllDTO;
import com.masprog.payload.budget.BudgetResponseDTO;
import com.masprog.payload.category.CategoryDTO;
import com.masprog.payload.category.CategoryResponse;
import com.masprog.repository.BudgetRepository;
import com.masprog.service.budget.BudgetService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/budgets")
@Tag(name = "Orçamentos", description = "Endpoint para gerenciar orçamentos")
public class BudgetController implements BudgetControllerDocs {

    @Autowired
    private BudgetService budgetService;

    @Autowired
    private BudgetRepository budgetRepository;


    @GetMapping
    public ResponseEntity<BudgetGetAllDTO> getAllCategories(
            @RequestParam(name = "pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer pageSize,
            @RequestParam(name = "sortBy", defaultValue = AppConstants.SORT_CATEGORIES_BY, required = false) String sortBy,
            @RequestParam(name = "sortOrder", defaultValue = AppConstants.SORT_DIR, required = false) String sortOrder
    ){
        BudgetGetAllDTO budgetResponse = budgetService.getAllBudgets(pageNumber,
                pageSize, sortBy, sortOrder);
        return new ResponseEntity<>(budgetResponse, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<BudgetResponseDTO> createBudget(@RequestBody BudgetDTO budgetDTO) {
        BudgetResponseDTO createdBudget = budgetService.createBudget(budgetDTO);
        return new ResponseEntity<>(createdBudget, HttpStatus.CREATED);
    }


    @GetMapping("/{id}")
    public ResponseEntity<BudgetResponseDTO> getBudgetId(@PathVariable Long id) {
        BudgetResponseDTO budget = budgetService.getById(id);
        return new ResponseEntity<>(budget, HttpStatus.OK);
    }


    @PostMapping("/{id}/recalculate")
    @Transactional
    public ResponseEntity<BudgetResponseDTO> recalculateBudget(@PathVariable Long id) {
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Budget não encontrado."));
        budgetService.recalculateTotals(budget);
        budgetRepository.save(budget);
        return ResponseEntity.ok(budgetService.toResponseDTO(budget));
    }


}
