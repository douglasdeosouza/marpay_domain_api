package com.marpay.markpay_domain_api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marpay.markpay_domain_api.domain.account.AccountForm;
import com.marpay.markpay_domain_api.domain.account.AccountResponseDTO;
import com.marpay.markpay_domain_api.service.AccountService;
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
class AccountControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private AccountService accountService;

    @InjectMocks
    private AccountController accountController;

    private AccountResponseDTO accountResponseDTO;
    private AccountForm accountForm;

    @BeforeEach
    void setUp() {
        this.objectMapper = new ObjectMapper();
        this.mockMvc = MockMvcBuilders.standaloneSetup(accountController)
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();

        accountForm = new AccountForm();
        accountForm.setName("Test Account");
        accountForm.setInitialBalance(new BigDecimal("100.00"));

        // Mock DTO response
        accountResponseDTO = new AccountResponseDTO(null); // Assuming constructor handles null for setup
        accountResponseDTO.setAccountId(1L);
        accountResponseDTO.setName("Test Account");
        accountResponseDTO.setCurrentBalance(new BigDecimal("100.00"));
        accountResponseDTO.setUserId(1L);
    }

    @Test
    void create_shouldReturnCreatedAccountDTO() throws Exception {
        when(accountService.save(any(AccountForm.class))).thenReturn(accountResponseDTO);

        mockMvc.perform(post("/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(accountForm)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountId").value(1L))
                .andExpect(jsonPath("$.name").value("Test Account"))
                .andExpect(jsonPath("$.currentBalance").value(100.00));
    }

    @Test
    void list_shouldReturnPageOfAccountDTOs() throws Exception {
        Page<AccountResponseDTO> accountPage = new PageImpl<>(List.of(accountResponseDTO));
        when(accountService.findAll(any())).thenReturn(accountPage);

        mockMvc.perform(get("/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].accountId").value(1L))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void getById_shouldReturnAccountDTO() throws Exception {
        when(accountService.findById(1L)).thenReturn(accountResponseDTO);

        mockMvc.perform(get("/accounts/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId").value(1L))
                .andExpect(jsonPath("$.name").value("Test Account"));
    }

    @Test
    void update_shouldReturnUpdatedAccountDTO() throws Exception {
        when(accountService.update(eq(1L), any(AccountForm.class))).thenReturn(accountResponseDTO);

        mockMvc.perform(put("/accounts/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(accountForm)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId").value(1L));
    }

    @Test
    void delete_shouldReturnNoContent() throws Exception {
        doNothing().when(accountService).deleteById(1L);

        mockMvc.perform(delete("/accounts/1"))
                .andExpect(status().isNoContent());
    }
}
