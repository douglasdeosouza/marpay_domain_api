package com.marpay.markpay_domain_api.service;

import com.marpay.markpay_domain_api.domain.creditcard.CreditCard;
import com.marpay.markpay_domain_api.domain.creditcard.CreditCardForm;
import com.marpay.markpay_domain_api.domain.user.SubscriptionType;
import com.marpay.markpay_domain_api.domain.user.User;
import com.marpay.markpay_domain_api.exception.SubscriptionPlanException;
import com.marpay.markpay_domain_api.repository.CreditCardRepository;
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
class CreditCardServiceTest {

    @Mock
    private CreditCardRepository creditCardRepository;

    @InjectMocks
    private CreditCardService creditCardService;

    private User userFree;
    private User userPremium;
    private CreditCardForm creditCardForm;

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

        creditCardForm = new CreditCardForm();
        creditCardForm.setName("Test Card");
        creditCardForm.setNumber("1234");
        creditCardForm.setInitialInvoiceValue(new BigDecimal("100.00"));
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
    void save_whenFreeUserHasNoCards_shouldSucceed() {
        mockSecurityContext(userFree);
        when(creditCardRepository.countByUser(userFree)).thenReturn(0L);
        when(creditCardRepository.save(any(CreditCard.class))).thenAnswer(inv -> inv.getArgument(0));

        CreditCard result = creditCardService.save(creditCardForm);

        assertThat(result).isNotNull();
        assertThat(result.getUser()).isEqualTo(userFree);
        verify(creditCardRepository).save(any(CreditCard.class));
    }

    @Test
    void save_whenFreeUserHasOneCard_shouldThrowException() {
        mockSecurityContext(userFree);
        when(creditCardRepository.countByUser(userFree)).thenReturn(1L);

        assertThatThrownBy(() -> creditCardService.save(creditCardForm))
                .isInstanceOf(SubscriptionPlanException.class)
                .hasMessageContaining("Free plan users can only register one credit card");

        verify(creditCardRepository, never()).save(any(CreditCard.class));
    }

    @Test
    void findAll_shouldReturnOnlyCardsOfAuthenticatedUser() {
        mockSecurityContext(userFree);
        Page<CreditCard> expectedPage = new PageImpl<>(List.of(new CreditCard(creditCardForm, userFree)));
        when(creditCardRepository.findAllByUser(userFree, Pageable.unpaged())).thenReturn(expectedPage);

        Page<CreditCard> result = creditCardService.findAll(Pageable.unpaged());

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getUser()).isEqualTo(userFree);
        verify(creditCardRepository).findAllByUser(userFree, Pageable.unpaged());
    }

    @Test
    void findById_whenUserOwnsCard_shouldReturnCard() {
        mockSecurityContext(userFree);
        CreditCard card = new CreditCard(creditCardForm, userFree);
        when(creditCardRepository.findById(1L)).thenReturn(Optional.of(card));

        CreditCard result = creditCardService.findById(1L);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(card);
    }

    @Test
    void findById_whenUserDoesNotOwnCard_shouldThrowException() {
        mockSecurityContext(userPremium); // User 2
        CreditCard cardOfUser1 = new CreditCard(creditCardForm, userFree); // Card belongs to User 1
        when(creditCardRepository.findById(1L)).thenReturn(Optional.of(cardOfUser1));

        assertThatThrownBy(() -> creditCardService.findById(1L))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("Access denied");
    }

    @Test
    void deleteById_whenUserOwnsCard_shouldDelete() {
        mockSecurityContext(userFree);
        CreditCard card = new CreditCard(creditCardForm, userFree);
        when(creditCardRepository.findById(1L)).thenReturn(Optional.of(card));
        doNothing().when(creditCardRepository).delete(card);

        creditCardService.deleteById(1L);

        verify(creditCardRepository).delete(card);
    }
}
