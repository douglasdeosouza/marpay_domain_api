package com.marpay.markpay_domain_api.domain.user;

import lombok.Data;

import java.time.LocalDate;

@Data
public class UserResponseDTO {

    private Long userId;
    private String email;
    private LocalDate birthDate;
    private SubscriptionType subscriptionType;
    private LocalDate subscriptionExpiryDate;

    public UserResponseDTO(User user) {
        this.userId = user.getUserId();
        this.email = user.getEmail();
        this.birthDate = user.getDateOfBirth();
        this.subscriptionType = user.getSubscriptionType();
        this.subscriptionExpiryDate = user.getSubscriptionExpiryDate();
    }
}
