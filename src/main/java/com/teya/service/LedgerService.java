package com.teya.service;

import com.teya.model.Transaction;
import com.teya.model.TransactionType;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Service class that handles ledger operations.
 * Uses in-memory storage with thread-safe operations.
 */
@Service
public class LedgerService {
    
    // Using ConcurrentHashMap for thread-safe operations
    private final ConcurrentHashMap<String, Transaction> transactions = new ConcurrentHashMap<>();
    
    // ReadWriteLock for balance calculations to ensure consistency
    private final ReadWriteLock lock = new ReentrantReadWriteLock();
    
    /**
     * Records a new transaction (deposit or withdrawal).
     * 
     * @param type Transaction type (DEPOSIT or WITHDRAWAL)
     * @param amount Transaction amount (must be positive)
     * @param description Optional description for the transaction
     * @return The created transaction
     * @throws IllegalArgumentException if amount is negative or zero
     */
    public Transaction recordTransaction(TransactionType type, BigDecimal amount, String description) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        
        // For withdrawals, check if sufficient balance exists
        if (type == TransactionType.WITHDRAWAL) {
            lock.readLock().lock();
            try {
                BigDecimal currentBalance = getCurrentBalance();
                if (currentBalance.compareTo(amount) < 0) {
                    throw new IllegalArgumentException("Insufficient funds. Current balance: " + currentBalance);
                }
            } finally {
                lock.readLock().unlock();
            }
        }
        
        Transaction transaction = new Transaction(type, amount, description);
        
        lock.writeLock().lock();
        try {
            transactions.put(transaction.getId(), transaction);
        } finally {
            lock.writeLock().unlock();
        }
        
        return transaction;
    }
    
    /**
     * Calculates and returns the current balance.
     * Balance = Sum of all deposits - Sum of all withdrawals
     * 
     * @return Current balance
     */
    public BigDecimal getCurrentBalance() {
        lock.readLock().lock();
        try {
            return transactions.values().stream()
                    .map(transaction -> {
                        if (transaction.getType() == TransactionType.DEPOSIT) {
                            return transaction.getAmount();
                        } else {
                            return transaction.getAmount().negate();
                        }
                    })
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        } finally {
            lock.readLock().unlock();
        }
    }
    
    /**
     * Returns the transaction history ordered by timestamp (most recent first).
     * 
     * @return List of all transactions
     */
    public List<Transaction> getTransactionHistory() {
        lock.readLock().lock();
        try {
            List<Transaction> history = new ArrayList<>(transactions.values());
            // Sort by timestamp in descending order (most recent first)
            history.sort((t1, t2) -> t2.getTimestamp().compareTo(t1.getTimestamp()));
            return history;
        } finally {
            lock.readLock().unlock();
        }
    }
    
    /**
     * Gets a specific transaction by ID.
     * 
     * @param transactionId The transaction ID
     * @return The transaction if found, null otherwise
     */
    public Transaction getTransaction(String transactionId) {
        return transactions.get(transactionId);
    }
    
    /**
     * Returns the total number of transactions.
     * 
     * @return Number of transactions
     */
    public int getTransactionCount() {
        return transactions.size();
    }
} 