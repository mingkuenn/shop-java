package com.example.shop.unitTests;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.example.shop.models.User;

import com.example.shop.service.JwtService;

public class JwtServiceTest {
    private JwtService jwtService;
    private final String secret = "my_super_secret_key_that_is_long_enough_32_chars";

    @BeforeEach
    void setup() {
        jwtService = new JwtService(secret, 1000);
    }

    @Test
    @DisplayName("Should generate a valid JWT for a username")
    void generateToken_Successs() {
        User mockUser = User
                .builder()
                .username("jeff")
                .password("password").build();

        String token = jwtService.createLoginAccessToken(mockUser);

        // Asserts
        assertNotNull(token);
        assertTrue(jwtService.isTokenValid(token, mockUser.getUsername()));
    }
}
