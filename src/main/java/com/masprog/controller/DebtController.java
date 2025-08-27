package com.masprog.controller;


import com.masprog.config.AppConstants;
import com.masprog.controller.docs.DebtControllerDocs;
import com.masprog.payload.debt.DebtDTO;
import com.masprog.payload.debt.DebtResponseDTO;
import com.masprog.payload.debt.GetAllDebtDTO;
import com.masprog.payload.income.GetAllIncomeDTO;
import com.masprog.service.debt.DebtService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/debts")
@Tag(name = "Dívidas", description = "Endpoint para gerenciar dividas")
public class DebtController implements DebtControllerDocs {

    @Autowired
    private DebtService debtService;

    @PostMapping
    public ResponseEntity<DebtResponseDTO> addDebt(@RequestBody DebtDTO debtDTO) {
        DebtResponseDTO createdDebt = debtService.addDebt(debtDTO);
        return new ResponseEntity<>(createdDebt, HttpStatus.CREATED);
    }


    @GetMapping
    public ResponseEntity<GetAllDebtDTO> getAllCategories(
            @RequestParam(name = "pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer pageSize,
            @RequestParam(name = "sortBy", defaultValue = AppConstants.SORT_CATEGORIES_BY, required = false) String sortBy,
            @RequestParam(name = "sortOrder", defaultValue = AppConstants.SORT_DIR, required = false) String sortOrder
    ){
        GetAllDebtDTO debtResponse = debtService.getAllDebts(pageNumber,
                pageSize, sortBy, sortOrder);
        return new ResponseEntity<>(debtResponse, HttpStatus.OK);
    }
}
