package com.teya.model;

import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.*;

public class TransactionTest {

    @Test
    public void shouldCreateTransactionWithGeneratedIdAndTimestamp() {
        Transaction transaction = new Transaction(TransactionType.DEPOSIT, new BigDecimal("100.00"), "Test");

        assertNotNull(transaction.getId());
        assertFalse(transaction.getId().isEmpty());
        assertEquals(TransactionType.DEPOSIT, transaction.getType());
        assertEquals(new BigDecimal("100.00"), transaction.getAmount());
        assertEquals("Test", transaction.getDescription());
        assertNotNull(transaction.getTimestamp());
    }

    @Test
    public void shouldCreateBothTransactionTypes() {
        Transaction deposit = new Transaction(TransactionType.DEPOSIT, new BigDecimal("100.00"), "Deposit");
        Transaction withdrawal = new Transaction(TransactionType.WITHDRAWAL, new BigDecimal("50.00"), "Withdrawal");

        assertEquals(TransactionType.DEPOSIT, deposit.getType());
        assertEquals(TransactionType.WITHDRAWAL, withdrawal.getType());
        assertNotEquals(deposit.getId(), withdrawal.getId());
    }

    @Test
    public void shouldHandleVariousDescriptions() {
        Transaction nullDesc = new Transaction(TransactionType.DEPOSIT, new BigDecimal("50.00"), null);
        Transaction emptyDesc = new Transaction(TransactionType.DEPOSIT, new BigDecimal("50.00"), "");

        assertNull(nullDesc.getDescription());
        assertEquals("", emptyDesc.getDescription());
    }
} 