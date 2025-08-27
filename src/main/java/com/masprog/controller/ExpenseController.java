package com.masprog.controller;


import com.masprog.config.AppConstants;
import com.masprog.controller.docs.ExpenseControllerDocs;
import com.masprog.payload.expense.ExpenseDTO;
import com.masprog.payload.expense.ExpenseResponseDTO;
import com.masprog.payload.expense.GetAllExpenseDTO;
import com.masprog.payload.income.GetAllIncomeDTO;
import com.masprog.payload.income.IncomeDTO;
import com.masprog.payload.income.IncomeResponseDTO;
import com.masprog.service.expense.ExpenseService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/expenses")
@Tag(name = "Despesas", description = "Endpoint para gerenciar despesas")
public class ExpenseController implements ExpenseControllerDocs {

    @Autowired
    private ExpenseService expenseService;

    @PostMapping
    public ResponseEntity<ExpenseResponseDTO> addExpense(@RequestBody ExpenseDTO expenseDTO) {
        ExpenseResponseDTO createdExpense = expenseService.addExpense(expenseDTO);
        return new ResponseEntity<>(createdExpense, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<GetAllExpenseDTO> getAllCategories(
            @RequestParam(name = "pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer pageSize,
            @RequestParam(name = "sortBy", defaultValue = AppConstants.SORT_CATEGORIES_BY, required = false) String sortBy,
            @RequestParam(name = "sortOrder", defaultValue = AppConstants.SORT_DIR, required = false) String sortOrder
    ){
        GetAllExpenseDTO expenseResponse = expenseService.getAllExpense(pageNumber,
                pageSize, sortBy, sortOrder);
        return new ResponseEntity<>(expenseResponse, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExpenseResponseDTO> getExpenseId(@PathVariable Long id) {
        ExpenseResponseDTO expense = expenseService.getById(id);
        return new ResponseEntity<>(expense, HttpStatus.OK);
    }


    @GetMapping("/budget/{budgetId}")
    public ResponseEntity<GetAllExpenseDTO> getExpensesByBudgetId(
            @PathVariable Long budgetId,
            @RequestParam(name = "pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer pageSize,
            @RequestParam(name = "sortBy", defaultValue = AppConstants.SORT_CATEGORIES_BY, required = false) String sortBy,
            @RequestParam(name = "sortOrder", defaultValue = AppConstants.SORT_DIR, required = false) String sortOrder) {
        GetAllExpenseDTO expenseResponse = expenseService.getIncomesByBudgetId(budgetId, pageNumber, pageSize, sortBy, sortOrder);
        return new ResponseEntity<>(expenseResponse, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ExpenseDTO> deleteExpense(@PathVariable Long id) {
        ExpenseDTO deleteExpense = expenseService.deleteIncome(id);
        return new ResponseEntity<>(deleteExpense, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExpenseResponseDTO> updateExpense(@PathVariable Long id, @RequestBody ExpenseDTO expenseDTO) {
        ExpenseResponseDTO expenseResponse = expenseService.updateExpense(id, expenseDTO);
        return new ResponseEntity<>(expenseResponse, HttpStatus.OK);
    }
}
