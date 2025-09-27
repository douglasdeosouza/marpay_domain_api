package com.marpay.markpay_domain_api.domain.account;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AccountResponseDTO {

    private Long accountId;
    private String name;
    private BigDecimal initialBalance;
    private BigDecimal currentBalance;
    private Long userId;

    public AccountResponseDTO(Account account) {
        this.accountId = account.getAccountId();
        this.name = account.getName();
        this.initialBalance = account.getInitialBalance();
        this.currentBalance = account.getCurrentBalance();
        this.userId = account.getUser().getUserId();
    }
}
