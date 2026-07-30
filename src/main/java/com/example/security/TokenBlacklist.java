package com.example.security;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TokenBlacklist {

    private final Clock clock;
    private final ConcurrentHashMap<String, Instant> revoked = new ConcurrentHashMap<>();

    public TokenBlacklist(Clock clock) {
        this.clock = clock;
    }

    public void blacklist(String token, Instant expiresAt) {
        revoked.put(token, expiresAt);
    }

    public boolean contains(String token) {
        Instant expiresAt = revoked.get(token);
        if (expiresAt == null) {
            return false;
        }
        if (clock.instant().isAfter(expiresAt)) {
            revoked.remove(token);
            return false;
        }
        return true;
    }
}
