package com.example.workloadmicroservice.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private static final String SECRET = "afLUfy5/Z+BfGcyDNlwe63lV26ZWvjGgXk3bE6H8nnQ=";
    private static final String OTHER_SECRET = "cX1eEegGZgAqcG7C3RP5v6UOmFK8HtLtSnmhy7fA2a0=";

    private final JwtService jwtService = new JwtService(SECRET);

    private String sign(String secret, String subject, long expiresInMs) {
        SecretKey key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        Date now = new Date();
        return Jwts.builder()
                .subject(subject)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expiresInMs))
                .signWith(key)
                .compact();
    }

    @Test
    void validTokenExtractsUsername() {
        String token = sign(SECRET, "Anna.Smith", 3_600_000L);

        assertTrue(jwtService.isValid(token));
        assertEquals("Anna.Smith", jwtService.extractUsername(token));
    }

    @Test
    void expiredTokenIsInvalid() {
        assertFalse(jwtService.isValid(sign(SECRET, "Anna.Smith", -1_000L)));
    }

    @Test
    void tokenSignedWithDifferentKeyIsInvalid() {
        assertFalse(jwtService.isValid(sign(OTHER_SECRET, "Anna.Smith", 3_600_000L)));
    }

    @Test
    void malformedTokenIsInvalid() {
        assertFalse(jwtService.isValid("not-a-jwt"));
        assertFalse(jwtService.isValid(""));
    }
}
