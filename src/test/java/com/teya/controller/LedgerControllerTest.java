package com.teya.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.teya.dto.TransactionRequest;
import com.teya.model.Transaction;
import com.teya.model.TransactionType;
import com.teya.service.LedgerService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@RunWith(SpringRunner.class)
@WebMvcTest(LedgerController.class)
public class LedgerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LedgerService ledgerService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void shouldReturnHealthStatus() throws Exception {
        mockMvc.perform(get("/api/ledger/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("healthy"))
                .andExpect(jsonPath("$.service").value("Simple Ledger API"));
    }

    @Test
    public void shouldReturnBalance() throws Exception {
        when(ledgerService.getCurrentBalance()).thenReturn(new BigDecimal("100.00"));
        when(ledgerService.getTransactionCount()).thenReturn(2);

        mockMvc.perform(get("/api/ledger/balance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(100.00))
                .andExpect(jsonPath("$.transactionCount").value(2));
    }

    @Test
    public void shouldCreateTransaction() throws Exception {
        TransactionRequest request = new TransactionRequest(
                TransactionType.DEPOSIT, new BigDecimal("500.00"), "Test deposit");

        Transaction mockTransaction = new Transaction(
                "test-id", TransactionType.DEPOSIT, new BigDecimal("500.00"), 
                "Test deposit", LocalDateTime.now());

        when(ledgerService.recordTransaction(any(), any(), any())).thenReturn(mockTransaction);

        mockMvc.perform(post("/api/ledger/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("DEPOSIT"))
                .andExpect(jsonPath("$.amount").value(500.00));
    }

    @Test
    public void shouldValidateRequest() throws Exception {
        // Test missing required fields
        mockMvc.perform(post("/api/ledger/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"Invalid\"}"))
                .andExpect(status().isBadRequest());

        // Test negative amount
        TransactionRequest request = new TransactionRequest(
                TransactionType.DEPOSIT, new BigDecimal("-100.00"), "Invalid");

        mockMvc.perform(post("/api/ledger/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void shouldHandleServiceErrors() throws Exception {
        TransactionRequest request = new TransactionRequest(
                TransactionType.WITHDRAWAL, new BigDecimal("1000.00"), "Overdraft");

        when(ledgerService.recordTransaction(any(), any(), any()))
                .thenThrow(new IllegalArgumentException("Insufficient funds"));

        mockMvc.perform(post("/api/ledger/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Insufficient funds"));
    }

    @Test
    public void shouldReturnTransactionHistory() throws Exception {
        List<Transaction> mockHistory = Arrays.asList(
                new Transaction("id-1", TransactionType.DEPOSIT, new BigDecimal("100.00"), 
                        "Test", LocalDateTime.now())
        );

        when(ledgerService.getTransactionHistory()).thenReturn(mockHistory);

        mockMvc.perform(get("/api/ledger/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1));
    }
} 