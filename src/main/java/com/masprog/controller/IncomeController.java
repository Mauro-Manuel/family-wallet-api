package com.masprog.controller;


import com.masprog.config.AppConstants;
import com.masprog.controller.docs.IncomeControllerDoces;
import com.masprog.payload.category.CategoryDTO;
import com.masprog.payload.income.GetAllIncomeDTO;
import com.masprog.payload.income.IncomeDTO;
import com.masprog.payload.income.IncomeResponseDTO;
import com.masprog.service.income.IncomeService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/incomes")
@Tag(name = "Rendimentos", description = "Endpoint para gerenciar rendimentos extras")
public class IncomeController implements IncomeControllerDoces {

    @Autowired
    private IncomeService incomeService;

    @PostMapping
    public ResponseEntity<IncomeResponseDTO> addIncome(@RequestBody IncomeDTO incomeDTO) {
        IncomeResponseDTO createdIncome = incomeService.addIncome(incomeDTO);
        return new ResponseEntity<>(createdIncome,HttpStatus.CREATED);
    }


    @GetMapping
    public ResponseEntity<GetAllIncomeDTO> getAllCategories(
            @RequestParam(name = "pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer pageSize,
            @RequestParam(name = "sortBy", defaultValue = AppConstants.SORT_CATEGORIES_BY, required = false) String sortBy,
            @RequestParam(name = "sortOrder", defaultValue = AppConstants.SORT_DIR, required = false) String sortOrder
    ){
        GetAllIncomeDTO incomeResponse = incomeService.getAllIncomes(pageNumber,
                pageSize, sortBy, sortOrder);
        return new ResponseEntity<>(incomeResponse, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<IncomeResponseDTO> getIncomeId(@PathVariable Long id) {
        IncomeResponseDTO income = incomeService.getById(id);
        return new ResponseEntity<>(income, HttpStatus.OK);
    }

    @GetMapping("/budget/{budgetId}")
    public ResponseEntity<GetAllIncomeDTO> getIncomesByBudgetId(
            @PathVariable Long budgetId,
            @RequestParam(name = "pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer pageSize,
            @RequestParam(name = "sortBy", defaultValue = AppConstants.SORT_CATEGORIES_BY, required = false) String sortBy,
            @RequestParam(name = "sortOrder", defaultValue = AppConstants.SORT_DIR, required = false) String sortOrder) {
        GetAllIncomeDTO incomeResponse = incomeService.getIncomesByBudgetId(budgetId, pageNumber, pageSize, sortBy, sortOrder);
        return new ResponseEntity<>(incomeResponse, HttpStatus.OK);
    }

//    @DeleteMapping("/{id}")
//    public ResponseEntity<Void> deleteIncome(@PathVariable Long id) {
//        incomeService.deleteIncome(id);
//        return ResponseEntity.noContent().build();
//    }


    @DeleteMapping("/{id}")
    public ResponseEntity<IncomeDTO> deleteIncome(@PathVariable Long id) {
        IncomeDTO deleteIncome = incomeService.deleteIncome(id);
        return new ResponseEntity<>(deleteIncome, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<IncomeResponseDTO> updateIncome(@PathVariable Long id, @RequestBody IncomeDTO incomeDTO) {
        IncomeResponseDTO incomeResponse = incomeService.updateIncome(id, incomeDTO);
        return new ResponseEntity<>(incomeResponse, HttpStatus.OK);
    }
}
