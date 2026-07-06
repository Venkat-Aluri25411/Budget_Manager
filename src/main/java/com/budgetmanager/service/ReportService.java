package com.budgetmanager.service;

import com.budgetmanager.dto.ReportDto;

public interface ReportService {
    ReportDto generateMonthlyReport(int month, int year);
}
