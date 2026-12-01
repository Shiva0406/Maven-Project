package com.example.expensetracker.dto;

import com.example.expensetracker.entity.ExpenseCategory;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseResponse(
        Long id,
        String title,
        String description,
        BigDecimal amount,
        ExpenseCategory category,
        LocalDate expenseDate
) {}
