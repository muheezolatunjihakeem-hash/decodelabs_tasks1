package com.budgettracker.dto;

import java.math.BigDecimal;

public record BudgetSummary(
        BigDecimal totalIncome,
        BigDecimal totalExpenses,
        BigDecimal balance,
        long transactionCount
) {}
