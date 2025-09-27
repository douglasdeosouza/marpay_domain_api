package com.marpay.markpay_domain_api.domain.account;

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
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long accountId;

    private String name;

    private BigDecimal initialBalance;

    private BigDecimal currentBalance;

    @ManyToOne(fetch = FetchType.LAZY) // Changed to LAZY for better performance
    @JoinColumn(name = "user_id")
    private User user;

    public Account(AccountForm form, User user) {
        this.name = form.getName();
        this.initialBalance = form.getInitialBalance();
        this.currentBalance = form.getInitialBalance(); // Current balance starts equal to initial balance
        this.user = user;
    }
}
