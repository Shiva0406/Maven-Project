package com.example.expensetracker.repository;

import com.example.expensetracker.entity.Expense;
import com.example.expensetracker.entity.ExpenseCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByCategory(ExpenseCategory category);

    List<Expense> findByExpenseDateBetween(LocalDate start, LocalDate end);

    @Query("select coalesce(sum(e.amount), 0) from Expense e")
    BigDecimal calculateTotal();

    @Query("select e.category, sum(e.amount) from Expense e group by e.category")
    List<Object[]> calculateTotalsByCategory();

    @Query("""
           select e from Expense e
           where (:category is null or e.category = :category)
             and (:start is null or e.expenseDate >= :start)
             and (:end is null or e.expenseDate <= :end)
           """)
    List<Expense> search(@Param("category") ExpenseCategory category,
                         @Param("start") LocalDate start,
                         @Param("end") LocalDate end);
}
