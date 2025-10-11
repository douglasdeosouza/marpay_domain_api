package com.marpay.markpay_domain_api.service;

import com.marpay.markpay_domain_api.domain.account.Account;
import com.marpay.markpay_domain_api.domain.account.AccountForm;
import com.marpay.markpay_domain_api.domain.account.AccountResponseDTO;
import com.marpay.markpay_domain_api.domain.user.SubscriptionType;
import com.marpay.markpay_domain_api.domain.user.User;
import com.marpay.markpay_domain_api.exception.SubscriptionPlanException;
import com.marpay.markpay_domain_api.repository.AccountRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountService accountService;

    private User userFree;
    private User userPremium;
    private AccountForm accountForm;

    @BeforeEach
    void setUp() {
        userFree = new User();
        userFree.setUserId(1L);
        userFree.setEmail("free@user.com");
        userFree.setSubscriptionType(SubscriptionType.FREE);

        userPremium = new User();
        userPremium.setUserId(2L);
        userPremium.setEmail("premium@user.com");
        userPremium.setSubscriptionType(SubscriptionType.LIFETIME);

        accountForm = new AccountForm();
        accountForm.setName("Test Account");
        accountForm.setInitialBalance(new BigDecimal("100.00"));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void mockSecurityContext(User user) {
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
        SecurityContext securityContext = Mockito.mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    void save_whenFreeUserHasNoAccounts_shouldSucceed() {
        mockSecurityContext(userFree);
        when(accountRepository.countByUser(userFree)).thenReturn(0L);
        when(accountRepository.save(any(Account.class))).thenAnswer(inv -> {
            Account account = inv.getArgument(0);
            account.setAccountId(1L); // Simulate saving
            return account;
        });

        AccountResponseDTO result = accountService.save(accountForm);

        assertThat(result).isNotNull();
        assertThat(result.getUserId()).isEqualTo(userFree.getUserId());
        assertThat(result.getName()).isEqualTo("Test Account");
    }

    @Test
    void findAll_shouldReturnPageOfAccountDTOs() {
        mockSecurityContext(userFree);
        Account account = new Account(accountForm, userFree);
        Page<Account> expectedPage = new PageImpl<>(List.of(account));
        when(accountRepository.findAllByUser(userFree, Pageable.unpaged())).thenReturn(expectedPage);

        Page<AccountResponseDTO> result = accountService.findAll(Pageable.unpaged());

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getUserId()).isEqualTo(userFree.getUserId());
    }

    @Test
    void findById_whenUserOwnsAccount_shouldReturnAccountDTO() {
        mockSecurityContext(userFree);
        Account account = new Account(accountForm, userFree);
        account.setAccountId(1L);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));

        AccountResponseDTO result = accountService.findById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getAccountId()).isEqualTo(1L);
    }

    @Test
    void findById_whenUserDoesNotOwnAccount_shouldThrowException() {
        mockSecurityContext(userPremium); // User 2 is authenticated
        Account accountOfUser1 = new Account(accountForm, userFree); // Account belongs to User 1
        when(accountRepository.findById(1L)).thenReturn(Optional.of(accountOfUser1));

        assertThatThrownBy(() -> accountService.findById(1L))
                .isInstanceOf(AccessDeniedException.class);
    }
}
