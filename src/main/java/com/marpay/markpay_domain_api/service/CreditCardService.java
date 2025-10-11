package com.marpay.markpay_domain_api.service;

import com.marpay.markpay_domain_api.domain.creditcard.CreditCard;
import com.marpay.markpay_domain_api.domain.creditcard.CreditCardForm;
import com.marpay.markpay_domain_api.domain.creditcard.CreditCardResponseDTO;
import com.marpay.markpay_domain_api.domain.user.SubscriptionType;
import com.marpay.markpay_domain_api.domain.user.User;
import com.marpay.markpay_domain_api.exception.SubscriptionPlanException;
import com.marpay.markpay_domain_api.repository.CreditCardRepository;
import com.marpay.markpay_domain_api.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreditCardService {

    private final CreditCardRepository creditCardRepository;
    private final UserRepository userRepository;

    public CreditCardService(CreditCardRepository creditCardRepository, UserRepository userRepository) {
        this.creditCardRepository = creditCardRepository;
        this.userRepository = userRepository;
    }

    private User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || !(authentication.getPrincipal() instanceof User)) {
            throw new IllegalStateException("User is not authenticated or authentication principal is not valid.");
        }
        return (User) authentication.getPrincipal();
    }

    @Transactional
    public CreditCardResponseDTO save(CreditCardForm form) {
        User authenticatedUser = getAuthenticatedUser();

        if (authenticatedUser.getSubscriptionType() == SubscriptionType.FREE) {
            if (creditCardRepository.countByUser(authenticatedUser) >= 1) {
                throw new SubscriptionPlanException("Free plan users can only register one credit card. Upgrade to a premium plan to add more.");
            }
        }

        User managedUser = userRepository.findById(authenticatedUser.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Authenticated user not found in database"));

        CreditCard creditCard = new CreditCard(form, managedUser);
        CreditCard savedCreditCard = creditCardRepository.save(creditCard);
        return new CreditCardResponseDTO(savedCreditCard);
    }

    public Page<CreditCardResponseDTO> findAll(Pageable pageable) {
        User user = getAuthenticatedUser();
        return creditCardRepository.findAllByUser(user, pageable).map(CreditCardResponseDTO::new);
    }

    private CreditCard getCreditCardAndCheckOwnership(Long id) {
        User user = getAuthenticatedUser();
        CreditCard creditCard = creditCardRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("CreditCard not found with id: " + id));

        if (creditCard.getUser() == null || !creditCard.getUser().getUserId().equals(user.getUserId())) {
            throw new AccessDeniedException("Access denied. You do not own this resource.");
        }
        return creditCard;
    }

    public CreditCardResponseDTO findById(Long id) {
        CreditCard creditCard = getCreditCardAndCheckOwnership(id);
        return new CreditCardResponseDTO(creditCard);
    }

    @Transactional
    public CreditCardResponseDTO update(Long id, CreditCardForm form) {
        CreditCard creditCard = getCreditCardAndCheckOwnership(id);

        creditCard.setName(form.getName());
        creditCard.setNumber(form.getNumber());
        creditCard.setExpiryMonth(form.getExpiryMonth());
        creditCard.setExpiryYear(form.getExpiryYear());
        creditCard.setInitialInvoiceValue(form.getInitialInvoiceValue());

        CreditCard updatedCreditCard = creditCardRepository.save(creditCard);
        return new CreditCardResponseDTO(updatedCreditCard);
    }

    @Transactional
    public void deleteById(Long id) {
        CreditCard creditCard = getCreditCardAndCheckOwnership(id);
        creditCardRepository.delete(creditCard);
    }
}
