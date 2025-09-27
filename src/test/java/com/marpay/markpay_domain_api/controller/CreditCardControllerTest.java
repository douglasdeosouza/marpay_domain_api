package com.marpay.markpay_domain_api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marpay.markpay_domain_api.domain.creditcard.CreditCard;
import com.marpay.markpay_domain_api.domain.creditcard.CreditCardForm;
import com.marpay.markpay_domain_api.domain.user.User;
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

    private CreditCard creditCard;
    private CreditCardForm creditCardForm;
    private User user;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.standaloneSetup(creditCardController)
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();
        this.objectMapper = new ObjectMapper();

        user = new User();
        user.setUserId(1L);

        creditCardForm = new CreditCardForm();
        creditCardForm.setName("Test Card");
        creditCardForm.setNumber("1234-5678-9012-3456");
        creditCardForm.setExpiryMonth("12");
        creditCardForm.setExpiryYear("2025");
        creditCardForm.setInitialInvoiceValue(new BigDecimal("500.00"));
        creditCardForm.setUserId(1L);

        creditCard = new CreditCard(creditCardForm, user);
        creditCard.setCreditCardId(1L);
    }

    @Test
    void create_shouldReturnCreatedCreditCard() throws Exception {
        when(creditCardService.save(any(CreditCardForm.class))).thenReturn(creditCard);

        mockMvc.perform(post("/credit-cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(creditCardForm)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.creditCardId").value(1L))
                .andExpect(jsonPath("$.name").value("Test Card"));
    }

    @Test
    void list_shouldReturnPageOfCreditCards() throws Exception {
        Page<CreditCard> creditCardPage = new PageImpl<>(List.of(creditCard)); // Corrected line
        when(creditCardService.findAll(any())).thenReturn(creditCardPage);

        mockMvc.perform(get("/credit-cards"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].creditCardId").value(1L))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void getById_shouldReturnCreditCard() throws Exception {
        when(creditCardService.findById(1L)).thenReturn(creditCard);

        mockMvc.perform(get("/credit-cards/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.creditCardId").value(1L))
                .andExpect(jsonPath("$.name").value("Test Card"));
    }

    @Test
    void update_shouldReturnUpdatedCreditCard() throws Exception {
        when(creditCardService.update(eq(1L), any(CreditCardForm.class))).thenReturn(creditCard);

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
