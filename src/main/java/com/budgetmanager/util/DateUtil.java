package com.budgetmanager.util;

import java.time.LocalDate;
import java.time.YearMonth;

public class DateUtil {
    
    public static LocalDate getStartOfMonth(int month, int year) {
        return YearMonth.of(year, month).atDay(1);
    }
    
    public static LocalDate getEndOfMonth(int month, int year) {
        return YearMonth.of(year, month).atEndOfMonth();
    }
    
    public static int getCurrentMonth() {
        return LocalDate.now().getMonthValue();
    }
    
    public static int getCurrentYear() {
        return LocalDate.now().getYear();
    }
}
