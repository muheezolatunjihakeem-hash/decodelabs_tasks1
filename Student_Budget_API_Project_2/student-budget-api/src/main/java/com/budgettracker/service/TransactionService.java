package com.budgettracker.service;

import com.budgettracker.dto.*;
import com.budgettracker.exception.ResourceNotFoundException;
import com.budgettracker.model.*;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TransactionService {
    private final Map<Long, Transaction> transactions = new ConcurrentHashMap<>();
    private final AtomicLong ids = new AtomicLong();

    @PostConstruct
    void seed() {
        create(new TransactionRequest("Part-time salary", new BigDecimal("650.00"),
                TransactionType.INCOME, "Salary", LocalDate.now().minusDays(5),
                "Monthly student job income"));
        create(new TransactionRequest("Groceries", new BigDecimal("42.75"),
                TransactionType.EXPENSE, "Food", LocalDate.now().minusDays(2),
                "Weekly groceries"));
        create(new TransactionRequest("Bus card top-up", new BigDecimal("20.00"),
                TransactionType.EXPENSE, "Transport", LocalDate.now().minusDays(1),
                "Public transport"));
    }

    public List<TransactionResponse> findAll(TransactionType type, String category) {
        return transactions.values().stream()
                .filter(t -> type == null || t.getType() == type)
                .filter(t -> category == null || category.isBlank()
                        || t.getCategory().equalsIgnoreCase(category.trim()))
                .sorted(Comparator.comparing(Transaction::getDate).reversed()
                        .thenComparing(Transaction::getId, Comparator.reverseOrder()))
                .map(this::response)
                .toList();
    }

    public TransactionResponse findById(Long id) {
        return response(existing(id));
    }

    public TransactionResponse create(TransactionRequest r) {
        long id = ids.incrementAndGet();
        Transaction t = new Transaction(id, r.title().trim(), r.amount(), r.type(),
                r.category().trim(), r.date(), clean(r.description()));
        transactions.put(id, t);
        return response(t);
    }

    public TransactionResponse update(Long id, TransactionRequest r) {
        Transaction t = existing(id);
        t.setTitle(r.title().trim());
        t.setAmount(r.amount());
        t.setType(r.type());
        t.setCategory(r.category().trim());
        t.setDate(r.date());
        t.setDescription(clean(r.description()));
        return response(t);
    }

    public void delete(Long id) {
        if (transactions.remove(id) == null) {
            throw new ResourceNotFoundException("Transaction with id " + id + " was not found");
        }
    }

    public BudgetSummary summary() {
        BigDecimal income = transactions.values().stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .map(Transaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal expenses = transactions.values().stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .map(Transaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new BudgetSummary(income, expenses, income.subtract(expenses), transactions.size());
    }

    private Transaction existing(Long id) {
        Transaction t = transactions.get(id);
        if (t == null) {
            throw new ResourceNotFoundException("Transaction with id " + id + " was not found");
        }
        return t;
    }

    private TransactionResponse response(Transaction t) {
        return new TransactionResponse(t.getId(), t.getTitle(), t.getAmount(), t.getType(),
                t.getCategory(), t.getDate(), t.getDescription());
    }

    private String clean(String text) {
        return text == null || text.isBlank() ? null : text.trim();
    }
}
