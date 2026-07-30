package com.example.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private static final String SECRET = "afLUfy5/Z+BfGcyDNlwe63lV26ZWvjGgXk3bE6H8nnQ=";
    private static final String OTHER_SECRET = "cX1eEegGZgAqcG7C3RP5v6UOmFK8HtLtSnmhy7fA2a0=";

    private final JwtService jwtService = new JwtService(SECRET, 3_600_000L);

    @Test
    void generatedTokenRoundTripsUsername() {
        String token = jwtService.generateToken("John.Doe");

        assertTrue(jwtService.isValid(token));
        assertEquals("John.Doe", jwtService.extractUsername(token));
    }

    @Test
    void expiredTokenIsInvalid() {
        JwtService expiringService = new JwtService(SECRET, -1_000L);
        String expired = expiringService.generateToken("John.Doe");

        assertFalse(jwtService.isValid(expired));
    }

    @Test
    void tokenSignedWithDifferentKeyIsInvalid() {
        JwtService foreignIssuer = new JwtService(OTHER_SECRET, 3_600_000L);
        String forged = foreignIssuer.generateToken("John.Doe");

        assertFalse(jwtService.isValid(forged));
    }

    @Test
    void malformedTokenIsInvalid() {
        assertFalse(jwtService.isValid("not-a-jwt"));
        assertFalse(jwtService.isValid(""));
    }
}
