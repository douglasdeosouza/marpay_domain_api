package com.marpay.markpay_domain_api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.marpay.markpay_domain_api.domain.transaction.Transaction;
import com.marpay.markpay_domain_api.domain.transaction.TransactionForm;
import com.marpay.markpay_domain_api.domain.transaction.TransactionType;
import com.marpay.markpay_domain_api.domain.user.User;
import com.marpay.markpay_domain_api.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class TransactionControllerTest {

    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @Mock
    private TransactionService transactionService;

    @InjectMocks
    private TransactionController transactionController;

    private Transaction transaction;
    private TransactionForm transactionForm;
    private User user;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.standaloneSetup(transactionController)
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());

        user = new User();
        user.setUserId(1L);

        transactionForm = new TransactionForm();
        transactionForm.setDescription("Lunch");
        transactionForm.setValue(new BigDecimal("25.50"));
        transactionForm.setDate(LocalDate.now());
        transactionForm.setType(TransactionType.EXPENSE);
        transactionForm.setUserId(1L);

        transaction = new Transaction(transactionForm, user);
        transaction.setTransactionId(1L);
    }

    @Test
    void create_shouldReturnCreatedTransaction() throws Exception {
        when(transactionService.save(any(TransactionForm.class))).thenReturn(transaction);

        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(transactionForm)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionId").value(1L))
                .andExpect(jsonPath("$.description").value("Lunch"));
    }

    @Test
    void list_shouldReturnPageOfTransactions() throws Exception {
        Page<Transaction> transactionPage = new PageImpl<>(List.of(transaction)); // Corrected line
        when(transactionService.findAll(any())).thenReturn(transactionPage);

        mockMvc.perform(get("/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].transactionId").value(1L))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void getById_shouldReturnTransaction() throws Exception {
        when(transactionService.findById(1L)).thenReturn(transaction);

        mockMvc.perform(get("/transactions/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transactionId").value(1L))
                .andExpect(jsonPath("$.description").value("Lunch"));
    }

    @Test
    void update_shouldReturnUpdatedTransaction() throws Exception {
        when(transactionService.update(eq(1L), any(TransactionForm.class))).thenReturn(transaction);

        mockMvc.perform(put("/transactions/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(transactionForm)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transactionId").value(1L));
    }

    @Test
    void delete_shouldReturnNoContent() throws Exception {
        doNothing().when(transactionService).deleteById(1L);

        mockMvc.perform(delete("/transactions/1"))
                .andExpect(status().isNoContent());
    }
}
