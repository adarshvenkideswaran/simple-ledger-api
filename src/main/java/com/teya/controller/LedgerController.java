package com.teya.controller;

import com.teya.dto.TransactionRequest;
import com.teya.model.Transaction;
import com.teya.service.LedgerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for ledger operations.
 * Provides endpoints for recording transactions, viewing balance, and transaction history.
 */
@RestController
@RequestMapping("/api/ledger")
@Validated
public class LedgerController {
    
    private final LedgerService ledgerService;
    
    @Autowired
    public LedgerController(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }
    
    /**
     * Records a new transaction (deposit or withdrawal).
     * 
     * POST /api/ledger/transactions
     * 
     * Request body example:
     * {
     *   "type": "DEPOSIT",
     *   "amount": 100.50,
     *   "description": "Salary deposit"
     * }
     * 
     * @param request Transaction request containing type, amount, and description
     * @return Created transaction with ID and timestamp
     */
    @PostMapping("/transactions")
    public ResponseEntity<?> recordTransaction(@Valid @RequestBody TransactionRequest request) {
        try {
            Transaction transaction = ledgerService.recordTransaction(
                    request.getType(),
                    request.getAmount(),
                    request.getDescription()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
        } catch (IllegalArgumentException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    /**
     * Gets the current account balance.
     * 
     * GET /api/ledger/balance
     * 
     * @return Current balance as a JSON object
     */
    @GetMapping("/balance")
    public ResponseEntity<Map<String, Object>> getCurrentBalance() {
        BigDecimal balance = ledgerService.getCurrentBalance();
        Map<String, Object> response = new HashMap<>();
        response.put("balance", balance);
        response.put("transactionCount", ledgerService.getTransactionCount());
        return ResponseEntity.ok(response);
    }
    
    /**
     * Gets the complete transaction history.
     * 
     * GET /api/ledger/transactions
     * 
     * @return List of all transactions ordered by timestamp (most recent first)
     */
    @GetMapping("/transactions")
    public ResponseEntity<List<Transaction>> getTransactionHistory() {
        List<Transaction> history = ledgerService.getTransactionHistory();
        return ResponseEntity.ok(history);
    }
    
    /**
     * Gets a specific transaction by ID.
     * 
     * GET /api/ledger/transactions/{id}
     * 
     * @param transactionId The transaction ID
     * @return The transaction if found, 404 if not found
     */
    @GetMapping("/transactions/{id}")
    public ResponseEntity<Transaction> getTransaction(@PathVariable("id") String transactionId) {
        Transaction transaction = ledgerService.getTransaction(transactionId);
        if (transaction != null) {
            return ResponseEntity.ok(transaction);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Health check endpoint.
     * 
     * GET /api/ledger/health
     * 
     * @return Simple health status
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "healthy");
        response.put("service", "Simple Ledger API");
        return ResponseEntity.ok(response);
    }
} 