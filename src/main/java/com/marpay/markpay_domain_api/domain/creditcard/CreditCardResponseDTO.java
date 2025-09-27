package com.marpay.markpay_domain_api.domain.creditcard;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreditCardResponseDTO {

    private Long creditCardId;
    private String name;
    private String number; // Note: In a real app, you might want to mask this (e.g., "**** **** **** 1234")
    private String expiryMonth;
    private String expiryYear;
    private BigDecimal initialInvoiceValue;
    private BigDecimal currentInvoiceValue;
    private Long userId;

    public CreditCardResponseDTO(CreditCard creditCard) {
        this.creditCardId = creditCard.getCreditCardId();
        this.name = creditCard.getName();
        this.number = creditCard.getNumber();
        this.expiryMonth = creditCard.getExpiryMonth();
        this.expiryYear = creditCard.getExpiryYear();
        this.initialInvoiceValue = creditCard.getInitialInvoiceValue();
        this.currentInvoiceValue = creditCard.getCurrentInvoiceValue();
        this.userId = creditCard.getUser().getUserId();
    }
}
