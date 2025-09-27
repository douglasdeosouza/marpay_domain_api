package com.marpay.markpay_domain_api.domain.user;

import lombok.Data;

import java.time.LocalDate;

@Data
public class UserForm {
    private String email;
    private String password;
    private LocalDate dateOfBirth;
}
