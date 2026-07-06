package com.budgetmanager.service;

import com.budgetmanager.dto.DashboardMetricsDto;

public interface DashboardService {
    DashboardMetricsDto getDashboardMetrics(int month, int year);
}
