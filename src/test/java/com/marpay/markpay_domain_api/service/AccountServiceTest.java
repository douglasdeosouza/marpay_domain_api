package com.marpay.markpay_domain_api.service;

import com.marpay.markpay_domain_api.domain.account.Account;
import com.marpay.markpay_domain_api.domain.account.AccountForm;
import com.marpay.markpay_domain_api.domain.user.SubscriptionType;
import com.marpay.markpay_domain_api.domain.user.User;
import com.marpay.markpay_domain_api.exception.SubscriptionPlanException;
import com.marpay.markpay_domain_api.repository.AccountRepository;
import jakarta.persistence.EntityNotFoundException;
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
        userFree.setUsername("freeUser");
        userFree.setSubscriptionType(SubscriptionType.FREE);

        userPremium = new User();
        userPremium.setUserId(2L);
        userPremium.setUsername("premiumUser");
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
        when(accountRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));

        Account result = accountService.save(accountForm);

        assertThat(result).isNotNull();
        assertThat(result.getUser()).isEqualTo(userFree);
        verify(accountRepository).save(any(Account.class));
    }

    @Test
    void save_whenFreeUserHasOneAccount_shouldThrowException() {
        mockSecurityContext(userFree);
        when(accountRepository.countByUser(userFree)).thenReturn(1L);

        assertThatThrownBy(() -> accountService.save(accountForm))
                .isInstanceOf(SubscriptionPlanException.class)
                .hasMessageContaining("Free plan users can only register one account");

        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void save_whenPremiumUser_shouldSucceed() {
        mockSecurityContext(userPremium);
        when(accountRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));

        Account result = accountService.save(accountForm);

        assertThat(result).isNotNull();
        assertThat(result.getUser()).isEqualTo(userPremium);
        verify(accountRepository, never()).countByUser(any());
        verify(accountRepository).save(any(Account.class));
    }

    @Test
    void findAll_shouldReturnOnlyAccountsOfAuthenticatedUser() {
        mockSecurityContext(userFree);
        Page<Account> expectedPage = new PageImpl<>(List.of(new Account(accountForm, userFree)));
        when(accountRepository.findAllByUser(userFree, Pageable.unpaged())).thenReturn(expectedPage);

        Page<Account> result = accountService.findAll(Pageable.unpaged());

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getUser()).isEqualTo(userFree);
        verify(accountRepository).findAllByUser(userFree, Pageable.unpaged());
    }

    @Test
    void findById_whenUserOwnsAccount_shouldReturnAccount() {
        mockSecurityContext(userFree);
        Account account = new Account(accountForm, userFree);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));

        Account result = accountService.findById(1L);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(account);
    }

    @Test
    void findById_whenUserDoesNotOwnAccount_shouldThrowException() {
        mockSecurityContext(userPremium); // User 2
        Account accountOfUser1 = new Account(accountForm, userFree); // Account belongs to User 1
        when(accountRepository.findById(1L)).thenReturn(Optional.of(accountOfUser1));

        assertThatThrownBy(() -> accountService.findById(1L))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("Access denied");
    }

    @Test
    void deleteById_whenUserOwnsAccount_shouldDelete() {
        mockSecurityContext(userFree);
        Account account = new Account(accountForm, userFree);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        doNothing().when(accountRepository).delete(account);

        accountService.deleteById(1L);

        verify(accountRepository).delete(account);
    }

    @Test
    void deleteById_whenUserDoesNotOwnAccount_shouldThrowException() {
        mockSecurityContext(userPremium); // User 2
        Account accountOfUser1 = new Account(accountForm, userFree); // Account belongs to User 1
        when(accountRepository.findById(1L)).thenReturn(Optional.of(accountOfUser1));

        assertThatThrownBy(() -> accountService.deleteById(1L))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("Access denied");

        verify(accountRepository, never()).delete(any());
    }
}
