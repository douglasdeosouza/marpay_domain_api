package com.marpay.markpay_domain_api.domain.transaction;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class TransactionForm {

    private String description;
    private BigDecimal value;
    private LocalDate date;
    private TransactionType type;

    // A transaction must belong to either an account or a credit card
    private Long accountId;
    private Long creditCardId;
}
