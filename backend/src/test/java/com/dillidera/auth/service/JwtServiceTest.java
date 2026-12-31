package com.dillidera.auth.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Base64;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;
    private UUID userId;

    @BeforeEach
    void setUp() {
        byte[] secret = new byte[32];

        for (int i = 0; i < secret.length; i++) {
            secret[i] = (byte) (i + 1);
        }

        jwtService = new JwtService(
                Base64.getEncoder().encodeToString(secret),
                900
        );

        userId = UUID.randomUUID();
    }

    @Test
    void shouldGenerateAndValidateAccessToken() {

        String token = jwtService.generateAccessToken(
                userId,
                Set.of("TENANT", "PROPERTY_OWNER")
        );

        assertNotNull(token);
        assertTrue(jwtService.isTokenValid(token, userId));
    }

    @Test
    void shouldExtractCorrectUserId() {

        String token = jwtService.generateAccessToken(
                userId,
                Set.of("TENANT")
        );

        assertEquals(userId, jwtService.extractUserId(token));
    }

    @Test
    void shouldRejectTokenForDifferentUser() {

        String token = jwtService.generateAccessToken(
                userId,
                Set.of("TENANT")
        );

        assertFalse(
                jwtService.isTokenValid(token, UUID.randomUUID())
        );
    }

    @Test
    void shouldRejectInvalidToken() {

        assertFalse(
                jwtService.isTokenValid("invalid.token.value", userId)
        );
    }
}
