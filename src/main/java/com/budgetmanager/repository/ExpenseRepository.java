package com.budgetmanager.repository;

import com.budgetmanager.entity.Category;
import com.budgetmanager.entity.Expense;
import com.budgetmanager.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByUser(User user);
    
    List<Expense> findByCategory(Category category);
    
    List<Expense> findByUserAndDateBetween(User user, LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT e FROM Expense e WHERE e.user = :user AND MONTH(e.date) = :month AND YEAR(e.date) = :year")
    List<Expense> findByMonth(@Param("user") User user, @Param("month") int month, @Param("year") int year);
    
    List<Expense> findTop10ByUserOrderByDateDesc(User user);
    
    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.user = :user AND MONTH(e.date) = :month AND YEAR(e.date) = :year")
    BigDecimal calculateMonthlyExpense(@Param("user") User user, @Param("month") int month, @Param("year") int year);
    
    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.category = :category AND e.user = :user AND MONTH(e.date) = :month AND YEAR(e.date) = :year")
    BigDecimal calculateCategoryExpense(@Param("category") Category category, @Param("user") User user, @Param("month") int month, @Param("year") int year);
    
    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.user = :user")
    BigDecimal calculateTotalExpense(@Param("user") User user);
    
    @Query("SELECT c.name, SUM(e.amount) FROM Expense e JOIN e.category c WHERE e.user = :user AND MONTH(e.date) = :month AND YEAR(e.date) = :year GROUP BY c.name")
    List<Object[]> getCategoryWiseExpenseReport(@Param("user") User user, @Param("month") int month, @Param("year") int year);
}
