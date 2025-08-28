package com.teya.service;

import com.teya.model.Transaction;
import com.teya.model.TransactionType;
import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.*;

public class LedgerServiceTest {

    private LedgerService ledgerService;

    @Before
    public void setUp() {
        ledgerService = new LedgerService();
    }

    @Test
    public void shouldStartWithZeroBalance() {
        assertEquals(BigDecimal.ZERO, ledgerService.getCurrentBalance());
        assertEquals(0, ledgerService.getTransactionCount());
    }

    @Test
    public void shouldRecordTransactions() {
        // Test deposit
        Transaction deposit = ledgerService.recordTransaction(
                TransactionType.DEPOSIT, new BigDecimal("100.00"), "Test deposit");
        
        assertNotNull(deposit);
        assertEquals(TransactionType.DEPOSIT, deposit.getType());
        assertEquals(new BigDecimal("100.00"), deposit.getAmount());
        assertEquals(new BigDecimal("100.00"), ledgerService.getCurrentBalance());
        
        // Test withdrawal
        Transaction withdrawal = ledgerService.recordTransaction(
                TransactionType.WITHDRAWAL, new BigDecimal("30.00"), "Test withdrawal");
        
        assertEquals(TransactionType.WITHDRAWAL, withdrawal.getType());
        assertEquals(new BigDecimal("70.00"), ledgerService.getCurrentBalance());
        assertEquals(2, ledgerService.getTransactionCount());
    }

    @Test(expected = IllegalArgumentException.class)
    public void shouldPreventNullAmount() {
        ledgerService.recordTransaction(TransactionType.DEPOSIT, null, "Test");
    }

    @Test(expected = IllegalArgumentException.class)
    public void shouldPreventZeroAmount() {
        ledgerService.recordTransaction(TransactionType.DEPOSIT, BigDecimal.ZERO, "Test");
    }

    @Test(expected = IllegalArgumentException.class)
    public void shouldPreventNegativeAmount() {
        ledgerService.recordTransaction(TransactionType.DEPOSIT, new BigDecimal("-10.00"), "Test");
    }

    @Test
    public void shouldPreventOverdraft() {
        ledgerService.recordTransaction(TransactionType.DEPOSIT, new BigDecimal("50.00"), "Initial");
        
        try {
            ledgerService.recordTransaction(TransactionType.WITHDRAWAL, new BigDecimal("100.00"), "Overdraft");
            fail("Expected IllegalArgumentException for overdraft");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Insufficient funds"));
        }
        
        assertEquals(new BigDecimal("50.00"), ledgerService.getCurrentBalance());
    }

    @Test
    public void shouldCalculateBalanceCorrectly() {
        ledgerService.recordTransaction(TransactionType.DEPOSIT, new BigDecimal("1000.00"), "Salary");
        ledgerService.recordTransaction(TransactionType.WITHDRAWAL, new BigDecimal("250.00"), "Rent");
        ledgerService.recordTransaction(TransactionType.DEPOSIT, new BigDecimal("500.00"), "Bonus");
        
        assertEquals(new BigDecimal("1250.00"), ledgerService.getCurrentBalance());
        assertEquals(3, ledgerService.getTransactionCount());
    }
} 