package com.marpay.markpay_domain_api.domain.creditcard;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreditCardForm {

    private String name;
    private String number;
    private String expiryMonth;
    private String expiryYear;
    private Long userId;
    private BigDecimal initialInvoiceValue;
}
