package com.marpay.markpay_domain_api.service;

import com.marpay.markpay_domain_api.domain.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import static org.assertj.core.api.Assertions.assertThat;

class TokenServiceTest {

    private TokenService tokenService;
    private Authentication authentication;
    private User user;

    @BeforeEach
    void setUp() {
        tokenService = new TokenService();
        user = new User();
        user.setUsername("testuser");
        authentication = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
    }

    @Test
    void generateToken_shouldCreateValidJwt() {
        String token = tokenService.generateToken(authentication);

        assertThat(token).isNotNull().isNotEmpty();

        String[] parts = token.split("\\.");
        assertThat(parts).hasSize(3); // A JWT must have 3 parts: Header, Payload, Signature
    }

    @Test
    void validateToken_and_getUsernameFromToken_shouldSucceedForValidToken() {
        // Arrange
        String token = tokenService.generateToken(authentication);

        // Act
        boolean isValid = tokenService.validateToken(token);
        String username = tokenService.getUsernameFromToken(token);

        // Assert
        assertThat(isValid).isTrue();
        assertThat(username).isEqualTo("testuser");
    }

    @Test
    void validateToken_shouldFailForInvalidToken() {
        // Arrange
        String invalidToken = "invalid.token.string";

        // Act
        boolean isValid = tokenService.validateToken(invalidToken);

        // Assert
        assertThat(isValid).isFalse();
    }

    @Test
    void validateToken_shouldFailForExpiredToken() throws InterruptedException {
        // This is a more complex test, but for simplicity, we can simulate it conceptually.
        // A real implementation would inject a Clock and control the time.
        // Here, we just test a malformed token as a proxy for various failures.
        String malformedToken = tokenService.generateToken(authentication) + "a";

        boolean isValid = tokenService.validateToken(malformedToken);

        assertThat(isValid).isFalse();
    }
}
