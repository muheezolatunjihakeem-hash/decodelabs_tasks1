package com.budgettracker.dto;

import com.budgettracker.model.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionResponse(
        Long id, String title, BigDecimal amount, TransactionType type,
        String category, LocalDate date, String description
) {}
