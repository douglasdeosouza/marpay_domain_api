package com.marpay.markpay_domain_api.service;

import com.marpay.markpay_domain_api.domain.transaction.TransactionType;
import com.marpay.markpay_domain_api.domain.user.User;
import com.marpay.markpay_domain_api.dto.summary.FinancialSummaryDTO;
import com.marpay.markpay_domain_api.repository.AccountRepository;
import com.marpay.markpay_domain_api.repository.CreditCardRepository;
import com.marpay.markpay_domain_api.repository.TransactionRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@Service
public class FinancialSummaryService {

    private final AccountRepository accountRepository;
    private final CreditCardRepository creditCardRepository;
    private final TransactionRepository transactionRepository;

    public FinancialSummaryService(AccountRepository accountRepository, CreditCardRepository creditCardRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.creditCardRepository = creditCardRepository;
        this.transactionRepository = transactionRepository;
    }

    private User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (User) authentication.getPrincipal();
    }

    public FinancialSummaryDTO getFinancialSummary(LocalDate startDate, LocalDate endDate) {
        User user = getAuthenticatedUser();

        BigDecimal totalAccountBalance = Optional.ofNullable(accountRepository.sumCurrentBalanceByUser(user))
                .orElse(BigDecimal.ZERO);

        BigDecimal totalCreditCardInvoice = Optional.ofNullable(creditCardRepository.sumCurrentInvoiceValueByUser(user))
                .orElse(BigDecimal.ZERO);

        BigDecimal totalIncome = Optional.ofNullable(
                transactionRepository.sumValueByUserAndTypeAndDateBetween(user, TransactionType.INCOME, startDate, endDate)
        ).orElse(BigDecimal.ZERO);

        BigDecimal totalExpense = Optional.ofNullable(
                transactionRepository.sumValueByUserAndTypeAndDateBetween(user, TransactionType.EXPENSE, startDate, endDate)
        ).orElse(BigDecimal.ZERO);

        return new FinancialSummaryDTO(
                totalAccountBalance,
                totalCreditCardInvoice,
                totalIncome,
                totalExpense
        );
    }
}
