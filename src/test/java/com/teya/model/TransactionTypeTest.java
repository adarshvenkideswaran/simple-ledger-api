package com.teya.model;

import org.junit.Test;

import static org.junit.Assert.*;

public class TransactionTypeTest {

    @Test
    public void shouldHaveRequiredTransactionTypes() {
        TransactionType[] values = TransactionType.values();
        assertEquals(2, values.length);
        
        assertEquals("DEPOSIT", TransactionType.DEPOSIT.name());
        assertEquals("WITHDRAWAL", TransactionType.WITHDRAWAL.name());
    }

    @Test
    public void shouldWorkWithValueOf() {
        assertEquals(TransactionType.DEPOSIT, TransactionType.valueOf("DEPOSIT"));
        assertEquals(TransactionType.WITHDRAWAL, TransactionType.valueOf("WITHDRAWAL"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void shouldThrowExceptionForInvalidType() {
        TransactionType.valueOf("INVALID");
    }
} 