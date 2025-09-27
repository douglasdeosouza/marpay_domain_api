package com.marpay.markpay_domain_api.service;

import com.marpay.markpay_domain_api.domain.transaction.Transaction;
import com.marpay.markpay_domain_api.domain.transaction.TransactionForm;
import com.marpay.markpay_domain_api.domain.transaction.TransactionType;
import com.marpay.markpay_domain_api.domain.user.User;
import com.marpay.markpay_domain_api.repository.TransactionRepository;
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
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionService transactionService;

    private User user1;
    private User user2;
    private TransactionForm transactionForm;

    @BeforeEach
    void setUp() {
        user1 = new User();
        user1.setUserId(1L);
        user1.setUsername("user1");

        user2 = new User();
        user2.setUserId(2L);
        user2.setUsername("user2");

        transactionForm = new TransactionForm();
        transactionForm.setDescription("Lunch");
        transactionForm.setValue(new BigDecimal("25.50"));
        transactionForm.setDate(LocalDate.now());
        transactionForm.setType(TransactionType.EXPENSE);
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
    void save_shouldAssociateTransactionWithAuthenticatedUser() {
        mockSecurityContext(user1);
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> inv.getArgument(0));

        Transaction result = transactionService.save(transactionForm);

        assertThat(result).isNotNull();
        assertThat(result.getUser()).isEqualTo(user1);
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void findAll_shouldReturnOnlyTransactionsOfAuthenticatedUser() {
        mockSecurityContext(user1);
        Page<Transaction> expectedPage = new PageImpl<>(List.of(new Transaction(transactionForm, user1)));
        when(transactionRepository.findAllByUser(user1, Pageable.unpaged())).thenReturn(expectedPage);

        Page<Transaction> result = transactionService.findAll(Pageable.unpaged());

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getUser()).isEqualTo(user1);
        verify(transactionRepository).findAllByUser(user1, Pageable.unpaged());
    }

    @Test
    void findById_whenUserOwnsTransaction_shouldReturnTransaction() {
        mockSecurityContext(user1);
        Transaction transaction = new Transaction(transactionForm, user1);
        when(transactionRepository.findById(1L)).thenReturn(Optional.of(transaction));

        Transaction result = transactionService.findById(1L);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(transaction);
    }

    @Test
    void findById_whenUserDoesNotOwnTransaction_shouldThrowException() {
        mockSecurityContext(user2); // User 2 is authenticated
        Transaction transactionOfUser1 = new Transaction(transactionForm, user1); // Transaction belongs to User 1
        when(transactionRepository.findById(1L)).thenReturn(Optional.of(transactionOfUser1));

        assertThatThrownBy(() -> transactionService.findById(1L))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("Access denied");
    }

    @Test
    void deleteById_whenUserOwnsTransaction_shouldDelete() {
        mockSecurityContext(user1);
        Transaction transaction = new Transaction(transactionForm, user1);
        when(transactionRepository.findById(1L)).thenReturn(Optional.of(transaction));
        doNothing().when(transactionRepository).delete(transaction);

        transactionService.deleteById(1L);

        verify(transactionRepository).delete(transaction);
    }
}
