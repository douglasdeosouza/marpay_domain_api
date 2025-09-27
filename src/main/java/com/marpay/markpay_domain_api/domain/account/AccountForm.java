package com.marpay.markpay_domain_api.domain.account;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AccountForm {

    private String name;
    private Long userId;
    private BigDecimal initialBalance;
}
