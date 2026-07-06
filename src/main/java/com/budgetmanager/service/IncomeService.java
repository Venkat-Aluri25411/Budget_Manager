package com.budgetmanager.service;

import com.budgetmanager.dto.IncomeDto;
import java.util.List;

public interface IncomeService {
    IncomeDto createIncome(IncomeDto incomeDto);
    IncomeDto updateIncome(Long id, IncomeDto incomeDto);
    void deleteIncome(Long id);
    IncomeDto getIncomeById(Long id);
    List<IncomeDto> getAllIncomes();
}
