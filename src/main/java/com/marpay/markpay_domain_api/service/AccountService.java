package com.marpay.markpay_domain_api.service;

import com.marpay.markpay_domain_api.domain.account.Account;
import com.marpay.markpay_domain_api.domain.account.AccountForm;
import com.marpay.markpay_domain_api.domain.account.AccountResponseDTO;
import com.marpay.markpay_domain_api.domain.user.SubscriptionType;
import com.marpay.markpay_domain_api.domain.user.User;
import com.marpay.markpay_domain_api.exception.SubscriptionPlanException;
import com.marpay.markpay_domain_api.repository.AccountRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    private User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || !(authentication.getPrincipal() instanceof User)) {
            throw new IllegalStateException("User is not authenticated or authentication principal is not valid.");
        }
        return (User) authentication.getPrincipal();
    }

    @Transactional
    public AccountResponseDTO save(AccountForm form) {
        User user = getAuthenticatedUser();

        if (user.getSubscriptionType() == SubscriptionType.FREE) {
            if (accountRepository.countByUser(user) >= 1) {
                throw new SubscriptionPlanException("Free plan users can only register one account. Upgrade to a premium plan to add more.");
            }
        }

        Account account = new Account(form, user);
        Account savedAccount = accountRepository.save(account);
        return new AccountResponseDTO(savedAccount);
    }

    public Page<AccountResponseDTO> findAll(Pageable pageable) {
        User user = getAuthenticatedUser();
        return accountRepository.findAllByUser(user, pageable).map(AccountResponseDTO::new);
    }

    private Account getAccountAndCheckOwnership(Long id) {
        User user = getAuthenticatedUser();
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Account not found with id: " + id));

        if (account.getUser() == null || !account.getUser().getUserId().equals(user.getUserId())) {
            throw new AccessDeniedException("Access denied. You do not own this resource.");
        }
        return account;
    }

    public AccountResponseDTO findById(Long id) {
        Account account = getAccountAndCheckOwnership(id);
        return new AccountResponseDTO(account);
    }

    @Transactional
    public AccountResponseDTO update(Long id, AccountForm form) {
        Account account = getAccountAndCheckOwnership(id);

        account.setName(form.getName());
        account.setInitialBalance(form.getInitialBalance());
        // Note: currentBalance is not updated directly here. It should be updated by transactions.

        Account updatedAccount = accountRepository.save(account);
        return new AccountResponseDTO(updatedAccount);
    }

    @Transactional
    public void deleteById(Long id) {
        Account account = getAccountAndCheckOwnership(id);
        accountRepository.delete(account);
    }
}
