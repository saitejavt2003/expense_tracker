package com.expensetracker.app.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.expensetracker.app.entity.Expense;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    // ✅ Get all expenses of a user
    List<Expense> findByUserId(Long userId);

    // ✅ Get expenses for a user between dates (Monthly filter)
    List<Expense> findByUserIdAndExpenseDateBetween(
            Long userId,
            LocalDate start,
            LocalDate end
    );

    // ✅ Get expenses by category
    List<Expense> findByCategoryId(Long categoryId);

    // ✅ Total expense between dates
    @Query(
            "SELECT COALESCE(SUM(e.amount), 0) " +
            "FROM Expense e " +
            "WHERE e.expenseDate BETWEEN :start AND :end"
    )
    Double getTotalExpenseBetweenDates(
            @Param("start") LocalDate start,
            @Param("end") LocalDate end
    );

    // ✅ Category-wise expense between dates
    @Query(
            "SELECT e.category.name, SUM(e.amount) " +
            "FROM Expense e " +
            "WHERE e.expenseDate BETWEEN :start AND :end " +
            "GROUP BY e.category.name"
    )
    List<Object[]> getCategoryWiseExpense(
            @Param("start") LocalDate start,
            @Param("end") LocalDate end
    );

    // ❌ REMOVED (this was crashing your project)
    // List<Expense> findByUserAndMonth(Long id, int year, int month);
}
