package com.budgettracker.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiInfoController {
    @GetMapping
    public ResponseEntity<Map<String, Object>> info() {
        return ResponseEntity.ok(Map.of(
                "application", "Student Budget Tracker API",
                "version", "1.0.0",
                "status", "running",
                "transactions", "/api/transactions",
                "summary", "/api/transactions/summary"
        ));
    }
}
