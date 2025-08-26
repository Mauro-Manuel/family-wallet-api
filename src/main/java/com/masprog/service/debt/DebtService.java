package com.masprog.service.debt;

import com.masprog.payload.debt.DebtDTO;
import com.masprog.payload.debt.DebtResponseDTO;

public interface DebtService {

    DebtResponseDTO addDebt(DebtDTO debtDTO);
}
