package com.marpay.markpay_domain_api.service;

import com.marpay.markpay_domain_api.domain.account.Account;
import com.marpay.markpay_domain_api.domain.creditcard.CreditCard;
import com.marpay.markpay_domain_api.domain.transaction.Transaction;
import com.marpay.markpay_domain_api.domain.transaction.TransactionForm;
import com.marpay.markpay_domain_api.domain.transaction.TransactionResponseDTO;
import com.marpay.markpay_domain_api.domain.transaction.TransactionType;
import com.marpay.markpay_domain_api.domain.user.User;
import com.marpay.markpay_domain_api.repository.AccountRepository;
import com.marpay.markpay_domain_api.repository.CreditCardRepository;
import com.marpay.markpay_domain_api.repository.TransactionRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private AccountRepository accountRepository;
    @Mock
    private CreditCardRepository creditCardRepository;

    @InjectMocks
    private TransactionService transactionService;

    private User user;
    private Account account;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setUserId(1L);
        user.setEmail("user@test.com");

        account = new Account();
        account.setAccountId(1L);
        account.setUser(user);
        account.setCurrentBalance(new BigDecimal("1000.00"));

        mockSecurityContext(user);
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
    void save_whenExpenseInAccount_shouldUpdateBalanceAndSucceed() {
        TransactionForm form = new TransactionForm();
        form.setDescription("Lunch");
        form.setValue(new BigDecimal("50.00"));
        form.setType(TransactionType.EXPENSE);
        form.setAccountId(1L);

        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> inv.getArgument(0));

        TransactionResponseDTO result = transactionService.save(form);

        assertThat(result).isNotNull();
        assertThat(result.getAccountId()).isEqualTo(1L);
        assertThat(account.getCurrentBalance()).isEqualTo(new BigDecimal("950.00"));
        verify(accountRepository).save(account);
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void save_whenIncomeInAccount_shouldUpdateBalanceAndSucceed() {
        TransactionForm form = new TransactionForm();
        form.setDescription("Salary");
        form.setValue(new BigDecimal("500.00"));
        form.setType(TransactionType.INCOME);
        form.setAccountId(1L);

        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> inv.getArgument(0));

        transactionService.save(form);

        assertThat(account.getCurrentBalance()).isEqualTo(new BigDecimal("1500.00"));
    }

    @Test
    void save_whenUserDoesNotOwnAccount_shouldThrowException() {
        User otherUser = new User();
        otherUser.setUserId(2L);
        account.setUser(otherUser); // Account belongs to another user

        TransactionForm form = new TransactionForm();
        form.setAccountId(1L);

        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));

        assertThatThrownBy(() -> transactionService.save(form))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void deleteById_shouldRevertBalanceAndSucceed() {
        Transaction transaction = new Transaction();
        transaction.setTransactionId(1L);
        transaction.setAccount(account);
        transaction.setUser(user);
        transaction.setValue(new BigDecimal("50.00"));
        transaction.setType(TransactionType.EXPENSE);

        when(transactionRepository.findById(1L)).thenReturn(Optional.of(transaction));

        transactionService.deleteById(1L);

        assertThat(account.getCurrentBalance()).isEqualTo(new BigDecimal("1050.00"));
        verify(accountRepository).save(account);
        verify(transactionRepository).delete(transaction);
    }
}
