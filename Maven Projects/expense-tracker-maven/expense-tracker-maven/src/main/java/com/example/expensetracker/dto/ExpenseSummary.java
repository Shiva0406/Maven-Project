package com.example.expensetracker.dto;

import java.math.BigDecimal;
import java.util.Map;

public record ExpenseSummary(
        long totalTransactions,
        BigDecimal totalAmount,
        Map<String, BigDecimal> totalsByCategory
) {}
