package com.marpay.markpay_domain_api.domain.transaction;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class TransactionResponseDTO {

    private Long transactionId;
    private String description;
    private BigDecimal value;
    private LocalDate date;
    private TransactionType type;
    private Long accountId;
    private Long creditCardId;

    public TransactionResponseDTO(Transaction transaction) {
        this.transactionId = transaction.getTransactionId();
        this.description = transaction.getDescription();
        this.value = transaction.getValue();
        this.date = transaction.getDate();
        this.type = transaction.getType();
        if (transaction.getAccount() != null) {
            this.accountId = transaction.getAccount().getAccountId();
        }
        if (transaction.getCreditCard() != null) {
            this.creditCardId = transaction.getCreditCard().getCreditCardId();
        }
    }
}
