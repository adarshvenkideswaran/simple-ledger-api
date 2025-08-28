package com.teya.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.teya.dto.TransactionRequest;
import com.teya.model.TransactionType;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@RunWith(SpringRunner.class)
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class LedgerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void shouldHandleCompleteTransactionWorkflow() throws Exception {
        // Start with empty ledger
        mockMvc.perform(get("/api/ledger/balance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(0))
                .andExpect(jsonPath("$.transactionCount").value(0));

        // Make a deposit
        TransactionRequest depositRequest = new TransactionRequest(
                TransactionType.DEPOSIT, new BigDecimal("1000.00"), "Initial deposit");

        mockMvc.perform(post("/api/ledger/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(depositRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("DEPOSIT"))
                .andExpect(jsonPath("$.amount").value(1000.00));

        // Check balance after deposit
        mockMvc.perform(get("/api/ledger/balance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(1000.00))
                .andExpect(jsonPath("$.transactionCount").value(1));

        // Make a withdrawal
        TransactionRequest withdrawalRequest = new TransactionRequest(
                TransactionType.WITHDRAWAL, new BigDecimal("300.00"), "Rent payment");

        mockMvc.perform(post("/api/ledger/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(withdrawalRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("WITHDRAWAL"));

        // Check final balance
        mockMvc.perform(get("/api/ledger/balance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(700.00))
                .andExpect(jsonPath("$.transactionCount").value(2));

        // Verify transaction history
        mockMvc.perform(get("/api/ledger/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].type").value("WITHDRAWAL")) // Most recent first
                .andExpect(jsonPath("$[1].type").value("DEPOSIT"));
    }

    @Test
    public void shouldPreventOverdraftAndHandleErrors() throws Exception {
        // Make small deposit
        TransactionRequest depositRequest = new TransactionRequest(
                TransactionType.DEPOSIT, new BigDecimal("100.00"), "Small deposit");
        mockMvc.perform(post("/api/ledger/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(depositRequest)))
                .andExpect(status().isCreated());

        // Try overdraft
        TransactionRequest overdraftRequest = new TransactionRequest(
                TransactionType.WITHDRAWAL, new BigDecimal("200.00"), "Overdraft attempt");

        mockMvc.perform(post("/api/ledger/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(overdraftRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(containsString("Insufficient funds")));

        // Verify balance unchanged
        mockMvc.perform(get("/api/ledger/balance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(100.00))
                .andExpect(jsonPath("$.transactionCount").value(1));
    }

    @Test
    public void shouldValidateInputAndHandleInvalidRequests() throws Exception {
        // Test invalid JSON
        mockMvc.perform(post("/api/ledger/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"Missing required fields\"}"))
                .andExpect(status().isBadRequest());

        // Test negative amount
        TransactionRequest negativeRequest = new TransactionRequest(
                TransactionType.DEPOSIT, new BigDecimal("-50.00"), "Negative amount");
        mockMvc.perform(post("/api/ledger/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(negativeRequest)))
                .andExpect(status().isBadRequest());

        // Verify ledger unchanged
        mockMvc.perform(get("/api/ledger/balance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(0))
                .andExpect(jsonPath("$.transactionCount").value(0));
    }
} 