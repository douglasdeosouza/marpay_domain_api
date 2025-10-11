package com.marpay.markpay_domain_api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.marpay.markpay_domain_api.domain.transaction.TransactionForm;
import com.marpay.markpay_domain_api.domain.transaction.TransactionResponseDTO;
import com.marpay.markpay_domain_api.domain.transaction.TransactionType;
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

    private TransactionResponseDTO transactionResponseDTO;
    private TransactionForm transactionForm;

    @BeforeEach
    void setUp() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());

        this.mockMvc = MockMvcBuilders.standaloneSetup(transactionController)
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();

        transactionForm = new TransactionForm();
        transactionForm.setDescription("Lunch");
        transactionForm.setValue(new BigDecimal("25.50"));
        transactionForm.setDate(LocalDate.now());
        transactionForm.setType(TransactionType.EXPENSE);
        transactionForm.setAccountId(1L);

        // Mock DTO response
        transactionResponseDTO = new TransactionResponseDTO(null); // Assuming constructor handles null for setup
        transactionResponseDTO.setTransactionId(1L);
        transactionResponseDTO.setDescription("Lunch");
        transactionResponseDTO.setValue(new BigDecimal("25.50"));
        transactionResponseDTO.setAccountId(1L);
    }

    @Test
    void create_shouldReturnCreatedTransactionDTO() throws Exception {
        when(transactionService.save(any(TransactionForm.class))).thenReturn(transactionResponseDTO);

        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(transactionForm)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionId").value(1L))
                .andExpect(jsonPath("$.description").value("Lunch"));
    }

    @Test
    void list_shouldReturnPageOfTransactionDTOs() throws Exception {
        Page<TransactionResponseDTO> transactionPage = new PageImpl<>(List.of(transactionResponseDTO));
        when(transactionService.findAll(any())).thenReturn(transactionPage);

        mockMvc.perform(get("/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].transactionId").value(1L))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void getById_shouldReturnTransactionDTO() throws Exception {
        when(transactionService.findById(1L)).thenReturn(transactionResponseDTO);

        mockMvc.perform(get("/transactions/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transactionId").value(1L))
                .andExpect(jsonPath("$.description").value("Lunch"));
    }

    @Test
    void update_shouldReturnUpdatedTransactionDTO() throws Exception {
        when(transactionService.update(eq(1L), any(TransactionForm.class))).thenReturn(transactionResponseDTO);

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
