package com.masprog.controller;


import com.masprog.payload.debt.DebtDTO;
import com.masprog.payload.debt.DebtResponseDTO;
import com.masprog.service.debt.DebtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/debts")
public class DebtController {

    @Autowired
    private DebtService debtService;

    @PostMapping
    public ResponseEntity<DebtResponseDTO> addDebt(@RequestBody DebtDTO debtDTO) {
        DebtResponseDTO createdDebt = debtService.addDebt(debtDTO);
        return new ResponseEntity<>(createdDebt, HttpStatus.CREATED);
    }
}
