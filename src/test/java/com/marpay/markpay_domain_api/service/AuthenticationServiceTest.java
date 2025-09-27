package com.marpay.markpay_domain_api.service;

import com.marpay.markpay_domain_api.dto.auth.LoginRequest;
import com.marpay.markpay_domain_api.dto.auth.LoginResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private TokenService tokenService;

    @InjectMocks
    private AuthenticationService authenticationService;

    @Test
    void login_shouldReturnLoginResponse_whenCredentialsAreValid() {
        // Arrange
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password");

        Authentication authentication = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(authentication);

        String expectedToken = "jwt.token.string";
        when(tokenService.generateToken(authentication)).thenReturn(expectedToken);

        // Act
        LoginResponse loginResponse = authenticationService.login(loginRequest);

        // Assert
        assertThat(loginResponse).isNotNull();
        assertThat(loginResponse.getToken()).isEqualTo(expectedToken);
    }
}
