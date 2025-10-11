package com.marpay.markpay_domain_api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marpay.markpay_domain_api.domain.creditcard.CreditCardForm;
import com.marpay.markpay_domain_api.domain.creditcard.CreditCardResponseDTO;
import com.marpay.markpay_domain_api.service.CreditCardService;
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
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class CreditCardControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private CreditCardService creditCardService;

    @InjectMocks
    private CreditCardController creditCardController;

    private CreditCardResponseDTO creditCardResponseDTO;
    private CreditCardForm creditCardForm;

    @BeforeEach
    void setUp() {
        this.objectMapper = new ObjectMapper();
        this.mockMvc = MockMvcBuilders.standaloneSetup(creditCardController)
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();

        creditCardForm = new CreditCardForm();
        creditCardForm.setName("Test Card");
        creditCardForm.setNumber("1234-5678-9012-3456");
        creditCardForm.setInitialInvoiceValue(new BigDecimal("500.00"));

        // Mock DTO response
        creditCardResponseDTO = new CreditCardResponseDTO(null); // Assuming constructor handles null for setup
        creditCardResponseDTO.setCreditCardId(1L);
        creditCardResponseDTO.setName("Test Card");
        creditCardResponseDTO.setCurrentInvoiceValue(new BigDecimal("500.00"));
        creditCardResponseDTO.setUserId(1L);
    }

    @Test
    void create_shouldReturnCreatedCreditCardDTO() throws Exception {
        when(creditCardService.save(any(CreditCardForm.class))).thenReturn(creditCardResponseDTO);

        mockMvc.perform(post("/credit-cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(creditCardForm)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.creditCardId").value(1L))
                .andExpect(jsonPath("$.name").value("Test Card"))
                .andExpect(jsonPath("$.currentInvoiceValue").value(500.00));
    }

    @Test
    void list_shouldReturnPageOfCreditCardDTOs() throws Exception {
        Page<CreditCardResponseDTO> cardPage = new PageImpl<>(List.of(creditCardResponseDTO));
        when(creditCardService.findAll(any())).thenReturn(cardPage);

        mockMvc.perform(get("/credit-cards"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].creditCardId").value(1L))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void getById_shouldReturnCreditCardDTO() throws Exception {
        when(creditCardService.findById(1L)).thenReturn(creditCardResponseDTO);

        mockMvc.perform(get("/credit-cards/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.creditCardId").value(1L))
                .andExpect(jsonPath("$.name").value("Test Card"));
    }

    @Test
    void update_shouldReturnUpdatedCreditCardDTO() throws Exception {
        when(creditCardService.update(eq(1L), any(CreditCardForm.class))).thenReturn(creditCardResponseDTO);

        mockMvc.perform(put("/credit-cards/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(creditCardForm)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.creditCardId").value(1L));
    }

    @Test
    void delete_shouldReturnNoContent() throws Exception {
        doNothing().when(creditCardService).deleteById(1L);

        mockMvc.perform(delete("/credit-cards/1"))
                .andExpect(status().isNoContent());
    }
}
