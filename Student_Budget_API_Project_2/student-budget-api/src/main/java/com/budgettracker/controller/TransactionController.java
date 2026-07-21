package com.budgettracker.controller;

import com.budgettracker.dto.*;
import com.budgettracker.model.TransactionType;
import com.budgettracker.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<TransactionResponse>> all(
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) String category) {
        return ResponseEntity.ok(service.findAll(type, category));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponse> one(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<TransactionResponse> create(
            @Valid @RequestBody TransactionRequest request,
            UriComponentsBuilder uriBuilder) {
        TransactionResponse created = service.create(request);
        URI location = uriBuilder.path("/api/transactions/{id}")
                .buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TransactionResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody TransactionRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/summary")
    public ResponseEntity<BudgetSummary> summary() {
        return ResponseEntity.ok(service.summary());
    }
}
