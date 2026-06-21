package com.employee.unit;

import com.employee.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenProviderTest {
    private JwtTokenProvider provider;
    private final String secret = "MyTestSecretKeyForJWTWithEnoughCharacters1234567890";

    @BeforeEach
    void setUp() {
        provider = new JwtTokenProvider(secret);
    }

    @Test
    void createToken_ShouldReturnValidToken() {
        String token = provider.createToken("user@example.com", List.of("ROLE_USER"));
        assertThat(token).isNotBlank();
        assertThat(provider.validateToken(token)).isTrue();
        assertThat(provider.getUsername(token)).isEqualTo("user@example.com");
    }

    @Test
    void validateToken_ShouldReturnFalseForInvalidToken() {
        assertThat(provider.validateToken("invalid.token")).isFalse();
    }
}