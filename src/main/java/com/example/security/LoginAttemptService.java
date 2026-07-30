package com.example.security;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class LoginAttemptService {

    private static final int MAX_ATTEMPTS = 3;
    private static final Duration BLOCK_DURATION = Duration.ofMinutes(5);

    private final Clock clock;
    private final ConcurrentHashMap<String, AttemptParams> users = new ConcurrentHashMap<>();

    public LoginAttemptService(Clock clock) {
        this.clock = clock;
    }

    public void loginFailed(String username) {
        AttemptParams current = users.get(username);
        int previous = (current == null || isExpired(current)) ? 0 : current.attempts();
        int attempts = previous + 1;
        Instant blockedUntil = attempts >= MAX_ATTEMPTS
                ? clock.instant().plus(BLOCK_DURATION)
                : Instant.MIN;
        users.put(username, new AttemptParams(attempts, blockedUntil));
    }

    public void loginSucceeded(String username) {
        users.remove(username);
    }

    public boolean isBlocked(String username) {
        AttemptParams params = users.get(username);
        return params != null && clock.instant().isBefore(params.blockedUntil());
    }

    private boolean isExpired(AttemptParams params) {
        return params.blockedUntil() != Instant.MIN && clock.instant().isAfter(params.blockedUntil());
    }

    public record AttemptParams(int attempts, Instant blockedUntil) {}
}
