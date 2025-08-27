package com.masprog.service.debt;

import com.masprog.payload.category.CategoryResponse;
import com.masprog.payload.debt.DebtDTO;
import com.masprog.payload.debt.DebtResponseDTO;
import com.masprog.payload.debt.GetAllDebtDTO;

public interface DebtService {

    DebtResponseDTO addDebt(DebtDTO debtDTO);
    GetAllDebtDTO getAllDebts(Integer pageNumber,
                              Integer pageSize,
                              String sortBy,
                              String sortOrder);
}
