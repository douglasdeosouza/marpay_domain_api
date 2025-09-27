package com.marpay.markpay_domain_api.controller;

import com.marpay.markpay_domain_api.dto.auth.LoginRequest;
import com.marpay.markpay_domain_api.dto.auth.LoginResponse;
import com.marpay.markpay_domain_api.service.AuthenticationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    public AuthenticationController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    public LoginResponse login(@RequestBody LoginRequest request) {
        return authenticationService.login(request);
    }
}
