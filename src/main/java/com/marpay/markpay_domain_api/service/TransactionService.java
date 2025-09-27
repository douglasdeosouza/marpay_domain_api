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
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final CreditCardRepository creditCardRepository;

    public TransactionService(TransactionRepository transactionRepository, AccountRepository accountRepository, CreditCardRepository creditCardRepository) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.creditCardRepository = creditCardRepository;
    }

    private User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (User) authentication.getPrincipal();
    }

    @Transactional
    public TransactionResponseDTO save(TransactionForm form) {
        User user = getAuthenticatedUser();
        validateTransactionForm(form);

        Transaction transaction = new Transaction(form);

        if (form.getAccountId() != null) {
            Account account = getAccountAndCheckOwnership(form.getAccountId(), user);
            transaction.setAccount(account);
            updateBalance(account, transaction.getValue(), transaction.getType());
            accountRepository.save(account);
        } else {
            CreditCard creditCard = getCreditCardAndCheckOwnership(form.getCreditCardId(), user);
            transaction.setCreditCard(creditCard);
            updateInvoice(creditCard, transaction.getValue());
            creditCardRepository.save(creditCard);
        }

        Transaction savedTransaction = transactionRepository.save(transaction);
        return new TransactionResponseDTO(savedTransaction);
    }

    public Page<TransactionResponseDTO> findAll(Pageable pageable) {
        User user = getAuthenticatedUser();
        return transactionRepository.findAllByUser(user, pageable).map(TransactionResponseDTO::new);
    }

    private Transaction getTransactionByIdAndCheckOwnership(Long id) {
        User user = getAuthenticatedUser();
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Transaction not found with id: " + id));
        checkTransactionOwnership(transaction, user);
        return transaction;
    }

    public TransactionResponseDTO findById(Long id) {
        Transaction transaction = getTransactionByIdAndCheckOwnership(id);
        return new TransactionResponseDTO(transaction);
    }

    @Transactional
    public TransactionResponseDTO update(Long id, TransactionForm form) {
        Transaction transaction = getTransactionByIdAndCheckOwnership(id);

        if (transaction.getAccount() != null) {
            Account account = transaction.getAccount();
            revertBalance(account, transaction.getValue(), transaction.getType());
            accountRepository.save(account);
        } else if (transaction.getCreditCard() != null) {
            CreditCard creditCard = transaction.getCreditCard();
            revertInvoice(creditCard, transaction.getValue());
            creditCardRepository.save(creditCard);
        }

        transaction.setDescription(form.getDescription());
        transaction.setValue(form.getValue());
        transaction.setDate(form.getDate());
        transaction.setType(form.getType());

        if (transaction.getAccount() != null) {
            Account account = transaction.getAccount();
            updateBalance(account, transaction.getValue(), transaction.getType());
            accountRepository.save(account);
        } else if (transaction.getCreditCard() != null) {
            CreditCard creditCard = transaction.getCreditCard();
            updateInvoice(creditCard, transaction.getValue());
            creditCardRepository.save(creditCard);
        }

        Transaction updatedTransaction = transactionRepository.save(transaction);
        return new TransactionResponseDTO(updatedTransaction);
    }

    @Transactional
    public void deleteById(Long id) {
        Transaction transaction = getTransactionByIdAndCheckOwnership(id);

        if (transaction.getAccount() != null) {
            Account account = transaction.getAccount();
            revertBalance(account, transaction.getValue(), transaction.getType());
            accountRepository.save(account);
        } else if (transaction.getCreditCard() != null) {
            CreditCard creditCard = transaction.getCreditCard();
            revertInvoice(creditCard, transaction.getValue());
            creditCardRepository.save(creditCard);
        }

        transactionRepository.delete(transaction);
    }

    // --- Helper Methods ---

    private void validateTransactionForm(TransactionForm form) {
        if ((form.getAccountId() == null && form.getCreditCardId() == null) || (form.getAccountId() != null && form.getCreditCardId() != null)) {
            throw new IllegalArgumentException("A transaction must be linked to either an account or a credit card, but not both.");
        }
    }

    private Account getAccountAndCheckOwnership(Long accountId, User user) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new EntityNotFoundException("Account not found with id: " + accountId));
        if (account.getUser() == null || !account.getUser().getUserId().equals(user.getUserId())) {
            throw new AccessDeniedException("Access denied. You do not own this account.");
        }
        return account;
    }

    private CreditCard getCreditCardAndCheckOwnership(Long cardId, User user) {
        CreditCard card = creditCardRepository.findById(cardId)
                .orElseThrow(() -> new EntityNotFoundException("Credit Card not found with id: " + cardId));
        if (card.getUser() == null || !card.getUser().getUserId().equals(user.getUserId())) {
            throw new AccessDeniedException("Access denied. You do not own this credit card.");
        }
        return card;
    }

    private void checkTransactionOwnership(Transaction transaction, User user) {
        boolean owned = false;
        if (transaction.getAccount() != null && transaction.getAccount().getUser().getUserId().equals(user.getUserId())) {
            owned = true;
        }
        if (!owned && transaction.getCreditCard() != null && transaction.getCreditCard().getUser().getUserId().equals(user.getUserId())) {
            owned = true;
        }
        if (!owned) {
            throw new AccessDeniedException("Access denied. You do not own this transaction.");
        }
    }

    private void updateBalance(Account account, BigDecimal value, TransactionType type) {
        if (type == TransactionType.INCOME) {
            account.setCurrentBalance(account.getCurrentBalance().add(value));
        } else if (type == TransactionType.EXPENSE) {
            account.setCurrentBalance(account.getCurrentBalance().subtract(value));
        }
    }

    private void revertBalance(Account account, BigDecimal value, TransactionType type) {
        if (type == TransactionType.INCOME) {
            account.setCurrentBalance(account.getCurrentBalance().subtract(value));
        } else if (type == TransactionType.EXPENSE) {
            account.setCurrentBalance(account.getCurrentBalance().add(value));
        }
    }

    private void updateInvoice(CreditCard creditCard, BigDecimal value) {
        creditCard.setCurrentInvoiceValue(creditCard.getCurrentInvoiceValue().add(value));
    }

    private void revertInvoice(CreditCard creditCard, BigDecimal value) {
        creditCard.setCurrentInvoiceValue(creditCard.getCurrentInvoiceValue().subtract(value));
    }
}
