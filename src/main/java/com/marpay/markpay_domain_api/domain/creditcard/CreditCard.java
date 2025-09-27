package com.marpay.markpay_domain_api.domain.creditcard;

import com.marpay.markpay_domain_api.domain.user.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreditCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long creditCardId;

    private String name;

    private String number;

    private String expiryMonth;

    private String expiryYear;

    private BigDecimal initialInvoiceValue;

    private BigDecimal currentInvoiceValue;

    @ManyToOne(fetch = FetchType.LAZY) // Changed to LAZY for better performance
    @JoinColumn(name = "user_id")
    private User user;

    public CreditCard(CreditCardForm form, User user) {
        this.name = form.getName();
        this.number = form.getNumber();
        this.expiryMonth = form.getExpiryMonth();
        this.expiryYear = form.getExpiryYear();
        this.initialInvoiceValue = form.getInitialInvoiceValue();
        this.currentInvoiceValue = form.getInitialInvoiceValue(); // Current invoice starts equal to initial invoice
        this.user = user;
    }
}
